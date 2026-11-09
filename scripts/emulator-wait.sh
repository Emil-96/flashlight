#!/usr/bin/env bash
# Makes sure the headless emulator is running and fully booted, then wakes and unlocks it.
# Starts the systemd user service if no emulator is connected.
set -euo pipefail

TIMEOUT="${EMULATOR_BOOT_TIMEOUT:-300}"

has_emulator() { adb devices | grep -q '^emulator-[0-9]*[[:space:]]*device$'; }

if ! has_emulator; then
  echo "No emulator connected; starting android-emulator.service"
  systemctl --user start android-emulator.service || true
fi

echo "Waiting for the emulator to boot (max ${TIMEOUT}s)..."
end=$((SECONDS + TIMEOUT))
until has_emulator && [ "$(adb -e shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do
  if (( SECONDS > end )); then
    echo "Emulator did not boot in time." >&2
    adb devices >&2
    exit 1
  fi
  sleep 3
done

# Wake and unlock (no PIN on the test AVD), keep the screen on while charging.
adb -e shell input keyevent KEYCODE_WAKEUP
adb -e shell wm dismiss-keyguard >/dev/null 2>&1 || adb -e shell input keyevent 82
adb -e shell svc power stayon true

echo "Emulator ready: $(adb -e shell getprop ro.product.model | tr -d '\r'), Android $(adb -e shell getprop ro.build.version.release | tr -d '\r')"
