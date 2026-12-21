package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.runtime.Composable
import com.nimain.antproject.tasks.components.ActionsSheet
import com.nimain.antproject.tasks.components.subtaskActions

@Composable
internal fun SubtaskActionsMenu(
    title: String,
    canEdit: Boolean,
    onRename: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ActionsSheet(
        title = title,
        actions =
            subtaskActions(
                title = title,
                canEdit = canEdit,
                onRename = onRename,
                onDeleteConfirm = onDeleteConfirm,
            ),
        onDismiss = onDismiss,
    )
}
