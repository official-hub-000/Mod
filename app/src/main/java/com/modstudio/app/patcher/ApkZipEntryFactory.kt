package com.modstudio.app.patcher

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.RandomAccessFile
import java.util.zip.CRC32
import java.util.zip.ZipEntry

/**
 * Creates output ZIP entries without changing the source compression method.
 *
 * Stored entries are aligned in the local header so native libraries and resources
 * can be memory-mapped after rewriting. The padding uses the Android zipalign extra
 * field id (0xd935).
 */
object ApkZipEntryFactory {

    private const val LOCAL_FILE_HEADER_SIZE = 30
    private const val ALIGNMENT_EXTRA_ID = 0xd935
    private const val LOCAL_FILE_SIGNATURE = 0x04034b50
    private const val CENTRAL_DIRECTORY_SIGNATURE = 0x02014b50
    private const val END_OF_CENTRAL_DIRECTORY_SIGNATURE = 0x06054b50

    fun create(
        source: ZipEntry,
        bytes: ByteArray?,
        currentOutputOffset: Long,
    ): ZipEntry {
        val output = ZipEntry(source.name).apply {
            comment = source.comment
            method = source.method
            // ZipOutputStream regenerates timestamp fields from lastModifiedTime.
            // Drop the source timestamp fields before calculating alignment so the
            // local header length matches what the writer will actually emit.
            val retainedFields = mutableListOf<ByteArray>()
            val originalExtra = source.extra?.copyOf() ?: ByteArray(0)
            var offset = 0
            while (offset + 4 <= originalExtra.size) {
                val id = readU16(originalExtra, offset)
                val size = readU16(originalExtra, offset + 2)
                if (offset + 4 + size > originalExtra.size) break
                if (id != 0x5455 && id != 0x0001) {
                    retainedFields += originalExtra.copyOfRange(offset, offset + 4 + size)
                }
                offset += 4 + size
            }
            extra = ByteArrayOutputStream().apply {
                retainedFields.forEach { write(it) }
                if (offset < originalExtra.size) write(originalExtra, offset, originalExtra.size - offset)
            }.toByteArray()
            lastModifiedTime = source.lastModifiedTime
        }

        if (output.method == ZipEntry.STORED) {
            if (bytes != null) {
                val crc = CRC32().apply { update(bytes) }
                output.size = bytes.size.toLong()
                output.compressedSize = bytes.size.toLong()
                output.crc = crc.value
            } else {
                require(source.size >= 0 && source.compressedSize >= 0) {
                    "Stored entry ${source.name} has no known size"
                }
                output.size = source.size
                output.compressedSize = source.compressedSize
                output.crc = source.crc
            }

            val alignment = if (output.name.endsWith(".so", ignoreCase = true)) 16 * 1024 else 4
            val nameSize = output.name.toByteArray(Charsets.UTF_8).size.toLong()
            val dataOffset = currentOutputOffset + LOCAL_FILE_HEADER_SIZE + nameSize + output.extra.size
            val remainder = (dataOffset % alignment).toInt()
            val minimumPadding = if (remainder == 0) 0 else alignment - remainder
            val padding = if (minimumPadding in 1..3) minimumPadding + alignment else minimumPadding
            require(output.extra.size + padding <= 0xffff) {
                "ZIP extra field is too large for ${source.name}"
            }
            if (padding > 0) {
                output.extra += alignmentExtra(padding)
            }
        }

        return output
    }

    fun verifyStoredAlignment(file: File) {
        require(file.isFile) { "APK is missing" }
        RandomAccessFile(file, "r").use { input ->
            val eocdOffset = findEndOfCentralDirectory(input)
            input.seek(eocdOffset + 10)
            val entryCount = readU16(input)
            input.seek(eocdOffset + 16)
            val centralDirectoryOffset = readU32(input).toLong() and 0xffffffffL
            require(entryCount != 0xffff && centralDirectoryOffset != 0xffffffffL) {
                "ZIP64 archives are not supported by alignment verification"
            }

            var centralOffset = centralDirectoryOffset
            repeat(entryCount) {
                require(centralOffset + 46 <= input.length()) { "Truncated ZIP central directory" }
                input.seek(centralOffset)
                require(readU32(input) == CENTRAL_DIRECTORY_SIGNATURE) { "Invalid ZIP central directory" }

                input.seek(centralOffset + 10)
                val method = readU16(input)
                input.seek(centralOffset + 20)
                val compressedSize = readU32(input).toLong() and 0xffffffffL
                input.seek(centralOffset + 28)
                val nameSize = readU16(input).toLong()
                val extraSize = readU16(input).toLong()
                val commentSize = readU16(input).toLong()
                input.seek(centralOffset + 42)
                val localHeaderOffset = readU32(input).toLong() and 0xffffffffL
                require(
                    compressedSize != 0xffffffffL && localHeaderOffset != 0xffffffffL,
                ) { "ZIP64 entries are not supported by alignment verification" }

                if (method == ZipEntry.STORED) {
                    val name = ByteArray(nameSize.toInt())
                    input.seek(centralOffset + 46)
                    input.readFully(name)
                    val alignment = if (String(name, Charsets.UTF_8).endsWith(".so", ignoreCase = true)) {
                        16 * 1024
                    } else {
                        4
                    }

                    require(localHeaderOffset + LOCAL_FILE_HEADER_SIZE <= input.length()) {
                        "Truncated ZIP local header"
                    }
                    input.seek(localHeaderOffset)
                    require(readU32(input) == LOCAL_FILE_SIGNATURE) { "Invalid ZIP local header" }
                    input.seek(localHeaderOffset + 26)
                    val localNameSize = readU16(input).toLong()
                    input.seek(localHeaderOffset + 28)
                    val localExtraSize = readU16(input).toLong()
                    val dataOffset = localHeaderOffset + LOCAL_FILE_HEADER_SIZE + localNameSize + localExtraSize
                    require(dataOffset % alignment == 0L) {
                        "Stored entry ${String(name, Charsets.UTF_8)} is not $alignment-byte aligned " +
                            "(dataOffset=$dataOffset, localHeaderOffset=$localHeaderOffset, " +
                            "nameSize=$localNameSize, extraSize=$localExtraSize)"
                    }
                }

                centralOffset += 46 + nameSize + extraSize + commentSize
            }
        }
    }

    private fun findEndOfCentralDirectory(input: RandomAccessFile): Long {
        val length = input.length()
        require(length >= 22) { "APK is too small to be a ZIP file" }
        val searchStart = maxOf(0L, length - 22L - 0xffffL)
        val buffer = ByteArray((length - searchStart).toInt())
        input.seek(searchStart)
        input.readFully(buffer)

        for (index in buffer.size - 22 downTo 0) {
            if (readU32(buffer, index) != END_OF_CENTRAL_DIRECTORY_SIGNATURE) continue
            val commentSize = readU16(buffer, index + 20)
            if (index + 22 + commentSize == buffer.size) return searchStart + index
        }
        error("ZIP end-of-central-directory record is missing")
    }

    private fun readU16(input: RandomAccessFile): Int =
        (input.readUnsignedByte()) or (input.readUnsignedByte() shl 8)

    private fun readU32(input: RandomAccessFile): Int =
        readU16(input) or (readU16(input) shl 16)

    private fun readU16(data: ByteArray, offset: Int): Int =
        (data[offset].toInt() and 0xff) or ((data[offset + 1].toInt() and 0xff) shl 8)

    private fun readU32(data: ByteArray, offset: Int): Int =
        readU16(data, offset) or (readU16(data, offset + 2) shl 16)

    private fun alignmentExtra(size: Int): ByteArray {
        require(size >= 4) { "ZIP alignment padding must contain an extra-field header" }
        val payloadSize = size - 4
        return ByteArray(size).apply {
            this[0] = (ALIGNMENT_EXTRA_ID and 0xff).toByte()
            this[1] = ((ALIGNMENT_EXTRA_ID ushr 8) and 0xff).toByte()
            this[2] = (payloadSize and 0xff).toByte()
            this[3] = ((payloadSize ushr 8) and 0xff).toByte()
        }
    }
}
