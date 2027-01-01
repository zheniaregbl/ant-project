package com.nimain.antproject.core.data

import androidx.room.useReaderConnection
import com.nimain.antproject.core.data.repository.DefaultTaskListRepository
import com.nimain.antproject.core.data.repository.DefaultTaskRepository
import com.nimain.antproject.core.database.AppDatabase
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.core.domain.tasks.model.TaskDraft
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskListItemStatus
import com.nimain.antproject.core.domain.tasks.model.TaskStatus
import com.nimain.antproject.core.domain.tasks.result.CreateTaskResult
import com.nimain.antproject.core.domain.tasks.result.DeleteTaskResult
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class DefaultTaskRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var clock: FixedClock
    private lateinit var appScope: AppCoroutineScope
    private lateinit var tasks: DefaultTaskRepository
    private lateinit var lists: DefaultTaskListRepository

    @BeforeTest
    fun setUp() {
        db = createTestDatabase()
        clock = FixedClock(BASE_TIME)
        appScope = AppCoroutineScope()
        tasks =
            DefaultTaskRepository(
                taskDao = db.taskDao(),
                subtaskDao = db.subtaskDao(),
                projectDao = db.projectDao(),
                taskTagDao = db.taskTagDao(),
                appScope = appScope,
                clock = clock,
            )
        lists = DefaultTaskListRepository(db.taskDao())
    }

    @AfterTest
    fun tearDown() {
        runTest { appScope.coroutineContext.job.cancelAndJoin() }
        db.close()
    }

    @Test
    fun createdTaskAppearsInInbox() =
        runTest {
            val id =
                tasks.createTaskOrFail(
                    TaskDraft(title = "Купить молоко", priority = Priority.High),
                    projectId = null,
                )

            val item = lists.inboxTasks().single()
            assertEquals(id, item.id)
            assertEquals("Купить молоко", item.title)
            assertEquals(Priority.High, item.priority)
            assertEquals(TaskListItemStatus.Active, item.status)
            assertNull(item.projectName)
        }

    @Test
    fun completedTaskDisappearsFromInbox() =
        runTest {
            val id = tasks.createTaskOrFail(TaskDraft(title = "Позвонить"), projectId = null)

            tasks.completeTask(id)
            awaitWrites()

            assertTrue(lists.inboxTasks().isEmpty())
        }

    @Test
    fun completingTaskTwiceKeepsFirstCompletionTime() =
        runTest {
            val id = tasks.createTaskOrFail()
            assertEquals(TaskStatus.Active, assertNotNull(tasks.observeTask(id).first()).status)

            tasks.completeTask(id)
            awaitWrites()

            val expected = TaskStatus.Done(completedAt = BASE_TIME)
            assertEquals(expected, assertNotNull(tasks.observeTask(id).first()).status)

            clock.current = BASE_TIME + 1.hours
            tasks.completeTask(id)
            awaitWrites()

            assertEquals(expected, assertNotNull(tasks.observeTask(id).first()).status)
        }

    @Test
    fun reopeningCompletedTaskRestoresActiveStatus() =
        runTest {
            val id = tasks.createTaskOrFail()

            tasks.completeTask(id)
            awaitWrites()

            assertEquals(
                TaskStatus.Done(completedAt = BASE_TIME),
                assertNotNull(tasks.observeTask(id).first()).status,
            )

            tasks.reopenTask(id)
            awaitWrites()

            assertEquals(
                TaskStatus.Active,
                assertNotNull(tasks.observeTask(id).first()).status,
            )
        }

    @Test
    fun createTaskInMissingProjectFails() =
        runTest {
            val missing = ProjectId(Uuid.generateV7().toString())

            assertEquals(CreateTaskResult.Failure, tasks.createTask(TaskDraft(title = "Задача"), missing))
            assertTrue(lists.inboxTasks().isEmpty())
        }

    @Test
    fun createTaskKeepsDueDateAndTime() =
        runTest {
            val dueDate = LocalDate(2026, 12, 1)
            val dueTime = LocalTime(8, 0)

            tasks.createTask(
                TaskDraft(
                    title = "Задача",
                    dueDate = dueDate,
                    dueTime = dueTime,
                ),
                projectId = null,
            )

            val item = lists.inboxTasks().single()

            assertEquals(dueDate, item.dueDate)
            assertEquals(dueTime, item.dueTime)
        }

    @Test
    fun createTaskTrimsTitle() =
        runTest {
            val title = "    Задача    "

            tasks.createTask(TaskDraft(title = title), projectId = null)

            assertEquals(
                title.trim(),
                lists
                    .inboxTasks()
                    .first()
                    .title,
            )
        }

    @Test
    fun completeMissingTaskDoesNothing() =
        runTest {
            val id = TaskId(Uuid.generateV7().toString())
            tasks.completeTask(id)
            awaitWrites()

            assertNull(tasks.observeTask(id).first())
        }

    @Test
    fun partialUpdatesKeepOtherFieldsAndCreatedAt() =
        runTest {
            val original = TaskDraft(title = "Задача", priority = Priority.Low)
            val id = tasks.createTaskOrFail(original, projectId = null)

            clock.current = BASE_TIME + 1.hours
            val description = "Описание"

            tasks.updateDescription(id, description)
            tasks.updatePriority(id, Priority.None)
            awaitWrites()

            val item = assertNotNull(tasks.observeTask(id).first())
            assertEquals(original.title, item.title)
            assertEquals(description, item.description)
            assertEquals(Priority.None, item.priority)

            db.useReaderConnection { connection ->
                connection.usePrepared("SELECT created_at, updated_at FROM task") { statement ->
                    assertTrue(statement.step())
                    assertEquals(BASE_TIME.toEpochMilliseconds(), statement.getLong(0))
                    assertEquals(clock.current.toEpochMilliseconds(), statement.getLong(1))
                }
            }
        }

    @Test
    fun updateMissingTaskDoesNothing() =
        runTest {
            val id = TaskId(Uuid.generateV7().toString())
            tasks.updateTitle(id, "Задача")
            awaitWrites()

            assertNull(tasks.observeTask(id).first())
        }

    @Test
    fun movingTaskToProjectAndBackTogglesInbox() =
        runTest {
            val projectId = db.insertProject()

            val id = tasks.createTaskOrFail(TaskDraft(title = "Задача"), projectId = null)
            assertTrue(lists.inboxTasks().isNotEmpty())

            tasks.moveTaskToProject(id = id, projectId = projectId)
            awaitWrites()
            assertTrue(lists.inboxTasks().isEmpty())

            tasks.moveTaskToProject(id = id, projectId = null)
            awaitWrites()
            assertTrue(lists.inboxTasks().isNotEmpty())
        }

    @Test
    fun movingMissingTaskToProjectDoesNothing() =
        runTest {
            val projectId = db.insertProject()

            val id = TaskId(Uuid.generateV7().toString())
            tasks.moveTaskToProject(id, projectId)
            awaitWrites()

            assertNull(tasks.observeTask(id).first())
        }

    @Test
    fun moveTaskToMissingProject() =
        runTest {
            val id = tasks.createTaskOrFail(TaskDraft(title = "Задача"), projectId = null)

            tasks.moveTaskToProject(id, ProjectId(Uuid.generateV7().toString()))
            awaitWrites()

            assertEquals(
                id,
                lists
                    .inboxTasks()
                    .first()
                    .id,
            )
        }

    @Test
    fun removeMissingTaskDoesNothing() =
        runTest {
            val id = TaskId(Uuid.generateV7().toString())
            assertEquals(DeleteTaskResult.Success, tasks.removeTask(id))

            assertNull(tasks.observeTask(id).first())
        }

    private suspend fun awaitWrites() {
        val job = appScope.coroutineContext.job
        job.children.toList().joinAll()
    }
}
