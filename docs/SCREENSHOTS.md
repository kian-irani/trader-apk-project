# Screenshots and UI previews

## Current assets
The `docs/screenshots/*-preview.svg` files are hand-authored vector previews derived from actual Native Compose screen names and labels in source. They are **not screenshots captured from an emulator or physical device**. They contain no real personal, health or trading data.

## Capture real screenshots later
1. Build the Native Debug APK using [BUILDING.md](BUILDING.md).
2. Install it on an emulator or test device.
3. Use synthetic demo records only; never use real account, health or trade records.
4. Capture each screen with Android screenshot tooling, for example:

```bash
adb exec-out screencap -p > docs/screenshots/device-capture.png
```

5. Record device model, Android version, build SHA and whether capture is emulator or physical device.
6. Replace preview assets only after the actual screen exists and has been visually reviewed.

Do not describe a mockup as an app screenshot. Do not fabricate screens for unimplemented features. Dark/light captures should only be published if both themes are implemented and captured.
