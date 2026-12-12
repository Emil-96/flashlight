package dev.carls.flashlight.ui.settings

import android.app.LocaleManager
import android.app.StatusBarManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.carls.flashlight.R
import dev.carls.flashlight.StartBrightness
import dev.carls.flashlight.requestAddingQuickSettingsTile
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
    val context = LocalContext.current
    val appVersion = remember(context) { appVersionName(context) }
    val urls = mapOf(
        AboutLink.SOURCE_CODE to stringResource(R.string.url_source_code),
        AboutLink.PRIVACY_POLICY to stringResource(R.string.url_privacy),
        AboutLink.WEBSITE to stringResource(R.string.url_website),
    )

    LifecycleResumeEffect(viewModel) {
        viewModel.onScreenResumed()
        onPauseOrDispose {}
    }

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
        onPowerButtonSetupClicked = { openDigitalAssistantSettings(context) },
        appLanguage = appLanguageName(context),
        onLanguageClicked = { openAppLanguageSettings(context) },
        onAddTileClicked = {
            requestAddingQuickSettingsTile(context) { resultCode ->
                if (resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ||
                    resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
                ) {
                    viewModel.onQuickSettingsTileAdded()
                }
            }
        },
        appVersion = appVersion,
        onAboutLinkClicked = { link ->
            if (link == AboutLink.CONTACT) {
                openFeedbackEmail(context, appVersion)
            } else {
                try {
                    uriHandler.openUri(urls.getValue(link))
                } catch (exception: IllegalArgumentException) {
                    // No app can open links; nothing sensible to do
                }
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
    onPowerButtonSetupClicked: () -> Unit,
    onAddTileClicked: () -> Unit,
    appVersion: String,
    onAboutLinkClicked: (AboutLink) -> Unit,
    modifier: Modifier = Modifier,
    appLanguage: String? = null,
    onLanguageClicked: () -> Unit = {},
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
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize().verticalScroll(rememberScrollState())) {
            if (!uiState.isQuickSettingsTileAdded) {
                AddTileCard(
                    onClick = onAddTileClicked,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp),
                )
            }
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
            ClickableListItem(
                headline = stringResource(R.string.settings_language),
                supportingText = appLanguage ?: stringResource(R.string.settings_language_system_default),
                onClick = onLanguageClicked,
            )

            SectionHeader(text = stringResource(R.string.settings_section_assistant))
            if (uiState.showsPowerButtonSetup) {
                ClickableListItem(
                    headline = stringResource(R.string.power_button_title),
                    supportingText = stringResource(R.string.power_button_text),
                    onClick = onPowerButtonSetupClicked,
                )
            }
            SwitchListItem(
                headline = stringResource(R.string.settings_open_when_unlocked),
                supportingText = stringResource(R.string.settings_open_when_unlocked_summary),
                checked = uiState.opensControlsWhenUnlocked,
                onCheckedChange = onOpensControlsWhenUnlockedChanged,
                enabled = uiState.isAssistantRoleHeld,
            )
            SwitchListItem(
                headline = stringResource(R.string.settings_open_when_locked),
                supportingText = stringResource(R.string.settings_open_when_locked_summary),
                checked = uiState.opensControlsWhenLocked,
                onCheckedChange = onOpensControlsWhenLockedChanged,
                enabled = uiState.isAssistantRoleHeld,
            )

            SectionHeader(text = stringResource(R.string.settings_section_about))
            ClickableListItem(
                headline = stringResource(R.string.about_contact),
                supportingText = stringResource(R.string.about_contact_summary),
                onClick = { onAboutLinkClicked(AboutLink.CONTACT) },
            )
            ClickableListItem(
                headline = stringResource(R.string.about_source_code),
                supportingText = stringResource(R.string.about_source_code_summary),
                onClick = { onAboutLinkClicked(AboutLink.SOURCE_CODE) },
            )
            ListItem(
                headlineContent = { Text(text = stringResource(R.string.privacy)) },
                colors = listItemColors(),
                modifier = Modifier.clickable(onClick = { onAboutLinkClicked(AboutLink.PRIVACY_POLICY) }),
            )
            ClickableListItem(
                headline = stringResource(R.string.about_website),
                supportingText = "carls.dev",
                onClick = { onAboutLinkClicked(AboutLink.WEBSITE) },
            )
            ListItem(
                headlineContent = { Text(text = stringResource(R.string.about_version)) },
                supportingContent = { Text(text = appVersion) },
                colors = listItemColors(),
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

/** Opens a dialog or screen, e.g. to choose the value shown as [supportingText]. */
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
    enabled: Boolean = true,
) {
    // Material's disabled content opacity; the switch dims itself
    val textModifier = Modifier.alpha(if (enabled) 1f else 0.38f)
    ListItem(
        headlineContent = { Text(text = headline, modifier = textModifier) },
        supportingContent = supportingText?.let { { Text(text = it, modifier = textModifier) } },
        trailingContent = { Switch(checked = checked, onCheckedChange = null, enabled = enabled) },
        colors = listItemColors(),
        modifier = modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = onCheckedChange,
        ),
    )
}

/**
 * Chooses one of the torch's hardware levels, from 1, as 0 would mean off. Moves smoothly while
 * dragging and settles on the chosen level on release.
 */
@Composable
private fun FixedBrightnessItem(
    brightnessLevel: Int,
    maximumBrightnessLevel: Int,
    onBrightnessLevelChanged: (brightnessLevel: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draggedValue by remember { mutableStateOf<Float?>(null) }
    val shownBrightnessLevel = draggedValue?.roundToInt() ?: brightnessLevel
    val percentage = NumberFormat.getPercentInstance().format(shownBrightnessLevel.toDouble() / maximumBrightnessLevel)
    val label = stringResource(R.string.settings_fixed_brightness)

    ListItem(
        headlineContent = { Text(text = label) },
        supportingContent = {
            Slider(
                value = draggedValue ?: brightnessLevel.toFloat(),
                onValueChange = { value ->
                    val newBrightnessLevel = value.roundToInt()
                    if (newBrightnessLevel != shownBrightnessLevel) onBrightnessLevelChanged(newBrightnessLevel)
                    draggedValue = value
                },
                onValueChangeFinished = { draggedValue = null },
                valueRange = 1f..maximumBrightnessLevel.toFloat(),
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

/**
 * Apps can't ask to become the digital assistant themselves, so this opens the setting. The
 * power button gesture setting has no public intent; the item explains where to find it.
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

/** The language chosen for this app alone, or null when it follows the system language. */
private fun appLanguageName(context: Context): String? {
    val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
    if (locales.isEmpty) return null
    val locale = locales[0]
    return locale.getDisplayName(locale).replaceFirstChar { it.titlecase(locale) }
}

/** Opens Android's per-app language screen for this app. */
private fun openAppLanguageSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS)
        .setData(Uri.fromParts("package", context.packageName, null))
    try {
        context.startActivity(intent)
    } catch (exception: ActivityNotFoundException) {
        // No settings screen to open; nothing sensible to do
    }
}

enum class AboutLink { CONTACT, SOURCE_CODE, PRIVACY_POLICY, WEBSITE }

private fun appVersionName(context: Context): String =
    context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()

/**
 * Opens a draft to the support address. The device details go into the body, where the user
 * sees them and can delete them before sending.
 */
private fun openFeedbackEmail(context: Context, appVersion: String) {
    val address = context.getString(R.string.support_email)
    val subject = context.getString(R.string.feedback_email_subject)
    val body = context.getString(
        R.string.feedback_email_body,
        appVersion,
        "${Build.MANUFACTURER} ${Build.MODEL}",
        "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
    )
    // Some mail apps read the mailto query, others the extras, so set both
    val uri = Uri.parse("mailto:$address?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}")
    val intent = Intent(Intent.ACTION_SENDTO, uri)
        .putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
        .putExtra(Intent.EXTRA_SUBJECT, subject)
        .putExtra(Intent.EXTRA_TEXT, body)
    try {
        context.startActivity(intent)
    } catch (exception: ActivityNotFoundException) {
        // No mail app installed; nothing sensible to do
    }
}
