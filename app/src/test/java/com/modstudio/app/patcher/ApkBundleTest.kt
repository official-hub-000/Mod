package com.modstudio.app.patcher

import com.android.apksig.ApkVerifier
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class ApkBundleTest {

    @Test
    fun `inspect recognizes base and split APKs in a bundle`() {
        val directory = Files.createTempDirectory("modstudio-bundle-inspect-").toFile()
        try {
            val bundle = File(directory, "source.apks")
            writeBundle(bundle, directory)

            val metadata = ApkInspector.inspect(bundle)

            assertTrue(metadata.isBundle)
            assertEquals(1, metadata.splitCount)
            assertEquals("com.example.app", metadata.packageName)
            assertEquals("1.0", metadata.versionName)
            assertEquals(1L, metadata.versionCode)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun `bundle build patches base, preserves provenance, and signs every APK`() {
        val directory = Files.createTempDirectory("modstudio-bundle-build-").toFile()
        try {
            val source = File(directory, "source.apks")
            writeBundle(source, directory)
            val metadata = ApkInspector.inspect(source)
            val output = File(directory, "patched.apks")

            ApkPatchRunner(SigningIdentityStore(File(directory, "signing"))).run(
                source = source,
                metadata = metadata,
                selectedPatchIds = setOf("core.permissions"),
                provenancePatchIds = setOf("core.permissions", "facebook.hush.accent_color"),
                removedPermissions = setOf("android.permission.CAMERA"),
                overlayFile = null,
                output = output,
                onProgress = { _, _ -> },
            )

            assertTrue(output.isFile && output.length() > 0)
            ZipFile(output).use { zip ->
                assertEquals(2, zip.size())
                assertTrue(zip.getEntry("base.apk") != null)
                assertTrue(zip.getEntry("split_config.apk") != null)
                listOf("base.apk", "split_config.apk").forEach { name ->
                    val apk = File(directory, "verify-$name")
                    zip.getInputStream(zip.getEntry(name)).use { input ->
                        apk.outputStream().use { output -> input.copyTo(output) }
                    }
                    val verification = ApkVerifier.Builder(apk)
                        .setMinCheckedPlatformVersion(26)
                        .build()
                        .verify()
                    assertTrue(verification.isVerified)
                    ZipFile(apk).use { patchedApk ->
                        val provenance = JSONObject(
                            patchedApk.getInputStream(
                                requireNotNull(patchedApk.getEntry("assets/modstudio/applied-patches.json")),
                            ).use { it.readBytes().toString(Charsets.UTF_8) },
                        )
                        val patches = provenance.getJSONArray("patches")
                        assertEquals(2, patches.length())
                        assertEquals("core.permissions", patches.getString(0))
                        assertEquals("Accent color", patches.getString(1))
                    }
                }
            }

            ZipFile(output).use { zip ->
                val base = File(directory, "base.apk")
                zip.getInputStream(zip.getEntry("base.apk")).use { input ->
                    base.outputStream().use { output -> input.copyTo(output) }
                }
                ZipFile(base).use { baseZip ->
                    val manifest = BinaryXml.parse(
                        baseZip.getInputStream(baseZip.getEntry("AndroidManifest.xml")).use { it.readBytes() },
                    )
                    assertTrue(manifest.none { it.attributeValue("name") == "android.permission.CAMERA" })
                }
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    private fun writeBundle(bundle: File, directory: File) {
        val base = File(directory, "base-source.apk")
        ZipOutputStream(base.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
            zip.write(
                BinaryXmlTestManifest.bytes(
                    permissions = listOf("android.permission.CAMERA", "android.permission.INTERNET"),
                ),
            )
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("classes.dex"))
            zip.write(byteArrayOf(1, 2, 3, 4))
            zip.closeEntry()
        }
        val split = File(directory, "split-source.apk")
        ZipOutputStream(split.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
            zip.write(BinaryXmlTestManifest.bytes(splitName = "config"))
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("lib/arm64-v8a/libexample.so"))
            zip.write(ByteArray(32))
            zip.closeEntry()
        }
        ZipOutputStream(bundle.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("info.json"))
            zip.write("{\"name\":\"Example\"}".toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            listOf("base.apk" to base, "split_config.apk" to split).forEach { (name, apk) ->
                zip.putNextEntry(ZipEntry(name))
                apk.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }
}
