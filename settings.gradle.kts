// Proje ayarları: eklentilerin ve kütüphanelerin indirileceği depolar + uygulama modülü.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "LaunchpadKumanda"
include(":app")
