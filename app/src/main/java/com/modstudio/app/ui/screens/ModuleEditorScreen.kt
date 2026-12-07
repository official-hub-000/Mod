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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.modstudio.app.model.ApkMetadata
import com.modstudio.app.model.OverlayMetadata
import com.modstudio.app.ui.components.SectionTitle
import com.modstudio.app.ui.components.formatBytes
import com.modstudio.app.ui.theme.Mint
import com.modstudio.app.ui.theme.Rose
import kotlinx.coroutines.launch

@Composable
fun ModuleEditorScreen(
    moduleId: String?,
    viewModel: StudioViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val modules by viewModel.customModules.collectAsState()
    val existing = remember(moduleId, modules) { modules.firstOrNull { it.id == moduleId } }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember(moduleId) { mutableStateOf(existing?.name.orEmpty()) }
    var description by remember(moduleId) { mutableStateOf(existing?.description.orEmpty()) }
    var permissionsText by remember(moduleId) {
        mutableStateOf(existing?.permissions?.joinToString("\n").orEmpty())
    }
    var hasOverlay by remember(moduleId) { mutableStateOf(existing?.hasAssetOverlay == true) }
    var overlayUri by remember(moduleId) { mutableStateOf<Uri?>(null) }
    var overlayMetadata by remember(moduleId) { mutableStateOf<OverlayMetadata?>(null) }
    var inspectingOverlay by remember { mutableStateOf(false) }
    var inspectingApk by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var permissionSource by remember { mutableStateOf<ApkMetadata?>(null) }
    val selectedPermissions = remember(moduleId) {
        mutableStateListOf<String>().apply { existing?.permissions?.let { addAll(it) } }
    }

    LaunchedEffect(existing?.id) {
        if (existing != null) {
            name = existing.name
            description = existing.description
            permissionsText = existing.permissions.joinToString("\n")
            hasOverlay = existing.hasAssetOverlay
            selectedPermissions.clear()
            selectedPermissions.addAll(existing.permissions)
        }
    }

    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            inspectingApk = true
            error = null
            scope.launch {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                    viewModel.inspectApk(uri)
                }.onSuccess { metadata ->
                    permissionSource = metadata
                    selectedPermissions.clear()
                    selectedPermissions.addAll(permissionsText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList())
                }.onFailure { failure ->
                    error = failure.message ?: "Could not inspect APK"
                }
                inspectingApk = false
            }
        }
    }

    val overlayPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            inspectingOverlay = true
            error = null
            scope.launch {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                    viewModel.inspectOverlay(uri)
                }.onSuccess { metadata ->
                    overlayUri = uri
                    overlayMetadata = metadata
                    hasOverlay = true
                }.onFailure { failure ->
                    overlayUri = null
                    overlayMetadata = null
                    error = failure.message ?: "Could not inspect overlay ZIP"
                }
                inspectingOverlay = false
            }
        }
    }

    val parsedPermissions = permissionsText
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toList()
    val canSave = name.isNotBlank() &&
        (parsedPermissions.isNotEmpty() || hasOverlay) &&
        (!hasOverlay || overlayUri != null || existing?.hasAssetOverlay == true) &&
        !saving

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.padding(start = 8.dp)) {
                    Text(
                        if (existing == null) "Create module" else "Edit module",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        "Declarative modules are data-only and safe to import.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item { SectionTitle("Module details") }
        item {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(80) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Name") },
                placeholder = { Text("Example: Remove precise location") },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
            )
        }
        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(1000) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description (optional)") },
                placeholder = { Text("What does this module change?") },
                minLines = 2,
                maxLines = 5,
                shape = MaterialTheme.shapes.large,
            )
        }

        item { SectionTitle("Permissions", "One fully qualified permission per line. Missing permissions are skipped on other apps.") }
        item {
            OutlinedTextField(
                value = permissionsText,
                onValueChange = {
                    permissionsText = it
                    selectedPermissions.clear()
                    selectedPermissions.addAll(it.lineSequence().map(String::trim).filter(String::isNotEmpty).toList())
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Permission names") },
                placeholder = { Text("android.permission.ACCESS_FINE_LOCATION\nandroid.permission.READ_PHONE_STATE") },
                minLines = 5,
                maxLines = 12,
                shape = MaterialTheme.shapes.large,
            )
        }
        item {
            OutlinedButton(
                onClick = {
                    apkPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream"))
                },
                enabled = !inspectingApk,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (inspectingApk) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 8.dp).heightIn(max = 18.dp),
                        strokeWidth = 2.dp,
                    )
                }
                Text("Choose permissions from an APK")
            }
        }

        item { SectionTitle("Asset overlay", "Package a ZIP containing replacement files under assets/.") }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = hasOverlay, onCheckedChange = { hasOverlay = it })
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text("Include an assets/ overlay", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Code, resources, and AndroidManifest.xml cannot be replaced by this module type.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    val currentOverlay = overlayMetadata
                    val storedOverlay = existing?.takeIf { hasOverlay && it.hasAssetOverlay && overlayUri == null }
                    if (currentOverlay != null) {
                        Text(
                            "${currentOverlay.fileName} · ${currentOverlay.entryCount} files · ${formatBytes(currentOverlay.totalSizeBytes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    } else if (storedOverlay != null) {
                        Text(
                            "${storedOverlay.overlayFileName ?: "Stored overlay"} · ${storedOverlay.overlayEntryCount} files · ${formatBytes(storedOverlay.overlayTotalBytes)}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                    if (hasOverlay) {
                        OutlinedButton(
                            onClick = {
                                overlayPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream"))
                            },
                            enabled = !inspectingOverlay,
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        ) {
                            if (inspectingOverlay) {
                                CircularProgressIndicator(
                                    modifier = Modifier.padding(end = 8.dp).heightIn(max = 18.dp),
                                    strokeWidth = 2.dp,
                                )
                            }
                            Text(if (overlayMetadata == null && storedOverlay == null) "Choose overlay ZIP" else "Replace overlay ZIP")
                        }
                    }
                }
            }
        }

        if (error != null) {
            item {
                Text(error.orEmpty(), color = Rose, style = MaterialTheme.typography.bodyMedium)
            }
        }

        item {
            Button(
                onClick = {
                    saving = true
                    error = null
                    scope.launch {
                        runCatching {
                            viewModel.saveCustomModule(
                                existingId = existing?.id,
                                name = name,
                                description = description,
                                permissions = parsedPermissions,
                                hasAssetOverlay = hasOverlay,
                                overlayUri = overlayUri,
                            )
                        }.onSuccess {
                            onSaved()
                        }.onFailure { failure ->
                            error = failure.message ?: "Could not save module"
                            saving = false
                        }
                    }
                },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null)
                Text(if (existing == null) "Create module" else "Save changes", modifier = Modifier.padding(start = 8.dp))
            }
        }
        item {
            Text(
                "Need deeper DEX/resource changes? Use the code-module SDK in module-sdk/ and compile the module into a trusted Mod Studio build.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    permissionSource?.let { metadata ->
        AlertDialog(
            onDismissRequest = { permissionSource = null },
            title = { Text("Permissions in ${metadata.packageName}") },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                    if (metadata.permissions.isEmpty()) {
                        item { Text("This APK declares no permissions.") }
                    } else {
                        items(metadata.permissions.size) { index ->
                            val permission = metadata.permissions[index]
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = permission in selectedPermissions,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            if (permission !in selectedPermissions) selectedPermissions.add(permission)
                                        } else {
                                            selectedPermissions.remove(permission)
                                        }
                                    },
                                )
                                Text(permission, modifier = Modifier.padding(start = 4.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        permissionsText = selectedPermissions.joinToString("\n")
                        permissionSource = null
                    },
                ) { Text("Use ${selectedPermissions.size}") }
            },
            dismissButton = {
                TextButton(onClick = { permissionSource = null }) { Text("Cancel") }
            },
        )
    }
}
