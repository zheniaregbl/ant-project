package com.nimain.antproject.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.nimain.antproject.core.domain.settings.ThemeMode
import com.nimain.antproject.core.domain.settings.ThemeSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val themeModeKey = stringPreferencesKey("theme_mode")

internal class DefaultThemeSettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : ThemeSettingsRepository {
    override val themeMode: Flow<ThemeMode> =
        dataStore.data.map { preferences ->
            when (preferences[themeModeKey]) {
                "light" -> ThemeMode.Light
                "dark" -> ThemeMode.Dark
                else -> ThemeMode.System
            }
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        val value =
            when (mode) {
                ThemeMode.System -> "system"
                ThemeMode.Light -> "light"
                ThemeMode.Dark -> "dark"
            }
        dataStore.edit { preferences ->
            preferences[themeModeKey] = value
        }
    }
}
