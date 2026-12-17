package com.nimain.antproject.tasks.navigation.task

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.nimain.antproject.core.domain.tasks.model.TaskId
import com.nimain.antproject.core.navigation.rememberNavActions
import com.nimain.antproject.tasks.navigation.summary.summaryGraph
import com.nimain.antproject.tasks.screen.detail.DetailScreen
import com.nimain.antproject.tasks.screen.inbox.InboxScreen
import com.nimain.antproject.tasks.screen.today.TodayScreen
import com.nimain.antproject.tasks.time.ProvideCurrentDate

fun NavGraphBuilder.tasksGraph(navController: NavController) {
    navigation<TasksGraph>(startDestination = Inbox) {
        composable<Inbox> { entry ->
            val navActions = rememberNavActions(navController, entry)
            ProvideCurrentDate {
                InboxScreen(
                    modifier = Modifier.fillMaxSize(),
                    navigateToDetails = { navActions.to(TaskDetail(it.value)) },
                )
            }
        }

        composable<Today> { entry ->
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
