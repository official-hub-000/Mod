package com.modstudio.app.data

import android.content.Context
import android.net.Uri
import com.modstudio.app.model.CustomModule
import com.modstudio.app.patcher.OverlayPackage
import com.modstudio.app.patcher.ScriptModule
import com.modstudio.app.patcher.ScriptRuntime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/** Persistent storage for user-authored declarative and sandboxed-code modules. */
class CustomModuleStore(context: Context) {
    private val appContext = context.applicationContext
    private val root = File(appContext.filesDir, "modules")
    private val mutex = Mutex()
    private val json = Json {
        ignoreUnknownKeys = false
        encodeDefaults = true
        prettyPrint = true
    }
    private val _modules = MutableStateFlow(loadModules())

    val modules: StateFlow<List<CustomModule>> = _modules

    suspend fun upsert(
        proposed: CustomModule,
        overlaySource: File? = null,
        removeOverlay: Boolean = false,
        scriptSource: String? = null,
        removeScript: Boolean = false,
    ): CustomModule = withContext(Dispatchers.IO) {
        mutex.withLock { upsertLocked(proposed, overlaySource, removeOverlay, scriptSource, removeScript) }
    }

    private fun upsertLocked(
        proposed: CustomModule,
        overlaySource: File?,
        removeOverlay: Boolean,
        scriptSource: String?,
        removeScript: Boolean,
    ): CustomModule {
        proposed.validate()
        val existing = _modules.value.firstOrNull { it.id == proposed.id }
        val directory = directoryFor(proposed.id)
        directory.mkdirs()
        var resolved = proposed.copy(updatedAt = System.currentTimeMillis())

        if (overlaySource != null) {
            require(!removeOverlay) { "Cannot add and remove an overlay in the same save" }
            require(overlaySource.isFile) { "Overlay source is missing" }
            OverlayPackage.open(overlaySource).use { overlay ->
                resolved = resolved.copy(
                    hasAssetOverlay = true,
                    overlayEntryCount = overlay.entryCount,
                    overlayTotalBytes = overlay.totalSizeBytes,
                    overlayFileName = overlaySource.name,
                )
            }
            val temporary = File(directory, "overlay.zip.part")
            val target = File(directory, "overlay.zip")
            if (temporary.exists()) temporary.delete()
            overlaySource.copyTo(temporary, overwrite = true)
            OverlayPackage.open(temporary).close()
            if (target.exists()) target.delete()
            require(temporary.renameTo(target)) { "Could not store module overlay" }
        } else if (removeOverlay || !resolved.hasAssetOverlay) {
            File(directory, "overlay.zip").delete()
            resolved = resolved.copy(
                hasAssetOverlay = false,
                overlayEntryCount = 0,
                overlayTotalBytes = 0L,
                overlayFileName = null,
            )
        } else {
            val existingOverlay = File(directory, "overlay.zip")
            require(existingOverlay.isFile) { "The existing module overlay is missing" }
            OverlayPackage.open(existingOverlay).use { overlay ->
                resolved = resolved.copy(
                    hasAssetOverlay = true,
                    overlayEntryCount = overlay.entryCount,
                    overlayTotalBytes = overlay.totalSizeBytes,
                )
            }
        }

        if (scriptSource != null) {
            require(!removeScript) { "Cannot add and remove a script in the same save" }
            require(scriptSource.isNotBlank()) { "Module script must not be blank" }
            require(scriptSource.toByteArray(Charsets.UTF_8).size <= CustomModule.MAX_SCRIPT_BYTES) {
                "Module script is too large"
            }
            ScriptRuntime.validate(ScriptModule(resolved.id, scriptSource, resolved.scriptApplyToAll))
            val temporary = File(directory, "script.js.part")
            val target = File(directory, "script.js")
            temporary.writeText(scriptSource, Charsets.UTF_8)
            if (target.exists()) target.delete()
            require(temporary.renameTo(target)) { "Could not store module script" }
            resolved = resolved.copy(hasScript = true)
        } else if (removeScript || !resolved.hasScript) {
            File(directory, "script.js").delete()
            resolved = resolved.copy(hasScript = false, scriptApplyToAll = false)
        } else {
            require(File(directory, "script.js").isFile) { "The existing module script is missing" }
            resolved = resolved.copy(hasScript = true)
        }

        require(resolved.permissions.isNotEmpty() || resolved.hasAssetOverlay || resolved.hasScript) {
            "A module needs at least one permission, asset overlay, or code script"
        }
        resolved.validate()
        resolved = resolved.copy(createdAt = existing?.createdAt ?: resolved.createdAt.takeIf { it > 0L } ?: System.currentTimeMillis())

        val metadataTemporary = File(directory, "module.json.part")
        metadataTemporary.writeText(json.encodeToString(resolved), Charsets.UTF_8)
        val metadata = File(directory, "module.json")
        if (metadata.exists()) metadata.delete()
        require(metadataTemporary.renameTo(metadata)) { "Could not store module metadata" }

        val updated = (_modules.value.filterNot { it.id == resolved.id } + resolved)
            .sortedBy { it.name.lowercase() }
        _modules.value = updated
        return resolved
    }

    suspend fun delete(id: String): Boolean = withContext(Dispatchers.IO) {
        mutex.withLock {
            val exists = _modules.value.any { it.id == id }
            if (exists) directoryFor(id).deleteRecursively()
            _modules.value = _modules.value.filterNot { it.id == id }
            exists
        }
    }

    fun overlayFile(module: CustomModule): File? {
        if (!module.hasAssetOverlay) return null
        return File(directoryFor(module.id), "overlay.zip").takeIf { it.isFile }
            ?: error("Module overlay payload is missing")
    }

    fun scriptFor(module: CustomModule): String? {
        if (!module.hasScript) return null
        return File(directoryFor(module.id), "script.js").takeIf { it.isFile }?.readText(Charsets.UTF_8)
            ?: error("Module script payload is missing")
    }

    suspend fun export(module: CustomModule, destination: Uri) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val current = _modules.value.firstOrNull { it.id == module.id }
                ?: error("Module no longer exists")
            val overlay = overlayFile(current)
            val script = scriptFor(current)
            val cacheDirectory = File(appContext.cacheDir, "module-export").apply { mkdirs() }
            val packageFile = File.createTempFile("module-", ".${CustomModuleCodec.PACKAGE_EXTENSION}", cacheDirectory)
            try {
                CustomModuleCodec.encode(current, overlay, script, packageFile)
                appContext.contentResolver.openOutputStream(destination, "wt")?.use { output ->
                    packageFile.inputStream().use { input -> input.copyTo(output) }
                } ?: error("Could not open the module export destination")
            } finally {
                packageFile.delete()
            }
        }
    }

    suspend fun import(source: Uri): CustomModule = withContext(Dispatchers.IO) {
        mutex.withLock {
            val cacheDirectory = File(appContext.cacheDir, "module-import").apply { mkdirs() }
            val packageFile = File.createTempFile("module-", ".${CustomModuleCodec.PACKAGE_EXTENSION}", cacheDirectory)
            val payloadDirectory = File.createTempFile("module-payload-", "", cacheDirectory)
            if (!payloadDirectory.delete() || !payloadDirectory.mkdirs()) {
                error("Could not prepare module import workspace")
            }
            try {
                appContext.contentResolver.openInputStream(source)?.use { input ->
                    packageFile.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Could not open the module package")
                val decoded = CustomModuleCodec.decode(packageFile, payloadDirectory)
                val id = if (_modules.value.any { it.id == decoded.module.id }) {
                    CustomModule.newId()
                } else {
                    decoded.module.id
                }
                upsertLocked(
                    proposed = decoded.module.copy(id = id),
                    overlaySource = decoded.overlayFile,
                    removeOverlay = false,
                    scriptSource = decoded.script,
                    removeScript = false,
                )
            } finally {
                packageFile.delete()
                payloadDirectory.deleteRecursively()
            }
        }
    }

    private fun loadModules(): List<CustomModule> {
        if (!root.isDirectory) return emptyList()
        return root.listFiles().orEmpty()
            .filter { it.isDirectory }
            .mapNotNull { directory ->
                val metadata = File(directory, "module.json")
                if (!metadata.isFile) return@mapNotNull null
                runCatching {
                    json.decodeFromString<CustomModule>(metadata.readText(Charsets.UTF_8))
                        .also { module ->
                            module.validate()
                            if (module.hasAssetOverlay && !File(directory, "overlay.zip").isFile) {
                                error("Module overlay payload is missing")
                            }
                            if (module.hasScript && !File(directory, "script.js").isFile) {
                                error("Module script payload is missing")
                            }
                        }
                }.getOrNull()
            }
            .sortedBy { it.name.lowercase() }
    }

    private fun directoryFor(id: String): File {
        require(CustomModule.ID_REGEX.matches(id)) { "Invalid module id" }
        return File(root, id)
    }
}
