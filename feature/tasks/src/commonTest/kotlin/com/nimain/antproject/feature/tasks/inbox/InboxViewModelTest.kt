package com.nimain.antproject.feature.tasks.inbox

import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskListItem
import com.nimain.antproject.core.domain.tasks.model.TaskListItemStatus
import com.nimain.antproject.feature.tasks.fake.repository.FakeTaskListRepository
import com.nimain.antproject.feature.tasks.fake.repository.FakeTaskRepository
import com.nimain.antproject.tasks.components.tasklist.TaskListAction
import com.nimain.antproject.tasks.components.tasklist.TaskListUiState
import com.nimain.antproject.tasks.screen.inbox.InboxViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class InboxViewModelTest {
    private val taskList = FakeTaskListRepository()
    private val tasks = FakeTaskRepository(taskList)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.createViewModel(): InboxViewModel {
        val viewModel = InboxViewModel(taskList, tasks)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        return viewModel
    }

    private fun InboxViewModel.content(): List<TaskListItem> = assertIs<TaskListUiState.Content>(uiState.value).tasks

    private fun TestScope.waitForCompletedTaskRemoval() {
        advanceTimeBy(1_000.milliseconds)
        runCurrent()
    }

    @Test
    fun loadingUntilRepositoryEmits() =
        runTest {
            val viewModel = createViewModel()

            assertIs<TaskListUiState.Loading>(viewModel.uiState.value)
        }

    @Test
    fun emptyInboxGivesEmptyState() =
        runTest {
            val viewModel = createViewModel()

            taskList.emitInbox(emptyList())

            assertIs<TaskListUiState.Empty>(viewModel.uiState.value)
        }

    @Test
    fun inboxTasksReachUiState() =
        runTest {
            val viewModel = createViewModel()

            taskList.emitInbox(listOf(listItem("Купить молоко")))

            assertEquals(listOf("Купить молоко"), viewModel.content().map { it.title })
        }

    @Test
    fun failureGivesErrorState() =
        runTest {
            val viewModel = createViewModel()

            taskList.emitInboxFailure()

            assertIs<TaskListUiState.Error>(viewModel.uiState.value)
        }

    @Test
    fun checkedTaskIsCompletedInRepository() =
        runTest {
            val task = listItem("A")
            val viewModel = createViewModel()
            taskList.emitInbox(listOf(task))

            viewModel.onAction(TaskListAction.TaskChecked(task.id))

            assertEquals(listOf(task.id), tasks.completedIds)
            assertEquals(TaskListItemStatus.Done, taskList.findTask(task.id)?.status)
        }

    @Test
    fun checkedTaskStaysInPlaceAsDoneThenDisappears() =
        runTest {
            val a = listItem("A")
            val b = listItem("B")
            val c = listItem("C")
            val viewModel = createViewModel()
            taskList.emitInbox(listOf(a, b, c))

            viewModel.onAction(TaskListAction.TaskChecked(b.id))

            val during = viewModel.content()
            assertEquals(listOf(a.id, b.id, c.id), during.map { it.id })
            assertEquals(TaskListItemStatus.Done, during[1].status)

            waitForCompletedTaskRemoval()

            assertEquals(listOf(a.id, c.id), viewModel.content().map { it.id })
        }

    @Test
    fun lastCheckedTaskKeepsContentUntilDelayEnds() =
        runTest {
            val task = listItem("A")
            val viewModel = createViewModel()
            taskList.emitInbox(listOf(task))

            viewModel.onAction(TaskListAction.TaskChecked(task.id))

            assertEquals(listOf(task.id), viewModel.content().map { it.id })

            waitForCompletedTaskRemoval()

            assertIs<TaskListUiState.Empty>(viewModel.uiState.value)
        }

    @Test
    fun repeatedCheckCompletesTaskOnce() =
        runTest {
            val task = listItem("A")
            val viewModel = createViewModel()
            taskList.emitInbox(listOf(task))

            viewModel.onAction(TaskListAction.TaskChecked(task.id))
            viewModel.onAction(TaskListAction.TaskChecked(task.id))

            assertEquals(listOf(task.id), tasks.completedIds)
        }

    @Test
    fun checkingUnknownTaskDoesNothing() =
        runTest {
            val viewModel = createViewModel()
            taskList.emitInbox(listOf(listItem("A")))

            viewModel.onAction(TaskListAction.TaskChecked(TaskId("unknown")))

            assertTrue(tasks.completedIds.isEmpty())
        }

    @Test
    fun confirmedDeleteRemovesTask() =
        runTest {
            val task = listItem("A")
            val viewModel = createViewModel()
            taskList.emitInbox(listOf(task))

            viewModel.onAction(TaskListAction.DeleteTaskConfirmed(task.id))
            runCurrent()

            assertEquals(listOf(task.id), tasks.removedIds)
            assertNull(taskList.findTask(task.id))
            assertIs<TaskListUiState.Empty>(viewModel.uiState.value)
        }
}

@OptIn(ExperimentalUuidApi::class)
private fun listItem(
    title: String,
    id: TaskId = TaskId(Uuid.generateV7().toString()),
) = TaskListItem(
    id = id,
    title = title,
    projectName = null,
    isRecurring = false,
    status = TaskListItemStatus.Active,
    priority = Priority.None,
    doneSubtasks = 0,
    totalSubtasks = 0,
    tags = emptyList(),
    dueDate = null,
    dueTime = null,
)
