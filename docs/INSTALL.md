# Installation

## Current release state

A limited **Native Wellness-only unsigned Debug preview** has been published previously. It is not the complete Life & Trading Assistant product and is not production-signed. Other older Releases include historical Hybrid/WebView previews; they do not represent the current Kotlin/Compose Native application.

A full Native Preview/Release Candidate is not yet approved. Follow the [Releases page](https://github.com/kian-irani/trader-apk-project/releases) and read each release note before installing.

## Requirements

- Android 8.0 (API 26) or newer is the declared minimum SDK.
- Current build target: Android SDK 36.
- Some integrations require separate Android permissions or Health Connect availability.
- Desktop client: not implemented.

## Safe installation

1. Download only from the official [Releases page](https://github.com/kian-irani/trader-apk-project/releases).
2. Confirm that the release explicitly identifies itself as Native and check its feature scope.
3. Verify the published SHA-256 checksum.
4. Review release notes, build type, signing status and permission requirements.
5. Treat unsigned Debug APKs as test builds; do not assume production signing or Play Protect certification.

MT5 Notification Access is optional and requires both Android system access and explicit in-app consent. Do not enable it unless the release notes document the supported notification pipeline and review flow.
