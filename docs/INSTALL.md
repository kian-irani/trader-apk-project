# Installation

## Current release state
There is no public Native Android APK at this time. Existing Releases contain historical Hybrid/WebView previews. Do not install those expecting the current Kotlin/Compose Native feature set.

When a release is labelled **Native Preview**, read its notes first. It will be a debug/test build unless production signing is explicitly documented.

## Requirements
- Android 8.0 (API 26) or newer is the declared minimum SDK.
- Current build target: Android SDK 36.
- Some integrations require separate Android permissions or Health Connect availability.
- Desktop client: not implemented.

## Safe installation
1. Download only from the official [Releases page](https://github.com/kian-irani/trader-apk-project/releases).
2. Confirm that the release is explicitly identified as Native.
3. Verify the published SHA-256 checksum.
4. Review release notes and permission requirements.
5. Install only if signing/build type matches your expectations.

Do not enable MT5 Notification Access in a release that does not document the complete opt-in and review pipeline.
