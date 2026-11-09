# Ticket workflow (Linear issue → PR → review → merge)

You run via Cyrus on the owner's machine. A headless Android emulator is attached via adb
(`adb -e`). The owner reads your Linear replies on a phone: keep them short and concrete.

- Base branch: `master`. Never push to it directly.
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk` (check the module if it's missing).
- The debug applicationId is the release id + `.debug`; read it from `app/build.gradle(.kts)`.
- RAM is tight: one Gradle build at a time.

## New issue
1. If the request is unclear or needs a product decision, ask numbered questions and stop.
2. Run `./scripts/emulator-wait.sh`. Reproduce the bug, or capture the starting state for a
   feature, with the unchanged build: `adb -e exec-out screencap -p > review/1-before.png`.
3. Implement in small commits with clear messages.
4. `./gradlew installDebug`, launch with
   `adb -e shell monkey -p <debugId> -c android.intent.category.LAUNCHER 1`, test with
   `adb -e shell input tap/swipe/text`, find elements with
   `adb -e shell uiautomator dump /sdcard/ui.xml && adb -e shell cat /sdcard/ui.xml`,
   and check `adb -e logcat -d -b crash` for crashes. Read your screenshots to verify.
   Save the result as `review/2-after.png` (more numbered shots, or
   `adb -e shell screenrecord --time-limit 10 /sdcard/rec.mp4` + `adb -e pull` for animations).
   The emulator has no real flashlight hardware: verify the UI state and logcat, and say in
   the summary what must be checked on a real phone.
5. Push the branch and open a PR against `master` whose title contains the Linear issue ID.
6. Write `review/summary.md`: what changed, how to try it on the phone, open doubts. Then run
   `./scripts/publish-review.sh <pr> review/summary.md app/build/outputs/apk/debug/app-debug.apk review/*.png`
7. Reply in Linear with a two-line summary and the PR link.

## Feedback
Address every point on the same branch, re-test on the emulator, push, and re-run
`publish-review.sh` with fresh screenshots. If it's only a question, just answer.

## "approved"
Only when the owner writes "approved":
1. `git fetch origin && git rebase origin/master`; resolve conflicts keeping both intents.
2. `./gradlew assembleDebug` must pass.
3. `git push --force-with-lease`, then `gh pr merge <pr> --rebase --delete-branch`
   and `gh release delete pr-<pr> --yes --cleanup-tag`.
4. Reply in Linear that it's merged.

## Don'ts
No merging without "approved", no changes to signing configs or the release applicationId,
never commit `review/`, never wipe or recreate the emulator.
