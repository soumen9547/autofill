# Smart Autofill (Android)

A small Android AutofillService starter project. It stores local key/value pairs and offers matching values through Android's Autofill framework.

## Requirements
- Android Studio (Hedgehog or newer recommended)
- JDK 17
- Android SDK Platform 35
- Android phone running Android 8.0+ (tested target: Android 15)

## Open and build
1. Extract this ZIP.
2. Open the `SmartAutofillAndroid` folder in Android Studio.
3. Allow Gradle sync and install missing SDK components if prompted.
4. Connect your Android phone with USB debugging enabled, or use an emulator.
5. Select the `app` run configuration and press Run.
6. In the app, add pairs such as `name` → `Soumen`, then tap **Save values**.
7. Open Android Settings and search for **Autofill service**.
8. Select **Smart Autofill** as the preferred Autofill service.
9. In Chrome, open Settings and search for Autofill. If Chrome offers a setting to use another Autofill service, enable it. The exact wording and availability depend on the Chrome version.

## Important limitations
- Android Autofill generally presents a suggestion when a field is focused; it cannot silently type into every web page without user interaction.
- Matching depends on the website exposing useful field metadata (autofill hints, HTML field names/IDs or hints) to Android.
- This starter uses simple keyword matching. It is not a guaranteed universal form filler.
- Passwords and other sensitive values should not be stored in this basic demo. The data is stored locally in app preferences without encryption.
- The app does not access or upload website data.

## Notes
The app uses Android's built-in AutofillService API. It is not a Chrome extension.


## Build an APK online with GitHub Actions
1. Create a new GitHub repository.
2. Extract this ZIP and upload the contents of the `SmartAutofillAndroid` folder to the repository root (including the hidden `.github` folder).
3. Open the repository's **Actions** tab.
4. Select **Build Smart Autofill APK** and click **Run workflow** (or push to `main`).
5. When the run completes, open it and download the `SmartAutofill-debug-apk` artifact.
6. Extract the downloaded artifact ZIP to get `app-debug.apk`.

This workflow creates a debug APK for testing. A release APK intended for distribution should be signed separately.
