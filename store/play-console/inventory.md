# Torch: inventory for the Play listing (2026-11-13, versionCode 3 / 1.2)

Source of truth for every claim in `store/listing/<locale>/`, `store/legal/privacy*.md` and `store/play-console/`.

## App
- Name "Torch" (`res/values*/strings.xml` app_name), package `dev.carls.flashlight` (`app/build.gradle:12`).
- minSdk 33 (Android 13), targetSdk 36 (`app/build.gradle:13-14`).
- Languages: English (default), German (`res/values-de`). No locales_config, no localeFilters.
  German uses **du** ("Tippe", "Mach diese App …"). Tile/screen name: "Flashlight" / "Taschenlampe".

## Features (all free, no Pro, no billing)
- On/off and brightness with a wide vertical slider; levels come from the flash's
  `FLASH_INFO_STRENGTH_MAXIMUM_LEVEL` (`torch/CameraTorch.kt:32`). Phones without dimmable flash: on/off only (README).
- Quick settings tile, toggleable, shows brightness, can replace system tile; app offers to add it
  (`TorchQSTileService.kt`, `QuickSettingsTileRequest.kt`, strings msg_title/msg_subtitle).
- Power button: app can be the digital assistant (ACTION_ASSIST, `AssistActivity.kt`, manifest);
  hold power button toggles light, works on lock screen; short vibration on toggle (`AssistActivity.kt:84-90`).
  Settings: open controls when unlocked / when locked, both default on (`FlashlightSettings.kt:55-60`).
- Settings (`ui/settings/SettingsScreen.kt`, `FlashlightSettings.kt`):
  - Brightness when turned on: Last used (default) / Full / Fixed level.
  - Turn off automatically: off by default, 2 minutes after the app is closed, inexact alarm,
    may be up to ~1.5 min late (`AutoOff.kt:72,102`, `setAndAllowWhileIdle`).
  - Turn on when opening the app (default off); turn off when leaving the app, not when screen turns off (default off).
- Controls open on the lock screen without unlocking (`showWhenLocked`), excluded from recents (assist screens).
- Brightness remembered across restarts (`BrightnessLevelStorage.kt`).
- Material You dynamic colors, light/dark (`ui/theme/Theme.kt`).

## Permissions (source manifest)
- `VIBRATE` (normal, install-time): haptic feedback when controlling the flash (power button, torch switch and brightness slider).
- Merged: `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (added by androidx.core, internal).
- No camera runtime permission (torch via CameraManager.setTorchMode needs none), no exact alarm,
  no foreground service, no internet permission.

## Network
- None. No INTERNET permission, no HTTP clients. Only outbound action: opening the privacy policy URL
  in the browser (`SettingsScreen.kt:104`, `strings.xml` url_privacy → GitHub).

## Dependencies
- AndroidX core, Compose/Material 3, activity, lifecycle, navigation only (`app/build.gradle:42-58`).
  No Firebase, analytics, ads, crash reporting, Play services.

## Storage and backup
- SharedPreferences only: `settings` (choices), brightness level, tile status, settings card dismissed.
- `allowBackup=true`; tile status excluded from cloud backup and device transfer
  (`res/xml/data_extraction_rules.xml`, `backup_rules.xml`). Settings and brightness are in Android backup.

## Purchases / accounts
- None.

## Contact
- torch@carls.dev (given by the owner 2026-11-13). In-app: "Feedback & support" in Settings → About opens a mailto draft prefilled with app version, device model and Android version.
- Policy hosted on carls.dev (self-hosted, no data, no analytics) at https://carls.dev/apps/torch/privacy; the app links there (`url_privacy`). Builds up to 1.2 link to the old GitHub copy (Emil-96/privacy_policies).

## Versions
- 1.0 (vc1) → 1.1 (vc2, 2022) → 1.2 (vc3, bumped 2026-10-20). No git tags.
  Since 1.1: rewritten in Compose, brightness slider, QS tile, power button, settings page,
  auto-off, remembered brightness, new icon.
