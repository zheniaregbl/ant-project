package com.nimain.antproject.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

class NavActions(
    private val navController: NavController,
    private val entry: NavBackStackEntry,
) {
    private val canNavigate
        get() = entry.lifecycle.currentState == Lifecycle.State.RESUMED

    fun to(route: Any) {
        if (canNavigate) navController.navigate(route) { launchSingleTop = true }
    }

    fun toTab(route: Any) {
        if (!canNavigate) return
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            restoreState = true
            launchSingleTop = true
        }
    }

    fun back() {
        if (canNavigate) navController.navigateUp()
    }
}

@Composable
fun rememberNavActions(
    navController: NavController,
    entry: NavBackStackEntry,
): NavActions = remember(navController, entry) { NavActions(navController, entry) }
