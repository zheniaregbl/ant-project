package com.nimain.antproject.feature.tasks.projecttasks

import androidx.lifecycle.ViewModelStore
import com.nimain.antproject.core.domain.projects.model.Project
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskListItem
import com.nimain.antproject.core.domain.tasks.model.TaskListItemStatus
import com.nimain.antproject.core.domain.tasks.result.TasksResult
import com.nimain.antproject.feature.tasks.fake.repository.FakeProjectRepository
import com.nimain.antproject.feature.tasks.fake.repository.FakeTaskListRepository
import com.nimain.antproject.feature.tasks.fake.repository.FakeTaskRepository
import com.nimain.antproject.tasks.components.tasklist.TaskListAction
import com.nimain.antproject.tasks.components.tasklist.TaskListUiState
import com.nimain.antproject.tasks.screen.projecttasks.ProjectDeletionState
import com.nimain.antproject.tasks.screen.projecttasks.ProjectTasksAction
import com.nimain.antproject.tasks.screen.projecttasks.ProjectTasksViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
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
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectTasksViewModelTest {
    private val projectId = ProjectId("work")
    private val taskList = FakeTaskListRepository()
    private val tasks = FakeTaskRepository(taskList)
    private val projects = FakeProjectRepository()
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
    fun loadingUntilRepositoryEmitsThenShowsEmpty() =
        runTest {
            val viewModel = createViewModel()
            assertIs<TaskListUiState.Loading>(viewModel.uiState.value)

            taskList.emitProjectResult(projectId, TasksResult.Success(emptyList()))
            runCurrent()

            assertIs<TaskListUiState.Empty>(viewModel.uiState.value)
        }

    @Test
    fun showsOnlyTasksOfRequestedProject() =
        runTest {
            val task = task("work-task")
            taskList.emitProjectResult(ProjectId("other"), TasksResult.Success(listOf(task("other-task"))))
            taskList.emitProjectResult(projectId, TasksResult.Success(listOf(task)))
            val viewModel = createViewModel()

            assertEquals(TaskListUiState.Content(listOf(task)), viewModel.uiState.value)
        }

    @Test
    fun repositoryFailureGivesErrorState() =
        runTest {
            val viewModel = createViewModel()

            taskList.emitProjectResult(projectId, TasksResult.Failure)
            runCurrent()

            assertIs<TaskListUiState.Error>(viewModel.uiState.value)
        }

    @Test
    fun projectTitleUpdatesOnRenameAndClearsWhenProjectDisappears() =
        runTest {
            val timestamp = Instant.fromEpochMilliseconds(0)
            val project = Project(projectId, "Работа", timestamp, timestamp)
            projects.details.value = mapOf(projectId to project)
            val viewModel = createViewModel()
            assertEquals("Работа", viewModel.projectTitle.value)

            projects.details.value = mapOf(projectId to project.copy(title = "Офис"))
            runCurrent()
            assertEquals("Офис", viewModel.projectTitle.value)

            projects.details.value = emptyMap()
            runCurrent()
            assertNull(viewModel.projectTitle.value)
        }

    @Test
    fun checkedTaskStaysInPlaceAsDoneThenDisappears() =
        runTest {
            val first = task("first")
            val second = task("second")
            taskList.emitProjectResult(projectId, TasksResult.Success(listOf(first, second)))
            val viewModel = createViewModel()

            viewModel.onAction(ProjectTasksAction.TaskList(TaskListAction.TaskChecked(first.id)))
            runCurrent()

            assertEquals(listOf(first.id), tasks.completedIds)
            assertEquals(
                TaskListUiState.Content(listOf(first.copy(status = TaskListItemStatus.Done), second)),
                viewModel.uiState.value,
            )

            advanceTimeBy(1_000)
            runCurrent()

            assertEquals(TaskListUiState.Content(listOf(second)), viewModel.uiState.value)
        }

    @Test
    fun confirmedTaskDeleteRemovesTask() =
        runTest {
            val task = task("work-task")
            taskList.emitProjectResult(projectId, TasksResult.Success(listOf(task)))
            val viewModel = createViewModel()

            viewModel.onAction(ProjectTasksAction.TaskList(TaskListAction.DeleteTaskConfirmed(task.id)))
            runCurrent()

            assertEquals(listOf(task.id), tasks.removedIds)
            assertIs<TaskListUiState.Empty>(viewModel.uiState.value)
        }

    @Test
    fun projectDeletionWaitsForRepositoryAndIgnoresRepeatedConfirmation() =
        runTest {
            val writeFinished = CompletableDeferred<Unit>()
            projects.beforeRemove = { writeFinished.await() }
            val viewModel = createViewModel()
            assertEquals(ProjectDeletionState.Idle, viewModel.deletionState.value)

            viewModel.onAction(ProjectTasksAction.DeleteProjectConfirmed)
            viewModel.onAction(ProjectTasksAction.DeleteProjectConfirmed)
            runCurrent()

            assertEquals(ProjectDeletionState.Deleting, viewModel.deletionState.value)
            assertEquals(listOf(projectId), projects.removedIds)

            writeFinished.complete(Unit)
            runCurrent()

            assertEquals(ProjectDeletionState.Deleted, viewModel.deletionState.value)
        }

    @Test
    fun failedProjectDeletionCanBeRetried() =
        runTest {
            projects.beforeRemove = { error("Write failed") }
            val viewModel = createViewModel()

            viewModel.onAction(ProjectTasksAction.DeleteProjectConfirmed)
            runCurrent()
            assertEquals(ProjectDeletionState.Failed, viewModel.deletionState.value)

            projects.beforeRemove = {}
            viewModel.onAction(ProjectTasksAction.DeleteProjectConfirmed)
            runCurrent()

            assertEquals(ProjectDeletionState.Deleted, viewModel.deletionState.value)
            assertEquals(listOf(projectId, projectId), projects.removedIds)
        }

    private fun TestScope.createViewModel(): ProjectTasksViewModel {
        val viewModel = ProjectTasksViewModel(projectId, taskList, projects, tasks)
        viewModelStore.put("projectTasks", viewModel)
        backgroundScope.launch { viewModel.uiState.collect {} }
        backgroundScope.launch { viewModel.projectTitle.collect {} }
        runCurrent()
        return viewModel
    }

    private fun task(id: String) =
        TaskListItem(
            id = TaskId(id),
            title = id,
            projectName = "Работа",
            isRecurring = false,
            status = TaskListItemStatus.Active,
            priority = Priority.None,
            doneSubtasks = 0,
            totalSubtasks = 0,
            tags = emptyList(),
            dueDate = null,
            dueTime = null,
        )
}
