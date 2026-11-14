# Known issues

## Quick settings tile reacts late right after the app is removed from recents

**Symptom:** After closing the app by swiping it away in the recents screen, the first tap on the
Flashlight tile does nothing for about 1.5 seconds. Users tend to tap again, and that second tap turns the
torch straight back off, so the tile seems not to work until the third tap.

**When it happens:** Only when all of these apply:

1. Quick settings was opened shortly before the app was used (within roughly the last half minute; reproduced
   with about 10 seconds, not with 40 seconds).
2. The app is then removed from recents.
3. The tile is tapped within about 5 seconds of that.

Outside this window the tile responds in under 0.1 s, also right after the app was removed from recents.

**Cause (Android system behavior, not app code):**

- Removing an app from recents kills **all** of the app's background processes ("remove task"),
  including the one running `TorchQSTileService`. A separate process (`android:process`) is killed
  too, and `android:excludeFromRecents` doesn't help, because the card of the app currently open is
  still shown and can be swiped away.
- If quick settings was opened shortly before, the system is still connected to the tile service when it's
  killed. It then treats the service as crashed and schedules a restart, which happened about
  5 seconds after the kill. Until then, opening the panel doesn't start the process, and a tap waits
  for the restart.
- The app's own start-up is only a small part of the wait (about 0.2 s for a release build).

**Why it isn't worked around:**

- No app code runs between the kill and the system's restart, so the app can't restart itself sooner.
- A foreground service would keep the app alive, but needs a permanent notification and isn't a
  permitted use for an idle flashlight.
- Ignoring a second tap that follows quickly would hide the symptom, but makes the tile ignore
  deliberate taps.

**Evidence (Pixel 6 Pro, Android 16, 2026-10-18):**

```
am_kill: dev.carls.flashlight, remove task
am_schedule_service_restart: TorchQSTileService, 1000
Start proc dev.carls.flashlight for service TorchQSTileService     ← about 5 s after the kill
```

| Quick settings opened shortly before? | Tap after swipe | Tap → torch on |
|---|---|---|
| no (40 s earlier) | ~3 s | 0.06–0.08 s |
| yes (~10 s earlier) | ~3 s | 1.2–1.5 s |
| yes (~10 s earlier) | ~7 s | 0.05–0.06 s |
