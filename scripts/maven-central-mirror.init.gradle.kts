// Keep the standalone Patcher build off Maven Central's rate-limited endpoint. The mirror is
// Google's Maven Central mirror and is added before project repositories.
gradle.beforeSettings {
    pluginManagement.repositories {
        maven {
            name = "GoogleMavenCentralMirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2")
        }
    }
}

allprojects {
    repositories {
        maven {
            name = "GoogleMavenCentralMirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2")
        }
    }
}
