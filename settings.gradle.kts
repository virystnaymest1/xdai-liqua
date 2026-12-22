pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        // Google-hosted mirror of Maven Central avoids transient 429 responses.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Keep this before Maven Central so dependencies can fall back to a separate host.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
    }
}

rootProject.name = "Apkforge Workflow Fix"
include(":app")
