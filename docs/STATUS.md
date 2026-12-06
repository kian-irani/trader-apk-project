# Project status

Last reviewed: 2026-12-06

## Current reality
- Native launcher is a Jetpack Compose shell; all six navigation destinations still render placeholders.
- The legacy MT5 NotificationListener service is temporarily disabled in the Manifest: main's service stored matching notifications without checking the Native DataStore opt-in flag, and there was no active Native control UI. It must not be re-enabled until explicit consent and safe queue controls are implemented.
- Room 2.8.5, KSP 2.3.15, DataStore Preferences 1.3.0, domain models, repositories and Room schema v1 exist, but the AppContainer/settings repository are not yet wired into the Compose UI.
- Native test baseline on main had two Kotlin test files and nine test methods; SYS-01 adds direct Domain invariant tests, including timezone validity and BUY/SELL stop/target direction. There are still no Compose UI tests or androidTest tests.
- Legacy WebView/Java/JavaScript remains as a transition/reference surface. No new product features should be built there.
- PR #63 (Room schema CI preflight) and PR #64 (systemic CI/toolchain/quality guardrails) are merged.
- PR #64 exact-head CI passed: Android unit tests, Android Lint, Debug APK, Room schema and Native privacy guards; legacy JS regression, JavaScript syntax and actionlint also passed.
- The main-push CI run on commit `74ee43bf59132d67cd552c3973f50ab5c18cab6f` passed both jobs: Android Debug + Room schema and legacy regression/actionlint. Both CodeQL jobs (Java/Kotlin and JavaScript/TypeScript) also passed.
- The Maven mirror and explicit Robolectric runtime repository resolved the previous HTTP 429 failure in the PR run.
- Safe cleanup deleted the merged SYS-01 branch. There were 44 refs including main after opening the hygiene follow-up branch. This PR changes cleanup to sweep fully merged refs after every main push while preserving main, protected branches, open-PR heads and branches with unique commits.
- Main is still not protected. The connected GitHub integration has no repository Administration permission and cannot read or change branch protection/rulesets.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI reliability: CI stabilization, SYS-01, main CI and both CodeQL analyses passed. Automatic branch hygiene is in this follow-up PR; main protection remains owner action.
- NATIVE-02 — Native shell/toolchain: DONE.
- NATIVE-04 — Room/DataStore foundation: DONE.
- NATIVE-03 — Welcome, onboarding, settings and Permission Center: READY, P0.
- NATIVE-05 onward — Native dashboard, planner, trading, MT5, health, backup and WebView retirement: NOT COMPLETE.

## Needs-User
- Owner action: create an active ruleset for `refs/heads/main` requiring pull requests and these checks: `Android Debug + Room schema`, `Legacy JS regression + workflow lint`; block force-push and deletion; require conversation resolution. Keep required approvals at 0 if this is a solo-maintained repository. The connected integration lacks Administration permission and cannot apply this setting.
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
Merge the branch-hygiene follow-up after exact-head CI passes; verify its main-push cleanup run and branch inventory. Then start NATIVE-03. Main branch protection remains an owner-only repository setting.
