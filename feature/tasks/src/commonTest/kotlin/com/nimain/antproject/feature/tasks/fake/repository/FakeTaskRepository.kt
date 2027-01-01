package com.nimain.antproject.feature.tasks.fake.repository

import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tags.TagId
import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import com.nimain.antproject.core.domain.tasks.model.TaskDetail
import com.nimain.antproject.core.domain.tasks.model.TaskDraft
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.repository.TaskRepository
import com.nimain.antproject.core.domain.tasks.result.CreateTaskResult
import com.nimain.antproject.core.domain.tasks.result.DeleteTaskResult
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

internal class FakeTaskRepository(
    private val taskList: FakeTaskListRepository,
) : TaskRepository {
    val completedIds = mutableListOf<TaskId>()
    val removedIds = mutableListOf<TaskId>()

    override fun completeTask(id: TaskId) {
        completedIds += id
        taskList.completeTask(id)
    }

    override suspend fun removeTask(id: TaskId): DeleteTaskResult {
        removedIds += id
        taskList.removeTask(id)
        return DeleteTaskResult.Success
    }

    override fun observeTask(id: TaskId): Flow<TaskDetail?> = unsupportedOperation()

    override suspend fun createTask(
        draft: TaskDraft,
        projectId: ProjectId?,
    ): CreateTaskResult = unsupportedOperation()

    override fun reopenTask(id: TaskId): Unit = unsupportedOperation()

    override fun moveTaskToProject(
        id: TaskId,
        projectId: ProjectId?,
    ): Unit = unsupportedOperation()

    override fun updateTitle(
        id: TaskId,
        title: String,
    ): Unit = unsupportedOperation()

    override fun updateDescription(
        id: TaskId,
        description: String?,
    ): Unit = unsupportedOperation()

    override fun updatePriority(
        id: TaskId,
        priority: Priority,
    ): Unit = unsupportedOperation()

    override fun updateDueDateTime(
        id: TaskId,
        dueDate: LocalDate?,
        dueTime: LocalTime?,
    ): Unit = unsupportedOperation()

    override fun addSubtask(
        id: TaskId,
        title: String,
    ): Unit = unsupportedOperation()

    override fun renameSubtask(
        id: TaskId,
        subtaskId: SubtaskId,
        title: String,
    ): Unit = unsupportedOperation()

    override fun toggleSubtaskCompletion(
        id: TaskId,
        subtaskId: SubtaskId,
    ): Unit = unsupportedOperation()

    override fun removeSubtask(
        id: TaskId,
        subtaskId: SubtaskId,
    ): Unit = unsupportedOperation()

    override fun toggleTag(
        id: TaskId,
        tagId: TagId,
    ): Unit = unsupportedOperation()

    private fun unsupportedOperation(): Nothing = error("This test fake supports only completing and removing tasks")
}
