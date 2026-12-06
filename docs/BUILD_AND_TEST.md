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


## PHASE 29 — Native Home Dashboard verification

- Added `NativeDashboard.java` and wired it into `MainActivity.java` as the Android Home destination.
- Added a read-only JavaScript Bridge snapshot from current DOM values: Tehran clock/date, market state, next activity, planned sleep, activity count and session.
- Existing editable Home details remain in WebView; Android Back returns to the Native dashboard.
- Added static regression assertions for the native view, Bridge contract, live data fields and Back navigation.
- JavaScript syntax/unit tests: **PASS**, run [47583872356](https://github.com/kian-irani/trader-apk-project/actions/runs/47583872356).
- Web PWA validation and web/Android asset mirror: **PASS**, run [47583872369](https://github.com/kian-irani/trader-apk-project/actions/runs/47583872369).
- Android Debug APK: **PASS**, run [47583872329](https://github.com/kian-irani/trader-apk-project/actions/runs/47583872329); artifact ID `15960005469`.
- CodeQL Java/Kotlin + JavaScript/TypeScript: **PASS**, run [47583872295](https://github.com/kian-irani/trader-apk-project/actions/runs/47583872295).
- Device/emulator visual and interaction QA is **NOT RUN**; no claim of device-level validation is made.


## PHASE 29 — Page heading regression checks

- Reports first heading changed to «خلاصه عملکرد» and Analysis first heading to «تحلیل معاملات» to avoid repeating the native toolbar title/navigation destination.
- Added static regression assertions in `tests/static-assets.js`.
- Bounded the Native dashboard snapshot bridge to 4096 characters and added a regression assertion.
- JavaScript syntax/unit tests: **PASS**, run [47584455544](https://github.com/kian-irani/trader-apk-project/actions/runs/47584455544).
- Web PWA/mirror validation: **PASS**, run [47584455527](https://github.com/kian-irani/trader-apk-project/actions/runs/47584455527).
- Android Debug APK: **PASS**, run [47584455509](https://github.com/kian-irani/trader-apk-project/actions/runs/47584455509); artifact ID `15959678239`.
- CodeQL run `47584455550`: **PASS** for both Java/Kotlin and JavaScript/TypeScript.


### PHASE 29 CodeQL completion
- CodeQL run [47584455550](https://github.com/kian-irani/trader-apk-project/actions/runs/47584455550): Java/Kotlin and JavaScript/TypeScript analyses both **PASS**.
- Verified code head: `ca5dda203be5e37ec746700b4f6f61208b3b37f4`; Debug APK artifact `15959678239` is available and not expired.


## PHASE 29 — Native Planner CI (2026-12-06)

- JavaScript Tests: **PASS**, run [47584956109](https://github.com/kian-irani/trader-apk-project/actions/runs/47584956109).
- Web PWA Validation: **PASS**, run [47584956173](https://github.com/kian-irani/trader-apk-project/actions/runs/47584956173).
- Android Debug APK: **PASS**, run [47584956106](https://github.com/kian-irani/trader-apk-project/actions/runs/47584956106); artifact ID `15959014504`.
- CodeQL: **PASS**, run [47584956097](https://github.com/kian-irani/trader-apk-project/actions/runs/47584956097), Java/Kotlin and JavaScript/TypeScript.
- Verified source head: `08e922b0462c260c69b4ef9a7b75d6b95cbe93c2`.
- Device QA: **NOT RUN**.

## GitHub Pages deployment failure — 2026-12-06

- Deploy Web PWA run [47581287425](https://github.com/kian-irani/trader-apk-project/actions/runs/47581287425), main SHA `f0f2f707ca1584320106783df44defd756a54477`: **FAIL**.
- Asset mirror check (11 assets) and JavaScript syntax steps: **PASS**.
- `actions/configure-pages@v5`: **FAIL**; Pages site lookup returned Not Found, and site creation was rejected with `Resource not accessible by integration`. Upload Pages Artifact and Deploy Pages were skipped.
- This is a Pages site bootstrap/permission failure, not a PWA source validation failure. Public website availability remains **NOT VERIFIED / BLOCKED** until a deployment completes and the URL is checked.


## PHASE 29 — Native Checklist, Trading و Reports (2026-12-06)

- سه کلاس Native جدید اضافه شده‌اند: NativeChecklistDashboard.java، NativeTradingDashboard.java و NativeReportsDashboard.java.
- MainActivity.java مقصدهای Checklist (section 1)، Trading (section 2) و Reports (section 5) را به صفحات Native متصل می‌کند؛ Back از فرم‌های WebView به داشبورد همان مقصد بازمی‌گردد.
- web/index.html داده‌های زنده را از state فعلی Checklist، ژورنال و پوزیشن‌ها جمع‌آوری می‌کند و از Bridgeهای فقط‌خواندنی checklist/trading/reports می‌فرستد.
- app/src/main/assets/index.html با web/index.html و service worker mirrorها از نظر محتوای فایل برابر تأیید شدند.
- tests/static-assets.js برای route، Bridge، Back، سقف payload، تعداد آیتم‌ها، همگام‌سازی ژورنال و گزارش assertions اضافه دارد.
- آخرین head کد این تغییرات: 6eb981652caa9ef34c7332f448bbcf98e1897049.
- GitHub check-runs برای این head: صفر؛ JavaScript Tests، Web PWA Validation، Android Debug APK و CodeQL روی تغییرات جدید هنوز اجرا/تأیید نشده‌اند. آخرین CI سبز مربوط به head قدیمی a5a6a0dfa3a79ab18411fc77cffb2dcd0f419f98 است و به این تغییرات تعمیم داده نمی‌شود.
- Device/Emulator QA: NOT RUN؛ RTL، اندازه کوچک، scrolling، touch target، Back، دسترس‌پذیری، نصب/ارتقا و حفظ داده باید جداگانه بررسی شوند.
- هیچ نتیجه Build/Test/CodeQL یا Artifact جدیدی برای head فعلی ادعا نمی‌شود.


## Native Checklist interaction — 2026-12-06

- tests/static-assets.js اکنون CheckBox واقعی، callback محدود، group id/index، dispatch رویداد change، refresh شمارنده و عدم ایجاد storage مستقل را assert می‌کند.
- JavaScript Tests و Android Debug Build باید روی head نهایی PR #33 اجرا شوند؛ PR Draft است و check-run جدید برای این تغییرات هنوز ثبت نشده.
- Device QA برای کلیک، حفظ scroll، بازگشت Back، تغییر هم‌زمان WebView/Native و حفظ localStorage اجرا نشده است.

## Native Planner interaction — 2026-12-06

- tests/static-assets.js قرارداد CheckBox، status vocabulary، key quote، key length، کلیدهای rtd/rtst، snapshot status و cache payload را assert می‌کند.
- Android Planner dashboard دیگر فقط نمایشی نیست؛ تیک انجام‌شدن از مسیر JavaScript handler موجود ذخیره می‌شود.
- JavaScript Tests، Android Debug Build و CodeQL روی head نهایی PR #33 هنوز اجرا/تأیید نشده‌اند؛ Device QA برای لمس، scroll، Back، تغییر هم‌زمان WebView/Native و حفظ داده نیز NOT RUN است.

## Native interaction storage-failure coverage — 2026-12-06

- static assertions برای بازگرداندن checkbox وب هنگام شکست sto، بازگرداندن کنترل Native پس از نتیجه false، Toast خطا و rollback کلید rtd در شکست rtst اضافه شده‌اند.
- بررسی ساختاری براکت‌ها/آکولادهای سه فایل Java موفق بود؛ Android compilation هنوز اجرا نشده است.
- CI و Device QA روی head فعلی PR #33 همچنان pending هستند.


## CI baseline پس از ادغام PR #39
- JavaScript Tests run 47592810414: PASS (شامل workout-store، backup و static-assets).
- Android Debug APK run 47592810465: PASS.
- Web PWA Validation run 47592810432: PASS.
- CodeQL run 47592810430: PASS برای Java/Kotlin و JavaScript/TypeScript.
- Pages Deploy run 47593215606 و Web PWA Validation run 47593215623 روی main: PASS.
- این نتایج به PR #33 تعمیم داده نمی‌شوند؛ پس از merge main با Native branch باید CI روی HEAD جدید بررسی شود.

## PR #33 post-merge validation gate — 2026-12-06

- Current PR head after main synchronization: 556c07c0ea1a7b6d1288913c0260887c57c34f1a.
- Compare main...Native: ahead_by=148, behind_by=0; PR mergeable=true, Draft=true.
- Static content checks performed: Web/Android index parity, Web/Android Service Worker parity, cache v5, presence of WorkoutStore, Backup/Restore and Native Planner/Checklist/Trading/Reports bridge functions.
- These are repository inspections, not an executed test suite. JavaScript Tests, Web PWA Validation, Android Debug APK and CodeQL on this exact head are still NOT RUN.
- Device QA (RTL, small screens, touch, scroll, Back, checkbox persistence, Backup/Restore, PWA install/update) is NOT RUN.

## Native manual trade journal — 2026-12-06

- tests/static-assets.js وجود NativeTradeEntryDialog، دکمه Native، allowlist و validation payload، استفاده از TraderApp.saveTrade، اجرای handler sv.onclick و نبود MT5 order commands را assert می‌کند.
- تست ساختاری Java باید شامل NativeTradeEntryDialog، MainActivity و NativeTradingDashboard باشد؛ Android compile هنوز روی head جدید اجرا نشده است.
- JavaScript Tests، Android Debug، CodeQL و Device QA برای فرم، callback success/failure، keyboard، scroll و persistence هنوز pending هستند.

