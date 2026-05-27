// Cấu hình quản lý plugin tập trung
pluginManagement {
    repositories {
        // Kho Google Maven (bắt buộc cho Android)
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        // Kho Maven Central
        mavenCentral()
        // Kho Gradle Plugin Portal
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// Cấu hình kho dependency cho toàn project
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Tên project root
rootProject.name = "MoodMap"
// Khai báo module app
include(":app")
