package com.modstudio.app.patcher

import android.util.Base64
import com.android.apksig.ApkSigner
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.File
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Date

/**
 * Keeps one local signing identity so builds from this installation can update each other.
 *
 * This is deliberately an app-private debug/local identity, not a release distribution key.
 * Clearing app data or uninstalling the app creates a new identity on the next build.
 */
class SigningIdentityStore(filesDir: File) {

    private val keyStoreFile = File(filesDir, "signing/modstudio-local.p12")
    private val passwordFile = File(filesDir, "signing/password")
    private val provider = BouncyCastleProvider()
    private val lock = Any()

    fun signerConfig(): ApkSigner.SignerConfig = synchronized(lock) {
        keyStoreFile.parentFile?.mkdirs()
        val password = readOrCreatePassword()
        val keyStore = loadOrCreateKeyStore(password)
        val privateKey = keyStore.getKey(KEY_ALIAS, password) as? PrivateKey
            ?: error("Local signing key is missing")
        val certificate = keyStore.getCertificate(KEY_ALIAS) as? X509Certificate
            ?: error("Local signing certificate is missing")

        ApkSigner.SignerConfig.Builder(
            SIGNER_NAME,
            privateKey,
            listOf(certificate),
        ).build()
    }

    private fun readOrCreatePassword(): CharArray {
        if (passwordFile.isFile) {
            val encoded = passwordFile.readText().trim()
            require(encoded.isNotEmpty()) { "Local signing password file is empty" }
            return encoded.toCharArray()
        }

        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
        passwordFile.writeText(encoded)
        return encoded.toCharArray()
    }

    private fun loadOrCreateKeyStore(password: CharArray): KeyStore {
        val keyStore = KeyStore.getInstance(KEY_STORE_TYPE)
        if (keyStoreFile.isFile && keyStoreFile.length() > 0) {
            keyStoreFile.inputStream().use { keyStore.load(it, password) }
            if (keyStore.containsAlias(KEY_ALIAS)) return keyStore
            error("Local signing keystore does not contain the expected key")
        }

        val keyPair = KeyPairGenerator.getInstance("RSA").apply {
            initialize(3072)
        }.generateKeyPair()
        val now = System.currentTimeMillis()
        val certificate = createCertificate(
            keyPair.public,
            keyPair.private,
            Date(now - DAY_MILLIS),
            Date(now + CERTIFICATE_VALIDITY_DAYS * DAY_MILLIS),
        )

        keyStore.load(null, password)
        keyStore.setKeyEntry(
            KEY_ALIAS,
            keyPair.private,
            password,
            arrayOf(certificate),
        )
        keyStoreFile.outputStream().use { keyStore.store(it, password) }
        return keyStore
    }

    private fun createCertificate(
        publicKey: java.security.PublicKey,
        privateKey: PrivateKey,
        notBefore: Date,
        notAfter: Date,
    ): X509Certificate {
        val name = X500Name("CN=Mod Studio Local Signer, O=Mod Studio, C=BD")
        val serial = BigInteger.valueOf(System.currentTimeMillis())
        val builder = JcaX509v3CertificateBuilder(
            name,
            serial,
            notBefore,
            notAfter,
            name,
            publicKey,
        )
        val signer = JcaContentSignerBuilder("SHA256withRSA")
            .setProvider(provider)
            .build(privateKey)
        return JcaX509CertificateConverter()
            .setProvider(provider)
            .getCertificate(builder.build(signer))
    }

    private companion object {
        const val KEY_STORE_TYPE = "PKCS12"
        const val KEY_ALIAS = "modstudio-local"
        const val SIGNER_NAME = "ModStudio"
        const val DAY_MILLIS = 24L * 60L * 60L * 1000L
        const val CERTIFICATE_VALIDITY_DAYS = 3650L
    }
}
