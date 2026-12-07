package com.modstudio.app.model

import kotlinx.serialization.Serializable

/**
 * A reusable, declarative module authored by the user.
 *
 * The current safe module format supports operations the patcher can validate without
 * executing downloaded code: manifest permission removal and assets/ overlays. Code-based
 * modules use the SDK in module-sdk/ and are compiled into a trusted app build.
 */
@Serializable
data class CustomModule(
    val schemaVersion: Int = 1,
    val id: String,
    val name: String,
    val description: String = "",
    val permissions: List<String> = emptyList(),
    val hasAssetOverlay: Boolean = false,
    val overlayEntryCount: Int = 0,
    val overlayTotalBytes: Long = 0L,
    val overlayFileName: String? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
) {
    init {
        validate()
    }

    fun validate() {
        require(schemaVersion == SCHEMA_VERSION) {
            "Unsupported module schema version: $schemaVersion"
        }
        require(ID_REGEX.matches(id)) {
            "Module id must start with custom. and contain only lowercase letters, numbers, and dots"
        }
        require(name.isNotBlank() && name.length <= MAX_NAME_LENGTH) {
            "Module name must be between 1 and $MAX_NAME_LENGTH characters"
        }
        require(description.length <= MAX_DESCRIPTION_LENGTH) {
            "Module description must be at most $MAX_DESCRIPTION_LENGTH characters"
        }
        require(permissions.size <= MAX_PERMISSIONS) {
            "A module can remove at most $MAX_PERMISSIONS permissions"
        }
        val normalizedPermissions = permissions.map { it.trim() }.filter { it.isNotEmpty() }
        require(normalizedPermissions.size == permissions.size && normalizedPermissions.distinct().size == permissions.size) {
            "Permissions must be non-blank and unique"
        }
        require(normalizedPermissions.all { PERMISSION_REGEX.matches(it) }) {
            "One or more permission names are invalid"
        }
        require(permissions.isNotEmpty() || hasAssetOverlay) {
            "A module needs at least one permission or an asset overlay"
        }
        if (hasAssetOverlay) {
            require(overlayEntryCount > 0) { "Asset overlay modules need at least one file" }
            require(overlayTotalBytes > 0L) { "Asset overlay modules need a non-zero payload" }
        } else {
            require(overlayEntryCount == 0 && overlayTotalBytes == 0L) {
                "Overlay metadata must be empty when no overlay is included"
            }
        }
    }

    fun operationSummary(): String = buildList {
        if (permissions.isNotEmpty()) add("${permissions.size} permission${if (permissions.size == 1) "" else "s"}")
        if (hasAssetOverlay) add("$overlayEntryCount asset${if (overlayEntryCount == 1) "" else "s"}")
    }.joinToString(" · ")

    fun toPatchDefinition(): PatchDefinition = PatchDefinition(
        id = id,
        targetIds = setOf("*"),
        title = name,
        description = description.ifBlank { operationSummary() },
        category = when {
            permissions.isNotEmpty() && hasAssetOverlay -> PatchCategory.System
            permissions.isNotEmpty() -> PatchCategory.Privacy
            else -> PatchCategory.Gaming
        },
        status = PatchStatus.Available,
        compatibilityNote = "Your module. ${operationSummary()}. Review the result before installing.",
        restartRequired = true,
        defaultSelected = false,
        isCustom = true,
    )

    companion object {
        const val SCHEMA_VERSION = 1
        const val MAX_NAME_LENGTH = 80
        const val MAX_DESCRIPTION_LENGTH = 1_000
        const val MAX_PERMISSIONS = 512
        val ID_REGEX = Regex("^custom\\.[a-z0-9_]+(?:\\.[a-z0-9_]+)*$")
        val PERMISSION_REGEX = Regex("^[A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z_][A-Za-z0-9_]*)+$")

        fun newId(): String = "custom.${java.util.UUID.randomUUID().toString().replace('-', '_')}"
    }
}
