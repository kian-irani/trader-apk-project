# Build, Test & CI Guide

> Reviewed: 2026-12-14  
> Canonical platform: Native Android  
> Current source of truth: [STATUS.md](STATUS.md)
> Quick local build commands: [BUILDING.md](BUILDING.md)

## 1. Platform boundary

The Android product is Kotlin + Jetpack Compose and remains local-first/offline-first. Network access, cloud sync and analytics are prohibited in the offline build. WebView, JavaScript bridge, HTML and PWA are not part of the Android runtime or feature roadmap. Do not add new Android product features to legacy web code. The former Web/PWA source, Android asset mirror and Node.js regression suites are preserved under docs/archive/legacy-web/; they are not part of Android packaging or runtime.

## 2. Current toolchain baseline

The currently documented baseline is:
- JDK 17
- Gradle Wrapper 8.14.8 (use the committed wrapper and checksum)
- Android Gradle Plugin 8.13.0
- Kotlin/Compose plugin 2.3.0
- Android SDK 36
- Room schema v15 (generated snapshot; never edit by hand)
- Full-app backup codec v12 (backward decode coverage for v1–v11)

These are the M3-M4 candidate-branch versions, not yet the merged main baseline. The previous candidate CI attempt failed in the repository-showcase check because the merge-base validator still required the prior README version strings. The validator expectations have since been aligned to the candidate versions. The updated exact-head gate must complete before compilation, unit tests, or Room snapshot validation can be reported as passed.

Always confirm actual versions from the committed Gradle files and ADR before changing this table. Do not copy versions from old Dependabot PRs. Major Gradle, AGP or Kotlin changes must be validated as a coordinated compatibility matrix.

## 3. Local prerequisites

- JDK 17
- Android SDK 36 and required platform/build tools
- Android Studio version compatible with the committed AGP
- Git and network access to configured Gradle repositories

## 4. Core commands

Run from repository root:

```bash
# Fast unit, Room migration, backup/restore, MT5 safety and domain tests + Debug APK
./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug

# Full UI/Robolectric suite, lint and Roborazzi verification (Heavy suite only)
./gradlew --no-daemon -PfastCi=false -Proborazzi.test.verify=true testDebugUnitTest lintDebug assembleDebug

# Room schema generation/verification (use repository CI task names)
./gradlew --no-daemon tasks --all
```

fastCi defaults to true. Fast mode excludes Compose UI test classes under app/src/test/java/ir/trader/journal/ui; NotificationListenerAccessTest remains included because it protects MT5 notification-access consent. Room migration, backup/restore, parser/import-consent and domain/formula tests remain in Fast Gate. Heavy validation sets fastCi=false and runs the full suite.

Use the exact Room preflight/verification task configured in the current workflow; do not hand-edit generated schema JSON. A Room entity change requires:
1. schema version increment where required;
2. generated snapshot from Room/KSP;
3. migration implementation;
4. migration test preserving existing data;
5. backup/restore compatibility tests;
6. update to Features/Architecture/Data Model documentation.

## 5. GitHub Actions gates

**Every PR:** the stable required check is Android Debug + Room schema. It runs Room, Native safety/runtime/quality and local docs validators, then unit/safety tests and Debug assembly in fast mode. It does not run lint, Roborazzi, CodeQL, dependency review, full UI tests, link checks, GraphQL PR/SHA checks, artwork export or legacy JS suites.

**Path-filtered PR checks:** Workflow lint runs when .github/workflows/**, app/build.gradle or CI policy scripts change; it validates Fast/Heavy/release policy, runs `node --test scripts/branch-cleanup-policy.test.cjs`, then runs actionlint. Artwork export runs only when assets change; the path-filtered Legacy archive regression workflow runs only when docs/archive/legacy-web/** changes; it executes the preserved syntax check and all ten archived Node.js suites.

**Heavy validation:** Heavy validation / Heavy gate runs on versioned preview tags, weekly schedule and manual dispatch. It requires the complete Android UI/Robolectric suite, lint, Roborazzi, CodeQL, dependency review, docs links and GraphQL references, artwork, archived legacy JS regression and actionlint. Preview publishing requires Heavy gate and Fast Gate success on the exact tagged SHA, and the tag must equal current main. Production signing and phase previews also require Heavy gate on the exact source SHA before accessing secrets or publishing.

A queued, skipped, cancelled, in-progress or stale-SHA run is not PASS. After merge, verify main CI on the merge SHA. CI is not physical-device QA.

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

## 10. Current validation checkpoint

[STATUS.md](STATUS.md) is the canonical current-state handoff. Always query GitHub for the current main commit, open PRs and exact-head checks before making a merge decision. Do not copy SHA, Run ID or stale PR inventories into this living guide. A check is PASS only when its conclusion is successful on the exact current PR head.
