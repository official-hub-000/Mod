package com.modstudio.app.patcher

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

object ApkInputValidator {

    const val MAX_APK_BYTES = 2L * 1024L * 1024L * 1024L
    const val MAX_ENTRIES = 100_000
    const val MAX_MANIFEST_BYTES = 16L * 1024L * 1024L
    const val MAX_TOTAL_UNCOMPRESSED_BYTES = 8L * 1024L * 1024L * 1024L
    const val MAX_COMPRESSION_RATIO = 1_000

    fun validate(
        file: File,
        checkCancelled: () -> Unit = {},
    ) {
        require(file.isFile && file.length() > 0) { "APK file is missing or empty" }
        require(file.length() <= MAX_APK_BYTES) { "APK is larger than the 2 GB safety limit" }

        ZipFile(file).use { zip ->
            val enumeration = zip.entries()
            var count = 0
            var totalUncompressed = 0L
            var manifestFound = false

            while (enumeration.hasMoreElements()) {
                checkCancelled()
                val entry = enumeration.nextElement()
                count++
                require(count <= MAX_ENTRIES) { "APK contains too many ZIP entries" }
                validateEntryName(entry)

                if (entry.name == "AndroidManifest.xml") {
                    manifestFound = true
                    require(entry.size in 1..MAX_MANIFEST_BYTES) {
                        "AndroidManifest.xml has an invalid size"
                    }
                }

                if (!entry.isDirectory) {
                    require(entry.size >= 0) { "ZIP entry ${entry.name} has an unknown size" }
                    require(entry.size <= MAX_TOTAL_UNCOMPRESSED_BYTES - totalUncompressed) {
                        "APK expands beyond the 8 GB safety limit"
                    }
                    totalUncompressed += entry.size
                    if (entry.compressedSize > 0 && entry.size / entry.compressedSize > MAX_COMPRESSION_RATIO) {
                        require(entry.size <= 64L * 1024L * 1024L) {
                            "ZIP entry ${entry.name} has a suspicious compression ratio"
                        }
                    }
                }
            }

            require(manifestFound) { "This ZIP file does not contain AndroidManifest.xml" }
        }
    }

    private fun validateEntryName(entry: ZipEntry) {
        val name = entry.name
            require(!name.startsWith("/") && !name.contains("\\") && '\u0000' !in name) {
                "ZIP entry $name has an unsafe path"
            }
            require(':' !in name) { "ZIP entry $name has an unsafe path" }
        val segments = name.split('/')
        require(segments.none { it == ".." }) { "ZIP entry $name has an unsafe path" }
    }
}
