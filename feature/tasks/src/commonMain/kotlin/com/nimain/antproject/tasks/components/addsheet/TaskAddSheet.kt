package com.nimain.antproject.tasks.components.addsheet

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimain.antproject.core.designsystem.components.bottomsheet.AntBottomSheet
import com.nimain.antproject.core.domain.projects.model.ProjectListItem
import com.nimain.antproject.core.domain.tasks.model.TaskDraft
import com.nimain.antproject.tasks.components.addsheet.content.LocalTaskAddTitleFocusRequester
import com.nimain.antproject.tasks.components.addsheet.content.TaskAddForm
import com.nimain.antproject.tasks.components.shared.sheetcontent.PriorityPickerContent
import com.nimain.antproject.tasks.components.shared.sheetcontent.ProjectPickerContent
import com.nimain.antproject.tasks.components.shared.sheetcontent.duedatepicker.DueDatePickerContent
import kotlinx.coroutines.flow.first
import org.koin.compose.viewmodel.koinViewModel

@Suppress("LongMethod")
@Composable
internal fun TaskAddSheet(
    defaults: TaskAddDefaults,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<TaskAddViewModel>()
    val taskDraft by viewModel.taskDraft.collectAsStateWithLifecycle()

    var currentContent by rememberSaveable { mutableStateOf(AddSheetContent.AddForm) }

    val projects by viewModel.projects.collectAsStateWithLifecycle(
        initialValue = emptyList(),
    )

    val windowInfo = LocalWindowInfo.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var sheetExpanded by remember { mutableStateOf(false) }
    val titleFocusRequester = remember { FocusRequester() }

    LaunchedEffect(sheetExpanded) {
        if (!sheetExpanded) return@LaunchedEffect

        snapshotFlow { windowInfo.isWindowFocused }.first { it }

        if (currentContent == AddSheetContent.AddForm &&
            titleFocusRequester.requestFocus()
        ) {
            keyboardController?.show()
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.onAction(TaskAddAction.StartDraft(defaults))
    }

    AntBottomSheet(
        onDismissRequest = onDismiss,
        onExpanded = { sheetExpanded = true },
        modifier = modifier,
    ) { dismiss ->

        val status = viewModel.status

        LaunchedEffect(status) {
            if (status is SubmitStatus.Created && viewModel.status == status) {
                viewModel.onAction(TaskAddAction.CreatedHandled)
                dismiss()
            }
        }

        AnimatedContent(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
            targetState = currentContent,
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
                AddSheetContent.AddForm ->
                    CompositionLocalProvider(LocalTaskAddTitleFocusRequester provides titleFocusRequester) {
                        TaskAddForm(
                            modifier = Modifier.fillMaxWidth(),
                            draft = taskDraft,
                            title = viewModel.title,
                            description = viewModel.description,
                            canSubmit = viewModel.canSubmit,
                            projects = projects,
                            onSubmit = { viewModel.onAction(TaskAddAction.Submit) },
                            onNavigate = { destination -> currentContent = destination },
                            onBack = dismiss,
                        )
                    }

                AddSheetContent.ProjectPicker,
                AddSheetContent.DueDatePicker,
                AddSheetContent.PriorityPicker,
                ->
                    TaskDetailPicker(
                        content = content,
                        draft = taskDraft,
                        projects = projects,
                        onAction = viewModel::onAction,
                        onBack = { currentContent = AddSheetContent.AddForm },
                    )
            }
        }
    }
}

@Composable
private fun TaskDetailPicker(
    content: AddSheetContent,
    draft: TaskDraft,
    projects: List<ProjectListItem>,
    onAction: (TaskAddAction) -> Unit,
    onBack: () -> Unit,
) {
    when (content) {
        AddSheetContent.ProjectPicker ->
            ProjectPickerContent(
                projects = projects,
                selectedProjectId = draft.projectId,
                onProjectSelected = {
                    onAction(TaskAddAction.ProjectChanged(it))
                    onBack()
                },
                onBack = onBack,
            )

        AddSheetContent.DueDatePicker ->
            DueDatePickerContent(
                dueDate = draft.dueDate,
                dueTime = draft.dueTime,
                onDueDateChange = { onAction(TaskAddAction.DueDateChanged(it)) },
                onDueTimeChange = { onAction(TaskAddAction.DueTimeChanged(it)) },
                onBack = onBack,
            )

        AddSheetContent.PriorityPicker ->
            PriorityPickerContent(
                selectedPriority = draft.priority,
                onPriorityChange = {
                    onAction(TaskAddAction.PriorityChanged(it))
                    onBack()
                },
                onBack = onBack,
            )

        else -> Unit
    }
}
