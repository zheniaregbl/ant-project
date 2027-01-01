package com.nimain.antproject.tasks.components.detailsheet

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nimain.antproject.core.domain.projects.ProjectRepository
import com.nimain.antproject.core.domain.tags.TagRepository
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskStatus
import com.nimain.antproject.core.domain.tasks.repository.TaskRepository
import com.nimain.antproject.core.domain.tasks.result.DeleteTaskResult
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
internal class DetailViewModel(
    private val taskRepository: TaskRepository,
    projectRepository: ProjectRepository,
    tagRepository: TagRepository,
    private val taskId: TaskId,
) : ViewModel() {
    val title = TextFieldState()
    val description = TextFieldState()
    val errorString = MutableStateFlow<String?>(null)

    private var fieldsInitialized = false
    private val taskDetails =
        taskRepository
            .observeTask(taskId)
            .onEach { task ->
                if (!fieldsInitialized && task != null) {
                    title.setTextAndPlaceCursorAtEnd(task.title)
                    description.setTextAndPlaceCursorAtEnd(task.description.orEmpty())
                    fieldsInitialized = true
                }
            }.shareIn(viewModelScope, SharingStarted.Eagerly, replay = 1)

    val uiState: StateFlow<DetailUiState> =
        combine(
            taskDetails,
            projectRepository.observeProjects(),
            tagRepository.observeTags(),
        ) { detail, projects, tags ->
            if (detail != null) {
                DetailUiState.Content(
                    taskDetail = detail,
                    projects = projects,
                    tags = tags,
                )
            } else {
                DetailUiState.Error
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), DetailUiState.Loading)

    private val _taskDeletionState = MutableStateFlow(TaskDeletionState.Idle)
    val taskDeletionState = _taskDeletionState.asStateFlow()

    init {
        viewModelScope.launch {
            taskDetails.filterNotNull().first()

            launch {
                snapshotFlow { title.text }
                    .map { chars -> chars.toString() }
                    .onEach {
                        if (it.isBlank()) {
                            errorString.update { "Заголовок не должен быть пустым" }
                        } else {
                            errorString.update { null }
                        }
                    }.debounce(DEBOUNCE_TIME_MILLIS.milliseconds)
                    .filter { it.isNotBlank() && it != taskDetails.replayCache.lastOrNull()?.title }
                    .collect { taskRepository.updateTitle(taskId, it) }
            }

            launch {
                snapshotFlow { description.text }
                    .map { chars -> chars.toString().ifBlank { null } }
                    .debounce(DEBOUNCE_TIME_MILLIS.milliseconds)
                    .filter { it != taskDetails.replayCache.lastOrNull()?.description }
                    .collect { taskRepository.updateDescription(taskId, it) }
            }
        }
    }

    fun onAction(action: DetailAction) {
        when (action) {
            is DetailAction.TaskToggled -> toggleTaskCompletion()

            is DetailAction.DeleteTaskConfirmed -> deleteTask()

            is DetailAction.PriorityChanged ->
                taskRepository.updatePriority(taskId, action.priority)

            is DetailAction.ProjectChanged ->
                taskRepository.moveTaskToProject(taskId, action.projectId)

            is DetailAction.DueDateChanged -> {
                val task = (uiState.value as? DetailUiState.Content)?.taskDetail ?: return

                taskRepository.updateDueDateTime(
                    id = taskId,
                    dueDate = action.date,
                    dueTime = task.dueTime.takeIf { action.date != null },
                )
            }

            is DetailAction.DueTimeChanged -> {
                val date =
                    (uiState.value as? DetailUiState.Content)?.taskDetail?.dueDate
                        ?: return

                taskRepository.updateDueDateTime(
                    id = taskId,
                    dueDate = date,
                    dueTime = action.time,
                )
            }

            is DetailAction.SubtaskCreated ->
                taskRepository.addSubtask(taskId, action.title)

            is DetailAction.SubtaskToggled ->
                taskRepository.toggleSubtaskCompletion(taskId, action.subtaskId)

            is DetailAction.SubtaskRenamed ->
                taskRepository.renameSubtask(taskId, action.subtaskId, action.newTitle)

            is DetailAction.SubtaskDeleted ->
                taskRepository.removeSubtask(taskId, action.subtaskId)

            is DetailAction.TagToggled ->
                taskRepository.toggleTag(taskId, action.tagId)
        }
    }

    private fun toggleTaskCompletion() {
        val state = (uiState.value as? DetailUiState.Content)?.taskDetail?.status ?: return
        when (state) {
            is TaskStatus.Done -> taskRepository.reopenTask(taskId)
            TaskStatus.Active, TaskStatus.Skipped -> taskRepository.completeTask(taskId)
        }
    }

    private fun deleteTask() {
        if (_taskDeletionState.value == TaskDeletionState.Idle ||
            _taskDeletionState.value == TaskDeletionState.Failed
        ) {
            _taskDeletionState.update { TaskDeletionState.Deleting }
            viewModelScope.launch {
                val result = taskRepository.removeTask(taskId)
                when (result) {
                    DeleteTaskResult.Failure -> _taskDeletionState.update { TaskDeletionState.Failed }
                    DeleteTaskResult.Success -> _taskDeletionState.update { TaskDeletionState.Deleted }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()

        val task = taskDetails.replayCache.lastOrNull() ?: return

        val savedTitle = task.title
        val currentTitle = title.text.toString()

        val savedDescription = task.description
        val currentDescription = description.text.toString().ifBlank { null }

        if (currentTitle.isNotBlank() && currentTitle != savedTitle) {
            taskRepository.updateTitle(taskId, currentTitle)
        }

        if (currentDescription != savedDescription) {
            taskRepository.updateDescription(taskId, currentDescription)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val DEBOUNCE_TIME_MILLIS = 300L
    }
}
