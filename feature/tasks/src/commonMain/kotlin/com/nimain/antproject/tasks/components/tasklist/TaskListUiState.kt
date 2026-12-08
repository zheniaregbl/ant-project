package com.nimain.antproject.tasks.components.tasklist

import com.nimain.antproject.core.domain.tasks.model.TaskListItem

internal sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    data object Empty : TaskListUiState

    data class Content(
        val tasks: List<TaskListItem>,
    ) : TaskListUiState

    data object Error : TaskListUiState
}
