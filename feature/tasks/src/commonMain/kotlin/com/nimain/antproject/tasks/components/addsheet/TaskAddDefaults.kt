package com.nimain.antproject.tasks.components.addsheet

import com.nimain.antproject.core.domain.projects.model.ProjectId
import kotlinx.datetime.LocalDate

internal data class TaskAddDefaults(
    val dueDate: LocalDate? = null,
    val projectId: ProjectId? = null,
)
