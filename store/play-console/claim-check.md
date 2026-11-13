# Claim check (2026-11-13, versionCode 3)

| Claim (listing / policy / Data safety) | Backed by |
|---|---|
| Dims the flash in the steps it supports | `torch/CameraTorch.kt:32` FLASH_INFO_STRENGTH_MAXIMUM_LEVEL |
| Large slider; tap to toggle | `ui/FlashlightScreen.kt:194-229` VerticalTorchSwitch, toggleable |
| Brightness when turned on: last used (default) / full / fixed | `FlashlightSettings.kt:9,63-64` |
| Brightness remembered after restart | `BrightnessLevelStorage.kt` (SharedPreferences) |
| Tile toggles light and shows brightness or "Off" | `TorchQSTileService.kt:94-98`, manifest TOGGLEABLE_TILE |
| App offers to add the tile; use it instead of built-in tile | `QuickSettingsTileRequest.kt`, strings msg_title/msg_subtitle |
| Power button via digital assistant, works on lock screen | `AssistActivity.kt`, manifest ACTION_ASSIST + showWhenLocked |
| Hold again turns it off | `AssistActivity.kt` toggle (README) |
| Short vibration as confirmation; vibration only for haptic feedback | `AssistActivity.kt:84-90` (only use of Vibrator) |
| Show controls when unlocked / on lock screen (optional) | `FlashlightSettings.kt` opensControlsWhen*, strings settings_open_when_* |
| Replaces the current assistant; app explains setup | strings power_button_text, `SettingsScreen.kt:412-415` |
| Turn off automatically a few minutes after closing, off by default | `AutoOff.kt:102` (2 min, inexact), `FlashlightSettings.kt` default false |
| Turn on when opening the app / turn off when leaving, not on screen off | `FlashlightSettings.kt`, strings settings_turn_* |
| Controls open on lock screen without unlocking | manifest showWhenLocked |
| Material You, light and dark | `ui/theme/Theme.kt` |
| Free, no ads, no account, no purchases | `app/build.gradle` deps (no billing/ads), no login code |
| No internet access, collects no data | manifest: no INTERNET; no HTTP code |
| Doesn't record audio or read the screen | no RECORD_AUDIO, no VoiceInteractionService, no assist extras read |
| Flashlight needs no permission; no camera photos | `CameraManager.setTorchMode`, no CAMERA permission |
| Settings may be in Android backup; tile status excluded | `allowBackup`, `res/xml/data_extraction_rules.xml` |
| Open source on GitHub | origin `github.com/Emil-96/flashlight`. **Must be public before launch** |
| Android 13 or later | `app/build.gradle:13` minSdk 33 |
| English and German | `res/values`, `res/values-de` |
| One developer, contact torch@carls.dev | owner, 2026-11-13 |
| Policy page on carls.dev collects no data | owner, 2026-11-13 |

German feature names match `values-de/strings.xml`: Helligkeit beim Einschalten, Zuletzt verwendet,
Volle Helligkeit, Feste Stufe, Automatisch ausschalten, Beim Öffnen der App einschalten,
Beim Verlassen der App ausschalten, „Ein/Aus-Taste gedrückt halten“.

Character counts: titles 26/28 (limit 30), short 71/72 (80), full 2217/2608 (4000), changelog 335/388 (500).
Metadata policy: no other apps or trademarks, no rankings, no prices, no testimonials, no emoji, no keyword lists.
Placeholders: `[Full name]`, `[Postal address]` (store/legal/privacy.md), `[Vollständiger Name]`, `[Postanschrift]` (store/legal/privacy.de.md).
