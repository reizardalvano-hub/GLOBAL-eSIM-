# GLOBAL eSIM Android — Prototype 0.1.0

Android starter app built with Kotlin + Jetpack Compose.

## Current scope
- White / sky-blue dashboard
- Demo plan catalogue (illustrative prices and allowances only)
- Network diagnostics guidance screen
- Account preview screen
- GitHub Actions workflow to build a debug APK

## Important limitations
This is a **UI prototype**, not a live eSIM service. It does not issue eSIM profiles, create cellular coverage, activate plans, process payments, or read the phone's live network/eSIM state. The displayed plan data and prices are examples only. Real eSIM activation and data require a contracted provider/aggregator, production API integration, supported device provisioning, and paid provider service.

No provider API keys or payment credentials belong in this Android app. Keep secrets on a secured backend.

## Build in GitHub
1. Upload the contents of this folder to the root of your GitHub repository (not the ZIP file itself).
2. Push/commit the files to the `main` branch.
3. Open the repository's **Actions** tab.
4. Select **Build GLOBAL eSIM APK** and choose **Run workflow**, or let it run after a push.
5. When the workflow finishes successfully, open the run and download the `GLOBAL-ESIM-debug-apk` artifact.
6. Extract the downloaded artifact to get `app-debug.apk`.

## Build locally
Requirements: JDK 17 and Gradle 8.9.
Run:
```bash
gradle :app:assembleDebug
```
APK output:
`app/build/outputs/apk/debug/app-debug.apk`

A debug APK is for testing. A release build needs a protected signing key and a separate release configuration.
