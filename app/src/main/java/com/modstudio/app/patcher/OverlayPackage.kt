package com.modstudio.app.patcher

import java.io.Closeable
import java.io.File
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

/**
 * A validated ZIP containing replacement files under assets/ only.
 *
 * Restricting overlays to assets/ keeps the feature useful for games while preventing
 * accidental replacement of code, the manifest, resources, or signature material.
 */
class OverlayPackage private constructor(
    private val zip: ZipFile,
    val entries: List<ZipEntry>,
) : Closeable {

    val entryCount: Int get() = entries.size
    val totalSizeBytes: Long get() = entries.sumOf { it.size.coerceAtLeast(0L) }

    fun contains(name: String): Boolean = entries.any { it.name == name }

    fun openEntry(name: String): InputStream {
        val entry = entries.firstOrNull { it.name == name }
            ?: error("Overlay entry $name does not exist")
        return zip.getInputStream(entry)
    }

    override fun close() {
        zip.close()
    }

    companion object {
        const val MAX_ENTRIES = 4_096
        const val MAX_ENTRY_BYTES = 256L * 1024L * 1024L
        const val MAX_TOTAL_BYTES = 1L * 1024L * 1024L * 1024L
        const val RESERVED_ENTRY = "assets/modstudio/applied-patches.json"

        fun open(
            file: File,
            checkCancelled: () -> Unit = {},
        ): OverlayPackage {
            require(file.isFile && file.length() > 0) { "Overlay ZIP is missing or empty" }
            require(file.length() <= MAX_TOTAL_BYTES) { "Overlay ZIP is too large" }

            val zip = ZipFile(file)
            try {
                val enumeration = zip.entries()
                val accepted = mutableListOf<ZipEntry>()
                val names = mutableSetOf<String>()
                var total = 0L

                while (enumeration.hasMoreElements()) {
                    checkCancelled()
                    val entry = enumeration.nextElement()
                    if (entry.isDirectory) continue
                    require(accepted.size < MAX_ENTRIES) { "Overlay contains too many files" }
                    validateName(entry.name)

                    require(entry.size >= 0) { "Overlay entry ${entry.name} has an unknown size" }
                    require(entry.size <= MAX_ENTRY_BYTES) { "Overlay entry ${entry.name} is too large" }
                    total += entry.size
                    require(total <= MAX_TOTAL_BYTES) { "Overlay expands to too much data" }

                    require(names.add(entry.name)) { "Overlay contains duplicate entry ${entry.name}" }
                    accepted += entry
                }

                require(accepted.isNotEmpty()) { "Overlay ZIP contains no files under assets/" }
                return OverlayPackage(zip, accepted.toList())
            } catch (error: Exception) {
                zip.close()
                throw error
            }
        }

        private fun validateName(name: String) {
            require(name.startsWith("assets/")) {
                "Overlay entry $name must be under assets/"
            }
            require(!name.startsWith("/") && !name.contains("\\") && '\u0000' !in name) {
                "Overlay entry $name has an unsafe path"
            }
            require(':' !in name) { "Overlay entry $name has an unsafe path" }
            require(name != RESERVED_ENTRY) { "$RESERVED_ENTRY is reserved by Mod Studio" }
            val segments = name.split('/')
            require(segments.none { it.isEmpty() || it == "." || it == ".." }) {
                "Overlay entry $name has an unsafe path"
            }
        }
    }
}
