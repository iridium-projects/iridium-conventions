pluginManagement {
    repositories {
        maven {
            url = uri("https://nexus.int.yyuh.de/repository/maven-public")
        }
        maven {
            url = uri("https://nexus.int.yyuh.de/repository/maven-snapshots")
        }
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}

rootProject.name = "iridium-conventions"
