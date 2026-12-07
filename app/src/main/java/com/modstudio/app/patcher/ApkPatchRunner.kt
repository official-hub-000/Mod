package com.modstudio.app.patcher

import com.modstudio.app.data.FacebookPatchCatalog
import com.modstudio.app.model.ApkMetadata
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FilterOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class ApkPatchRunner internal constructor(
    private val signingIdentityStore: SigningIdentityStore,
    private val facebookPatchRunner: FacebookPatchRunner? = null,
) {

    fun run(
        source: File,
        metadata: ApkMetadata,
        selectedPatchIds: Set<String>,
        removedPermissions: Set<String>,
        overlayFile: File?,
        output: File,
        provenancePatchIds: Set<String> = selectedPatchIds,
        scriptModules: List<ScriptModule> = emptyList(),
        allowNoop: Boolean = false,
        checkCancelled: () -> Unit = {},
        onProgress: (stage: String, percent: Int) -> Unit,
    ): File {
        require(source.isFile) { "Source APK is missing" }
        require(allowNoop || selectedPatchIds.isNotEmpty() || provenancePatchIds.isNotEmpty() || scriptModules.isNotEmpty()) {
            "Select at least one patch or code module"
        }
        require((ASSET_OVERLAY_PATCH_ID in selectedPatchIds) == (overlayFile != null)) {
            "An overlay ZIP is required exactly when the asset overlay patch is selected"
        }
        val facebookPatchIds = selectedPatchIds.filter(FacebookPatchCatalog::isFacebookPatchId).toSet()
        if (facebookPatchIds.isNotEmpty() && !ApkBundle.isBundle(source)) {
            return runFacebookApk(
                source = source,
                metadata = metadata,
                selectedPatchIds = selectedPatchIds,
                facebookPatchIds = facebookPatchIds,
                provenancePatchIds = provenancePatchIds,
                scriptModules = scriptModules,
                removedPermissions = removedPermissions,
                overlayFile = overlayFile,
                output = output,
                checkCancelled = checkCancelled,
                onProgress = onProgress,
            )
        }
        if (ApkBundle.isBundle(source)) {
            return runBundle(
                source = source,
                metadata = metadata,
                selectedPatchIds = selectedPatchIds,
                provenancePatchIds = provenancePatchIds,
                scriptModules = scriptModules,
                removedPermissions = removedPermissions,
                overlayFile = overlayFile,
                output = output,
                checkCancelled = checkCancelled,
                onProgress = onProgress,
            )
        }
        val moduleRegistry = PatchModuleRegistry.default
        moduleRegistry.requireSupported(selectedPatchIds)
        output.parentFile?.mkdirs()
        if (output.exists()) output.delete()

        val unsigned = File(output.parentFile, "${output.nameWithoutExtension}.unsigned.apk")
        if (unsigned.exists()) unsigned.delete()
        var completed = false

        try {
            checkCancelled()
            onProgress("Reading APK", 10)
            val context = PatchContext(removedPermissions = removedPermissions)
            val engine = PatchEngine(
                patches = moduleRegistry.resolve(selectedPatchIds),
            )

            if (overlayFile != null) {
                OverlayPackage.open(overlayFile, checkCancelled).use { overlay ->
                    copyAndPatch(
                        source = source,
                        unsigned = unsigned,
                        metadata = metadata,
                        provenancePatchIds = provenancePatchIds,
                        scriptModules = scriptModules,
                        removedPermissions = removedPermissions,
                        overlay = overlay,
                        engine = engine,
                        context = context,
                        checkCancelled = checkCancelled,
                    ) { onProgress("Patching APK", it) }
                }
            } else {
                copyAndPatch(
                    source = source,
                    unsigned = unsigned,
                    metadata = metadata,
                    provenancePatchIds = provenancePatchIds,
                    scriptModules = scriptModules,
                    removedPermissions = removedPermissions,
                    overlay = null,
                    engine = engine,
                    context = context,
                    checkCancelled = checkCancelled,
                ) { onProgress("Patching APK", it) }
            }

            checkCancelled()
            onProgress("Signing APK", 85)
            ApkZipEntryFactory.verifyStoredAlignment(unsigned)
            ApkSigner.sign(
                input = unsigned,
                output = output,
                minSdk = metadata.minSdk ?: 26,
                signerConfig = signingIdentityStore.signerConfig(),
            )

            checkCancelled()
            onProgress("Verifying output", 96)
            check(output.isFile && output.length() > 0) { "Patcher did not produce an APK" }
            onProgress("Completed", 100)
            completed = true
            return output
        } finally {
            unsigned.delete()
            if (!completed) output.delete()
        }
    }

    private fun runFacebookApk(
        source: File,
        metadata: ApkMetadata,
        selectedPatchIds: Set<String>,
        facebookPatchIds: Set<String>,
        provenancePatchIds: Set<String> = selectedPatchIds,
        scriptModules: List<ScriptModule>,
        removedPermissions: Set<String>,
        overlayFile: File?,
        output: File,
        decoderApks: List<File> = emptyList(),
        checkCancelled: () -> Unit,
        onProgress: (stage: String, percent: Int) -> Unit,
    ): File {
        check(metadata.packageName == "com.facebook.katana") {
            "Facebook modules can only be applied to com.facebook.katana"
        }
        check(metadata.versionName == FacebookPatchCatalog.FACEBOOK_VERSION &&
            metadata.versionCode == FacebookPatchCatalog.FACEBOOK_VERSION_CODE
        ) {
            "Facebook modules support only ${FacebookPatchCatalog.FACEBOOK_VERSION} build ${FacebookPatchCatalog.FACEBOOK_VERSION_CODE}"
        }
        val runner = facebookPatchRunner ?: error("Facebook patch support is not initialized")
        FacebookApkValidator.requireOriginalFacebook(source)
        output.parentFile?.mkdirs()
        if (output.exists()) output.delete()
        val workDirectory = Files.createTempDirectory(output.absoluteFile.parentFile.toPath(), "modstudio-facebook-").toFile()
        var completed = false
        try {
            onProgress("Unpacking Facebook code", 5)
            val prepared = if (FacebookSuperpackUnpacker.isPacked(source)) {
                FacebookSuperpackUnpacker.unpack(
                    apk = source,
                    workDirectory = workDirectory,
                    libraryDirectory = runner.libraryCacheDirectory,
                    decoderApks = decoderApks,
                    checkCancelled = checkCancelled,
                )
            } else {
                source
            }
            checkCancelled()
            val morpheOutput = File(workDirectory, "facebook-morphe.apk")
            runner.apply(prepared, morpheOutput, facebookPatchIds, checkCancelled) { name, percent ->
                onProgress(name, 15 + percent * 60 / 100)
            }

            val universalIds = selectedPatchIds - facebookPatchIds
            run(
                source = morpheOutput,
                metadata = metadata,
                selectedPatchIds = universalIds,
                provenancePatchIds = provenancePatchIds,
                scriptModules = scriptModules,
                removedPermissions = removedPermissions,
                overlayFile = overlayFile,
                output = output,
                checkCancelled = checkCancelled,
            ) { stage, percent ->
                onProgress(stage, 78 + percent * 22 / 100)
            }
            completed = true
            return output
        } finally {
            workDirectory.deleteRecursively()
            if (!completed) output.delete()
        }
    }

    private fun runBundle(
        source: File,
        metadata: ApkMetadata,
        selectedPatchIds: Set<String>,
        provenancePatchIds: Set<String>,
        scriptModules: List<ScriptModule>,
        removedPermissions: Set<String>,
        overlayFile: File?,
        output: File,
        checkCancelled: () -> Unit,
        onProgress: (stage: String, percent: Int) -> Unit,
    ): File {
        output.parentFile?.mkdirs()
        if (output.exists()) output.delete()
        val directory = Files.createTempDirectory(output.absoluteFile.parentFile.toPath(), "modstudio-bundle-").toFile()
        var completed = false
        try {
            checkCancelled()
            onProgress("Reading APK bundle", 8)
            val bundle = ApkBundle.open(source, directory, checkCancelled)
            val facebookPatchIds = selectedPatchIds.filter(FacebookPatchCatalog::isFacebookPatchId).toSet()
            val patched = mutableListOf<Pair<String, File>>()
            bundle.files.forEachIndexed { index, apk ->
                checkCancelled()
                val isBase = apk == bundle.baseFile
                val patchedApk = File(directory, "patched-$index.apk")
                val start = 10 + index * 70 / bundle.files.size
                val end = 10 + (index + 1) * 70 / bundle.files.size
                if (isBase && facebookPatchIds.isNotEmpty()) {
                    runFacebookApk(
                        source = apk,
                        metadata = metadata,
                        selectedPatchIds = selectedPatchIds,
                        facebookPatchIds = facebookPatchIds,
                        provenancePatchIds = provenancePatchIds,
                        scriptModules = scriptModules,
                        removedPermissions = removedPermissions,
                        overlayFile = overlayFile,
                        output = patchedApk,
                        decoderApks = bundle.files,
                        checkCancelled = checkCancelled,
                    ) { stage, percent ->
                        onProgress(stage, start + (end - start) * percent / 100)
                    }
                } else {
                    val splitScripts = if (isBase) scriptModules else scriptModules.filter { it.applyToAll }
                    val splitProvenance = if (isBase) {
                        provenancePatchIds
                    } else {
                        splitScripts.mapTo(mutableSetOf()) { it.id }
                    }
                    run(
                        source = apk,
                        metadata = metadata,
                        selectedPatchIds = if (isBase) selectedPatchIds else emptySet(),
                        provenancePatchIds = splitProvenance,
                        scriptModules = splitScripts,
                        allowNoop = !isBase && splitScripts.isEmpty(),
                        removedPermissions = if (isBase) removedPermissions else emptySet(),
                        overlayFile = if (isBase) overlayFile else null,
                        output = patchedApk,
                        checkCancelled = checkCancelled,
                    ) { stage, percent ->
                        onProgress(stage, start + (end - start) * percent / 100)
                    }
                }
                patched += (if (isBase) "base.apk" else apk.name) to patchedApk
            }

            checkCancelled()
            onProgress("Packaging APK bundle", 84)
            ZipOutputStream(output.outputStream()).use { zip ->
                patched.forEach { (name, apk) ->
                    checkCancelled()
                    val entry = ZipEntry(name).apply {
                        size = apk.length()
                        compressedSize = apk.length()
                        method = ZipEntry.STORED
                        crc = FileHasher.crc32(apk, checkCancelled)
                    }
                    zip.putNextEntry(entry)
                    apk.inputStream().use { input ->
                        copyWithCancellation(input, zip, checkCancelled)
                    }
                    zip.closeEntry()
                }
            }

            checkCancelled()
            onProgress("Verifying output", 96)
            check(output.isFile && output.length() > 0) { "Patcher did not produce an APK bundle" }
            ZipFile(output).use { zip ->
                require(zip.size() == patched.size) { "Patched APK bundle is incomplete" }
            }
            onProgress("Completed", 100)
            completed = true
            return output
        } finally {
            directory.deleteRecursively()
            if (!completed) output.delete()
        }
    }

    private fun copyAndPatch(
        source: File,
        unsigned: File,
        metadata: ApkMetadata,
        provenancePatchIds: Set<String>,
        scriptModules: List<ScriptModule>,
        removedPermissions: Set<String>,
        overlay: OverlayPackage?,
        engine: PatchEngine,
        context: PatchContext,
        checkCancelled: () -> Unit,
        onProgress: (Int) -> Unit,
    ) {
        ZipFile(source).use { input ->
            ScriptApkState.open(
                source = source,
                modules = scriptModules,
                checkCancelled = checkCancelled,
            ) { entry ->
                if (engine.affects(context, entry)) {
                    val original = input.getInputStream(entry).use { it.readBytes() }
                    engine.transform(context, entry, original)
                } else {
                    null
                }
            }.use { scripts ->
                val countingOutput = CountingOutputStream(unsigned.outputStream())
                ZipOutputStream(countingOutput).use { output ->
                    val enumeration = input.entries()
                    val entries = generateSequence {
                        if (enumeration.hasMoreElements()) enumeration.nextElement() else null
                    }.toList()
                    var manifestFound = false
                    var processed = 0
                    val overlayByName = overlay?.entries?.associateBy { it.name }.orEmpty()
                    val consumedOverlay = mutableSetOf<String>()
                    val scriptAdditions = scripts.additionsByName()
                    val estimatedEntries = (entries.size + (overlay?.entryCount ?: 0) + scriptAdditions.size)
                        .coerceAtLeast(1)

                    for (entry in entries) {
                        checkCancelled()
                        if (isSignatureEntry(entry.name)) continue
                        if (entry.name == PROVENANCE_ENTRY) continue
                        val overlayEntry = overlayByName[entry.name]
                        if (overlayEntry != null) consumedOverlay += overlayEntry.name
                        if (scripts.isDeleted(entry.name) && overlayEntry == null) continue

                        if (entry.name == "AndroidManifest.xml") manifestFound = true
                        val scriptBytes = scripts.replacementFor(entry.name)
                        val patched = when {
                            overlayEntry != null -> null
                            scriptBytes != null -> scriptBytes
                            engine.affects(context, entry) -> {
                                val original = input.getInputStream(entry).use { it.readBytes() }
                                engine.transform(context, entry, original)
                            }
                            else -> null
                        }

                        val outputEntry = ApkZipEntryFactory.create(
                            source = overlayEntry ?: entry,
                            bytes = patched,
                            currentOutputOffset = countingOutput.count,
                        )
                        output.putNextEntry(outputEntry)
                        when {
                            patched != null -> output.write(patched)
                            overlayEntry != null -> requireNotNull(overlay).openEntry(overlayEntry.name).use {
                                copyWithCancellation(it, output, checkCancelled)
                            }
                            else -> input.getInputStream(entry).use {
                                copyWithCancellation(it, output, checkCancelled)
                            }
                        }
                        output.closeEntry()
                        processed++
                        if (processed % 32 == 0) {
                            onProgress((20 + processed * 55L / estimatedEntries).toInt().coerceAtMost(75))
                        }
                    }

                    overlay?.entries?.forEach { overlayEntry ->
                        checkCancelled()
                        if (overlayEntry.name in consumedOverlay) return@forEach
                        val outputEntry = ApkZipEntryFactory.create(
                            source = overlayEntry,
                            bytes = null,
                            currentOutputOffset = countingOutput.count,
                        )
                        output.putNextEntry(outputEntry)
                        overlay.openEntry(overlayEntry.name).use {
                            copyWithCancellation(it, output, checkCancelled)
                        }
                        output.closeEntry()
                        processed++
                        if (processed % 32 == 0) {
                            onProgress((20 + processed * 55L / estimatedEntries).toInt().coerceAtMost(75))
                        }
                    }

                    scriptAdditions.forEach { (name, bytes) ->
                        checkCancelled()
                        if (scripts.isDeleted(name) || name in overlayByName || isSignatureEntry(name)) {
                            return@forEach
                        }
                        val sourceEntry = ZipEntry(name).apply {
                            method = if (name.endsWith(".so", true) || name == "resources.arsc") {
                                ZipEntry.STORED
                            } else {
                                ZipEntry.DEFLATED
                            }
                            time = 0L
                        }
                        val outputEntry = ApkZipEntryFactory.create(sourceEntry, bytes, countingOutput.count)
                        output.putNextEntry(outputEntry)
                        output.write(bytes)
                        output.closeEntry()
                        processed++
                    }

                    check(manifestFound) { "APK does not contain AndroidManifest.xml" }
                    output.putNextEntry(ZipEntry(PROVENANCE_ENTRY))
                    output.write(
                        provenance(
                            metadata = metadata,
                            provenancePatchIds = provenancePatchIds,
                            removedPermissions = removedPermissions,
                            overlay = overlay,
                        ).toByteArray(Charsets.UTF_8),
                    )
                    output.closeEntry()
                    onProgress(75)
                }
            }
        }
    }

    private fun copyWithCancellation(
        input: InputStream,
        output: OutputStream,
        checkCancelled: () -> Unit,
    ) {
        val buffer = ByteArray(64 * 1024)
        while (true) {
            checkCancelled()
            val read = input.read(buffer)
            if (read < 0) return
            if (read == 0) continue
            output.write(buffer, 0, read)
        }
    }

    private fun provenance(
        metadata: ApkMetadata,
        provenancePatchIds: Set<String>,
        removedPermissions: Set<String>,
        overlay: OverlayPackage?,
    ): String = JSONObject().apply {
        put("generator", "Mod Studio")
        put("generatorVersion", "0.1.0")
        put("packageName", metadata.packageName)
        put("versionName", metadata.versionName)
        put("versionCode", metadata.versionCode)
        put("sourceSha256", metadata.sha256)
        put("createdAt", System.currentTimeMillis())
        if (provenancePatchIds.any(FacebookPatchCatalog::isFacebookPatchId)) {
            put("facebookPatchBundleVersion", FacebookPatchCatalog.BUNDLE_VERSION)
            put("facebookTargetBuild", FacebookPatchCatalog.FACEBOOK_VERSION_CODE)
        }
        put(
            "patches",
            JSONArray().apply { provenancePatchIds.sorted().forEach { put(FacebookPatchCatalog.upstreamPatchId(it)) } },
        )
        put(
            "removedPermissions",
            JSONArray().apply { removedPermissions.sorted().forEach { put(it) } },
        )
        put("overlayEntryCount", overlay?.entryCount ?: 0)
        put("overlayTotalBytes", overlay?.totalSizeBytes ?: 0L)
        put("notice", "Locally modified APK. Not affiliated with the original app developer.")
    }.toString(2)

    private fun isSignatureEntry(name: String): Boolean {
        if (!name.startsWith("META-INF/", ignoreCase = true)) return false
        val upper = name.uppercase()
        return upper == "META-INF/MANIFEST.MF" ||
            upper.endsWith(".SF") ||
            upper.endsWith(".RSA") ||
            upper.endsWith(".DSA") ||
            upper.endsWith(".EC")
    }

    private class CountingOutputStream(outputStream: OutputStream) : FilterOutputStream(outputStream) {
        var count: Long = 0
            private set

        override fun write(value: Int) {
            out.write(value)
            count++
        }

        override fun write(bytes: ByteArray, offset: Int, length: Int) {
            out.write(bytes, offset, length)
            count += length
        }
    }

    private companion object {
        const val PROVENANCE_ENTRY = "assets/modstudio/applied-patches.json"
        const val ASSET_OVERLAY_PATCH_ID = "core.asset_overlay"
    }
}
