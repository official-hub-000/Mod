package com.modstudio.app.patcher

import android.content.Context
import app.morphe.patcher.PatchException
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.loadPatchesFromDex
import com.modstudio.app.data.FacebookPatchCatalog
import kotlinx.coroutines.runBlocking
import java.io.File

/** Applies the pinned Hushfacebook modules to an unpacked Facebook base APK. */
internal class FacebookPatchRunner(context: Context) {

    private val appContext = context.applicationContext

    fun apply(
        input: File,
        output: File,
        selectedPatchIds: Set<String>,
        checkCancelled: () -> Unit,
        onProgress: (patchName: String, percent: Int) -> Unit,
    ) {
        val selectedIds = selectedPatchIds.filter(FacebookPatchCatalog::isFacebookPatchId).toSet()
        if (selectedIds.isEmpty()) {
            output.parentFile?.mkdirs()
            input.copyTo(output, overwrite = true)
            return
        }
        output.parentFile?.mkdirs()
        if (output.exists()) output.delete()
        checkCancelled()

        val bundle = materializeBundle()
        val optimizedDirectory = File(appContext.cacheDir, "facebook-dex-opt").apply { mkdirs() }
        val patches = loadPatchesFromDex(setOf(bundle), optimizedDirectory)
            .byPatchesFile
            .values
            .flatten()
        val patchesByName = patches.associateBy { it.name }
        val selected = selectedIds.map { id ->
            val name = FacebookPatchCatalog.nameForId(id)
                ?: error("Unknown Facebook module: $id")
            patchesByName[name]
                ?: error("The bundled Facebook adapter does not provide '$name'")
        }.toSet()

        val temporary = File.createTempFile("facebook-morphe-", ".tmp", appContext.cacheDir).apply { delete() }
        val workDirectory = File(appContext.cacheDir, temporary.name).apply { mkdirs() }
        try {
            checkCancelled()
            Patcher(
                PatcherConfig(
                    apkFile = input,
                    temporaryFilesPath = workDirectory,
                    validate = true,
                ),
            ).use { patcher ->
                patcher += selected
                var completed = 0
                runBlocking {
                    patcher().collect { result ->
                        checkCancelled()
                        result.exception?.let { throw PatchException("Facebook module '${result.patch.name}' failed", it) }
                        completed++
                        onProgress(result.patch.name ?: "Facebook module", (10 + completed * 75 / selected.size).coerceAtMost(90))
                    }
                }
                checkCancelled()
                onProgress("Writing patched Facebook APK", 90)
                patcher.writeApk(output)
            }
            check(output.isFile && output.length() > 0) { "Morphe did not produce a Facebook APK" }
        } finally {
            workDirectory.deleteRecursively()
        }
    }

    private fun materializeBundle(): File {
        val directory = File(appContext.filesDir, "facebook-patches").apply { mkdirs() }
        val name = "patches-${FacebookPatchCatalog.BUNDLE_VERSION}.mpp"
        val target = File(directory, name)
        if (target.isFile && target.length() == FACEBOOK_PATCH_BUNDLE_SIZE) return target

        val temporary = File(directory, "$name.part")
        appContext.assets.open("facebook/$name").use { input ->
            temporary.outputStream().use { output -> input.copyTo(output) }
        }
        check(temporary.length() == FACEBOOK_PATCH_BUNDLE_SIZE) {
            "Bundled Facebook adapter failed its size check"
        }
        if (!temporary.renameTo(target)) {
            temporary.copyTo(target, overwrite = true)
            temporary.delete()
        }
        return target
    }

    private companion object {
        const val FACEBOOK_PATCH_BUNDLE_SIZE = 11_372_884L
    }
}
