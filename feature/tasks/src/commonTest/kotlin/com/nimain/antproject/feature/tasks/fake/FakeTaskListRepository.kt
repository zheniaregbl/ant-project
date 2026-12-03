package com.nimain.antproject.feature.tasks.fake

import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskListItem
import com.nimain.antproject.core.domain.tasks.model.TaskListItemStatus
import com.nimain.antproject.core.domain.tasks.repository.TaskListRepository
import com.nimain.antproject.core.domain.tasks.result.TasksResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

internal class FakeTaskListRepository : TaskListRepository {
    private val inbox = MutableStateFlow<TasksResult?>(null)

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
        inbox.update { result ->
            if (result is TasksResult.Success) TasksResult.Success(transform(result.tasks)) else result
        }
    }

    override fun observeInboxTasks(): Flow<TasksResult> =
        inbox.filterNotNull().map { result ->
            if (result is TasksResult.Success) {
                TasksResult.Success(result.tasks.filterNot { it.status == TaskListItemStatus.Done })
            } else {
                result
            }
        }

    override fun observeProjectTasks(projectId: ProjectId) = emptyFlow<List<TaskListItem>>()

    override fun observeTodayTasks(today: LocalDate) = emptyFlow<List<TaskListItem>>()

    override fun observeDateRangeTasks(
        fromDate: LocalDate,
        toDate: LocalDate,
    ) = emptyFlow<List<TaskListItem>>()
}
