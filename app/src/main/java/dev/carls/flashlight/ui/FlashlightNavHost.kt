package dev.carls.flashlight.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.carls.flashlight.ui.settings.SettingsRoute
import kotlinx.serialization.Serializable

@Serializable
object FlashlightDestination

@Serializable
object SettingsDestination

/**
 * Settings are out of reach on the lock screen, so whoever holds a locked phone can't change
 * them; a settings page left open is closed when the device locks.
 *
 * Draws the theme background behind the pages, as the window background is a slightly different
 * color and would otherwise show through halfway through the transitions' cross-fade.
 */
@Composable
fun FlashlightNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val isDeviceLocked = rememberIsDeviceLocked()

    LaunchedEffect(isDeviceLocked) {
        if (isDeviceLocked) navController.popBackStack(FlashlightDestination, inclusive = false)
    }

    NavHost(
        navController = navController,
        startDestination = FlashlightDestination,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        enterTransition = { forwardEnterTransition() },
        exitTransition = { forwardExitTransition() },
        popEnterTransition = { backEnterTransition() },
        popExitTransition = { backExitTransition() },
        predictivePopEnterTransition = { backEnterTransition() },
        predictivePopExitTransition = { backExitTransition() },
    ) {
        composable<FlashlightDestination> {
            FlashlightRoute(
                showsSettingsButton = !isDeviceLocked,
                onSettingsClicked = { navController.navigate(SettingsDestination) },
            )
        }
        composable<SettingsDestination> {
            SettingsRoute(onBackClicked = { navController.popBackStack() })
        }
    }
}
