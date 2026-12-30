package com.nimain.antproject.tasks.navigation.task

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.nimain.antproject.tasks.navigation.summary.summaryGraph
import com.nimain.antproject.tasks.screen.inbox.InboxScreen
import com.nimain.antproject.tasks.screen.today.TodayScreen
import com.nimain.antproject.tasks.time.ProvideCurrentDate

fun NavGraphBuilder.tasksGraph(navController: NavController) {
    navigation<TasksGraph>(startDestination = Inbox) {
        composable<Inbox> {
            ProvideCurrentDate {
                InboxScreen(
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        composable<Today> {
            ProvideCurrentDate {
                TodayScreen(
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        summaryGraph(navController)
    }
}
