package com.modstudio.app.patcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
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
    ): ByteArray = BinaryXmlTestManifest.bytes(
        permissions = permissions,
        permissionElementName = permissionElementName,
    )

    private companion object {
        const val CAMERA = "android.permission.CAMERA"
        const val INTERNET = "android.permission.INTERNET"
    }
}
