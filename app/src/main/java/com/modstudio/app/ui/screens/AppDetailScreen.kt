package com.modstudio.app.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.modstudio.app.data.BuiltInCatalog
import com.modstudio.app.model.ApkMetadata
import com.modstudio.app.model.OverlayMetadata
import com.modstudio.app.model.PatchDefinition
import com.modstudio.app.model.PatchStatus
import com.modstudio.app.model.TargetStatus
import com.modstudio.app.ui.components.PatchCard
import com.modstudio.app.ui.components.SectionTitle
import com.modstudio.app.ui.components.StatusChip
import com.modstudio.app.ui.components.TargetAvatar
import com.modstudio.app.ui.components.formatBytes
import com.modstudio.app.ui.theme.Amber
import com.modstudio.app.ui.theme.Mint
import com.modstudio.app.ui.theme.Rose
import kotlinx.coroutines.launch

@Composable
fun AppDetailScreen(
    appId: String,
    viewModel: StudioViewModel,
    onBack: () -> Unit,
    onBuildStarted: () -> Unit,
) {
    val target = BuiltInCatalog.target(appId)
    if (target == null) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Text("Unknown target", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onBack) { Text("Go back") }
        }
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val customPatches by viewModel.customPatches.collectAsState()
    val builtInPatches = remember(appId) { BuiltInCatalog.availablePatchesFor(appId) }
    val availablePatches = remember(builtInPatches, customPatches) { builtInPatches + customPatches }
    val plannedPatches = remember(appId) {
        BuiltInCatalog.patchesFor(appId).filter { it.status != PatchStatus.Available }
    }
    var selectedPatchIds by remember(appId) {
        mutableStateOf(
            availablePatches
                .filter { it.id != "core.asset_overlay" && it.defaultSelected }
                .map { it.id }
                .toSet(),
        )
    }
    var metadata by remember(appId) { mutableStateOf<ApkMetadata?>(null) }
    var selectedUri by remember(appId) { mutableStateOf<android.net.Uri?>(null) }
    var overlayUri by remember(appId) { mutableStateOf<android.net.Uri?>(null) }
    var overlayMetadata by remember(appId) { mutableStateOf<OverlayMetadata?>(null) }
    var inspectingOverlay by remember(appId) { mutableStateOf(false) }
    var inspecting by remember(appId) { mutableStateOf(false) }
    var error by remember(appId) { mutableStateOf<String?>(null) }
    var showPermissions by remember(appId) { mutableStateOf(false) }
    val selectedPermissions = remember(appId) { mutableStateListOf<String>() }

    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            inspecting = true
            error = null
            metadata = null
            selectedUri = null
            scope.launch {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
                runCatching {
                    viewModel.inspectApk(uri)
                }.onSuccess { inspected ->
                    if (!target.accepts(inspected.packageName)) {
                        error = buildString {
                            append("This APK is ${inspected.packageName}, not ${target.name}. ")
                            append("Expected ${target.packageNames.joinToString().ifBlank { "any package" }}.")
                        }
                    } else {
                        metadata = inspected
                        selectedUri = uri
                        selectedPermissions.clear()
                        showPermissions = true
                    }
                }.onFailure { failure ->
                    error = failure.message ?: "Could not inspect this APK"
                }
                inspecting = false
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
                }
                runCatching {
                    viewModel.inspectOverlay(uri)
                }.onSuccess { inspected ->
                    overlayUri = uri
                    overlayMetadata = inspected
                    selectedPatchIds = selectedPatchIds + "core.asset_overlay"
                }.onFailure { failure ->
                    overlayUri = null
                    overlayMetadata = null
                    selectedPatchIds = selectedPatchIds - "core.asset_overlay"
                    error = failure.message ?: "Could not inspect this overlay ZIP"
                }
                inspectingOverlay = false
            }
        }
    }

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
                TargetAvatar(target, size = 46.dp)
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(target.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text(
                        target.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            val statusColor = when (target.status) {
                TargetStatus.Foundation -> Mint
                TargetStatus.Experimental -> Amber
                TargetStatus.Planned -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val statusLabel = when {
                appId == "facebook" -> "132 modules · exact build"
                target.status == TargetStatus.Foundation -> "Foundation ready"
                target.status == TargetStatus.Experimental -> "Universal patches"
                else -> "App adapters planned"
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StatusChip(statusLabel, statusColor)
                    Text(
                        target.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        }

        item { SectionTitle("1. Import APK or bundle", "The file stays on this device.") }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (metadata == null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.padding(start = 12.dp)) {
                                Text("Choose an Android APK or APK bundle", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Single APKs and ZIP bundles with split APKs are inspected before building.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        val inspected = requireNotNull(metadata)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(inspected.packageName, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Version ${inspected.versionName} (${inspected.versionCode}) · ${formatBytes(inspected.fileSizeBytes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    "SHA-256 ${inspected.sha256.take(18)}…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (inspected.isBundle) {
                                    Text(
                                        "APK bundle · ${inspected.splitCount} split(s)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            StatusChip("Inspected", Mint)
                        }
                    }

                    if (error != null) {
                        Row(
                            modifier = Modifier.padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.Warning, contentDescription = null, tint = Rose)
                            Text(error.orEmpty(), color = Rose, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    Button(
                        onClick = {
                            apkPicker.launch(
                                arrayOf(
                                    "application/vnd.android.package-archive",
                                    "application/zip",
                                    "application/x-zip-compressed",
                                    "application/octet-stream",
                                ),
                            )
                        },
                        enabled = !inspecting,
                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                    ) {
                        if (inspecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(end = 8.dp).heightIn(max = 18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        Text(if (metadata == null) "Choose APK or bundle" else "Choose a different file")
                    }
                }
            }
        }

        item { SectionTitle("2. Select patches", "Only implemented modules can be included in a build.") }
        if (availablePatches.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = {
                            selectedPatchIds = availablePatches
                                .filter { it.id != "core.asset_overlay" && it.defaultSelected }
                                .map { it.id }
                                .toSet()
                        },
                    ) { Text("Defaults") }
                    TextButton(
                        onClick = {
                            selectedPatchIds = availablePatches
                                .filter { it.id != "core.asset_overlay" }
                                .map { it.id }
                                .toSet()
                        },
                    ) { Text("Select all") }
                    TextButton(onClick = { selectedPatchIds = emptySet() }) { Text("Clear") }
                }
            }
        }
        if (availablePatches.isEmpty()) {
            item {
                Text(
                    "No live patch modules are available for this target yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(availablePatches, key = { it.id }) { patch ->
                SelectablePatchCard(
                    patch = patch,
                    selected = patch.id in selectedPatchIds,
                    onSelectedChange = { selected ->
                        selectedPatchIds = if (selected) selectedPatchIds + patch.id else selectedPatchIds - patch.id
                    },
                )
            }
        }

        if ("core.asset_overlay" in selectedPatchIds) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Asset overlay ZIP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            overlayMetadata?.let {
                                "${it.fileName} · ${it.entryCount} files · ${formatBytes(it.totalSizeBytes)}"
                            } ?: "Choose a ZIP containing replacement files under assets/.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 5.dp),
                        )
                        val inspectedOverlay = overlayMetadata
                        if (inspectedOverlay != null) {
                            Text(
                                inspectedOverlay.entries.take(3).joinToString("\n") { "• $it" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        Button(
                            onClick = {
                                overlayPicker.launch(
                                    arrayOf(
                                        "application/zip",
                                        "application/x-zip-compressed",
                                        "application/octet-stream",
                                    ),
                                )
                            },
                            enabled = !inspectingOverlay,
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        ) {
                            if (inspectingOverlay) {
                                CircularProgressIndicator(
                                    modifier = Modifier.padding(end = 8.dp).heightIn(max = 18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                            Text(if (overlayMetadata == null) "Choose overlay ZIP" else "Choose a different overlay")
                        }
                    }
                }
            }
        }

        if (metadata != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (metadata?.isBundle == true) "3. Build signed APK bundle" else "3. Build signed APK",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${selectedPatchIds.size} patch module(s) selected · ${selectedPermissions.size} permission(s) queued for removal" +
                                if ("core.asset_overlay" in selectedPatchIds) {
                                    " · ${overlayMetadata?.entryCount ?: 0} overlay file(s)"
                                } else {
                                    ""
                                },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        Text(
                            "The output is re-signed with a local key. It may not update over an APK signed by the original developer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        Button(
                            onClick = {
                                val uri = selectedUri ?: return@Button
                                viewModel.startBuild(
                                    uri = uri,
                                    targetId = target.id,
                                    selectedPatchIds = selectedPatchIds,
                                    removedPermissions = selectedPermissions.toSet(),
                                    overlayUri = if ("core.asset_overlay" in selectedPatchIds) overlayUri else null,
                                )
                                onBuildStarted()
                            },
                            enabled = selectedPatchIds.isNotEmpty() &&
                                !inspecting &&
                                (!("core.asset_overlay" in selectedPatchIds) || overlayUri != null),
                            modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                        ) {
                            Icon(Icons.Outlined.Check, contentDescription = null)
                            Text(
                                if (metadata?.isBundle == true) "Build APK bundle" else "Build APK",
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        if (plannedPatches.isNotEmpty()) {
            item { SectionTitle("Roadmap", "These are visible for planning and are not applied yet.") }
            items(plannedPatches, key = { it.id }) { patch -> PatchCard(patch) }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "Use only apps and APKs you are allowed to modify. Review each app's terms and local law.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showPermissions && metadata != null) {
        PermissionDialog(
            metadata = requireNotNull(metadata),
            selected = selectedPermissions,
            onDismiss = { showPermissions = false },
            onConfirm = {
                showPermissions = false
                val uri = selectedUri
                if (uri != null && selectedPatchIds.isNotEmpty() &&
                    (!("core.asset_overlay" in selectedPatchIds) || overlayUri != null)
                ) {
                    viewModel.startBuild(
                        uri = uri,
                        targetId = target.id,
                        selectedPatchIds = selectedPatchIds,
                        removedPermissions = selectedPermissions.toSet(),
                        overlayUri = if ("core.asset_overlay" in selectedPatchIds) overlayUri else null,
                    )
                    onBuildStarted()
                }
            },
        )
    }
}

@Composable
private fun SelectablePatchCard(
    patch: PatchDefinition,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        patch.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    StatusChip(
                        if (patch.isCustom) "Yours" else "Available",
                        if (patch.isCustom) MaterialTheme.colorScheme.primary else Mint,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                Text(
                    patch.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            Checkbox(checked = selected, onCheckedChange = onSelectedChange)
        }
    }
}

@Composable
private fun PermissionDialog(
    metadata: ApkMetadata,
    selected: MutableList<String>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.Warning, contentDescription = null, tint = Amber) },
        title = { Text("Remove permissions") },
        text = {
            Column {
                Text(
                    "Select declarations to strip from AndroidManifest.xml. This can break app features and does not revoke permissions already granted by Android.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (metadata.permissions.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = {
                            selected.clear()
                            selected.addAll(metadata.permissions)
                        }) { Text("Select all") }
                        TextButton(onClick = { selected.clear() }) { Text("Clear") }
                    }
                }
                if (metadata.permissions.isEmpty()) {
                    Text(
                        "This APK declares no permissions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                            .padding(top = 10.dp),
                    ) {
                        items(metadata.permissions) { permission ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = permission in selected,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            if (permission !in selected) selected.add(permission)
                                        } else {
                                            selected.remove(permission)
                                        }
                                    },
                                )
                                Column(modifier = Modifier.padding(start = 4.dp)) {
                                    Text(permissionLabel(permission), style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        permission,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Build with ${selected.size} removed") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun permissionLabel(permission: String): String =
    permission.substringAfterLast('.')
        .split('_')
        .joinToString(" ") { word ->
            word.lowercase().replaceFirstChar { it.titlecase() }
        }
