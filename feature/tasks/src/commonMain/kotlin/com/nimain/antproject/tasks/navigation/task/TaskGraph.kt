package com.nimain.antproject.tasks.navigation.task

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.navigation.rememberNavActions
import com.nimain.antproject.tasks.navigation.summary.Summary
import com.nimain.antproject.tasks.navigation.summary.summaryGraph
import com.nimain.antproject.tasks.screen.detail.DetailScreen
import com.nimain.antproject.tasks.screen.inbox.InboxScreen
import com.nimain.antproject.tasks.screen.today.TodayScreen
import com.nimain.antproject.tasks.time.ProvideCurrentDate

private const val TAB_FADE_DURATION_MS = 200

private fun NavBackStackEntry.isTabRoot(): Boolean =
    destination.hasRoute<Inbox>() ||
        destination.hasRoute<Today>() ||
        destination.hasRoute<Summary>()

internal val tabEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition? = {
    if (initialState.isTabRoot() && targetState.isTabRoot()) {
        fadeIn(tween(TAB_FADE_DURATION_MS))
    } else {
        null
    }
}

internal val tabExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition? = {
    if (initialState.isTabRoot() && targetState.isTabRoot()) {
        fadeOut(tween(TAB_FADE_DURATION_MS))
    } else {
        null
    }
}

fun NavGraphBuilder.tasksGraph(navController: NavController) {
    navigation<TasksGraph>(startDestination = Inbox) {
        composable<Inbox>(
            enterTransition = tabEnter,
            exitTransition = tabExit,
            popEnterTransition = tabEnter,
            popExitTransition = tabExit,
        ) { entry ->
            val navActions = rememberNavActions(navController, entry)
            ProvideCurrentDate {
                InboxScreen(
                    modifier = Modifier.fillMaxSize(),
                    navigateToDetails = { navActions.to(TaskDetail(it.value)) },
                )
            }
        }

        composable<Today>(
            enterTransition = tabEnter,
            exitTransition = tabExit,
            popEnterTransition = tabEnter,
            popExitTransition = tabExit,
        ) { entry ->
            val navActions = rememberNavActions(navController, entry)
            ProvideCurrentDate {
                TodayScreen(
                    modifier = Modifier.fillMaxSize(),
                    navigateToDetails = { navActions.to(TaskDetail(it.value)) },
                )
            }
        }

        summaryGraph(navController)

        composable<TaskDetail> { entry ->
            val navActions = rememberNavActions(navController, entry)
            val taskId = TaskId(entry.toRoute<TaskDetail>().taskId)
            DetailScreen(
                modifier = Modifier.fillMaxSize(),
                taskId = taskId,
                onBack = { navActions.back() },
            )
        }
    }
}
