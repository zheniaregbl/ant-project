package com.nimain.antproject.core.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.nimain.antproject.core.data.settings.SETTINGS_FILE_NAME
import com.nimain.antproject.core.data.settings.createSettingsDataStore
import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
internal actual val settingsPlatformModule =
    module {
        single<DataStore<Preferences>> {
            val directory =
                NSFileManager.defaultManager.URLForDirectory(
                    directory = NSApplicationSupportDirectory,
                    inDomain = NSUserDomainMask,
                    appropriateForURL = null,
                    create = true,
                    error = null,
                )
            val path =
                requireNotNull(directory?.path) {
                    "Cannot resolve Application Support directory"
                }

            createSettingsDataStore { path.toPath() / SETTINGS_FILE_NAME }
        }
    }
