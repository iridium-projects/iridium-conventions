plugins {
    id("iridium.common-convention")
    `maven-publish`
}

version = providers.gradleProperty("releaseVersion").getOrElse("0.0.1")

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
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "releases"
            url = uri("https://maven.iridium4j.io/releases")
            credentials(PasswordCredentials::class)
        }
    }
}
