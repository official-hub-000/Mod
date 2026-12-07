package com.modstudio.app.patcher

import com.android.apksig.ApkSigner as AndroidApkSigner
import com.android.apksig.ApkVerifier
import java.io.File

object ApkSigner {

    fun sign(
        input: File,
        output: File,
        minSdk: Int,
        signerConfig: AndroidApkSigner.SignerConfig,
    ) {
        require(input.isFile) { "Unsigned APK is missing" }
        require(input.canonicalFile != output.canonicalFile) { "Input and output APKs must differ" }
        output.parentFile?.mkdirs()
        if (output.exists()) output.delete()

        AndroidApkSigner.Builder(listOf(signerConfig))
            .setInputApk(input)
            .setOutputApk(output)
            .setMinSdkVersion(minSdk.coerceAtLeast(1))
            .setOtherSignersSignaturesPreserved(false)
            .setV1SigningEnabled(true)
            .setV2SigningEnabled(true)
            .setV3SigningEnabled(true)
            .build()
            .sign()

        val verification = ApkVerifier.Builder(output)
            .setMinCheckedPlatformVersion(minSdk.coerceAtLeast(1))
            .build()
            .verify()

        check(verification.isVerified) {
            verification.errors.joinToString("; ") { "${it.name}: ${it.message}" }
                .ifBlank { "APK signature verification failed" }
        }
    }
}
