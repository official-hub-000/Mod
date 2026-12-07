package com.modstudio.app.patcher

import java.io.File
import java.security.MessageDigest
import java.util.zip.CRC32

object FileHasher {

    fun sha256(
        file: File,
        checkCancelled: () -> Unit = {},
    ): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                checkCancelled()
                val read = input.read(buffer)
                if (read < 0) break
                if (read == 0) continue
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString(":") { "%02X".format(it.toInt() and 0xff) }
    }

    fun crc32(
        file: File,
        checkCancelled: () -> Unit = {},
    ): Long {
        val crc = CRC32()
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                checkCancelled()
                val read = input.read(buffer)
                if (read < 0) break
                if (read == 0) continue
                crc.update(buffer, 0, read)
            }
        }
        return crc.value
    }
}
