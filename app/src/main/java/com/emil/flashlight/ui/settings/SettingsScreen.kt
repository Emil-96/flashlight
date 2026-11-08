package com.emil.flashlight.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emil.flashlight.R
import com.emil.flashlight.StartBrightness
import java.text.NumberFormat
import kotlin.math.roundToInt

/** Connects [SettingsScreen] to the [SettingsViewModel] and to the system. */
@Composable
fun SettingsRoute(
    onBackClicked: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val privacyPolicyUrl = stringResource(R.string.url_privacy)

    SettingsScreen(
        uiState = uiState,
        onBackClicked = onBackClicked,
        onStartBrightnessChanged = viewModel::onStartBrightnessChanged,
        onFixedBrightnessLevelChanged = viewModel::onFixedBrightnessLevelChanged,
        onTurnsOffAutomaticallyChanged = viewModel::onTurnsOffAutomaticallyChanged,
        onTurnsOnWhenAppOpensChanged = viewModel::onTurnsOnWhenAppOpensChanged,
        onTurnsOffWhenAppLeavesChanged = viewModel::onTurnsOffWhenAppLeavesChanged,
        onOpensControlsWhenUnlockedChanged = viewModel::onOpensControlsWhenUnlockedChanged,
        onOpensControlsWhenLockedChanged = viewModel::onOpensControlsWhenLockedChanged,
        onPrivacyPolicyClicked = {
            try {
                uriHandler.openUri(privacyPolicyUrl)
            } catch (exception: IllegalArgumentException) {
                // No app can open links; nothing sensible to do
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBackClicked: () -> Unit,
    onStartBrightnessChanged: (StartBrightness) -> Unit,
    onFixedBrightnessLevelChanged: (brightnessLevel: Int) -> Unit,
    onTurnsOffAutomaticallyChanged: (Boolean) -> Unit,
    onTurnsOnWhenAppOpensChanged: (Boolean) -> Unit,
    onTurnsOffWhenAppLeavesChanged: (Boolean) -> Unit,
    onOpensControlsWhenUnlockedChanged: (Boolean) -> Unit,
    onOpensControlsWhenLockedChanged: (Boolean) -> Unit,
    onPrivacyPolicyClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var openDialog by rememberSaveable { mutableStateOf<SettingsDialog?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBackClicked) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        // The privacy policy stays at the bottom, below the scrolling settings
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                SectionHeader(text = stringResource(R.string.settings_section_flashlight))
                if (uiState.supportsBrightnessControl) {
                    ClickableListItem(
                        headline = stringResource(R.string.settings_start_brightness),
                        supportingText = startBrightnessLabel(uiState.startBrightness),
                        onClick = { openDialog = SettingsDialog.START_BRIGHTNESS },
                    )
                    if (uiState.startBrightness == StartBrightness.FIXED) {
                        FixedBrightnessItem(
                            brightnessLevel = uiState.fixedBrightnessLevel,
                            maximumBrightnessLevel = uiState.maximumBrightnessLevel,
                            onBrightnessLevelChanged = onFixedBrightnessLevelChanged,
                        )
                    }
                }
                SwitchListItem(
                    headline = stringResource(R.string.settings_auto_off),
                    supportingText = stringResource(R.string.settings_auto_off_summary),
                    checked = uiState.turnsOffAutomatically,
                    onCheckedChange = onTurnsOffAutomaticallyChanged,
                )

                SectionHeader(text = stringResource(R.string.settings_section_app))
                SwitchListItem(
                    headline = stringResource(R.string.settings_turn_on_when_opened),
                    checked = uiState.turnsOnWhenAppOpens,
                    onCheckedChange = onTurnsOnWhenAppOpensChanged,
                )
                SwitchListItem(
                    headline = stringResource(R.string.settings_turn_off_when_left),
                    supportingText = stringResource(R.string.settings_turn_off_when_left_summary),
                    checked = uiState.turnsOffWhenAppLeaves,
                    onCheckedChange = onTurnsOffWhenAppLeavesChanged,
                )

                SectionHeader(text = stringResource(R.string.settings_section_assistant))
                SwitchListItem(
                    headline = stringResource(R.string.settings_open_when_unlocked),
                    supportingText = stringResource(R.string.settings_open_when_unlocked_summary),
                    checked = uiState.opensControlsWhenUnlocked,
                    onCheckedChange = onOpensControlsWhenUnlockedChanged,
                )
                SwitchListItem(
                    headline = stringResource(R.string.settings_open_when_locked),
                    supportingText = stringResource(R.string.settings_open_when_locked_summary),
                    checked = uiState.opensControlsWhenLocked,
                    onCheckedChange = onOpensControlsWhenLockedChanged,
                )
            }
            PrivacyPolicyButton(
                onClick = onPrivacyPolicyClicked,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(12.dp),
            )
        }
    }

    when (openDialog) {
        SettingsDialog.START_BRIGHTNESS -> SingleChoiceDialog(
            title = stringResource(R.string.settings_start_brightness),
            options = StartBrightness.entries,
            selected = uiState.startBrightness,
            label = { startBrightnessLabel(it) },
            onSelected = onStartBrightnessChanged,
            onDismissed = { openDialog = null },
        )
        null -> {}
    }
}

private enum class SettingsDialog { START_BRIGHTNESS }

@Composable
private fun startBrightnessLabel(startBrightness: StartBrightness): String = stringResource(
    when (startBrightness) {
        StartBrightness.LAST_USED -> R.string.settings_start_brightness_last_used
        StartBrightness.FULL -> R.string.settings_start_brightness_full
        StartBrightness.FIXED -> R.string.settings_start_brightness_fixed
    },
)

@Composable
private fun listItemColors() = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background)

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}

/** Opens a dialog to choose the value shown as [supportingText]. */
@Composable
private fun ClickableListItem(
    headline: String,
    supportingText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        headlineContent = { Text(text = headline) },
        supportingContent = { Text(text = supportingText) },
        colors = listItemColors(),
        modifier = modifier.clickable(onClick = onClick),
    )
}

/** The whole item toggles, so tapping the text works too and TalkBack reads it as one switch. */
@Composable
private fun SwitchListItem(
    headline: String,
    checked: Boolean,
    onCheckedChange: (checked: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
) {
    ListItem(
        headlineContent = { Text(text = headline) },
        supportingContent = supportingText?.let { { Text(text = it) } },
        trailingContent = { Switch(checked = checked, onCheckedChange = null) },
        colors = listItemColors(),
        modifier = modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
    )
}

/** Snaps to the torch's hardware levels, from 1, as 0 would mean off. */
@Composable
private fun FixedBrightnessItem(
    brightnessLevel: Int,
    maximumBrightnessLevel: Int,
    onBrightnessLevelChanged: (brightnessLevel: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val percentage = NumberFormat.getPercentInstance().format(brightnessLevel.toDouble() / maximumBrightnessLevel)
    val label = stringResource(R.string.settings_fixed_brightness)

    ListItem(
        headlineContent = { Text(text = label) },
        supportingContent = {
            Slider(
                value = brightnessLevel.toFloat(),
                onValueChange = { value ->
                    val newBrightnessLevel = value.roundToInt()
                    if (newBrightnessLevel != brightnessLevel) onBrightnessLevelChanged(newBrightnessLevel)
                },
                valueRange = 1f..maximumBrightnessLevel.toFloat(),
                steps = (maximumBrightnessLevel - 2).coerceAtLeast(0),
                modifier = Modifier.semantics {
                    contentDescription = label
                    stateDescription = percentage
                },
            )
        },
        trailingContent = { Text(text = percentage) },
        colors = listItemColors(),
        modifier = modifier,
    )
}

/** Choosing an option applies it and closes the dialog, like the system settings do. */
@Composable
private fun <T> SingleChoiceDialog(
    title: String,
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelected: (T) -> Unit,
    onDismissed: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissed,
        title = { Text(text = title) },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                options.forEach { option ->
                    ListItem(
                        headlineContent = { Text(text = label(option)) },
                        leadingContent = { RadioButton(selected = option == selected, onClick = null) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier.selectable(
                            selected = option == selected,
                            role = Role.RadioButton,
                            onClick = {
                                onSelected(option)
                                onDismissed()
                            },
                        ),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissed) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

@Composable
private fun PrivacyPolicyButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(
        onClick = onClick,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = modifier.alpha(0.5f),
    ) {
        Text(text = stringResource(R.string.privacy))
    }
}
