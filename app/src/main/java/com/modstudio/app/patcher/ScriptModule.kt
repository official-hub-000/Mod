package com.modstudio.app.patcher

/** A sandboxed JavaScript module executed against APK entries during a build. */
data class ScriptModule(
    val id: String,
    val source: String,
    val applyToAll: Boolean = false,
)
