package com.nimain.antproject.tasks.components.detailsheet

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import ant_project.feature.tasks.generated.resources.dots_svg
import com.nimain.antproject.core.designsystem.components.bottomsheet.AntBottomSheet
import com.nimain.antproject.core.designsystem.components.checkbox.AntCheckbox
import com.nimain.antproject.core.designsystem.components.checkbox.AntCheckboxSize
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyIllustration
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyStateLayout
import com.nimain.antproject.core.designsystem.components.layout.loading.LoadingStateLayout
import com.nimain.antproject.core.designsystem.components.textfield.AntTextField
import com.nimain.antproject.core.designsystem.components.textfield.AntTextFieldVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import com.nimain.antproject.core.domain.tasks.model.TaskDetail
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskStatus
import com.nimain.antproject.core.navigation.rememberViewModelStoreOwner
import com.nimain.antproject.tasks.components.ActionsSheet
import com.nimain.antproject.tasks.components.detailsheet.components.PrioritySelector
import com.nimain.antproject.tasks.components.detailsheet.components.SubtaskActionsMenu
import com.nimain.antproject.tasks.components.detailsheet.components.SubtaskEditorSheet
import com.nimain.antproject.tasks.components.detailsheet.components.SubtaskList
import com.nimain.antproject.tasks.components.detailsheet.components.SubtaskTitleMode
import com.nimain.antproject.tasks.components.detailsheet.components.TaskDetailSection
import com.nimain.antproject.tasks.components.detailsheet.components.color
import com.nimain.antproject.tasks.components.duepick.DuePickSheet
import com.nimain.antproject.tasks.components.taskActions
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource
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
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val titleError by viewModel.errorString.collectAsStateWithLifecycle()

    AntBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) { dismiss ->
        DetailContent(
            state = state,
            title = viewModel.title,
            description = viewModel.description,
            titleError = titleError,
            onAction = viewModel::onAction,
            onBack = dismiss,
        )
    }
}

@Composable
internal fun DetailContent(
    state: DetailUiState,
    title: TextFieldState,
    description: TextFieldState,
    titleError: String?,
    onAction: (DetailAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val task = (state as? DetailUiState.Content)?.taskDetail
    val canEdit = task != null && task.status !is TaskStatus.Done

    var showTaskMenu by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        TopButtonsRow(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AntTheme.spacing.screenHorizontal),
            canEdit = canEdit,
            onMenuClick = { showTaskMenu = true },
            onBack = onBack,
        )
        AnimatedContent(
            modifier = Modifier.weight(1f, fill = false),
            targetState = state,
            contentKey = { it::class },
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(120)) using null
            },
        ) { contentState ->
            when (contentState) {
                is DetailUiState.Content ->
                    Editor(
                        modifier = Modifier.fillMaxWidth(),
                        state = contentState,
                        title = title,
                        description = description,
                        titleError = titleError,
                        canEdit = canEdit,
                        onAction = onAction,
                    )

                DetailUiState.Error ->
                    EmptyStateLayout(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                        illustration = EmptyIllustration.Inbox,
                        text = "Нет задачи",
                    )

                DetailUiState.Loading ->
                    LoadingStateLayout(modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp))
            }
        }
    }

    if (showTaskMenu && canEdit) {
        ActionsSheet(
            title = task.title,
            actions =
                taskActions(task.title) {
                    onAction(DetailAction.DeleteTaskConfirmed)
                    onBack()
                },
            onDismiss = { showTaskMenu = false },
        )
    }
}

@Suppress("LongMethod")
@Composable
private fun Editor(
    state: DetailUiState.Content,
    title: TextFieldState,
    description: TextFieldState,
    titleError: String?,
    canEdit: Boolean,
    onAction: (DetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDuePicker by rememberSaveable { mutableStateOf(false) }
    var subtaskTitleMode by remember {
        mutableStateOf<SubtaskTitleMode>(SubtaskTitleMode.Closed)
    }

    var menuSubtaskId by remember { mutableStateOf<SubtaskId?>(null) }

    LaunchedEffect(canEdit) {
        if (!canEdit) {
            showDuePicker = false
        }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        item {
            TaskTitleSection(
                taskDetail = state.taskDetail,
                title = title,
                onToggleCompletion = { onAction(DetailAction.TaskToggled) },
                errorTitle = titleError,
                canEdit = canEdit,
            )
        }
        item {
            TaskDetailSection(
                dueDate = state.taskDetail.dueDate,
                dueTime = state.taskDetail.dueTime,
                canEdit = canEdit,
                description = description,
                onDueClick = { showDuePicker = true },
            )
        }
        item {
            SubtaskList(
                modifier =
                    Modifier
                        .padding(horizontal = AntTheme.spacing.screenHorizontal)
                        .padding(top = 22.dp),
                canEdit = canEdit,
                subtasks = state.taskDetail.subtasks,
                onAddSubtask = {
                    subtaskTitleMode =
                        SubtaskTitleMode.Add
                },
                onLongClickSubtask = { menuSubtaskId = it },
                onSubtaskCheckedChanged = { subtaskId ->
                    onAction(
                        DetailAction.SubtaskToggled(
                            subtaskId,
                        ),
                    )
                },
            )
        }
        item {
            PrioritySelector(
                modifier =
                    Modifier
                        .padding(top = 22.dp)
                        .padding(horizontal = AntTheme.spacing.screenHorizontal),
                selected = state.taskDetail.priority,
                canEdit = canEdit,
                onSelect = {
                    onAction(
                        DetailAction.PriorityChanged(
                            it,
                        ),
                    )
                },
            )
        }
    }

    val menuSubtask = state.taskDetail.subtasks.firstOrNull { it.id == menuSubtaskId }

    if (canEdit && menuSubtask != null) {
        SubtaskActionsMenu(
            title = menuSubtask.title,
            canEdit = !menuSubtask.isDone,
            onRename = {
                subtaskTitleMode =
                    SubtaskTitleMode.Rename(
                        menuSubtask.id,
                    )
            },
            onDeleteConfirm = {
                onAction(
                    DetailAction.SubtaskDeleted(
                        menuSubtask.id,
                    ),
                )
            },
            onDismiss = { menuSubtaskId = null },
        )
    }

    if (canEdit) {
        SubtaskEditorSheet(
            mode = subtaskTitleMode,
            subtasks = state.taskDetail.subtasks,
            onAdd = { title ->
                onAction(
                    DetailAction.SubtaskCreated(
                        title,
                    ),
                )
            },
            onRename = { id, title ->
                onAction(
                    DetailAction.SubtaskRenamed(
                        id,
                        title,
                    ),
                )
            },
            onDismiss = {
                subtaskTitleMode =
                    SubtaskTitleMode.Closed
            },
        )
    }

    if (showDuePicker && canEdit) {
        DuePickSheet(
            dueDate = state.taskDetail.dueDate,
            dueTime = state.taskDetail.dueTime,
            onDismiss = { showDuePicker = false },
            onChangeDate = { onAction(DetailAction.DueDateChanged(it)) },
            onChangeTime = { onAction(DetailAction.DueTimeChanged(it)) },
        )
    }
}

@Composable
private fun TaskTitleSection(
    taskDetail: TaskDetail,
    title: TextFieldState,
    errorTitle: String?,
    canEdit: Boolean,
    onToggleCompletion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        AntCheckbox(
            isDone = taskDetail.status is TaskStatus.Done,
            color = taskDetail.priority.color(),
            size = AntCheckboxSize.Medium,
            onClick = onToggleCompletion,
        )
        AntTextField(
            modifier =
                Modifier
                    .padding(top = 10.dp, end = AntTheme.spacing.screenHorizontal),
            state = title,
            placeholder = "Название задачи",
            variant = AntTextFieldVariant.Plain,
            textStyle = MaterialTheme.typography.titleLarge,
            errorText = errorTitle,
            enabled = canEdit,
        )
    }
}

@Composable
private fun TopButtonsRow(
    canEdit: Boolean,
    onMenuClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        AntIconButton(
            icon = painterResource(Res.drawable.back_svg),
            contentDescription = "Закрыть",
            onClick = onBack,
        )
        AntIconButton(
            icon = painterResource(Res.drawable.dots_svg),
            contentDescription = "Действия задачи",
            enabled = canEdit,
            onClick = onMenuClick,
        )
    }
}

@Composable
private fun TaskDetailSheetCatalog() {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) {
        DetailContent(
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
