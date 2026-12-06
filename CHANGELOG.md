# Changelog

All notable project changes are recorded here. Preview builds are not production-signed releases.

## [Unreleased]

### Added
- Health Connect sleep import now follows all pages within explicit safety limits and exposes result counts in Native and Web Settings.
- Sleep timestamps use source endpoint offsets and epoch-derived duration, preserving DST transitions.

### Fixed
- Imports no longer silently stop after the first 100 records or infer a timezone when source offsets are missing.
- Repeated tokens, provider failures, timeouts, permission revocation, invalid durations and overlaps fail safely without partial writes; manual records remain authoritative.


### Fixed
- MT5 Auto Journal now requires explicit user consent; fresh installs and legacy preferences without a consent marker default to OFF.
- Disabling Auto Journal preserves previously stored notifications; queue deletion requires a separate count-aware confirmation.
- Native Settings displays independent Listener/Auto Journal state, stored notification count and latest receive time.

### Validation
- P0 #48 code SHA `ed0fac420df3deb64121e136a4f29011093c3358` passed JavaScript, Android Debug/JUnit/APK, Web PWA and CodeQL workflows. Device QA remains pending.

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


## Unreleased — Native Android UX follow-up (PR #42; not merged)
- Consolidated agent operating rules into a single operational reference; streamlined the delivery Skill, added a verified Skill index, and documented task-sized commits, evidence-based CI gates and interruption recovery.
- Added RTEP guidance for checkpointed, recoverable long-running repository work; concise chat reporting; and session recovery from committed GitHub state without reducing task scope.

### Fixed
- Preserve the Trading destination after a successful Native manual journal save. The save callback no longer invokes the initial full Native sync that reset the active section to Home.
- Add a static regression assertion covering the post-save navigation behavior.

### Validation
- HEAD `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f`: JavaScript Tests run `47627119581` PASS; Web PWA run `47627119527` PASS; Android Debug `47627119548` and CodeQL `47627119508` pending at documentation time.
- PR #42 remains open; physical-device QA is pending. No new preview release is claimed.


### Follow-up validation update — 2026-12-06

- JavaScript Tests run `47627119581` — PASS.
- Web PWA Validation run `47627119527` — PASS.
- Android Debug run `47627119548` — PASS.
- CodeQL run `47627119508` — PASS for Java/Kotlin and JavaScript/TypeScript.
- These checks ran on code/test HEAD `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f`; subsequent commits through `آخرین Commit مستنداتی شاخه (مقادیر HEAD را از خود PR بخوان)` changed documentation only.
- PR #42 is one commit behind main and currently not mergeable; physical-device QA remains pending. No Preview release is claimed.


## 2026-12-06 — Native UX PR #42 follow-up

- Fixed the Native journal-save navigation regression and added a static regression assertion.
- Verified CI on code/test SHA `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f`: JavaScript `47627119581`, Android Debug `47627119548`, Web PWA `47627119527`, CodeQL `47627119508` — all PASS.
- PR #42 remains open and unmerged. Branch divergence from main (37 ahead / 1 behind) and physical-device QA remain release blockers; no new Preview was published.


## Unreleased — Native Android UX (PR #42; not merged)

### Added
- Native Android toolbar and five-destination bottom navigation.
- Native overview screens for Home, Planner, Checklist, Trading and Reports, backed by bounded snapshots.
- Native Planner/Checklist completion controls using the existing WebView persistence path, with rollback on failed writes.
- Native manual journal-entry dialog; no MT5 order or position commands.
- Persian/Arabic digit normalization for numeric input and JUnit parser coverage.

### Validation
- Code/test SHA `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f`: JavaScript run `47627119581`, Android Debug `47627119548`, Web PWA `47627119527`, CodeQL `47627119508` — all PASS.
- A later regression fix preserves the Trading destination after Native journal save; it is included in the same validated code/test SHA.

### Notes
- PR #42 remains open and is not merged.
- Detailed CRUD, trade editing/images and some secondary screens remain in WebView.
- Physical-device installation, upgrade and interaction QA are pending; no Preview release is claimed.


## Unreleased — onboarding, settings and MT5 notification controls (PR #42)

### Added
- Resumable first-run welcome wizard with routine and trading preference setup; existing installs are preserved and can reopen setup from Settings.
- Dedicated Settings destination through the Android toolbar.
- Separate status for Android notification permission and MetaTrader Notification Listener permission.
- Settings-based MT5 Auto Journal switch synchronized with native notification ingestion; disabling it stops collection and clears the pending queue.
- Notification permission is now requested only after an explicit user action.

### Validation
- HEAD `b80ac0557281798988c6655e559d100abe8ec625`: JavaScript `47630706580`, Android Debug `47630706582`, Web PWA `47630706558`, CodeQL `47630706566` — all PASS.
- Test artifact ID `15978833930`; no public Preview/Production release. Device QA pending.
- Health Connect sleep integration is not included in this change.
undefined

### Health Connect sync refinement (latest branch; CI pending)
- Added opt-in foreground auto-sync after READ_SLEEP grant, on app open/resume at most once per local day.
- Manual 30-day import remains available; no background sync service is included.
- This refinement follows validated head `0910a07d...`; latest-head CI and device QA are pending.


### Final CI for Health Connect foreground auto-sync
- Code/config HEAD `0b0b3f19b197554a331bdea7ed1f2adc73af9e6c`: JS `47632120741`, Android Debug `47632120707`, Web PWA `47632120822`, CodeQL `47632120843` — all PASS.
- Test artifact `15980332453`; expires 2026-12-20. This is not a public release.
- Latest documentation-only commits require fresh CI on the resulting branch HEAD; device QA remains pending.


### Latest validated HEAD after SDK 36 alignment
- `757382ddfb72563626b29240cbedee490541af63`: JS `47632531555`, Android Debug `47632531597`, Web PWA `47632531556`, CodeQL `47632531558` — all PASS.
- Debug APK artifact `15980163953` (expires 2026-12-20). No Preview/Production release; device QA pending.
undefined

### Final Native Settings CI
- Validated HEAD `7d02fb0276c3a5dc85dd43324f795116c7b0183d`: JS `47634474345`, Android Debug `47634474376`, PWA `47634474346`, CodeQL `47634474322` — all PASS.
- Test APK artifact `15981153297` expires 2026-12-20. Documentation-only record follows; no app code changed. No public Preview release; device QA pending.


### Sleep form navigation and error-message hardening — open PR #42

#### Fixed
- Fixed the Native Settings > Sleep shortcut so it reveals editable WebView details before scrolling to the sleep form; the old path reset the detail state and left the form hidden behind Native Home.
- Added static regression checks for the navigation state and sleep date/time/reminder/quality/notes/save/start/wake controls.
- Replaced Health Connect exception text in user-facing status messages with fixed Persian recovery messages to avoid leaking internal provider details.

#### Commits
- Sleep navigation fix: `b26c571e49041fcb8142acea26883f43035b3f68`.
- Sleep UI regression assertions: `cb3d2486d16de6ab42cadd126eee1f670816578a`.
- Health Connect error hardening and regression test: `96c6c42594512b926e04c594ff9f2ca04180c11c` and `5da9f31388771d350a3f0d6da118a56fa31b99a0`.

#### Validation status
- Previous HEAD `e354f340...` passed JavaScript `47635919887`, Android Debug/JUnit/APK `47635919934`, Web PWA `47635919932` and CodeQL `47635919941`.
- Those runs predate the sleep-navigation and static-test commits. Exact-head CI for the latest branch commit is still pending; no new APK or Preview release is claimed.
- Physical-device QA remains pending.


### Full repository audit and prioritized remediation — 2026-12-06

- Added `docs/REPOSITORY_AUDIT_2026-12-06.md` with code, Android/Web UX, MT5, Health Connect, PWA, security and CI findings.
- Added actionable backlog Issues #48–#53 and ranked them P0/P1/P2 in `docs/PLAN.md`.
- Fixed the sleep-navigation static regression assertions to test executable navigation code and actual DOM selector wiring; final JS suite passed.
- Exact audit HEAD passed JavaScript, Web PWA, Android Debug/JUnit/APK and CodeQL workflows.
- P0 Auto Journal opt-in/queue preservation and physical-device QA remain open; no Preview/Production release is claimed.


### Exact-head CI and MT5 package allowlist — 2026-12-06

- Added exact Android package allowlisting for official MetaQuotes MT5/MT4 notification sources and unit tests; unrelated/broker-branded package IDs are rejected unless explicitly verified.
- P0 #48 explicit Auto Journal opt-in, queue preservation and confirmation-gated clearing remain implemented in PR #42.
- Exact HEAD `14107bab29fc2c34595edf3ba6eb819738f49f8b`: JavaScript #47640258623, Web PWA #47640258630, Android Debug/JUnit/APK #47640258571, CodeQL #47640258577 — all PASS.
- Test artifact #15983653065; SHA-256 `58dfa1bc13b05dc870c91312c1caae9c9f8b15379ed2c98a03731d25113ea1f3`; expires 2026-12-20. Not a Preview/Production release.
- PR #42 remains open/unmerged. Physical-device QA remains pending. P1 #49 is partially complete; dedupe, reconnect replay, queue reliability and ambiguous event matching remain open.


### Validation
- HC-50 pagination/timezone hardening passed JavaScript Tests #47650218363, Android/JUnit #47650218287, Web PWA #47650218280 and CodeQL #47650218306 on SHA `3ca0497f5da5862da8b6ace14e9776340b1e34bf`. Debug APK artifact #15987577803 is for device testing only; Galaxy A53 QA remains pending.
