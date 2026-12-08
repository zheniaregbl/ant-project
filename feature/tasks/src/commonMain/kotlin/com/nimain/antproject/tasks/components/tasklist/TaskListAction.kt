package com.nimain.antproject.tasks.components.tasklist

import com.nimain.antproject.core.domain.tasks.model.TaskId

internal sealed interface TaskListAction {
    data class TaskChecked(
        val taskId: TaskId,
    ) : TaskListAction

    data class DeleteTaskConfirmed(
        val taskId: TaskId,
    ) : TaskListAction
}
