package com.modstudio.app.patcher

import android.os.Build
import hushfacebook.superpack.DecodeStore
import hushfacebook.superpack.StorelessApk
import java.io.File
import java.util.zip.ZipFile

/**
 * Opens the Superpack DEX store used by Facebook's Android 9+ build with the native decoder
 * shipped in that APK, verifies every decoded DEX against Facebook's metadata, and rewrites the
 * base APK to the store-less layout used by Morphe.
 *
 * The decoder and rewrite are adapted from Hush Unpacker 0.27.0 (GPL-3.0). See
 * `facebook-patches-NOTICE.txt` in the app resources.
 */
internal object FacebookSuperpackUnpacker {

    private const val SECONDARY_DIR = "assets/secondary-program-dex-jars/"
    private const val METADATA = SECONDARY_DIR + "metadata.txt"
    private const val STORE = SECONDARY_DIR + "store-0.dex.spo"
    private val ABIS = listOf("arm64-v8a", "armeabi-v7a")

    fun isPacked(apk: File): Boolean = ZipFile(apk).use { zip -> zip.getEntry(STORE) != null }

    fun unpack(
        apk: File,
        workDirectory: File,
        libraryDirectory: File = workDirectory,
        checkCancelled: () -> Unit,
    ): File {
        require(workDirectory.isDirectory || workDirectory.mkdirs()) {
            "Could not create the Facebook unpacking directory"
        }
        checkCancelled()
        val library = extractLibrary(apk, workDirectory, libraryDirectory)
        val store = File(workDirectory, "store-0.dex.spo")
        val metadata = File(workDirectory, "metadata.txt")
        ZipFile(apk).use { zip ->
            zip.getEntry(STORE)?.also { entry ->
                zip.getInputStream(entry).use { input -> store.outputStream().use { output -> input.copyTo(output) } }
            } ?: error("This Facebook APK has no compressed DEX store")
            zip.getEntry(METADATA)?.also { entry ->
                zip.getInputStream(entry).use { input -> metadata.outputStream().use { output -> input.copyTo(output) } }
            } ?: error("This Facebook APK has no secondary DEX metadata")
        }

        val decoded = File(workDirectory, "decoded-dex").apply { mkdirs() }
        val verified = DecodeStore.decode(library, store, metadata, decoded) { checkCancelled() }
        check(verified) { "Facebook's DEX store did not pass integrity verification" }
        checkCancelled()

        val output = File(workDirectory, "base-storeless.apk")
        StorelessApk.convert(apk, decoded, output)
        check(output.isFile && output.length() > 0) { "Could not write the unpacked Facebook APK" }
        return output
    }

    private fun extractLibrary(apk: File, workDirectory: File, libraryDirectory: File): File {
        val supportedAbis = Build.SUPPORTED_ABIS.toSet()
        val abi = ZipFile(apk).use { zip ->
            ABIS.firstOrNull { it in supportedAbis && zip.getEntry("lib/$it/libsuperpack-jni.so") != null }
        } ?: error("This Facebook APK has no Superpack decoder for this device's ARM architecture")

        check(libraryDirectory.isDirectory || libraryDirectory.mkdirs()) {
            "Could not create the Superpack library directory"
        }
        val extracted = File(workDirectory, "libsuperpack-jni.so")
        ZipFile(apk).use { zip ->
            val entry = zip.getEntry("lib/$abi/libsuperpack-jni.so")
                ?: error("This Facebook APK has no Superpack decoder for $abi")
            zip.getInputStream(entry).use { input ->
                extracted.outputStream().use { output -> input.copyTo(output) }
            }
        }
        // System.load keeps natives for the process lifetime. Reuse one immutable, content-addressed
        // path so a second Facebook build in the same app process does not register them twice.
        val hash = FileHasher.sha256(extracted).lowercase().replace(":", "")
        val library = File(libraryDirectory, "libsuperpack-jni-$hash.so")
        if (library.isFile && FileHasher.sha256(library).lowercase().replace(":", "") == hash) {
            check(extracted.delete()) { "Could not remove the temporary Superpack decoder" }
        } else {
            library.delete()
            check(extracted.renameTo(library)) { "Could not store Facebook's Superpack decoder" }
        }
        check(
            library.setReadable(true, false) &&
                library.setExecutable(true, false) &&
                library.setWritable(false, false),
        ) {
            "Could not prepare Facebook's Superpack decoder"
        }
        return library
    }
}
