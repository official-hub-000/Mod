package com.modstudio.app.modules

import com.modstudio.app.patcher.ApkEntryPatch
import com.modstudio.app.patcher.PatchContext
import java.util.zip.ZipEntry

/**
 * Example source-level code module.
 *
 * Copy this file into app/src/main/java/com/modstudio/app/modules/ and register
 * ExampleConfigPatch in PatchModuleRegistry.default. Replace the transformation
 * with your own validated, version-specific logic.
 */
class ExampleConfigPatch : ApkEntryPatch {

    override val id: String = "example.config_transform"

    override fun affects(
        context: PatchContext,
        entry: ZipEntry,
    ): Boolean = entry.name == "assets/example/config.json" && !entry.isDirectory

    override fun transform(
        context: PatchContext,
        entry: ZipEntry,
        bytes: ByteArray,
    ): ByteArray? {
        if (!affects(context, entry)) return null

        // Example only: require a known marker before changing anything. Real modules
        // should parse the relevant format and verify all anchors before writing output.
        val text = bytes.toString(Charsets.UTF_8)
        check("\"schema\":1" in text.replace(" ", "")) {
            "Unsupported assets/example/config.json schema"
        }
        return text.replace("\"enabled\":false", "\"enabled\":true")
            .toByteArray(Charsets.UTF_8)
    }
}
