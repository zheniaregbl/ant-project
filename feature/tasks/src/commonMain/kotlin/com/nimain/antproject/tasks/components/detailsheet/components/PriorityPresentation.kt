package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.Priority

@Composable
internal fun Priority.color(): Color =
    when (this) {
        Priority.None -> AntTheme.colors.priorityNone
        Priority.Low -> AntTheme.colors.priorityLow
        Priority.Medium -> AntTheme.colors.priorityMedium
        Priority.High -> AntTheme.colors.priorityHigh
    }

internal fun Priority.text(): String =
    when (this) {
        Priority.None -> "Нет"
        Priority.Low -> "Низкий"
        Priority.Medium -> "Средний"
        Priority.High -> "Высокий"
    }
