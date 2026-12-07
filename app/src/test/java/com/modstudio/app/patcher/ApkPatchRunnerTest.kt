package com.modstudio.app.patcher

import com.android.apksig.ApkVerifier
import com.modstudio.app.model.ApkMetadata
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class ApkPatchRunnerTest {

    @Test
    fun `overlay build replaces and adds assets then signs output`() {
        val directory = Files.createTempDirectory("modstudio-runner-").toFile()
        try {
            val source = File(directory, "source.apk")
            ZipOutputStream(source.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write(BinaryXmlTestManifest.bytes())
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("classes.dex"))
                zip.write(byteArrayOf(1, 2, 3, 4))
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("assets/config.json").apply {
                    method = ZipEntry.STORED
                    size = 5L
                    compressedSize = 5L
                    crc = CRC32().apply { update("stock".toByteArray(Charsets.UTF_8)) }.value
                    time = 1_700_000_000_000L
                    extra = byteArrayOf(0x55, 0x54, 5, 0, 1, 0, 0, 0, 0)
                })
                zip.write("stock".toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("lib/arm64-v8a/libexample.so").apply {
                    time = 1_700_000_000_000L
                    extra = byteArrayOf(0x55, 0x54, 5, 0, 1, 0, 0, 0, 0)
                    method = ZipEntry.STORED
                    size = 256L
                    compressedSize = 256L
                    crc = CRC32().apply { update(ByteArray(256)) }.value
                })
                zip.write(ByteArray(256))
                zip.closeEntry()
            }

            val overlay = File(directory, "overlay.zip")
            ZipOutputStream(overlay.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("assets/config.json"))
                zip.write("patched".toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("assets/new.txt"))
                zip.write("new".toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            val output = File(directory, "patched.apk")
            val metadata = ApkMetadata(
                packageName = "com.example.app",
                versionName = "1.0",
                versionCode = 1L,
                minSdk = 26,
                targetSdk = 35,
                label = "Example",
                permissions = emptyList(),
                activities = emptyList(),
                fileSizeBytes = source.length(),
                sha256 = FileHasher.sha256(source),
            )

            ApkPatchRunner(SigningIdentityStore(File(directory, "signing"))).run(
                source = source,
                metadata = metadata,
                selectedPatchIds = setOf("core.asset_overlay"),
                removedPermissions = emptySet(),
                overlayFile = overlay,
                output = output,
                onProgress = { _, _ -> },
            )

            assertTrue(output.isFile && output.length() > 0)
            ZipFile(output).use { zip ->
                assertEquals("patched", readEntry(zip, "assets/config.json"))
                assertEquals("new", readEntry(zip, "assets/new.txt"))
                val parsedManifest = BinaryXml.parse(
                    zip.getInputStream(zip.getEntry("AndroidManifest.xml")).use { it.readBytes() },
                )
                assertEquals("manifest", parsedManifest.first().name)
                assertEquals("com.example.app", parsedManifest.first().attributeValue("package"))
                val provenance = JSONObject(
                    readEntry(zip, "assets/modstudio/applied-patches.json"),
                )
                assertEquals("Mod Studio", provenance.getString("generator"))
                assertEquals("core.asset_overlay", provenance.getJSONArray("patches").getString(0))
                assertEquals("com.example.app", provenance.getString("packageName"))
                assertEquals(metadata.sha256, provenance.getString("sourceSha256"))
                assertEquals(2, provenance.getInt("overlayEntryCount"))
            }

            val verification = ApkVerifier.Builder(output)
                .setMinCheckedPlatformVersion(26)
                .build()
                .verify()
            assertTrue(verification.isVerified)
            ApkZipEntryFactory.verifyStoredAlignment(output)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun `permission build edits manifest then signs output`() {
        val directory = Files.createTempDirectory("modstudio-permissions-").toFile()
        try {
            val source = File(directory, "source.apk")
            ZipOutputStream(source.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write(
                    BinaryXmlTestManifest.bytes(
                        permissions = listOf(
                            "android.permission.CAMERA",
                            "android.permission.INTERNET",
                        ),
                    ),
                )
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("classes.dex"))
                zip.write(byteArrayOf(1, 2, 3, 4))
                zip.closeEntry()
            }

            val output = File(directory, "patched.apk")
            ApkPatchRunner(SigningIdentityStore(File(directory, "signing"))).run(
                source = source,
                metadata = ApkMetadata(
                    packageName = "com.example.app",
                    versionName = "1.0",
                    versionCode = 1L,
                    minSdk = 26,
                    targetSdk = 35,
                    label = "Example",
                    permissions = listOf(
                        "android.permission.CAMERA",
                        "android.permission.INTERNET",
                    ),
                    activities = emptyList(),
                    fileSizeBytes = source.length(),
                    sha256 = FileHasher.sha256(source),
                ),
                selectedPatchIds = setOf("core.permissions"),
                removedPermissions = setOf("android.permission.CAMERA"),
                overlayFile = null,
                output = output,
                onProgress = { _, _ -> },
            )

            ZipFile(output).use { zip ->
                val manifest = BinaryXml.parse(
                    zip.getInputStream(zip.getEntry("AndroidManifest.xml")).use { it.readBytes() },
                )
                val permissions = manifest
                    .filter { it.name == "uses-permission" }
                    .map { it.attributeValue("name") }
                assertEquals(listOf("android.permission.INTERNET"), permissions)
            }
            val verification = ApkVerifier.Builder(output)
                .setMinCheckedPlatformVersion(26)
                .build()
                .verify()
            assertTrue(verification.isVerified)
            ApkZipEntryFactory.verifyStoredAlignment(output)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun `external patch provenance does not add a universal module`() {
        val directory = Files.createTempDirectory("modstudio-external-provenance-").toFile()
        try {
            val source = File(directory, "source.apk")
            ZipOutputStream(source.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write(BinaryXmlTestManifest.bytes())
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("classes.dex"))
                zip.write(byteArrayOf(1, 2, 3, 4))
                zip.closeEntry()
            }
            val output = File(directory, "patched.apk")
            ApkPatchRunner(SigningIdentityStore(File(directory, "signing"))).run(
                source = source,
                metadata = ApkMetadata(
                    packageName = "com.example.app",
                    versionName = "1.0",
                    versionCode = 1L,
                    minSdk = 26,
                    targetSdk = 35,
                    label = "Example",
                    permissions = emptyList(),
                    activities = emptyList(),
                    fileSizeBytes = source.length(),
                    sha256 = FileHasher.sha256(source),
                ),
                selectedPatchIds = emptySet(),
                provenancePatchIds = setOf("facebook.hush.accent_color"),
                removedPermissions = emptySet(),
                overlayFile = null,
                output = output,
                onProgress = { _, _ -> },
            )

            ZipFile(output).use { zip ->
                val provenance = JSONObject(readEntry(zip, "assets/modstudio/applied-patches.json"))
                val patches = provenance.getJSONArray("patches")
                assertEquals(1, patches.length())
                assertEquals("Accent color", patches.getString(0))
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun `code only build rewrites arbitrary entries then signs output`() {
        val directory = Files.createTempDirectory("modstudio-code-runner-").toFile()
        try {
            val source = File(directory, "source.apk")
            ZipOutputStream(source.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write(BinaryXmlTestManifest.bytes())
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("classes.dex"))
                zip.write("dex-old.string".toByteArray())
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("assets/remove.txt"))
                zip.write("remove".toByteArray())
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("assets/rename.txt"))
                zip.write("rename".toByteArray())
                zip.closeEntry()
            }
            val output = File(directory, "patched.apk")
            val metadata = ApkMetadata(
                packageName = "com.example.app",
                versionName = "1.0",
                versionCode = 1L,
                minSdk = 26,
                targetSdk = 35,
                label = "Example",
                permissions = emptyList(),
                activities = emptyList(),
                fileSizeBytes = source.length(),
                sha256 = FileHasher.sha256(source),
            )

            ApkPatchRunner(SigningIdentityStore(File(directory, "signing"))).run(
                source = source,
                metadata = metadata,
                selectedPatchIds = emptySet(),
                removedPermissions = emptySet(),
                overlayFile = null,
                output = output,
                provenancePatchIds = setOf("custom.code_rewriter"),
                scriptModules = listOf(
                    ScriptModule(
                        id = "custom.code_rewriter",
                        source = """
                            function apply(api) {
                              api.replaceText("classes.dex", "old.string", "new.string", true);
                              api.addText("assets/added.txt", "added");
                              api.rename("assets/rename.txt", "assets/renamed.txt");
                              api.delete("assets/remove.txt");
                            }
                        """.trimIndent(),
                    ),
                ),
                onProgress = { _, _ -> },
            )

            ZipFile(output).use { zip ->
                assertEquals("dex-new.string", readEntry(zip, "classes.dex"))
                assertEquals("added", readEntry(zip, "assets/added.txt"))
                assertEquals("rename", readEntry(zip, "assets/renamed.txt"))
                assertEquals(null, zip.getEntry("assets/remove.txt"))
                val provenance = JSONObject(readEntry(zip, "assets/modstudio/applied-patches.json"))
                assertEquals("custom.code_rewriter", provenance.getJSONArray("patches").getString(0))
            }
            val verification = ApkVerifier.Builder(output)
                .setMinCheckedPlatformVersion(26)
                .build()
                .verify()
            assertTrue(verification.isVerified)
            ApkZipEntryFactory.verifyStoredAlignment(output)
        } finally {
            directory.deleteRecursively()
        }
    }

    private fun readEntry(zip: ZipFile, name: String): String =
        zip.getInputStream(zip.getEntry(name) ?: error("Missing entry $name"))
            .use { it.readBytes().toString(Charsets.UTF_8) }
}
