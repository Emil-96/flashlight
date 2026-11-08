package com.emil.flashlight.ui

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.emil.flashlight.ui.theme.FlashlightTheme

private val torchOffState = FlashlightUiState(
    isTorchPresent = true,
    isTorchAvailable = true,
    isTorchOn = false,
    brightnessLevel = 30,
    maximumBrightnessLevel = 45,
    isQuickSettingsTileAdded = false,
    isAssistantRoleAvailable = true,
    isAssistantRoleHeld = false,
    isPowerButtonCardDismissed = false,
)

private class FlashlightUiStatePreviewProvider : PreviewParameterProvider<FlashlightUiState> {
    override val values = sequenceOf(
        torchOffState,
        torchOffState.copy(isTorchOn = true, isQuickSettingsTileAdded = true, isAssistantRoleHeld = true),
        torchOffState.copy(isQuickSettingsTileAdded = true),
        torchOffState.copy(isTorchAvailable = false),
        torchOffState.copy(maximumBrightnessLevel = 1, brightnessLevel = 1),
        torchOffState.copy(isTorchPresent = false, isTorchAvailable = false),
    )
}

@Composable
private fun FlashlightScreenPreviewContent(uiState: FlashlightUiState) {
    // Fixed palette, as previews have no wallpaper to derive dynamic colors from
    FlashlightTheme(useDynamicColor = false) {
        FlashlightScreen(
            uiState = uiState,
            onTorchToggled = {},
            onBrightnessChanged = {},
            onAddTileClicked = {},
            onPowerButtonSetupClicked = {},
            onPowerButtonCardDismissed = {},
            onPrivacyPolicyClicked = {},
            onSettingsClicked = {},
        )
    }
}

@Preview(name = "States", showSystemUi = true)
@Composable
private fun FlashlightScreenStatesPreview(
    @PreviewParameter(FlashlightUiStatePreviewProvider::class) uiState: FlashlightUiState,
) {
    FlashlightScreenPreviewContent(uiState)
}

@Preview(name = "Dark", showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FlashlightScreenDarkPreview() {
    FlashlightScreenPreviewContent(torchOffState.copy(isTorchOn = true))
}

@Preview(name = "German", showSystemUi = true, locale = "de")
@Composable
private fun FlashlightScreenGermanPreview() {
    FlashlightScreenPreviewContent(torchOffState)
}

@Preview(name = "Large font", showSystemUi = true, fontScale = 1.5f)
@Composable
private fun FlashlightScreenLargeFontPreview() {
    FlashlightScreenPreviewContent(torchOffState)
}
