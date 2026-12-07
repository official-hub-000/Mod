package com.modstudio.app

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.modstudio.app.model.ApkMetadata
import com.modstudio.app.model.OverlayMetadata
import com.modstudio.app.model.PatchJob
import kotlinx.coroutines.flow.StateFlow

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as ModStudioApplication).repository

    val jobs: StateFlow<List<PatchJob>> = repository.jobs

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
