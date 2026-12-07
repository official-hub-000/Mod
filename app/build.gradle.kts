import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URI
import java.security.MessageDigest
import java.util.zip.ZipFile

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.modstudio.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.modstudio.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/DEPENDENCIES",
                "/META-INF/LICENSE*",
                "/META-INF/versions/9/OSGI-INF/MANIFEST.MF",
            )
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.all {
            it.testLogging {
                events("passed", "skipped", "failed")
                exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

val facebookPatchBundleVersion = "0.27.0"
val facebookPatchBundleUrl =
    "https://github.com/SysAdminDoc/HushFacebook/releases/download/v$facebookPatchBundleVersion/patches-$facebookPatchBundleVersion.mpp"
val facebookPatchBundleSize = 11_372_884L
val facebookPatchBundleSha256 = "4ada487d8d55480592fe2bfca601638f9bf953a02feee23cc4a394fe11e4ca99"
val facebookAssetsDir = layout.buildDirectory.dir("generated/facebookAssets")
val facebookResourcesDir = layout.buildDirectory.dir("generated/facebookResources")

fun sha256(file: File): String = MessageDigest.getInstance("SHA-256")
    .digest(file.readBytes())
    .joinToString("") { "%02x".format(it) }

val prepareFacebookPatches by tasks.registering {
    outputs.cacheIf { false }
    outputs.upToDateWhen { false }
    group = "build setup"
    description = "Downloads the pinned Hushfacebook bundle and exposes its extension resources to the app class loader."
    inputs.property("bundleUrl", facebookPatchBundleUrl)
    inputs.property("bundleSize", facebookPatchBundleSize)
    inputs.property("bundleSha256", facebookPatchBundleSha256)
    outputs.dir(facebookAssetsDir)
    outputs.dir(facebookResourcesDir)
    doLast {
        val assets = facebookAssetsDir.get().asFile
        val resources = facebookResourcesDir.get().asFile
        assets.mkdirs()
        resources.mkdirs()
        val bundle = assets.resolve("facebook/patches-$facebookPatchBundleVersion.mpp")
        bundle.parentFile?.mkdirs()
        if (!bundle.isFile || bundle.length() != facebookPatchBundleSize ||
            sha256(bundle) != facebookPatchBundleSha256
        ) {
            val temporary = bundle.resolveSibling(bundle.name + ".part")
            temporary.delete()
            val connection = URI(facebookPatchBundleUrl).toURL().openConnection()
            connection.connectTimeout = 30_000
            connection.readTimeout = 120_000
            connection.getInputStream().use { input ->
                temporary.outputStream().use { output -> input.copyTo(output) }
            }
            check(temporary.length() == facebookPatchBundleSize) {
                "Hushfacebook bundle size mismatch: expected $facebookPatchBundleSize bytes, got ${temporary.length()}"
            }
            val actualSha256 = sha256(temporary)
            check(actualSha256 == facebookPatchBundleSha256) {
                "Hushfacebook bundle SHA-256 mismatch: expected $facebookPatchBundleSha256, got $actualSha256"
            }
            check(temporary.renameTo(bundle)) { "Could not store the Hushfacebook bundle" }
        }
        ZipFile(bundle).use { zip ->
            listOf("extensions/shared.mpe", "extensions/facebook.mpe").forEach { name ->
                val entry = zip.getEntry(name) ?: error("Hushfacebook bundle is missing $name")
                val target = resources.resolve(name)
                target.parentFile?.mkdirs()
                zip.getInputStream(entry).use { input -> target.outputStream().use { output -> input.copyTo(output) } }
            }
        }
    }
}

android.sourceSets.getByName("main").assets.srcDir(facebookAssetsDir)
android.sourceSets.getByName("main").resources.srcDir(facebookResourcesDir)
tasks.named("preBuild") { dependsOn(prepareFacebookPatches) }
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    dependsOn(prepareFacebookPatches)
    systemProperty(
        "facebookPatchBundle",
        facebookAssetsDir.get().file("facebook/patches-$facebookPatchBundleVersion.mpp").asFile.absolutePath,
    )
    systemProperty("facebookPatchResources", facebookResourcesDir.get().asFile.absolutePath)
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.apksig)
    implementation(libs.bouncycastle.bcpkix)
    implementation(libs.bouncycastle.bcprov)
    implementation(libs.morphe.patcher)
    implementation(libs.rhino)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    // Replace Android's org.json stubs in JVM tests (provenance and signing checks).
    testImplementation(libs.json)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.compose.ui.test.junit4)
}
