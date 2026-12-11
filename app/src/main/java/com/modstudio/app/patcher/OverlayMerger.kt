package com.modstudio.app.patcher

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Merges validated assets/ overlays with deterministic duplicate-path rejection. */
object OverlayMerger {
    fun merge(
        sources: List<File>,
        output: File,
        checkCancelled: () -> Unit = {},
    ): File {
        require(sources.isNotEmpty()) { "At least one overlay is required" }
        require(sources.all { it.isFile }) { "An overlay source is missing" }
        output.parentFile?.mkdirs()
        if (output.exists()) output.delete()

        val packages = sources.map { OverlayPackage.open(it, checkCancelled) }
        try {
            val entries = linkedMapOf<String, Pair<OverlayPackage, String>>()
            packages.forEach { overlay ->
                overlay.entries.forEach { entry ->
                    checkCancelled()
                    require(entries.put(entry.name, overlay to entry.name) == null) {
                        "Multiple overlays provide ${entry.name}"
                    }
                }
            }

            ZipOutputStream(output.outputStream()).use { zip ->
                entries.forEach { (name, source) ->
                    checkCancelled()
                    val entry = ZipEntry(name).apply {
                        method = ZipEntry.DEFLATED
                        time = 0L
                    }
                    zip.putNextEntry(entry)
                    source.first.openEntry(name).use { input ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            checkCancelled()
                            val read = input.read(buffer)
                            if (read < 0) break
                            if (read == 0) continue
                            zip.write(buffer, 0, read)
                        }
                    }
                    zip.closeEntry()
                }
            }
            OverlayPackage.open(output, checkCancelled).close()
            return output
        } finally {
            packages.forEach { it.close() }
            if (!output.isFile || output.length() == 0L) output.delete()
        }
    }
}
