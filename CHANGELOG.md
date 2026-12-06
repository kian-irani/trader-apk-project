# Changelog

All notable project changes are recorded here. Preview builds are not production-signed releases.

## [Unreleased] — Android-first native dashboard work (PR #33)

### Added
- Native Android dashboard views for Checklist, Trading and Reports, completing the five-destination read-only overview set with Home and Planner.
- Bounded read-only JavaScript Bridge snapshots for checklist progress, current trading journal/positions and report metrics.
- Native Back navigation from editable WebView details to the corresponding Native overview.
- Native Checklist and Planner completion controls backed by the existing WebView event handlers and daily localStorage keys; no parallel Native storage.
- Native Planner/Checklist controls now roll back on localStorage write failure and display a Persian error message instead of leaving an unsaved checked state.
- Static regression assertions for Native routes, Bridge contracts, payload limits, live synchronization and Web/Android asset parity.

### Changed
- Android documentation now describes the current hybrid Native/WebView architecture; editable forms remain in WebView.
- The Web branch uses «آمار» as the Reports subpage label to avoid repeating the parent «گزارش» destination.

### Validation status
- Web/Android HTML and service-worker mirror parity: source-level comparison PASS.
- Latest PR head: `6eb981652caa9ef34c7332f448bbcf98e1897049`; no check-runs are registered for this head yet.
- JavaScript Tests, Android Debug APK, CodeQL, Web PWA Validation and device QA for the latest Native dashboard additions: NOT VERIFIED / PENDING.
- PR #33 remains open and Draft; no release or merge is claimed.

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

- Merged PR #38: versioned local WorkoutStore and Android asset mirror.
- Merged PR #39: versioned Backup/Restore with validation, legacy preservation, journal rollback and recovery.
- Merged PR #40: distinct Reports/Analysis navigation and page headings; PWA cache invalidation.

- Synchronized Native UX branch with main merge commit 556c07c0ea1a7b6d1288913c0260887c57c34f1a; retained WorkoutStore and Backup/Restore integrations.
- Native branch Service Worker cache advanced to lta-web-v5 with canonical/Android asset parity.

- Native Trading dashboard adds a manual journal-entry dialog backed by the existing journal save handler; no MT5 order execution is introduced.
