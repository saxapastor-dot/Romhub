pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "ROM-HUB"
include(":app", ":qubevm")
project(":qubevm").projectDir = file("vendor/QubeVM/qubevm")
