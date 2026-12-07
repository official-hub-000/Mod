package com.modstudio.app.model

enum class TargetCategory {
    Social,
    Games,
}

enum class TargetStatus {
    Foundation,
    Experimental,
    Planned,
}

data class AppTarget(
    val id: String,
    val name: String,
    val packageNames: Set<String>,
    val category: TargetCategory,
    val accent: Long,
    val monogram: String,
    val status: TargetStatus,
    val tagline: String,
    val description: String,
) {
    val acceptsAnyPackage: Boolean get() = packageNames.isEmpty()

    fun accepts(packageName: String): Boolean =
        acceptsAnyPackage || packageName in packageNames
}
