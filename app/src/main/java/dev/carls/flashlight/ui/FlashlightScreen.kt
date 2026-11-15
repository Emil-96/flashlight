package dev.carls.flashlight.ui

import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalSlider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.carls.flashlight.R
import java.text.NumberFormat
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val horizontalScreenPadding = 24.dp
private val brightnessSliderWidth = 96.dp

/** Connects [FlashlightScreen] to the [FlashlightViewModel]. */
@Composable
fun FlashlightRoute(
    showsSettingsButton: Boolean,
    onSettingsClicked: () -> Unit,
    viewModel: FlashlightViewModel = viewModel(factory = FlashlightViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(viewModel) {
        viewModel.onScreenResumed()
        onPauseOrDispose {}
    }

    FlashlightScreen(
        uiState = uiState,
        showsSettingsButton = showsSettingsButton,
        onTorchToggled = viewModel::onTorchToggled,
        onBrightnessChanged = viewModel::onBrightnessChanged,
        onSettingsCardDismissed = viewModel::onSettingsCardDismissed,
        onSettingsClicked = onSettingsClicked,
    )
}

@Composable
fun FlashlightScreen(
    uiState: FlashlightUiState,
    showsSettingsButton: Boolean,
    onTorchToggled: (isOn: Boolean) -> Unit,
    onBrightnessChanged: (brightnessLevel: Int, levelBeforeSliding: Int?) -> Unit,
    onSettingsCardDismissed: () -> Unit,
    onSettingsClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var topBarHeight by remember { mutableIntStateOf(0) }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { topBarHeight = it.height },
                contentAlignment = Alignment.TopEnd,
            ) {
                if (showsSettingsButton) {
                    SettingsButton(onClick = onSettingsClicked, modifier = Modifier.padding(4.dp))
                }
            }

            // Centred in the space the card leaves, so it glides to the middle as the card collapses
            TorchControls(
                uiState = uiState,
                onTorchToggled = onTorchToggled,
                onBrightnessChanged = onBrightnessChanged,
                modifier = Modifier.weight(1f).padding(horizontal = horizontalScreenPadding),
            )

            // Without the card, balances the settings button bar, and the status bar against the navigation
            // bar, so the controls are centred on the screen
            val density = LocalDensity.current
            val systemBarsDifference = WindowInsets.safeDrawing.getTop(density) - WindowInsets.safeDrawing.getBottom(density)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = with(density) { (topBarHeight + systemBarsDifference).coerceAtLeast(0).toDp() }),
                verticalArrangement = Arrangement.Bottom,
            ) {
                // The settings can't be opened while locked, so the card would point nowhere
                AnimatedVisibility(
                    visible = showsSettingsButton && !uiState.isSettingsCardDismissed,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    SettingsCard(
                        onClick = onSettingsClicked,
                        onDismissed = onSettingsCardDismissed,
                        modifier = Modifier.padding(
                            start = horizontalScreenPadding,
                            top = 16.dp,
                            end = horizontalScreenPadding,
                            bottom = horizontalScreenPadding,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.settings),
        )
    }
}

@Composable
private fun TorchControls(
    uiState: FlashlightUiState,
    onTorchToggled: (isOn: Boolean) -> Unit,
    onBrightnessChanged: (brightnessLevel: Int, levelBeforeSliding: Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (uiState.supportsBrightnessControl) {
            BrightnessSlider(
                brightnessLevel = uiState.brightnessLevel,
                maximumBrightnessLevel = uiState.maximumBrightnessLevel,
                isTorchOn = uiState.isTorchOn,
                isEnabled = uiState.areControlsEnabled,
                onBrightnessChanged = onBrightnessChanged,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .heightIn(min = 160.dp, max = 400.dp)
                    .fillMaxHeight(),
            )
        }
        VerticalTorchSwitch(
            isTorchOn = uiState.isTorchOn,
            isEnabled = uiState.areControlsEnabled,
            onTorchToggled = onTorchToggled,
        )
    }
}

/**
 * Material 3 has no vertical switch, so this turns its switch upright, on at the top like the
 * slider on a real flashlight, and enlarges it to be the screen's main control.
 */
@Composable
private fun VerticalTorchSwitch(
    isTorchOn: Boolean,
    isEnabled: Boolean,
    onTorchToggled: (isOn: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val label = stringResource(R.string.title)
    val hapticFeedback = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .toggleable(
                value = isTorchOn,
                enabled = isEnabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                // The switch shows the press itself
                indication = null,
                onValueChange = { isOn ->
                    hapticFeedback.performHapticFeedback(lightToggledHaptic(isOn))
                    onTorchToggled(isOn)
                },
            )
            .semantics { contentDescription = label },
    ) {
        Switch(
            checked = isTorchOn,
            onCheckedChange = null,
            enabled = isEnabled,
            interactionSource = interactionSource,
            modifier = Modifier.rotatedUpright(scale = 1.5f),
        )
    }
}

/**
 * The same click and double click as when the assistant turns the torch on and off, for the switch
 * and the slider alike. Stronger than the system's toggle haptics, as this is the app's main action.
 */
private fun lightToggledHaptic(isOn: Boolean): HapticFeedbackType =
    if (isOn) HapticFeedbackType.Confirm else HapticFeedbackType.Reject

/** Above this many brightness levels, the slider ticks are lighter so fast drags don't buzz. */
private const val DENSE_LEVEL_COUNT = 20
private const val LEVEL_TICK_SCALE = 0.5f
private const val DENSE_LEVEL_TICK_SCALE = 0.3f

/**
 * Tick for each brightness level, kept clearly below the light toggle haptics. The system's slider
 * ticks have no strength setting and on Pixels feel stronger than the toggle, so this composes its
 * own tick where the vibrator supports it. As touch feedback, it still follows the system setting.
 */
@Composable
private fun rememberLevelTick(isDense: Boolean): () -> Unit {
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current
    return remember(context, hapticFeedback, isDense) {
        val vibrator = context.getSystemService(Vibrator::class.java)
        if (vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK)) {
            val tick = VibrationEffect.startComposition()
                .addPrimitive(
                    VibrationEffect.Composition.PRIMITIVE_TICK,
                    if (isDense) DENSE_LEVEL_TICK_SCALE else LEVEL_TICK_SCALE,
                )
                .compose()
            val attributes = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)
            return@remember { vibrator.vibrate(tick, attributes) }
        }
        val type = if (isDense) HapticFeedbackType.SegmentFrequentTick else HapticFeedbackType.SegmentTick
        return@remember { hapticFeedback.performHapticFeedback(type) }
    }
}

/** Turns the content a quarter anticlockwise and scales it, taking up the space it then covers. */
private fun Modifier.rotatedUpright(scale: Float): Modifier = layout { measurable, _ ->
    val placeable = measurable.measure(Constraints())
    val width = (placeable.height * scale).roundToInt()
    val height = (placeable.width * scale).roundToInt()
    layout(width, height) {
        placeable.placeWithLayer(x = (width - placeable.width) / 2, y = (height - placeable.height) / 2) {
            rotationZ = -90f
            scaleX = scale
            scaleY = scale
        }
    }
}

/**
 * Wide vertical slider, brightest at the top; level 0 turns the torch off. While dragging, the
 * slider follows the finger directly and only sends whole-level changes to the torch. A tap glides
 * the slider to the tapped level instead of jumping, and the torch steps through the levels on the
 * way so its light fades too. On release, it glides to the torch's level, e.g. back up to the level
 * to turn on at after sliding to off. Nothing animates while the slider is pressed or dragged.
 */
@Composable
private fun BrightnessSlider(
    brightnessLevel: Int,
    maximumBrightnessLevel: Int,
    isTorchOn: Boolean,
    isEnabled: Boolean,
    onBrightnessChanged: (brightnessLevel: Int, levelBeforeSliding: Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Where the user is moving the slider to or through; null once released and settled
    var adjustedValue by remember { mutableStateOf<Float?>(null) }
    // Whole level last sent to the torch while adjusting
    var sentLevel by remember { mutableIntStateOf(0) }
    // Animation to a tapped level
    var glide by remember { mutableStateOf<Job?>(null) }
    // Level the torch was lit at when the drag started; null if it was off and hasn't been lit yet
    var litLevelBeforeSliding by remember { mutableStateOf<Int?>(null) }
    // Whether the drag has left the torch lit so far, to feel it turning off and on
    var isLitWhileSliding by remember { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current
    val levelTick = rememberLevelTick(isDense = maximumBrightnessLevel > DENSE_LEVEL_COUNT)
    val shownBrightnessLevel = adjustedValue?.roundToInt() ?: brightnessLevel
    val brightnessLabel = stringResource(R.string.brightness)
    val scope = rememberCoroutineScope()

    val sliderState = remember(maximumBrightnessLevel) {
        SliderState(value = brightnessLevel.toFloat(), trackRange = 0f..maximumBrightnessLevel.toFloat())
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDragged by interactionSource.collectIsDraggedAsState()
    val isInteracting = isPressed || isDragged
    // A touch stops a glide where it is, so the slider never moves on its own under the finger
    LaunchedEffect(isInteracting) {
        if (isInteracting) glide?.cancel()
    }
    // Follows changes from elsewhere (the tile, the torch itself) and glides to the level on release
    val isAdjusting = adjustedValue != null
    LaunchedEffect(brightnessLevel, isAdjusting, isInteracting) {
        if (!isAdjusting && !isInteracting) {
            animate(initialValue = sliderState.value, targetValue = brightnessLevel.toFloat()) { value, _ ->
                sliderState.value = value
            }
        }
    }

    // Shows the value and sends each whole level passed to the torch, with a tick for each
    fun moveTo(value: Float) {
        val newBrightnessLevel = value.roundToInt()
        if (newBrightnessLevel != sentLevel) {
            val isLit = newBrightnessLevel > 0
            when {
                isLit != isLitWhileSliding -> hapticFeedback.performHapticFeedback(lightToggledHaptic(isLit))
                newBrightnessLevel == maximumBrightnessLevel ->
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                else -> levelTick()
            }
            isLitWhileSliding = isLit
            // Lighting it mid-drag makes the start level the one to return to as well
            if (newBrightnessLevel > 0 && litLevelBeforeSliding == null) litLevelBeforeSliding = brightnessLevel
            onBrightnessChanged(newBrightnessLevel, litLevelBeforeSliding)
            sentLevel = newBrightnessLevel
        }
        adjustedValue = value
        sliderState.value = value
    }

    fun glideTo(target: Float) {
        glide?.cancel()
        glide = scope.launch {
            animate(initialValue = sliderState.value, targetValue = target) { value, _ -> moveTo(value) }
            adjustedValue = null
        }
    }

    val colors = SliderDefaults.colors()
    VerticalSlider(
        state = sliderState,
        onValueChange = { value ->
            if (adjustedValue == null) {
                litLevelBeforeSliding = brightnessLevel.takeIf { isTorchOn }
                isLitWhileSliding = isTorchOn
                sentLevel = brightnessLevel
                adjustedValue = sliderState.value
            }
            // The slider marks a drag before its first move; anything else is a tap or a key or
            // accessibility action, which come one at a time
            if (sliderState.isDragging) {
                glide?.cancel()
                moveTo(value)
            } else {
                glideTo(value)
            }
        },
        onValueChangeFinished = {
            if (glide?.isActive != true) adjustedValue = null
        },
        enabled = isEnabled,
        topToBottom = false,
        colors = colors,
        interactionSource = interactionSource,
        thumb = {
            // A short bar across the track, like the thumbs of Material 3's wide sliders
            SliderDefaults.Thumb(
                interactionSource = interactionSource,
                isVertical = true,
                colors = colors,
                enabled = isEnabled,
                thumbSize = DpSize(brightnessSliderWidth - 24.dp, 4.dp),
            )
        },
        track = { state ->
            SliderDefaults.Track(
                sliderState = state,
                trackCornerSize = 28.dp,
                colors = colors,
                enabled = isEnabled,
                drawStopIndicator = null,
                modifier = Modifier.width(brightnessSliderWidth),
            )
        },
        modifier = modifier.semantics {
            contentDescription = brightnessLabel
            stateDescription = formatAsPercentage(shownBrightnessLevel, maximumBrightnessLevel)
        },
    )
}

/** Opens the settings, where the power button, the tile and the other options are set up. */
@Composable
private fun SettingsCard(
    onClick: () -> Unit,
    onDismissed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        onClick = onClick,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)) {
            Text(
                text = stringResource(R.string.settings_card_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.settings_card_text),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                TextButton(onClick = onDismissed) {
                    Text(text = stringResource(R.string.settings_card_dismiss))
                }
            }
        }
    }
}

private fun formatAsPercentage(brightnessLevel: Int, maximumBrightnessLevel: Int): String =
    NumberFormat.getPercentInstance().format(brightnessLevel.toDouble() / maximumBrightnessLevel)
