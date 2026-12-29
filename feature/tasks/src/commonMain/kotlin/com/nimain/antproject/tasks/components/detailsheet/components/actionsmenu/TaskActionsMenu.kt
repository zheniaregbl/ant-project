package com.nimain.antproject.tasks.components.detailsheet.components.actionsmenu

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal fun TaskActionsMenu(
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    DetailActionsMenu(
        modifier = modifier,
        contentDescription = "Действия задачи",
        enabled = enabled,
    ) { dismiss ->
        DetailActionMenuItem(
            text = "Удалить",
            destructive = true,
            onClick = {
                dismiss()
                onRequestDelete()
            },
        )
    }
}
