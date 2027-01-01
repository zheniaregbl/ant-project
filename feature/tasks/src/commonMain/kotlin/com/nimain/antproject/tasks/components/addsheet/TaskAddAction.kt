package com.nimain.antproject.tasks.components.addsheet

import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.model.Priority
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

internal sealed class TaskAddAction {
    data class StartDraft(
        val defaults: TaskAddDefaults,
    ) : TaskAddAction()

    data class DueDateChanged(
        val date: LocalDate?,
    ) : TaskAddAction()

    data class DueTimeChanged(
        val time: LocalTime?,
    ) : TaskAddAction()

    data class ProjectChanged(
        val projectId: ProjectId?,
    ) : TaskAddAction()

    data class PriorityChanged(
        val priority: Priority,
    ) : TaskAddAction()

    data object Submit : TaskAddAction()

    data object CreatedHandled : TaskAddAction()
}
