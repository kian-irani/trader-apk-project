# Screenshots and UI previews

## Current assets
The `docs/screenshots/*-preview.svg` files are hand-authored vector previews derived from actual Native Compose screen names and labels in source. They are **not screenshots captured from an emulator or physical device**. They contain no real personal, health or trading data.

## Asset audit — 2026-12-14

- The SVG files ending in -preview.svg are manually authored UI illustrations, not device captures.
- The legacy PNG files today.png, journal.png and mt5.png do not have a verified Native Compose/emulator/physical-device provenance record in this document. Treat them as legacy reference assets, not as evidence of the current Native UI; do not describe or link them as current app screenshots until their source and screen generation are verified.
- The only currently documented native render evidence is the two Roborazzi/Robolectric captures listed below. They are not device QA and are not committed pixel-diff baselines.
- After the audit, either remove obsolete references, move legacy files under an explicitly named archive path, or regenerate the needed product visuals from current Native screens. Keep the original files until all README, landing-page and workflow references are checked.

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


## Export the PNG set

Run `python3 scripts/generate-screenshots.py --out docs/screenshots/renders` after installing CairoSVG to export the vector previews at 1080×2340 (phone aspect ratio) and 1920×1080 (desktop concept). These remain illustrative mockups, not screenshots captured from a device. For the complete brand PNG export set, run `python3 scripts/render-artwork.py --out artwork-export`; the workflow `.github/workflows/artwork-export.yml` can also produce a downloadable export artifact.


## Native Compose render evidence

Two real Compose UI renders were captured by the Roborazzi/Robolectric Native Graphics test suite:

- `onboardingPersianLight` — Persian onboarding, Light theme.
- `settingsPersianDark` — Persian Settings, Dark theme.

**Provenance:** screenshot-record workflow run [47863309858](https://github.com/kian-irani/trader-apk-project/actions/runs/47863309858), source commit `61eaafa9b2f024abc86a57fda3fdf5f1e825c364`, artifact `Native-Compose-Screenshot-Baselines` (artifact ID `16079129428`; SHA-256 `6b8a30fdf38fef926b4f6b0199891ce6dfa61fbba2860dcb8f35cc666c480812`). The artifact contains the two PNG renders and expires according to GitHub's artifact-retention policy.

These are genuine Compose renders produced in JVM/Robolectric Native Graphics—not emulator screenshots and not physical-device captures. They use default/synthetic settings and contain no user records. They are review evidence only: they are **not committed golden baselines**, and deterministic pixel-diff verification is not enabled yet.

### Initial visual review

- Persian glyph rendering and RTL alignment are visible in both themes; bundled typography is being applied.
- The current onboarding still presents timezone, symbol, language, unit and module choices in a long form.
- Settings is also a vertically stacked form; grouping, search, progressive disclosure and instant-apply behavior remain UX redesign work.
- These renders establish a reproducible technical capture path, not visual acceptance of the final product design.

Do not promote these two images to permanent golden baselines until the UX-01 design-system and UX-02 Settings redesign have stabilized the screens. Capture and review the new screen states first, then commit a deliberately versioned golden set and enable pixel-diff verification.
