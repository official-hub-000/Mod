package com.modstudio.app.patcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class OverlayMergerTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `merges distinct overlay paths`() {
        val first = overlay("first.zip", mapOf("assets/first.txt" to "one"))
        val second = overlay("second.zip", mapOf("assets/second.txt" to "two"))
        val output = File(temporaryFolder.root, "merged.zip")

        OverlayMerger.merge(listOf(first, second), output)

        OverlayPackage.open(output).use { merged ->
            assertEquals(setOf("assets/first.txt", "assets/second.txt"), merged.entries.map { it.name }.toSet())
            assertEquals("one", merged.openEntry("assets/first.txt").bufferedReader().use { it.readText() })
            assertEquals("two", merged.openEntry("assets/second.txt").bufferedReader().use { it.readText() })
        }
        assertTrue(output.isFile)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects duplicate paths across overlays`() {
        val first = overlay("first.zip", mapOf("assets/same.txt" to "one"))
        val second = overlay("second.zip", mapOf("assets/same.txt" to "two"))

        OverlayMerger.merge(listOf(first, second), File(temporaryFolder.root, "merged.zip"))
    }

    private fun overlay(name: String, entries: Map<String, String>): File {
        val file = temporaryFolder.newFile(name)
        ZipOutputStream(file.outputStream()).use { zip ->
            entries.forEach { (path, text) ->
                zip.putNextEntry(ZipEntry(path))
                zip.write(text.toByteArray())
                zip.closeEntry()
            }
        }
        return file
    }
}
