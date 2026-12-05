# Build and Test Baseline

## Repository baseline reviewed
- Android app: Java + WebView.
- UI asset: app/src/main/assets/index.html.
- MT5 parser: app/src/main/assets/mt.js.
- Parser tests: tests/mt.js.
- Android shell: MainActivity.java, MtListener.java, Alarms.java, Notes.java.
- Workflows: android-build.yml and build.yml.

## Known commands
- Parser tests: node tests/mt.js
- Debug APK: gradle --no-daemon clean assembleDebug
- Release APK: gradle :app:assembleRelease (requires signing configuration and secure Actions secrets).

## Previously observed Actions state (2026-12-05)
- Debug workflow run 47553665967 completed successfully and produced a Debug APK artifact.
- Release workflow run 47553665930 failed at Restore signing key because KEYSTORE_B64 was missing.
- This is historical evidence only. Re-run the workflow after relevant changes before claiming current success.

## Test policy
- Never claim a test passed unless its output or successful Actions run is available.
- Run parser tests for every parser change.
- Run Android Debug build for Android/asset integration changes.
- Release signing must remain separate from Debug and must not require secrets for local/debug validation.
- Never commit a keystore, password, token, or encoded signing key.
- UI source review is valid for implementation planning; device/emulator rendering is an additional QA layer, not a prerequisite for continuing code work.
