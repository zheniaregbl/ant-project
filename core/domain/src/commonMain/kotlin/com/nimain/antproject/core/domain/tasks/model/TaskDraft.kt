package com.nimain.antproject.core.domain.tasks.model

import com.nimain.antproject.core.domain.projects.model.ProjectId
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class TaskDraft(
    val title: String,
    val description: String? = null,
    val priority: Priority = Priority.None,
    val dueDate: LocalDate? = null,
    val dueTime: LocalTime? = null,
    val projectId: ProjectId? = null,
) {
    init {
        if (description != null) {
            require(description.isNotBlank()) { "Description can not be blank" }
        }

        if (dueTime != null) {
            requireNotNull(dueDate) { "TaskDraft is invalid, because have dueTime, but have not dueDate." }
        }
    }
}
