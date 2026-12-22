package com.nimain.antproject.tasks.components.detailsheet.content

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nimain.antproject.core.designsystem.components.checkbox.AntCheckbox
import com.nimain.antproject.core.designsystem.components.checkbox.AntCheckboxSize
import com.nimain.antproject.core.designsystem.components.textfield.AntTextField
import com.nimain.antproject.core.designsystem.components.textfield.AntTextFieldVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import com.nimain.antproject.core.domain.tasks.model.TaskDetail
import com.nimain.antproject.core.domain.tasks.model.TaskStatus
import com.nimain.antproject.tasks.components.detailsheet.DetailAction
import com.nimain.antproject.tasks.components.detailsheet.DetailUiState
import com.nimain.antproject.tasks.components.detailsheet.components.PrioritySelector
import com.nimain.antproject.tasks.components.detailsheet.components.SubtaskActionsMenu
import com.nimain.antproject.tasks.components.detailsheet.components.SubtaskEditorSheet
import com.nimain.antproject.tasks.components.detailsheet.components.SubtaskList
import com.nimain.antproject.tasks.components.detailsheet.components.SubtaskTitleMode
import com.nimain.antproject.tasks.components.detailsheet.components.TaskDetailSection
import com.nimain.antproject.tasks.components.detailsheet.components.color
import com.nimain.antproject.tasks.components.duepick.DuePickSheet

@Suppress("LongMethod")
@Composable
internal fun DetailEditor(
    state: DetailUiState.Content,
    listState: LazyListState,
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
        state = listState,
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
