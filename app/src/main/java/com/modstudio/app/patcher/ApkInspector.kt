package com.modstudio.app.patcher

import com.modstudio.app.model.ApkMetadata
import java.io.File
import java.util.zip.ZipFile

object ApkInspector {

    private const val MANIFEST_ENTRY = "AndroidManifest.xml"

    fun inspect(
        apk: File,
        checkCancelled: () -> Unit = {},
    ): ApkMetadata {
        require(apk.isFile && apk.length() > 0) { "APK file is missing or empty" }
        ApkInputValidator.validate(apk, checkCancelled)

        val manifestBytes = ZipFile(apk).use { zip ->
            val entry = zip.getEntry(MANIFEST_ENTRY)
                ?: error("This ZIP file does not contain an AndroidManifest.xml")
            zip.getInputStream(entry).use { it.readBytes() }
        }

        val elements = BinaryXml.parse(manifestBytes)
        val manifest = elements.firstOrNull { it.name == "manifest" }
            ?: error("AndroidManifest.xml has no manifest element")

        val packageName = manifest.attributeValue("package")?.takeIf { it.isNotBlank() }
            ?: error("APK manifest does not declare a package name")
        val versionName = manifest.attributeValue("versionName") ?: "unknown"
        val versionCode = manifest.attribute("versionCode")?.intValue?.toLong() ?: 0L

        val usesSdk = elements.firstOrNull { it.name == "uses-sdk" }
        val permissions = elements
            .asSequence()
            .filter { it.name == "uses-permission" || it.name == "uses-permission-sdk-23" }
            .mapNotNull { it.attributeValue("name") }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
            .toList()

        val activities = elements
            .asSequence()
            .filter { it.name == "activity" || it.name == "activity-alias" }
            .mapNotNull { it.attributeValue("name") }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
            .toList()

        return ApkMetadata(
            packageName = packageName,
            versionName = versionName,
            versionCode = versionCode,
            minSdk = usesSdk?.attribute("minSdkVersion")?.intValue,
            targetSdk = usesSdk?.attribute("targetSdkVersion")?.intValue,
            label = elements.firstOrNull { it.name == "application" }
                ?.attributeValue("label"),
            permissions = permissions,
            activities = activities,
            fileSizeBytes = apk.length(),
            sha256 = FileHasher.sha256(apk, checkCancelled),
        )
    }
}
