package com.modstudio.app.patcher

import java.io.Closeable
import java.io.File
import java.util.Base64
import java.util.zip.ZipEntry
import java.util.zip.ZipFile

/**
 * Mutable view of an APK exposed to sandboxed module scripts.
 *
 * Scripts can inspect every entry and replace, add, or delete entries. The runner applies
 * the resulting changes while preserving untouched entries and the normal signing pipeline.
 */
class ScriptApkState private constructor(
    private val zip: ZipFile,
    private val replacements: MutableMap<String, ByteArray>,
    private val additions: MutableMap<String, ByteArray>,
    private val deletions: MutableSet<String>,
    private val transformEntry: (ZipEntry) -> ByteArray?,
) : Closeable {

    private var mutationBytes = 0L
    private val transformed = linkedMapOf<String, ByteArray>()

    val entryNames: List<String>
        get() = (zip.entries().asSequence().map { it.name }.filterNot { it in deletions }.toList() +
            additions.keys.filterNot { it in deletions }).distinct()

    fun has(name: String): Boolean = when {
        name in deletions -> false
        additions.containsKey(name) -> true
        else -> zip.getEntry(name) != null
    }

    fun read(name: String): ByteArray {
        require(has(name)) { "APK entry does not exist: $name" }
        additions[name]?.let { return it }
        replacements[name]?.let { return it }
        transformed[name]?.let { return it }
        val entry = zip.getEntry(name) ?: error("APK entry does not exist: $name")
        require(entry.size <= MAX_ENTRY_READ_BYTES) { "APK entry is too large for a script: $name" }
        transformEntry(entry)?.let { bytes ->
            transformed[name] = bytes
            return bytes
        }
        return zip.getInputStream(entry).use { it.readBytes() }
    }

    fun readText(name: String): String = read(name).toString(Charsets.UTF_8)

    fun write(name: String, bytes: ByteArray) {
        validateWritableName(name)
        val previous = replacements[name] ?: additions[name]
        val projected = mutationBytes - (previous?.size ?: 0) + bytes.size
        require(projected <= MAX_SCRIPT_MUTATION_BYTES) {
            "Module changes exceed the $MAX_SCRIPT_MUTATION_BYTES-byte memory limit"
        }
        mutationBytes = projected
        deletions.remove(name)
        if (zip.getEntry(name) != null) {
            replacements[name] = bytes
            additions.remove(name)
        } else {
            additions[name] = bytes
            replacements.remove(name)
        }
    }

    fun writeText(name: String, text: String) = write(name, text.toByteArray(Charsets.UTF_8))

    fun info(name: String): EntryInfo {
        require(has(name)) { "APK entry does not exist: $name" }
        val entry = zip.getEntry(name)
        val bytes = replacements[name] ?: additions[name] ?: transformed[name] ?: entry?.let(transformEntry)
        return EntryInfo(
            name = name,
            size = bytes?.size?.toLong() ?: entry?.size ?: 0L,
            compressedSize = if (bytes != null) -1L else entry?.compressedSize ?: -1L,
            method = entry?.method ?: ZipEntry.DEFLATED,
            crc = if (bytes != null) -1L else entry?.crc ?: -1L,
        )
    }

    data class EntryInfo(
        val name: String,
        val size: Long,
        val compressedSize: Long,
        val method: Int,
        val crc: Long,
    )

    fun delete(name: String) {
        validateWritableName(name)
        val removedBytes = (replacements.remove(name) ?: additions.remove(name))?.size ?: 0
        mutationBytes -= removedBytes
        if (zip.getEntry(name) != null) deletions.add(name)
    }

    fun replaceHex(name: String, searchHex: String, replacementHex: String, replaceAll: Boolean) {
        val search = hexToBytes(searchHex)
        val replacement = hexToBytes(replacementHex)
        require(search.isNotEmpty()) { "Search bytes must not be empty" }
        val original = read(name)
        val first = indexOf(original, search)
        require(first >= 0) { "Search bytes were not found in $name" }
        if (!replaceAll) {
            val output = ByteArray(original.size - search.size + replacement.size)
            System.arraycopy(original, 0, output, 0, first)
            System.arraycopy(replacement, 0, output, first, replacement.size)
            System.arraycopy(original, first + search.size, output, first + replacement.size, original.size - first - search.size)
            write(name, output)
            return
        }
        val output = java.io.ByteArrayOutputStream()
        var cursor = 0
        var match = first
        while (match >= 0) {
            output.write(original, cursor, match - cursor)
            output.write(replacement)
            cursor = match + search.size
            match = indexOf(original, search, cursor)
        }
        output.write(original, cursor, original.size - cursor)
        write(name, output.toByteArray())
    }

    fun replaceText(name: String, search: String, replacement: String, replaceAll: Boolean) {
        require(search.isNotEmpty()) { "Search text must not be empty" }
        replaceHex(
            name = name,
            searchHex = search.toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) },
            replacementHex = replacement.toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) },
            replaceAll = replaceAll,
        )
    }

    fun findHex(name: String, searchHex: String): List<Int> {
        val bytes = read(name)
        val search = hexToBytes(searchHex)
        require(search.isNotEmpty()) { "Search bytes must not be empty" }
        val offsets = mutableListOf<Int>()
        var cursor = 0
        while (cursor <= bytes.size - search.size) {
            val match = indexOf(bytes, search, cursor)
            if (match < 0) break
            offsets += match
            cursor = match + search.size
        }
        return offsets
    }

    fun isDeleted(name: String): Boolean = name in deletions

    fun modifiedEntryNames(): List<String> = replacements.keys.toList()

    fun addedEntryNames(): List<String> = additions.keys.toList()

    fun deletedEntryNames(): List<String> = deletions.toList()

    fun replacementFor(name: String): ByteArray? = replacements[name]

    fun additionsByName(): Map<String, ByteArray> = additions.toMap()

    override fun close() = zip.close()

    companion object {
        const val RESERVED_ENTRY = "assets/modstudio/applied-patches.json"
        const val MAX_ENTRY_READ_BYTES = 256L * 1024L * 1024L
        const val MAX_SCRIPT_MUTATION_BYTES = 256L * 1024L * 1024L

        fun open(
            source: File,
            modules: List<ScriptModule>,
            checkCancelled: () -> Unit = {},
            transformEntry: (ZipEntry) -> ByteArray? = { null },
        ): ScriptApkState {
            val zip = ZipFile(source)
            val state = ScriptApkState(
                zip = zip,
                replacements = linkedMapOf(),
                additions = linkedMapOf(),
                deletions = linkedSetOf(),
                transformEntry = transformEntry,
            )
            try {
                modules.forEach { module ->
                    checkCancelled()
                    ScriptRuntime.execute(module, state)
                }
                return state
            } catch (error: Throwable) {
                zip.close()
                throw error
            }
        }

        private fun validateWritableName(name: String) {
            require(name.isNotBlank()) { "APK entry name must not be blank" }
            require(!name.startsWith("/") && !name.contains("\\") && '\u0000' !in name) {
                "APK entry name is unsafe: $name"
            }
            require(':' !in name) { "APK entry name is unsafe: $name" }
            val path = name.removeSuffix("/")
            require(path != RESERVED_ENTRY) { "$RESERVED_ENTRY is reserved by Mod Studio" }
            require(path.split('/').none { it.isEmpty() || it == "." || it == ".." }) {
                "APK entry name is unsafe: $name"
            }
            val upper = path.uppercase()
            val signatureFile = upper.startsWith("META-INF/") &&
                (upper == "META-INF/MANIFEST.MF" || upper.endsWith(".SF") ||
                    upper.endsWith(".RSA") || upper.endsWith(".DSA") || upper.endsWith(".EC"))
            require(!signatureFile) { "APK signatures are regenerated by Mod Studio and cannot be edited" }
        }

        private fun hexToBytes(hex: String): ByteArray {
            val normalized = hex.replace(" ", "").replace("\n", "").replace("\r", "")
            require(normalized.length % 2 == 0) { "Hex input must contain complete bytes" }
            require(normalized.all { it.digitToIntOrNull(16) != null }) { "Hex input contains invalid characters" }
            return ByteArray(normalized.length / 2) { index ->
                normalized.substring(index * 2, index * 2 + 2).toInt(16).toByte()
            }
        }

        private fun indexOf(bytes: ByteArray, pattern: ByteArray, start: Int = 0): Int {
            if (pattern.isEmpty() || start < 0 || start >= bytes.size) return -1
            outer@ for (index in start..(bytes.size - pattern.size)) {
                for (offset in pattern.indices) {
                    if (bytes[index + offset] != pattern[offset]) continue@outer
                }
                return index
            }
            return -1
        }
    }
}

fun ByteArray.toBase64String(): String = Base64.getEncoder().encodeToString(this)

fun String.base64ToBytes(): ByteArray = Base64.getDecoder().decode(this)
