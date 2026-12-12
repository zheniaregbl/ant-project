package com.nimain.antproject.feature.tasks.today

import androidx.lifecycle.ViewModelStore
import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskListItem
import com.nimain.antproject.core.domain.tasks.model.TaskListItemStatus
import com.nimain.antproject.core.domain.tasks.result.TasksResult
import com.nimain.antproject.feature.tasks.fake.repository.FakeTaskListRepository
import com.nimain.antproject.feature.tasks.fake.repository.FakeTaskRepository
import com.nimain.antproject.feature.tasks.fake.time.FakeCurrentDateProvider
import com.nimain.antproject.tasks.components.tasklist.TaskListUiState
import com.nimain.antproject.tasks.screen.today.TodayViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {
    private val firstDay = LocalDate(2026, 12, 9)
    private val secondDay = LocalDate(2026, 12, 10)
    private val dates = FakeCurrentDateProvider(firstDay)
    private val taskList = FakeTaskListRepository()
    private val viewModelStore = ViewModelStore()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        viewModelStore.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun changingDateSwitchesTasksAndIgnoresUpdatesFromPreviousDay() =
        runTest {
            val firstTask = task("first", firstDay)
            val secondTask = task("second", secondDay)
            taskList.emitTodayResult(firstDay, TasksResult.Success(listOf(firstTask)))
            taskList.emitTodayResult(secondDay, TasksResult.Success(listOf(secondTask)))
            val viewModel = createViewModel()

            assertEquals(TaskListUiState.Content(listOf(firstTask)), viewModel.uiState.value)

            dates.setDate(secondDay)
            runCurrent()
            assertEquals(TaskListUiState.Content(listOf(secondTask)), viewModel.uiState.value)

            taskList.emitTodayResult(firstDay, TasksResult.Success(emptyList()))
            runCurrent()
            assertEquals(TaskListUiState.Content(listOf(secondTask)), viewModel.uiState.value)

            val newTask = task("new", secondDay)
            taskList.emitTodayResult(secondDay, TasksResult.Success(listOf(secondTask, newTask)))
            runCurrent()
            assertEquals(TaskListUiState.Content(listOf(secondTask, newTask)), viewModel.uiState.value)
        }

    @Test
    fun emptyResultChangesLoadingToEmpty() =
        runTest {
            val viewModel = createViewModel()
            assertIs<TaskListUiState.Loading>(viewModel.uiState.value)

            taskList.emitTodayResult(firstDay, TasksResult.Success(emptyList()))
            runCurrent()

            assertIs<TaskListUiState.Empty>(viewModel.uiState.value)
        }

    @Test
    fun changingDateCanRecoverFromPreviousDayFailure() =
        runTest {
            taskList.emitTodayResult(firstDay, TasksResult.Failure)
            val viewModel = createViewModel()
            assertIs<TaskListUiState.Error>(viewModel.uiState.value)

            val secondTask = task("second", secondDay)
            taskList.emitTodayResult(secondDay, TasksResult.Success(listOf(secondTask)))
            dates.setDate(secondDay)
            runCurrent()

            assertEquals(TaskListUiState.Content(listOf(secondTask)), viewModel.uiState.value)
        }

    private fun TestScope.createViewModel(): TodayViewModel {
        val viewModel = TodayViewModel(taskList, dates, FakeTaskRepository(taskList))
        viewModelStore.put("today", viewModel)
        backgroundScope.launch { viewModel.uiState.collect {} }
        runCurrent()
        return viewModel
    }

    private fun task(
        id: String,
        date: LocalDate,
    ) = TaskListItem(
        id = TaskId(id),
        title = id,
        projectName = null,
        isRecurring = false,
        status = TaskListItemStatus.Active,
        priority = Priority.None,
        doneSubtasks = 0,
        totalSubtasks = 0,
        tags = emptyList(),
        dueDate = date,
        dueTime = null,
    )
}
