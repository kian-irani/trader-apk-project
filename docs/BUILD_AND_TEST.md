# Build and Test Baseline

## Repository baseline
- Android app: Java + WebView.
- Main UI: app/src/main/assets/index.html.
- MT5 parser: app/src/main/assets/mt.js.
- Parser tests: tests/mt.js.
- Android shell: MainActivity.java, MtListener.java, Alarms.java, Notes.java.
- Workflows: `.github/workflows/javascript-tests.yml` (syntax + ten JavaScript/static suites), `.github/workflows/android-build.yml` (Debug APK on PR/push), `.github/workflows/build.yml` (manual signed Production Release), `.github/workflows/phase-preview-release.yml` (versioned unsigned Debug APK GitHub prerelease on `release/phase-*` branch push), `actionlint` is integrated into `.github/workflows/javascript-tests.yml`; `.github/workflows/codeql.yml` runs Java/Kotlin + JavaScript/TypeScript analysis. Dependency Review was attempted but GitHub reported that Dependency Graph is not enabled/supported for this repository, so the failing workflow was removed and the limitation is tracked in Plan.

## Local commands
- MT5 parser tests: `node tests/mt.js`
- Dashboard helper tests: `node tests/dashboard.js`
- Planner helper tests: `node tests/planner.js`
- Sleep helper tests: `node tests/sleep.js`
- Habit helper tests: `node tests/habits.js`
- Workout helper tests: `node tests/workouts.js`
- Workout UI parser tests: `node tests/workout-ui.js`
- Workout storage tests: `node tests/workout-store.js`\n- Backup/Restore tests: `node tests/backup.js`\n- Static HTML/CSS structure checks: `node tests/static-assets.js`
- Android Debug APK: `gradle --no-daemon clean assembleDebug` (preview version name can be set with `APP_VERSION_NAME`; CI `versionCode` uses global `GITHUB_RUN_ID` to remain unique across workflows).
- Android Release APK: `gradle :app:assembleRelease` (requires secure signing configuration; GitHub Release workflow is manual-only).

## Verified test results for PHASE 02

### Source-level checks
- MT5 parser suite: PASS; recognized event formats, order/deal linking, SL/TP changes, duplicate delivery, account masking, pending orders, partial close, missing entry and unknown text all passed.
- Inline JavaScript syntax compilation: PASS.
- CSS style-tag and brace structure: PASS.
- All eight legacy content sections preserved: PASS.
- MT5 parser source unchanged by UI work: PASS.
- Next-activity selection: PASS for before-first, active, overnight and end-of-day wrap cases.
- Daily checklist progress binding: PASS.
- Five primary navigation groups and eight secondary section controls: PASS.
- Navigation runtime simulation: PASS for Home, Trading, Positions and Reports selection.
- Journal edit action and browser history routing: source-level simulation PASS.
- Tehran date binding, dark-default tokens, reduced-motion and component-state styles: source checks PASS.

### GitHub Actions
- Android Debug APK: **PASS** — run [47564617808](https://github.com/kian-irani/trader-apk-project/actions/runs/47564617808).
- Artifact: TraderJournal-APK, artifact ID 15951432789.
- Android Release workflow: **FAIL** — run [47564617916](https://github.com/kian-irani/trader-apk-project/actions/runs/47564617916). It stops at signing-key restore because repository Secret `KEYSTORE_B64` is not configured.
- No keystore, password or signing secret was added to the repository.

## Deferred validation
- Full live WebView interaction and visual rendering on a physical device/emulator: deferred to PHASE 24. It is not claimed as passed.
- Broader Android alarm, Notification Listener, restart and battery-restriction testing: PHASE 20 and PHASE 24.

## Test policy
- Never claim a test passed unless its output or successful Actions run is available.
- Run parser tests for every parser change.
- Run Android Debug build for Android/asset integration changes.
- Release signing must remain separate from Debug and must not require secrets for debug validation.
- Never commit a keystore, password, token or encoded signing key.
- UI source review and automated checks may proceed without a user screenshot; device rendering is an additional QA layer.


## PHASE 03 dashboard summary checks
- Added pure helpers in app/src/main/assets/dashboard.js.
- Added tests/dashboard.js with 10 cases: next activity, active item, overnight schedule, day wrap, empty schedule, closed market, valid/invalid session labels, planned sleep, activity count and unknown sleep.
- Dashboard helper tests: PASS (10/10).
- Existing MT5 parser tests: PASS.
- Inline app JavaScript syntax: PASS.
- CSS structure: PASS.
- Android Debug APK: PASS — Actions run [47565031753](https://github.com/kian-irani/trader-apk-project/actions/runs/47565031753).
- Artifact: TraderJournal-APK, artifact ID 15950189947.


### PHASE 03 GitHub Actions
- Debug APK build: PASS — run 47565031753; artifact 15950189947.
- Release build: FAIL — run 47565031765; logs confirm KEYSTORE_B64 is missing.


## PHASE 04 structured planner checks
- Added app/src/main/assets/planner.js and tests/planner.js.
- Planner unit tests: PASS (13/13).
- Existing MT5 parser tests: PASS.
- Inline app JavaScript syntax: PASS.
- CSS structure: PASS.
- Generated baseline routine conflict scan: PASS (0 conflicts across all seven weekdays).
- Source checks: structured tasks merge into daily schedule, daily checklist uses stable IDs, backup allowlist includes tasks, reminder lead handles midnight rollover.
- Android Debug APK for this branch: pending merge-triggered CI.
- Full device Alarm/interaction QA: pending PHASE 24.


## PHASE 04 Android integration build
- Android Debug APK: PASS — Actions run [47565598489](https://github.com/kian-irani/trader-apk-project/actions/runs/47565598489).
- Artifact: TraderJournal-APK, artifact ID 15952405096.
- Build includes planner.js and the structured recurring task UI.
- Device-level persistence and alarm delivery remain deferred to PHASE 24.


## Planner categories validation
- Category normalization: PASS for all eight supported categories.
- Unknown category fallback: PASS.
- Category persists in local task records and appears in task list: source checks PASS.
- Planner helper tests: PASS (14/14).
- MT5 parser tests and inline JavaScript syntax: PASS.
- Android Debug APK for this category branch: pending merge-triggered CI.


## Planner status and weekly-view validation
- Daily status model: PASS for Planned, Started, Done, Skipped, Cancelled and Rescheduled.
- Legacy boolean completion values migrate to Done/Planned without changing the existing rtd store.
- Weekly view renders all seven weekdays from the same routine/task source: source-level check PASS.
- Status persistence uses separate rtstYYYY-MM-DD keys; legacy rtd completion data remains intact.
- Backup allowlist includes the new daily status keys.
- Planner helper tests: PASS (17/17).
- MT5 parser tests and inline JavaScript syntax: PASS.
- Android Debug APK for this branch: pending merge-triggered CI.


## PHASE 04 one-day rescheduling and Android alarms
- One-day override helper: PASS; preserves duration, ID and metadata. Cross-midnight one-day moves are rejected to avoid duplicating the next recurring occurrence.
- Original weekly alarm suppression: PASS, including reminders whose lead time falls on the previous weekday.
- One-time reminder calculation: PASS, including midnight rollover and overdue reminder handling.
- One-time alarm key is stable per date/task/target time.
- Android Alarms.java persists fired one-time keys in SharedPreferences to prevent duplicate reminders after WebView reload.
- Fired one-time alarms are removed; weekly alarms remain; stale pending alarm is cancelled when schedule becomes empty.
- Planner helper tests: PASS (26/26).
- MT5 parser tests and inline JavaScript syntax: PASS.
- Android Debug APK for this branch: pending merge-triggered CI.
- Notification Snooze action: deferred to PHASE 20.
- Device-level alarm delivery: deferred to PHASE 24.


## PHASE 04 final Android build
- Android Debug APK: PASS — [Actions run 47566734033](https://github.com/kian-irani/trader-apk-project/actions/runs/47566734033).
- Artifact: TraderJournal-APK, artifact ID 15951933669.
- Build includes recurring task CRUD, weekly view, daily statuses, per-day overrides and one-time Android alarms.
- Planner helper tests: PASS (26/26).
- MT5 parser tests: PASS.
- Inline JavaScript syntax and CSS structure: PASS.
- Device alarm/persistence QA remains in PHASE 24; Notification Snooze remains in PHASE 20.


## PHASE 05 sleep tracking checks
- Sleep helper tests: PASS (15/15).
- Planner helper tests: PASS (26/26).
- MT5 parser tests: PASS.
- Inline app JavaScript syntax: PASS.
- CSS structure and unique IDs: PASS.
- Overnight duration and manual correction: PASS.
- Sleep records and configurable pre-bed reminder are included in Backup/Restore.
- Android Debug APK for this branch: pending merge-triggered CI.
- Device wake/alarm delivery QA: PHASE 24.


## PHASE 05 final Android build
- Android Debug APK: PASS — [Actions run 47567509237](https://github.com/kian-irani/trader-apk-project/actions/runs/47567509237).
- Artifact: TraderJournal-APK, artifact ID 15952074717.
- Build includes sleep.js, sleep log dashboard, manual correction, quality tracking and configurable pre-bed reminder.
- Sleep helper tests: PASS (15/15).
- Planner helper tests: PASS (26/26).
- MT5 parser tests: PASS.
- Inline app JavaScript syntax, CSS structure and unique IDs: PASS.
- Device alarm delivery QA remains in PHASE 24; Notification Snooze remains in PHASE 20.


## PHASE 06 habit tracker checks
- Habit helper tests: PASS (20/20).
- Sleep helper tests: PASS (15/15).
- Planner helper tests: PASS (26/26).
- MT5 parser tests: PASS.
- Inline app JavaScript syntax: PASS.
- CSS structure and unique IDs: PASS.
- Backup validation for habits and per-day habit logs: PASS.
- Android Debug APK for this branch: pending merge-triggered CI.


## JavaScript CI workflow
- Added `.github/workflows/javascript-tests.yml`.
- Runs on pushes to main, pull requests targeting main and manual dispatch.
- Validates all standalone JavaScript files with `node --check`, then executes ten suites with Node.js 20: MT5, Dashboard, Planner, Sleep, Habits, Workouts, Workout UI, Workout Store, Backup/Restore and Static Assets.
- Full workflow run result: pending PR validation.


## PHASE 07 workout model foundation
- Added `app/src/main/assets/workouts.js` with pure exercise, weekly plan, strength/cardio session, validation and analytics helpers.
- Added `tests/workouts.js` with 17 unit cases.
- Added workout tests to `.github/workflows/javascript-tests.yml`.
- Local Node.js execution: PASS (17/17 tests).
- GitHub Actions execution for the new test suite: pending confirmation after the workflow update.
- Android UI integration, workout storage and Backup/Restore are implemented; workout reminders and physical-device QA remain pending.


## CI root-cause analysis and correction (PHASE 26)

### Verified failure
- Failed Actions run: [47571345373](https://github.com/kian-irani/trader-apk-project/actions/runs/47571345373).
- Failed job: `apk` (job ID `145834674696`).
- Failed step: `Restore signing key`.
- Exact cause in the job log: GitHub Actions Secret `KEYSTORE_B64` was empty/missing. The Release build itself was skipped; this was not an Android compiler error.
- On the same observed push, the Debug APK workflow [47571345333](https://github.com/kian-irani/trader-apk-project/actions/runs/47571345333) and JavaScript Tests [47571345278](https://github.com/kian-irani/trader-apk-project/actions/runs/47571345278) succeeded.

### Workflow policy after this change
- `.github/workflows/build.yml`: manual `workflow_dispatch` only. It first validates JavaScript syntax and runs all six suites (MT5, Dashboard, Planner, Sleep, Habits, Workouts), then validates both `KEYSTORE_B64` and `KEYSTORE_PASS`, decodes the keystore, and verifies alias `trader` before invoking Gradle. A missing/invalid signing secret can fail only a deliberately requested Release run; it cannot fail an ordinary push. Any failed test or Gradle build stops artifact upload and publication.
- `.github/workflows/android-build.yml`: runs on push to `main`, pull requests to `main`, and manual dispatch. Debug APK is independent of signing secrets.
- `.github/workflows/javascript-tests.yml`: runs MT5, Dashboard, Planner, Sleep, Habits and Workouts unit suites on push and pull request.
- PR validation for this branch: pending Actions results; do not merge until all required checks are green.

### Local test command set
```bash
node tests/mt.js
node tests/dashboard.js
node tests/planner.js
node tests/sleep.js
node tests/habits.js
node tests/workouts.js
gradle --no-daemon clean assembleDebug --stacktrace
```


## Pull Request CI validation — PR #18
- Validated PR head before the final Plan handoff: `1142cb0355c6a10222c23e0757e9c030d36717bd`.
- JavaScript syntax and all six unit suites: **PASS**, run [47573043680](https://github.com/kian-irani/trader-apk-project/actions/runs/47573043680).
- Android Debug APK: **PASS**, run [47573043626](https://github.com/kian-irani/trader-apk-project/actions/runs/47573043626).
- Artifact: `TraderJournal-APK`, ID `15954724057`, SHA-256 `d9a0dc47102f1eb01a4bab7fab780ee5a40144e2f03d76e3dda53623be61cb91`, retention until 2026-12-19.
- The signed Release workflow did not run on the pull request because it is now manual-only.
- These results apply to the stated head SHA; the Plan handoff commit triggers a fresh PR validation before merge.


## Final PR validation before handoff update
- PR: [#18](https://github.com/kian-irani/trader-apk-project/pull/18).
- Validated head: `77916fc40345919ecf71d63ebfdc7e48eb39defd`.
- JavaScript syntax + all six unit suites: **PASS**, run [47573170907](https://github.com/kian-irani/trader-apk-project/actions/runs/47573170907).
- Android Debug APK: **PASS**, run [47573170927](https://github.com/kian-irani/trader-apk-project/actions/runs/47573170927).
- Artifact: `TraderJournal-APK`, ID `15954952339`, SHA-256 `1710fae137a144034f99a1868f600376a21cdc589e117b181ab80717cdb15f0f`, retention until 2026-12-19.
- No Release run was created for the PR, confirming that signing is no longer part of normal PR/push validation.
- The final Plan handoff update changes the PR head; rerun and verify checks for the resulting head before merge.


## CI verification after PR #18 merge
- Merge commit: `6091cd18d5de70570153073b4687f815282f9192`.
- JavaScript Tests on main: **PASS**, run [47573370248](https://github.com/kian-irani/trader-apk-project/actions/runs/47573370248).
- Android Debug APK on main: **PASS**, run [47573370260](https://github.com/kian-irani/trader-apk-project/actions/runs/47573370260).
- The signed Release workflow did not run on ordinary push; it remains manual-only.

## Versioned phase preview publishing
- Build workflow: `.github/workflows/phase-preview-release.yml`.
- Trigger: push to a branch named `release/phase-N-vX.Y.Z-preview.N`.
- It validates JavaScript syntax, runs all six Node test suites, builds a versioned Debug APK, calculates SHA-256, uploads a 90-day artifact and publishes a GitHub prerelease.
- Preview APK is unsigned and labelled for testing; it is not a production-signed release.
- Never reuse an existing tag. Increment the preview sequence for every additional preview.
- Reproducible version example for PHASE 26: `release/phase-26-v0.26.0-preview.1`.
- Before declaring a phase complete, record the release URL, tag, source SHA, run ID, artifact ID and checksum in `docs/PLAN.md` and `docs/PROJECT_STATUS.md`.


## PHASE 26 preview release — published
- Release: [Trader Journal 0.26.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.26.0-preview.1).
- Tag: `v0.26.0-preview.1`; source commit: `ac709595a175d955ac0b2a97c547c1a7768d84fa`.
- Workflow run: [47574052781](https://github.com/kian-irani/trader-apk-project/actions/runs/47574052781) — **PASS**.
- All six JavaScript suites and syntax checks: **PASS** before APK build.
- Versioned Android Debug APK build: **PASS**; checksum step: **PASS**; artifact upload: **PASS**; GitHub prerelease publication: **PASS**.
- Artifact ID: `15955841310`, SHA-256 of APK: `efccad3c3a1f09213b950e7f4961ab47b8b4d75a27aa7e84633bdc6f8cd627d6`.
- Release is a clearly labelled unsigned Debug preview, not a production-signed APK.
- Remaining PHASE 26 gates: automated HTML/CSS and workflow lint; security/dependency scan.


## Static validation and security scan — PR #21
- Head: `471305c3237902ad827bfa2d00d45588d8f9e692`.
- JavaScript syntax, six unit suites, `tests/static-assets.js` and actionlint: **PASS**, run [47574779251](https://github.com/kian-irani/trader-apk-project/actions/runs/47574779251).
- Android Debug APK: **PASS**, run [47574779314](https://github.com/kian-irani/trader-apk-project/actions/runs/47574779314).
- CodeQL Java/Kotlin + JavaScript/TypeScript: **PASS**, run [47574779316](https://github.com/kian-irani/trader-apk-project/actions/runs/47574779316). The Java job builds the Android project manually before analysis because the repository does not contain a Gradle wrapper.
- Dependency Review: GitHub returned that Dependency Graph is not enabled/supported for this repository. The unsupported workflow was removed. The app module currently declares no third-party runtime dependencies; revisit dependency scanning when that changes or when repository Dependency Graph can be enabled.
- A successful CodeQL run is not a claim that no alerts exist; alert details were not available through the connected API in this session.


## Final PHASE 26 verification on main
- PR #21 merge commit: `30bd9264f7c5c1eeba5156024761a0eae3844da3`.
- JavaScript Tests + static HTML/CSS + actionlint: run [47575197990](https://github.com/kian-irani/trader-apk-project/actions/runs/47575197990) — **PASS**.
- Android Debug APK: run [47575198015](https://github.com/kian-irani/trader-apk-project/actions/runs/47575198015) — **PASS**.
- CodeQL Java/Kotlin + JavaScript/TypeScript: run [47575197979](https://github.com/kian-irani/trader-apk-project/actions/runs/47575197979) — **PASS**.
- Dependency Review could not run because GitHub reported Dependency Graph is not enabled/supported for this repository. No third-party runtime dependency is declared in `app/build.gradle`; re-open dependency scanning when dependencies are introduced or repository support changes.

## PHASE 26 published preview builds
- [v0.26.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.26.0-preview.1): run `47574052781`, artifact `15955841310`, source `ac709595a175d955ac0b2a97c547c1a7768d84fa`, APK SHA-256 `efccad3c3a1f09213b950e7f4961ab47b8b4d75a27aa7e84633bdc6f8cd627d6`.
- [v0.26.0-preview.2](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.26.0-preview.2): run `47575354843`, artifact `15955922994`, source `30bd9264f7c5c1eeba5156024761a0eae3844da3`, APK SHA-256 `725187d74981ae197fb3a9f5250660ad6d7e169c9a742a2d3477c4ce1d19a169`.


## PHASE 07.4 — Backup/Restore and Preview release evidence

- PR #39 merged as `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`.
- PR CI: JavaScript (ten suites) run `47593048997` PASS; Android Debug `47593048960` PASS; Web PWA `47593048959` PASS; CodeQL `47593048953` PASS.
- Main CI: JavaScript `47593215591` PASS; Android Debug `47593215567` PASS; Web PWA `47593215623` PASS; CodeQL `47593215581` PASS; Pages Deploy `47593215606` PASS.
- Preview: [v0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1), run `47593235668`, source SHA `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`, artifact `15963113462`, APK SHA-256 `5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a`.
- Preview workflow now runs all ten JavaScript/static suites before building. The manual signed Production Release workflow still needs its test list reconciled with the ten-suite CI before a production-signed release.
- APK is an unsigned Debug preview. Install/upgrade, Backup/Restore, data persistence, alarms and navigation on a physical phone remain open for the product owner.


## Native trade-save navigation regression — 2026-12-06

Fix: after a successful Native manual journal save, refresh the existing Trading section rather than calling the initial full Native sync (which emits `sectionChanged(0)` and resets the selected destination to Home). Regression assertions live in `tests/static-assets.js`.

CI on code/test HEAD `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f`:
- JavaScript Tests `47627119581` — PASS.
- Web PWA Validation `47627119527` — PASS.
- Android Debug `47627119548` — PASS.
- CodeQL `47627119508` — PASS for Java/Kotlin and JavaScript/TypeScript.

The branch received documentation-only commits after that validated code/test HEAD; latest docs HEAD is `آخرین Commit مستنداتی شاخه (مقادیر HEAD را از خود PR بخوان)`. PR #42 is one commit behind main and GitHub currently reports it not mergeable. Device QA remains pending; do not merge or publish a Preview until branch divergence is reconciled and device QA is recorded.


## Native UX PR #42 — current verified evidence (2026-12-06)

- PR #42 is open and not merged. The branch was at `a4c83844bf553b65d35b088636ee66b1b3430cc8` before this documentation synchronization.
- `main` is `29318e9f068b1bf5799a5e889869e4fac542a417`; the PR branch is 37 commits ahead and 1 behind (`diverged`). GitHub reports `mergeable=false`.
- Verified CI for code/test SHA `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f`: JavaScript run `47627119581` PASS; Android Debug `47627119548` PASS; Web PWA `47627119527` PASS; CodeQL `47627119508` PASS for Java/Kotlin and JavaScript/TypeScript.
- Documentation-only commits followed the validated code/test SHA. Do not treat those CI runs as validation of the latest documentation HEAD.
- PR #43 documentation merge is the single commit missing from the PR branch, but it changed nine documents also edited on the feature branch. Content-level reconciliation is required; do not force-update or merge blindly.
- Native journal save navigation regression was fixed: successful save preserves the Trading destination instead of triggering the initial full sync and resetting to Home.
- Physical-device install/upgrade, data preservation, RTL, bottom/back navigation and journal-entry interaction remain untested. Do not claim device QA or publish a Preview until the branch is reconciled, CI reruns and owner device QA is recorded.


## Native UX PR #42 — synchronized branch validation

- Validated PR head: `96300061adc0277c7cafad8306c874a81fea3e61`.
- JavaScript Tests run `47628457273` — PASS.
- Android Debug run `47628457253` — PASS; JUnit and APK build completed.
- Web PWA Validation run `47628457366` — PASS.
- CodeQL run `47628457260` — PASS for Java/Kotlin and JavaScript/TypeScript.
- Android test artifact: `TraderJournal-APK`, ID `15978666448`, run `47628457253`, expiration `2026-12-20T08:33:53Z`, archive digest `sha256:b5808e1a6f16626ec33d373b47242c4f03bd26981a787296c94c980bc54ad387`.
- Artifact is for physical-device testing only; it is not a published Preview or Production release. Device QA remains open.


## Planned Android integration validation — not yet implemented

Before enabling Health Connect, verify dependency/API compatibility with the current Android Gradle Plugin, compile SDK and minimum SDK. Add unit/instrumentation coverage for provider missing/outdated, permission grant/revoke, empty result, overlapping sessions, duplicate imports, timezone/DST and manual fallback. Validate backup/restore and schema migration for imported sleep provenance.

For Settings and onboarding, test fresh install, upgrade from existing app data, process death between wizard steps, denied/permanently denied permissions, return from Android Settings, and Web/PWA unsupported states. For MT5 controls, test listener permission separately from Auto Journal preference and confirm disabled ingestion stores no new events.

These are acceptance requirements for Issues #44–#46, not evidence of completed tests.


## CI for Settings and onboarding changes — 2026-12-06

Validated PR HEAD `b80ac0557281798988c6655e559d100abe8ec625`:
- JavaScript syntax and unit tests — run `47630706580` PASS.
- Android Debug/JUnit/APK — run `47630706582` PASS.
- Web PWA validation — run `47630706558` PASS.
- CodeQL — run `47630706566` PASS for Java/Kotlin and JavaScript/TypeScript.

Artifact `TraderJournal-APK` ID `15978833930`, run `47630706582`, expires `2026-12-20T09:00:15Z`. It is an owner test artifact, not a release. Device QA still required: fresh install, existing-data upgrade, wizard resume/skip/edit, Settings navigation, permission grant/deny, MT5 listener off/on and data retention.


## Health Connect sleep import (open PR #42)

The development branch now supports optional, user-triggered import of the last 30 days of sleep sessions from Health Connect. It reads only sleep-session data, retains source provenance locally, deduplicates imports and preserves manual entries. Apps such as Samsung Health must sync their sleep data to Health Connect first. Background sync is not implemented. Device QA is pending; this is not yet in a published APK.


## Health Connect foreground auto-sync validation — pending

The opt-in foreground auto-sync toggle and once-per-local-day guard were added after the validated code/config SHA `0910a07d370cba534f8ac1923a36d88fcc869dc0`. The earlier CI runs and APK artifact do **not** validate these newest commits. Run JavaScript tests, Android Debug/JUnit/APK, Web PWA and CodeQL on the latest branch HEAD before sharing a new test artifact. Device QA must verify grant/revoke and foreground resume; no background-sync test is applicable because background sync is intentionally not implemented.


## Final Health Connect auto-sync validation — 2026-12-06

Validated code/config SHA `0b0b3f19b197554a331bdea7ed1f2adc73af9e6c`:
- JavaScript tests `47632120741` PASS.
- Android Debug/JUnit/APK `47632120707` PASS.
- Web PWA `47632120822` PASS.
- CodeQL `47632120843` PASS.

Artifact `TraderJournal-APK` ID `15980332453`, run `47632120707`, expires `2026-12-20T09:17:21Z`, digest `sha256:9472cd103cf78cfb6393c35baea67ac30fa3cec9f16b45c34378746acf5e1261`. Documentation commits after this SHA are not covered by these runs; rerun CI on latest branch HEAD. Device QA remains required.


## CodeQL SDK alignment — 2026-12-06

The CodeQL Java/Kotlin workflow now installs Android SDK 36 and Build Tools 36.0.0, matching `compileSdk 36` required by Health Connect client 1.1.0. Earlier CodeQL success on the previous workflow is not evidence for this workflow-file change; the new CodeQL run must pass on the resulting HEAD.


## Latest CI after SDK 36 workflow alignment — 2026-12-06

Validated HEAD `757382ddfb72563626b29240cbedee490541af63`:
- JavaScript `47632531555` PASS.
- Android Debug/JUnit/APK `47632531597` PASS.
- Web PWA `47632531556` PASS.
- CodeQL `47632531558` PASS for Java/Kotlin and JavaScript/TypeScript.

Artifact ID `15980163953`, expires `2026-12-20T09:21:51Z`, digest `sha256:fb1f04ab1e9addceb0d2d96799ee7785b24641f1742d7c832976d4f04afc03e5`. No physical-device QA is claimed.


## Latest branch-head verification after docs sync — 2026-12-06

HEAD `640ee5e7aa001943f4b1d8afe6e09fa66458b897`: JavaScript `47632870163` PASS; Android Debug/JUnit/APK `47632870147` PASS; Web PWA `47632870149` PASS; CodeQL `47632870144` PASS.

Artifact ID `15980755663`, expires `2026-12-20T09:25:29Z`, digest `sha256:5b7316f297c4b1cd837de8170dde4cc5956570e97a7e44ac4796c586c8ecf30a`. This is not a public release. Device QA remains pending.


## Native Settings (open PR #42)

Android Settings is now a fully native RTL screen with real permission states and actions for app notifications, MT5 Auto Journal and Health Connect. The browser/PWA retains a WebView/HTML Settings fallback. The first-run wizard remains a WebView-rendered flow but is displayed full-screen above the Native shell. Automated checks pass; physical-device QA is pending. This work is not yet in a published APK.


## Final Native Settings branch validation — 2026-12-06

Validated HEAD `7d02fb0276c3a5dc85dd43324f795116c7b0183d`:
- JavaScript `47634474345` PASS.
- Android Debug/JUnit/APK `47634474376` PASS.
- Web PWA `47634474346` PASS.
- CodeQL `47634474322` PASS.

Artifact ID `15981153297`, expires `2026-12-20T09:43:32Z`, digest `sha256:108c8598747c64824152aba232fc04c8e89e485ffc00dff2b5d037b5f021a00a`. Subsequent commit records only this validation; app code unchanged. Device QA remains pending.


## UX-SLEEP-01 regression coverage — 2026-12-06

- `tests/sleep.js` covers the pure sleep model: overnight duration, start/wake flow, manual save/correction, quality, weekly summary, Health Connect provenance and deduplication.
- `tests/static-assets.js` now checks that `MainActivity.openSleepSettings()` sets `showingHomeDetails`, calls `updateNativeNavigation(0)`, does not call `navigateToSection(0)`, and scrolls to `.sleep-panel`.
- Static assertions also verify the presence and handler wiring for date, bedtime, wake time, reminder, quality, notes, manual save, start-sleep and record-wake controls.
- The Android navigation fix is in commit `b26c571e49041fcb8142acea26883f43035b3f68`; regression assertions are in `cb3d2486d16de6ab42cadd126eee1f670816578a`.
- The last four green workflows (JS `47635919887`, Android `47635919934`, PWA `47635919932`, CodeQL `47635919941`) ran on the earlier HEAD `e354f340...`, before this fix. No exact-head CI run has been observed for `cb3d2486...`; do not treat those older checks as validation of the new code/tests.
- Physical-device QA is required to confirm opening Settings > Sleep, saving/editing a record, app restart persistence and the full interaction on the target Android phone.


## Full repository audit — exact-head validation record (2026-12-06)

Audit report: `docs/REPOSITORY_AUDIT_2026-12-06.md`.

HEAD `b95b02673eff04d8c214f5df215eb264f131b400`:
- JavaScript Tests run 47636921259 — PASS (includes all ten JS/static suites).
- Web PWA Validation run 47636921262 — PASS (canonical web/Android mirror, JS syntax, Python syntax).
- Android Debug/JUnit/APK run 47636921253 — PASS.
- CodeQL run 47636921268 — PASS for Java/Kotlin and JavaScript/TypeScript.
- APK artifact 15981778307; SHA-256 `81d38b8e4b74b37a8b3e8c3ed3c739a262fc0e74bea2c8ef25d29962467f3492`; expires 2026-12-20T10:11:18Z. This is a test artifact, not a Preview/Production release.

The sleep-navigation static assertions initially produced two false failures because their source slicing/selector assumptions did not match the implementation. They were corrected to strip comments and assert the actual DOM selector handlers. The final JavaScript workflow above passed. Do not treat intermediate failures as product runtime failures, and do not omit them from history.

The audit identified P0/P1/P2 issues #48–#53. In particular, P0 #48 (Auto Journal default-on and pending queue deletion when disabled) must be fixed before public distribution.

No physical-device visual QA, permission round-trip QA, or long-run alarm/notification QA was performed in this session.


## P0 #48 — Auto Journal consent and queue safety — exact code-head validation

Validated code SHA `ed0fac420df3deb64121e136a4f29011093c3358` on PR #42:
- JavaScript Tests run `47639633355` — PASS, including static regressions for consent gating, queue preservation, explicit clearing and Web/Android asset parity.
- Android Debug/JUnit/APK run `47639633390` — PASS, including AutoJournalSettings policy tests.
- Web PWA Validation run `47639633382` — PASS.
- CodeQL run `47639633389` — PASS for Java/Kotlin and JavaScript/TypeScript.
- Test APK artifact `15982494991`; SHA-256 `8da572abeaf62b8945e35a5a7261db5fceba5974a7a9869dc05fb8d846b1f14c`; expires `2026-12-20T10:41:40Z`.

The artifact is a CI Debug APK only, not a Preview or Production release. Physical-device QA for fresh install/upgrade, restart persistence, permission/switch independence and explicit queue clearing remains pending on the owner's Samsung Galaxy A53.


## Exact-head validation — P0 #48 + P1 #49 package allowlist — 2026-12-06

Validated branch HEAD `14107bab29fc2c34595edf3ba6eb819738f49f8b`:
- JavaScript Tests run [47640258623](https://github.com/kian-irani/trader-apk-project/actions/runs/47640258623) — PASS.
- Web PWA Validation run [47640258630](https://github.com/kian-irani/trader-apk-project/actions/runs/47640258630) — PASS.
- Android Debug/JUnit/APK run [47640258571](https://github.com/kian-irani/trader-apk-project/actions/runs/47640258571) — PASS, including Auto Journal consent and official MT4/MT5 package policy tests.
- CodeQL run [47640258577](https://github.com/kian-irani/trader-apk-project/actions/runs/47640258577) — PASS for Java/Kotlin and JavaScript/TypeScript.
- Debug APK artifact [15983653065](https://github.com/kian-irani/trader-apk-project/actions/runs/47640258571), SHA-256 `58dfa1bc13b05dc870c91312c1caae9c9f8b15379ed2c98a03731d25113ea1f3`, expires `2026-12-20T10:48:28Z`.

The artifact is a CI Debug APK, not a public Preview or Production release. Physical-device QA remains pending. P1 #49 is partially implemented: exact official package allowlisting is covered; persistent dedupe, reconnect replay, queue/storage failure and ambiguous event matching are not yet complete.


## MT5 queue reliability regression coverage — P1 #49

For changes to `MtListener` queue behavior, run the Android unit-test workflow (includes `MtQueuePolicyTest`) and JavaScript Tests workflow (includes static assertions in `tests/static-assets.js`). The queue must never evict pending events at capacity; `SharedPreferences.commit()` must be checked and failures must be surfaced. Validate both workflows against the exact final PR head SHA. A source readback or static inspection performed outside CI is not a substitute for executed JUnit/Node tests.


## MT5 position reconciliation regression coverage — P1 #49

The JavaScript test suite `tests/mt.js` covers ambiguous exact-volume closes, ambiguous position modifications, ambiguous partial closes and unique zero-profit closes. Static assertions in `tests/static-assets.js` enforce unique-candidate selection and manual-review behavior. Run the JavaScript Tests workflow on the exact final PR head; do not infer passing behavior from source inspection alone.


## P1 #49 MT5 hardening validation evidence

- JavaScript Tests: run 47648028610, PASS, SHA e68c491ff24063f2325c5dd42f60d4b326d02edf. Includes event dedupe, ambiguous hedged/partial matching, zero-profit and oversized-close regression cases, plus static native-listener/queue guards.
- Android Debug Build and JUnit: run 47648028563, PASS, same SHA; Debug APK uploaded as artifact 15986968115 (SHA-256 91b680f5d8f0cea68620ff4f443fd2e1a8d30ccd20f79f1ec321cc8d33b3d478).
- Web PWA Validation: run 47648028588, PASS, same SHA; Android and web mt.js mirrors match.
- CodeQL Security Analysis: run 47648028641, PASS, same SHA; Java/Kotlin and JavaScript/TypeScript analyses succeeded.
- A follow-up JUnit test now covers the boolean SharedPreferences commit outcome mapping via MtQueuePolicy.fromCommit; exact-head CI must pass before issue #49 is closed.


## Final exact-head validation — P1 #49

All four required workflows passed on final SHA f968456b947b3c39871be8ba6834d8c301ef52a1:
- JavaScript Tests #47648557131 — PASS.
- Android Debug Build/JUnit/APK #47648557079 — PASS.
- Web PWA Validation #47648557058 — PASS.
- CodeQL Security Analysis #47648557135 — PASS (Java/Kotlin and JavaScript/TypeScript).

The follow-up JUnit cases for MtQueuePolicy.fromCommit(true/false) are included in this final SHA. APK artifact 15986983663 (TraderJournal-APK), SHA-256 18f6dd0302f4d107f82798d6275a8cd9caa456bc7dafd70ca71f4b388a657243, expires 2026-12-20. This is a Debug test artifact, not a Preview/Production release.


## HC-50 Health Connect tests — 2026-12-06

- Kotlin/JUnit covers >100 records, empty/repeated tokens, page/record caps, provider failure, permission revocation, cancellation and timeout.
- `tests/sleep.js` covers source offsets, cross-midnight, spring/fall DST, missing offsets, unsafe epochs, >24-hour duration, exact duplicates, overlaps, legacy review and manual-record precedence.
- `tests/static-assets.js` covers pagination wiring, permission-state handling, Native/Web result status and mirror parity.

```sh
node tests/sleep.js
node tests/static-assets.js
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

Exact-head CI and physical-device QA remain separate gates.


## HC-50 final exact-head validation — 2026-12-06

All required workflows passed on SHA `3ca0497f5da5862da8b6ace14e9776340b1e34bf`:
- JavaScript Tests #47650218363 — PASS (includes all `tests/sleep.js` and static-assets checks).
- Android Debug Build/JUnit #47650218287 — PASS (includes `HealthConnectPaginationTest`).
- Web PWA Validation #47650218280 — PASS (Android/Web mirrors verified).
- CodeQL Security Analysis #47650218306 — PASS (Java/Kotlin and JavaScript/TypeScript).
- Debug APK artifact #15987577803; SHA-256 `746d715dbca0f2dcf4d67c6a54aaf980509f07f5ba18248b43da5662204fe667`; expires 2026-12-20. Test artifact only; no public release.
