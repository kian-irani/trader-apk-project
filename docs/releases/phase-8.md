# PHASE 08 — Native App-Wide Integration Preview

**Preview series:** `1.0.0-preview.1`  
**GitHub tag:** `v1.0.0-preview.1`  
**Release type:** unsigned Native Android Debug APK for owner testing; not production-signed.

## Included scope

This preview is built from the Native-only Android application on the exact source commit recorded by the release workflow.

- Persian-first RTL Native Android UI using Kotlin and Jetpack Compose.
- Local-first life planner, Today, routines, wellness, personal management and trading journal modules.
- Trading report period filtering, including 7-day and all-history behavior.
- Optional read-only MT5 notification capture with in-app consent and Android Notification Access as separate gates; imported events remain reviewable and no orders are sent or modified.
- Read-only Health Connect sleep import, subject to provider and permission availability.
- Encrypted app backup/restore through Android document picker, including interrupted-restore recovery.
- Shared design-system headers and UI components across the consolidated screens.

## Validation performed by CI

The release workflow runs Room schema validation, Native privacy preflight, legacy syntax/regression guards, Android unit/Compose tests, Android lint and Debug APK assembly before publishing. The exact source commit and APK SHA-256 are recorded in the release metadata and checksum file.

A successful CI build does **not** certify physical-device behavior or production readiness.

## Owner test checklist — Galaxy A53

Please test and report the result for each item:

1. Fresh install, first launch, Persian RTL layout and navigation.
2. Close/reopen the app and reboot the phone; verify local records remain.
3. Create/edit/delete a reminder or planner item; verify notification delivery and behavior after reboot/battery restrictions.
4. Grant and revoke notification permissions; confirm the app explains denied permissions and recovers on returning from Android Settings.
5. MT5: enable in-app consent and Android Notification Access separately; confirm incoming notifications enter the review queue, duplicates are not imported twice, and revoking either gate stops capture. Use redacted/sample notifications only; do not send account IDs or raw private payloads.
6. Health Connect: grant sleep read access, refresh/import, then revoke access; confirm the app handles missing provider/permission without crashing.
7. Backup: export an encrypted backup, restore it into the app, and verify records. Also try a wrong password and a clearly invalid file; no destructive partial restore should occur.
8. Check larger system font, TalkBack if available, keyboard/focus order, touch targets and screen rotation/background resume.

Record device model, Android version, app version, exact steps and a redacted screenshot for defects. Never share passwords, broker credentials, account identifiers or unredacted personal notifications.

## Known limitations and release status

- This APK is an **unsigned Debug preview**, not a production-signed package or Play Store release.
- The owner must complete physical-device acceptance; CI cannot exercise the Galaxy A53, real MT5 notifications, provider-specific Health Connect data, OEM battery policies or TalkBack behavior.
- Production signing, final install/upgrade acceptance and public release remain separate gates.
- MT5 integration is strictly read-only. The app does not open, close or modify broker orders or positions.
- Keep an independent backup of important data before testing restore or uninstalling the app.

## Feedback format

For each test, report: `PASS` / `FAIL` / `NOT TESTED`, steps, expected result, actual result and a redacted screenshot/log where useful.
