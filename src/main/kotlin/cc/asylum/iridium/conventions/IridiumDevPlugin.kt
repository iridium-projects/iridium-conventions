package cc.asylum.iridium.conventions

import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings
import java.util.Properties

class IridiumDevPlugin : Plugin<Settings> {
    override fun apply(settings: Settings) {
        val dev = settings.extensions.create("iridiumDev", IridiumDevExtension::class.java, settings)
        if (isDisabled(settings)) {
            return
        }
        val configured = pathsFrom(settings)
        if (configured.isNotEmpty()) {
            configured.forEach(dev::from)
            return
        }
        val sibling = settings.settingsDir.resolve("../iridium-framework").canonicalFile
        if (sibling.resolve("settings.gradle.kts").isFile || sibling.resolve("settings.gradle").isFile) {
            dev.from(sibling)
        }
        settings.gradle.projectsLoaded {
            rootProject.extensions.add("iridiumDev", dev)
        }
    }

    private fun isDisabled(settings: Settings): Boolean {
        val explicit = settings.providers.gradleProperty("iridium.dev")
            .orElse(settings.providers.environmentVariable("IRIDIUM_DEV"))
            .orElse("")
            .get()
            .trim()
        val value = explicit.ifEmpty { localProperties(settings).getProperty("iridium.dev").orEmpty() }
        return value.equals("false", ignoreCase = true) || value == "0"
    }

    private fun pathsFrom(settings: Settings): List<String> {
        val providers = settings.providers
        val explicit = providers.gradleProperty("iridium.dev.path")
            .orElse(providers.gradleProperty("iridium.framework.path"))
            .orElse(providers.environmentVariable("IRIDIUM_DEV_PATH"))
            .orElse(providers.environmentVariable("IRIDIUM_FRAMEWORK_PATH"))
            .orElse("")
            .get()
            .trim()

        val spec = explicit.ifEmpty {
            val props = localProperties(settings)
            sequenceOf("iridium.dev.path", "iridium.framework.path")
                .mapNotNull { props.getProperty(it)?.trim()?.takeIf(String::isNotEmpty) }
                .firstOrNull()
                .orEmpty()
        }

        if (spec.isEmpty()) {
            return emptyList()
        }

        return spec.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    }

    private fun localProperties(settings: Settings): Properties {
        val props = Properties()
        val local = settings.settingsDir.resolve("local.properties")
        if (local.isFile) {
            local.reader().use { props.load(it) }
        }

        return props
    }
}
