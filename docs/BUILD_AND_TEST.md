## Current validation state — 2026-12-08

- Canonical main: `6e042a703fad3adb578d4cc22414a759ebdb0487`.
- PR #170 exact head `d17fcd6d64ec0c9633d6b341eba0fa26e378c686`: Android CI `48026859770`, CodeQL `48026859780`, Dependency Review `48026859775`, docs links `48026859901` and artwork export `48026859782` passed. It adds bilingual Persian/English Settings search, ZWNJ/whitespace normalization, filtered sections and explicit no-result UX.
- PR #171 exact head `62b0def4038b5fa34dd7af400378d4872396b5f9`: Android CI `48027108656`, CodeQL `48027108768`, Dependency Review `48027108742`, docs links `48027108684` and artwork export `48027108730` passed. It adds Planner/Today RTL and large-font scroll reachability regression coverage; this is automated Compose/Robolectric QA, not physical-device TalkBack QA.
- PR #165 exact head `f99c0464cb0c9e20842f847a39fefdda4c12d6b4`: Android CI `48027856963`, CodeQL `48027857093`, Dependency Review `48027856935`, docs links `48027857078` and artwork export `48027856966` passed. It adds Room v4→v5 migration/schema v5, nullable account/currency fields, full backup round-trip, explicit MT5 mapping and account/currency-specific financial grouping.
- Post-merge main CI `48028864973` and CodeQL `48028864997` passed on `8ff40ad2bc72ebb3d16f503eeec041b4838779fa`. After PR #169, current main CI `48029718029` and CodeQL `48029718777` are running on `6e042a703fad3adb578d4cc22414a759ebdb0487`; recheck before the next integration.
- PR #169 merged as `6e042a703fad3adb578d4cc22414a759ebdb0487`; baseline workflow `48027875566` successfully rendered, committed and verified the updated onboarding PNG. Exact-head feature CI `48028904846`, CodeQL `48028904852`, Dependency Review `48028904876`, documentation links `48028904771` and artwork export `48028904881` all passed. UX-01 remains partial until full feature-screen migration and visual review are accepted.
- No production-signed release, Play Store release or physical-device QA is claimed. Current published preview remains limited Wellness-only unsigned Debug APK.


## Native Preview release gate — NATIVE-15

- `.github/workflows/release.yml` is a **Debug-preview-only** publisher. It accepts tags matching `vX.Y.Z-preview.N`; stable-looking tags such as `v1.0.0` must not trigger it.
- A preview tag must point to the exact current `main` HEAD. The workflow checks the existing main check-runs for Android Debug/Room, legacy JS/workflow lint, both CodeQL languages and documentation links before it builds.
- The publisher reruns Room/Native architecture/runtime/privacy/quality checks, shared JavaScript syntax/regression suites, workflow consistency/actionlint, Android unit/Compose tests, lint, Roborazzi verification and Debug APK assembly.
- The artifact and prerelease include the APK, `SHA256SUMS`, source commit and workflow-run metadata. The preview tag is immutable; increment the preview sequence instead of replacing a published version.
- This workflow does **not** sign a production APK. No production-signed release workflow or Play Store publication is implied. Physical-device installation/upgrade, notification/Health Connect, restore, TalkBack and performance QA remain independent acceptance gates.

## Root-cause-first failure protocol

Before fixing a failure, capture exact SHA, workflow/run, job, step, command and first causal exception. Classify source/test/schema/configuration/toolchain/dependency/infrastructure/permission/timeout/flaky/visual-baseline failures; separate primary causes from cascading red jobs. Reproduce with the narrowest relevant command, compare against the last known-good environment and write an evidence-backed hypothesis. Fix the cause and add regression coverage. Never disable tests, weaken assertions, hand-edit generated Room JSON, randomly upgrade toolchains, blindly clear caches, repeatedly run clean builds or retry without changing the cause. Re-run the narrow proof first, then directly affected checks and required PR gates on the final exact SHA. Queued, skipped and stale-SHA checks are not PASS. If infrastructure is at fault, record it separately from source defects.

## Parallel phase and integration protocol

Give each workstream disjoint file/module ownership and explicit dependencies. Branch from one verified main checkpoint; avoid shared-file edits and unstable stacked branches. Parallelize independent inspection/light checks, but serialize conflicting writes, commits on the same ref, ref updates and merges. Do not run multiple resource-heavy builds concurrently without a reason. The integrator must start from latest main, transplant only intended changed paths, preserve unrelated files, review additions/modifications/deletions and never apply stale branch trees or stale docs wholesale. Validate one final combined head; any head change invalidates earlier checks.

## Minimum coding and review discipline

Inspect callers, contracts, lifecycle, state, persistence, permissions and data impact before editing. Keep changes minimal and coherent; add regression tests for bug fixes; validate success, error, empty, permission-denied, duplicate/incomplete and boundary states as relevant. Keep domain logic testable, errors visible/recoverable, logs free of sensitive data and UI strings localized. Schema changes require Room-generated snapshots, migrations and data-preservation tests. Do not call placeholders or disabled tests complete.
# Build and Test Baseline

## Compose screenshot capture — UX-00

Roborazzi 1.60.0 + Robolectric Native Graphics renders two deterministic Persian-first Compose screens:

- `NativeScreenshotsTest.onboardingPersianLight`
- `NativeScreenshotsTest.settingsPersianDark`

The host activity is declared in the debug-only manifest and exposed to lint through `debugCompileOnly`; it is not packaged into release. The screenshot-record workflow validates Room snapshots, uses the committed Gradle Wrapper and uploads PNG renders as a review artifact.

Record locally:

```bash
./gradlew --no-daemon :app:recordRoborazziDebug --stacktrace
```

The dedicated record/commit/verify workflow commits generated PNGs only on its restricted branch. For UX-01, regenerate after the semantic palette and persisted Settings changes are combined, then verify pixel-diff on the exact feature PR head. Never disable screenshot verification to hide a visual regression.

## Native Android target baseline — NATIVE-01 / ADR-0001

**Current main toolchain (NATIVE-02 Done):** JDK 17, Gradle Wrapper 8.14.8, AGP 8.13.0, Kotlin 2.3.0, Compose Compiler Plugin 2.3.0, Compose BOM 2026.06.01 (Compose 1.11.4 line), Activity Compose 1.13.0, Navigation Compose 2.9.8, compileSdk 36, targetSdk 36 and minSdk 26. Wrapper distribution SHA-256: `94da89692fc3ca6d2d0ce6bb48548762ea0f1897ba444286f5c7f3759c7af651`. CI executes `./gradlew`. Compose 1.12.0+ requires compileSdk 37 and AGP 9.2+, so the 1.11.4 line remains pinned.

**Current Native runtime:** `NativeMainActivity` is the sole Android launcher. PR #156 removed the legacy WebView Activity, JavaScript bridge, old listener/alarm classes and web asset mirror from the APK. Compose screens include onboarding/settings, Today/Planner/Checklist, Sleep/Habits/Reminders, Wellness, Trading, Reports and Backup/Restore. NATIVE-10 lifecycle/device QA, NATIVE-11 physical-device recovery, NATIVE-12 account/currency normalization, NATIVE-13 accessibility/performance, NATIVE-14 device smoke/parity and NATIVE-15 release gates remain open.

**Historical PR #42 candidate (closed unmerged; reference only):** HEAD dedd408e2b0729a8bf6ee27217f6294cafa9334e; Kotlin plugin 2.3.0, AGP 8.13.0, compileSdk 36, targetSdk 34, minSdk 26. It has seven JVM/JUnit test files and Android CI runs testDebugUnitTest before assembleDebug. Its JavaScript workflow adds trade.js, bringing the Node suite count to eleven. The branch remains WebView-backed and does not use Compose.
- JavaScript Tests #47655950214 — PASS
- Android Debug/JUnit/APK #47655950183 — PASS
- Web PWA Validation #47655950184 — PASS
- CodeQL #47655950373 — PASS
- Physical-device QA — NOT RUN / owner validation pending.

**Historical main validation (before the later CI consolidation):** SHA `999e66e5153d2c03eff5280814b73293725fa243`; Android Debug + JUnit run [47668856239](https://github.com/kian-irani/trader-apk-project/actions/runs/47668856239) PASS; JavaScript Tests [47668856170](https://github.com/kian-irani/trader-apk-project/actions/runs/47668856170) PASS; CodeQL [47668856127](https://github.com/kian-irani/trader-apk-project/actions/runs/47668856127) PASS for both Java/Kotlin and JavaScript/TypeScript.

**Release constraint:** Google Play requires target API 36 or higher for new apps and app updates from 2026-08-31. targetSdk 34 on PR #42 is therefore not a public-release target. See [ADR-0001](adr/ADR-0001-native-android-architecture.md).

> **Native reset:** هدف محصول Native Android است. تست‌های JavaScript و Web/PWA فعلی baseline میراثی‌اند و به‌تنهایی معیار پذیرش قابلیت Native نیستند. کاربر فعال/داده عملیاتی وجود ندارد؛ migration از storage آزمایشی WebView لازم نیست.

## NATIVE-07 validation baseline

- Room schema v2 adds workout plans/sessions/exercise sets, hydration entries, nutrition entries and focus sessions through the reviewed v1→v2 migration. Migration tests preserve every v1 table and row.
- `WellnessBackupCodec` schema v1 covers workout plans/sessions/sets, hydration, nutrition and focus. Round-trip and invalid-reference tests run in Android unit tests. This is a wellness-domain backup boundary, not the unified app-wide NATIVE-11 backup/restore.
- NATIVE-07 Compose tests cover workout plan/session/set creation, confirmed deletion of sets/sessions/focus, hydration logging/edit/delete confirmation, nutrition optional values/edit/delete confirmation and focus session creation.
- Exact-head PR checks for NATIVE-07 passed Android unit/Compose tests, Android lint, Debug APK, Room schema preflight, Native privacy guards, legacy JS regression, workflow consistency and actionlint. No physical-device QA is included.

## Legacy repository baseline (main before NATIVE-02)
- Android app on main: Java + WebView (legacy baseline; not the approved target architecture).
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
- Workout storage tests: `node tests/workout-store.js`
- Backup/Restore tests: `node tests/backup.js`
- Static HTML/CSS structure checks: `node tests/static-assets.js`
- Android Debug APK: `./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug` (preview version name can be set with `APP_VERSION_NAME`; CI `versionCode` uses global `GITHUB_RUN_ID` to remain unique across workflows).
- Android Release APK: `./gradlew :app:assembleRelease` (requires secure signing configuration; GitHub Release workflow is manual-only).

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
- Historical PHASE 26 workflow validated six Node suites; current main JavaScript workflow runs ten suites, and the PR #42 branch adds trade.js for eleven. The preview workflow builds a versioned Debug APK, calculates SHA-256, uploads an artifact and publishes a GitHub prerelease.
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


## شواهد CI بازطراحی Native Android — PR #42 (2026-12-06)

PR: https://github.com/kian-irani/trader-apk-project/pull/42 — HEAD dedd408e2b0729a8bf6ee27217f6294cafa9334e، وضعیت Open و هنوز Merge نشده.

| Workflow | Run ID | نتیجه |
|---|---:|---|
| JavaScript Tests | 47655950214 | PASS |
| Android Debug Build | 47655950183 | PASS |
| Web PWA Validation | 47655950184 | PASS |
| CodeQL Security Analysis | 47655950373 | PASS |

این نتایج فقط CI روی commit فوق را اثبات می‌کنند. نصب/ارتقای APK، back navigation، تعامل RTL و حفظ داده روی Samsung Galaxy A53 هنوز Device QA نشده‌اند. تا ثبت تست دستگاه، از این CI به‌عنوان شواهد QA فیزیکی یا مجوز انتشار Preview استفاده نشود.


## ChatGPT client freeze/crash mitigation during repository work

This section concerns the development workflow, not the Trader Journal runtime.

- Keep each user-facing progress report compact; avoid printing full source files, large diffs, full CI logs or repeating earlier reports.
- Store durable details in Plan, technical docs, commits and Actions logs. Record the exact commit SHA and test/run identifiers at each checkpoint.
- For a long task, complete a small independently verifiable unit, commit it, update the handoff, then continue. Do not stop or omit required tests merely to reduce response size.
- If the ChatGPT mobile app freezes/closes, reopen the project and resume from the latest committed branch/Plan handoff. Do not assume an interrupted response continued executing.
- If the app itself remains unstable, OpenAI's current guidance is to restart the app, update it, check service status, compare behavior on web and another network, and reinstall only if the issue persists. See [mobile app troubleshooting](https://help.openai.com/en/articles/7910461-troubleshooting-chatgpt-mobile-app) and [error-message troubleshooting](https://help.openai.com/en/articles/7996703-troubleshooting-chatgpt-error-messages). These steps do not replace repository checkpoints.
- No test result, build, PR merge or release may be inferred from a checkpoint; only recorded execution evidence counts.

## Agent workflow and session recovery
- Repository rules: AGENTS.md.
- Operational workflow: [docs/AGENT_OPERATIONS.md](AGENT_OPERATIONS.md).
- Delivery Skill: [.github/skills/github-project-phase-delivery/SKILL.md](../.github/skills/github-project-phase-delivery/SKILL.md).
- Skill inventory: [.github/skills/README.md](../.github/skills/README.md).
- Before repository work, inspect the current PR head and Actions runs; a successful run for an older SHA is not proof for the current head.
- Use task-sized checkpoints and one atomic commit for a coherent documentation batch. Keep full logs/diffs in GitHub rather than chat.
- On interruption, resume from the latest committed Plan handoff. Never assume background execution continued.
- For instruction-only changes, read back changed files, verify relative links and require relevant PR checks. Do not claim app runtime/device tests unless actually run.


## Risk-based test selection (mandatory)
Testing is selected by changed behavior and risk. The objective is sufficient coverage with minimum redundant execution, not maximum test count.

| Change scope | Minimum appropriate validation |
|---|---|
| Documentation, comments, copy or links | Diff review, Markdown/relative-link checks; no app build or runtime suite |
| Isolated JS/Java/Kotlin logic | Direct unit/parser suite plus relevant boundary cases |
| UI/CSS/HTML | Relevant structural/static/UI checks; run app build only if build/integration inputs changed |
| One module or user flow | Module suite and the directly affected integration path |
| Storage/schema/backup/restore | Migration compatibility, old-data preservation, rollback/recovery and import validation |
| Android permissions/alarms/notifications | Manifest/API compatibility and affected scheduling/permission behavior |
| Gradle/workflow/dependency | Validate the changed configuration and the corresponding CI job |
| Cross-module/high-risk/release | Required integration and release gates once on the final candidate SHA |

### Anti-over-testing rules
- Identify the risk covered before invoking a test.
- Start with the narrowest relevant test and expand only when required by scope or evidence.
- Do not rerun an unchanged passing test on the same SHA and environment.
- Do not run full Android clean builds or every JS suite after documentation-only or isolated unrelated changes.
- Avoid duplicate scanners and simultaneous resource-heavy builds.
- After failure, inspect the exact job, step and logs; classify code/environment/infrastructure; fix root cause; rerun only the necessary proof.
- Do not retry flaky tests indefinitely to obtain a green result. Track and fix flakiness.
- Required PR workflows and branch-protection checks remain mandatory; this policy does not bypass them.
- Record command/workflow, exact SHA, run ID, outcome and any skipped validation. SKIPPED/unavailable is not PASS.
- Device QA is only claimed after actual device/emulator execution.

### Efficient validation sequence
1. Inspect diff and changed paths.
2. Map changed paths to the smallest relevant test/check.
3. Reuse valid evidence only when code, environment, dependencies and configuration are unchanged and the evidence belongs to the exact SHA being assessed.
4. Run targeted validation.
5. Expand to integration/build/release checks only for cross-module, high-risk or release-bound changes.
6. On failure, diagnose logs before any retry.
7. Record evidence in Plan and the relevant task/PR.

The repository's required PR CI currently includes JavaScript Tests, Android Debug Build and CodeQL; additional workflows apply where configured by path/event. A successful check must belong to the exact PR head SHA.


## Native Android target validation strategy — PHASE 29

- NATIVE-01 و NATIVE-02 تکمیل شده‌اند؛ Wrapper، Kotlin/Compose foundation، RTL Theme، Navigation و route JUnit در main هستند. NATIVE-04 (Domain/Room/DataStore) تسک بعدی P0 است.
- Debug APK بدون signing secrets ساخته شود.
- JVM unit tests: domain/use cases، risk math، timezone/scheduling، parser و validation.
- Room/repository tests: constraints، relations، transactions، queries و backup/restore.
- Compose UI tests: onboarding، navigation، CRUD، empty/loading/error، RTL و font scaling.
- Instrumentation: Notification Listener، Alarm/WorkManager، boot recovery و permission lifecycle.
- Backup: round-trip، فایل خراب/ناقص، rollback و عدم overwrite ناخواسته.
- Quality: Android Lint، CodeQL، Manifest/permission audit و privacy/log review.
- Web/PWA tests فقط هنگام تغییر همان بخش Deferred اجرا می‌شوند؛ شرط پذیرش Native نیستند.
- Device QA فقط پس از نصب و اجرای واقعی روی دستگاه ثبت می‌شود.

Preview فقط وقتی Native نامیده می‌شود که تمام مسیرهای اعلام‌شده واقعاً Native باشند؛ تا پیش از NATIVE-14 هر نسخه‌ای که صفحه/عملیات اصلی را در WebView اجرا کند باید Hybrid Preview نام‌گذاری شود.


## NATIVE-04 data layer validation

The current topic branch adds Room 2.8.5, KSP 2.3.15 and DataStore Preferences 1.3.0 to the approved Kotlin 2.3.0 / AGP 8.13.0 / Gradle Wrapper 8.14.8 baseline. Room schema export is configured at app/schemas.

Target validation on the exact PR head:
- ./gradlew --no-daemon :app:testDebugUnitTest — Room CRUD/foreign-key/cascade and DataStore preference persistence under Robolectric.
- ./gradlew --no-daemon :app:assembleDebug — dependency resolution, KSP generation, Room schema export and APK compilation.
- PR CI additionally runs JavaScript Tests and CodeQL as required repository checks.

Local Gradle execution was unavailable in the current container because outbound network/DNS is disabled; no local build result is claimed. GitHub Actions is the validation environment for this branch. Generated Room schema JSON must be committed after successful KSP compilation.


## Verified Native data-layer build — 2026-12-06

**Merged source:** main SHA fb817a050e452a8ff429c9761d0556592be76e08 (PR #61; PR head 3d1b05279396612870b35808765d286d8eeb841c).

**Toolchain/dependencies:** JDK 17; Gradle Wrapper 8.14.8; AGP 8.13.0; Kotlin 2.3.0; KSP 2.3.15; Room 2.8.5; DataStore Preferences 1.3.0; compileSdk/targetSdk 36; minSdk 26.

**Verified command:** clean testDebugUnitTest assembleDebug. GitHub Actions Android Debug run 47672351268 completed successfully on the exact main SHA (50 actionable tasks; BUILD SUCCESSFUL). PR exact-head Android run 47672007908 also passed. JavaScript run 47672351230 passed; CodeQL main run 47672351232 passed.

**Artifacts:** main APK artifact 15997556913 (12,656,134-byte artifact ZIP); Room schema artifact 15997023301. The checked-in Room schema JSON and the generated main CI snapshot have the same Git blob SHA: d6a158bd3cd8c0a3318d4e0933e9f9ab6aa4ee24.

**Tests added:** Robolectric Room tests for planner/status CRUD, foreign-key rejection and cascade deletion; habit-log cascade; sleep/trade persistence; repository round trips across planner, sleep, habit and trade models; Preferences DataStore update/persistence. Physical-device QA is not included in this CI result.


## NATIVE-05 exact code-head validation — 2026-12-06

- PR: #68; code SHA `e3c6ef63d70c9219d5c6a52123c8951f2cdac9c8`.
- Workflow run: 47685873245 — PASS.
- Android job: Room schema preflight PASS; Native privacy guardrails PASS; `./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug --stacktrace` completed with BUILD SUCCESSFUL in 1m 2s; unit-test report, lint report and Debug APK artifacts uploaded.
- Legacy job: Android workflow consistency validation, actionlint, JavaScript syntax and legacy regression PASS.
- Artifacts: unit-test report 16002268785; lint report 16001839759; Debug APK 16002248893.
- Initial run 47685547056 failed one Compose assertion because the test expected a different Checklist semantics tag. The tag was corrected on the PR branch; the rerun above passed.
- These results apply to the stated code SHA. Documentation updates trigger a new run; merge only after the final documentation-inclusive PR head passes. Physical-device QA is not included.


## UX-01 failure diagnosis

PR #103 run [47872132172](https://github.com/kian-irani/trader-apk-project/actions/runs/47872132172) failed in `:app:testDebugUnitTest`: `NativeScreenshotsTest.settingsPersianDark` raised `AssertionError at RoborazziOptions.kt:331` (84 tests, one failure). This is a Roborazzi golden-image mismatch after Settings UI changed, not a compile/lint/Room/APK failure. The correct repair is to review and regenerate the changed baseline, then pass the same pixel-diff test on the consolidated PR head. The isolated baseline workflow [47875071037](https://github.com/kian-irani/trader-apk-project/actions/runs/47875071037) completed render, commit and post-commit verify successfully; final feature-head verification remains required.


## PR #163 — reviewed MT5 history and Trading screen reachability

- Merged commit: `7361a5e9c14f24d54315ea0191bf44c58f111a1e`; exact PR head: `1fcf9dc2441a75c7e0c2020d0601b0c755e0533f`.
- Root cause: a reviewed-history clear action was outside the viewport in a non-scrollable Trading `Column`; a semantics-only click test had hidden the real reachability defect.
- Fix: scrollable Trading screen, bounded lazy trade list, explicit Material 3 confirmation dialog, and a Compose regression test that scrolls the clear action into view before activating it.
- Android CI `48015480817`: 155 tests, 0 failures, 0 errors, 1 skipped; lint and Debug APK successful.
- Exact-head security/quality checks: CodeQL `48015480571` PASS; Dependency Review `48015480660` PASS; documentation links `48015480763` PASS; render `48015480549` PASS; legacy JS/workflow regression PASS.
- Post-merge main CI and CodeQL must be verified independently; a PR-head PASS does not substitute for post-merge validation.


## PR #170 — searchable Native Settings

- Merged as `92f5cfd4be40f09019442564d88cebdae3b54ba6`; exact head `d17fcd6d64ec0c9633d6b341eba0fa26e378c686`.
- Android CI `48026859770`, CodeQL `48026859780`, Dependency Review `48026859775`, docs links `48026859901` and artwork `48026859782` passed.
- Tests cover Persian/English matching, whitespace and ZWNJ normalization, filtering without mutating persisted settings and explicit empty results.

## PR #171 — Planner RTL and large-font reachability

- Merged as `7c23885aa6ed8e1f718435d3470cdef1f287054c`; exact head `62b0def4038b5fa34dd7af400378d4872396b5f9`.
- Android CI `48027108656`, CodeQL `48027108768`, Dependency Review `48027108742`, docs links `48027108684` and artwork `48027108730` passed.
- Robolectric Compose tests verify Persian RTL direction, timeline screen-reader announcement semantics and scroll reachability at large font scale. Manual TalkBack and physical-device QA remain outstanding.

## PR #165 — account and P/L currency normalization

- Merged as `8ff40ad2bc72ebb3d16f503eeec041b4838779fa`; exact head `f99c0464cb0c9e20842f847a39fefdda4c12d6b4`.
- Android CI `48027856963`, CodeQL `48027857093`, Dependency Review `48027856935`, docs links `48027857078` and artwork `48027856966` passed.
- Room schema v5 is generated from Room/KSP; the additive v4→v5 migration, full backup round-trip, parser/import mapping, manual editor validation, separate account/currency analytics and unknown-currency display protections are covered. Post-merge main CI/CodeQL still need to pass.
