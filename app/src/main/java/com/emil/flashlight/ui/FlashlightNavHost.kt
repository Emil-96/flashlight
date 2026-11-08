package com.emil.flashlight.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.emil.flashlight.ui.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
object FlashlightDestination

@Serializable
object SettingsDestination

@Composable
fun FlashlightNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = FlashlightDestination,
        modifier = modifier,
        enterTransition = { forwardEnterTransition() },
        exitTransition = { forwardExitTransition() },
        popEnterTransition = { backEnterTransition() },
        popExitTransition = { backExitTransition() },
        predictivePopEnterTransition = { backEnterTransition() },
        predictivePopExitTransition = { backExitTransition() },
    ) {
        composable<FlashlightDestination> {
            FlashlightRoute(
                onSettingsClicked = { navController.navigate(SettingsDestination) },
            )
        }
        composable<SettingsDestination> {
            SettingsScreen(onBackClicked = { navController.popBackStack() })
        }
    }
}
