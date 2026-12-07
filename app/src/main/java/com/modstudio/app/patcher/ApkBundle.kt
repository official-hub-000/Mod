package com.modstudio.app.patcher

import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipFile

/**
 * A ZIP package containing one base APK and zero or more split APKs.
 *
 * APKMirror and similar distributors commonly call this an "APK bundle". The
 * patcher treats the bundle as one input, rewrites and signs every APK with the
 * same local identity, then emits a new .apks ZIP.
 */
class ApkBundle private constructor(
    val baseFile: File,
    val splitFiles: List<File>,
) {
    val files: List<File> get() = listOf(baseFile) + splitFiles

    companion object {
        const val MAX_BUNDLE_BYTES = 2L * 1024L * 1024L * 1024L
        const val MAX_SPLITS = 16
        private const val MANIFEST_ENTRY = "AndroidManifest.xml"
        private const val COPY_BUFFER_BYTES = 64 * 1024

        fun isBundle(file: File): Boolean {
            require(file.isFile && file.length() > 0) { "APK file is missing or empty" }
            ZipFile(file).use { zip ->
                if (zip.getEntry(MANIFEST_ENTRY) != null) return false
                val enumeration = zip.entries()
                while (enumeration.hasMoreElements()) {
                    val entry = enumeration.nextElement()
                    if (!entry.isDirectory && entry.name.endsWith(".apk", ignoreCase = true)) return true
                }
                return false
            }
        }

        fun open(
            file: File,
            destinationDirectory: File,
            checkCancelled: () -> Unit = {},
        ): ApkBundle {
            require(file.isFile && file.length() > 0) { "APK bundle is missing or empty" }
            require(file.length() <= MAX_BUNDLE_BYTES) { "APK bundle is larger than the 2 GB safety limit" }
            require(destinationDirectory.isDirectory || destinationDirectory.mkdirs()) {
                "Could not create the APK bundle extraction directory"
            }

            val extracted = mutableListOf<File>()
            val canonicalDestination = destinationDirectory.canonicalFile
            ZipFile(file).use { zip ->
                val enumeration = zip.entries()
                var totalBytes = 0L
                while (enumeration.hasMoreElements()) {
                    checkCancelled()
                    val entry = enumeration.nextElement()
                    if (entry.isDirectory) continue
                    validateEntryName(entry.name)
                    if (isApkmMetadataEntry(entry.name)) continue
                    require(entry.name.endsWith(".apk", ignoreCase = true)) {
                        "APK bundle contains an unsupported entry: ${entry.name}"
                    }
                    require(extracted.size < MAX_SPLITS + 1) { "APK bundle contains too many APKs" }
                    require(entry.size in 1..ApkInputValidator.MAX_APK_BYTES) {
                        "APK bundle entry ${entry.name} has an invalid size"
                    }
                    totalBytes += entry.size
                    require(totalBytes <= MAX_BUNDLE_BYTES) { "APK bundle expands beyond the 2 GB safety limit" }

                    val destination = File(destinationDirectory, entry.name)
                    val canonicalDestinationFile = destination.canonicalFile
                    require(canonicalDestinationFile.toPath().startsWith(canonicalDestination.toPath())) {
                        "APK bundle entry escapes the extraction directory"
                    }
                    require(!destination.exists()) { "APK bundle contains duplicate entry ${entry.name}" }
                    destination.parentFile?.mkdirs()
                    zip.getInputStream(entry).use { input ->
                        destination.outputStream().use { output ->
                            copyWithCancellation(input, output, entry.size, checkCancelled)
                        }
                    }
                    extracted += destination
                }
            }

            require(extracted.isNotEmpty()) { "APK bundle contains no APK files" }
            val inspected = extracted.map { apk ->
                checkCancelled()
                ApkInputValidator.validate(apk, checkCancelled)
                apk to ApkInspector.inspectSingleApk(apk, checkCancelled, includeHash = false)
            }
            val base = inspected.filter { (apk, _) -> !isSplitApk(apk, checkCancelled) }
            require(base.size == 1) { "APK bundle must contain exactly one base APK" }
            val basePair = base.first()
            val splits = inspected.filter { it.first != basePair.first }.map { it.first }

            inspected.forEach { (_, metadata) ->
                require(metadata.packageName == basePair.second.packageName) {
                    "APK bundle contains mismatched packages"
                }
                require(metadata.versionCode == basePair.second.versionCode) {
                    "APK bundle contains mismatched version codes"
                }
            }
            return ApkBundle(basePair.first, splits)
        }

        private fun isSplitApk(apk: File, checkCancelled: () -> Unit): Boolean {
            checkCancelled()
            val manifestBytes = ZipFile(apk).use { zip ->
                val entry = zip.getEntry(MANIFEST_ENTRY)
                    ?: error("APK does not contain AndroidManifest.xml")
                zip.getInputStream(entry).use { it.readBytes() }
            }
            val manifest = BinaryXml.parse(manifestBytes).firstOrNull { it.name == "manifest" }
                ?: error("AndroidManifest.xml has no manifest element")
            return manifest.attributeValue("split") != null
        }

        private fun isApkmMetadataEntry(name: String): Boolean {
            if (name.equals("info.json", ignoreCase = true) ||
                name.equals("icon.png", ignoreCase = true) ||
                name.equals("APKM_installer.url", ignoreCase = true)
            ) {
                return true
            }
            if (!name.startsWith("META-INF/", ignoreCase = true)) return false
            val upper = name.uppercase()
            return upper == "META-INF/MANIFEST.MF" ||
                upper.endsWith(".SF") ||
                upper.endsWith(".RSA") ||
                upper.endsWith(".DSA") ||
                upper.endsWith(".EC")
        }

        private fun validateEntryName(name: String) {
            require(!name.startsWith("/") && !name.contains("\\") && '\u0000' !in name) {
                "APK bundle entry $name has an unsafe path"
            }
            require(':' !in name) { "APK bundle entry $name has an unsafe path" }
            val segments = name.split('/')
            require(segments.none { it.isEmpty() || it == "." || it == ".." }) {
                "APK bundle entry $name has an unsafe path"
            }
        }

        private fun copyWithCancellation(
            input: InputStream,
            output: OutputStream,
            expectedBytes: Long,
            checkCancelled: () -> Unit,
        ) {
            val buffer = ByteArray(COPY_BUFFER_BYTES)
            var total = 0L
            while (true) {
                checkCancelled()
                val read = input.read(buffer)
                if (read < 0) break
                if (read == 0) continue
                total += read
                require(total <= expectedBytes) { "APK bundle entry is larger than declared" }
                output.write(buffer, 0, read)
            }
            require(total == expectedBytes) { "APK bundle entry is truncated" }
        }
    }
}
