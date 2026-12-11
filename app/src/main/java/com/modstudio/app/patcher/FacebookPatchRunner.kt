package com.modstudio.app.patcher

import android.content.Context
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.loadPatchesFromDex
import com.modstudio.app.data.FacebookPatchCatalog
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Applies the pinned Hushfacebook modules to an unpacked Facebook base APK. */
internal class FacebookPatchRunner(context: Context) {

    private val appContext = context.applicationContext
    val libraryCacheDirectory = File(appContext.filesDir, "facebook-superpack")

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
        val optimizedDirectory = File(appContext.cacheDir, "facebook-dex-opt")
        check(optimizedDirectory.isDirectory || optimizedDirectory.mkdirs()) {
            "Could not create the Facebook DEX optimization directory"
        }
        val patches = try {
            loadPatchesFromDex(setOf(bundle), optimizedDirectory)
                .byPatchesFile
                .values
                .flatten()
        } catch (error: Exception) {
            throw IllegalStateException("Could not load the pinned Facebook module bundle", error)
        } catch (error: LinkageError) {
            throw IllegalStateException("The Facebook module runtime is incompatible with this build", error)
        }
        val patchesByName = patches.associateBy { it.name }
        val selected = selectedIds.map { id ->
            val name = FacebookPatchCatalog.nameForId(id)
                ?: error("Unknown Facebook module: $id")
            patchesByName[name]
                ?: error("The bundled Facebook adapter does not provide '$name'")
        }.toSet()

        val workDirectory = Files.createTempDirectory(appContext.cacheDir.toPath(), "facebook-morphe-").toFile()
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
        val directory = File(appContext.filesDir, "facebook-patches")
        check(directory.isDirectory || directory.mkdirs()) { "Could not create the Facebook module directory" }
        val name = "patches-${FacebookPatchCatalog.BUNDLE_VERSION}.mpp"
        val target = File(directory, name)
        if (target.isFile && target.length() == FACEBOOK_PATCH_BUNDLE_SIZE &&
            FileHasher.sha256(target) == FACEBOOK_PATCH_BUNDLE_SHA256
        ) {
            return target
        }

        val temporary = File.createTempFile("$name-", ".part", directory)
        try {
            appContext.assets.open("facebook/$name").use { input ->
                temporary.outputStream().use { output -> input.copyTo(output) }
            }
            check(temporary.length() == FACEBOOK_PATCH_BUNDLE_SIZE) {
                "Bundled Facebook adapter failed its size check"
            }
            check(FileHasher.sha256(temporary) == FACEBOOK_PATCH_BUNDLE_SHA256) {
                "Bundled Facebook adapter failed its SHA-256 check"
            }
            try {
                Files.move(
                    temporary.toPath(),
                    target.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING,
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temporary.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
            return target
        } finally {
            temporary.delete()
        }
    }

    private companion object {
        const val FACEBOOK_PATCH_BUNDLE_SIZE = 11_372_884L
        const val FACEBOOK_PATCH_BUNDLE_SHA256 = "4ada487d8d55480592fe2bfca601638f9bf953a02feee23cc4a394fe11e4ca99"
    }
}
