# Changelog

## Unreleased — NATIVE-15 preview release gate hardening

- Restrict the Native Debug publisher to immutable `vX.Y.Z-preview.N` tags; require exact current-main source and successful Android/Room, legacy JS/workflow-lint, both CodeQL languages and documentation-link checks before any preview is built.
- Align release validation with Room/Native architecture/runtime/privacy/quality preflights, shared JS regression suites, Android lint, Roborazzi verification and Debug APK artifact metadata/checksum.
- Keep the artifact explicitly unsigned and test-only. No tag or release was published; physical-device and full Native product gates remain open.

## Unreleased — UX-02 Registry + Settings integrated

- PR #175 made `AppModuleRegistry` the single source of module defaults and validates/resolves dependencies atomically at the DataStore boundary.
- PR #176 added the searchable nine-module picker and registry-driven Navigation, Today, Life/Wellness and Reports visibility. Turning modules off hides dependent UI without deleting saved data.
- PR #176 exact-head Android/Room, JS/workflow lint, CodeQL Java/Kotlin and JavaScript/TypeScript, Dependency Review, documentation links and artwork checks all passed; merge SHA `2a3c132d2d986552a0a4714ef730de8f3f2897a4`.
- Parent UX-02 remains partial for instant DataStore application and permission-attention UX.

## Unreleased — NATIVE-10 capture lifecycle testability

- PR #173 short-circuits Android Notification Listener access before reading in-app consent, preventing consent/settings reads when OS access is revoked; JUnit regression coverage confirms payload inspection and persistence remain skipped.
- PR #173 exact-head Android/Room, JS/workflow lint, both CodeQL languages, Dependency Review, docs and artwork checks passed. Real-device grant/revoke/restart/MT5-format QA remains open.

## Unreleased — UX-01.3 shared spacing tokens

- PR #174 migrated repeated 4/8/12/16/20/24/32dp layout gaps and content insets to the shared `TraderSpacing` tokens across nine Native Compose screen files, preserving exact dimensions.
- PR #174 exact-head Android/Room, JS/workflow lint, both CodeQL languages, Dependency Review, docs and artwork checks passed. Broader theme/visual and physical-device QA remain open.

## UX-02.1 — Registry-backed module persistence (merged in PR #175)

- `AppModuleRegistry.defaults` is the sole source for the default enabled-module set in `AppSettings` and DataStore.
- Resolve prerequisites before writing preferences and reject unknown IDs atomically.
- Repository regression tests cover defaults, dependency resolution and no-partial-write behavior; exact-head required checks passed.

## UX-02.2 — Registry-driven module picker (merged in PR #176)

- Replaced fixed Settings module switches with a searchable, category-grouped picker driven by all nine `AppModuleRegistry` entries.
- Enabling resolves prerequisites; disabling hides dependent navigation, Today entries, Life/Wellness tabs and Reports sections/metrics without deleting stored records.
- Added Compose/unit regression coverage for prerequisite activation, route/tab availability, report filtering, search and data-retention messaging. Exact-head checks passed; see `docs/STATUS.md` for the merged SHA and evidence.

## Unreleased — UX-01 shared Native spacing tokens

- Replaced repeated 4/8/12/16/20/24/32dp layout gaps and content insets with the existing `TraderSpacing` tokens across Planner, Life, Personal, Wellness, Trading, Dashboard timeline, Onboarding/Settings and Reports Compose screens.
- Preserved the exact dp values and left component geometry, divider/icon sizing and bespoke dimensions unchanged; no feature behavior or stored data was modified.
- PR #174 exact-head Android/Room, JS/workflow lint, both CodeQL languages, Dependency Review, documentation links and artwork rendering passed; physical-device visual QA remains separate.

All notable changes are recorded here. Native preview builds are test builds unless a release explicitly documents production signing.

## 2026-12-08 — MT5 reviewed-history retention and Trading reachability

- Added a user-confirmed action to clear reviewed MT5 notification history while preserving pending notifications.
- Fixed the underlying Trading screen reachability defect: the screen now scrolls and the trade list remains lazy within a bounded region.
- Added Compose regression coverage for scrolling to the action, confirming the dialog and verifying the clear callback.
- PR #163 merged as `7361a5e9c14f24d54315ea0191bf44c58f111a1e`; exact-head Android CI, lint, Debug APK, Room schema, CodeQL, dependency review, documentation links, render and JS/workflow regression passed.
- MT5 lifecycle and physical-device validation remain open; no device QA or full-product release is claimed.


## Unreleased — repository launch presence

- Reworked both README languages with matching product scope, directly visible TRON TRC20 donation information, social links and transfer-safety notes.
- Added original SVG brand assets, architecture/workflow diagrams, feature artwork and source-derived vector UI previews clearly marked as mockups.
- Added a bilingual static landing page, privacy/terms pages and GitHub Pages deployment workflow.
- Added user, install, build, MetaTrader, localization, screenshot and repository-owner guides; plus contribution, privacy, Code of Conduct, store and profile drafts.
- Added tag-triggered Debug preview release automation, SHA256SUMS, canonical documentation link checking and artwork PNG export tooling.
- No Native APK, physical-device screenshot, production signing, Lighthouse score or device QA is claimed by this documentation/site work.

## 2026-12-07 — Native trading foundation (NATIVE-09)

### Added
- Integrated NATIVE-09 through PR #75: Native manual trade journal CRUD, persistent trading checklist and R-multiple metrics.

### Validation evidence
- Main CI run 47815404603: success.
- Main CodeQL run 47815404631: success.
## 2026-12-07 — Native fitness, hydration, nutrition and focus (NATIVE-07)
- Completed Native Compose wellness flows for workout plans, workout sessions and exercise sets, hydration entries, optional nutrition entries, and study/focus sessions.
- Added safe confirmation for deleting workout plans, workout sessions/sets, focus sessions, hydration and nutrition records.
- Added hydration and nutrition editing while preserving stable record IDs and original timestamps.
- Kept nutrition energy/macronutrient values nullable and user-entered; no automatic estimates or prescribed targets.
- Room schema v2, v1→v2 migration tests and Wellness Backup codec coverage preserve workout, hydration, nutrition and focus data.
- PR #71 merged; PR #73 exact-head Android/Compose tests, Android lint, Debug APK, Room preflight, privacy guardrails and legacy/workflow checks passed.
- Physical-device QA, workout-specific reminders, expanded study library/Pomodoro and unified app-wide Backup/Restore remain open. No signed production release is claimed.

## Unreleased — Native dashboard, planner and checklist (NATIVE-05)
- Replaced Today, Planner and Checklist placeholders with Native Compose screens backed by PlannerRepository and Room v1.
- Added domain scheduling rules for one-off/weekly tasks, start-date boundaries, daily progress and next-action selection.
- Added Planner task create/edit/delete, weekly/date-picker navigation, optional time/duration/priority and recurring schedules.
- Added per-day Checklist states and Compose/Domain tests. Code-head CI run 47685873245 passed Android tests, lint, Debug APK, Room/Native safety, legacy JS regression, workflow consistency and actionlint.
- No schema migration, new runtime dependency, broker operation, physical-device QA or signed release is claimed.

## Unreleased — Native onboarding, settings and permissions (NATIVE-03 merged)
- Added first-run onboarding and persistent Settings backed by DataStore for timezone, locale preference, units, theme, primary symbol, broker UTC offset and enabled modules.
- Added a Permission Center that requests Android notification permission only after explicit user action and refreshes permission state on resume.
- Added Compose UI, domain and DataStore tests. Exact-head PR CI and post-merge main CI/CodeQL passed.
- MT5 journal consent remains a stored preference only; the NotificationListener stays disabled fail-closed until queue safety, retention and service-side consent enforcement are complete.
- No physical-device QA or signed production release is claimed.

## Unreleased — Native data layer foundation (NATIVE-04 complete; merged to main)
- Added initial Kotlin domain models and repository contracts for planner/status, sleep, habits/logs, app settings and trade journal records.
- Added Room v1 entities/DAOs/database factory with cascading foreign keys, plus DataStore Preferences for app configuration.
- Added Robolectric Room persistence, foreign-key/cascade, transaction and repository round-trip tests, plus a Preferences DataStore persistence test. PR #61 and post-merge main CI passed; the generated Room schema v1 snapshot is checked in. Debug APK artifact is available from main CI; device QA and signed release remain pending.

## Unreleased
- Completed a 40-branch inventory: 7 behind-only refs are safe cleanup candidates; 33 ancestry-diverged refs require selective review, not bulk merge/delete. Main branch protection is currently disabled and tracked as GIT-05.
- Merged repository governance and branch audit PR #57 as `5f3acf386899b70026a7c97382febf2996d2d2aa`; PR CI passed (Android `47666751535`, JavaScript `47666751546`, CodeQL `47666751575`), main CI passed (Android `47667015833`, JavaScript `47667015818`, CodeQL `47667015815`), and cleanup run `47667016061` deleted its topic branch. PR #58 merged the handoff as `733e778164645f028b05ae72cda1c05223e707ed`; main CI passed (Android `47667608889`, JavaScript `47667608930`, CodeQL `47667608926`) and cleanup run `47667609021` deleted its topic branch. PR #59 merged post-snapshot cleanup outcomes as `999e66e5153d2c03eff5280814b73293725fa243`; main CI passed (Android `47668856239`, JavaScript `47668856170`, CodeQL `47668856127`) and cleanup run `47668855802` deleted its topic branch. Seven old behind-only branches remain pending manual cleanup; 33 diverged branches are preserved for review.
- Established `main` as the sole canonical integration/release branch; task branches are short-lived, PR-only and Squash Merged. Merged topic branches are auto-deleted; a manual cleanup path will only delete old branches with ahead_by=0 and no open PR. Diverged branches are retained for review.
- Completed NATIVE-02 on main (`629ce6d88a88f34de746b7aad4b7e522da706492`): Gradle Wrapper 8.14.8 with pinned SHA-256, Kotlin/Compose 2.3.0, Compose BOM 2026.06.01, Activity Compose 1.13.0, Navigation 2.9.8, SDK 36, Persian RTL theme, NativeMainActivity, six routes and route unit tests; Android/JS/CodeQL checks passed on the exact SHA.
- Completed NATIVE-01 architecture audit and ADR-0001: Kotlin/Compose target, JDK 17, Gradle 8.14.8, AGP 8.13.0, Kotlin/Compose 2.3.0, Compose 1.11.4 stable line, SDK 36, reuse/rewrite/defer decisions and PR #42/#23 disposition; clarified legacy-vs-Native status in project docs.
- Replaced obsolete APK setup instructions with a verified legacy-preview warning, release checksum and explicit MT5 Notification Listener safety guidance; no Native Preview is published yet.
- Reset product direction to a comprehensive Native Android application; WebView/HTML/JavaScript and Web/PWA are no longer the target architecture and Web/PWA work is deferred.
- Added PHASE 29 and prioritized NATIVE-01..15 tasks for architecture, native foundation, onboarding/settings/permissions, data, life and trading modules, MT5 read-only, backup, analytics, QA and WebView retirement.
- Confirmed there are no active users or operational data; migration/backward compatibility for experimental WebView storage is not required. Existing business logic may be reused only after audit and tests.
- Paused direct integration of Hybrid PRs #42 and #23 pending NATIVE-01 audit.

# Changelog

## Unreleased
- Consolidated agent operating rules into a single operational reference; streamlined the delivery Skill, added a verified Skill index, and documented task-sized commits, evidence-based CI gates and interruption recovery.
- Added RTEP guidance for checkpointed, recoverable long-running repository work; concise chat reporting; and session recovery from committed GitHub state without reducing task scope.


All notable project changes are recorded here. Preview builds are not production-signed releases.

## [0.26.0-preview.1] — 2026-12-05

### Added
- Reusable GitHub Project Phase Delivery skill at `.github/skills/github-project-phase-delivery/SKILL.md`.
- Mandatory Plan-first workflow, per-task commits, next-session handoff and phase release policy.
- Versioned GitHub prerelease workflow for unsigned Android Debug APK previews.
- Gradle support for explicit `APP_VERSION_NAME` and globally unique CI `versionCode` derived from `GITHUB_RUN_ID`.

### Fixed
- Normal pushes no longer run the signed Release workflow or fail due to missing signing secrets.
- Android Debug Build and JavaScript syntax/unit tests run independently of production signing secrets on pull requests.
- Signed Production Release validates secrets and keystore before Gradle.

### Validation
- JavaScript syntax and six Node.js test suites passed.
- Android Debug APK build passed.
- Phase Preview workflow run [47574052781](https://github.com/kian-irani/trader-apk-project/actions/runs/47574052781) passed.
- APK SHA-256: `efccad3c3a1f09213b950e7f4961ab47b8b4d75a27aa7e84633bdc6f8cd627d6`.

### Notes
- This is an unsigned Debug preview for testing only, not a production-signed APK.
- PHASE 26 was subsequently completed; see the `0.26.0-preview.2` entry and `docs/PLAN.md` for final evidence.


## [0.26.0-preview.2] — 2026-12-05

### Added
- Structural HTML/CSS checks for the WebView entry document.
- actionlint validation for all GitHub Actions workflow files.
- CodeQL analysis for Java/Kotlin and JavaScript/TypeScript.
- Explicit manual Gradle build in the CodeQL Java job.

### Validation
- Main JavaScript Tests: run `47575197990` — PASS.
- Main Android Debug Build: run `47575198015` — PASS.
- Main CodeQL Security Analysis: run `47575197979` — PASS.
- Preview release workflow: run `47575354843` — PASS.
- APK SHA-256: `725187d74981ae197fb3a9f5250660ad6d7e169c9a742a2d3477c4ce1d19a169`.

### Notes
- This is an unsigned Debug preview for testing only, not a production-signed APK.
- Dependency Review is unavailable because repository Dependency Graph is not enabled/supported; no third-party runtime dependencies are currently declared in the app module. Reassess dependency scanning before introducing dependencies.
- PHASE 26 is complete; see `docs/PLAN.md` and `docs/releases/phase-26.md` for the final phase record.


## [0.7.0-preview.1] — 2026-12-06

### Added
- Workout catalog, weekly plans, strength/cardio session logging and history.
- Versioned workout storage with validated snapshots, legacy migration and crash recovery.
- Versioned Backup/Restore allowlist for workout exercises, plans, sessions and schema version.
- Legacy backup compatibility that preserves existing workout records.
- Atomic restore journal with rollback and recovery; internal journals are excluded from exports.
- WebView-safe in-app restore confirmation.
- Preview release workflow now runs all ten JavaScript/static suites before APK creation.

### Validation
- PR #39 merged as `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`.
- PR CI: JS `47593048997`, Android Debug `47593048960`, Web PWA `47593048959`, CodeQL `47593048953` — PASS.
- Main CI: JS `47593215591`, Android Debug `47593215567`, Web PWA `47593215623`, CodeQL `47593215581`, Pages Deploy `47593215606` — PASS.
- Preview workflow [47593235668](https://github.com/kian-irani/trader-apk-project/actions/runs/47593235668) — PASS.
- APK SHA-256: `5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a`.

### Notes
- [GitHub prerelease](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1), artifact ID `15963113462`.
- Unsigned Debug APK for preview/testing only; not a production-signed release.
- Workout reminders and physical-device QA remain open.


## Historical — Native Android UX prototype (PR #42; closed unmerged)

### Added
- Native Android toolbar and five-destination bottom navigation.
- Native overview screens for Home, Planner, Checklist, Trading and Reports, backed by bounded snapshots.
- Native Planner/Checklist completion controls using the existing WebView persistence path, with rollback on failed writes.
- Native manual journal-entry dialog; no MT5 order or position commands.
- Persian/Arabic digit normalization for numeric input and JUnit parser coverage.

### Validation
- PR #42 HEAD 65f7c59c80316f13ac53263f83bf7a3916e55863.
- JavaScript Tests run 47597263032 — PASS.
- Android Debug run 47597263009 — PASS.
- Web PWA Validation run 47597263035 — PASS.
- CodeQL run 47597263067 — PASS.

### Notes
- PR #42 was closed without merge; its branch is retained only as historical reference and is not a release candidate.
- Detailed CRUD, trade editing/images and some secondary screens remain in WebView.
- Physical-device installation, upgrade and interaction QA are pending; no preview release is claimed.


## Unreleased — Project governance and risk-based testing
- Added the comprehensive project-level instruction charter `MASTER_PROJECT_INSTRUCTIONS.md`.
- Formalized risk-based test selection and anti-over-testing rules in Agent Operations and Build/Test documentation.
- Clarified that targeted validation reduces redundant local work but does not bypass required PR CI or branch protection.
- Verified PR #54 head `62b8ecea2586ae9867c7`: JavaScript Tests `47642887443`, Android Debug `47642887396`, CodeQL `47642887415` — PASS.
