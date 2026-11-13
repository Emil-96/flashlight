# Permission declarations: Torch 1.2 (versionCode 3)

Checked against the source and merged manifests, 2026-11-13.

| Item | Play requirement | Status |
|---|---|---|
| `android.permission.VIBRATE` | Normal permission, no declaration | OK |
| `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | Signature permission added by androidx.core, no declaration | OK |
| Digital assistant role (`ACTION_ASSIST` activity, no VoiceInteractionService) | No Play declaration for holding the assistant role itself. Play's Assistant-handler rules only matter when the app requests SMS or Call Log permissions, and Torch requests neither. The listing must not imitate Google Assistant (App Actions policy), and it doesn't. | OK |
| Torch control (`CameraManager.setTorchMode`) | Needs no CAMERA permission; nothing to declare | OK |
| Quick settings tile (`BIND_QUICK_SETTINGS_TILE`) | System binding permission, no declaration | OK |
| Auto-off alarm | Uses inexact `setAndAllowWhileIdle` (`AutoOff.kt`), so no `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` declaration | OK |
| Foreground service, location, accessibility, notification listener, usage stats, `QUERY_ALL_PACKAGES` | Not used | n/a |

No blockers.

The app still shows a prominent in-app explanation before the assistant setup, even though Play doesn't require one for this role: "Make this app your digital assistant, then set 'Press & hold power button' to it." (`strings.xml` power_button_text), and the user grants the role themselves in the system settings.
