package com.nimain.antproject.tasks.components.detailsheet.content

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nimain.antproject.tasks.components.ConfirmationContent
import com.nimain.antproject.tasks.components.taskDeleteConfirmation

@Composable
internal fun DeleteConfirmationContent(
    title: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    ConfirmationContent(
        confirmation = taskDeleteConfirmation(title),
        confirmLabel = "Удалить",
        destructive = true,
        onConfirm = onConfirm,
        onCancel = onCancel,
        modifier = Modifier.padding(bottom = 20.dp),
    )
}
