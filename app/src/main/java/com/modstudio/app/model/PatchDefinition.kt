package com.modstudio.app.model

enum class PatchCategory {
    Privacy,
    Interface,
    Media,
    Social,
    Gaming,
    System,
}

enum class PatchStatus {
    Available,
    Experimental,
    Planned,
}

data class PatchDefinition(
    val id: String,
    val targetIds: Set<String>,
    val title: String,
    val description: String,
    val category: PatchCategory,
    val status: PatchStatus,
    val compatibilityNote: String = "Requires testing against the exact app version.",
    val restartRequired: Boolean = true,
    val defaultSelected: Boolean = true,
    val isCustom: Boolean = false,
) {
    fun supports(targetId: String): Boolean = targetId in targetIds || "*" in targetIds
}
