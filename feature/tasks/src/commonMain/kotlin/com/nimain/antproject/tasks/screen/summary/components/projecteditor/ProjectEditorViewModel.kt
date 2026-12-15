package com.nimain.antproject.tasks.screen.summary.components.projecteditor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nimain.antproject.core.domain.common.exception.ProjectNotFoundException
import com.nimain.antproject.core.domain.projects.ProjectRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ProjectEditorViewModel(
    private val projectRepository: ProjectRepository,
) : ViewModel() {
    var status: SubmitStatus by mutableStateOf(SubmitStatus.Idle)
        private set

    fun onSubmit(
        mode: ProjectEditorMode,
        title: String,
    ) {
        if (status == SubmitStatus.Saving || status == SubmitStatus.Saved) return

        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return

        status = SubmitStatus.Saving
        viewModelScope.launch {
            status =
                try {
                    when (mode) {
                        ProjectEditorMode.Create -> projectRepository.createProject(trimmedTitle)
                        is ProjectEditorMode.Rename -> projectRepository.renameProject(mode.projectId, trimmedTitle)
                    }
                    SubmitStatus.Saved
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: ProjectNotFoundException) {
                    SubmitStatus.ProjectNotFound
                } catch (_: Exception) {
                    SubmitStatus.Failed
                }
        }
    }

    fun onDismissed() {
        status = SubmitStatus.Idle
    }

    enum class SubmitStatus {
        Idle,
        Saving,
        Saved,
        ProjectNotFound,
        Failed,
    }
}
