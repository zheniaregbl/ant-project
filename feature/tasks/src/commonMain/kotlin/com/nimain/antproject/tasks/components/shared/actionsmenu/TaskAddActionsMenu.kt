package com.nimain.antproject.tasks.components.shared.actionsmenu

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal fun TaskAddActionsMenu(modifier: Modifier = Modifier) {
    DetailActionsMenu(
        modifier = modifier,
        contentDescription = "Действия задачи",
    ) { dismiss ->
        DetailActionMenuItem(
            text = "Приоритет",
            onClick = { dismiss() },
        )
    }
}
