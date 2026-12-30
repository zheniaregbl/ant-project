package com.nimain.antproject

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import ant_project.shared.generated.resources.Res
import ant_project.shared.generated.resources.inbox_svg
import ant_project.shared.generated.resources.scheduled_svg
import ant_project.shared.generated.resources.summary_svg
import com.nimain.antproject.core.designsystem.components.layout.LocalBottomBarPadding
import com.nimain.antproject.core.designsystem.components.navbar.AntNavBar
import com.nimain.antproject.core.designsystem.components.navbar.AntNavBarItem
import com.nimain.antproject.core.designsystem.theme.AntTheme
import com.nimain.antproject.core.designsystem.theme.LocalThemeController
import com.nimain.antproject.core.designsystem.theme.ThemeController
import com.nimain.antproject.core.domain.settings.ThemeMode
import com.nimain.antproject.navigation.TopLevelRoute
import com.nimain.antproject.tasks.components.addsheet.controller.LocalTaskAddSheetController
import com.nimain.antproject.tasks.components.addsheet.controller.TaskAddSheetController
import com.nimain.antproject.tasks.components.quickadd.QuickAddSheet
import com.nimain.antproject.tasks.navigation.summary.Summary
import com.nimain.antproject.tasks.navigation.summary.SummaryGraph
import com.nimain.antproject.tasks.navigation.task.Inbox
import com.nimain.antproject.tasks.navigation.task.TasksGraph
import com.nimain.antproject.tasks.navigation.task.Today
import com.nimain.antproject.tasks.navigation.task.tasksGraph
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.LocalProjectEditorController
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.ProjectEditorController
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.ProjectEditorMode
import com.nimain.antproject.tasks.screen.summary.components.projecteditor.ProjectEditorSheet
import org.jetbrains.compose.resources.painterResource

private const val NAVIGATION_FADE_DURATION_MS = 200

val topLevelRoutes =
    listOf(
        TopLevelRoute(Res.drawable.inbox_svg, "Входящие", Inbox),
        TopLevelRoute(Res.drawable.scheduled_svg, "Запланировано", Today),
        TopLevelRoute(Res.drawable.summary_svg, "Обзор", SummaryGraph),
    )

@Suppress("LongMethod")
@Composable
fun App(onDarkThemeChanged: (Boolean) -> Unit = {}) {
    val appState = rememberAntAppState(topLevelRoutes = topLevelRoutes)
    val projectEditorController = remember { ProjectEditorController() }
    val taskAddSheetController =
        remember {
            object : TaskAddSheetController {
                private var handler: (() -> Unit)? = null

                override fun open() {
                    handler?.invoke()
                }

                override fun register(onOpen: () -> Unit): TaskAddSheetController.Registration {
                    val registeredHandler: () -> Unit = { onOpen() }
                    handler = registeredHandler
                    return TaskAddSheetController.Registration {
                        if (handler === registeredHandler) {
                            handler = null
                        }
                    }
                }
            }
        }

    val currentTab = appState.currentTopLevelRoute

    val darkTheme =
        when (appState.themeMode) {
            null -> return
            ThemeMode.System -> isSystemInDarkTheme()
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
        }
    val currentDarkTheme by rememberUpdatedState(darkTheme)
    val themeController =
        remember(appState) {
            object : ThemeController {
                override fun toggleTheme() {
                    appState.selectTheme(
                        if (currentDarkTheme) {
                            ThemeMode.Light
                        } else {
                            ThemeMode.Dark
                        },
                    )
                }
            }
        }

    val notifyThemeChanged by rememberUpdatedState(onDarkThemeChanged)
    LaunchedEffect(darkTheme) {
        notifyThemeChanged(darkTheme)
    }

    AntTheme(darkTheme = darkTheme) {
        Scaffold(
            bottomBar = {
                if (appState.showBottomBar) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(bottom = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AntNavBar(
                            onFabClick = {
                                val destination = appState.navController.currentBackStackEntry?.destination

                                if (destination?.hasRoute<Summary>() == true) {
                                    projectEditorController.open(ProjectEditorMode.Create)
                                } else {
                                    taskAddSheetController.open()
                                }
                            },
                            tabs = {
                                topLevelRoutes.forEach { tab ->
                                    AntNavBarItem(
                                        icon = painterResource(tab.icon),
                                        label = tab.label,
                                        selected = tab == currentTab,
                                        onClick = { appState.navigateToTab(tab) },
                                    )
                                }
                            },
                        )
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            CompositionLocalProvider(
                LocalBottomBarPadding provides innerPadding.calculateBottomPadding(),
                LocalThemeController provides themeController,
                LocalProjectEditorController provides projectEditorController,
                LocalTaskAddSheetController provides taskAddSheetController,
            ) {
                NavHost(
                    navController = appState.navController,
                    startDestination = TasksGraph,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = { fadeIn(tween(NAVIGATION_FADE_DURATION_MS)) },
                    exitTransition = { fadeOut(tween(NAVIGATION_FADE_DURATION_MS)) },
                    predictivePopEnterTransition = { _ -> fadeIn(tween(NAVIGATION_FADE_DURATION_MS)) },
                    predictivePopExitTransition = { _ -> fadeOut(tween(NAVIGATION_FADE_DURATION_MS)) },
                    sizeTransform = null,
                ) { tasksGraph(appState.navController) }
            }
        }

        projectEditorController.mode?.let { mode ->
            ProjectEditorSheet(
                mode = mode,
                onDismiss = projectEditorController::close,
                onComplete = {},
            )
        }

        appState.quickAddMode?.let { mode ->
            QuickAddSheet(
                mode = mode,
                onDismiss = appState::closeQuickAdd,
                onComplete = { appState.closeQuickAdd() },
            )
        }
    }
}
