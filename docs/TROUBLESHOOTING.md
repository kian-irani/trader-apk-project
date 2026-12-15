# Troubleshooting

## I cannot find the full Native APK in Releases

Only a limited Wellness-only unsigned Native Debug preview has been published. It is not the full product. Older releases may be legacy Hybrid/WebView builds; check the release notes and SHA-256 before installing.

## Gradle cannot find Java

Install JDK 17, set `JAVA_HOME` and confirm with `java -version`.

## Android SDK 36 is missing

Install Android SDK Platform 36 and matching build tools through Android Studio SDK Manager or `sdkmanager`.

## Gradle wrapper permission denied (Linux/macOS)

Run `chmod +x gradlew`, then retry the documented Gradle command.

## A Compose UI test is not present in the Fast Gate report

Fast Gate runs only `TradeEditDialogContentTest` from the Compose UI package, plus `NotificationListenerAccessTest` for MT5 consent. Other Compose UI/Robolectric classes are intentionally executed by Heavy validation (`fastCi=false`). A green Fast Gate therefore proves the focused content tests and the configured fast suite, not the complete UI suite.

## Tests fail after changing Room entities

Do not hand-edit schema JSON. Regenerate Room snapshots, inspect the diff and add migration tests before committing. See [BUILD_AND_TEST.md](BUILD_AND_TEST.md).

## Reminders are delayed

Android may defer alarms due to battery optimization, exact-alarm special access or vendor background restrictions. Check notification permission, exact-alarm access and device battery settings.

## Health Connect sleep import is empty

Confirm Health Connect is available, READ_SLEEP permission is granted and the provider contains recent sleep sessions. Only data synced to Health Connect can be imported; the app does not read other health apps directly.

## MT5 notifications are not imported

Check both Android Notification Access and the in-app Auto Journal consent. The Native listener accepts only supported MetaTrader 4/5 package IDs and recognized notification formats. Unsupported/malformed messages are not guessed into trades. Verify the event appears in the pending review inbox; trade import requires explicit confirmation. Physical-device permission/restart and broker-format QA remain in progress.
