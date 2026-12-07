package com.modstudio.app.model

data class ApkMetadata(
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int?,
    val targetSdk: Int?,
    val label: String?,
    val permissions: List<String>,
    val activities: List<String>,
    val fileSizeBytes: Long,
    val sha256: String,
)
