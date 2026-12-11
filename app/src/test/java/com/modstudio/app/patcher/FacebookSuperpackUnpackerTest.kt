package com.modstudio.app.patcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class FacebookSuperpackUnpackerTest {

    @Test
    fun `decoder is loaded from a split when the base has no native library`() {
        val directory = Files.createTempDirectory("modstudio-superpack-split-").toFile()
        try {
            val base = writeApk(directory, "base.apk")
            val split = writeApk(directory, "split_config.arm64_v8a.apk", "arm64-v8a")

            assertEquals(
                split to "arm64-v8a",
                FacebookSuperpackUnpacker.findDecoder(listOf(base, split), setOf("arm64-v8a")),
            )
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun `supported ABI preference is preserved across all APKs`() {
        val directory = Files.createTempDirectory("modstudio-superpack-abi-").toFile()
        try {
            val base = writeApk(directory, "base.apk", "armeabi-v7a")
            val split = writeApk(directory, "split_config.arm64_v8a.apk", "arm64-v8a")

            assertEquals(
                split to "arm64-v8a",
                FacebookSuperpackUnpacker.findDecoder(listOf(base, split), setOf("arm64-v8a", "armeabi-v7a")),
            )
            assertNull(FacebookSuperpackUnpacker.findDecoder(listOf(base), setOf("arm64-v8a")))
        } finally {
            directory.deleteRecursively()
        }
    }

    private fun writeApk(directory: File, name: String, abi: String? = null): File {
        val apk = File(directory, name)
        ZipOutputStream(apk.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
            zip.write(ByteArray(16))
            zip.closeEntry()
            if (abi != null) {
                zip.putNextEntry(ZipEntry("lib/$abi/libsuperpack-jni.so"))
                zip.write(ByteArray(32))
                zip.closeEntry()
            }
        }
        return apk
    }
}
