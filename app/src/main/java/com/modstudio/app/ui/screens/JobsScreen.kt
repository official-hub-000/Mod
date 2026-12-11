package com.modstudio.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.modstudio.app.model.PatchJob
import com.modstudio.app.model.PatchJobStatus
import com.modstudio.app.ui.components.SectionTitle
import com.modstudio.app.ui.components.StatusChip
import com.modstudio.app.ui.components.formatBytes
import com.modstudio.app.ui.components.formatTimestamp
import com.modstudio.app.ui.theme.Mint
import com.modstudio.app.ui.util.ApkActions
import com.modstudio.app.ui.theme.Rose
import com.modstudio.app.ui.theme.Sky
import com.modstudio.app.ui.theme.Amber
import java.io.File

@Composable
fun JobsScreen(
    jobs: List<PatchJob>,
    onCancel: (String) -> Unit,
    onDelete: (String) -> Unit,
    onClearFinished: () -> Unit,
) {
    val context = LocalContext.current
    val finishedCount = jobs.count { !it.isActive }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Builds", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text(
                        "${jobs.size} total · $finishedCount finished",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (finishedCount > 0) {
                    TextButton(onClick = onClearFinished) { Text("Clear") }
                }
            }
        }

        if (jobs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No builds yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Import an APK from the Apps tab to create your first signed build.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        } else {
            item { SectionTitle("Recent activity", "Jobs and output APKs are stored locally.") }
            items(jobs, key = { it.id }) { job ->
                JobCard(
                    job = job,
                    onCancel = { onCancel(job.id) },
                    onDelete = { onDelete(job.id) },
                    onShare = { job.outputPath?.let { ApkActions.share(context, it) } },
                    onInstall = { job.outputPath?.let { ApkActions.install(context, it) } },
                )
            }
        }
    }
}

@Composable
private fun JobCard(
    job: PatchJob,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit,
    onInstall: () -> Unit,
) {
    val statusColor = when (job.status) {
        PatchJobStatus.Completed -> Mint
        PatchJobStatus.Failed -> Rose
        PatchJobStatus.Cancelled -> MaterialTheme.colorScheme.onSurfaceVariant
        PatchJobStatus.Queued -> Amber
        PatchJobStatus.Inspecting -> Sky
        PatchJobStatus.Patching -> Sky
        PatchJobStatus.Signing -> Amber
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        job.packageName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "${job.versionName} · ${formatTimestamp(job.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusChip(job.status.name, statusColor)
            }

            Text(
                job.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp),
            )

            if (job.isActive) {
                LinearProgressIndicator(
                    progress = { job.progress / 100f },
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                )
            }

            if (job.error != null) {
                Text(
                    job.error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Rose,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            Text(
                "Patches: ${job.patchIds.joinToString().ifEmpty { "none" }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            if (job.removedPermissions.isNotEmpty()) {
                Text(
                    "Permissions removed: ${job.removedPermissions.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (job.overlayName != null) {
                Text(
                    "Overlay: ${job.overlayName} (${job.overlayEntries} files)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val outputPath = job.outputPath
                if (job.status == PatchJobStatus.Completed && outputPath != null) {
                    val size = File(outputPath).length()
                    Text(
                        formatBytes(size) + (job.outputSha256?.let { " · ${it.take(12)}…" } ?: ""),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(onClick = onInstall) {
                        Text(if (outputPath.endsWith(".apks", ignoreCase = true)) "Open" else "Install")
                    }
                    Button(onClick = onShare) {
                        Icon(Icons.Outlined.Share, contentDescription = null)
                        Text("Share", modifier = Modifier.padding(start = 6.dp))
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                if (job.isActive) {
                    OutlinedButton(onClick = onCancel) { Text("Cancel") }
                }
                TextButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete build")
                }
            }
        }
    }
}
