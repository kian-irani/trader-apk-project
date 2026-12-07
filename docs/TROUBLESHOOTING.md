# Troubleshooting

## No Native APK appears in Releases
Expected until a Native Preview is published. Historical APKs are legacy Hybrid/WebView builds.

## Gradle cannot find Java
Install JDK 17, set `JAVA_HOME` and confirm with `java -version`.

## Android SDK 36 is missing
Install Android SDK Platform 36 and matching build tools through Android Studio SDK Manager or `sdkmanager`.

## Gradle wrapper permission denied (Linux/macOS)
Run `chmod +x gradlew`, then retry the documented Gradle command.

## Tests fail after changing Room entities
Do not hand-edit schema JSON. Regenerate Room snapshots, inspect the diff and add migration tests before committing.

## Reminders are delayed
Android may defer alarms due to battery optimization, exact-alarm special access or vendor background restrictions. Check notification permission, exact-alarm access and device battery settings.

## Health Connect sleep import is empty
Confirm Health Connect is available, READ_SLEEP permission is granted and the provider contains recent sleep sessions.

## MT5 notifications are not imported
Expected in the current Native app. The NotificationListener service is disabled pending completion of the safe pipeline.
