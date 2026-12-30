package com.nimain.antproject.feature.tasks.detailsheet

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.ViewModelStore
import com.nimain.antproject.core.domain.tags.TagId
import com.nimain.antproject.core.domain.tags.TagItem
import com.nimain.antproject.core.domain.tags.TagRepository
import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.core.domain.tasks.model.TaskDetail
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskStatus
import com.nimain.antproject.core.domain.tasks.repository.TaskRepository
import com.nimain.antproject.feature.tasks.fake.repository.FakeProjectRepository
import com.nimain.antproject.feature.tasks.fake.repository.FakeTaskListRepository
import com.nimain.antproject.feature.tasks.fake.repository.FakeTaskRepository
import com.nimain.antproject.tasks.components.detailsheet.DetailUiState
import com.nimain.antproject.tasks.components.detailsheet.DetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    private val taskId = TaskId("task")
    private val task =
        TaskDetail(
            id = taskId,
            project = null,
            seriesId = null,
            title = "Исходное название",
            description = "Исходное описание",
            isArchived = false,
            status = TaskStatus.Active,
            priority = Priority.None,
            subtasks = emptyList(),
            tags = emptyList(),
            dueDate = null,
            dueTime = null,
            recurrence = null,
        )
    private val taskDetails = MutableStateFlow<TaskDetail?>(task)
    private var subscriptions = 0
    private val savedTitles = mutableListOf<String>()
    private val savedDescriptions = mutableListOf<String?>()
    private val repository =
        object : TaskRepository by FakeTaskRepository(FakeTaskListRepository()) {
            override fun observeTask(id: TaskId) =
                flow {
                    subscriptions++
                    emitAll(taskDetails)
                }

            override fun updateTitle(
                id: TaskId,
                title: String,
            ) {
                savedTitles += title
            }

            override fun updateDescription(
                id: TaskId,
                description: String?,
            ) {
                savedDescriptions += description
            }
        }
    private val tagRepository =
        object : TagRepository {
            override fun observeTags() = flowOf(emptyList<TagItem>())

            override suspend fun createTag(title: String): TagId = error("Unexpected tag creation")

            override suspend fun renameTag(
                id: TagId,
                title: String,
            ): Unit = error("Unexpected tag rename")

            override suspend fun removeTag(id: TagId): Unit = error("Unexpected tag removal")
        }
    private val store = ViewModelStore()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun editorUsesOneTaskSubscriptionAndSavesPendingTextOnClose() =
        runTest {
            val viewModel = DetailViewModel(repository, FakeProjectRepository(), tagRepository, taskId)
            store.put("detail", viewModel)
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()

            assertEquals(1, subscriptions)
            assertEquals(task, assertIs<DetailUiState.Content>(viewModel.uiState.value).taskDetail)
            assertEquals(task.title, viewModel.title.text.toString())
            assertEquals(task.description, viewModel.description.text.toString())

            viewModel.title.setTextAndPlaceCursorAtEnd("Новое название")
            viewModel.description.setTextAndPlaceCursorAtEnd("Новое описание")
            store.clear()

            assertEquals(listOf("Новое название"), savedTitles)
            assertEquals(listOf<String?>("Новое описание"), savedDescriptions)
        }
}
