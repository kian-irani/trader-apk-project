# Project status

**Current main SHA:** `53b28616c994c13f37234662c05af1eb1c55e3d2`  
**Canonical integration branch:** `main`  
**Active integration PR:** [#116](https://github.com/kian-irani/trader-apk-project/pull/116) — `integration/ux-05-07-native-12`  
**PR head SHA:** `314cef6a527b09c6ad4d7563ad7063d5088703ce`  
**Exact-head CI:** Android Debug + Room schema still running; Legacy JS regression + workflow lint passed; CodeQL Java/Kotlin still running (JavaScript/TypeScript analysis passed); Dependency Review, documentation link check and artwork export passed. These are not yet a complete green gate.  
**Latest Native preview:** [v0.7.0-preview.2](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.2), unsigned Debug APK for testing only; source SHA `ab14049c2a4ee6d3876e4695b99a947a8aeb5fe9`.

> This is the single source of truth for current implementation status. Source, tests and exact-head GitHub Actions are the evidence; older handoffs are historical. The 2026-12-07 checkpoint below supersedes stale execution snapshots later in this file.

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
| UX-00 | IN PROGRESS — PRs #91/#92/#93/#95/#96/#97/#101/#102 merged | Source audit, native window/splash foundation, root/docs cleanup, licensed local fonts, Compose screenshot capture with committed golden PNGs and CI pixel-diff verification, HardcodedText lint error, architecture dependency gate and protected broadcast validation. Final visual QA remains open. |
| UX-01 | IN PROGRESS — consolidated branch `fix/ux01-amoled-baseline` | Semantic Light/Dark/AMOLED palettes, WCAG contrast contract and persisted AMOLED Settings selection; screenshot baseline refresh and exact-head validation pending |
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


## Latest execution checkpoint — 2026-12-07

- Main is at `001d188b0d72f5dadb7d0f324b08fde1b67adcfd`; post-merge Android CI and CodeQL passed.
- UX-00 Golden Screenshot record/commit/verify workflow [47875071037](https://github.com/kian-irani/trader-apk-project/actions/runs/47875071037) passed all stages on the isolated baseline branch.
- UX-01 consolidation includes semantic palettes, contrast tests, persisted AMOLED mode, localized Settings selection and refreshed Settings/AMOLED screenshot baseline. Dedicated record/commit/verify workflow [47876450787](https://github.com/kian-irani/trader-apk-project/actions/runs/47876450787) passed; exact-head full CI is still required before merge.
- PR #103 failure root cause: Roborazzi pixel-diff assertion for `settingsPersianDark` after the Settings screen changed; not a Kotlin compile, lint, schema or APK packaging failure. A new baseline is being regenerated and must be verified on the final combined head.
- No Native public preview, production-signed release or physical-device QA is claimed.


## Live execution checkpoint — 2026-12-07 22:02 (Asia/Tehran)

- Main is `53b28616c994c13f37234662c05af1eb1c55e3d2`; recent integrated work includes UX-03 skippable onboarding (#110) and UX-02 typed module registry/dependency rules (#104), followed by registry restoration after integration (#115).
- PR #116 is the active integration candidate. Its base is the current main SHA above; head is `314cef6a527b09c6ad4d7563ad7063d5088703ce`. It consolidates trade-entry polish, dashboard progress/timeline, planner semantics and deterministic trade analytics. Its body explicitly preserves current main's module registry and excludes stale Room schema / Plan snapshots.
- PR #116 exact-head validation observed at this checkpoint: CI Android Debug + Room schema job in progress after schema preflight and Native privacy guardrails passed; Legacy JS regression/workflow lint passed. CodeQL JS/TS passed and Java/Kotlin analysis was still building. Dependency Review, documentation link check and artwork export passed. No merge is authorized until all required checks complete successfully on this exact head and no blocking review exists.
- Native NATIVE-07 wellness preview `v0.7.0-preview.2` exists as an unsigned Debug test artifact; it is not a production release and does not represent completion of NATIVE-10…15.
- Current confirmed work in main includes NATIVE-01…09 foundations, UX-02 registry core and UX-03 onboarding. PR #116 is the pending UX-04/05/06/07 + NATIVE-12 integration candidate. NATIVE-10 MT5 ingestion, NATIVE-11 unified backup/restore, NATIVE-13 quality/security, NATIVE-14 WebView retirement and NATIVE-15 release candidate remain open until source-level acceptance and CI evidence are reviewed.
- Keep MT5 listener disabled/fail-closed until explicit consent, durable deduplication, review/edit/delete, privacy and revocation tests pass. Keep order execution and monetary sizing disabled.
- Physical-device QA is not verified. The unsigned preview must be tested on the target Samsung device for install/upgrade, RTL/font scale, persistence, permission revocation, alarms/notifications, Doze and reboot before any production-readiness claim.
- Branch inventory contains many legacy/feature refs. Do not bulk-delete or create duplicate long-lived branches. Audit existing branches and open PRs by file-level diff and unique commits before reuse or cleanup.

### Next execution order
1. Finish PR #116 exact-head CI and inspect any failure at its first causal step; do not merge while checks are pending.
2. If all required checks pass, squash-merge #116, then verify the resulting main SHA and main-branch CI/CodeQL.
3. Reconcile UX-00…UX-07 acceptance against source/tests and close remaining UX-00 visual QA / UX-01 integration gaps without reopening completed work.
4. Continue Native backlog in parallel only where file ownership is disjoint: NATIVE-10 MT5 ingestion, NATIVE-11 backup/restore, NATIVE-13 security/accessibility/performance, NATIVE-14 retirement audit. Keep shared schema, navigation, settings and Gradle edits under a single integrator.
5. Update PLAN, MASTER_ROADMAP, FEATURES, ARCHITECTURE, BUILD_AND_TEST and release notes after each completed milestone; publish no new preview until its phase acceptance and main verification are complete.
