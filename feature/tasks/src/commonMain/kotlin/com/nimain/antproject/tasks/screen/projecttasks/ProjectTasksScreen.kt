package com.nimain.antproject.tasks.screen.projecttasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.back_svg
import ant_project.feature.tasks.generated.resources.dots_svg
import com.nimain.antproject.core.designsystem.components.AntCaption
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyIllustration
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.tasks.components.ActionsSheet
import com.nimain.antproject.tasks.components.projectActions
import com.nimain.antproject.tasks.components.tasklist.TaskListContent
import com.nimain.antproject.tasks.components.tasklist.TaskListUiState
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.LocalProjectEditorController
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.ProjectEditorMode
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun ProjectTasksScreen(
    projectId: ProjectId,
    navigateToDetails: (TaskId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<ProjectTasksViewModel> { parametersOf(projectId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val projectTitle by viewModel.projectTitle.collectAsStateWithLifecycle()
    val deletionState by viewModel.deletionState.collectAsStateWithLifecycle()

    var showProjectActions by remember { mutableStateOf(false) }
    var deletionPreview by remember(viewModel) { mutableStateOf<Pair<String, TaskListUiState>?>(null) }
    val editor = LocalProjectEditorController.current

    LaunchedEffect(deletionState) {
        when (deletionState) {
            ProjectDeletionState.Deleted -> onBack()
            ProjectDeletionState.Failed -> deletionPreview = null
            else -> Unit
        }
    }

    val visibleTitle = deletionPreview?.first ?: projectTitle ?: "Проект"
    val visibleState = deletionPreview?.second ?: state

    TaskListContent(
        state = visibleState,
        emptyIllustration = EmptyIllustration.Project,
        emptyText = "В проекте нет задач",
        header = {
            ProjectTasksHeader(
                state = visibleState,
                title = visibleTitle,
                onActionsClick = { showProjectActions = true },
                onBack = onBack,
            )
        },
        onAction = { viewModel.onAction(ProjectTasksAction.TaskList(it)) },
        onTaskClick = navigateToDetails,
        modifier = modifier,
    )

    if (showProjectActions) {
        ActionsSheet(
            title = projectTitle ?: "Проект",
            actions =
                projectActions(
                    title = projectTitle ?: "Проект",
                    onRename = {
                        editor.open(
                            ProjectEditorMode.Rename(
                                projectId = projectId,
                                initialTitle = projectTitle ?: "Проект",
                            ),
                        )
                        showProjectActions = false
                    },
                    onDeleteConfirm = {
                        deletionPreview = (projectTitle ?: "Проект") to state
                        viewModel.onAction(ProjectTasksAction.DeleteProjectConfirmed)
                    },
                ),
            onDismiss = { showProjectActions = false },
        )
    }
}

@Composable
private fun ProjectTasksHeader(
    state: TaskListUiState,
    title: String,
    onActionsClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countText =
        when (state) {
            is TaskListUiState.Content -> "${state.tasks.size} задач"
            TaskListUiState.Empty -> "Нет задач"
            TaskListUiState.Loading, TaskListUiState.Error -> null
        }
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AntIconButton(
                icon = painterResource(Res.drawable.back_svg),
                contentDescription = "Назад",
                onClick = onBack,
            )
            AntIconButton(
                icon = painterResource(Res.drawable.dots_svg),
                contentDescription = "",
                onClick = onActionsClick,
            )
        }
        if (countText != null) {
            AntCaption(
                modifier = Modifier.padding(top = 16.dp),
                text = countText,
            )
        } else {
            Spacer(Modifier.padding(top = 16.dp))
        }
        Text(
            modifier = Modifier.padding(top = 10.dp),
            text = title,
            style = MaterialTheme.typography.displayMedium,
        )
    }
}
