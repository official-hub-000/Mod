package com.modstudio.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.modstudio.app.StudioViewModel
import com.modstudio.app.model.CustomModule
import com.modstudio.app.ui.components.SectionTitle
import com.modstudio.app.ui.components.StatusChip
import com.modstudio.app.ui.components.formatBytes
import com.modstudio.app.ui.components.formatTimestamp
import com.modstudio.app.ui.theme.Mint
import com.modstudio.app.ui.theme.Rose
import kotlinx.coroutines.launch

@Composable
fun ModulesScreen(
    viewModel: StudioViewModel,
    onCreate: () -> Unit,
    onEdit: (String) -> Unit,
) {
    val modules by viewModel.customModules.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var importing by remember { mutableStateOf(false) }
    var exportingId by remember { mutableStateOf<String?>(null) }
    var deleteCandidate by remember { mutableStateOf<CustomModule?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    val importPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            importing = true
            error = null
            scope.launch {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                    viewModel.importCustomModule(uri)
                }.onSuccess { module ->
                    message = "Imported ${module.name}"
                }.onFailure { failure ->
                    error = failure.message ?: "Could not import module"
                }
                importing = false
            }
        }
    }

    val exportPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        val id = exportingId
        if (uri != null && id != null) {
            exportingId = null
            scope.launch {
                runCatching { viewModel.exportCustomModule(id, uri) }
                    .onSuccess { message = "Module exported" }
                    .onFailure { failure -> error = failure.message ?: "Could not export module" }
            }
        } else {
            exportingId = null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Module studio", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text(
                    "Create reusable modules for any APK. Modules stay on this device until you export them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Build your own patch", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Combine permission removal, assets, and JavaScript that can rewrite DEX, resources, manifests, and every other APK entry.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 5.dp),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 14.dp),
                    ) {
                        Button(onClick = onCreate) { Text("Create module") }
                        OutlinedButton(
                            onClick = {
                                importPicker.launch(arrayOf("application/zip", "application/octet-stream"))
                            },
                            enabled = !importing,
                        ) {
                            if (importing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.padding(end = 8.dp).heightIn(max = 18.dp),
                                    strokeWidth = 2.dp,
                                )
                            }
                            Text("Import .msmodule")
                        }
                    }
                }
            }
        }

        if (error != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Rose.copy(alpha = 0.10f)),
                ) {
                    Text(
                        error.orEmpty(),
                        color = Rose,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }
        if (message != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Mint.copy(alpha = 0.10f)),
                ) {
                    Text(
                        message.orEmpty(),
                        color = Mint,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }

        item { SectionTitle("${modules.size} module${if (modules.size == 1) "" else "s"}", "Select a module to edit, export, or use in a build.") }

        if (modules.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder(),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("No custom modules yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Start with a permission-removal module, an assets/ overlay, or a JavaScript APK rewrite script.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        } else {
            items(modules, key = { it.id }) { module ->
                CustomModuleCard(
                    module = module,
                    exporting = exportingId == module.id,
                    onEdit = { onEdit(module.id) },
                    onExport = {
                        exportingId = module.id
                        exportPicker.launch("${module.name.replace(Regex("[^A-Za-z0-9._-]"), "_")}.msmodule")
                    },
                    onDelete = { deleteCandidate = module },
                )
            }
        }
    }

    deleteCandidate?.let { module ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Delete ${module.name}?") },
            text = { Text("The module and its local overlay/script payloads will be removed. Existing build outputs are not changed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteCandidate = null
                        scope.launch {
                            runCatching { viewModel.deleteCustomModule(module.id) }
                                .onSuccess { message = "Module deleted" }
                                .onFailure { error = it.message ?: "Could not delete module" }
                        }
                    },
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun CustomModuleCard(
    module: CustomModule,
    exporting: Boolean,
    onEdit: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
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
                Text(
                    module.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                StatusChip("Yours", Mint)
            }
            Text(
                module.description.ifBlank { module.operationSummary() },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
            Text(
                buildString {
                    append(module.operationSummary())
                    if (module.hasAssetOverlay) append(" · ${formatBytes(module.overlayTotalBytes)}")
                    append(" · updated ${formatTimestamp(module.updatedAt)}")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
                Button(onClick = onEdit) { Text("Edit") }
                OutlinedButton(onClick = onExport, enabled = !exporting) {
                    if (exporting) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(end = 8.dp).heightIn(max = 18.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                    Text("Export")
                }
                TextButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}
