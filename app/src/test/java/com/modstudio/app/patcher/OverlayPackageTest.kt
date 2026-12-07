package com.modstudio.app.patcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class OverlayPackageTest {

    @Test
    fun `accepts safe asset files and reports metadata`() {
        val file = overlayZip(
            "assets/textures/hero.png" to byteArrayOf(1, 2, 3),
            "assets/config/theme.json" to "{}".toByteArray(),
        )

        OverlayPackage.open(file).use { overlay ->
            assertEquals(2, overlay.entryCount)
            assertEquals(5L, overlay.totalSizeBytes)
            assertTrue(overlay.contains("assets/textures/hero.png"))
            overlay.openEntry("assets/textures/hero.png").use {
                assertTrue(it.readBytes().contentEquals(byteArrayOf(1, 2, 3)))
            }
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects path traversal`() {
        val file = overlayZip("assets/../classes.dex" to byteArrayOf(1))
        OverlayPackage.open(file).use { }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects entries outside assets`() {
        val file = overlayZip("res/raw/config.bin" to byteArrayOf(1))
        OverlayPackage.open(file).use { }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects reserved provenance path`() {
        val file = overlayZip(OverlayPackage.RESERVED_ENTRY to "{}".toByteArray())
        OverlayPackage.open(file).use { }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects empty overlay`() {
        val file = overlayZip()
        OverlayPackage.open(file).use { }
    }

    private fun overlayZip(vararg entries: Pair<String, ByteArray>): File {
        val file = File.createTempFile("overlay-test-", ".zip")
        file.deleteOnExit()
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
