package com.nimain.antproject.tasks.screen.summary

import com.nimain.antproject.core.domain.projects.model.ProjectListItem

internal data class SummaryUiState(
    val projects: List<ProjectListItem> = emptyList(),
    val tagCount: Int = 0,
)
