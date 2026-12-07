package com.modstudio.app.patcher

import com.modstudio.app.model.ApkMetadata
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FilterOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class ApkPatchRunner(
    private val signingIdentityStore: SigningIdentityStore,
) {

    fun run(
        source: File,
        metadata: ApkMetadata,
        selectedPatchIds: Set<String>,
        removedPermissions: Set<String>,
        overlayFile: File?,
        output: File,
        checkCancelled: () -> Unit = {},
        onProgress: (stage: String, percent: Int) -> Unit,
    ): File {
        require(source.isFile) { "Source APK is missing" }
        require(selectedPatchIds.isNotEmpty()) { "Select at least one patch" }
        require((ASSET_OVERLAY_PATCH_ID in selectedPatchIds) == (overlayFile != null)) {
            "An overlay ZIP is required exactly when the asset overlay patch is selected"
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
                        selectedPatchIds = selectedPatchIds,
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
                    selectedPatchIds = selectedPatchIds,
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

    private fun copyAndPatch(
        source: File,
        unsigned: File,
        metadata: ApkMetadata,
        selectedPatchIds: Set<String>,
        removedPermissions: Set<String>,
        overlay: OverlayPackage?,
        engine: PatchEngine,
        context: PatchContext,
        checkCancelled: () -> Unit,
        onProgress: (Int) -> Unit,
    ) {
        ZipFile(source).use { input ->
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
                val estimatedEntries = (entries.size + (overlay?.entryCount ?: 0)).coerceAtLeast(1)

                for (entry in entries) {
                    checkCancelled()
                    if (isSignatureEntry(entry.name)) continue
                    if (entry.name == PROVENANCE_ENTRY) continue

                    if (entry.name == "AndroidManifest.xml") manifestFound = true
                    val overlayEntry = overlayByName[entry.name]
                    if (overlayEntry != null) consumedOverlay += overlayEntry.name

                    val patched = if (overlayEntry == null && engine.affects(context, entry)) {
                        val original = input.getInputStream(entry).use { it.readBytes() }
                        engine.transform(context, entry, original)
                    } else {
                        null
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

                check(manifestFound) { "APK does not contain AndroidManifest.xml" }
                output.putNextEntry(ZipEntry(PROVENANCE_ENTRY))
                output.write(
                    provenance(
                        metadata = metadata,
                        selectedPatchIds = selectedPatchIds,
                        removedPermissions = removedPermissions,
                        overlay = overlay,
                    ).toByteArray(Charsets.UTF_8),
                )
                output.closeEntry()
                onProgress(75)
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
        selectedPatchIds: Set<String>,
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
        put(
            "patches",
            JSONArray().apply { selectedPatchIds.sorted().forEach { put(it) } },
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
