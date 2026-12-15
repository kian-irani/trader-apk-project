# Building from source — Native Android

This is the concise build quickstart. For the full CI, security, device-QA and release acceptance guide, see [BUILD_AND_TEST.md](BUILD_AND_TEST.md).

## Toolchain declared in project configuration

- JDK 17
- Gradle Wrapper 8.14.8 (use the committed Wrapper and checksum)
- Android Gradle Plugin 8.13.0
- Kotlin 2.3.0 / Compose compiler plugin
- compileSdk 36, targetSdk 36, minSdk 26
- Room 2.8.5, DataStore Preferences 1.3.0

See `app/build.gradle`, `build.gradle`, `settings.gradle` and `gradle/wrapper/gradle-wrapper.properties`, plus [ADR-0001](adr/ADR-0001-native-android-architecture.md).

## Build and test

```bash
./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug
./gradlew --no-daemon -PfastCi=false -Proborazzi.test.verify=true testDebugUnitTest lintDebug assembleDebug --stacktrace
```

Windows PowerShell:

```powershell
.\gradlew.bat --no-daemon -PfastCi=true testDebugUnitTest assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. This is a test build, not a production release.

## Validation scripts

```bash
python3 scripts/validate-room-schemas.py
python3 scripts/validate-native-architecture.py
python3 scripts/validate-native-runtime.py
python3 scripts/validate-native-safety.py
python3 scripts/validate-native-quality.py
python3 scripts/validate-android-workflows.py
bash docs/archive/legacy-web/scripts/check-legacy-js-syntax.sh
bash docs/archive/legacy-web/scripts/test-legacy-js.sh
```

Fast mode runs the isolated `TradeEditDialogContentTest` Compose class and `NotificationListenerAccessTest`; every other Compose UI test class is deferred to Heavy. Room migration, backup/restore, MT5 parser/consent and domain/formula tests remain in Fast Gate. Use fastCi=false for the complete UI/Robolectric suite. Legacy JavaScript checks are preserved under docs/archive/legacy-web/ and run from that archive; they are not an app runtime or a roadmap for web feature development. No WebView or JavaScript bridge is packaged in the Android APK.

## Release and signing

A Native Preview is an unsigned Debug/test build unless release metadata explicitly says otherwise. Preview publishing is restricted to immutable `vX.Y.Z-preview.N` tags pointing to the exact verified current main HEAD and requires current-main checks. Production signing is a separate controlled workflow using GitHub Actions Secrets. Never commit keystore files or passwords.
