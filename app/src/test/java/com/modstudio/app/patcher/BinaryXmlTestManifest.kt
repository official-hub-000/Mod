package com.modstudio.app.patcher

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Minimal valid binary manifest shared by parser and runner tests. */
internal object BinaryXmlTestManifest {

    fun bytes(
        packageName: String = "com.example.app",
        permissions: List<String> = emptyList(),
        permissionElementName: String = "uses-permission",
        splitName: String? = null,
    ): ByteArray {
        val strings = buildList {
            add("android")
            add(ANDROID_NAMESPACE)
            add("manifest")
            add("package")
            add(packageName)
            add(permissionElementName)
            add("name")
            add("versionName")
            add("1.0")
            add("versionCode")
            add("1")
            addAll(permissions)
            if (splitName != null) {
                add("split")
                add(splitName)
            }
        }
        val permissionIndexes = permissions.associateWith { strings.indexOf(it) }
        val manifestAttributes = buildList {
            add(attribute(NO_INDEX, 3, 4))
            add(attribute(NO_INDEX, 7, 8))
            add(attribute(NO_INDEX, 9, 10))
            if (splitName != null) {
                add(attribute(NO_INDEX, strings.indexOf("split"), strings.indexOf(splitName)))
            }
        }

        val body = ByteArrayOutputStream()
        body.write(stringPool(strings))
        body.write(startNamespace(prefixIndex = 0, uriIndex = 1))
        body.write(
            startElement(
                namespaceIndex = NO_INDEX,
                nameIndex = 2,
                attributes = manifestAttributes,
            ),
        )
        permissions.forEach { permission ->
            body.write(
                startElement(
                    namespaceIndex = NO_INDEX,
                    nameIndex = 5,
                    attributes = listOf(
                        attribute(
                            namespaceIndex = 1,
                            nameIndex = 6,
                            valueIndex = requireNotNull(permissionIndexes[permission]),
                        ),
                    ),
                ),
            )
            body.write(endElement(namespaceIndex = NO_INDEX, nameIndex = 5))
        }
        body.write(endElement(namespaceIndex = NO_INDEX, nameIndex = 2))
        body.write(endNamespace(prefixIndex = 0, uriIndex = 1))

        val totalSize = 8 + body.size()
        return ByteBuffer.allocate(totalSize)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putShort(0x0003)
            .putShort(8)
            .putInt(totalSize)
            .put(body.toByteArray())
            .array()
    }

    private fun stringPool(strings: List<String>): ByteArray {
        val data = ByteArrayOutputStream()
        val offsets = mutableListOf<Int>()
        strings.forEach { string ->
            offsets.add(data.size())
            val bytes = string.toByteArray(Charsets.UTF_16LE)
            data.write(u16(string.length))
            data.write(bytes)
            data.write(u16(0))
        }

        val headerSize = 28
        val stringsStart = headerSize + offsets.size * 4
        val totalSize = stringsStart + data.size()
        return ByteBuffer.allocate(totalSize)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putShort(0x0001)
            .putShort(headerSize.toShort())
            .putInt(totalSize)
            .putInt(strings.size)
            .putInt(0)
            .putInt(0)
            .putInt(stringsStart)
            .putInt(0)
            .apply { offsets.forEach { putInt(it) } }
            .put(data.toByteArray())
            .array()
    }

    private fun startNamespace(prefixIndex: Int, uriIndex: Int): ByteArray =
        nodeChunk(
            type = 0x0100,
            payload = ByteBuffer.allocate(8)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putInt(prefixIndex)
                .putInt(uriIndex)
                .array(),
        )

    private fun endNamespace(prefixIndex: Int, uriIndex: Int): ByteArray =
        nodeChunk(
            type = 0x0101,
            payload = ByteBuffer.allocate(8)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putInt(prefixIndex)
                .putInt(uriIndex)
                .array(),
        )

    private fun startElement(
        namespaceIndex: Int,
        nameIndex: Int,
        attributes: List<ByteArray>,
    ): ByteArray {
        val extension = ByteBuffer.allocate(20 + attributes.size * 20)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putInt(namespaceIndex)
            .putInt(nameIndex)
            .putShort(20)
            .putShort(20)
            .putShort(attributes.size.toShort())
            .putShort(0)
            .putShort(0)
            .putShort(0)
        attributes.forEach { extension.put(it) }
        return nodeChunk(0x0102, extension.array())
    }

    private fun endElement(namespaceIndex: Int, nameIndex: Int): ByteArray =
        nodeChunk(
            type = 0x0103,
            payload = ByteBuffer.allocate(8)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putInt(namespaceIndex)
                .putInt(nameIndex)
                .array(),
        )

    private fun attribute(
        namespaceIndex: Int,
        nameIndex: Int,
        valueIndex: Int,
    ): ByteArray = ByteBuffer.allocate(20)
        .order(ByteOrder.LITTLE_ENDIAN)
        .putInt(namespaceIndex)
        .putInt(nameIndex)
        .putInt(valueIndex)
        .putShort(8)
        .put(0)
        .put(0x03)
        .putInt(valueIndex)
        .array()

    private fun nodeChunk(type: Int, payload: ByteArray): ByteArray {
        val totalSize = 16 + payload.size
        return ByteBuffer.allocate(totalSize)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putShort(type.toShort())
            .putShort(16)
            .putInt(totalSize)
            .putInt(1)
            .putInt(NO_INDEX)
            .put(payload)
            .array()
    }

    private fun u16(value: Int): ByteArray =
        ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(value.toShort()).array()

    private const val NO_INDEX = -1
    private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
}
