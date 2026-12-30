package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.nimain.antproject.core.designsystem.components.checkbox.AntCheckbox
import com.nimain.antproject.core.designsystem.components.checkbox.AntCheckboxSize
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButtonVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.Subtask
import com.nimain.antproject.tasks.components.detailsheet.components.actionsmenu.DetailActionMenuItem
import com.nimain.antproject.tasks.components.detailsheet.components.actionsmenu.DetailActionsMenu

@Suppress("LongMethod")
@Composable
internal fun SubtaskRow(
    subtask: Subtask,
    canEdit: Boolean,
    onToggle: () -> Unit,
    onRename: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val canRename = canEdit && !subtask.isDone
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .then(if (canRename) Modifier.clickable(onClick = onRename) else Modifier)
                .padding(end = AntTheme.spacing.screenHorizontal),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AntCheckbox(
            modifier =
                Modifier
                    .padding(start = AntTheme.spacing.screenHorizontal, end = 12.dp)
                    .semantics { contentDescription = subtask.title },
            isDone = subtask.isDone,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            size = AntCheckboxSize.Small,
            enabled = canEdit,
            onClick = onToggle,
        )
        Text(
            text = subtask.title,
            modifier =
                Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp, horizontal = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
            color =
                if (subtask.isDone) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            textDecoration = if (subtask.isDone) TextDecoration.LineThrough else null,
        )
        if (canEdit) {
            DetailActionsMenu(
                contentDescription = "Действия подзадачи «${subtask.title}»",
                buttonVariant = AntIconButtonVariant.Plain,
            ) { dismiss ->
                if (canRename) {
                    DetailActionMenuItem(
                        text = "Переименовать",
                        onClick = {
                            dismiss()
                            onRename()
                        },
                    )
                }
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
    }
}
