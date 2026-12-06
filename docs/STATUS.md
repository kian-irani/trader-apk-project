# Project status

Last reviewed: 2026-12-06

## Current reality
- `main` is the canonical integration branch. NATIVE-02, NATIVE-04, SYS-01 and NATIVE-03 are merged.
- NATIVE-03 onboarding/settings/Permission Center is merged. Exact-head PR CI and post-merge main CI/CodeQL passed.
- NATIVE-05 is now in progress on `native/native-05-dashboard-planner`: replace Today, Planner and Checklist placeholders with Room-backed Native flows.
- The Native launcher is a Jetpack Compose shell. Today, Planner, Checklist, Trading and Reports screens remain placeholders until their respective milestones are completed.
- Room 2.8.5, KSP 2.3.15, DataStore Preferences 1.3.0, domain models, repositories and Room schema v1 are present. PlannerTask, DailyTaskStatus and their repository/DAO already exist and are the persistence boundary for NATIVE-05.
- The legacy MT5 NotificationListener remains disabled fail-closed in the Manifest. Persisted user consent does not enable it. Queue review/retention, service-side consent enforcement and pipeline tests are still required.
- Legacy WebView/Java/JavaScript remains as a transition/reference surface. No new product features should be built there.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI reliability: SYS-01 complete; repository branch protection remains an owner-only action.
- NATIVE-02 — Native shell/toolchain: DONE.
- NATIVE-04 — Room/DataStore foundation: DONE.
- NATIVE-03 — Onboarding, Settings and Permission Center: DONE; PR #66 merged and main CI/CodeQL verified.
- NATIVE-05 — Today dashboard, Planner, Calendar view and Checklist: IN PROGRESS.
- NATIVE-06 onward — Sleep, habits, reminders, trading, MT5, health, backup and WebView retirement: NOT COMPLETE.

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
- PR #65: safe pruning of fully merged topic branches; review/merge remains separate from product milestones.
- NATIVE-05 has no PR yet; implementation is underway on its topic branch.

## Post-v1 backlog
Biometric lock, today widget, Jalali calendar display, weekly review, CSV export, additional broker formats, Health Connect, personal finance, nutrition and assistant features.

## Next step
Complete NATIVE-05 acceptance criteria: real Room-backed task CRUD, timezone-aware day/week navigation, recurring task display, daily Checklist state and Today summary. Add focused unit/Compose tests, validate the exact PR head, merge only after required checks pass, and verify main CI. Keep MT5 listener disabled and device QA pending until actually performed.
