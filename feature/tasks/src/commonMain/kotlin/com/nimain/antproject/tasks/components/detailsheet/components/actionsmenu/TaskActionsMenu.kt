package com.nimain.antproject.tasks.components.detailsheet.components.actionsmenu

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
        DropdownMenuItem(
            modifier = Modifier.height(44.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            text = {
                Text(
                    text = "Удалить",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            },
            onClick = {
                dismiss()
                onRequestDelete()
            },
        )
    }
}
