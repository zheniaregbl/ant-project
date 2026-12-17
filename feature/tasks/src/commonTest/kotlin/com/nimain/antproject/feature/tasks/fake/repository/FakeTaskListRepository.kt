package com.nimain.antproject.feature.tasks.fake.repository

import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskListItem
import com.nimain.antproject.core.domain.tasks.model.TaskListItemStatus
import com.nimain.antproject.core.domain.tasks.repository.TaskListRepository
import com.nimain.antproject.core.domain.tasks.result.TasksResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

internal class FakeTaskListRepository : TaskListRepository {
    private val inbox = MutableStateFlow<TasksResult?>(null)
    private val tasksByDate = mutableMapOf<LocalDate, MutableStateFlow<TasksResult?>>()
    private val tasksByProject = mutableMapOf<ProjectId, MutableStateFlow<TasksResult?>>()

    fun emitProjectResult(
        projectId: ProjectId,
        result: TasksResult,
    ) {
        projectResults(projectId).value = result
    }

    private fun projectResults(projectId: ProjectId): MutableStateFlow<TasksResult?> =
        tasksByProject.getOrPut(projectId) { MutableStateFlow(null) }

    fun emitTodayResult(
        date: LocalDate,
        result: TasksResult,
    ) {
        resultsFor(date).value = result
    }

    private fun resultsFor(date: LocalDate): MutableStateFlow<TasksResult?> =
        tasksByDate.getOrPut(date) { MutableStateFlow(null) }

    fun emitInbox(tasks: List<TaskListItem>) {
        inbox.value = TasksResult.Success(tasks)
    }

    fun emitInboxFailure() {
        inbox.value = TasksResult.Failure
    }

    fun findTask(id: TaskId): TaskListItem? = (inbox.value as? TasksResult.Success)?.tasks?.find { it.id == id }

    fun completeTask(id: TaskId) {
        updateTasks { tasks ->
            tasks.map { task -> if (task.id == id) task.copy(status = TaskListItemStatus.Done) else task }
        }
    }

    fun removeTask(id: TaskId) {
        updateTasks { tasks -> tasks.filterNot { it.id == id } }
    }

    private fun updateTasks(transform: (List<TaskListItem>) -> List<TaskListItem>) {
        (listOf(inbox) + tasksByProject.values).forEach { results ->
            results.update { result ->
                if (result is TasksResult.Success) TasksResult.Success(transform(result.tasks)) else result
            }
        }
    }

    override fun observeInboxTasks(): Flow<TasksResult> =
        inbox.filterNotNull().map { result ->
            if (result is TasksResult.Success) {
                TasksResult.Success(result.tasks.filter { it.status == TaskListItemStatus.Active })
            } else {
                result
            }
        }

    override fun observeProjectTasks(projectId: ProjectId): Flow<TasksResult> =
        projectResults(projectId).filterNotNull().map { result ->
            if (result is TasksResult.Success) {
                TasksResult.Success(result.tasks.filter { it.status == TaskListItemStatus.Active })
            } else {
                result
            }
        }

    override fun observeTodayTasks(today: LocalDate): Flow<TasksResult> = resultsFor(today).filterNotNull()

    override fun observeDateRangeTasks(
        fromDate: LocalDate,
        toDate: LocalDate,
    ): Flow<TasksResult> = flowOf(TasksResult.Success(emptyList()))
}
