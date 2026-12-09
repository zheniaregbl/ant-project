package com.nimain.antproject.core.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.nimain.antproject.core.data.settings.SETTINGS_FILE_NAME
import com.nimain.antproject.core.data.settings.createSettingsDataStore
import okio.Path.Companion.toPath
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val settingsPlatformModule: Module =
    module {
        single<DataStore<Preferences>> {
            val file = androidContext().filesDir.resolve(SETTINGS_FILE_NAME)
            createSettingsDataStore { file.absolutePath.toPath() }
        }
    }
