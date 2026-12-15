plugins {
    id("iridium.common-convention")
    `maven-publish`
}

val releaseVersion = providers.gradleProperty("releaseVersion").getOrElse("0.0.1")

version = releaseVersion

java {
    withSourcesJar()
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    add("api", libs.findLibrary("iridium-core").get())
    add("compileOnly", libs.findLibrary("iridium-codegen").get())
    add("annotationProcessor", libs.findLibrary("iridium-codegen").get())
    add("annotationProcessor", libs.findLibrary("iridium-core").get())
    add("annotationProcessor", libs.findLibrary("iridium-web").get())
    add("annotationProcessor", libs.findLibrary("iridium-config").get())
    add("annotationProcessor", libs.findLibrary("iridium-ws").get())
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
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
