package com.nimain.antproject.tasks.navigation.summary

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.nimain.antproject.core.domain.projects.model.ProjectId
import com.nimain.antproject.core.navigation.rememberNavActions
import com.nimain.antproject.tasks.navigation.task.TaskDetail
import com.nimain.antproject.tasks.navigation.task.tabEnter
import com.nimain.antproject.tasks.navigation.task.tabExit
import com.nimain.antproject.tasks.screen.projecttasks.ProjectTasksScreen
import com.nimain.antproject.tasks.screen.summary.SummaryScreen
import com.nimain.antproject.tasks.time.ProvideCurrentDate

fun NavGraphBuilder.summaryGraph(navController: NavController) {
    navigation<SummaryGraph>(startDestination = Summary) {
        composable<Summary>(
            enterTransition = tabEnter,
            exitTransition = tabExit,
            popEnterTransition = tabEnter,
            popExitTransition = tabExit,
        ) { entry ->
            val navActions = rememberNavActions(navController, entry)
            SummaryScreen(
                modifier = Modifier.fillMaxSize(),
                navigateToProject = { navActions.to(ProjectTasks(it.value)) },
                navigateToTags = { },
            )
        }

        composable<ProjectTasks> { entry ->
            val navActions = rememberNavActions(navController, entry)
            val projectId = ProjectId(entry.toRoute<ProjectTasks>().projectId)
            ProvideCurrentDate {
                ProjectTasksScreen(
                    modifier = Modifier.fillMaxSize(),
                    projectId = projectId,
                    navigateToDetails = { navActions.to(TaskDetail(it.value)) },
                    onBack = { navActions.back() },
                )
            }
        }
        composable<Tags> { }
    }
}
