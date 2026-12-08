# Life & Trading Assistant — Native Debug Preview

This GitHub Release is a **Native Android Debug preview for testing**, not a production release.

## What this build represents

- Built from the exact current `main` commit recorded in the attached `BUILD-METADATA.txt`.
- Published only after the repository's required main CI checks, CodeQL, Native architecture/runtime/privacy/quality preflights, JavaScript regression suites, Android unit/Compose tests, Android lint and Roborazzi screenshot verification pass.
- Includes the Native Android runtime. Legacy Web/PWA source code in the repository is not packaged into the Android APK.

## Important limits

- This APK is **not production-signed**. It is not a Play Store release and does not establish production signing readiness.
- Automated CI does not equal physical-device QA. Installation, upgrade, process-death recovery, notification permission/revocation, Health Connect behavior, accessibility/TalkBack and battery/background behavior must be recorded separately on representative devices.
- Do not use a preview as the sole record for live trading decisions. Keep independent backups of important local data before installing, replacing or uninstalling test builds.
- A feature being present in the APK does not mean its release-readiness gates have all passed. See the project roadmap and open acceptance criteria.

## Verify the APK

Use the attached `SHA256SUMS` to verify the APK before installation. `BUILD-METADATA.txt` records the source commit, version, workflow run and artifact checksum.

## Feedback

Report reproducible defects with the exact app version, device model, Android version and steps to reproduce. Never attach credentials, private trading notifications, account identifiers or unredacted personal data.
