# Build, Test & CI Guide

> Reviewed: 2026-12-10  
> Canonical platform: Native Android  
> Current source of truth: [STATUS.md](STATUS.md)

## 1. Platform boundary

The Android product is Kotlin + Jetpack Compose. WebView, JavaScript bridge, HTML and PWA are not part of the Android runtime or feature roadmap. Do not add new Android product features to legacy web code. Legacy web files remain only for historical regression or safe retirement.

## 2. Current toolchain baseline

- JDK 17
- Gradle Wrapper 8.14.8
- Android Gradle Plugin 8.13.0
- Kotlin/Compose plugin 2.3.0
- Android SDK 36
- Room schema v7

## 3. Core commands

    # Fast unit, Room migration, backup/restore, MT5 safety and domain tests + Debug APK
    ./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug

    # Full UI/Robolectric suite, lint and Roborazzi verification (Heavy suite only)
    ./gradlew --no-daemon -PfastCi=false -Proborazzi.test.verify=true testDebugUnitTest lintDebug assembleDebug

fastCi defaults to true. Fast mode excludes Compose UI test classes under app/src/test/java/ir/trader/journal/ui; NotificationListenerAccessTest remains included because it protects MT5 notification-access consent. Room migration, backup/restore, parser/import-consent and domain/formula tests remain in Fast Gate. Heavy validation sets fastCi=false and runs the full suite.

Never hand-edit generated Room schema JSON. A Room entity change requires generated snapshot, migration, data-preservation test, backup codec version bump and backward-compatible restore test.

## 4. GitHub Actions gates

Every PR: the stable required check is Android Debug + Room schema. It runs Room, Native safety/runtime/quality and local docs validators, then unit/safety tests and Debug assembly in fast mode. It does not run lint, Roborazzi, CodeQL, dependency review, full UI tests, link checks, GraphQL PR/SHA checks, artwork export or legacy JS suites.

Path-filtered PR checks: actionlint runs only when .github/workflows/** changes; artwork export runs only when assets change; legacy/web regression runs only when legacy/web source or scripts change.

Heavy validation / Heavy gate runs on versioned preview tags, weekly schedule and manual dispatch. It requires the complete Android UI/Robolectric suite, lint, Roborazzi, CodeQL, dependency review, docs links and GraphQL references, artwork, legacy JS and actionlint. Preview publishing requires Heavy gate and Fast Gate success on the exact tagged SHA, and the tag must equal current main.

A queued, skipped, cancelled, in-progress or stale-SHA run is not PASS. CI is not physical-device QA.

## 5. Root-cause-first CI investigation

Inspect the exact head SHA, workflow, run, failed job/step, command and first causal exception. Classify source logic, test expectation/fixture, schema/migration, Gradle/toolchain, dependency/network, permissions, timeout/flakiness or screenshot baseline. Fix the smallest durable root cause and add regression coverage. Never disable a test, weaken an assertion, hand-edit Room snapshots, randomly upgrade versions, blindly clear caches or retry without changing the cause.

## 6. UI, Device QA and Release

Compose tests verify semantics, interactions, state and navigation. Robolectric is automated JVM-side Android behavior, not physical-device QA. Roborazzi baselines must represent an intentionally reviewed visual change. Test Persian RTL, English LTR, mixed bidi financial values, large font scales, empty/loading/error/disabled states and touch target semantics.

Physical TalkBack, font scaling, performance and device-specific behavior require real Android device testing. Preview APKs are unsigned Debug builds unless release metadata explicitly says otherwise. Production signing is owner-controlled and requires Heavy gate on the exact source SHA before accessing signing secrets. A green build does not prove device QA or Play Store readiness.
