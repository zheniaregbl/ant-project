package com.nimain.antproject.tasks.components.detailsheet.components

import androidx.compose.runtime.Composable
import com.nimain.antproject.core.domain.tasks.model.Subtask
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import com.nimain.antproject.tasks.components.TitleInputSheet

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
            TitleInputSheet(
                header = "Новая подзадача",
                initialTitle = "",
                submitLabel = "Добавить",
                placeholder = "Название подзадачи",
                onSubmit = onAdd,
                onDismiss = onDismiss,
            )

        is SubtaskTitleMode.Rename -> {
            val subtask = subtasks.firstOrNull { it.id == mode.id }
            if (subtask != null) {
                TitleInputSheet(
                    header = "Переименовать подзадачу",
                    initialTitle = subtask.title,
                    submitLabel = "Сохранить",
                    placeholder = "Название подзадачи",
                    onSubmit = { title -> onRename(subtask.id, title) },
                    onDismiss = onDismiss,
                )
            }
        }
    }
}

internal sealed interface SubtaskTitleMode {
    data object Closed : SubtaskTitleMode

    data object Add : SubtaskTitleMode

    data class Rename(
        val id: SubtaskId,
    ) : SubtaskTitleMode
}
