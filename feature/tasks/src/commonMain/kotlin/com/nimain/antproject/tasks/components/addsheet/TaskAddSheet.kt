package com.nimain.antproject.tasks.components.addsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.calendar_svg
import ant_project.feature.tasks.generated.resources.inbox_svg
import ant_project.feature.tasks.generated.resources.plus_svg
import com.nimain.antproject.core.designsystem.components.bottomsheet.AntBottomSheet
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButtonSize
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButtonVariant
import com.nimain.antproject.core.designsystem.components.textfield.AntTextField
import com.nimain.antproject.core.designsystem.components.textfield.AntTextFieldVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.tasks.model.TaskDraft
import com.nimain.antproject.tasks.components.shared.DetailDivider
import com.nimain.antproject.tasks.components.shared.TaskSheetTopBar
import com.nimain.antproject.tasks.components.shared.actionsmenu.TaskAddActionsMenu
import com.nimain.antproject.tasks.time.formatDueDateLabel
import com.nimain.antproject.tasks.time.formatDueTime
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun TaskAddSheet(
    defaults: TaskAddDefaults,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<TaskAddViewModel>()
    val taskDraft by viewModel.taskDraft.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.onAction(TaskAddAction.StartDraft(defaults))
    }

    AntBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        TaskAddSheetContent(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
            draft = taskDraft,
            title = viewModel.title,
            description = viewModel.description,
            onBack = onDismiss,
        )
    }
}

@Suppress("LongMethod")
@Composable
private fun TaskAddSheetContent(
    draft: TaskDraft,
    title: TextFieldState,
    description: TextFieldState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(horizontal = AntTheme.spacing.screenHorizontal)) {
        TaskSheetTopBar(
            modifier = Modifier.fillMaxWidth(),
            leadingContent = {
                AntIconButton(
                    modifier = Modifier.rotate(45f),
                    icon = painterResource(Res.drawable.plus_svg),
                    contentDescription = "Закрыть",
                    onClick = onBack,
                )
            },
            trailingContent = {
                AntIconButton(
                    icon = painterResource(Res.drawable.plus_svg),
                    contentDescription = "Закрыть",
                    enabled = title.text.isNotBlank(),
                    variant = AntIconButtonVariant.Primary,
                    onClick = {},
                )
            },
        )
        AntTextField(
            modifier =
                Modifier
                    .padding(top = 10.dp),
            state = title,
            placeholder = "Название задачи",
            variant = AntTextFieldVariant.Plain,
            textStyle = MaterialTheme.typography.titleLarge,
        )
        AntTextField(
            modifier = Modifier.padding(top = 10.dp),
            state = description,
            placeholder = "Описание задачи...",
            variant = AntTextFieldVariant.Plain,
            textStyle = MaterialTheme.typography.bodyMedium,
        )
        DetailDivider(modifier = Modifier.padding(vertical = 10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskAddActionsMenu()
            TaskAddChip(
                label = if (draft.projectId == null) "Входящие" else "Проект",
                icon = painterResource(Res.drawable.inbox_svg),
                onClick = {},
                modifier = Modifier.weight(1f, fill = false).height(AntIconButtonSize.Small.buttonSize),
            )
            TaskAddChip(
                label =
                    draft.dueDate?.let { date ->
                        val label = formatDueDateLabel(date)
                        draft.dueTime?.let { "$label, ${formatDueTime(it)}" } ?: label
                    } ?: "Срок",
                icon = painterResource(Res.drawable.calendar_svg),
                onClick = {},
                modifier = Modifier.weight(1f, fill = false).height(AntIconButtonSize.Small.buttonSize),
            )
        }
    }
}

@Composable
private fun TaskAddSheetCatalog() {
    Surface(color = AntTheme.colors.bottomSheet) {
        TaskAddSheetContent(
            draft = TaskDraft(""),
            title = TextFieldState(),
            description = TextFieldState(),
            onBack = {},
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
        )
    }
}

@Preview
@Composable
private fun TaskAddSheetLightPreview() {
    AntTheme(darkTheme = false) { TaskAddSheetCatalog() }
}

@Preview
@Composable
private fun TaskAddSheetDarkPreview() {
    AntTheme(darkTheme = true) { TaskAddSheetCatalog() }
}
