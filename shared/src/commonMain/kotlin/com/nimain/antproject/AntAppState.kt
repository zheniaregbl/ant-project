package com.nimain.antproject

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.nimain.antproject.core.domain.settings.ThemeMode
import com.nimain.antproject.core.domain.settings.ThemeSettingsRepository
import com.nimain.antproject.core.navigation.NavActions
import com.nimain.antproject.navigation.TopLevelRoute
import com.nimain.antproject.tasks.components.quickadd.QuickAddMode
import com.nimain.antproject.tasks.navigation.summary.ProjectTasks
import com.nimain.antproject.tasks.navigation.task.TaskDetail
import com.nimain.antproject.tasks.navigation.task.Today
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Stable
class AntAppState(
    val navController: NavHostController,
    val topLevelRoutes: List<TopLevelRoute>,
    quickAddModeState: MutableState<QuickAddMode?>,
    themeModeState: State<ThemeMode?>,
    private val themeSettings: ThemeSettingsRepository,
    private val scope: CoroutineScope,
) {
    var quickAddMode by quickAddModeState
        private set

    val themeMode by themeModeState

    val currentDestination: NavDestination?
        @Composable get() = navController.currentBackStackEntryAsState().value?.destination

    val currentTopLevelRoute: TopLevelRoute?
        @Composable get() = findCurrentTab(navController.currentBackStack.collectAsState().value)

    val showBottomBar: Boolean
        @Composable get() {
            val destination = currentDestination ?: return false
            return hiddenBarRoutes.none { route ->
                destination.hierarchy.any { it.hasRoute(route) }
            }
        }

    private fun findCurrentTab(backStack: List<NavBackStackEntry>): TopLevelRoute? =
        backStack.asReversed().firstNotNullOfOrNull { e ->
            topLevelRoutes.firstOrNull { e.destination.hasRoute(it.route::class) }
        }

    fun navigateToTab(tab: TopLevelRoute) {
        val entry = navController.currentBackStackEntry ?: return
        val current = entry.destination
        when {
            current.hasRoute(tab.route::class) -> Unit

            findCurrentTab(navController.currentBackStack.value) == tab ->
                navController.popBackStack(tab.route, inclusive = false)

            else -> NavActions(navController, entry).toTab(tab.route)
        }
    }

    fun selectTheme(mode: ThemeMode) {
        scope.launch { themeSettings.setThemeMode(mode) }
    }

    fun openQuickAdd() {
        val entry = navController.currentBackStackEntry ?: return
        quickAddMode =
            when {
                entry.destination.hasRoute<Today>() -> QuickAddMode.Today
                entry.destination.hasRoute<ProjectTasks>() ->
                    QuickAddMode.Project(entry.toRoute<ProjectTasks>().projectId)
                else -> QuickAddMode.Inbox
            }
    }

    fun closeQuickAdd() {
        quickAddMode = null
    }
}

private val hiddenBarRoutes =
    listOf(
        TaskDetail::class,
    )

@Composable
fun rememberAntAppState(
    topLevelRoutes: List<TopLevelRoute>,
    navController: NavHostController = rememberNavController(),
): AntAppState {
    val themeSettings = koinInject<ThemeSettingsRepository>()
    val themeMode = themeSettings.themeMode.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    val quickAddMode = rememberSaveable(stateSaver = quickAddModeSaver) { mutableStateOf(null) }
    return remember(navController, topLevelRoutes, quickAddMode, themeMode, themeSettings, scope) {
        AntAppState(
            navController = navController,
            topLevelRoutes = topLevelRoutes,
            quickAddModeState = quickAddMode,
            themeModeState = themeMode,
            themeSettings = themeSettings,
            scope = scope,
        )
    }
}

private val quickAddModeSaver =
    Saver<QuickAddMode?, String>(
        save = { mode ->
            when (mode) {
                null -> "closed"
                QuickAddMode.Inbox -> "inbox"
                QuickAddMode.Today -> "today"
                is QuickAddMode.Project -> "project:${mode.projectId}"
            }
        },
        restore = { savedMode ->
            when {
                savedMode == "inbox" -> QuickAddMode.Inbox
                savedMode == "today" -> QuickAddMode.Today
                savedMode.startsWith("project:") ->
                    QuickAddMode.Project(savedMode.removePrefix("project:"))
                else -> null
            }
        },
    )
