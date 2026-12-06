# Project status

Last reviewed: 2026-12-06

## Current reality
- `main` is the canonical integration branch. NATIVE-02, NATIVE-04, SYS-01 and NATIVE-03 are merged.
- NATIVE-03 onboarding/settings/permissions was merged through PR #66 at main SHA `44d74191d0a5624d5202380b8b1ee1a933bdd4d0`. Post-merge Android/Room CI run 47683957212 and CodeQL run 47683957203 passed.
- NATIVE-05 is in progress on PR #67: Native Compose Today dashboard, Planner and Checklist, backed by the existing Room PlannerRepository.
- PR #67 includes timezone-aware date handling, a weekly date strip, planner create/edit/delete, recurring checklist create/edit/delete and per-day completion state. Exact-head validation is pending for the final PR head.
- Room 2.8.5, KSP 2.3.15, DataStore Preferences 1.3.0, domain models, repositories and Room schema v1 are present.
- The legacy MT5 NotificationListener remains disabled fail-closed in the Manifest. Persisted user consent does not enable it. Queue review/retention, service-side consent enforcement and pipeline tests are still required.
- Legacy WebView/Java/JavaScript remains as a transition/reference surface. No new product features should be built there.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI reliability: SYS-01 complete; repository branch protection remains an owner-only action.
- NATIVE-02 — Native shell/toolchain: DONE.
- NATIVE-04 — Room/DataStore foundation: DONE.
- NATIVE-03 — Onboarding, Settings and Permission Center: DONE; PR #66 merged and main CI verified.
- NATIVE-05 — Today dashboard, Planner, weekly date selector and Checklist: IN PROGRESS; PR #67 exact-head CI pending.
- NATIVE-06 onward — routines, trading, MT5, health, backup, analytics and WebView retirement: NOT COMPLETE.

## Needs-User
- Enable main branch protection and require the PR CI check; the connected GitHub integration does not have Administration permission.
- Install the Debug APK after PR #67 passes and verify real-device rendering, RTL, scrolling, accessibility and local persistence.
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
- PR #65: safe pruning of fully merged topic branches; remains separate from NATIVE-05. Its state is open; do not infer merge from a populated merge_commit_sha field.
- PR #67: NATIVE-05 Today dashboard, Planner and Checklist; exact-head CI pending.

## Post-v1 backlog
Biometric lock, today widget, Jalali calendar display, weekly review, CSV export, additional broker formats, Health Connect, personal finance, nutrition and assistant features.

## Next step
Complete exact-head CI for PR #67; fix any root cause exposed by Android tests/build/lint; merge only after required checks pass and verify CI on the resulting main SHA. Then continue with the next P0 Native milestone. Keep MT5 listener disabled and record physical-device QA as pending until it is actually performed.
