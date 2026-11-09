package com.emil.flashlight.ui

import android.app.StatusBarManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emil.flashlight.R
import com.emil.flashlight.requestAddingQuickSettingsTile
import java.text.NumberFormat
import kotlin.math.roundToInt

private val horizontalScreenPadding = 24.dp
private val brightnessSliderWidth = 96.dp

/** Connects [FlashlightScreen] to the [FlashlightViewModel] and to the system. */
@Composable
fun FlashlightRoute(
    showsSettingsButton: Boolean,
    onSettingsClicked: () -> Unit,
    viewModel: FlashlightViewModel = viewModel(factory = FlashlightViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LifecycleResumeEffect(viewModel) {
        viewModel.onScreenResumed()
        onPauseOrDispose {}
    }

    FlashlightScreen(
        uiState = uiState,
        showsSettingsButton = showsSettingsButton,
        onTorchToggled = viewModel::onTorchToggled,
        onBrightnessChanged = viewModel::onBrightnessChanged,
        onAddTileClicked = {
            requestAddingQuickSettingsTile(context) { resultCode ->
                if (resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                    resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
                ) {
                    viewModel.onQuickSettingsTileAdded()
                }
            }
        },
        onPowerButtonSetupClicked = { openDigitalAssistantSettings(context) },
        onPowerButtonCardDismissed = viewModel::onPowerButtonCardDismissed,
        onSettingsClicked = onSettingsClicked,
    )
}

@Composable
fun FlashlightScreen(
    uiState: FlashlightUiState,
    showsSettingsButton: Boolean,
    onTorchToggled: (isOn: Boolean) -> Unit,
    onBrightnessChanged: (brightnessLevel: Int) -> Unit,
    onAddTileClicked: () -> Unit,
    onPowerButtonSetupClicked: () -> Unit,
    onPowerButtonCardDismissed: () -> Unit,
    onSettingsClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        // The brightness slider takes the space left between the title and the cards
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                AppTitle()
                if (showsSettingsButton) {
                    SettingsButton(
                        onClick = onSettingsClicked,
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                    )
                }
            }

            TorchControls(
                uiState = uiState,
                onTorchToggled = onTorchToggled,
                onBrightnessChanged = onBrightnessChanged,
                modifier = Modifier.weight(1f).padding(horizontal = horizontalScreenPadding),
            )

            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = horizontalScreenPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!uiState.isQuickSettingsTileAdded) {
                    AddTileCard(
                        onClick = onAddTileClicked,
                        modifier = Modifier.padding(horizontal = horizontalScreenPadding),
                    )
                }
                if (uiState.showsPowerButtonCard) {
                    PowerButtonCard(
                        onSetupClicked = onPowerButtonSetupClicked,
                        onDismissed = onPowerButtonCardDismissed,
                        modifier = Modifier.padding(horizontal = horizontalScreenPadding),
                    )
                }
            }
        }
    }
}

@Composable
private fun AppTitle(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineLarge,
        modifier = modifier,
    )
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
    onBrightnessChanged: (brightnessLevel: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TorchSwitchRow(
            isTorchOn = uiState.isTorchOn,
            isEnabled = uiState.areControlsEnabled,
            onTorchToggled = onTorchToggled,
        )
        if (uiState.supportsBrightnessControl) {
            BrightnessSlider(
                brightnessLevel = uiState.brightnessLevel,
                maximumBrightnessLevel = uiState.maximumBrightnessLevel,
                isEnabled = uiState.areControlsEnabled,
                onBrightnessChanged = onBrightnessChanged,
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .weight(1f, fill = false)
                    .heightIn(min = 160.dp, max = 400.dp)
                    .fillMaxHeight(),
            )
        }
    }
}

/** The whole row toggles, so tapping the label works too and TalkBack reads it as one switch. */
@Composable
private fun TorchSwitchRow(
    isTorchOn: Boolean,
    isEnabled: Boolean,
    onTorchToggled: (isOn: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = isTorchOn,
                enabled = isEnabled,
                role = Role.Switch,
                onValueChange = onTorchToggled,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.title),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .alpha(if (isEnabled) 1f else 0.38f),
        )
        Switch(checked = isTorchOn, onCheckedChange = null, enabled = isEnabled)
    }
}

/**
 * Wide vertical slider, brightest at the top; level 0 turns the torch off. While dragging, the
 * slider follows the finger smoothly and only sends whole-level changes to the torch. On release,
 * it settles on the torch's level.
 */
@Composable
private fun BrightnessSlider(
    brightnessLevel: Int,
    maximumBrightnessLevel: Int,
    isEnabled: Boolean,
    onBrightnessChanged: (brightnessLevel: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draggedValue by remember { mutableStateOf<Float?>(null) }
    val shownBrightnessLevel = draggedValue?.roundToInt() ?: brightnessLevel
    val brightnessLabel = stringResource(R.string.brightness)

    val sliderState = remember(maximumBrightnessLevel) {
        SliderState(value = brightnessLevel.toFloat(), trackRange = 0f..maximumBrightnessLevel.toFloat())
    }
    // Follows changes from elsewhere (the tile, the torch itself) and settles on the level on release
    if (draggedValue == null && sliderState.value != brightnessLevel.toFloat()) {
        sliderState.value = brightnessLevel.toFloat()
    }

    val colors = SliderDefaults.colors()
    val interactionSource = remember { MutableInteractionSource() }
    VerticalSlider(
        state = sliderState,
        onValueChange = { value ->
            val newBrightnessLevel = value.roundToInt()
            if (newBrightnessLevel != shownBrightnessLevel) onBrightnessChanged(newBrightnessLevel)
            draggedValue = value
            sliderState.value = value
        },
        onValueChangeFinished = { draggedValue = null },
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

@Composable
private fun AddTileCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ElevatedCard(
        onClick = onClick,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.msg_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.msg_subtitle),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** Dismissible, as the setup replaces the user's digital assistant, which many will want to keep. */
@Composable
private fun PowerButtonCard(
    onSetupClicked: () -> Unit,
    onDismissed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)) {
            Text(
                text = stringResource(R.string.power_button_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.power_button_text),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                TextButton(onClick = onDismissed) {
                    Text(text = stringResource(R.string.power_button_dismiss))
                }
                TextButton(onClick = onSetupClicked) {
                    Text(text = stringResource(R.string.power_button_open_settings))
                }
            }
        }
    }
}

/**
 * Apps can't ask to become the digital assistant themselves, so this opens the setting. The
 * power button gesture setting has no public intent; the card explains where to find it.
 */
private fun openDigitalAssistantSettings(context: Context) {
    try {
        context.startActivity(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
    } catch (exception: ActivityNotFoundException) {
        try {
            context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
        } catch (exception: ActivityNotFoundException) {
            // No settings screen to open; nothing sensible to do
        }
    }
}

private fun formatAsPercentage(brightnessLevel: Int, maximumBrightnessLevel: Int): String =
    NumberFormat.getPercentInstance().format(brightnessLevel.toDouble() / maximumBrightnessLevel)
