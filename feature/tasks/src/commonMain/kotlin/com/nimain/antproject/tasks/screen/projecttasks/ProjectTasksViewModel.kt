package com.nimain.antproject.tasks.screen.projecttasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nimain.antproject.core.domain.projects.ProjectRepository
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskListItem
import com.nimain.antproject.core.domain.tasks.model.TaskListItemStatus
import com.nimain.antproject.core.domain.tasks.repository.TaskListRepository
import com.nimain.antproject.core.domain.tasks.repository.TaskRepository
import com.nimain.antproject.core.domain.tasks.result.TasksResult
import com.nimain.antproject.tasks.components.tasklist.TaskListAction
import com.nimain.antproject.tasks.components.tasklist.TaskListUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

internal class ProjectTasksViewModel(
    projectId: ProjectId,
    taskListRepository: TaskListRepository,
    projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
) : ViewModel() {
    private val completedTasksMap = MutableStateFlow<Map<TaskId, Pair<TaskListItem, Int>>>(mapOf())

    val projectTitle: StateFlow<String?> =
        projectRepository
            .observeProject(projectId)
            .map { it?.title }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val uiState: StateFlow<TaskListUiState> =
        taskListRepository
            .observeProjectTasks(projectId)
            .combine(
                completedTasksMap,
            ) { tasks, completed ->
                when (tasks) {
                    is TasksResult.Success ->
                        if (tasks.tasks.isEmpty() && completed.isEmpty()) {
                            TaskListUiState.Empty
                        } else {
                            val projectTasks =
                                tasks.tasks
                                    .filter { it.id !in completed }
                                    .toMutableList()
                            val completedTasks =
                                completed.values
                                    .sortedBy { it.second }

                            completedTasks.forEach { (task, index) ->
                                if (projectTasks.size <= index) {
                                    projectTasks.add(task)
                                } else {
                                    projectTasks.add(index, task)
                                }
                            }

                            TaskListUiState.Content(projectTasks)
                        }
                    TasksResult.Failure -> TaskListUiState.Error
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), TaskListUiState.Loading)

    fun onAction(action: TaskListAction) {
        when (action) {
            is TaskListAction.DeleteTaskConfirmed -> deleteTask(action.taskId)
            is TaskListAction.TaskChecked -> completeTask(action.taskId)
        }
    }

    private fun deleteTask(taskId: TaskId) {
        completedTasksMap.update { it.minus(taskId) }

        taskRepository.removeTask(taskId)
    }

    private fun completeTask(taskId: TaskId) {
        if (taskId in completedTasksMap.value) return

        val (index, item) =
            (uiState.value as? TaskListUiState.Content)
                ?.tasks
                ?.withIndex()
                ?.firstOrNull { it.value.id == taskId }
                ?: return

        completedTasksMap.update {
            it.plus(taskId to (item.copy(status = TaskListItemStatus.Done) to index))
        }
        viewModelScope.launch {
            delay(REMOVE_COMPLETED_TASK_DELAY_MILLIS.milliseconds)
            completedTasksMap.update { it.minus(taskId) }
        }
        taskRepository.completeTask(taskId)
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val REMOVE_COMPLETED_TASK_DELAY_MILLIS = 1_000L
    }
}
