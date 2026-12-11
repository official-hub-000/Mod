package com.modstudio.app.patcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.CRC32
import java.util.zip.ZipOutputStream
import java.util.zip.ZipEntry

class ApkZipEntryFactoryTest {

    @Test
    fun `stored native library data is aligned to 16 KiB`() {
        val source = ZipEntry("lib/arm64-v8a/libexample.so").apply {
            method = ZipEntry.STORED
        }
        val bytes = ByteArray(128) { it.toByte() }

        val output = ApkZipEntryFactory.create(source, bytes, currentOutputOffset = 7)

        val dataOffset = 7L + 30 + source.name.toByteArray(Charsets.UTF_8).size + output.extra.size
        assertEquals(0L, dataOffset % (16 * 1024))
        assertEquals(ZipEntry.STORED, output.method)
        assertEquals(bytes.size.toLong(), output.size)
        assertEquals(CRC32().apply { update(bytes) }.value, output.crc)
        assertTrue(output.extra.size >= 4)
    }

    @Test
    fun `source timestamp extra fields do not break stored alignment`() {
        val source = ZipEntry("lib/arm64-v8a/libexample.so").apply {
            method = ZipEntry.STORED
            time = 1_700_000_000_000L
            // Extended timestamp: id 0x5455, size 5, flags plus mtime.
            extra = byteArrayOf(0x55, 0x54, 5, 0, 1, 0, 0, 0, 0)
        }
        val bytes = ByteArray(128)
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ApkZipEntryFactory.create(source, bytes, currentOutputOffset = 0))
            zip.write(bytes)
            zip.closeEntry()
        }
        val apk = File.createTempFile("timestamp-alignment-", ".apk")
        try {
            apk.writeBytes(output.toByteArray())
            ApkZipEntryFactory.verifyStoredAlignment(apk)
        } finally {
            apk.delete()
        }
    }

    @Test
    fun `stored resources are aligned to four bytes`() {
        val source = ZipEntry("res/raw/data.bin").apply {
            method = ZipEntry.STORED
        }

        val output = ApkZipEntryFactory.create(source, ByteArray(32), currentOutputOffset = 1)

        val dataOffset = 1L + 30 + source.name.toByteArray(Charsets.UTF_8).size + output.extra.size
        assertEquals(0L, dataOffset % 4)
    }

    @Test
    fun `alignment verifier accepts an aligned stored entry`() {
        val source = ZipEntry("lib/arm64-v8a/libexample.so").apply {
            method = ZipEntry.STORED
        }
        val bytes = ByteArray(256) { it.toByte() }
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            val entry = ApkZipEntryFactory.create(source, bytes, currentOutputOffset = 0)
            zip.putNextEntry(entry)
            zip.write(bytes)
            zip.closeEntry()
        }
        val apk = File.createTempFile("aligned-", ".apk")
        try {
            apk.writeBytes(output.toByteArray())
            ApkZipEntryFactory.verifyStoredAlignment(apk)
        } finally {
            apk.delete()
        }
    }

    @Test
    fun `alignment verifier checks stored entries after data descriptors`() {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("classes.dex").apply { method = ZipEntry.DEFLATED })
            zip.write(ByteArray(37) { it.toByte() })
            zip.closeEntry()

            val source = ZipEntry("r").apply { method = ZipEntry.STORED }
            val bytes = ByteArray(8)
            val aligned = ApkZipEntryFactory.create(source, bytes, output.size().toLong())
            zip.putNextEntry(aligned)
            zip.write(bytes)
            zip.closeEntry()
        }
        val apk = File.createTempFile("descriptor-alignment-", ".apk")
        try {
            apk.writeBytes(output.toByteArray())
            ApkZipEntryFactory.verifyStoredAlignment(apk)
        } finally {
            apk.delete()
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `alignment verifier rejects a misaligned stored entry after a data descriptor`() {
        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("classes.dex").apply { method = ZipEntry.DEFLATED })
            zip.write(ByteArray(37) { it.toByte() })
            zip.closeEntry()

            val nameLength = (1..4).first { length ->
                (output.size().toLong() + 30L + length) % 4 != 0L
            }
            val source = ZipEntry("r".repeat(nameLength)).apply {
                method = ZipEntry.STORED
                size = 8L
                compressedSize = 8L
                crc = CRC32().apply { update(ByteArray(8)) }.value
            }
            zip.putNextEntry(source)
            zip.write(ByteArray(8))
            zip.closeEntry()
        }
        val apk = File.createTempFile("misaligned-", ".apk")
        try {
            apk.writeBytes(output.toByteArray())
            ApkZipEntryFactory.verifyStoredAlignment(apk)
        } finally {
            apk.delete()
        }
    }

    @Test
    fun `unmodified stored entries reuse source size and crc`() {
        val source = ZipEntry("res/raw/data.bin").apply {
            method = ZipEntry.STORED
            size = 128L
            compressedSize = 128L
            crc = 1234L
        }

        val output = ApkZipEntryFactory.create(source, bytes = null, currentOutputOffset = 0)

        assertEquals(128L, output.size)
        assertEquals(128L, output.compressedSize)
        assertEquals(1234L, output.crc)
    }

    @Test
    fun `compressed entries keep their compression method`() {
        val source = ZipEntry("classes.dex").apply {
            method = ZipEntry.DEFLATED
        }

        val output = ApkZipEntryFactory.create(source, ByteArray(64), currentOutputOffset = 0)

        assertEquals(ZipEntry.DEFLATED, output.method)
    }
}
