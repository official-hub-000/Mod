package com.modstudio.app.data

import com.modstudio.app.model.CustomModule
import com.modstudio.app.patcher.OverlayPackage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/** A declarative module package. It intentionally cannot contain executable code. */
data class CustomModulePackage(
    val module: CustomModule,
    val overlayFile: File?,
)

object CustomModuleCodec {
    const val MODULE_ENTRY = "module.json"
    const val OVERLAY_ENTRY = "payload/overlay.zip"
    const val README_ENTRY = "README.txt"
    const val PACKAGE_EXTENSION = "msmodule"

    private const val MAX_METADATA_BYTES = 64 * 1024L
    private val json = Json {
        ignoreUnknownKeys = false
        encodeDefaults = true
        prettyPrint = true
    }
    private val allowedEntries = setOf(MODULE_ENTRY, OVERLAY_ENTRY, README_ENTRY)

    fun encode(module: CustomModule, overlayFile: File?, output: File) {
        module.validate()
        require(module.hasAssetOverlay == (overlayFile != null)) {
            "Module overlay flag does not match its payload"
        }
        if (overlayFile != null) {
            OverlayPackage.open(overlayFile).use { overlay ->
                require(overlay.entryCount == module.overlayEntryCount) {
                    "Module overlay metadata is stale"
                }
                require(overlay.totalSizeBytes == module.overlayTotalBytes) {
                    "Module overlay metadata is stale"
                }
            }
        }

        output.parentFile?.mkdirs()
        if (output.exists()) output.delete()
        ZipOutputStream(output.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry(MODULE_ENTRY)).use { entry ->
                entry.write(json.encodeToString(module).toByteArray(Charsets.UTF_8))
            }
            zip.putNextEntry(ZipEntry(README_ENTRY)).use { entry ->
                entry.write(
                    """
                    Mod Studio declarative module: ${module.name}
                    Schema: ${module.schemaVersion}
                    Operations: ${module.operationSummary()}

                    This package contains data only. Mod Studio never executes downloaded code.
                    """.trimIndent().toByteArray(Charsets.UTF_8),
                )
            }
            if (overlayFile != null) {
                zip.putNextEntry(ZipEntry(OVERLAY_ENTRY)).use { entry ->
                    overlayFile.inputStream().use { input -> input.copyTo(entry) }
                }
            }
        }
    }

    fun decode(file: File, tempDirectory: File): CustomModulePackage {
        require(file.isFile && file.length() > 0L) { "Module package is missing or empty" }
        require(file.length() <= OverlayPackage.MAX_TOTAL_BYTES + MAX_METADATA_BYTES) {
            "Module package is too large"
        }
        tempDirectory.mkdirs()
        val overlayOutput = File(tempDirectory, "overlay.zip")
        if (overlayOutput.exists()) overlayOutput.delete()

        ZipFile(file).use { zip ->
            val entries = zip.entries().asSequence().toList()
            require(entries.size <= 16) { "Module package contains too many entries" }
            require(entries.map { it.name }.distinct().size == entries.size) {
                "Module package contains duplicate entries"
            }
            entries.forEach { entry ->
                require(!entry.isDirectory && entry.name in allowedEntries) {
                    "Unsupported module package entry: ${entry.name}"
                }
                require(!entry.name.startsWith("/") && !entry.name.contains("\\") && '\u0000' !in entry.name) {
                    "Module package contains an unsafe path"
                }
            }

            val metadataEntry = zip.getEntry(MODULE_ENTRY)
                ?: error("Module package is missing $MODULE_ENTRY")
            require(metadataEntry.size in 1..MAX_METADATA_BYTES) {
                "Module metadata must be between 1 and $MAX_METADATA_BYTES bytes"
            }
            val metadata = zip.getInputStream(metadataEntry).use { input ->
                val buffer = ByteArray(MAX_METADATA_BYTES.toInt() + 1)
                var total = 0
                while (total < buffer.size) {
                    val read = input.read(buffer, total, buffer.size - total)
                    if (read < 0) break
                    if (read == 0) continue
                    total += read
                }
                require(total <= MAX_METADATA_BYTES) { "Module metadata is too large" }
                buffer.copyOf(total).toString(Charsets.UTF_8)
            }
            val module = runCatching { json.decodeFromString<CustomModule>(metadata) }
                .getOrElse { error("Invalid module.json: ${it.message ?: it.javaClass.simpleName}") }
            module.validate()

            val overlayEntry = zip.getEntry(OVERLAY_ENTRY)
            if (module.hasAssetOverlay) {
                require(overlayEntry != null) { "Module metadata declares an overlay but $OVERLAY_ENTRY is missing" }
                require(overlayEntry.size in 1..OverlayPackage.MAX_TOTAL_BYTES) {
                    "Module overlay has an invalid size"
                }
                zip.getInputStream(overlayEntry).use { input ->
                    overlayOutput.outputStream().use { output -> input.copyTo(output) }
                }
                OverlayPackage.open(overlayOutput).use { overlay ->
                    require(overlay.entryCount == module.overlayEntryCount) {
                        "Module overlay entry count does not match module.json"
                    }
                    require(overlay.totalSizeBytes == module.overlayTotalBytes) {
                        "Module overlay size does not match module.json"
                    }
                }
            } else {
                require(overlayEntry == null) { "Module package has an overlay but module.json does not declare one" }
            }

            return CustomModulePackage(
                module = module,
                overlayFile = overlayOutput.takeIf { module.hasAssetOverlay },
            )
        }
    }
}
