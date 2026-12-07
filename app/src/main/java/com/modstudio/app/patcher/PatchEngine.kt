package com.modstudio.app.patcher

import java.util.zip.ZipEntry

data class PatchContext(
    val removedPermissions: Set<String>,
)

interface ApkEntryPatch {
    val id: String

    /** Whether this patch may modify the entry for the current request. */
    fun affects(
        context: PatchContext,
        entry: ZipEntry,
    ): Boolean = false

    /** Return replacement bytes, or null when this patch does not modify the entry. */
    fun transform(
        context: PatchContext,
        entry: ZipEntry,
        bytes: ByteArray,
    ): ByteArray?
}

class PermissionRemovalEntryPatch : ApkEntryPatch {

    override val id: String = "core.permissions"

    override fun affects(
        context: PatchContext,
        entry: ZipEntry,
    ): Boolean = entry.name == "AndroidManifest.xml" && context.removedPermissions.isNotEmpty()

    override fun transform(
        context: PatchContext,
        entry: ZipEntry,
        bytes: ByteArray,
    ): ByteArray? {
        if (entry.name != "AndroidManifest.xml") return null
        if (context.removedPermissions.isEmpty()) return null

        val result = BinaryXml.removePermissions(bytes, context.removedPermissions)
        return result.bytes.takeIf { result.removedCount > 0 }
    }
}

/**
 * Registry marker for the overlay pipeline. Overlay files are merged by
 * [ApkPatchRunner], so this module intentionally performs no entry transform.
 */
class AssetOverlayEntryPatch : ApkEntryPatch {

    override val id: String = "core.asset_overlay"

    override fun transform(
        context: PatchContext,
        entry: ZipEntry,
        bytes: ByteArray,
    ): ByteArray? = null
}

class PatchEngine(
    private val patches: List<ApkEntryPatch>,
) {
    fun affects(
        context: PatchContext,
        entry: ZipEntry,
    ): Boolean = patches.any { it.affects(context, entry) }

    fun transform(
        context: PatchContext,
        entry: ZipEntry,
        bytes: ByteArray,
    ): ByteArray {
        var current = bytes
        for (patch in patches) {
            current = patch.transform(context, entry, current) ?: current
        }
        return current
    }
}
