# Project status

**Last integrated implementation SHA:** `eed383536924105e950590601306472203516675`  
**Canonical integration branch:** `main`  
**Last verified post-merge SHA:** `eed383536924105e950590601306472203516675`  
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
| NATIVE-10 | IN PROGRESS — branch `feat/native-10-mt5-inbox-foundation` | Strict parser and bounded/idempotent Room v4 inbox foundation; NotificationListenerService and manifest registration are intentionally excluded until review/edit/import and consent/revocation gates pass |
| NATIVE-11 | OPEN | Unified versioned backup/restore across every Room table and DataStore |
| NATIVE-12 | OPEN | Validated analytics and reports |
| NATIVE-13 | OPEN | Security, accessibility, performance and device QA |
| NATIVE-14 | OPEN | Retire WebView/runtime only after Native parity |
| NATIVE-15 | OPEN | Native RC and verified release process |

## UX redesign milestones

UX-00…UX-07 are sequenced before NATIVE-10…15. Existing NATIVE definitions and acceptance criteria remain unchanged.

| Milestone | Status | Scope |
|---|---|---|
| UX-00 | IN PROGRESS — PRs #91/#92/#93/#95/#96/#97/#101 merged | Source audit, native window/splash foundation, root/docs cleanup, licensed local fonts, Compose screenshot capture with committed golden PNGs and CI pixel-diff verification, HardcodedText lint error, architecture dependency gate and protected broadcast validation. Final visual QA remains open. |
| UX-01 | NEXT | Semantic Light/Dark/AMOLED design system, typography, formatters, shared components, motion and UI Gallery |
| UX-02 | OPEN | Module registry, dependency handling, typed settings registry and native searchable Settings |
| UX-03 | OPEN | Splash, skippable onboarding, permissions center and fail-closed MT helper |
| UX-04 | OPEN | Module-generated navigation and bento dashboard |
| UX-05 | OPEN | Trade entry, Journal and Analytics UI |
| UX-06 | OPEN | 24-hour Planner and lifestyle modules |
| UX-07 | OPEN | Accessibility, RTL, performance, motion and rendered visual QA |

## Merged UX-00 scope

- PR [#91](https://github.com/kian-irani/trader-apk-project/pull/91), squash merge `a4d98aa24d92b9c161899fbe97a605711dfce32f`: source audit P1–P16, AndroidX SplashScreen + Material 3 DayNight, localized launcher label, API-26-safe system bars, edge-to-edge and root/docs cleanup.
- PR [#92](https://github.com/kian-irani/trader-apk-project/pull/92), squash merge `66f7c1ea59064052f0c4e8f3078fd56642788319`: synchronized STATUS, PLAN and MASTER_ROADMAP.
- PR [#93](https://github.com/kian-irani/trader-apk-project/pull/93), squash merge `c3417f1b6afb5206cf66c76442ae7b385ff11ba9`: bundled Vazirmatn Regular/Medium/SemiBold/Bold and Inter Variable; full SIL OFL 1.1 texts; Compose typography and Settings attribution.
- PR [#95](https://github.com/kian-irani/trader-apk-project/pull/95), squash merge `5f905a65065e82fb615a1fffa6c1b7e507af4d78`: Roborazzi 1.60.0, Robolectric Native Graphics screenshot tests for Persian onboarding/light and Settings/dark, debug-only host Activity and screenshot capture workflow.
- PR [#96](https://github.com/kian-irani/trader-apk-project/pull/96), squash merge `5c4389e29edaced988f67960dc5276cfb7a43b34`: synchronized status, roadmap and build/test guide.
- PR [#97](https://github.com/kian-irani/trader-apk-project/pull/97), squash merge `78892d7d47df5f5bab1ee2d56556a7b49da6145c`: HardcodedText Lint promoted to error; Native architecture dependency gate; protected boot receiver action allowlist; removed obsolete API-26 SDK guard.
- PR [#98](https://github.com/kian-irani/trader-apk-project/pull/98), squash merge `77e4aa70ad3d646abebda4a5e3ec9f975af6aedb`: refreshed status, roadmap and build/test docs.
- PR [#101](https://github.com/kian-irani/trader-apk-project/pull/101), squash merge `eed383536924105e950590601306472203516675`: committed two golden Compose PNGs and enabled Roborazzi verification in CI, build and preview workflows.

## Validation evidence

PR #97 exact-head Android CI [47866269350](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269350), CodeQL [47866269416](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269416), documentation links [47866269886](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269886), Dependency Review [47866269278](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269278) and artwork export [47866269519](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269519) passed. Post-merge Android CI [47867311858](https://github.com/kian-irani/trader-apk-project/actions/runs/47867311858) and CodeQL [47867311908](https://github.com/kian-irani/trader-apk-project/actions/runs/47867311908) on main SHA `78892d7d47df5f5bab1ee2d56556a7b49da6145c` passed.

PR #101 exact-head Android CI, CodeQL, documentation links, Dependency Review and artwork export passed. The dedicated baseline workflow [47869379834](https://github.com/kian-irani/trader-apk-project/actions/runs/47869379834) passed all stages: render, commit, post-commit screenshot verification and artifact upload. The two PNGs are committed under `app/src/screenshots/`.

Post-merge Android CI [47871246836](https://github.com/kian-irani/trader-apk-project/actions/runs/47871246836) and CodeQL [47871246826](https://github.com/kian-irani/trader-apk-project/actions/runs/47871246826) for main SHA `eed383536924105e950590601306472203516675` both passed.

## Quality gates now enforced

- Android Lint: `HardcodedText` is an error; no suppressions or lint baseline were added.
- Native architecture validator: domain cannot import AndroidX/platform/data/UI; data cannot depend on UI; UI cannot import data persistence/repository/backup internals. The navigation composition root's `TraderAppContainer` access remains an explicit transitional boundary.
- The shared Android workflow validator invokes the architecture check in CI, build and preview workflows.
- `NativeReminderBootReceiver` accepts only the boot, package-replaced, time-set and timezone-changed actions declared by its manifest filter.
- Android CI, build and preview workflows run `testDebugUnitTest` with `-Proborazzi.test.verify=true`, so committed screenshot baselines are compared on every gate.

## Screenshot workflow and baselines

- Tests: `app/src/test/java/ir/trader/journal/ui/NativeScreenshotsTest.kt`.
- Golden images: `app/src/screenshots/ir.trader.journal.ui.NativeScreenshotsTest.onboardingPersianLight.png` and `app/src/screenshots/ir.trader.journal.ui.NativeScreenshotsTest.settingsPersianDark.png`.
- Host Activity is declared in the debug-only manifest and exposed to lint through `debugCompileOnly`; it is not packaged into release.
- Capture workflow: `.github/workflows/screenshot-record.yml`.
- Controlled record/commit/verify workflow: `.github/workflows/screenshot-baseline-commit.yml`, restricted to `ux/ux-00-golden-baselines` for write access.
- Local recording command: `./gradlew --no-daemon :app:recordRoborazziDebug --stacktrace`.
- Local verification command: `./gradlew --no-daemon testDebugUnitTest -Proborazzi.test.verify=true --stacktrace`.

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

## Needs-User

- Enable a `main` branch ruleset requiring pull requests and stable CI checks; the connected GitHub integration cannot change repository Administration settings.
- Install a future Native Debug build on the Samsung Galaxy A53 and perform physical-device QA: RTL, font scaling, persistence, Health Connect consent/revocation, alarms, Doze, reboot, timezone, accessibility and performance.
- Apply repository Description, Topics, social preview upload and Pages source/deployment settings; see `docs/REPOSITORY_PROFILE.md`.
- Add production signing secrets only when a production-signed release is intentionally prepared.
- Configure a public privacy policy URL before any production Health Connect release.

## Next actions

1. Complete UX-00 visual QA for RTL, font scaling, system bars, light/dark/AMOLED modes, accessibility and edge cases.
2. Start UX-01 Design System and UI Gallery after the visual acceptance review.
3. Keep PR #90 and the MT5 notification listener fail-closed until consent and privacy gates pass.


## NATIVE-10 parallel foundation checkpoint — 2026-12-07

- New isolated branch: `feat/native-10-mt5-inbox-foundation`; parser and Room inbox are being rebuilt on current main rather than merging the diverged legacy PR #90.
- Parser rejects malformed/duplicate optional fields, invalid numeric values, symbols beyond Native trade model limits and SL/TP inconsistent with side/price.
- Inbox persists normalized fields only, deduplicates events and bounds retention to 500 records.
- Listener service/manifest registration are intentionally not included. No MT5 notification is ingested automatically until the consent, review/edit/discard and explicit import flow is complete.
- Room v3 baseline is generated; Room v4 generation/commit is running via the controlled KSP workflow. Exact-head tests and CI remain pending.


## Room schema gate checkpoint — 2026-12-07

The prior validator could pass with missing current-version snapshots because it validated only files present. It now requires complete v1..SCHEMA_VERSION coverage. KSP generated and committed snapshots v3 and v4; workflow [47879593907](https://github.com/kian-irani/trader-apk-project/actions/runs/47879593907) passed export, validation, commit and post-commit validation. The same complete-history validator is part of this NATIVE-10 PR, so no separate schema-only merge is needed.
