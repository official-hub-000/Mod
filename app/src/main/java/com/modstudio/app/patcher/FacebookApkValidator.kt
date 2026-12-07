package com.modstudio.app.patcher

import com.android.apksig.ApkVerifier
import java.io.File
import java.security.MessageDigest
import java.security.cert.X509Certificate

/** Rejects repackaged Facebook APKs before their native Superpack decoder is loaded. */
internal object FacebookApkValidator {

    private val FACEBOOK_SIGNER_SHA256 = setOf(
        "e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1",
        "911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27",
    )

    fun requireOriginalFacebook(apk: File) {
        val result = ApkVerifier.Builder(apk).build().verify()
        check(result.isVerified) {
            "Facebook APK signature verification failed: ${result.errors.firstOrNull()?.toString() ?: "invalid signature"}"
        }
        val signers = result.signerCertificates.map { sha256(it.certificate) }
        check(signers.any { it in FACEBOOK_SIGNER_SHA256 }) {
            "Facebook modules require an original Meta-signed Facebook APK"
        }
    }

    private fun sha256(certificate: X509Certificate): String =
        MessageDigest.getInstance("SHA-256")
            .digest(certificate.encoded)
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
