package com.nimain.antproject.tasks.screen.today

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyIllustration
import com.nimain.antproject.tasks.components.addsheet.TaskAddDefaults
import com.nimain.antproject.tasks.components.tasklist.DefaultHeaderSection
import com.nimain.antproject.tasks.components.tasklist.TaskListContent
import com.nimain.antproject.tasks.time.LocalCurrentDate
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun TodayScreen(modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<TodayViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TaskListContent(
        state = state,
        emptyIllustration = EmptyIllustration.Today,
        emptyText = "На сегодня всё",
        header = {
            DefaultHeaderSection(
                state = state,
                title = "Сегодня",
            )
        },
        taskAddDefaults = TaskAddDefaults(dueDate = LocalCurrentDate.current),
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}
