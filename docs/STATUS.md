# Project status

Last reviewed: 2026-12-06

## Current reality
- Native launcher is a Jetpack Compose shell; all six navigation destinations still render placeholders.
- The legacy MT5 NotificationListener service is temporarily disabled in the Manifest: main's service stored matching notifications without checking the Native DataStore opt-in flag, and there was no active Native control UI. It must not be re-enabled until explicit consent and safe queue controls are implemented.
- Room 2.8.5, KSP 2.3.15, DataStore Preferences 1.3.0, domain models, repositories and Room schema v1 exist, but the AppContainer/settings repository are not yet wired into the Compose UI.
- Native test baseline on main had two Kotlin test files and nine test methods; SYS-01 adds direct Domain invariant tests, including timezone validity and BUY/SELL stop/target direction. There are still no Compose UI tests or androidTest tests.
- Legacy WebView/Java/JavaScript remains as a transition/reference surface. No new product features should be built there.
- PR #63 CI stabilization was merged. Its exact-head Android/Room and legacy JS/actionlint jobs passed after rerun.
- The first main push after that merge compiled Kotlin/KSP but failed in test dependency resolution: Maven Central returned HTTP 429 while downloading a Robolectric native runtime artifact. This was an external dependency-resolution failure, not a Kotlin compile or test assertion failure.
- PR #64 (`ci/systemic-quality-guardrails`) contains the next corrective batch: Maven Central mirror, shared legacy JS test scripts, Android workflow drift validator, aligned Release/Preview toolchains, Android lint gate, Domain validation tests and a fail-closed MT5 service guard. Exact-head CI is being refreshed after the final safety changes.
- Current branch inventory: 43 refs including main; main is not protected. Do not bulk-delete old refs.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI reliability: IN PROGRESS; PR #63 merged, SYS-01 follow-up validation pending.
- NATIVE-02 — Native shell/toolchain: DONE.
- NATIVE-04 — Room/DataStore foundation: DONE.
- NATIVE-03 — Welcome, onboarding, settings and Permission Center: READY, P0.
- NATIVE-05 onward — Native dashboard, planner, trading, MT5, health, backup and WebView retirement: NOT COMPLETE.

## Needs-User
- Enable main branch protection and require the PR CI check; GitHub Admin access is unavailable to the connected integration.
- Add release-signing secrets only when a signed production release is required.
- Install the Debug APK and verify real-device rendering, onboarding, notification access, alarms, reboot and battery-management behavior.
- Provide/approve a redistributable Vazirmatn font file if bundled font is required; system sans remains fallback.

## Decisions
- One short-lived topic branch and one PR per coherent milestone; main is the only integration branch.
- Android Debug, Room schema preflight, Android lint, legacy regression and actionlint belong to PR CI.
- Release and Preview must use the committed Gradle Wrapper and the same Android SDK as CI.
- Shared scripts are the single source of truth for legacy JS syntax and regression commands.
- CodeQL runs on main pushes and weekly, not as a second PR build.
- Room schema JSON is generated output: regenerate with Room; never hand-edit.
- MT5 integration stays read-only and opt-in; no automated order/position actions or broker credentials.

## Post-v1 backlog
Biometric lock, today widget, Jalali calendar display, weekly review, CSV export, additional broker formats, Health Connect, personal finance, nutrition and assistant features.

## Next step
Complete SYS-01 in [PR #64](https://github.com/kian-irani/trader-apk-project/pull/64): inspect exact-head actionlint, all legacy suites, Room preflight, Android lint, Domain tests and Debug APK. Fix only failures supported by logs; merge only after the full required gate passes, then verify main CI. Afterward start NATIVE-03.
