package com.modstudio.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.modstudio.app.data.BuiltInCatalog
import com.modstudio.app.model.PatchJob
import com.modstudio.app.model.PatchJobStatus
import com.modstudio.app.model.PatchStatus
import com.modstudio.app.ui.components.LogoMark
import com.modstudio.app.ui.components.MetricCard
import com.modstudio.app.ui.components.SectionTitle
import com.modstudio.app.ui.components.StatusChip
import com.modstudio.app.ui.theme.Mint
import com.modstudio.app.ui.theme.Sky
import com.modstudio.app.ui.theme.Violet

@Composable
fun HomeScreen(
    jobs: List<PatchJob>,
    customModuleCount: Int,
    onOpenApps: () -> Unit,
    onOpenModules: () -> Unit,
    onOpenJobs: () -> Unit,
) {
    val completed = jobs.count { it.status == PatchJobStatus.Completed }
    val active = jobs.count { it.isActive }
    val availablePatches = BuiltInCatalog.patches.count { it.status == PatchStatus.Available }
    val plannedPatches = BuiltInCatalog.patches.count { it.status == PatchStatus.Planned }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LogoMark(size = 44.dp)
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text("Mod Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "Local Android patcher",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StatusChip("Prototype", Sky)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0C4A6E), Color(0xFF3B0764), Color(0xFF111827)),
                            ),
                        )
                        .padding(24.dp),
                ) {
                    Column {
                        StatusChip("Your device. Your APK. Your rules.", Mint)
                        Text(
                            text = "Patch beyond stock.",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(top = 18.dp),
                        )
                        Text(
                            text = "Import an APK, inspect it, choose safe local modifications, and build a signed output without sending your files to a server.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.padding(top = 10.dp),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .padding(top = 22.dp)
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            Button(onClick = onOpenApps) {
                                Text("Choose an app")
                                Icon(
                                    Icons.Outlined.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.padding(start = 6.dp),
                                )
                            }
                            OutlinedButton(onClick = onOpenModules) {
                                Text("Create module")
                            }
                            OutlinedButton(onClick = onOpenJobs) {
                                Text("View builds")
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    value = BuiltInCatalog.targets.size.toString(),
                    label = "Target categories",
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    value = availablePatches.toString(),
                    label = "Live patch",
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    value = completed.toString(),
                    label = "Completed",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (active > 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenJobs),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Outlined.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("$active build in progress", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Open Builds to follow patching and signing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(Icons.Outlined.ArrowForward, contentDescription = null)
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenModules),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Violet.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("M", color = Violet, fontWeight = FontWeight.Black)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Module studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "$customModuleCount custom module${if (customModuleCount == 1) "" else "s"}. Create reusable permission and asset-overlay patches for any APK.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                    Icon(Icons.Outlined.ArrowForward, contentDescription = null)
                }
            }
        }

        item { SectionTitle("How a build works", "Everything runs locally on this device.") }
        items(
            listOf(
                Triple("01", "Import", "Pick an APK with the system file picker.") to Sky,
                Triple("02", "Configure", "Choose permission removal and an optional assets/ overlay.") to Violet,
                Triple("03", "Build", "Patch, sign, verify, and share the output APK.") to Mint,
            ),
        ) { (step, accent) ->
            val (number, title, description) = step
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.13f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(number, color = accent, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Row(modifier = Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = Mint)
                    Column {
                        Text("Honest prototype scope", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Permission removal and safe assets/ overlays are implemented. $plannedPatches app-specific social/game patches remain planned until a real adapter is built and tested.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "No account login. No APK upload. No analytics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
