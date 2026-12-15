package com.nimain.antproject.tasks.screen.summary.components.projecteditor

import com.nimain.antproject.core.domain.projects.model.ProjectId

sealed interface ProjectEditorMode {
    data object Create : ProjectEditorMode

    data class Rename(
        val projectId: ProjectId,
        val initialTitle: String,
    ) : ProjectEditorMode
}
