package com.modstudio.app.patcher

import org.junit.Test
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ApkInputValidatorTest {

    @Test
    fun `accepts a zip with a small manifest`() {
        val file = zipOf(
            "AndroidManifest.xml" to byteArrayOf(3, 0, 8, 0),
            "classes.dex" to byteArrayOf(1, 2, 3),
        )
        ApkInputValidator.validate(file)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects zip without manifest`() {
        ApkInputValidator.validate(zipOf("classes.dex" to byteArrayOf(1)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects unsafe entry paths`() {
        ApkInputValidator.validate(
            zipOf(
                "AndroidManifest.xml" to byteArrayOf(3, 0, 8, 0),
                "../outside" to byteArrayOf(1),
            ),
        )
    }

    private fun zipOf(vararg entries: Pair<String, ByteArray>): File {
        val file = File.createTempFile("apk-validation-test-", ".apk")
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
