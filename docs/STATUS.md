# Project status

**Last verified:** 2026-12-07  
**Canonical integration branch:** `main`  
**Last verified main SHA:** `5f905a65065e82fb615a1fffa6c1b7e507af4d78`  
**Active implementation PR:** none

> This is the single source of truth for current implementation status. Source, tests and exact-head GitHub Actions are the evidence; older handoffs are historical.

## Product state

- Product: **Life & Trading Assistant**, Persian-first Native Android.
- Stack: Kotlin, Jetpack Compose, Room, DataStore, Android SDK 36, min SDK 26, JDK 17, Gradle Wrapper 8.14.8.
- Local/offline-first; no INTERNET permission, accounts, tracking, analytics or cloud SDKs.
- MT5 is read-only and opt-in. No broker credentials and no order placement, modification or closing.
- Monetary position sizing remains disabled until valid account and instrument contract metadata exist.
- No Native public preview, production-signed APK, Play Store release or physical-device QA is claimed.

## Native milestones

| Milestone | Status | Evidence / boundary |
|---|---|---|
| NATIVE-01…09 | DONE / integrated | NATIVE-09 merged through PR #75 |
| NATIVE-10 | IN PROGRESS — draft PR #90 | Parser and Room inbox foundation; listener remains disabled until consent, review/edit/discard and privacy gates pass |
| NATIVE-11 | OPEN | Unified versioned backup/restore across every Room table and DataStore |
| NATIVE-12 | OPEN | Validated analytics and reports |
| NATIVE-13 | OPEN | Security, accessibility, performance and device QA |
| NATIVE-14 | OPEN | Retire WebView/runtime only after Native parity |
| NATIVE-15 | OPEN | Native RC and verified release process |

## UX redesign milestones

UX-00…UX-07 are sequenced before NATIVE-10…15. Existing NATIVE definitions and acceptance criteria remain unchanged.

| Milestone | Status | Scope |
|---|---|---|
| UX-00 | IN PROGRESS — PRs #91, #92, #93 and #95 merged | Source audit, native window/splash foundation, root/docs cleanup, bundled licensed Vazirmatn/Inter typography and Compose screenshot capture workflow are integrated. Committed golden PNG baselines/diff verification, HardcodedText lint, static-analysis/architecture gates and visual QA remain open. |
| UX-01 | NEXT | Semantic Light/Dark/AMOLED design system, typography, formatters, shared components, motion and UI Gallery |
| UX-02 | OPEN | Module registry, dependency handling, typed settings registry and native searchable Settings |
| UX-03 | OPEN | Splash, skippable onboarding, permissions center and fail-closed MT helper |
| UX-04 | OPEN | Module-generated navigation and bento dashboard |
| UX-05 | OPEN | Trade entry, Journal and Analytics UI |
| UX-06 | OPEN | 24-hour Planner and lifestyle modules |
| UX-07 | OPEN | Accessibility, RTL, performance, motion and rendered visual QA |

## Merged UX-00 scope

- PR [#91](https://github.com/kian-irani/trader-apk-project/pull/91), squash merge `a4d98aa24d92b9c161899fbe97a605711dfce32f`: source audit P1–P16, AndroidX SplashScreen + Material 3 DayNight, localized launcher label, API-26-safe system bars, edge-to-edge and root/docs cleanup.
- PR [#92](https://github.com/kian-irani/trader-apk-project/pull/92), squash merge `66f7c1ea59064052f0c4e8f3078fd56642788319`: synchronized STATUS, PLAN and MASTER_ROADMAP with actual merged state and validation evidence.
- PR [#93](https://github.com/kian-irani/trader-apk-project/pull/93), squash merge `c3417f1b6afb5206cf66c76442ae7b385ff11ba9`: bundled Vazirmatn Regular/Medium/SemiBold/Bold and Inter Variable; full SIL OFL 1.1 texts; Compose typography and Settings attribution. No runtime network/font provider or new permission.
- PR [#95](https://github.com/kian-irani/trader-apk-project/pull/95), squash merge `5f905a65065e82fb615a1fffa6c1b7e507af4d78`: Roborazzi 1.60.0, Robolectric Native Graphics tests for Persian onboarding/light and Settings/dark, debug-only host Activity, workflow to record and upload real PNG renders, and workflow-validator coverage.

## Validation evidence

PR #91 exact-head Android Debug + Room, legacy JS/workflow lint, documentation links, artwork export, Dependency Review and both CodeQL analyses passed. Post-merge Android CI, CodeQL and docs link checks on its main merge SHA passed.

PR #92 post-merge main runs passed:
- Android CI [47857362835](https://github.com/kian-irani/trader-apk-project/actions/runs/47857362835)
- CodeQL [47857362839](https://github.com/kian-irani/trader-apk-project/actions/runs/47857362839)
- Documentation Link Check [47857362986](https://github.com/kian-irani/trader-apk-project/actions/runs/47857362986)

PR #93 exact-head Android CI, Room schema, documentation links, Dependency Review, artwork export and CodeQL passed. PR #95 exact-head checks all passed:
- Android CI [47863326868](https://github.com/kian-irani/trader-apk-project/actions/runs/47863326868)
- CodeQL [47863327539](https://github.com/kian-irani/trader-apk-project/actions/runs/47863327539)
- Documentation Link Check [47863327089](https://github.com/kian-irani/trader-apk-project/actions/runs/47863327089)
- Dependency Review [47863327546](https://github.com/kian-irani/trader-apk-project/actions/runs/47863327546)
- Screenshot recording [47863309858](https://github.com/kian-irani/trader-apk-project/actions/runs/47863309858) — two real PNG renders uploaded as a review artifact.

Post-merge Android CI and CodeQL for main SHA `5f905a65065e82fb615a1fffa6c1b7e507af4d78` were still running at the last check. Do not mark post-merge integration verified until both complete successfully.

## Remaining UX-00 acceptance

- Commit reviewed golden PNG baselines for onboarding/light and Settings/dark; enable deterministic pixel-diff verification in CI only after those files are committed.
- Add HardcodedText lint error and static-analysis/architecture gates.
- Complete visual QA for RTL, font scaling, system bars, light/dark/AMOLED modes, accessibility and edge cases.

## Screenshot workflow

- Tests: `app/src/test/java/ir/trader/journal/ui/NativeScreenshotsTest.kt`.
- Host Activity is declared only in `app/src/debug/AndroidManifest.xml`; `debugCompileOnly` exposes its class to lint without packaging it into release.
- Capture workflow: `.github/workflows/screenshot-record.yml`.
- Local recording command: `./gradlew --no-daemon :app:recordRoborazziDebug --stacktrace`.
- The workflow uploads PNGs as a short-lived review artifact. These are rendered screenshots, not committed golden baselines yet.

## Repository documentation policy

- `docs/STATUS.md`: only current status source.
- `docs/PLAN.md`: detailed execution checklist and acceptance criteria.
- `docs/MASTER_ROADMAP.md`: product scope, milestones and sequencing.
- `docs/DECISIONS.md`: durable architecture and product decisions.
- `docs/STRUCTURE.md`: root allowlist and documentation taxonomy.
- Long-form plans, policies, guides and release records belong under `docs/`; active workflows belong only in `.github/workflows/`.
- `docs/PROJECT_STATUS.md` is a compatibility pointer, not a second status source.

## Safety and preview gates

- Remove duplicate boot-rescheduling ownership and prove reminder scheduling idempotent.
- Verify exact-alarm permission and visible WorkManager/inexact fallback behavior.
- Deliver unified, versioned, checksummed backup/restore for all Room tables and DataStore, with dry-run preview and migration tests.
- Keep MT5 listener disabled until consent, redaction, retention, deduplication and review/delete controls are complete.
- Preserve all Room data with tested migrations; never hand-edit generated schema JSON.
- Keep font binaries and their OFL texts together with in-app attribution.
- Generate truthful Compose screenshot renders; do not label vector concepts as screenshots.

## Needs-User

- Enable a `main` branch ruleset requiring pull requests and stable CI checks; the connected GitHub integration cannot change repository Administration settings.
- Install a future Native Debug build on the Samsung Galaxy A53 and perform physical-device QA: RTL, font scaling, persistence, Health Connect consent/revocation, alarms, Doze, reboot, timezone, accessibility and performance.
- Apply repository Description, Topics, social preview upload and Pages source/deployment settings; see `docs/REPOSITORY_PROFILE.md`.
- Add production signing secrets only when a production-signed release is intentionally prepared.
- Configure a public privacy policy URL before any production Health Connect release.

## Next actions

1. Refresh post-merge Android CI and CodeQL for main SHA `5f905a65065e82fb615a1fffa6c1b7e507af4d78`.
2. Commit reviewed golden PNG baselines and enable the Roborazzi verify gate in CI.
3. Add HardcodedText lint and static-analysis/architecture gates.
4. Complete UX-00 visual QA, then start UX-01.
5. Keep PR #90 and the MT5 notification listener fail-closed until consent and privacy gates pass.
