package com.modstudio.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.modstudio.app.StudioViewModel
import com.modstudio.app.model.ApkMetadata
import com.modstudio.app.model.OverlayMetadata
import com.modstudio.app.model.ScriptTestResult
import com.modstudio.app.ui.components.SectionTitle
import com.modstudio.app.ui.components.formatBytes
import com.modstudio.app.ui.theme.Mint
import com.modstudio.app.ui.theme.Rose
import kotlinx.coroutines.launch

private val STARTER_SCRIPT = """
    function apply(api) {
      // This runs against a temporary copy of the APK during a build.
      // Uncomment an example, or use the API reference below.

      // var name = "assets/config.json";
      // if (api.has(name)) {
      //   api.replaceText(name, '"debug":false', '"debug":true', true);
      // }

      // api.writeText("assets/my-module.txt", "Hello from my module!\n");
    }
""".trimIndent()

private val SCRIPT_TEMPLATES = listOf(
    "Starter" to STARTER_SCRIPT,
    "Replace text in an entry" to """
        function apply(api) {
          var entry = "assets/config.json";
          if (api.has(entry)) {
            api.replaceText(entry, '"debug":false', '"debug":true', true);
          }
        }
    """.trimIndent(),
    "Add an asset" to """
        function apply(api) {
          api.writeText("assets/my-module.txt", "Created by my code module.\n");
        }
    """.trimIndent(),
    "Patch a DEX string (same length)" to """
        function apply(api) {
          var dex = "classes.dex";
          if (api.has(dex)) {
            // Keep both strings the same UTF-8 byte length unless you also
            // update the DEX string-data length prefix and all offsets.
            api.replaceText(dex, "old.string", "new.string", true);
          }
        }
    """.trimIndent(),
    "Delete an entry" to """
        function apply(api) {
          api.delete("assets/unwanted-file.bin");
        }
    """.trimIndent(),
)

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

    var tab by remember { mutableIntStateOf(0) }
    var name by remember(moduleId) { mutableStateOf(existing?.name.orEmpty()) }
    var description by remember(moduleId) { mutableStateOf(existing?.description.orEmpty()) }
    var permissionsText by remember(moduleId) {
        mutableStateOf(existing?.permissions?.joinToString("\n").orEmpty())
    }
    var hasOverlay by remember(moduleId) { mutableStateOf(existing?.hasAssetOverlay == true) }
    var overlayUri by remember(moduleId) { mutableStateOf<Uri?>(null) }
    var overlayMetadata by remember(moduleId) { mutableStateOf<OverlayMetadata?>(null) }
    var hasScript by remember(moduleId) { mutableStateOf(existing?.hasScript == true) }
    var script by remember(moduleId) { mutableStateOf("") }
    var scriptTouched by remember(moduleId) { mutableStateOf(false) }
    var scriptApplyToAll by remember(moduleId) { mutableStateOf(existing?.scriptApplyToAll == true) }
    var templatesOpen by remember { mutableStateOf(false) }
    var showApiReference by remember(moduleId) { mutableStateOf(false) }
    var scriptMessage by remember(moduleId) { mutableStateOf<String?>(null) }
    var scriptTestResult by remember(moduleId) { mutableStateOf<ScriptTestResult?>(null) }
    var inspectingOverlay by remember { mutableStateOf(false) }
    var inspectingApk by remember { mutableStateOf(false) }
    var checkingScript by remember { mutableStateOf(false) }
    var testingScript by remember { mutableStateOf(false) }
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
            scriptApplyToAll = existing.scriptApplyToAll
            selectedPermissions.clear()
            selectedPermissions.addAll(existing.permissions)
            if (existing.hasScript && !scriptTouched) {
                script = viewModel.loadCustomModuleScript(existing.id).orEmpty()
            }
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
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    viewModel.inspectApk(uri)
                }.onSuccess { metadata ->
                    permissionSource = metadata
                    selectedPermissions.clear()
                    selectedPermissions.addAll(
                        permissionsText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList(),
                    )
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
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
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

    val scriptPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            error = null
            scriptMessage = null
            scope.launch {
                runCatching { viewModel.importScript(uri) }.onSuccess { source ->
                    script = source
                    scriptTouched = true
                    hasScript = true
                    tab = 3
                    scriptMessage = "Imported script. Test it against an APK before saving."
                }.onFailure { failure ->
                    error = failure.message ?: "Could not import script"
                }
            }
        }
    }

    val scriptExportPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/javascript"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching { viewModel.exportScript(script, uri) }.onSuccess {
                    scriptMessage = "Exported module.js"
                }.onFailure { failure ->
                    error = failure.message ?: "Could not export script"
                }
            }
        }
    }

    val scriptTestPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            testingScript = true
            error = null
            scriptMessage = null
            scriptTestResult = null
            scope.launch {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    viewModel.testScript(script, uri)
                }.onSuccess { result ->
                    scriptTestResult = result
                    scriptMessage = if (result.changeCount == 0) {
                        "Script ran successfully and made no entry changes."
                    } else {
                        "Script ran successfully: ${result.changeCount} change(s)."
                    }
                }.onFailure { failure ->
                    error = failure.message ?: "Script test failed"
                }
                testingScript = false
            }
        }
    }

    val parsedPermissions = permissionsText
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toList()
    val canSave = name.isNotBlank() &&
        (parsedPermissions.isNotEmpty() || hasOverlay || (hasScript && script.isNotBlank())) &&
        (!hasOverlay || overlayUri != null || existing?.hasAssetOverlay == true) &&
        (!hasScript || script.isNotBlank()) &&
        !saving && !testingScript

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
                        "Combine no-code changes with full APK code control.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            TabRow(selectedTabIndex = tab) {
                listOf("Details", "Permissions", "Assets", "Code").forEachIndexed { index, title ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) })
                }
            }
        }

        if (tab == 0) {
            item { SectionTitle("Module details") }
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Name") },
                    placeholder = { Text("Example: My app behavior remix") },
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
                    minLines = 3,
                    maxLines = 6,
                    shape = MaterialTheme.shapes.large,
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Module operations", fontWeight = FontWeight.SemiBold)
                        Text(
                            buildList {
                                if (parsedPermissions.isNotEmpty()) add("${parsedPermissions.size} permission removal(s)")
                                if (hasOverlay) add("asset overlay")
                                if (hasScript) add("JavaScript APK rewriter")
                            }.ifEmpty { listOf("Nothing selected yet") }.joinToString(" · "),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            "Code modules run after permission patches. Asset overlays are applied last. " +
                                "Mod Studio then re-signs the APK with your local key.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (tab == 1) {
            item {
                SectionTitle(
                    "Permissions",
                    "One fully qualified permission per line. Missing permissions are skipped on other apps.",
                )
            }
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
                    minLines = 6,
                    maxLines = 14,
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
        }

        if (tab == 2) {
            item { SectionTitle("Asset overlay", "Package replacement files in a ZIP. Use code modules for DEX, resources, and manifest edits.") }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = hasOverlay,
                                onCheckedChange = { checked ->
                                    hasOverlay = checked
                                    if (!checked) {
                                        overlayUri = null
                                        overlayMetadata = null
                                    }
                                },
                            )
                            Column(modifier = Modifier.padding(start = 8.dp)) {
                                Text("Include an asset overlay", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Turning this off removes the stored overlay when you save.",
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
        }

        if (tab == 3) {
            item {
                SectionTitle(
                    "Code module",
                    "JavaScript runs locally in a restricted Rhino sandbox. Review imported scripts; a bad edit can make an APK unusable.",
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = hasScript,
                                onCheckedChange = { checked ->
                                    hasScript = checked
                                    if (checked && script.isBlank()) script = STARTER_SCRIPT
                                    if (!checked) scriptApplyToAll = false
                                },
                            )
                            Column(modifier = Modifier.padding(start = 8.dp)) {
                                Text("Include an APK rewrite script", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Inspect, replace, add, rename, or delete any APK entry except regenerated signature files.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (hasScript) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = scriptApplyToAll,
                                    onCheckedChange = { scriptApplyToAll = it },
                                )
                                Text("Also run on every split in an .apks bundle")
                            }
                        }
                    }
                }
            }

            if (hasScript) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                checkingScript = true
                                error = null
                                scriptMessage = null
                                scope.launch {
                                    runCatching { viewModel.validateScript(script) }.onSuccess {
                                        scriptMessage = "Syntax OK. The build will call apply(api)."
                                    }.onFailure { failure ->
                                        error = failure.message ?: "Script check failed"
                                    }
                                    checkingScript = false
                                }
                            },
                            enabled = script.isNotBlank() && !checkingScript && !testingScript,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (checkingScript) "Checking…" else "Check")
                        }
                        OutlinedButton(
                            onClick = {
                                scriptTestPicker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream"))
                            },
                            enabled = script.isNotBlank() && !testingScript && !checkingScript,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(if (testingScript) "Testing…" else "Test on APK")
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                scriptPicker.launch(arrayOf("text/javascript", "application/javascript", "text/plain", "application/octet-stream"))
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text("Import .js") }
                        OutlinedButton(
                            onClick = { scriptExportPicker.launch("module.js") },
                            enabled = script.isNotBlank(),
                            modifier = Modifier.weight(1f),
                        ) { Text("Export .js") }
                    }
                }
                item {
                    Box {
                        OutlinedButton(onClick = { templatesOpen = true }) { Text("Insert template") }
                        DropdownMenu(expanded = templatesOpen, onDismissRequest = { templatesOpen = false }) {
                            SCRIPT_TEMPLATES.forEach { (title, source) ->
                                DropdownMenuItem(
                                    text = { Text(title) },
                                    onClick = {
                                        script = source
                                        scriptTouched = true
                                        templatesOpen = false
                                        scriptMessage = null
                                        scriptTestResult = null
                                    },
                                )
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = script,
                        onValueChange = {
                            if (it.length <= 512 * 1024) {
                                script = it
                                scriptTouched = true
                                scriptMessage = null
                                scriptTestResult = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 340.dp),
                        label = { Text("module.js") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        shape = MaterialTheme.shapes.large,
                    )
                }
                item {
                    TextButton(onClick = { showApiReference = !showApiReference }) {
                        Text(if (showApiReference) "Hide API reference" else "Show API reference")
                    }
                }
                if (showApiReference) {
                    item { ScriptApiReference() }
                }
                scriptTestResult?.let { result ->
                    item { ScriptTestResultCard(result) }
                }
                scriptMessage?.let { message ->
                    item {
                        Text(message, color = Mint, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        error?.let { message ->
            item {
                Text(message, color = Rose, style = MaterialTheme.typography.bodyMedium)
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
                                hasScript = hasScript,
                                script = script.takeIf { hasScript },
                                scriptApplyToAll = scriptApplyToAll && hasScript,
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
                "Code modules are build-time tools, not injected runtime plugins. They rewrite the APK before it is signed. " +
                    "Scripts have a 256 KiB source limit, 250,000 instruction budget, and 256 MiB entry/change limits.",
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

@Composable
private fun ScriptApiReference() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("function apply(api)", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Text(
                """
                Entries
                api.list() → all entry names
                api.has(name) → boolean
                api.info(name) → {size, compressedSize, method, crc}
                api.readText(name) / api.readBase64(name)
                api.writeText(name, text) / api.writeBase64(name, base64)
                api.addText(name, text) / api.addBase64(name, base64)
                api.delete(name) / api.rename(from, to) / api.copy(from, to)

                Search and patch
                api.replaceText(name, search, replacement, replaceAll)
                api.replaceHex(name, searchHex, replacementHex, replaceAll)
                api.findHex(name, searchHex) → byte offsets

                Conversion and hashing
                api.textToHex(text) / api.hexToText(hex)
                api.hexToBase64(hex) / api.base64ToHex(base64)
                api.sha256(name) / api.apiVersion()

                write and add both create or replace an entry. Hex strings may contain spaces.
                No Java classes, reflection, filesystem, network, or Android APIs are exposed.
                """.trimIndent(),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            )
        }
    }
}

@Composable
private fun ScriptTestResultCard(result: ScriptTestResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Dry run passed", fontWeight = FontWeight.Bold, color = Mint)
            Text("${result.packageName} ${result.versionName} · ${result.entryCount} entries inspected")
            ScriptChangeList("Modified", result.modified)
            ScriptChangeList("Added", result.added)
            ScriptChangeList("Removed", result.removed)
            if (result.changeCount == 0) Text("No entries changed.")
        }
    }
}

@Composable
private fun ScriptChangeList(label: String, entries: List<String>) {
    if (entries.isEmpty()) return
    Text("$label (${entries.size})", fontWeight = FontWeight.SemiBold)
    entries.take(20).forEach { entry ->
        Text(entry, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
    }
    if (entries.size > 20) {
        Text("…and ${entries.size - 20} more", style = MaterialTheme.typography.bodySmall)
    }
}
