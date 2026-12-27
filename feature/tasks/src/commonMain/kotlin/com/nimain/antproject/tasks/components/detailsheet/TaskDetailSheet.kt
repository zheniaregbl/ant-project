package com.nimain.antproject.tasks.components.detailsheet

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimain.antproject.core.designsystem.components.bottomsheet.AntBottomSheet
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.core.domain.tasks.model.TaskDetail
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskStatus
import com.nimain.antproject.core.navigation.rememberViewModelStoreOwner
import com.nimain.antproject.tasks.components.detailsheet.content.DeleteConfirmationContent
import com.nimain.antproject.tasks.components.detailsheet.content.DetailContent
import com.nimain.antproject.tasks.components.detailsheet.content.PriorityPickerContent
import com.nimain.antproject.tasks.components.detailsheet.content.ProjectPickerContent
import com.nimain.antproject.tasks.components.detailsheet.content.duedatepicker.DueDatePickerContent
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun TaskDetailSheet(
    taskId: TaskId,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel =
        koinViewModel<DetailViewModel>(
            viewModelStoreOwner = rememberViewModelStoreOwner(taskId),
            parameters = { parametersOf(taskId) },
        )
    AntBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) { dismiss ->
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val titleError by viewModel.errorString.collectAsStateWithLifecycle()
        TaskDetailSheetContent(
            state = state,
            title = viewModel.title,
            description = viewModel.description,
            titleError = titleError,
            onAction = viewModel::onAction,
            onBack = dismiss,
        )
    }
}

@Suppress("LongMethod")
@Composable
private fun TaskDetailSheetContent(
    state: DetailUiState,
    title: TextFieldState,
    description: TextFieldState,
    titleError: String?,
    onAction: (DetailAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentContent by rememberSaveable { mutableStateOf(DetailSheetContent.Details) }
    val listState = rememberLazyListState()
    val detailState = state as? DetailUiState.Content
    val task = detailState?.taskDetail

    val canEdit = task != null && task.status !is TaskStatus.Done

    LaunchedEffect(canEdit, state == DetailUiState.Error) {
        if (state == DetailUiState.Error || task?.status is TaskStatus.Done) {
            currentContent = DetailSheetContent.Details
        }
    }

    AnimatedContent(
        modifier = modifier.fillMaxWidth(),
        targetState = if (canEdit) currentContent else DetailSheetContent.Details,
        transitionSpec = {
            (
                fadeIn(animationSpec = tween(180)) togetherWith
                    fadeOut(animationSpec = tween(120))
            ) using
                SizeTransform(clip = true) { _, _ ->
                    tween(durationMillis = 280, easing = FastOutSlowInEasing)
                }
        },
    ) { content ->
        when (content) {
            DetailSheetContent.Details ->
                DetailContent(
                    state = state,
                    listState = listState,
                    title = title,
                    description = description,
                    titleError = titleError,
                    canEdit = canEdit,
                    onAction = onAction,
                    onNavigate = { destination -> currentContent = destination },
                    onBack = onBack,
                )

            DetailSheetContent.ConfirmDeletion ->
                DeleteConfirmationContent(
                    title = title.text.toString().ifBlank { task?.title.orEmpty() },
                    onConfirm = {
                        currentContent = DetailSheetContent.Details
                        onAction(DetailAction.DeleteTaskConfirmed)
                        onBack()
                    },
                    onCancel = { currentContent = DetailSheetContent.Details },
                )

            DetailSheetContent.ProjectPicker -> {
                detailState?.let { detail ->
                    ProjectPickerContent(
                        projects = detail.projects,
                        selectedProjectId = detail.taskDetail.project?.id,
                        onProjectSelected = {
                            onAction(DetailAction.ProjectChanged(it))
                            currentContent = DetailSheetContent.Details
                        },
                        onBack = { currentContent = DetailSheetContent.Details },
                    )
                }
            }

            DetailSheetContent.DueDatePicker -> {
                task?.let { taskDetail ->
                    DueDatePickerContent(
                        dueDate = taskDetail.dueDate,
                        dueTime = taskDetail.dueTime,
                        onDueDateChange = { onAction(DetailAction.DueDateChanged(it)) },
                        onDueTimeChange = { onAction(DetailAction.DueTimeChanged(it)) },
                        onBack = { currentContent = DetailSheetContent.Details },
                    )
                }
            }

            DetailSheetContent.PriorityPicker -> {
                task?.let { taskDetail ->
                    PriorityPickerContent(
                        selectedPriority = taskDetail.priority,
                        onPriorityChange = {
                            onAction(DetailAction.PriorityChanged(it))
                            currentContent = DetailSheetContent.Details
                        },
                        onBack = { currentContent = DetailSheetContent.Details },
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskDetailSheetCatalog() {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) {
        TaskDetailSheetContent(
            state =
                DetailUiState.Content(
                    taskDetail =
                        TaskDetail(
                            id = TaskId("some-task"),
                            project = null,
                            seriesId = null,
                            title = "Задача 1",
                            description = null,
                            isArchived = false,
                            status = TaskStatus.Active,
                            priority = Priority.None,
                            subtasks = emptyList(),
                            tags = emptyList(),
                            dueDate = LocalDate(2026, 11, 23),
                            dueTime = LocalTime(11, 30),
                            recurrence = null,
                        ),
                    projects = emptyList(),
                    tags = emptyList(),
                ),
            title = rememberTextFieldState(initialText = "Задача 1"),
            description = rememberTextFieldState(initialText = ""),
            titleError = null,
            onAction = { },
            onBack = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview
@Composable
private fun DetailContentLightPreview() {
    AntTheme(darkTheme = false) { TaskDetailSheetCatalog() }
}

@Preview
@Composable
private fun DetailContentDarkPreview() {
    AntTheme(darkTheme = true) { TaskDetailSheetCatalog() }
}
