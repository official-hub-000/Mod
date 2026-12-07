package com.modstudio.app.data

import android.content.Context
import com.modstudio.app.model.PatchJob
import com.modstudio.app.model.PatchJobStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class JobStore(context: Context) {

    private val file = File(context.filesDir, "studio/jobs.json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }
    private val mutex = Mutex()
    private val _jobs = MutableStateFlow(load())

    val jobs: StateFlow<List<PatchJob>> = _jobs.asStateFlow()

    suspend fun upsert(job: PatchJob) = mutex.withLock {
        val current = _jobs.value
        val updated = (current.filterNot { it.id == job.id } + job)
            .sortedByDescending { it.createdAt }
        _jobs.value = updated
        persist(updated)
    }

    suspend fun remove(id: String) = mutex.withLock {
        val updated = _jobs.value.filterNot { it.id == id }
        _jobs.value = updated
        persist(updated)
    }

    suspend fun clearFinished() = mutex.withLock {
        val updated = _jobs.value.filter { it.isActive }
        _jobs.value = updated
        persist(updated)
    }

    private fun load(): List<PatchJob> {
        if (!file.isFile) return emptyList()
        return runCatching {
            json.decodeFromString<List<PatchJob>>(file.readText())
                .map { job ->
                    if (job.isActive) {
                        job.copy(
                            status = PatchJobStatus.Failed,
                            message = "Interrupted",
                            error = "The app process ended before this build completed.",
                            completedAt = System.currentTimeMillis(),
                        )
                    } else {
                        job
                    }
                }
        }.getOrDefault(emptyList())
    }

    private fun persist(jobs: List<PatchJob>) {
        file.parentFile?.mkdirs()
        val temporary = File(file.parentFile, "${file.name}.tmp")
        temporary.writeText(json.encodeToString(jobs))
        if (!temporary.renameTo(file)) {
            file.delete()
            check(temporary.renameTo(file)) { "Could not persist patch jobs" }
        }
    }
}
