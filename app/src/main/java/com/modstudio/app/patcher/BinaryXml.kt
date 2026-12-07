package com.modstudio.app.patcher

import java.nio.charset.StandardCharsets

/**
 * Small, dependency-free reader for Android's binary XML format.
 *
 * It intentionally implements only what the patcher needs: string pools, namespaces,
 * start elements, attributes, and chunk-preserving edits. Unknown chunks are retained
 * byte-for-byte by [removePermissions].
 */
object BinaryXml {

    private const val XML_TYPE = 0x0003
    private const val STRING_POOL_TYPE = 0x0001
    private const val START_NAMESPACE_TYPE = 0x0100
    private const val END_NAMESPACE_TYPE = 0x0101
    private const val START_ELEMENT_TYPE = 0x0102
    private const val END_ELEMENT_TYPE = 0x0103
    private const val CDATA_TYPE = 0x0104
    private const val NO_INDEX = -1

    private const val TYPE_STRING = 0x03
    private const val TYPE_INT_DEC = 0x10
    private const val TYPE_INT_HEX = 0x11
    private const val TYPE_INT_BOOLEAN = 0x12
    private const val MAX_STRINGS = 1_000_000
    private const val MAX_CHUNKS = 1_000_000

    data class Attribute(
        val namespace: String?,
        val name: String,
        val rawValue: String?,
        val dataType: Int,
        val data: Int,
    ) {
        val stringValue: String?
            get() = rawValue ?: when (dataType) {
                TYPE_STRING -> null
                TYPE_INT_BOOLEAN -> if (data != 0) "true" else "false"
                TYPE_INT_HEX -> "0x${(data.toLong() and 0xffffffffL).toString(16)}"
                else -> data.toString()
            }

        val intValue: Int?
            get() = if (rawValue != null) rawValue.toIntOrNull() else data
    }

    data class Element(
        val namespace: String?,
        val name: String,
        val attributes: List<Attribute>,
    ) {
        fun attribute(name: String): Attribute? =
            attributes.firstOrNull { it.name == name }

        fun attributeValue(name: String): String? =
            attribute(name)?.stringValue
    }

    data class PermissionRemovalResult(
        val bytes: ByteArray,
        val removedCount: Int,
    ) {
        override fun equals(other: Any?): Boolean =
            this === other || (
                other is PermissionRemovalResult &&
                    removedCount == other.removedCount &&
                    bytes.contentEquals(other.bytes)
                )

        override fun hashCode(): Int = 31 * removedCount + bytes.contentHashCode()
    }

    private data class Chunk(
        val offset: Int,
        val size: Int,
        val type: Int,
    )

    private class StringPool(
        xml: ByteArray,
        private val offset: Int,
        chunkSize: Int,
    ) {
        val strings: List<String>

        init {
            val chunkEnd = offset + chunkSize
            val headerSize = readU16(xml, offset + 2)
            require(headerSize in 28..chunkSize) { "Invalid binary XML string pool header" }
            val stringCount = readU32(xml, offset + 8)
            require(stringCount in 0..MAX_STRINGS) { "Binary XML string pool is too large" }
            val flags = readU32(xml, offset + 16)
            val stringsStart = readU32(xml, offset + 20)
            require(stringsStart >= headerSize) { "Invalid binary XML string data offset" }
            require(headerSize.toLong() + stringCount * 4L <= chunkSize) {
                "Binary XML string offsets exceed the string pool"
            }
            require(stringsStart.toLong() + offset <= chunkEnd) {
                "Binary XML string data exceeds the string pool"
            }
            val offsetsStart = offset + headerSize
            val utf8 = flags and 0x100 != 0

            strings = List(stringCount) { index ->
                val relativeOffset = readU32(xml, offsetsStart + index * 4)
                require(relativeOffset >= 0) { "Invalid binary XML string offset" }
                val start = offset.toLong() + stringsStart + relativeOffset.toLong()
                require(start <= chunkEnd) { "Binary XML string exceeds the string pool" }
                decodeString(xml, start.toInt(), utf8, chunkEnd)
            }
        }

        operator fun get(index: Int): String? =
            strings.getOrNull(index)

        private fun decodeString(data: ByteArray, start: Int, utf8: Boolean, limit: Int): String {
            if (utf8) {
                val (characterCount, afterCharacterCount) = readLength8(data, start)
                val (byteCount, afterByteCount) = readLength8(data, afterCharacterCount)
                val end = afterByteCount.toLong() + byteCount
                require(end <= limit) { "UTF-8 string exceeds XML string pool" }
                // characterCount is validated by the format; byteCount determines storage size.
                check(characterCount >= 0)
                return String(data, afterByteCount, byteCount, StandardCharsets.UTF_8)
            }

            val (characterCount, afterCharacterCount) = readLength16(data, start)
            val byteCount = characterCount.toLong() * 2
            val end = afterCharacterCount.toLong() + byteCount
            require(end <= limit) { "UTF-16 string exceeds XML string pool" }
            return String(
                data,
                afterCharacterCount,
                byteCount.toInt(),
                StandardCharsets.UTF_16LE,
            )
        }
    }

    fun parse(xml: ByteArray): List<Element> {
        require(xml.size >= 8) { "Binary XML is truncated" }
        require(readU16(xml, 0) == XML_TYPE) { "Not an Android binary XML document" }

        val pool = stringPool(xml)
        val chunks = chunks(xml)
        val elements = mutableListOf<Element>()
        val openElements = ArrayDeque<String>()

        for (chunk in chunks) {
            when (chunk.type) {
                START_ELEMENT_TYPE -> {
                    val element = parseElement(xml, chunk, pool)
                    elements += element
                    openElements.addLast(element.name)
                }
                END_ELEMENT_TYPE -> {
                    val name = parseEndElementName(xml, chunk, pool)
                    val expected = openElements.removeLastOrNull()
                        ?: error("Binary XML has an unmatched end element")
                    check(expected == name) {
                        "Binary XML end element $name does not match $expected"
                    }
                }
                START_NAMESPACE_TYPE,
                END_NAMESPACE_TYPE,
                CDATA_TYPE,
                -> Unit
                else -> Unit
            }
        }
        check(openElements.isEmpty()) { "Binary XML has unclosed elements" }

        return elements
    }

    fun removePermissions(
        xml: ByteArray,
        permissions: Set<String>,
    ): PermissionRemovalResult {
        if (permissions.isEmpty()) {
            return PermissionRemovalResult(xml, 0)
        }

        require(xml.size >= 8) { "Binary XML is truncated" }
        require(readU16(xml, 0) == XML_TYPE) { "Not an Android binary XML document" }

        val pool = stringPool(xml)
        val chunks = chunks(xml)
        val retained = mutableListOf<ByteArray>()
        var skippedDepth = 0
        var removedCount = 0

        for (chunk in chunks) {
            when (chunk.type) {
                START_ELEMENT_TYPE -> {
                    if (skippedDepth > 0) {
                        skippedDepth++
                        continue
                    }

                    val element = parseElement(xml, chunk.offset, pool)
                    if (element.name == "uses-permission" || element.name == "uses-permission-sdk-23") {
                        val permission = element.attributeValue("name")
                        if (permission in permissions) {
                            skippedDepth = 1
                            removedCount++
                            continue
                        }
                    }
                }

                END_ELEMENT_TYPE -> {
                    if (skippedDepth > 0) {
                        skippedDepth--
                        continue
                    }
                }

                else -> {
                    if (skippedDepth > 0) continue
                }
            }

            retained += xml.copyOfRange(chunk.offset, chunk.offset + chunk.size)
        }

        check(skippedDepth == 0) { "Unbalanced binary XML while removing permissions" }
        if (removedCount == 0) {
            return PermissionRemovalResult(xml, 0)
        }

        val newSize = 8 + retained.sumOf { it.size }
        val output = ByteArray(newSize)
        xml.copyInto(output, destinationOffset = 0, startIndex = 0, endIndex = 8)
        writeU32(output, 4, newSize)

        var cursor = 8
        for (chunkBytes in retained) {
            chunkBytes.copyInto(output, destinationOffset = cursor)
            cursor += chunkBytes.size
        }

        return PermissionRemovalResult(output, removedCount)
    }

    private fun stringPool(xml: ByteArray): StringPool {
        val poolChunk = chunks(xml).firstOrNull { it.type == STRING_POOL_TYPE }
            ?: error("Binary XML has no string pool")
        return StringPool(xml, poolChunk.offset, poolChunk.size)
    }

    private fun chunks(xml: ByteArray): List<Chunk> {
        val headerSize = readU16(xml, 2)
        val totalSize = readU32(xml, 4)
        require(headerSize in 8..xml.size) { "Invalid XML header size" }
        require(totalSize in headerSize..xml.size) { "Binary XML is truncated" }

        val result = mutableListOf<Chunk>()
        var offset = headerSize
        while (offset < totalSize) {
            require(offset <= totalSize - 8) { "Truncated XML chunk header" }
            val type = readU16(xml, offset)
            val chunkHeaderSize = readU16(xml, offset + 2)
            val chunkSize = readU32(xml, offset + 4)
            require(chunkHeaderSize >= 8) { "Invalid XML chunk header size" }
            require(chunkSize >= chunkHeaderSize) { "Invalid XML chunk size" }
            require(chunkSize <= totalSize - offset) { "Truncated XML chunk" }
            require(result.size < MAX_CHUNKS) { "Binary XML contains too many chunks" }
            result += Chunk(offset, chunkSize, type)
            offset += chunkSize
        }
        return result
    }

    private fun parseElement(xml: ByteArray, chunk: Chunk, pool: StringPool): Element {
        require(chunk.size >= 36) { "Truncated binary XML start element" }
        val offset = chunk.offset
        val namespaceIndex = readU32(xml, offset + 16)
        val nameIndex = readU32(xml, offset + 20)
        val attributeStart = readU16(xml, offset + 24)
        val attributeSize = readU16(xml, offset + 26)
        val attributeCount = readU16(xml, offset + 28)
        require(attributeSize >= 20) { "Invalid binary XML attribute size" }
        require(attributeStart >= 20) { "Invalid binary XML attribute offset" }
        val attributesStart = offset.toLong() + 16 + attributeStart
        val attributesEnd = attributesStart + attributeCount.toLong() * attributeSize
        require(attributesEnd <= offset.toLong() + chunk.size) { "Truncated XML attributes" }

        val attributes = List(attributeCount) { index ->
            val attributeOffset = (attributesStart + index.toLong() * attributeSize).toInt()

            val nsIndex = readU32(xml, attributeOffset)
            val attrNameIndex = readU32(xml, attributeOffset + 4)
            val rawValueIndex = readU32(xml, attributeOffset + 8)
            val dataType = xml[attributeOffset + 15].toInt() and 0xff
            val data = readU32(xml, attributeOffset + 16).toInt()

            Attribute(
                namespace = if (nsIndex == NO_INDEX) null else pool[nsIndex],
                name = pool[attrNameIndex] ?: error("Missing attribute name at index $attrNameIndex"),
                rawValue = when {
                    rawValueIndex != NO_INDEX -> pool[rawValueIndex]
                    dataType == TYPE_STRING -> pool[data]
                    else -> null
                },
                dataType = dataType,
                data = data,
            )
        }

        return Element(
            namespace = if (namespaceIndex == NO_INDEX) null else pool[namespaceIndex],
            name = pool[nameIndex] ?: error("Missing element name at index $nameIndex"),
            attributes = attributes,
        )
    }

    private fun parseEndElementName(xml: ByteArray, chunk: Chunk, pool: StringPool): String {
        require(chunk.size >= 24) { "Truncated binary XML end element" }
        val nameIndex = readU32(xml, chunk.offset + 20)
        return pool[nameIndex] ?: error("Missing end element name at index $nameIndex")
    }

    private fun readLength8(data: ByteArray, offset: Int): Pair<Int, Int> {
        require(offset < data.size) { "Truncated UTF-8 length" }
        val first = data[offset].toInt() and 0xff
        return if (first and 0x80 != 0) {
            require(offset + 1 < data.size) { "Truncated UTF-8 length" }
            val second = data[offset + 1].toInt() and 0xff
            (((first and 0x7f) shl 8) or second) to (offset + 2)
        } else {
            first to (offset + 1)
        }
    }

    private fun readLength16(data: ByteArray, offset: Int): Pair<Int, Int> {
        val first = readU16(data, offset)
        return if (first and 0x8000 != 0) {
            require(offset + 3 < data.size) { "Truncated UTF-16 length" }
            val second = readU16(data, offset + 2)
            (((first and 0x7fff) shl 16) or second) to (offset + 4)
        } else {
            first to (offset + 2)
        }
    }

    private fun readU16(data: ByteArray, offset: Int): Int {
        require(offset >= 0 && offset.toLong() + 2 <= data.size) { "Truncated binary XML" }
        return (data[offset].toInt() and 0xff) or ((data[offset + 1].toInt() and 0xff) shl 8)
    }

    private fun readU32(data: ByteArray, offset: Int): Int {
        require(offset >= 0 && offset.toLong() + 4 <= data.size) { "Truncated binary XML" }
        return (data[offset].toInt() and 0xff) or
            ((data[offset + 1].toInt() and 0xff) shl 8) or
            ((data[offset + 2].toInt() and 0xff) shl 16) or
            ((data[offset + 3].toInt() and 0xff) shl 24)
    }

    private fun writeU32(data: ByteArray, offset: Int, value: Int) {
        data[offset] = (value and 0xff).toByte()
        data[offset + 1] = ((value ushr 8) and 0xff).toByte()
        data[offset + 2] = ((value ushr 16) and 0xff).toByte()
        data[offset + 3] = ((value ushr 24) and 0xff).toByte()
    }
}
