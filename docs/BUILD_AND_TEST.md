# Build, Test & CI Guide

> Reviewed: 2026-12-08  
> Canonical platform: Native Android  
> Current source of truth: [STATUS.md](STATUS.md)
> Quick local build commands: [BUILDING.md](BUILDING.md)

## 1. Platform boundary

The Android product is Kotlin + Jetpack Compose. WebView, JavaScript bridge, HTML and PWA are not part of the Android runtime or feature roadmap. Do not add new Android product features to legacy web code. Legacy web files may remain temporarily for historical tests or safe retirement only.

## 2. Current toolchain baseline

The currently documented baseline is:
- JDK 17
- Gradle Wrapper 8.14.8 (use the committed wrapper and checksum)
- Android Gradle Plugin 8.13.0
- Kotlin/Compose plugin 2.3.0
- Android SDK 36
- Room schema v5

Always confirm actual versions from the committed Gradle files and ADR before changing this table. Do not copy versions from old Dependabot PRs. Major Gradle, AGP or Kotlin changes must be validated as a coordinated compatibility matrix.

## 3. Local prerequisites

- JDK 17
- Android SDK 36 and required platform/build tools
- Android Studio version compatible with the committed AGP
- Git and network access to configured Gradle repositories

## 4. Core commands

Run from repository root:

```bash
# Unit, domain, repository and Compose/Robolectric tests
./gradlew --no-daemon testDebugUnitTest

# Android lint
./gradlew --no-daemon lintDebug

# Unsigned debug APK
./gradlew --no-daemon assembleDebug

# Standard local quality gate
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug

# Room schema generation/verification (use repository CI task names)
./gradlew --no-daemon tasks --all
```

Use the exact Room preflight/verification task configured in the current workflow; do not hand-edit generated schema JSON. A Room entity change requires:
1. schema version increment where required;
2. generated snapshot from Room/KSP;
3. migration implementation;
4. migration test preserving existing data;
5. backup/restore compatibility tests;
6. update to Features/Architecture/Data Model documentation.

## 5. GitHub Actions gates

Before merge, inspect every required check on the **exact latest PR head SHA**:
- Android Debug + Room schema
- Legacy JS regression + workflow lint (only where repository workflow still runs it; this does not authorize new web feature work)
- CodeQL Java/Kotlin and JavaScript/TypeScript
- Dependency Review (note repository dependency-graph limitations when present)
- Documentation link check
- Artwork export where configured
- Roborazzi render/verify when UI baselines change

A queued, skipped, cancelled, in-progress or stale-SHA run is not PASS. After merge, verify main CI/CodeQL on the merge SHA. Do not merge based on green checks from an earlier commit.

## 6. Root-cause-first CI investigation

For each failure capture:
- exact PR head SHA;
- workflow and Run ID;
- failed Job ID and Step;
- exact command;
- first causal exception/assertion;
- whether later errors are cascading.

Classify the failure: source logic, test expectation/fixture, schema/migration, Gradle config/toolchain, dependency/repository, runner/network/permissions, timeout/flakiness or screenshot baseline.

Then:
1. reproduce the smallest failing test/task;
2. compare the last passing SHA/environment;
3. state a falsifiable root-cause hypothesis;
4. make the smallest durable fix;
5. add regression coverage;
6. rerun the focused test, directly affected checks and exact-head required gates.

Never disable a test, weaken an assertion, hand-edit Room snapshots, randomly upgrade versions, blindly clear caches or retry without changing the cause.

## 7. UI and screenshot validation

- Compose UI tests verify semantics, interactions, state and navigation.
- Robolectric is automated JVM-side Android behavior, not physical-device QA.
- Roborazzi baselines must represent an intentionally reviewed visual change.
- Regenerate a baseline only after comparing the rendered output and documenting why the difference is expected.
- Test Persian RTL, English LTR, mixed bidi financial values, large font scales, empty/loading/error/disabled states and touch target semantics.
- Physical TalkBack, font scaling, performance and device-specific behavior require real Android device testing.

## 8. Device QA checklist

Record device model, Android version, app version/source SHA, permission state and expected/actual outcome. Do not include real broker credentials or private notification text in evidence.

### Reminders
- notification permission grant/deny/revoke;
- exact-alarm permission and inexact fallback;
- reboot, app update, timezone change, DST and Doze;
- Done/Skip/Snooze actions and duplicate scheduling.

### MT5
- grant Android Notification Access and in-app consent independently;
- receive supported MetaTrader notification;
- revoke each gate independently;
- force-stop/restart and verify capture remains off if either gate is disabled;
- duplicate, malformed and unrelated package notifications;
- review/edit/discard/import confirmation and retention behavior.

### Backup / Restore
- SAF export/import;
- correct and incorrect passphrase;
- truncated/corrupt/unsupported backup;
- process death during restore and startup rollback;
- reminder rescheduling and data integrity.

### Accessibility / performance
- Persian RTL and English LTR;
- font scale 1.0x, 1.3x and 1.8x;
- TalkBack navigation and meaningful announcements;
- touch target/reduced motion;
- startup, navigation, scrolling, memory and battery profiling.

## 9. Release safety

- Native Preview is an unsigned Debug/test build unless release metadata explicitly says otherwise.
- Preview publishing must run only from an exact versioned preview tag pointing to the verified current main HEAD.
- Record source SHA, workflow run, artifact URL and SHA-256.
- Published tags/releases are immutable; use a new sequence for every rebuild.
- Production signing is a separate controlled workflow using GitHub Actions Secrets.
- A green build does not prove full product completion, physical-device QA, production signing or Play Store readiness.

## 10. Current known validation checkpoint

See [STATUS.md](STATUS.md) for exact live Run IDs and open PR states. On 2026-12-08 the main Android CI and CodeQL were green on `bd3ddbc60f9c30bc817dc2599e132d18b87c7abe`. PR #178 has a known failing Trading accessibility assertion and must not be merged until fixed. PR #179's Android CI, Dependency Review, Documentation Link Check and Artwork passed at last observation; CodeQL was still running.
