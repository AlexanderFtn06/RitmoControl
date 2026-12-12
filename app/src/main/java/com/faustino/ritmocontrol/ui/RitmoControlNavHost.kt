package com.faustino.ritmocontrol.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.faustino.ritmocontrol.ui.activities.ActivitiesRoute

object RitmoControlRoutes {
    const val ACTIVITIES = "activities"
}

@Composable
fun RitmoControlNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = RitmoControlRoutes.ACTIVITIES,
        modifier = modifier
    ) {
        composable(RitmoControlRoutes.ACTIVITIES) {
            ActivitiesRoute()
        }
    }
}
