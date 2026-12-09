package com.nimain.antproject.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf

val LocalThemeController =
    staticCompositionLocalOf<ThemeController> {
        error("ThemeController is not provided")
    }
