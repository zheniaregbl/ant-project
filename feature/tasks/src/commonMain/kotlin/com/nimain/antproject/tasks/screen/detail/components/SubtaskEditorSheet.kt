package com.nimain.antproject.tasks.screen.detail.components

import androidx.compose.runtime.Composable
import com.nimain.antproject.core.domain.tasks.model.Subtask
import com.nimain.antproject.core.domain.tasks.model.SubtaskId

@Composable
internal fun SubtaskEditorSheet(
    mode: SubtaskTitleMode,
    subtasks: List<Subtask>,
    onAdd: (id: String) -> Unit,
    onRename: (id: SubtaskId, title: String) -> Unit,
    onDismiss: () -> Unit,
) {
    when (val mode = mode) {
        SubtaskTitleMode.Closed -> Unit

        SubtaskTitleMode.Add ->
            SubtaskTitleSheet(
                header = "Новая подзадача",
                initialTitle = "",
                submitLabel = "Добавить",
                onSubmit = onAdd,
                onDismiss = onDismiss,
            )

        is SubtaskTitleMode.Rename -> {
            val subtask = subtasks.firstOrNull { it.id == mode.id }
            if (subtask != null) {
                SubtaskTitleSheet(
                    header = "Переименовать подзадачу",
                    initialTitle = subtask.title,
                    submitLabel = "Сохранить",
                    onSubmit = { title -> onRename(subtask.id, title) },
                    onDismiss = onDismiss,
                )
            }
        }
    }
}
