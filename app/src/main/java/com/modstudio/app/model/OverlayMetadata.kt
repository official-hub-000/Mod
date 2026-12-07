package com.modstudio.app.model

data class OverlayMetadata(
    val fileName: String,
    val entryCount: Int,
    val totalSizeBytes: Long,
    val entries: List<String>,
)
