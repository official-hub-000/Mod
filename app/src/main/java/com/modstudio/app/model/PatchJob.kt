package com.modstudio.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class PatchJobStatus {
    Queued,
    Inspecting,
    Patching,
    Signing,
    Completed,
    Failed,
    Cancelled,
}

@Serializable
data class PatchJob(
    val id: String,
    val targetId: String,
    val sourceFileName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val patchIds: List<String>,
    val removedPermissions: List<String>,
    val overlayName: String? = null,
    val overlayEntries: Int = 0,
    val status: PatchJobStatus,
    val progress: Int,
    val message: String,
    val error: String? = null,
    val createdAt: Long,
    val completedAt: Long? = null,
    val outputPath: String? = null,
    val outputSha256: String? = null,
) {
    val isActive: Boolean
        get() = status in setOf(
            PatchJobStatus.Queued,
            PatchJobStatus.Inspecting,
            PatchJobStatus.Patching,
            PatchJobStatus.Signing,
        )
}
