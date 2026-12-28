# TextGuard

TextGuard is a lightweight Android utility that helps you recover text you’ve typed in other apps.  It runs an accessibility service in the background and saves snapshots of your input so you can copy them back later if the original app crashes or clears the field.  All data remains on your device and entries are automatically purged after 24 hours.

## Features

- **System‑wide input monitoring** – Listens for `TYPE_VIEW_TEXT_CHANGED` accessibility events from editable fields to capture what you type across apps【478606188603097†L762-L764】.  Only editable fields (such as `EditText`) are observed to avoid processing unrelated events.
- **Local snapshot storage** – Stores text, app name, package name, timestamp, and character count in a Room database.  Entries older than 24 hours are removed by a periodic background worker.
- **Recovery interface** – Presents a clean list of recent text snapshots with the originating app’s icon, a preview of the text, the timestamp, and a copy button.  Tap the copy icon to copy the full text to your clipboard.
- **Accessibility friendly** – Declares an accessibility service in the manifest and configuration XML.  The service subscribes only to text change events and retrieves window content when necessary【478606188603097†L762-L764】.  Users must explicitly enable the service in system settings; TextGuard provides a friendly onboarding flow and settings screen.
- **Privacy conscious** – According to Google’s accessibility API policy, apps using the AccessibilityService API must clearly disclose what data they collect and how it is used【987889784070199†L94-L107】.  TextGuard explains its purpose on first launch, stores data locally, and never transmits captured text off‑device (see [PRIVACY_POLICY.md](PRIVACY_POLICY.md)).

## Requirements

- **Android version**: Minimum SDK 26 (Android 8.0).  Target SDK 34 (Android 14).
- **Development tooling**: Android Studio Giraffe or later with Kotlin support, or the Android command‑line tools.  Android Gradle plugin 8.2.0 is recommended to build against API 34.

## Building

1. Install Android Studio or download the [command‑line tools](https://developer.android.com/studio) and ensure the Android SDK for API 34 is available.
2. Clone or download this repository.
3. A keystore for signing release builds has been generated and stored in `app/text_guard_key.jks`.  Use the following credentials:
   - **Store password:** `textguardpassword`
   - **Key alias:** `textguard`
   - **Key password:** `textguardpassword`
   Keep this keystore secure and do not redistribute it.
4. From the project root, generate the Gradle wrapper (if the `gradle/wrapper` JAR is missing):

   ```bash
   gradle wrapper --gradle-version 8.2
   ```

5. Build a release APK using the wrapper:

   ```bash
   ./gradlew assembleRelease
   ```

   The signed APK will be output to `app/build/outputs/apk/release/app-release.apk`.

## Usage

1. Install the `app-release.apk` on your Android device.
2. Open **TextGuard**.  The app will prompt you to enable its accessibility service.  Tap the settings button (floating action button) and follow the system instructions to toggle **TextGuard** on in the accessibility settings.
3. Once enabled, TextGuard monitors your typing in editable fields across other apps.  It silently stores snapshots in a local database.
4. To recover text, open TextGuard.  The main screen lists snapshots from the last 24 hours.  Tap the copy icon to copy the full text to your clipboard.  You can paste it back into the original app or anywhere else.
5. Use the Settings screen to clear history or to revisit the accessibility settings.

Below is a conceptual screenshot of the recovery interface:

![TextGuard recovery screen](screenshots/app_screen.png)
