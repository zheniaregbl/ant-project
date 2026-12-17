package com.nimain.antproject.feature.tasks.summary

import androidx.lifecycle.ViewModelStore
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.domain.projects.model.ProjectListItem
import com.nimain.antproject.core.domain.tags.TagId
import com.nimain.antproject.core.domain.tags.TagItem
import com.nimain.antproject.core.domain.tags.TagRepository
import com.nimain.antproject.feature.tasks.fake.repository.FakeProjectRepository
import com.nimain.antproject.tasks.screen.summary.SummaryUiState
import com.nimain.antproject.tasks.screen.summary.SummaryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SummaryViewModelTest {
    private val projectRepository = FakeProjectRepository()
    private val tags = MutableStateFlow<List<TagItem>>(emptyList())
    private val tagRepository =
        object : TagRepository {
            override fun observeTags() = tags

            override suspend fun createTag(title: String): TagId = error("Unexpected tag creation")

            override suspend fun renameTag(
                id: TagId,
                title: String,
            ): Unit = error("Unexpected tag rename")

            override suspend fun removeTag(id: TagId): Unit = error("Unexpected tag removal")
        }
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
    fun emptyRepositoriesGiveEmptySummary() =
        runTest {
            val viewModel = createViewModel()

            assertEquals(SummaryUiState(), viewModel.uiState.value)
        }

    @Test
    fun projectAndTagUpdatesReachUiState() =
        runTest {
            val viewModel = createViewModel()
            val project = ProjectListItem(ProjectId("work"), "Работа", activeTaskCount = 2)

            projectRepository.projects.value = listOf(project)
            runCurrent()
            assertEquals(SummaryUiState(projects = listOf(project)), viewModel.uiState.value)

            tags.value = listOf(TagItem(TagId("urgent"), "Срочно"), TagItem(TagId("home"), "Дом"))
            runCurrent()
            assertEquals(SummaryUiState(projects = listOf(project), tagCount = 2), viewModel.uiState.value)
        }

    @Test
    fun confirmedDeleteRemovesOnlySelectedProject() =
        runTest {
            val work = ProjectListItem(ProjectId("work"), "Работа", activeTaskCount = 2)
            val home = ProjectListItem(ProjectId("home"), "Дом", activeTaskCount = 1)
            projectRepository.projects.value = listOf(work, home)
            val viewModel = createViewModel()

            viewModel.onDeleteProjectConfirmed(work.id)
            runCurrent()

            assertEquals(listOf(work.id), projectRepository.removedIds)
            assertEquals(listOf(home), viewModel.uiState.value.projects)
        }

    private fun TestScope.createViewModel(): SummaryViewModel {
        val viewModel = SummaryViewModel(projectRepository, tagRepository)
        viewModelStore.put("summary", viewModel)
        backgroundScope.launch { viewModel.uiState.collect {} }
        runCurrent()
        return viewModel
    }
}
