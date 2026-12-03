package com.nimain.antproject.core.data

import com.nimain.antproject.core.data.repository.DefaultTaskListRepository
import com.nimain.antproject.core.data.repository.DefaultTaskRepository
import com.nimain.antproject.core.database.AppDatabase
import com.nimain.antproject.core.domain.tasks.model.TaskDraft
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class DefaultTaskListRepositoryTest {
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
    fun taskWithProjectNotVisibleInInbox() =
        runTest {
            val projectId = db.insertProject()

            tasks.createTaskOrFail(TaskDraft(title = "Задача"), projectId = projectId)

            assertTrue(lists.inboxTasks().isEmpty())
        }

    @Test
    fun inboxShowsNewestTasksFirst() =
        runTest {
            val first = tasks.createTaskOrFail(TaskDraft(title = "Задача 1"), projectId = null)
            clock.current += 1.seconds
            val second = tasks.createTaskOrFail(TaskDraft(title = "Задача 2"), projectId = null)

            assertEquals(
                listOf(second, first),
                lists
                    .inboxTasks()
                    .map { it.id },
            )
        }
}
