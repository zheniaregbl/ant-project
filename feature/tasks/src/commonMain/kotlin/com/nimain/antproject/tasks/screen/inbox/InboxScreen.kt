package com.nimain.antproject.tasks.screen.inbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyIllustration
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.tasks.components.tasklist.DefaultHeaderSection
import com.nimain.antproject.tasks.components.tasklist.TaskListContent
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun InboxScreen(
    navigateToDetails: (TaskId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<InboxViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TaskListContent(
        state = state,
        emptyIllustration = EmptyIllustration.Inbox,
        emptyText = "Входящие разобраны",
        header = {
            DefaultHeaderSection(
                state = state,
                title = "Входящие",
            )
        },
        onAction = viewModel::onAction,
        onTaskClick = navigateToDetails,
        modifier = modifier,
    )
}
