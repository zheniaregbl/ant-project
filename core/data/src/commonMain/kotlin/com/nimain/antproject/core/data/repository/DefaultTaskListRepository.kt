package com.nimain.antproject.core.data.repository

import androidx.sqlite.SQLiteException
import com.nimain.antproject.core.data.mapper.toListItem
import com.nimain.antproject.core.data.mapper.toUuid
import com.nimain.antproject.core.database.dao.TaskDao
import com.nimain.antproject.core.database.model.TaskListRow
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.repository.TaskListRepository
import com.nimain.antproject.core.domain.tasks.result.TasksResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate

internal class DefaultTaskListRepository(
    private val taskDao: TaskDao,
) : TaskListRepository {
    override fun observeInboxTasks(): Flow<TasksResult> =
        taskDao
            .observeInbox()
            .map<List<TaskListRow>, TasksResult> { rows ->
                TasksResult.Success(rows.map(TaskListRow::toListItem))
            }.catch { e ->
                if (e is SQLiteException) emit(TasksResult.Failure) else throw e
            }

    override fun observeProjectTasks(projectId: ProjectId): Flow<TasksResult> =
        taskDao
            .observeByProject(projectId.toUuid())
            .map<List<TaskListRow>, TasksResult> { rows ->
                TasksResult.Success(rows.map(TaskListRow::toListItem))
            }.catch { e ->
                if (e is SQLiteException) emit(TasksResult.Failure) else throw e
            }

    override fun observeTodayTasks(today: LocalDate): Flow<TasksResult> =
        taskDao
            .observeToday(today.toString())
            .map<List<TaskListRow>, TasksResult> { rows ->
                TasksResult.Success(rows.map(TaskListRow::toListItem))
            }.catch { e ->
                if (e is SQLiteException) emit(TasksResult.Failure) else throw e
            }

    override fun observeDateRangeTasks(
        fromDate: LocalDate,
        toDate: LocalDate,
    ): Flow<TasksResult> {
        TODO("Not yet implemented")
    }
}
