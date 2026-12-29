# Mikasa

Android music player and audio streaming engine.

## Play Core In-App Updates (Test Note)

Google Play Core In-App Updates (`com.google.android.play:app-update:2.1.0` & `app-update-ktx:2.1.0`) work **only** when Mikasa is installed from **Google Play** or a **Play Console Internal / Open Testing track**.

- **Sideloaded APKs:** When installed directly from an APK (outside Play Store), Play Core throws `ERROR_APP_NOT_OWNED` / `ERROR_PLAY_STORE_NOT_FOUND` / `ERROR_API_NOT_AVAILABLE`. `MikasaUpdateManager` catches these safely, logs the skip via Timber, and never crashes or blocks the app.
- **Default Flow:** Uses `AppUpdateType.IMMEDIATE` by default, with automatic fallback to `AppUpdateType.FLEXIBLE` (installing automatically via `completeUpdate()` once downloaded).
- **How to Test on Internal Testing Track (`1.0.110` / `versionCode 110`):**
  1. Upload an older signed build (e.g., `versionCode 109`) to Play Console → **Internal testing** and install Mikasa on a test device via the Play Store opt-in link.
  2. Upload the newer signed build (`versionName 1.0.110`, `versionCode 110`) to the same **Internal testing** track and roll it out.
  3. Re-open Mikasa on the device (without manually updating in Play Store): the native Play Store Immediate update prompt will appear automatically on launch/resume.
  4. Cancelling the prompt logs the cancellation and re-prompts once without permanently locking the app.
