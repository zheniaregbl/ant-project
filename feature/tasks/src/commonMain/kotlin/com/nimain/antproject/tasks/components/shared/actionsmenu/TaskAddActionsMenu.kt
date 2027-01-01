package com.nimain.antproject.tasks.components.shared.actionsmenu

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nimain.antproject.tasks.components.addsheet.AddSheetContent

@Composable
internal fun TaskAddActionsMenu(
    modifier: Modifier = Modifier,
    onNavigate: (AddSheetContent) -> Unit,
) {
    DetailActionsMenu(
        modifier = modifier,
        contentDescription = "Действия задачи",
    ) { dismiss ->
        DetailActionMenuItem(
            text = "Приоритет",
            onClick = { onNavigate(AddSheetContent.PriorityPicker) },
        )
    }
}
