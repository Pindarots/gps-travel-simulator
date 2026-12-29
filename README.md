# GPS Travel Simulator

An Android app for planning and replaying a route visually inside the app.

## Features
- Custom start and destination coordinates
- Walking, cycling and driving profiles
- Adjustable speed multiplier
- Route distance and progress display
- Start, pause, resume and reset

**Important:** Playback is an in-app simulation only. It does not alter Android's device location, inject mock GPS into other apps, or report visits to third-party services.

## Build
Every push to `main` and every manual workflow run builds a debug APK using GitHub Actions.

1. Open the **Actions** tab.
2. Select **Build Android APK**.
3. Open the latest successful run.
4. Download the `gps-travel-simulator-debug-apk` artifact.
5. Extract it and install `app-debug.apk` on your Android device.

The debug APK is intended for personal testing.
