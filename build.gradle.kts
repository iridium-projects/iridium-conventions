plugins {
    `kotlin-dsl`
    `maven-publish`
}

group = "cc.asylum"
val releaseVersion = providers.gradleProperty("releaseVersion").getOrElse("0.0.4")
version = releaseVersion

repositories {
    gradlePluginPortal()
    maven {
        url = uri("https://nexus.int.yyuh.de/repository/maven-public")
    }
    maven {
        url = uri("https://nexus.int.yyuh.de/repository/maven-snapshots")
    }
    mavenCentral()
}

gradlePlugin {
    plugins {
        create("iridiumDev") {
            id = "iridium.dev"
            implementationClass = "cc.asylum.iridium.conventions.IridiumDevPlugin"
        }
        create("iridiumTest") {
            id = "iridium.test"
            implementationClass = "cc.asylum.iridium.conventions.IridiumTestPlugin"
        }
    }
}

publishing {
    repositories {
        maven {
            name = "nexus"
            url = uri(
                if (releaseVersion.endsWith("-SNAPSHOT")) {
                    "https://nexus.int.yyuh.de/repository/maven-snapshots"
                } else {
                    "https://nexus.int.yyuh.de/repository/maven-releases"
                },
            )
            credentials(PasswordCredentials::class)
        }
    }
}
