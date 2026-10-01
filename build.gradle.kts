plugins {
    `kotlin-dsl`
    `maven-publish`
}

group = "cc.asylum"
version = providers.gradleProperty("releaseVersion").getOrElse("0.0.4")

repositories {
    gradlePluginPortal()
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
            name = "releases"
            url = uri("https://maven.iridium4j.io/releases")
            credentials(PasswordCredentials::class)
        }
    }
}
