package com.modstudio.app.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.modstudio.app.data.FacebookPatchCatalog
import com.modstudio.app.model.ApkMetadata
import com.modstudio.app.model.CustomModule
import com.modstudio.app.model.OverlayMetadata
import com.modstudio.app.model.PatchDefinition
import com.modstudio.app.model.PatchJob
import com.modstudio.app.model.PatchJobStatus
import com.modstudio.app.model.PatchStatus
import com.modstudio.app.model.ScriptTestResult
import com.modstudio.app.patcher.ApkInputValidator
import com.modstudio.app.patcher.ApkInspector
import com.modstudio.app.patcher.ApkPatchRunner
import com.modstudio.app.patcher.FacebookPatchRunner
import com.modstudio.app.patcher.FileHasher
import com.modstudio.app.patcher.OverlayMerger
import com.modstudio.app.patcher.OverlayPackage
import com.modstudio.app.patcher.SigningIdentityStore
import com.modstudio.app.patcher.ScriptApkState
import com.modstudio.app.patcher.ScriptModule
import com.modstudio.app.patcher.ScriptRuntime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class StudioRepository(context: Context) {

    private val appContext = context.applicationContext
    private val jobStore = JobStore(appContext)
    private val customModuleStore = CustomModuleStore(appContext)
    private val runner = ApkPatchRunner(
        signingIdentityStore = SigningIdentityStore(appContext.filesDir),
        facebookPatchRunner = FacebookPatchRunner(appContext),
    )
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()
    // Morphe keeps the active PatcherContext in a process-global slot, so Facebook builds must not
    // execute concurrently. Universal APK rewrites do not use Morphe and can still run in parallel.
    private val facebookBuildMutex = Mutex()

    init {
        cleanupStaleBuildFiles()
    }

    val jobs: StateFlow<List<PatchJob>> = jobStore.jobs
    val customModules: StateFlow<List<CustomModule>> = customModuleStore.modules
    val customPatches: StateFlow<List<PatchDefinition>> = customModules
        .map { modules -> modules.map { it.toPatchDefinition() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    suspend fun saveCustomModule(
        existingId: String?,
        name: String,
        description: String,
        permissions: List<String>,
        hasAssetOverlay: Boolean,
        overlayUri: Uri?,
        hasScript: Boolean,
        script: String?,
        scriptApplyToAll: Boolean,
    ): CustomModule = withContext(Dispatchers.IO) {
        val existing = existingId?.let { id -> customModuleStore.modules.value.firstOrNull { it.id == id } }
        val id = existing?.id ?: CustomModule.newId()
        var overlaySource: File? = null
        try {
            if (overlayUri != null) {
                validateProviderSize(overlayUri, OverlayPackage.MAX_TOTAL_BYTES, "Module overlay")
                overlaySource = File.createTempFile("module-overlay-", ".zip", appContext.cacheDir)
                copyUriToFile(overlayUri, overlaySource, OverlayPackage.MAX_TOTAL_BYTES, "Module overlay")
                OverlayPackage.open(overlaySource).close()
            }
            require(overlayUri == null || hasAssetOverlay) {
                "Enable the asset overlay before choosing a replacement"
            }
            val includeOverlay = hasAssetOverlay && (overlayUri != null || existing?.hasAssetOverlay == true)
            require(!includeOverlay || overlayUri != null || existing?.hasAssetOverlay == true) {
                "Choose an overlay ZIP to include"
            }
            val includeScript = hasScript && (script != null || existing?.hasScript == true)
            require(!hasScript || includeScript) { "Enter a code script to include" }
            val overlayMetadata = overlaySource?.let { file ->
                OverlayPackage.open(file).use { overlay ->
                    Triple(overlay.entryCount, overlay.totalSizeBytes, queryDisplayName(requireNotNull(overlayUri)) ?: file.name)
                }
            } ?: existing?.takeIf { includeOverlay && it.hasAssetOverlay }?.let {
                Triple(it.overlayEntryCount, it.overlayTotalBytes, it.overlayFileName)
            }
            val module = CustomModule(
                id = id,
                name = name.trim(),
                description = description.trim(),
                permissions = permissions.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
                hasAssetOverlay = includeOverlay,
                hasScript = includeScript,
                scriptApplyToAll = includeScript && scriptApplyToAll,
                overlayEntryCount = overlayMetadata?.first ?: 0,
                overlayTotalBytes = overlayMetadata?.second ?: 0L,
                overlayFileName = overlayMetadata?.third,
                createdAt = existing?.createdAt ?: 0L,
            )
            customModuleStore.upsert(
                proposed = module,
                overlaySource = overlaySource,
                removeOverlay = !includeOverlay,
                scriptSource = script,
                removeScript = !includeScript,
            )
        } finally {
            overlaySource?.delete()
        }
    }

    suspend fun importCustomModule(uri: Uri): CustomModule = customModuleStore.import(uri)

    suspend fun exportCustomModule(id: String, uri: Uri) {
        val module = customModuleStore.modules.value.firstOrNull { it.id == id }
            ?: error("Module no longer exists")
        customModuleStore.export(module, uri)
    }

    suspend fun deleteCustomModule(id: String): Boolean = customModuleStore.delete(id)

    suspend fun loadCustomModuleScript(id: String): String? = withContext(Dispatchers.IO) {
        val module = customModuleStore.modules.value.firstOrNull { it.id == id }
            ?: error("Module no longer exists")
        customModuleStore.scriptFor(module)
    }

    suspend fun validateCustomModuleScript(source: String) = withContext(Dispatchers.IO) {
        ScriptRuntime.validate(ScriptModule("custom.script_check", source))
    }

    suspend fun importScript(source: Uri): String = withContext(Dispatchers.IO) {
        val bytes = appContext.contentResolver.openInputStream(source)?.use { input ->
            val buffer = ByteArray(CustomModule.MAX_SCRIPT_BYTES + 1)
            var total = 0
            while (total < buffer.size) {
                val read = input.read(buffer, total, buffer.size - total)
                if (read < 0) break
                if (read == 0) continue
                total += read
            }
            require(total <= CustomModule.MAX_SCRIPT_BYTES) { "Script must be at most 256 KiB" }
            buffer.copyOf(total)
        } ?: error("Could not open the script")
        bytes.toString(Charsets.UTF_8).also {
            ScriptRuntime.validate(ScriptModule("custom.script_check", it))
        }
    }

    suspend fun exportScript(source: String, destination: Uri) = withContext(Dispatchers.IO) {
        require(source.toByteArray(Charsets.UTF_8).size <= CustomModule.MAX_SCRIPT_BYTES) {
            "Script must be at most 256 KiB"
        }
        appContext.contentResolver.openOutputStream(destination, "wt")?.use { output ->
            output.write(source.toByteArray(Charsets.UTF_8))
        } ?: error("Could not open the script export destination")
    }

    suspend fun testScript(source: String, apkUri: Uri): ScriptTestResult = withContext(Dispatchers.IO) {
        val directory = File(appContext.cacheDir, "script-tests").apply { mkdirs() }
        val temporary = File.createTempFile("script-test-", ".apk", directory)
        try {
            validateProviderSize(apkUri, ApkInputValidator.MAX_APK_BYTES, "APK")
            copyUriToFile(apkUri, temporary, ApkInputValidator.MAX_APK_BYTES, "APK")
            val metadata = ApkInspector.inspect(temporary) { ensureActive() }
            require(!metadata.isBundle) { "Choose a single APK for a script test, not an .apks bundle" }
            ScriptApkState.open(
                source = temporary,
                modules = listOf(ScriptModule("custom.script_test", source)),
                checkCancelled = { ensureActive() },
            ).use { state ->
                ScriptTestResult(
                    packageName = metadata.packageName,
                    versionName = metadata.versionName,
                    entryCount = state.entryNames.size,
                    modified = state.modifiedEntryNames(),
                    added = state.addedEntryNames(),
                    removed = state.deletedEntryNames(),
                )
            }
        } finally {
            temporary.delete()
        }
    }

    suspend fun inspectUri(uri: Uri): ApkMetadata = withContext(Dispatchers.IO) {
        val directory = File(appContext.cacheDir, "inspection").apply { mkdirs() }
        val temporary = File.createTempFile("inspect-", ".apk", directory)
        try {
            validateProviderSize(uri, ApkInputValidator.MAX_APK_BYTES, "APK")
            copyUriToFile(uri, temporary, ApkInputValidator.MAX_APK_BYTES, "APK")
            ApkInspector.inspect(temporary) { ensureActive() }
        } finally {
            temporary.delete()
        }
    }

    suspend fun inspectOverlayUri(uri: Uri): OverlayMetadata = withContext(Dispatchers.IO) {
        val directory = File(appContext.cacheDir, "inspection").apply { mkdirs() }
        val temporary = File.createTempFile("overlay-", ".zip", directory)
        try {
            validateProviderSize(uri, OverlayPackage.MAX_TOTAL_BYTES, "Overlay ZIP")
            copyUriToFile(uri, temporary, OverlayPackage.MAX_TOTAL_BYTES, "Overlay ZIP")
            OverlayPackage.open(temporary) { ensureActive() }.use { overlay ->
                OverlayMetadata(
                    fileName = queryDisplayName(uri) ?: temporary.name,
                    entryCount = overlay.entryCount,
                    totalSizeBytes = overlay.totalSizeBytes,
                    entries = overlay.entries.map { it.name },
                )
            }
        } finally {
            temporary.delete()
        }
    }

    fun startBuild(
        uri: Uri,
        targetId: String,
        selectedPatchIds: Set<String>,
        removedPermissions: Set<String>,
        overlayUri: Uri? = null,
    ): String {
        val id = UUID.randomUUID().toString()
        val selectedCustomModules = customModuleStore.modules.value.filter { it.id in selectedPatchIds }
        val customModuleIds = selectedCustomModules.mapTo(mutableSetOf()) { it.id }
        val now = System.currentTimeMillis()
        val initialJob = PatchJob(
            id = id,
            targetId = targetId,
            sourceFileName = queryDisplayName(uri) ?: "app.apk",
            packageName = "pending",
            versionName = "pending",
            versionCode = 0L,
            patchIds = selectedPatchIds.sorted(),
            removedPermissions = removedPermissions.sorted(),
            overlayName = overlayUri?.let { queryDisplayName(it) ?: "overlay.zip" },
            status = PatchJobStatus.Queued,
            progress = 0,
            message = "Waiting for APK import",
            createdAt = now,
        )
        runBlocking { jobStore.upsert(initialJob) }

        val job = scope.launch {
            var input: File? = null
            var overlayInput: File? = null
            var mergedOverlayFile: File? = null
            try {
                val inputFile = File(appContext.filesDir, "inputs/$id.apk").apply {
                    parentFile?.mkdirs()
                }
                input = inputFile
                update(initialJob.copy(status = PatchJobStatus.Inspecting, progress = 3, message = "Importing APK or bundle"))
                validateProviderSize(uri, ApkInputValidator.MAX_APK_BYTES, "APK")
                copyUriToFile(uri, inputFile, ApkInputValidator.MAX_APK_BYTES, "APK")

                val metadata = ApkInspector.inspect(inputFile) { ensureActive() }
                update(
                    initialJob.copy(
                        packageName = metadata.packageName,
                        versionName = metadata.versionName,
                        versionCode = metadata.versionCode,
                        status = PatchJobStatus.Inspecting,
                        progress = 10,
                        message = "Inspected ${metadata.packageName} ${metadata.versionName}",
                    ),
                )

                var overlayExpandedBytes = 0L
                if (overlayUri != null) {
                    val overlayFile = File(appContext.filesDir, "inputs/$id.overlay.zip").apply {
                        parentFile?.mkdirs()
                    }
                    overlayInput = overlayFile
                    update(
                        (jobStore.jobs.value.firstOrNull { it.id == id } ?: initialJob).copy(
                            status = PatchJobStatus.Inspecting,
                            progress = 12,
                            message = "Importing asset overlay",
                        ),
                    )
                    validateProviderSize(overlayUri, OverlayPackage.MAX_TOTAL_BYTES, "Overlay ZIP")
                    copyUriToFile(overlayUri, overlayFile, OverlayPackage.MAX_TOTAL_BYTES, "Overlay ZIP")
                    val overlayMetadata = OverlayPackage.open(overlayFile) { ensureActive() }.use { overlay ->
                        overlayExpandedBytes = overlay.totalSizeBytes
                        OverlayMetadata(
                            fileName = queryDisplayName(overlayUri) ?: overlayFile.name,
                            entryCount = overlay.entryCount,
                            totalSizeBytes = overlay.totalSizeBytes,
                            entries = overlay.entries.map { it.name },
                        )
                    }
                    update(
                        (jobStore.jobs.value.firstOrNull { it.id == id } ?: initialJob).copy(
                            status = PatchJobStatus.Inspecting,
                            progress = 15,
                            message = "Validated ${overlayMetadata.entryCount} overlay files",
                            overlayName = overlayMetadata.fileName,
                            overlayEntries = overlayMetadata.entryCount,
                        ),
                    )
                }

                validateRequest(
                    targetId = targetId,
                    selectedPatchIds = selectedPatchIds,
                    removedPermissions = removedPermissions,
                    metadata = metadata,
                    hasOverlay = overlayUri != null,
                    customModules = selectedCustomModules,
                )

                val declaredPermissions = metadata.permissions.toSet()
                val applicableCustomPermissions = selectedCustomModules
                    .flatMap { it.permissions }
                    .toSet()
                    .intersect(declaredPermissions)
                val customOverlayFiles = selectedCustomModules.mapNotNull { customModuleStore.overlayFile(it) }
                val scriptModules = selectedCustomModules.filter { it.hasScript }.map { module ->
                    ScriptModule(
                        id = module.id,
                        source = requireNotNull(customModuleStore.scriptFor(module)) {
                            "Module script payload is missing"
                        },
                        applyToAll = module.scriptApplyToAll,
                    )
                }
                val overlaySources = listOfNotNull(overlayInput) + customOverlayFiles
                val effectiveOverlayFile = when (overlaySources.size) {
                    0 -> null
                    1 -> overlaySources.first()
                    else -> File(appContext.cacheDir, "merged-overlay-$id.zip").also { merged ->
                        mergedOverlayFile = merged
                        OverlayMerger.merge(overlaySources, merged) { ensureActive() }
                    }
                }
                if (effectiveOverlayFile != null) {
                    overlayExpandedBytes = OverlayPackage.open(effectiveOverlayFile) { ensureActive() }.use { overlay ->
                        overlay.totalSizeBytes
                    }
                }

                val effectivePatchIds = (selectedPatchIds - customModuleIds).toMutableSet()
                if (applicableCustomPermissions.isNotEmpty()) effectivePatchIds += "core.permissions"
                if (effectiveOverlayFile != null) effectivePatchIds += "core.asset_overlay"
                check(effectivePatchIds.isNotEmpty() || scriptModules.isNotEmpty()) {
                    "The selected custom modules do not change this APK"
                }

                val outputName = buildString {
                    append(metadata.packageName.replace(Regex("[^A-Za-z0-9._-]"), "_"))
                    append('-')
                    append(metadata.versionName.replace(Regex("[^A-Za-z0-9._-]"), "_"))
                    append(if (metadata.isBundle) "-modstudio.apks" else "-modstudio.apk")
                }
                val output = File(appContext.filesDir, "outputs/$id/$outputName")
                val usesFacebookModules = selectedPatchIds.any(FacebookPatchCatalog::isFacebookPatchId)
                val scratchBytes = if (usesFacebookModules) 512L * 1024L * 1024L else 16L * 1024L * 1024L
                val scriptChangeBudget = if (scriptModules.isNotEmpty()) 256L * 1024L * 1024L else 0L
                val estimatedOutputBytes = inputFile.length() + overlayExpandedBytes + scratchBytes + scriptChangeBudget
                val workingCopies = when {
                    usesFacebookModules && metadata.isBundle -> 4L
                    usesFacebookModules -> 3L
                    metadata.isBundle -> 4L
                    else -> 2L
                }
                val requiredBytes = inputFile.length() + overlaySources.sumOf { it.length() } +
                    estimatedOutputBytes * workingCopies + 32L * 1024L * 1024L
                check(appContext.filesDir.usableSpace > requiredBytes + requiredBytes / 4) {
                    "Not enough free storage for the input, overlay, unpacking workspace, unsigned APK, and signed output"
                }

                update(
                    (jobStore.jobs.value.firstOrNull { it.id == id } ?: initialJob).copy(
                        status = PatchJobStatus.Patching,
                        progress = 20,
                        message = "Applying patches",
                        overlayName = when {
                            effectiveOverlayFile == null -> null
                            customOverlayFiles.isNotEmpty() && overlayInput != null -> "Merged overlays"
                            customOverlayFiles.isNotEmpty() -> "${customOverlayFiles.size} custom overlay(s)"
                            else -> queryDisplayName(overlayUri!!)
                        },
                    ),
                )

                suspend fun runSelectedPatches() {
                    runner.run(
                        source = inputFile,
                        metadata = metadata,
                        selectedPatchIds = effectivePatchIds,
                        removedPermissions = removedPermissions + applicableCustomPermissions,
                        overlayFile = effectiveOverlayFile,
                        output = output,
                        provenancePatchIds = selectedPatchIds,
                        scriptModules = scriptModules,
                        checkCancelled = { ensureActive() },
                    ) { stage, percent ->
                        runBlocking {
                            val current = jobStore.jobs.value.firstOrNull { it.id == id } ?: initialJob
                            if (current.status == PatchJobStatus.Cancelled) return@runBlocking
                            if (current.progress == percent && current.message == stage) return@runBlocking
                            update(
                                current.copy(
                                    status = if (percent >= 85) PatchJobStatus.Signing else PatchJobStatus.Patching,
                                    progress = percent,
                                    message = stage,
                                ),
                            )
                        }
                    }
                }
                if (usesFacebookModules) {
                    facebookBuildMutex.withLock { runSelectedPatches() }
                } else {
                    runSelectedPatches()
                }

                val current = jobStore.jobs.value.firstOrNull { it.id == id } ?: initialJob
                val outputHash = FileHasher.sha256(output) { ensureActive() }
                update(
                    current.copy(
                        status = PatchJobStatus.Completed,
                        progress = 100,
                        message = "Signed and verified",
                        completedAt = System.currentTimeMillis(),
                        outputPath = output.canonicalPath,
                        outputSha256 = outputHash,
                    ),
                )
            } catch (cancelled: CancellationException) {
                val current = jobStore.jobs.value.firstOrNull { it.id == id } ?: initialJob
                update(
                    current.copy(
                        status = PatchJobStatus.Cancelled,
                        message = "Cancelled",
                        completedAt = System.currentTimeMillis(),
                    ),
                )
                throw cancelled
            } catch (error: Exception) {
                val current = jobStore.jobs.value.firstOrNull { it.id == id } ?: initialJob
                update(
                    current.copy(
                        status = PatchJobStatus.Failed,
                        message = "Build failed",
                        error = error.message ?: error.javaClass.simpleName,
                        completedAt = System.currentTimeMillis(),
                    ),
                )
            } finally {
                input?.delete()
                overlayInput?.delete()
                mergedOverlayFile?.delete()
                activeJobs.remove(id)
            }
        }

        activeJobs[id] = job
        if (job.isCompleted) activeJobs.remove(id, job)
        return id
    }

    fun cancelJob(id: String) {
        activeJobs.remove(id)?.cancel()
        runBlocking {
            val current = jobStore.jobs.value.firstOrNull { it.id == id } ?: return@runBlocking
            if (current.isActive) {
                jobStore.upsert(
                    current.copy(
                        status = PatchJobStatus.Cancelled,
                        message = "Cancelled",
                        completedAt = System.currentTimeMillis(),
                    ),
                )
            }
        }
    }

    fun deleteJob(id: String) {
        cancelJob(id)
        runBlocking {
            val job = jobStore.jobs.value.firstOrNull { it.id == id }
            job?.outputPath?.let { File(it).delete() }
            jobStore.remove(id)
        }
    }

    fun clearFinished() {
        runBlocking {
            jobStore.jobs.value
                .filterNot { it.isActive }
                .forEach { job -> job.outputPath?.let { File(it).delete() } }
            jobStore.clearFinished()
        }
    }

    private suspend fun update(job: PatchJob) {
        jobStore.upsert(job)
    }

    private fun cleanupStaleBuildFiles() {
        File(appContext.filesDir, "inputs").listFiles()?.forEach { it.delete() }
        File(appContext.filesDir, "outputs").walkTopDown()
            .filter { it.isFile && it.name.endsWith(".unsigned.apk") }
            .forEach { it.delete() }
    }

    private fun validateRequest(
        targetId: String,
        selectedPatchIds: Set<String>,
        removedPermissions: Set<String>,
        metadata: ApkMetadata,
        hasOverlay: Boolean,
        customModules: List<CustomModule>,
    ) {
        val target = BuiltInCatalog.target(targetId) ?: error("Unknown target app")
        check(target.accepts(metadata.packageName)) {
            "${metadata.packageName} does not match ${target.name}. Expected ${target.packageNames.joinToString()}."
        }

        check(selectedPatchIds.isNotEmpty()) { "Select at least one patch" }
        val supported = BuiltInCatalog.patchesFor(targetId)
            .filter { it.status == PatchStatus.Available }
            .map { it.id }
            .toSet()
        val customIds = customModules.mapTo(mutableSetOf()) { it.id }
        val unsupported = selectedPatchIds - supported - customIds
        check(unsupported.isEmpty()) {
            "These patches are not implemented yet: ${unsupported.joinToString()}"
        }
        val missingCustomModules = selectedPatchIds.filter { it.startsWith("custom.") } - customIds
        check(missingCustomModules.isEmpty()) {
            "Selected custom modules no longer exist: ${missingCustomModules.joinToString()}"
        }
        if (selectedPatchIds.any(FacebookPatchCatalog::isFacebookPatchId)) {
            check(targetId == "facebook" && metadata.packageName == "com.facebook.katana") {
                "Facebook modules can only be used with the Facebook target"
            }
            check(
                metadata.versionName == FacebookPatchCatalog.FACEBOOK_VERSION &&
                    metadata.versionCode == FacebookPatchCatalog.FACEBOOK_VERSION_CODE,
            ) {
                "Facebook modules support only ${FacebookPatchCatalog.FACEBOOK_VERSION} build ${FacebookPatchCatalog.FACEBOOK_VERSION_CODE}"
            }
        }

        check(removedPermissions.isEmpty() || "core.permissions" in selectedPatchIds) {
            "Select the permission remover when permissions are queued for removal"
        }
        val undeclared = removedPermissions - metadata.permissions.toSet()
        check(undeclared.isEmpty()) {
            "Selected permissions are not declared by this APK: ${undeclared.joinToString()}"
        }

        check(("core.asset_overlay" in selectedPatchIds) == hasOverlay) {
            "Select the asset overlay patch exactly when an overlay ZIP is provided"
        }
    }

    private fun validateProviderSize(uri: Uri, maxBytes: Long, label: String) {
        val size = querySize(uri) ?: return
        if (size > 0) {
            require(size <= maxBytes) { "$label is larger than the safety limit" }
            check(appContext.cacheDir.usableSpace > size + 32L * 1024L * 1024L) {
                "Not enough free space to import $label"
            }
        }
    }

    private fun querySize(uri: Uri): Long? {
        val projection = arrayOf(OpenableColumns.SIZE)
        return runCatching {
            appContext.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (index >= 0 && !cursor.isNull(index)) cursor.getLong(index) else null
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private suspend fun copyUriToFile(
        uri: Uri,
        destination: File,
        maxBytes: Long,
        label: String,
    ) {
        val input = appContext.contentResolver.openInputStream(uri)
            ?: error("Could not open the selected $label")
        input.use { source ->
            destination.outputStream().use { output ->
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = source.read(buffer)
                    if (read < 0) break
                    if (read == 0) continue
                    total += read
                    require(total <= maxBytes) { "$label is larger than the safety limit" }
                    output.write(buffer, 0, read)
                }
            }
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
        return runCatching {
            appContext.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index) else null
                } else {
                    null
                }
            }
        }.getOrNull()
    }
}
