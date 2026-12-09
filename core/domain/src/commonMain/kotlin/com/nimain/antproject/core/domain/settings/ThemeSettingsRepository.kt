package com.nimain.antproject.core.domain.settings

import kotlinx.coroutines.flow.Flow

interface ThemeSettingsRepository {
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)
}
