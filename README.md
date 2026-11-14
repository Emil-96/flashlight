# Torch

A simple flashlight app for Android that lets you control the brightness of your phone's flashlight.
It needs no permissions and collects no data.

## Features

- **Brightness control:** turn the flashlight on and off, and set its brightness with a slider that
  snaps to the levels your phone's flash supports. On phones that can't dim the flash, the app
  shows just the on/off switch.
- **Quick settings tile:** toggle the flashlight from the quick settings panel. The tile shows the
  current brightness and can replace the system's own flashlight tile. The app offers to add it.
- **Power button:** make the app your digital assistant and set *Press & hold power button* to
  *Digital assistant* in the gesture settings. Holding the power button then turns the flashlight
  on and shows the controls, even on the lock screen. Holding it again turns the flashlight off.
  This replaces your current digital assistant, so it's optional; the app explains how to set it
  up.
- **Remembered brightness:** the app, the tile and the power button all turn the flashlight on at
  the brightness you last used, also after a restart.
- **Works on the lock screen:** the controls open without unlocking and don't stay in the recent
  apps.
- Light and dark theme with Material You colors, available in English and German.

## Requirements

Android 13 or later. Brightness control needs a phone whose flash supports several brightness
levels.

## Privacy

The app accesses and stores no user information. See the [privacy policy](store/legal/privacy.md) ([Deutsch](store/legal/privacy.de.md)).

## Known issues

See [KNOWN_ISSUES.md](KNOWN_ISSUES.md).

## License

Licensed under the [Apache License 2.0](LICENSE).
