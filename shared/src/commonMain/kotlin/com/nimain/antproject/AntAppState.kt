package com.nimain.antproject

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nimain.antproject.core.domain.settings.ThemeMode
import com.nimain.antproject.core.domain.settings.ThemeSettingsRepository
import com.nimain.antproject.core.navigation.NavActions
import com.nimain.antproject.navigation.TopLevelRoute
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import kotlin.reflect.KClass

@Stable
class AntAppState(
    val navController: NavHostController,
    val topLevelRoutes: List<TopLevelRoute>,
    themeModeState: State<ThemeMode?>,
    private val themeSettings: ThemeSettingsRepository,
    private val scope: CoroutineScope,
) {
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
        if (findCurrentTab(navController.currentBackStack.value) == tab) return

        NavActions(navController, entry).toTab(tab.route)
    }

    fun selectTheme(mode: ThemeMode) {
        scope.launch { themeSettings.setThemeMode(mode) }
    }
}

private val hiddenBarRoutes = emptyList<KClass<*>>()

@Composable
fun rememberAntAppState(
    topLevelRoutes: List<TopLevelRoute>,
    navController: NavHostController = rememberNavController(),
): AntAppState {
    val themeSettings = koinInject<ThemeSettingsRepository>()
    val themeMode = themeSettings.themeMode.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    return remember(navController, topLevelRoutes, themeMode, themeSettings, scope) {
        AntAppState(
            navController = navController,
            topLevelRoutes = topLevelRoutes,
            themeModeState = themeMode,
            themeSettings = themeSettings,
            scope = scope,
        )
    }
}
