// settings для сборки только сервера (Docker-образ): Android-модуль app
// требует Android SDK, которому не место в образе сервера.
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

rootProject.name = "cursq"
include(":server")
