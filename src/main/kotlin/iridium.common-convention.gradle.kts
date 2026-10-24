plugins {
    `java-library`
}

group = "cc.asylum"
version = providers.gradleProperty("releaseVersion").getOrElse("0.0.1")

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    maven {
        url = uri("https://nexus.int.yyuh.de/repository/maven-public")
    }
    maven {
        url = uri("https://nexus.int.yyuh.de/repository/maven-snapshots")
    }
    mavenCentral()
    maven {
        url = uri("https://maven.iridium4j.io/releases")
    }
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
    testCompileOnly("org.projectlombok:lombok:1.18.48")
    testAnnotationProcessor("org.projectlombok:lombok:1.18.48")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}


