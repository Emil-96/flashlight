package dev.carls.flashlight.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

private const val offsetFraction = 5

fun forwardEnterTransition(): EnterTransition {
    return slideInHorizontally(
        initialOffsetX = { it / offsetFraction }
    ) + fadeInTransition()
}

fun forwardExitTransition(): ExitTransition {
    return slideOutHorizontally(
        targetOffsetX = { -it / offsetFraction }
    ) + fadeOutTransition()
}

fun backEnterTransition(): EnterTransition {
    return slideInHorizontally(
        initialOffsetX = { -it / offsetFraction }
    ) + fadeInTransition()
}

fun backExitTransition(): ExitTransition {
    return slideOutHorizontally(
        targetOffsetX = { it / offsetFraction }
    ) + fadeOutTransition()
}

fun fadeOutTransition(): ExitTransition {
    return fadeOut(
        animationSpec = keyframes {
            1f at 0
            0f atFraction .5f
            0f atFraction 1f
        }
    )
}

fun fadeInTransition(): EnterTransition {
    return fadeIn(
        animationSpec = keyframes {
            0f at 0
            0f atFraction .5f
            1f atFraction 1f
        }
    )
}