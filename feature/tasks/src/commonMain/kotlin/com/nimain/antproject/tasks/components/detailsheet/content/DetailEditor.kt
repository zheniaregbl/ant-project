package com.nimain.antproject.tasks.components.detailsheet.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import ant_project.feature.tasks.generated.resources.calendar_svg
import ant_project.feature.tasks.generated.resources.inbox_svg
import com.nimain.antproject.core.designsystem.components.AntListItem
import com.nimain.antproject.core.designsystem.components.checkbox.AntCheckbox
import com.nimain.antproject.core.designsystem.components.checkbox.AntCheckboxSize
import com.nimain.antproject.core.designsystem.components.textfield.AntTextField
import com.nimain.antproject.core.designsystem.components.textfield.AntTextFieldVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.projects.model.Project
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import com.nimain.antproject.core.domain.tasks.model.TaskDetail
import com.nimain.antproject.core.domain.tasks.model.TaskStatus
import com.nimain.antproject.tasks.components.detailsheet.DetailAction
import com.nimain.antproject.tasks.components.detailsheet.DetailSheetContent
import com.nimain.antproject.tasks.components.detailsheet.DetailUiState
import com.nimain.antproject.tasks.components.detailsheet.components.PriorityChip
import com.nimain.antproject.tasks.components.detailsheet.components.SubtasksSection
import com.nimain.antproject.tasks.components.detailsheet.components.color
import com.nimain.antproject.tasks.components.shared.DetailDivider
import com.nimain.antproject.tasks.time.formatDueDateLabel
import com.nimain.antproject.tasks.time.formatDueTime
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.painterResource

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
    onNavigate: (DetailSheetContent) -> Unit,
    onRequestSubtaskDelete: (SubtaskId) -> Unit,
    modifier: Modifier = Modifier,
) {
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
            AntTextField(
                modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal, vertical = 10.dp),
                state = description,
                placeholder = "Описание задачи...",
                variant = AntTextFieldVariant.Plain,
                textStyle = MaterialTheme.typography.bodyMedium,
                enabled = canEdit,
            )
        }
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                DetailDivider(modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal))
                ProjectSelector(
                    project = state.taskDetail.project,
                    onClick = { onNavigate(DetailSheetContent.ProjectPicker) },
                    enabled = canEdit,
                )
                DetailDivider(modifier = Modifier.padding(horizontal = AntTheme.spacing.screenHorizontal))
                DueDateSelector(
                    dueDate = state.taskDetail.dueDate,
                    dueTime = state.taskDetail.dueTime,
                    onClick = { onNavigate(DetailSheetContent.DueDatePicker) },
                    enabled = canEdit,
                )
            }
        }
        item {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AntTheme.spacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PriorityChip(
                    priority = state.taskDetail.priority,
                    onClick = { onNavigate(DetailSheetContent.PriorityPicker) },
                    enabled = canEdit,
                )
            }
        }
        item {
            SubtasksSection(
                modifier = Modifier.padding(top = 12.dp),
                subtasks = state.taskDetail.subtasks,
                canEdit = canEdit,
                onAction = onAction,
                onRequestDelete = onRequestSubtaskDelete,
            )
        }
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
            modifier =
                Modifier.padding(
                    start = AntTheme.spacing.screenHorizontal,
                    top = AntTheme.spacing.listItemVertical,
                    end = AntTheme.spacing.listItemVertical,
                ),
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
private fun ProjectSelector(
    project: Project?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    AntListItem(
        modifier = modifier.fillMaxWidth(),
        title = "Проект",
        onClick = onClick,
        enabled = enabled,
        horizontalContentPadding = AntTheme.spacing.screenHorizontal,
        leadingContent = {
            Icon(
                modifier = Modifier.size(14.dp),
                painter = painterResource(Res.drawable.inbox_svg),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
            )
        },
        trailingContent = {
            Row(
                modifier = Modifier.fillMaxWidth(0.65f),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    modifier = Modifier.weight(1f, fill = false),
                    text = project?.title ?: "Входящие",
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Icon(
                    modifier =
                        Modifier
                            .rotate(180f)
                            .size(14.dp),
                    painter = painterResource(Res.drawable.back_svg),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
private fun DueDateSelector(
    dueDate: LocalDate?,
    dueTime: LocalTime?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val dateText = formatDueDateLabel(dueDate)
    val dueText = if (dueDate != null && dueTime != null) "$dateText, ${formatDueTime(dueTime)}" else dateText

    AntListItem(
        modifier = modifier.fillMaxWidth(),
        title = "Срок",
        onClick = onClick,
        enabled = enabled,
        horizontalContentPadding = AntTheme.spacing.screenHorizontal,
        leadingContent = {
            Icon(
                modifier = Modifier.size(14.dp),
                painter = painterResource(Res.drawable.calendar_svg),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
            )
        },
        trailingContent = {
            Row(
                modifier = Modifier.fillMaxWidth(0.65f),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    modifier =
                        Modifier
                            .background(
                                color =
                                    if (dueDate != null) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        AntTheme.colors.fill
                                    },
                                shape = CircleShape,
                            ).padding(8.dp),
                    text = dueText,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                        if (dueDate != null) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
                Icon(
                    modifier =
                        Modifier
                            .rotate(180f)
                            .size(14.dp),
                    painter = painterResource(Res.drawable.back_svg),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}
