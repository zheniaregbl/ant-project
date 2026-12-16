package com.nimain.antproject.tasks.screen.projecttasks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyIllustration
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.tasks.components.tasklist.DefaultHeaderSection
import com.nimain.antproject.tasks.components.tasklist.TaskListContent
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun ProjectTasksScreen(
    projectId: ProjectId,
    navigateToDetails: (TaskId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<ProjectTasksViewModel> { parametersOf(projectId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val projectTitle by viewModel.projectTitle.collectAsStateWithLifecycle()

    TaskListContent(
        state = state,
        emptyIllustration = EmptyIllustration.Project,
        emptyText = "В проекте нет задач",
        header = {
            DefaultHeaderSection(
                state = state,
                title = projectTitle ?: "Проект",
            )
        },
        onAction = viewModel::onAction,
        onTaskClick = navigateToDetails,
        modifier = modifier,
    )
}
