package com.faustino.ritmocontrol.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.faustino.ritmocontrol.R
import com.faustino.ritmocontrol.ui.activities.ActivitiesRoute
import com.faustino.ritmocontrol.ui.categories.CategoriesRoute
import com.faustino.ritmocontrol.ui.history.HistoryRoute
import com.faustino.ritmocontrol.ui.summary.SummaryRoute
import com.faustino.ritmocontrol.ui.timer.TimerRoute

object RitmoControlRoutes {
    const val TIMER = "timer"
    const val HISTORY = "history"
    const val SUMMARY = "summary"
    const val ACTIVITIES = "activities"
    const val CATEGORIES = "categories"
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = RitmoControlRoutes.TIMER,
        labelRes = R.string.nav_timer,
        icon = Icons.Filled.PlayArrow
    ),
    TopLevelDestination(
        route = RitmoControlRoutes.HISTORY,
        labelRes = R.string.nav_history,
        icon = Icons.Filled.DateRange
    ),
    TopLevelDestination(
        route = RitmoControlRoutes.SUMMARY,
        labelRes = R.string.nav_summary,
        icon = Icons.Filled.Info
    ),
    TopLevelDestination(
        route = RitmoControlRoutes.ACTIVITIES,
        labelRes = R.string.nav_activities,
        icon = Icons.AutoMirrored.Filled.List
    )
)

@Composable
fun RitmoControlNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: RitmoControlRoutes.TIMER

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentRoute != RitmoControlRoutes.CATEGORIES) {
                NavigationBar {
                    topLevelDestinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = null
                                )
                            },
                            label = { Text(stringResource(destination.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RitmoControlRoutes.TIMER,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(RitmoControlRoutes.TIMER) {
                TimerRoute()
            }
            composable(RitmoControlRoutes.HISTORY) {
                HistoryRoute()
            }
            composable(RitmoControlRoutes.SUMMARY) {
                SummaryRoute()
            }
            composable(RitmoControlRoutes.ACTIVITIES) {
                ActivitiesRoute(
                    onManageCategories = {
                        navController.navigate(RitmoControlRoutes.CATEGORIES)
                    }
                )
            }
            composable(RitmoControlRoutes.CATEGORIES) {
                CategoriesRoute(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
