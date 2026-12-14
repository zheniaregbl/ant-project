package com.nimain.antproject.tasks.navigation.summary

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.nimain.antproject.tasks.navigation.task.tabEnter
import com.nimain.antproject.tasks.navigation.task.tabExit
import com.nimain.antproject.tasks.screen.summary.SummaryScreen

fun NavGraphBuilder.summaryGraph(navController: NavController) {
    navigation<SummaryGraph>(startDestination = Summary) {
        composable<Summary>(
            enterTransition = tabEnter,
            exitTransition = tabExit,
            popEnterTransition = tabEnter,
            popExitTransition = tabExit,
        ) { entry ->
            println(navController.graph)
//            val navActions = rememberNavActions(navController, entry)
            SummaryScreen(
//                navigateToProject = { navActions.to(ProjectTasks(it.value)) },
            )
        }

        composable<ProjectTasks> { }
        composable<Tags> { }
    }
}
