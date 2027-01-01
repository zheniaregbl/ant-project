package com.nimain.antproject.tasks.components.tasklist

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import ant_project.feature.tasks.generated.resources.Res
import ant_project.feature.tasks.generated.resources.moon_svg
import ant_project.feature.tasks.generated.resources.sun_svg
import com.nimain.antproject.core.designsystem.components.AntCaption
import com.nimain.antproject.core.designsystem.components.iconbutton.AntIconButton
import com.nimain.antproject.core.designsystem.components.layout.LocalBottomBarPadding
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyIllustration
import com.nimain.antproject.core.designsystem.components.layout.empty.EmptyStateLayout
import com.nimain.antproject.core.designsystem.components.layout.loading.LoadingStateLayout
import com.nimain.antproject.core.designsystem.components.taskrow.TaskRow
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.designsystem.theme.LocalIsDarkTheme
import com.nimain.antproject.core.designsystem.theme.LocalThemeController
import com.nimain.antproject.core.designsystem.theme.ThemeController
import com.nimain.antproject.core.domain.tasks.model.Priority
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.domain.tasks.model.TaskListItem
import com.nimain.antproject.core.domain.tasks.model.TaskListItemStatus
import com.nimain.antproject.tasks.components.ActionsSheet
import com.nimain.antproject.tasks.components.addsheet.TaskAddDefaults
import com.nimain.antproject.tasks.components.addsheet.TaskAddSheet
import com.nimain.antproject.tasks.components.addsheet.controller.LocalTaskAddSheetController
import com.nimain.antproject.tasks.components.detailsheet.TaskDetailSheet
import com.nimain.antproject.tasks.components.taskActions
import com.nimain.antproject.tasks.mapper.toRowModel
import com.nimain.antproject.tasks.time.LocalCurrentDate
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource

private const val ITEM_FADE_IN_DELAY_MILLIS = 200
private const val ITEM_FADE_IN_DURATION_MILLIS = 250
private const val ITEM_FADE_OUT_DURATION_MILLIS = 150
private val TopListTaskPadding = 14.dp
private val BottomListTaskPadding = 30.dp

@Suppress("LongMethod")
@Composable
internal fun TaskListContent(
    state: TaskListUiState,
    emptyIllustration: EmptyIllustration,
    emptyText: String,
    header: @Composable () -> Unit,
    onAction: (TaskListAction) -> Unit,
    modifier: Modifier = Modifier,
    taskAddDefaults: TaskAddDefaults = TaskAddDefaults(),
) {
    var selectedTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var menuTaskId by rememberSaveable { mutableStateOf<TaskId?>(null) }
    var showAddSheet by rememberSaveable { mutableStateOf(false) }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = innerPadding.calculateTopPadding())
                        .padding(horizontal = AntTheme.spacing.screenHorizontal),
                content = { header() },
            )
            TasksListSection(
                modifier = Modifier.fillMaxSize(),
                state = state,
                emptyIllustration = emptyIllustration,
                emptyText = emptyText,
                onLongClickTask = { menuTaskId = it },
                onComplete = { onAction(TaskListAction.TaskChecked(it)) },
                onTaskClick = { selectedTaskId = it.value },
            )
        }
    }

    selectedTaskId?.let { id ->
        key(id) {
            TaskDetailSheet(
                taskId = TaskId(id),
                onDismiss = { selectedTaskId = null },
            )
        }
    }

    val tasks = (state as? TaskListUiState.Content)?.tasks.orEmpty()
    val menuTask = tasks.find { it.id == menuTaskId }

    if (menuTask != null) {
        ActionsSheet(
            title = menuTask.title,
            actions =
                taskActions(menuTask.title) {
                    onAction(TaskListAction.DeleteTaskConfirmed(menuTask.id))
                },
            onDismiss = { menuTaskId = null },
        )
    }

    if (showAddSheet) {
        TaskAddSheet(
            defaults = taskAddDefaults,
            onDismiss = { showAddSheet = false },
        )
    }

    val addSheetController = LocalTaskAddSheetController.current

    val onOpen: () -> Unit = { showAddSheet = true }
    val currentOnOpen by rememberUpdatedState(onOpen)

    LifecycleResumeEffect(addSheetController) {
        val registration = addSheetController.register { currentOnOpen() }
        onPauseOrDispose {
            registration.dispose()
        }
    }
}

@Composable
internal fun DefaultHeaderSection(
    state: TaskListUiState,
    title: String,
    modifier: Modifier = Modifier,
) {
    val themeController = LocalThemeController.current
    val isDarkTheme = LocalIsDarkTheme.current
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val countText =
                when (state) {
                    is TaskListUiState.Content -> "${state.tasks.size} задач"
                    TaskListUiState.Empty -> "Нет задач"
                    TaskListUiState.Loading, TaskListUiState.Error -> null
                }
            if (countText != null) AntCaption(text = countText) else Spacer(Modifier)
            AntIconButton(
                icon =
                    painterResource(
                        if (isDarkTheme) Res.drawable.sun_svg else Res.drawable.moon_svg,
                    ),
                contentDescription = "Переключить тему",
                onClick = themeController::toggleTheme,
            )
        }
        Text(
            modifier = Modifier.padding(top = 14.dp),
            text = title,
            style = MaterialTheme.typography.displayMedium,
        )
    }
}

@Composable
private fun TasksListSection(
    state: TaskListUiState,
    emptyIllustration: EmptyIllustration,
    emptyText: String,
    onLongClickTask: (TaskId) -> Unit,
    onComplete: (TaskId) -> Unit,
    onTaskClick: (TaskId) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        modifier = modifier,
        targetState = state,
        contentKey = { it::class },
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(120)) using null
        },
    ) { contentState ->
        when (contentState) {
            is TaskListUiState.Content -> {
                TaskList(
                    modifier = Modifier.fillMaxSize(),
                    state = contentState,
                    onLongClickTask = onLongClickTask,
                    onComplete = onComplete,
                    onTaskClick = onTaskClick,
                )
            }
            TaskListUiState.Empty -> {
                EmptyStateLayout(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(bottom = LocalBottomBarPadding.current),
                    illustration = emptyIllustration,
                    text = emptyText,
                )
            }
            TaskListUiState.Error -> {
                EmptyStateLayout(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(bottom = LocalBottomBarPadding.current),
                    illustration = EmptyIllustration.Inbox,
                    text = "Не удалось загрузить задачи",
                )
            }
            TaskListUiState.Loading -> {
                LoadingStateLayout(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun TaskList(
    state: TaskListUiState.Content,
    onLongClickTask: (TaskId) -> Unit,
    onComplete: (TaskId) -> Unit,
    onTaskClick: (TaskId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding =
            PaddingValues(
                top = TopListTaskPadding,
                bottom = BottomListTaskPadding + LocalBottomBarPadding.current,
            ),
    ) {
        items(
            items = state.tasks,
            key = { item -> item.id.value },
        ) { item ->
            TaskRow(
                modifier =
                    Modifier
                        .animateItem(
                            fadeInSpec =
                                tween(
                                    durationMillis = ITEM_FADE_IN_DURATION_MILLIS,
                                    delayMillis = ITEM_FADE_IN_DELAY_MILLIS,
                                ),
                            placementSpec =
                                spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                    visibilityThreshold = IntOffset.VisibilityThreshold,
                                ),
                            fadeOutSpec = tween(durationMillis = ITEM_FADE_OUT_DURATION_MILLIS),
                        ),
                model = item.toRowModel(today = LocalCurrentDate.current),
                onClick = { onTaskClick(item.id) },
                onLongClick = { onLongClickTask(item.id) },
                onCheckedChange = { onComplete(item.id) },
            )
        }
    }
}

private object PreviewThemeController : ThemeController {
    override fun toggleTheme() = Unit
}

@Composable
private fun TaskListContentCatalog() {
    val state =
        TaskListUiState.Content(
            listOf(
                TaskListItem(
                    id = TaskId("task-1"),
                    title = "Задача 1",
                    projectName = null,
                    isRecurring = false,
                    status = TaskListItemStatus.Active,
                    priority = Priority.None,
                    doneSubtasks = 0,
                    totalSubtasks = 0,
                    tags = emptyList(),
                    dueDate = null,
                    dueTime = null,
                ),
            ),
        )

    CompositionLocalProvider(
        LocalCurrentDate provides LocalDate(2026, 12, 7),
        LocalThemeController provides PreviewThemeController,
    ) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background) {
            TaskListContent(
                state = state,
                emptyIllustration = EmptyIllustration.Inbox,
                emptyText = "Входящие разобраны",
                header = {
                    DefaultHeaderSection(
                        state = state,
                        title = "Входящие",
                    )
                },
                onAction = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview
@Composable
private fun TaskListContentLightPreview() {
    AntTheme(darkTheme = false) { TaskListContentCatalog() }
}

@Preview
@Composable
private fun TaskListContentDarkPreview() {
    AntTheme(darkTheme = true) { TaskListContentCatalog() }
}
