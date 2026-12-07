package com.modstudio.app.data

import com.modstudio.app.model.CustomModule
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class CustomModuleCodecTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val json = Json { encodeDefaults = true }

    @Test
    fun `permission module round trips without an overlay`() {
        val module = CustomModule(
            id = "custom.round_trip",
            name = "Round trip",
            permissions = listOf("android.permission.INTERNET"),
            createdAt = 1L,
            updatedAt = 2L,
        )
        val packageFile = temporaryFolder.newFile("module.msmodule")

        CustomModuleCodec.encode(module, null, packageFile)
        val decoded = CustomModuleCodec.decode(packageFile, temporaryFolder.newFolder("payload"))

        assertEquals(module, decoded.module)
        assertEquals(null, decoded.overlayFile)
        assertTrue(packageFile.length() > 0L)
    }

    @Test
    fun `overlay module round trips with validated payload`() {
        val payload = "{\"enabled\":true}".toByteArray()
        val overlay = writeOverlay(
            temporaryFolder.newFile("overlay.zip"),
            mapOf("assets/config.json" to payload),
        )
        val module = CustomModule(
            id = "custom.overlay",
            name = "Overlay",
            hasAssetOverlay = true,
            overlayEntryCount = 1,
            overlayTotalBytes = payload.size.toLong(),
            overlayFileName = "overlay.zip",
        )
        val packageFile = temporaryFolder.newFile("overlay.msmodule")

        CustomModuleCodec.encode(module, overlay, packageFile)
        val decoded = CustomModuleCodec.decode(packageFile, temporaryFolder.newFolder("payload"))

        assertEquals(module, decoded.module)
        assertTrue(requireNotNull(decoded.overlayFile).isFile)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `package rejects executable entries`() {
        val module = CustomModule(
            id = "custom.unsafe",
            name = "Unsafe",
            permissions = listOf("android.permission.INTERNET"),
        )
        val packageFile = temporaryFolder.newFile("unsafe.msmodule")
        ZipOutputStream(packageFile.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry(CustomModuleCodec.MODULE_ENTRY))
            zip.write(json.encodeToString(module).toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("payload/evil.dex"))
            zip.write(byteArrayOf(1, 2, 3))
            zip.closeEntry()
        }

        CustomModuleCodec.decode(packageFile, temporaryFolder.newFolder("payload"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `package rejects stale overlay metadata`() {
        val overlay = writeOverlay(
            temporaryFolder.newFile("stale-overlay.zip"),
            mapOf("assets/config.json" to "true".toByteArray()),
        )
        val module = CustomModule(
            id = "custom.stale",
            name = "Stale",
            hasAssetOverlay = true,
            overlayEntryCount = 2,
            overlayTotalBytes = 4L,
            overlayFileName = "overlay.zip",
        )
        val packageFile = temporaryFolder.newFile("stale.msmodule")

        CustomModuleCodec.encode(module, overlay, packageFile)
    }

    private fun writeOverlay(file: File, entries: Map<String, ByteArray>): File {
        ZipOutputStream(file.outputStream()).use { zip ->
            entries.forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return file
    }
}
