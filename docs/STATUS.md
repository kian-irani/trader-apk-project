# Project status

Last reviewed: 2026-12-06

## Current reality
- `main` is the canonical integration branch. NATIVE-02 and NATIVE-04 are merged; SYS-01 CI/toolchain guardrails are merged.
- PR #66 (`feat/native-onboarding-settings-permissions`) implements NATIVE-03: onboarding, DataStore-backed settings, theme preference, and Permission Center. Its latest exact-head CI is green; merge and main-branch verification are still pending.
- The latest NATIVE-03 CI validated Room schema snapshots, Native privacy guardrails, Android unit/Compose tests, Android lint, Debug APK assembly, legacy JavaScript regression, workflow consistency and actionlint.
- The first NATIVE-03 Compose test attempt failed because tests selected fields by collection index and clicked save controls outside the visible scroll viewport. The tests now use stable semantics tags and scroll controls into view; all affected UI tests pass.
- The Native launcher is a Jetpack Compose shell. Dashboard, planner, checklist, trading and reports destinations remain placeholders; their implementation is not implied by NATIVE-03.
- Room 2.8.5, KSP 2.3.15, DataStore Preferences 1.3.0, domain models, repositories and Room schema v1 are present.
- The legacy MT5 NotificationListener remains disabled fail-closed in the Manifest. Persisted user consent does not enable it. Queue review/retention, service-side consent enforcement and pipeline tests are still required.
- Legacy WebView/Java/JavaScript remains as a transition/reference surface. No new product features should be built there.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI reliability: SYS-01 complete; repository branch protection remains an owner-only action.
- NATIVE-02 — Native shell/toolchain: DONE.
- NATIVE-04 — Room/DataStore foundation: DONE.
- NATIVE-03 — Onboarding, Settings and Permission Center: implementation and exact-head CI DONE; merge/main verification pending.
- NATIVE-05 onward — Native dashboard, planner, trading, MT5, health, backup and WebView retirement: NOT COMPLETE.

## Needs-User
- Enable main branch protection and require the PR CI check; the connected GitHub integration does not have Administration permission.
- Install the Debug APK and verify real-device rendering, onboarding, notification permission behavior, alarms, reboot and battery-management behavior.
- Add release-signing secrets only when a signed production release is required.
- Provide/approve a redistributable Vazirmatn font file if a bundled font is required; system sans remains the fallback.

## Decisions
- One short-lived topic branch and one PR per coherent milestone; main is the only integration branch.
- Android Debug, Room schema preflight, Android lint, legacy regression and actionlint belong to PR CI.
- Release and Preview must use the committed Gradle Wrapper and the same Android SDK as CI.
- Shared scripts are the single source of truth for legacy JS syntax and regression commands.
- CodeQL runs on main pushes and weekly, not as a second PR build.
- Room schema JSON is generated output: regenerate with Room; never hand-edit.
- MT5 integration stays read-only and opt-in; no automated order/position actions or broker credentials.

## Open pull requests
- PR #65: safe pruning of fully merged topic branches; review/merge remains separate from NATIVE-03.
- PR #66: NATIVE-03 onboarding/settings/permissions; exact-head CI passed, merge pending.

## Post-v1 backlog
Biometric lock, today widget, Jalali calendar display, weekly review, CSV export, additional broker formats, Health Connect, personal finance, nutrition and assistant features.

## Next step
Merge PR #66 only while its current head remains unchanged and required checks remain green; then verify the resulting main CI. After that, begin the next P0 Native milestone from the latest verified main. Keep MT5 listener disabled and record physical-device QA as pending until it is actually performed.
