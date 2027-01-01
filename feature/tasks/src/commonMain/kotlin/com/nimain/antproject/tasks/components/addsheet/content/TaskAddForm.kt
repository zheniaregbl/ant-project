package com.nimain.antproject.tasks.components.addsheet.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.calendar_svg
import ant_project.feature.tasks.generated.resources.inbox_svg
import ant_project.feature.tasks.generated.resources.plus_svg
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButtonSize
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButtonVariant
import com.nimain.antproject.core.designsystem.components.textfield.AntTextField
import com.nimain.antproject.core.designsystem.components.textfield.AntTextFieldVariant
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.domain.projects.model.ProjectListItem
import com.nimain.antproject.core.domain.tasks.model.TaskDraft
import com.nimain.antproject.tasks.components.addsheet.AddSheetContent
import com.nimain.antproject.tasks.components.addsheet.TaskAddChip
import com.nimain.antproject.tasks.components.shared.DetailDivider
import com.nimain.antproject.tasks.components.shared.PriorityChip
import com.nimain.antproject.tasks.components.shared.TaskSheetTopBar
import com.nimain.antproject.tasks.time.formatDueDateLabel
import com.nimain.antproject.tasks.time.formatDueTime
import org.jetbrains.compose.resources.painterResource

@Suppress("LongMethod")
@Composable
internal fun TaskAddForm(
    draft: TaskDraft,
    title: TextFieldState,
    description: TextFieldState,
    canSubmit: Boolean,
    projects: List<ProjectListItem>,
    onSubmit: () -> Unit,
    onNavigate: (AddSheetContent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val requester = LocalTaskAddTitleFocusRequester.current
    val titleModifier =
        if (requester != null) {
            Modifier.focusRequester(requester)
        } else {
            Modifier
        }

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
                    contentDescription = "Создать задачу",
                    enabled = canSubmit,
                    variant = AntIconButtonVariant.Primary,
                    onClick = onSubmit,
                )
            },
        )
        AntTextField(
            modifier = titleModifier.padding(top = 10.dp),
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
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TaskAddChip(
                label =
                    if (draft.projectId ==
                        null
                    ) {
                        "Входящие"
                    } else {
                        projects.find { it.id == draft.projectId }?.title ?: "Проект"
                    },
                icon = painterResource(Res.drawable.inbox_svg),
                onClick = { onNavigate(AddSheetContent.ProjectPicker) },
                modifier = Modifier.height(AntIconButtonSize.Small.buttonSize),
                selected = draft.projectId != null,
            )
            TaskAddChip(
                label =
                    draft.dueDate?.let { date ->
                        val label = formatDueDateLabel(date)
                        draft.dueTime?.let { "$label, ${formatDueTime(it)}" } ?: label
                    } ?: "Срок",
                icon = painterResource(Res.drawable.calendar_svg),
                onClick = { onNavigate(AddSheetContent.DueDatePicker) },
                modifier = Modifier.height(AntIconButtonSize.Small.buttonSize),
                selected = draft.dueDate != null,
            )
            PriorityChip(
                priority = draft.priority,
                onClick = { onNavigate(AddSheetContent.PriorityPicker) },
                modifier = Modifier.height(AntIconButtonSize.Small.buttonSize),
            )
        }
    }
}

internal val LocalTaskAddTitleFocusRequester =
    staticCompositionLocalOf<FocusRequester?> { null }

@Composable
private fun TaskAddFormCatalog() {
    Surface(color = AntTheme.colors.bottomSheet) {
        TaskAddForm(
            draft = TaskDraft(""),
            title = TextFieldState(),
            description = TextFieldState(),
            canSubmit = true,
            projects = emptyList(),
            onSubmit = {},
            onNavigate = {},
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
private fun TaskAddFormLightPreview() {
    AntTheme(darkTheme = false) { TaskAddFormCatalog() }
}

@Preview
@Composable
private fun TaskAddFormDarkPreview() {
    AntTheme(darkTheme = true) { TaskAddFormCatalog() }
}
