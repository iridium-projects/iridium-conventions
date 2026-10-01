package cc.asylum.iridium.conventions

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.gradle.testing.jacoco.tasks.JacocoReport

class IridiumTestPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.pluginManager.apply("java")
        project.pluginManager.apply("jacoco")
        project.repositories.mavenCentral()
        project.extensions.getByType(org.gradle.testing.jacoco.plugins.JacocoPluginExtension::class.java).toolVersion = "0.8.15"

        project.dependencies {
            add("testImplementation", "org.junit.jupiter:junit-jupiter:6.1.3")
            add("testImplementation", "org.mockito:mockito-core:5.24.0")
            add("testImplementation", "org.mockito:mockito-junit-jupiter:5.24.0")
            add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher")
        }

        project.tasks.withType<Test>().configureEach {
            useJUnitPlatform()
        }
        project.tasks.withType<JacocoReport>().configureEach {
            reports.xml.required.set(true)
        }

        if (project == project.rootProject) {
            project.gradle.projectsEvaluated {
                val tested = (listOf(project) + project.subprojects)
                    .filter { it.plugins.hasPlugin(JavaPlugin::class.java) && it.file("src/test").isDirectory }
                    .distinct()
                project.tasks.register("covered") {
                    group = LifecycleBasePlugin.VERIFICATION_GROUP
                    description = "Line coverage across all modules."

                    dependsOn(tested.map { it.tasks.named("jacocoTestReport") })
                    val reports = tested.map { it.layout.buildDirectory.file("reports/jacoco/test/jacocoTestReport.xml") }
                    val badge = project.layout.projectDirectory.file("img/coverage.json")

                    inputs.files(reports)
                    outputs.file(badge)
                    doLast {
                        badge.asFile.parentFile.mkdirs()
                        badge.asFile.writeText(CoverageBadge.of(reports.map { it.get().asFile }))
                    }
                }
            }
        }
    }
}
