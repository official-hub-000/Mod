package com.modstudio.app.model

/** Non-destructive result of running a code module against a temporary APK copy. */
data class ScriptTestResult(
    val packageName: String,
    val versionName: String,
    val entryCount: Int,
    val modified: List<String>,
    val added: List<String>,
    val removed: List<String>,
) {
    val changeCount: Int get() = modified.size + added.size + removed.size
}
