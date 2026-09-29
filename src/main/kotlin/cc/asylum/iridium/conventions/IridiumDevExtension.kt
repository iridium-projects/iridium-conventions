package cc.asylum.iridium.conventions

import org.gradle.api.initialization.Settings
import java.io.File
import javax.inject.Inject

abstract class IridiumDevExtension @Inject constructor(
    private val settings: Settings,
) {
    private val included = mutableSetOf<File>()

    fun from(vararg paths: Any) {
        paths.forEach { from(it) }
    }

    fun from(path: Any) {
        val dir = resolve(path)
        if (!dir.isDirectory) {
            error("iridium.dev: path does not exist: $dir")
        }
        if (included.add(dir)) {
            settings.includeBuild(dir)
        }
    }

    private fun resolve(path: Any): File {
        val raw = when (path) {
            is File -> path
            else -> File(path.toString().trim())
        }
        val home = System.getProperty("user.home")
        val expanded = when {
            raw.path == "~" -> File(home)
            raw.path.startsWith("~/") || raw.path.startsWith("~\\") -> File(home, raw.path.substring(2))
            else -> raw
        }
        return if (expanded.isAbsolute) {
            expanded.canonicalFile
        } else {
            settings.settingsDir.resolve(expanded.path).canonicalFile
        }
    }
}
