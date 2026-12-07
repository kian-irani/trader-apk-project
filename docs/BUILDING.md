# Building from source

## Toolchain declared in project configuration
- JDK 17
- Gradle Wrapper 8.14.8
- Android Gradle Plugin 8.13.0
- Kotlin 2.3.0 / Compose compiler plugin
- compileSdk 36, targetSdk 36, minSdk 26
- Room 2.8.5, DataStore Preferences 1.3.0

See `app/build.gradle`, `build.gradle`, `gradle/wrapper/gradle-wrapper.properties` and [ADR-0001](adr/ADR-0001-native-android-architecture.md).

## Build and test

```bash
./gradlew --no-daemon testDebugUnitTest
./gradlew --no-daemon lintDebug
./gradlew --no-daemon assembleDebug
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug --stacktrace
```

Windows PowerShell:

```powershell
.\gradlew.bat --no-daemon testDebugUnitTest lintDebug assembleDebug --stacktrace
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Validation scripts

```bash
python3 scripts/validate-room-schemas.py
python3 scripts/validate-native-safety.py
bash scripts/check-legacy-js-syntax.sh
bash scripts/test-legacy-js.sh
```

Legacy JavaScript checks protect retained reference assets; they are not evidence that the Native app runs in a WebView.

## Signing
Debug builds use Android debug signing. Production release signing requires the protected Actions secrets and keystore configured for the manual signed-release workflow. Never commit keystore files or passwords. A successful Debug build is not a production-signed release.
