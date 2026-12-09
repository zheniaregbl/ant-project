package com.nimain.antproject.core.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.nimain.antproject.core.data.settings.createSettingsDataStore
import okio.Path.Companion.toPath
import org.koin.dsl.module
import java.io.File

internal actual val settingsPlatformModule =
    module {
        single<DataStore<Preferences>> {
            createSettingsDataStore { appDataDir().absolutePath.toPath() }
        }
    }

private fun appDataDir(): File {
    val home = requireNotNull(System.getProperty("user.home"))
    val osName = System.getProperty("os.name").orEmpty().lowercase()

    val baseDir =
        when {
            "mac" in osName -> File(home, "Library/Application Support")
            "win" in osName -> File(requireNotNull(System.getenv("APPDATA")))
            else ->
                System.getenv("XDG_DATA_HOME")?.let(::File)
                    ?: File(home, ".local/share")
        }

    return baseDir.resolve("Ant")
}
