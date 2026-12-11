# Data safety answers: Torch 1.2 (versionCode 3)

Based on `store/play-console/inventory.md`. Must match `store/legal/privacy.md` / `store/legal/privacy.de.md`.

## Data collection and security

| Question | Answer | Reason |
|---|---|---|
| Does your app collect or share any of the required user data types? | **No** | No INTERNET permission (`AndroidManifest.xml`), no network code, no SDKs that collect data (`app/build.gradle:42-58`). Settings stay in SharedPreferences on the device (`FlashlightSettings.kt`, `BrightnessLevelStorage.kt`). |

Answering "No" skips the remaining sections (data types, encryption in transit, deletion requests).
They don't apply: with no data leaving the device, there's nothing to encrypt in transit or delete on a server.

## Possible readings to be aware of

- **Android backup:** `allowBackup=true`, so settings may be in the user's Google backup. It's
  handled by Android/Google, and the developer can't access it, so I read it as not collected by the app.
  Google's guidance doesn't say so explicitly. The privacy policy describes the backup openly, so the two match either way.
- **Privacy policy link:** opens carls.dev in the browser (self-hosted, no data collected, no analytics). That's the user's browser visiting a website, not the app sending data.
- **Other About links:** source code (GitHub) and developer website (carls.dev) open in the browser, same reasoning as the privacy policy link.
- **Feedback emails:** sent from the user's own mail app, outside Torch. The draft is prefilled with app version, device model and Android version, which the user sees and can delete; nothing leaves the device unless they send it. Not app data collection;
  covered in the privacy policy only.
- **Digital assistant role:** Torch handles `ACTION_ASSIST` but doesn't read any assist extras
  (`AssistActivity.kt`), so it receives no screen content or audio.

## Other Console fields

- Privacy policy URL: `https://carls.dev/apps/torch/privacy` (publish `store/legal/privacy.md` there; must match `url_privacy` in `strings.xml`).
- Ads: **No ads.**
- App access: **All functionality is available without special access** (no login).
- Target audience: your choice. Picking "all ages" brings in the Families policy; 13+ or 18+ is simpler for a utility.
- Content rating questionnaire: utility, no user content, no sharing of location, no purchases.
