package com.nimain.antproject.tasks.components.addsheet

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nimain.antproject.core.domain.projects.ProjectRepository
import com.nimain.antproject.core.domain.tasks.model.TaskDraft
import com.nimain.antproject.core.domain.tasks.repository.TaskRepository
import com.nimain.antproject.core.domain.tasks.result.CreateTaskResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class TaskAddViewModel(
    private val taskRepository: TaskRepository,
    projectRepository: ProjectRepository,
) : ViewModel() {
    val title = TextFieldState()
    val description = TextFieldState()

    private val _taskDraft = MutableStateFlow(TaskDraft(title.text.toString()))
    val taskDraft = _taskDraft.asStateFlow()

    var status: SubmitStatus by mutableStateOf(SubmitStatus.Idle)
        private set

    val canSubmit: Boolean
        get() =
            title.text.isNotBlank() &&
                (status == SubmitStatus.Idle || status == SubmitStatus.Failed)

    val projects = projectRepository.observeProjects()

    fun onAction(action: TaskAddAction) {
        when (action) {
            is TaskAddAction.StartDraft -> {
                title.clearText()
                description.clearText()
                _taskDraft.value =
                    TaskDraft(
                        title = "",
                        dueDate = action.defaults.dueDate,
                        projectId = action.defaults.projectId,
                    )
                status = SubmitStatus.Idle
            }
            is TaskAddAction.DueDateChanged -> {
                _taskDraft.update {
                    it.copy(
                        dueDate = action.date,
                        dueTime = if (action.date == null) null else it.dueTime,
                    )
                }
            }
            is TaskAddAction.DueTimeChanged -> _taskDraft.update { it.copy(dueTime = action.time) }
            is TaskAddAction.PriorityChanged -> _taskDraft.update { it.copy(priority = action.priority) }
            is TaskAddAction.ProjectChanged -> _taskDraft.update { it.copy(projectId = action.projectId) }
            TaskAddAction.Submit -> onSubmit()
            TaskAddAction.CreatedHandled -> {
                if (status is SubmitStatus.Created) status = SubmitStatus.Idle
            }
        }
    }

    private fun onSubmit() {
        if (!canSubmit) return
        val titleText = title.text.toString().trim()
        val descriptionText =
            description.text
                .toString()
                .trim()
                .ifBlank { null }
        status = SubmitStatus.Saving

        _taskDraft.update {
            it.copy(
                title = titleText,
                description = descriptionText,
            )
        }

        viewModelScope.launch {
            status =
                when (
                    val result =
                        taskRepository.createTask(
                            draft = _taskDraft.value,
                            projectId = _taskDraft.value.projectId,
                        )
                ) {
                    is CreateTaskResult.Success -> SubmitStatus.Created(result.taskId)
                    CreateTaskResult.Failure -> SubmitStatus.Failed
                }
        }
    }
}
