package com.nimain.antproject.core.database

import androidx.room.Room
import androidx.room.useReaderConnection
import com.nimain.antproject.core.database.entity.SubtaskEntity
import com.nimain.antproject.core.database.entity.TagEntity
import com.nimain.antproject.core.database.entity.TaskEntity
import com.nimain.antproject.core.database.ext.buildDatabase
import com.nimain.antproject.core.database.util.TaskStatusCode
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class DatabaseTest {
    private lateinit var appDb: AppDatabase

    @BeforeTest
    fun setup() {
        appDb =
            Room
                .inMemoryDatabaseBuilder<AppDatabase>()
                .buildDatabase()
    }

    @Test
    fun testCascadeSubtaskDelete() =
        runTest {
            val inputTask =
                TaskEntity(
                    id = Uuid.generateV7(),
                    title = "Task 1",
                    status = TaskStatusCode.ACTIVE,
                    priority = 1,
                    position = 1.0,
                    createdAt = Clock.System.now().toEpochMilliseconds(),
                    updatedAt = Clock.System.now().toEpochMilliseconds(),
                    isDirty = false,
                )
            val inputSubtask =
                SubtaskEntity(
                    id = Uuid.generateV7(),
                    taskId = inputTask.id,
                    title = "Subtask 1",
                    isDone = false,
                    position = 1.0,
                )

            appDb.taskDao().insert(inputTask)
            appDb.subtaskDao().insert(inputSubtask, now = inputTask.updatedAt)
            assertEquals(1L, countSubtasks())

            appDb.taskDao().deleteById(inputTask.id)

            assertEquals(0L, countSubtasks())
        }

    private suspend fun countSubtasks(): Long =
        appDb.useReaderConnection { connection ->
            connection.usePrepared("SELECT COUNT(*) FROM subtask") { statement ->
                check(statement.step())
                statement.getLong(0)
            }
        }

    @Test
    fun insertAndReadTagInFileDb() =
        runTest {
            val tempDir = Files.createTempDirectory("ant-db-test").toFile()
            val fileDb =
                createDatabaseBuilderAt(File(tempDir, Const.DATABASE_NAME)).buildDatabase()

            val inputTag =
                TagEntity(
                    id = Uuid.generateV7(),
                    title = "Tag 1",
                    normalizedTitle = "Tag 1".lowercase(),
                    createdAt = Clock.System.now().toEpochMilliseconds(),
                    updatedAt = Clock.System.now().toEpochMilliseconds(),
                    serverVersion = null,
                    isDirty = true,
                )

            try {
                fileDb.tagDao().insert(inputTag)
                val tags = fileDb.tagDao().getAll()
                assertEquals(1, tags.size)
                assertEquals(inputTag.id, tags[0].id)
            } finally {
                fileDb.close()
                tempDir.deleteRecursively()
            }
        }

    @AfterTest
    fun tearDown() {
        appDb.close()
    }
}
