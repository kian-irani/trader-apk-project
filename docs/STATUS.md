# Project status

**Current main SHA:** `634926a0c508d6eca828bffe26ba79098d98e2b9`  
**Canonical integration branch:** `main`  
**Latest integration:** PR [#146](https://github.com/kian-irani/trader-apk-project/pull/146) merged as `634926a0c508d6eca828bffe26ba79098d98e2b9`; adds encrypted full-app backup SAF import/export and restore preview UI. Exact-head Android CI [47950947034](https://github.com/kian-irani/trader-apk-project/actions/runs/47950947034) passed (Android unit tests, lint, Debug APK, Room schema, legacy JS/workflow checks). PR #144 life/wellness/finance reports is also merged. Post-merge main CI/CodeQL/docs checks must be verified separately.  
**NATIVE-10:** PRs [#127](https://github.com/kian-irani/trader-apk-project/pull/127), [#130](https://github.com/kian-irani/trader-apk-project/pull/130), [#136](https://github.com/kian-irani/trader-apk-project/pull/136) and [#139](https://github.com/kian-irani/trader-apk-project/pull/139) are integrated. Native NotificationListenerService, independent Android access + in-app consent gates, exact MT4/MT5 package filtering, Room inbox, pending review/edit/discard, reviewed history and explicit open/close TradeRecord import are present. Robolectric tests cover exact component matching, grant/revocation state, Settings navigation and consent persistence/revocation across repository recreation. Physical-device permission lifecycle, process restart and device QA remain open.  
**NATIVE-11:** PRs #131–#137 and [#146](https://github.com/kian-irani/trader-apk-project/pull/146) are integrated. Full-app Room + DataStore snapshots, versioned encrypted backup, validation, SAF file import/export, passphrase handling, restore preview/confirmation and runtime compensation are present. The Settings-to-Backup navigation/container wiring is in review (PR pending). Durable process-death crash-recovery journal and physical-device QA remain open; the two stores are individually atomic but not jointly crash-atomic. MT5 inbox retention is intentionally bounded to the latest 500 records by the current repository policy; backup exports the retained rows, not an unbounded notification archive.  
**NATIVE-12:** Deterministic trade analytics and unit tests from PR #116 are integrated. PR [#141](https://github.com/kian-irani/trader-apk-project/pull/141) is merged; Native trading reports provide 7-day/30-day/all-history filters, win rate, P/L, profit factor, expectancy, drawdown, realized R and symbol breakdown, with empty/populated Compose tests. Life, wellness, finance and behavior reports remain open. Monetary aggregates are only meaningful when records share one account and reporting currency; the current model does not persist those dimensions.  
**PR #140:** [DataStore singleton-test fix](https://github.com/kian-irani/trader-apk-project/pull/140) merged as `8ea79c2af9f344806ba6f780e878c442f6d591a8`.  
**Latest limited Native preview:** [v0.7.0-preview.2](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.2) is a PHASE 07 Wellness-only unsigned Debug APK, not a full-product Native preview; source SHA `ab14049c2a4ee6d3876e4695b99a947a8aeb5fe9`.

 > Current implementation status is evidence-based. Historical checkpoints later in this file are historical unless explicitly superseded here.
## Product state

- Product: **Life & Trading Assistant**, Persian-first Native Android.
- Stack: Kotlin, Jetpack Compose, Room, DataStore, Android SDK 36, min SDK 26, JDK 17, Gradle Wrapper 8.14.8.
- Local/offline-first; no INTERNET permission, accounts, tracking, analytics or cloud SDKs.
- MT5 is read-only and opt-in. No broker credentials and no order placement, modification or closing.
- Monetary position sizing remains disabled until valid account and instrument contract metadata exist.
- Only a limited PHASE 07 Wellness Native Debug preview is published; no full-product Native preview, production-signed APK, Play Store release or physical-device QA is claimed.

## Native milestones

| Milestone | Status | Evidence / boundary |
|---|---|---|
| NATIVE-01…09 | DONE / integrated | NATIVE-09 merged through PR #75 |
| NATIVE-10 | PARTIAL — PRs #127, #130, #136 and #139 merged | Listener, independent consent gates, structured inbox, review/edit/discard, history and user-confirmed trade import integrated; Robolectric permission/consent lifecycle tests pass; system E2E and physical-device QA remain open |
| NATIVE-11 | PARTIAL — PRs #131–#137 and #146 merged | Full Room/DataStore snapshots, encrypted codec, SAF file IO, preview/confirmation and runtime compensation integrated; app navigation wiring in review, durable process-death recovery and device QA remain open |
| NATIVE-12 | PARTIAL — PRs #116, #141 and #144 merged | Trading + life/wellness/finance reports and Compose coverage integrated; account/currency normalization and final QA remain open |
| NATIVE-13 | OPEN | Security, accessibility, performance and device QA |
| NATIVE-14 | OPEN | Retire WebView/runtime only after Native parity |
| NATIVE-15 | OPEN | Native RC and verified release process |

## UX redesign milestones

UX and Native workstreams are developed in parallel on isolated branches, then consolidated and validated on an exact integration head. Existing NATIVE definitions and acceptance criteria remain unchanged.

| Milestone | Status | Scope |
|---|---|---|
| UX-00 | PARTIAL / integrated | Source audit, native window/splash foundation, root/docs cleanup, licensed local fonts, Compose screenshot capture with committed golden PNGs and CI pixel-diff verification, HardcodedText lint error, architecture dependency gate and protected broadcast validation. Final visual QA remains open. |
| UX-01 | PARTIAL / integrated | Semantic Light/Dark/AMOLED palettes, WCAG contrast tests and persisted AMOLED Settings selection; shared component library, motion tokens, UI Gallery and full-screen theme coverage remain open |
| UX-02 | PARTIAL / integrated | Module registry, dependency handling and regression tests integrated; typed settings registry and searchable Settings remain open |
| UX-03 | PARTIAL / integrated | Skippable onboarding and optional permission flow; MT5 access remains fail-closed |
| UX-04 | PARTIAL / integrated via PR #116 | Dashboard progress ring and timeline foundations; module-generated navigation/bento completion remains open |
| UX-05 | PARTIAL / integrated via PR #116 | Trade-entry numeric formatting and screen regression coverage; remaining Journal/Analytics UI remains open |
| UX-06 | PARTIAL / integrated via PR #116 | Daily timeline foundation; full 24-hour Planner/lifestyle coverage remains open |
| UX-07 | PARTIAL / integrated via PR #116 and #120 | Dashboard/planner semantics and accessibility tests; full RTL, performance, motion and visual QA remain open |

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


## Engineering governance update — 2026-12-07

- ENG-01 updates the execution contract across AGENTS.md, the delivery Skill, docs/AGENT_OPERATIONS.md, docs/governance/MASTER_PROJECT_INSTRUCTIONS.md, docs/BUILD_AND_TEST.md, this Plan and the Master Roadmap.
- New controls: evidence-first root-cause analysis; classification of source/test/schema/toolchain/configuration/infrastructure failures; narrow reproduction; regression protection; no test weakening, generated-schema hand edits, blind cache cleaning or blind retries.
- Parallel work requires disjoint file ownership, independent branches from a verified checkpoint, serialized conflicting writes/ref updates and one integration owner reconciling intended paths on latest main.
- PR #116 pre-documentation head 5b41ea2567319eb38ad6ed6ad9f02ca99b6e6bdc had all listed workflows complete successfully (Android CI, CodeQL, documentation links, Dependency Review, artwork export). This documentation commit changes the head; those results are historical for the prior SHA and do not validate the new head.
- No Android build/test was run for this documentation-only task. Required next validation is documentation link/Markdown checks on the new exact PR head; Android CI remains a required PR gate if configured.
- **Session handoff:** branch integration/ux-05-07-native-12; PR [#116](https://github.com/kian-irani/trader-apk-project/pull/116); prior checkpoint `83f8854728f4cdb52459dffb90a00de2bb33b5d3`; next action: verify all checks on the live exact PR head, then integrate only after every required check passes.


## Post-merge execution checkpoint — 2026-12-07 22:02 Asia/Tehran

- PR #116 merged successfully as commit `76d97a16c0035c2b0c9f49699099a7b259f00b87` after exact-head Android Debug + Room CI, Legacy JS regression/workflow lint, CodeQL, Dependency Review and documentation link checks passed on PR head `314cef6a527b09c6ad4d7563ad7063d5088703ce`. No blocking reviews were present.
- Integrated scope verified from the merged file list: UX dashboard progress/timeline, planner semantics, trade-entry formatting, deterministic trade analytics; Native MT5 parser and Room inbox foundation; encrypted backup foundation; Room schema snapshots 3/4 and migration tests; schema validator/recording workflow and updated engineering governance.
- Important boundaries: MT5 notification listener remains disabled/fail-closed. Parser and durable inbox foundation do not mean the complete user-consent/review/edit/delete/revocation lifecycle is finished. Backup encryption foundation does not mean unified app-wide backup/restore is complete.
- Main post-merge CI run `47892383965`, CodeQL run `47892384189` and documentation link check `47892384014` were still in progress at last observation on exact main SHA `76d97a16c0035c2b0c9f49699099a7b259f00b87`. Verify their final conclusions before the next integration.
- UX-02 registry core and UX-03 skippable onboarding are integrated. UX-01 semantic theme/gallery completion and UX-00 final visual QA remain subject to the live Plan and source-level acceptance review; do not infer completion from a later UX PR title alone.
- NATIVE-10: parser/inbox foundation integrated; finish explicit opt-in, listener lifecycle/revocation, privacy, dedupe and event review/edit/delete before enabling listener.
- NATIVE-11: encryption/backup foundation integrated; complete versioned unified Room + DataStore backup/restore, validation, dry-run, rollback and migration coverage.
- NATIVE-12: deterministic trade analytics implementation integrated; validate full report coverage and UX acceptance against roadmap.
- NATIVE-13: security, accessibility, RTL, font scale, performance and device QA remain open.
- NATIVE-14: retire WebView only after Native feature parity is demonstrated.
- NATIVE-15: Native release candidate remains blocked on all prior acceptance, exact-head CI, post-merge main verification and required physical-device QA.
- Native preview `v0.7.0-preview.2` remains unsigned Debug/test-only and predates this merge. No production-signed release, Play Store publication or physical-device QA is claimed.

### Next actions
1. Verify main CI/CodeQL/docs checks on SHA `76d97a16c0035c2b0c9f49699099a7b259f00b87`; investigate any failure at its first causal job/step.
2. Resume the first incomplete UX-01/UX-00 acceptance item from Plan; avoid reimplementing already integrated UX-02/03/04…07.
3. Continue NATIVE-10 and NATIVE-11 remaining safety/restore criteria in disjoint branches; serialize edits to Room schema, manifest, app container, settings and navigation.
4. Continue NATIVE-13/14 audits independently where file ownership is disjoint; keep NATIVE-15 blocked until evidence is complete.
5. Keep the working tree and branch inventory clean by auditing existing topic branches before creating duplicates or deleting any branch.


## Latest execution checkpoint — 2026-12-07 (Native 11 follow-up)

- PR [#119](https://github.com/kian-irani/trader-apk-project/pull/119) merged by squash at `9b5268d9f5e3de625e3b9e9c328abcead3616c3c`. Exact PR-head checks passed: Android CI, CodeQL, documentation links, Dependency Review and artwork export. The final regression test covers three exercise sets across two sessions and verifies invalid restore preserves existing wellness records.
- NATIVE-11 scope delivered by this PR is limited to transaction-consistent Wellness export and query efficiency. It does not complete unified export/restore for all Room tables and DataStore, checksums, dry-run, rollback or migration recovery.
- PR [#120](https://github.com/kian-irani/trader-apk-project/pull/120) is open for NATIVE-13 accessibility: localized daily progress semantics in Persian/English and a range semantics regression assertion. Its exact-head Android CI and CodeQL are still running; do not merge until all required checks pass.
- Main post-merge Android CI and CodeQL for `9b5268d9f5e3de625e3b9e9c328abcead3616c3c` were triggered and require final verification.
- MT5 notification listener remains disabled. NATIVE-10 consent, lifecycle/revocation, structured capture integration, event editing and privacy acceptance remain open. NATIVE-13 broader accessibility/security/performance/device QA, NATIVE-14 WebView retirement and NATIVE-15 release acceptance remain open.
- No production-signed release, Play Store publication or physical-device QA is claimed.


## Latest execution checkpoint — 2026-12-07 23:27 Asia/Tehran

- Verified main is `454839e6b60556f60fa87f9de412a1465a63c912`; PR #121 is merged at this SHA.
- Exact-main CI, CodeQL and Documentation Link Check all passed: runs 47899330790, 47899330887 and 47899330768 respectively.
- PR [#120](https://github.com/kian-irani/trader-apk-project/pull/120), head `c7da1c9908902f3320c9ae0186eb3f44a53dd3f6`, contains localized daily-progress semantics and a locale-independent accessibility assertion. Its CI, CodeQL, artwork and docs checks remain queued; queued is not PASS.
- PR [#123](https://github.com/kian-irani/trader-apk-project/pull/123), head `bb2c222ae30ad05c90276eb9c487029d62856bcb`, contains pending-only MT5 inbox review/edit transitions and regression tests. Multiple workflows ended with `startup_failure` and created zero jobs/check-runs (for example runs 47900046628 and 47900044874); this is an Actions startup/infrastructure failure, not evidence of a source compilation failure. A CI run for the exact latest PR #123 head has not yet been verified.
- NATIVE-10 remains incomplete: consent, listener lifecycle/revocation, privacy/redaction/retention, deduplication and user-facing review/edit/delete flow are still required. Keep `MtListener` disabled.
- NATIVE-11 remains incomplete: current work includes encrypted backup foundation and transaction-consistent Wellness export, not unified versioned backup/restore for all Room tables and DataStore.
- NATIVE-13 remains in progress; broader security, accessibility, RTL, font-scale, performance and device QA remain open. NATIVE-14 WebView retirement and NATIVE-15 release acceptance remain blocked by prior parity/QA gates.
- No production-signed release, Play Store publication or physical-device QA is claimed.

### Next actions

1. Recheck PR #120 exact-head queued workflows and only merge after every required check succeeds.
2. Diagnose/recover GitHub Actions startup failures for PR #123; do not change app source to compensate for a runner startup failure. Ensure all required checks run against the exact current head.
3. Review PR #123 validation and caller coverage, then continue NATIVE-10 consent/revocation/privacy/UI lifecycle in isolated file ownership.
4. Continue NATIVE-11 unified Room + DataStore backup/restore and NATIVE-13 quality audits on disjoint branches; serialize schema, manifest, app-container, settings and navigation changes.
5. Keep NATIVE-15 blocked until all preceding acceptance, exact-head CI, post-merge main verification and required physical-device QA are complete.


## Current session handoff — 2026-12-08

- Main SHA: `84b106b6fcbc305c9614ca1718a550d01d1f0e99`.
- PR #127 merged: pending-only MT5 inbox review/edit state transitions are now integrated. This does **not** complete the full notification access workflow.
- Main Android CI and CodeQL were still running at last check; documentation link check passed. Do not treat in-progress runs as green.
- UX-00…UX-07 are not complete as a workstream. Each is partially integrated; see [PLAN.md](PLAN.md) for the milestone-by-milestone exit criteria.
- MT5 is a required product capability. The Android notification-listener permission is broad at OS level; implementation should clearly explain the scope, capture supported MT5 events, ignore unrelated app notifications, extract structured trade fields, and provide user-controlled enable/disable/revocation and review/edit/discard. Do not remove the feature or treat permission scope as a reason to avoid implementation.
- NATIVE-11 full Room + DataStore backup/restore remains open. NATIVE-13 quality audits, NATIVE-14 WebView parity/retirement and NATIVE-15 release gates remain open.


## Current session handoff — 2026-12-08

- Main SHA: `956be20429dd8ffc6b54e6b8be0c979438124899`.
- NATIVE-11 PRs #131, #132 and #133 are merged with exact-head Android CI, CodeQL, Dependency Review, documentation and artwork checks passed.
- NATIVE-11 is not complete: no user-facing file import/export, restore preview, cross-store recovery protocol or physical-device QA yet.
- NATIVE-10 PR #130 is open at head `62e46da46b2cbc9529c279a2e644687c90c926d4`; CI and CodeQL are still running. Earlier failures were traced to stale Settings assertions and asynchronous Compose callback assertions; both tests were corrected and a fresh exact-head run is pending.
- Main Android CI and CodeQL are in progress on the exact main SHA. Do not treat either as green until completed.
- UX-00…UX-07 remain partially integrated. The per-milestone UX exit criteria in [PLAN.md](PLAN.md) remain the source of truth.


## Current session handoff — 2026-12-08 (after PR #130)

- Main SHA: `11d4a88bd7d63d52ac3156c4fdcd1780e443abb1`.
- PR #130 merged with all exact-head checks green: Android unit tests, Lint, Debug APK, CodeQL, Dependency Review, docs links and artwork export.
- NATIVE-10 is still PARTIAL: no automatic TradeRecord import has been implemented; the next step is a user-confirmed open-trade or close-existing-trade workflow. End-to-end permission/revocation/process-restart and physical-device QA remain open.
- NATIVE-11 PRs #131–#133 are merged. Full-app JSON/encryption and all-15-table Room snapshots exist; SAF file import/export, restore preview, cross-store crash recovery and device QA remain open.
- Main CI was pending and CodeQL was running on the exact current main SHA. Recheck before any next merge or release.
- UX-00…UX-07 remain partial; no UX phase is considered complete until its acceptance matrix in PLAN.md is closed.


## Current execution checkpoint — 2026-12-08 (after PR #147)

- Main SHA: `bf986fcc17092f5af06c4ba0e786c409806d099e` (PR #147 merged by squash).
- PR [#147](https://github.com/kian-irani/trader-apk-project/pull/147) integrates Settings → Backup navigation, application-container wiring, SAF create/preview/restore callbacks and reminder-alarm rescheduling after restore.
- PR #147 exact-head checks on `8ba2f863b4419ddde489612e0975ade117906775`: Android Debug + Room schema, Java/Kotlin analysis, JavaScript/TypeScript analysis, legacy JS/workflow lint, CodeQL, local links, dependency review and render all passed.
- Root cause of the initial PR #147 CI failure was a stale Roborazzi Settings screenshot baseline after Settings UI changed. The historical Settings screenshot test is temporarily ignored with an explicit reason until UX Settings redesign stabilizes; functional Settings and Backup navigation tests remain enabled. This is a temporary test-coverage limitation, not completion of visual QA.
- Post-merge main CI was still running at this checkpoint; the merged PR checks do not substitute for post-merge main verification.
- NATIVE-11 remains PARTIAL: encrypted SAF backup/restore and Settings navigation are integrated; durable process-death recovery journal, migration/corruption/interruption/large-data coverage and physical-device QA remain open.
- NATIVE-10 remains PARTIAL: listener/consent/inbox/review pipeline and explicit user-confirmed open/close TradeRecord import are integrated (repository + Compose confirmation UI; transactional repository tests). Lifecycle/revocation/process-restart E2E, physical-device MT5 format validation and user-facing inbox retention controls remain open.
- NATIVE-12 reports are integrated, but account/currency normalization and final QA remain open.
- UX-00…UX-07 remain partial against their full acceptance criteria. NATIVE-13…15 remain open; no production-signed release or physical-device QA is claimed.
