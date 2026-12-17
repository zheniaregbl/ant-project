package com.nimain.antproject.tasks.screen.summary.components.projecteditor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.nimain.antproject.tasks.components.TitleInputSheet
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.ProjectEditorViewModel.SubmitStatus
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProjectEditorSheet(
    mode: ProjectEditorMode,
    onDismiss: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<ProjectEditorViewModel>()
    val isCreating = mode == ProjectEditorMode.Create
    val status = viewModel.status

    key(mode) {
        TitleInputSheet(
            header = if (isCreating) "Добавление проекта" else "Переименование проекта",
            initialTitle = (mode as? ProjectEditorMode.Rename)?.initialTitle.orEmpty(),
            submitLabel = if (isCreating) "Добавить" else "Сохранить",
            placeholder = "Название проекта",
            onSubmit = { viewModel.onSubmit(mode, it) },
            onDismiss = {
                val saved = viewModel.status == SubmitStatus.Saved
                viewModel.onDismissed()
                if (saved) onComplete()
                onDismiss()
            },
            modifier = modifier,
            dismissOnSubmit = false,
            isSaving = status == SubmitStatus.Saving,
            isSaved = status == SubmitStatus.Saved,
            errorText =
                when (status) {
                    SubmitStatus.ProjectNotFound -> "Проект больше не существует"
                    SubmitStatus.Failed -> "Не удалось сохранить проект"
                    else -> null
                },
        )
    }
}
