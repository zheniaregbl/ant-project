package com.nimain.antproject.core.data

import androidx.room.useReaderConnection
import com.nimain.antproject.core.data.repository.DefaultTaskRepository
import com.nimain.antproject.core.database.AppDatabase
import com.nimain.antproject.core.domain.tasks.model.Subtask
import com.nimain.antproject.core.domain.tasks.model.SubtaskId
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.result.DeleteTaskResult
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class DefaultSubtaskRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var appScope: AppCoroutineScope
    private lateinit var tasks: DefaultTaskRepository

    @BeforeTest
    fun setUp() {
        db = createTestDatabase()
        appScope = AppCoroutineScope()
        tasks =
            DefaultTaskRepository(
                taskDao = db.taskDao(),
                subtaskDao = db.subtaskDao(),
                projectDao = db.projectDao(),
                taskTagDao = db.taskTagDao(),
                appScope = appScope,
                clock = FixedClock(BASE_TIME),
            )
    }

    @AfterTest
    fun tearDown() {
        runTest { appScope.coroutineContext.job.cancelAndJoin() }
        db.close()
    }

    @Test
    fun addedSubtaskAppearsOnParentAsIncomplete() =
        runTest {
            val taskId = tasks.createTaskOrFail()

            val subtask = addSubtask(taskId, "Подзадача")

            assertEquals("Подзадача", subtask.title)
            assertFalse(subtask.isDone)
        }

    @Test
    fun addingSubtaskToMissingTaskLeavesNoOrphan() =
        runTest {
            val missing = TaskId(Uuid.generateV7().toString())

            tasks.addSubtask(missing, "Подзадача")
            awaitWrites()

            assertEquals(0L, countSubtasks())
        }

    @Test
    fun renamingMissingSubtaskLeavesExistingSubtaskUnchanged() =
        runTest {
            val taskId = tasks.createTaskOrFail()
            val existing = addSubtask(taskId, "Подзадача")
            val missing = SubtaskId(Uuid.generateV7().toString())

            tasks.renameSubtask(taskId, missing, "Новое")
            awaitWrites()

            assertEquals(listOf(existing), subtasksOf(taskId))
        }

    @Test
    fun togglingMissingSubtaskLeavesExistingSubtaskUnchanged() =
        runTest {
            val taskId = tasks.createTaskOrFail()
            val existing = addSubtask(taskId, "Подзадача")
            val missing = SubtaskId(Uuid.generateV7().toString())

            tasks.toggleSubtaskCompletion(taskId, missing)
            awaitWrites()

            assertEquals(listOf(existing), subtasksOf(taskId))
        }

    @Test
    fun deletingTaskCascadesToSubtasks() =
        runTest {
            val taskId = tasks.createTaskOrFail()
            addSubtask(taskId, "Подзадача")
            assertEquals(1L, countSubtasks())

            assertEquals(DeleteTaskResult.Success, tasks.removeTask(taskId))

            assertNull(tasks.observeTask(taskId).first())
            assertEquals(0L, countSubtasks())
        }

    @Test
    fun renameSubtaskChangesTitle() =
        runTest {
            val taskId = tasks.createTaskOrFail()
            val subtask = addSubtask(taskId, "Старое")

            tasks.renameSubtask(taskId, subtask.id, "Новое")
            awaitWrites()

            assertEquals(listOf(subtask.copy(title = "Новое")), subtasksOf(taskId))
        }

    @Test
    fun togglingSubtaskChangesCompletionAndPreservesParentStatus() =
        runTest {
            val taskId = tasks.createTaskOrFail()
            val subtask = addSubtask(taskId, "Подзадача")
            val parentStatus = assertNotNull(tasks.observeTask(taskId).first()).status

            tasks.toggleSubtaskCompletion(taskId, subtask.id)
            awaitWrites()

            val parent = assertNotNull(tasks.observeTask(taskId).first())
            assertTrue(parent.subtasks.single().isDone)
            assertEquals(parentStatus, parent.status)

            tasks.toggleSubtaskCompletion(taskId, subtask.id)
            awaitWrites()

            assertFalse(subtasksOf(taskId).single().isDone)
        }

    @Test
    fun twoQueuedTogglesRestoreOriginalCompletion() =
        runTest {
            val taskId = tasks.createTaskOrFail()
            val subtask = addSubtask(taskId, "Подзадача")

            tasks.toggleSubtaskCompletion(taskId, subtask.id)
            tasks.toggleSubtaskCompletion(taskId, subtask.id)
            awaitWrites()

            assertFalse(subtasksOf(taskId).single().isDone)
        }

    @Test
    fun removeSubtaskDeletesOnlyIt() =
        runTest {
            val taskId = tasks.createTaskOrFail()
            val removed = addSubtask(taskId, "Удалить")
            val kept = addSubtask(taskId, "Оставить")

            tasks.removeSubtask(taskId, removed.id)
            awaitWrites()

            assertEquals(listOf(kept), subtasksOf(taskId))
        }

    private suspend fun addSubtask(
        taskId: TaskId,
        title: String,
    ): Subtask {
        tasks.addSubtask(taskId, title)
        awaitWrites()
        return subtasksOf(taskId).single { it.title == title }
    }

    private suspend fun subtasksOf(taskId: TaskId): List<Subtask> =
        assertNotNull(tasks.observeTask(taskId).first()).subtasks

    private suspend fun countSubtasks(): Long =
        db.useReaderConnection { connection ->
            connection.usePrepared("SELECT COUNT(*) FROM subtask") { statement ->
                assertTrue(statement.step())
                statement.getLong(0)
            }
        }

    private suspend fun awaitWrites() {
        val job = appScope.coroutineContext.job
        job.children.toList().joinAll()
    }
}
