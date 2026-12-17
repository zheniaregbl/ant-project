package com.nimain.antproject.tasks.screen.projecttasks

import com.nimain.antproject.tasks.components.tasklist.TaskListAction

internal sealed interface ProjectTasksAction {
    data class TaskList(
        val action: TaskListAction,
    ) : ProjectTasksAction

    data object DeleteProjectConfirmed : ProjectTasksAction
}
