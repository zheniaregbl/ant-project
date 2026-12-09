package com.nimain.antproject.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences

internal const val SETTINGS_FILE_NAME = "settings.preferences_pb"

internal fun createSettingsDataStore(settingsFile: () -> okio.Path): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = settingsFile)
