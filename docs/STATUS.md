# Project status

**Last integrated implementation SHA:** `103ba894f41ed1ac5eddb0b129e5ba6117dd42f0`  
**Canonical integration branch:** `main`  
**Last verified post-merge SHA:** `103ba894f41ed1ac5eddb0b129e5ba6117dd42f0` (PR #99 documentation-only merge; post-merge workflows not yet observed)  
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
| UX-00 | IN PROGRESS — PRs #91/#92/#93/#95/#96/#97 merged | Source audit, native window/splash foundation, root/docs cleanup, licensed local fonts, Compose screenshot capture, HardcodedText lint error, architecture dependency gate and protected broadcast validation are integrated. Committed golden PNG baselines/diff verification and final visual QA remain open. |
| UX-01 | IN PROGRESS — branch `ux/ux-01-semantic-design-system` | First design-system slice: distinct AMOLED-black Material 3 scheme, persisted `amoled` theme mode, Settings selector, localized label and model/UI regression tests. Exact-head CI pending. |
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

## Validation evidence

PR #95 exact-head Android CI, CodeQL, documentation links, Dependency Review, artwork export and screenshot recording passed. Screenshot-record workflow [47863309858](https://github.com/kian-irani/trader-apk-project/actions/runs/47863309858) produced two real Compose PNG renders as review artifacts; they are not committed golden baselines.

PR #96 exact-head Android CI, CodeQL, documentation links, Dependency Review and artwork export passed. Post-merge main runs on SHA `5c4389e29edaced988f67960dc5276cfb7a43b34` passed:
- Android CI [47866152197](https://github.com/kian-irani/trader-apk-project/actions/runs/47866152197)
- CodeQL [47866152161](https://github.com/kian-irani/trader-apk-project/actions/runs/47866152161)
- Documentation Link Check [47866152313](https://github.com/kian-irani/trader-apk-project/actions/runs/47866152313)

PR #97 exact-head checks passed:
- Android CI [47866269350](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269350)
- CodeQL [47866269416](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269416)
- Documentation Link Check [47866269886](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269886)
- Dependency Review [47866269278](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269278)
- Artwork Export [47866269519](https://github.com/kian-irani/trader-apk-project/actions/runs/47866269519)

Post-merge Android CI [47867311858](https://github.com/kian-irani/trader-apk-project/actions/runs/47867311858) and CodeQL [47867311908](https://github.com/kian-irani/trader-apk-project/actions/runs/47867311908) on main SHA `78892d7d47df5f5bab1ee2d56556a7b49da6145c` both passed.

## UX-01 active implementation\n\n- Added `amoled` as a validated persisted theme mode without changing existing `system`, `light` or `dark` values.\n- Added a true black AMOLED Material 3 color scheme with near-black elevated surfaces; existing dark and light schemes remain separate.\n- Exposed the new mode in Settings and added English/Persian resource labels.\n- Added domain validation and Compose Settings persistence coverage.\n- Branch: `ux/ux-01-semantic-design-system`; exact-head CI and visual screenshot validation are pending.\n\n## Remaining UX-00 acceptance

- Commit reviewed golden PNG baselines for onboarding/light and Settings/dark; enable deterministic pixel-diff verification in CI only after those files are committed.
- Complete visual QA for RTL, font scaling, system bars, light/dark/AMOLED modes, accessibility and edge cases.

## Quality gates now enforced

- Android Lint: `HardcodedText` is an error; no suppressions or lint baseline were added.
- Native architecture validator: domain cannot import AndroidX/platform/data/UI; data cannot import UI; UI cannot import data persistence/repository/backup internals. The navigation composition root's `TraderAppContainer` access remains an explicit transitional boundary.
- The shared Android workflow validator invokes the architecture check in CI, build and preview workflows.
- `NativeReminderBootReceiver` accepts only the boot, package-replaced, time-set and timezone-changed actions declared by its manifest filter.

## Screenshot workflow

- Tests: `app/src/test/java/ir/trader/journal/ui/NativeScreenshotsTest.kt`.
- Host Activity is declared in the debug-only manifest and exposed to lint through `debugCompileOnly`; it is not packaged into release.
- Capture workflow: `.github/workflows/screenshot-record.yml`.
- Local recording command: `./gradlew --no-daemon :app:recordRoborazziDebug --stacktrace`.
- Current PNGs are review artifacts, not committed golden baselines.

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

1. Commit reviewed golden PNG baselines and enable the Roborazzi verify gate in CI.
2. Complete UX-00 visual QA in parallel with UX-01; do not mark UX-00 complete until golden/diff and visual acceptance are evidenced.
3. Keep PR #90 and the MT5 notification listener fail-closed until consent and privacy gates pass.
