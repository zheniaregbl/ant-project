package com.nimain.antproject.tasks.screen.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nimain.antproject.core.domain.projects.ProjectRepository
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tags.TagRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class SummaryViewModel(
    private val projectRepository: ProjectRepository,
    tagRepository: TagRepository,
) : ViewModel() {
    val uiState: StateFlow<SummaryUiState> =
        projectRepository
            .observeProjects()
            .combine(tagRepository.observeTags()) { projects, tags ->
                SummaryUiState(
                    projects = projects,
                    tagCount = tags.size,
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SummaryUiState())

    fun onDeleteProjectConfirmed(projectId: ProjectId) {
        viewModelScope.launch {
            projectRepository.removeProject(projectId)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
