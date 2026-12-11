package com.modstudio.app

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.modstudio.app.model.ApkMetadata
import com.modstudio.app.model.CustomModule
import com.modstudio.app.model.OverlayMetadata
import com.modstudio.app.model.PatchDefinition
import com.modstudio.app.model.PatchJob
import com.modstudio.app.model.ScriptTestResult
import kotlinx.coroutines.flow.StateFlow

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as ModStudioApplication).repository

    val jobs: StateFlow<List<PatchJob>> = repository.jobs
    val customModules: StateFlow<List<CustomModule>> = repository.customModules
    val customPatches: StateFlow<List<PatchDefinition>> = repository.customPatches

    suspend fun saveCustomModule(
        existingId: String?,
        name: String,
        description: String,
        permissions: List<String>,
        hasAssetOverlay: Boolean,
        overlayUri: Uri?,
        hasScript: Boolean,
        script: String?,
        scriptApplyToAll: Boolean,
    ): CustomModule = repository.saveCustomModule(
        existingId, name, description, permissions, hasAssetOverlay, overlayUri,
        hasScript, script, scriptApplyToAll,
    )

    suspend fun importCustomModule(uri: Uri): CustomModule = repository.importCustomModule(uri)

    suspend fun exportCustomModule(id: String, uri: Uri) = repository.exportCustomModule(id, uri)

    suspend fun deleteCustomModule(id: String): Boolean = repository.deleteCustomModule(id)

    suspend fun loadCustomModuleScript(id: String): String? = repository.loadCustomModuleScript(id)

    suspend fun validateScript(source: String) = repository.validateCustomModuleScript(source)

    suspend fun importScript(uri: Uri): String = repository.importScript(uri)

    suspend fun exportScript(source: String, uri: Uri) = repository.exportScript(source, uri)

    suspend fun testScript(source: String, uri: Uri): ScriptTestResult = repository.testScript(source, uri)

    suspend fun inspectApk(uri: Uri): ApkMetadata = repository.inspectUri(uri)

    suspend fun inspectOverlay(uri: Uri): OverlayMetadata = repository.inspectOverlayUri(uri)

    fun startBuild(
        uri: Uri,
        targetId: String,
        selectedPatchIds: Set<String>,
        removedPermissions: Set<String>,
        overlayUri: Uri? = null,
    ): String = repository.startBuild(uri, targetId, selectedPatchIds, removedPermissions, overlayUri)

    fun cancelJob(id: String) = repository.cancelJob(id)

    fun deleteJob(id: String) = repository.deleteJob(id)

    fun clearFinished() = repository.clearFinished()
}
