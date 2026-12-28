# Privacy Policy for TextGuard

Last updated: November 26, 2025

TextGuard is an Android utility that helps you recover text you have typed in other applications.  We respect your privacy and are committed to protecting your personal information.  This policy describes what data we collect, how we use it and the choices you have regarding that data.

## Data collected

When you enable the TextGuard accessibility service, the app listens for **`TYPE_VIEW_TEXT_CHANGED`** events, which are sent by the Android framework when the text of an editable view changes【478606188603097†L762-L764】.  From these events we capture:

- The text you typed into the editable field
- The package name and app name where the text was entered
- A timestamp of when the text was captured

TextGuard does **not** collect any other personal or sensitive data.  It does not access your contacts, location, SMS, call logs or any other system information.

## How we use the data

The captured text snapshots are stored locally in a Room database on your device.  They are used solely to display recent entries in the TextGuard recovery interface so that you can copy them back to your clipboard if needed.  Entries older than 24 hours are automatically deleted by a background cleanup task.

TextGuard never transmits your captured text off of your device.  We do not upload, share or sell any data.  There is no analytics, advertising or remote logging in this application.

## Accessibility service disclosure

Google Play’s policy for apps using the AccessibilityService API requires that apps clearly disclose what data they access and how it will be used【987889784070199†L94-L107】.  TextGuard uses the AccessibilityService API exclusively to monitor changes in editable text fields so that you can recover accidentally lost input.  It does not perform any automated actions or control other apps.  You must explicitly enable the service in the system accessibility settings, and you may disable it at any time.

## Managing your data

You are in control of your data.  To delete all captured text, open the **Settings** screen in TextGuard and choose **Clear history**.  You can disable the accessibility service at any time via **Settings → Accessibility** on your device.  Once the service is disabled, TextGuard will no longer collect any text events.

## Contact

If you have any questions or concerns about this privacy policy or TextGuard’s data practices, please contact the developer through the support channel provided in the app store listing.