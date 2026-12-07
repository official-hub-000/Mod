package com.modstudio.app.patcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.ZipEntry

class BinaryXmlTest {

    @Test
    fun `parses package and permission declarations`() {
        val xml = manifest(
            permissions = listOf(CAMERA, INTERNET),
        )

        val elements = BinaryXml.parse(xml)

        assertEquals("manifest", elements.first().name)
        assertEquals("com.example.app", elements.first().attributeValue("package"))
        assertEquals(
            listOf(CAMERA, INTERNET),
            elements.filter { it.name == "uses-permission" }.map { it.attributeValue("name") },
        )
    }

    @Test
    fun `removes only the selected permission and keeps document parseable`() {
        val xml = manifest(listOf(CAMERA, INTERNET))

        val result = BinaryXml.removePermissions(xml, setOf(CAMERA))

        assertEquals(1, result.removedCount)
        assertFalse(xml.contentEquals(result.bytes))
        val remaining = BinaryXml.parse(result.bytes)
        assertEquals(2, remaining.size)
        assertTrue(remaining.any { it.attributeValue("name") == INTERNET })
        assertFalse(remaining.any { it.attributeValue("name") == CAMERA })
    }

    @Test
    fun `removes sdk 23 permission declarations`() {
        val xml = manifest(
            permissions = listOf(CAMERA, INTERNET),
            permissionElementName = "uses-permission-sdk-23",
        )

        val result = BinaryXml.removePermissions(xml, setOf(CAMERA))

        assertEquals(1, result.removedCount)
        val remaining = BinaryXml.parse(result.bytes)
        assertFalse(remaining.any { it.attributeValue("name") == CAMERA })
        assertTrue(remaining.any { it.attributeValue("name") == INTERNET })
    }

    @Test
    fun `unknown permission leaves original bytes unchanged`() {
        val xml = manifest(listOf(INTERNET))

        val result = BinaryXml.removePermissions(xml, setOf(CAMERA))

        assertEquals(0, result.removedCount)
        assertTrue(xml.contentEquals(result.bytes))
    }

    @Test
    fun `patch engine delegates manifest edits to selected module`() {
        val xml = manifest(listOf(CAMERA, INTERNET))
        val engine = PatchEngine(listOf(PermissionRemovalEntryPatch()))

        val output = engine.transform(
            context = PatchContext(removedPermissions = setOf(CAMERA)),
            entry = ZipEntry("AndroidManifest.xml"),
            bytes = xml,
        )

        val remaining = BinaryXml.parse(output)
        assertFalse(remaining.any { it.attributeValue("name") == CAMERA })
        assertTrue(remaining.any { it.attributeValue("name") == INTERNET })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects truncated binary xml`() {
        BinaryXml.parse(byteArrayOf())
    }

    private fun manifest(
        permissions: List<String>,
        permissionElementName: String = "uses-permission",
    ): ByteArray {
        val strings = buildList {
            add("android")
            add(ANDROID_NAMESPACE)
            add("manifest")
            add("package")
            add("com.example.app")
            add(permissionElementName)
            add("name")
            addAll(permissions)
        }
        val permissionIndexes = permissions.associateWith { strings.indexOf(it) }

        val body = ByteArrayOutputStream()
        body.write(stringPool(strings))
        body.write(startNamespace(prefixIndex = 0, uriIndex = 1))
        body.write(
            startElement(
                namespaceIndex = NO_INDEX,
                nameIndex = 2,
                attributes = listOf(
                    attribute(
                        namespaceIndex = NO_INDEX,
                        nameIndex = 3,
                        valueIndex = 4,
                    ),
                ),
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
        val totalSize = 16 + payload.size()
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

    private companion object {
        const val NO_INDEX = -1
        const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
        const val CAMERA = "android.permission.CAMERA"
        const val INTERNET = "android.permission.INTERNET"
    }
}
