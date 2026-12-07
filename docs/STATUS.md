# Project status

Last reviewed: 2026-12-06

## Current reality
- `main` is the canonical integration branch. NATIVE-02, NATIVE-04, SYS-01 and NATIVE-03 are merged.
- NATIVE-03 onboarding/settings/Permission Center is merged through PR #66 at main SHA `44d74191d0a5624d5202380b8b1ee1a933bdd4d0`; post-merge Android/Room CI run 47683957212 and CodeQL run 47683957203 passed.
- NATIVE-05 is implemented on branch `native/native-05-dashboard-planner`, PR #68. Today, Planner and Checklist are Native Compose screens backed by the existing Room PlannerRepository.
- NATIVE-05 includes domain scheduling rules, weekly recurrence, start-date boundaries, daily progress, next-action selection, date/week/month picker navigation, planner create/edit/delete with time/duration/priority, and per-day checklist states.
- Exact-head PR CI on code SHA `e3c6ef63d70c9219d5c6a52123c8951f2cdac9c8` passed Android unit/Compose tests, Android lint, Debug APK assembly/upload, Room schema preflight, Native privacy guardrails, legacy JavaScript regression, workflow consistency validation and actionlint (run 47685873245). Documentation updates in this PR trigger a fresh exact-head validation.
- The initial NATIVE-05 CI failure was one Compose test using a semantics tag that did not match the Checklist control. The control tag was aligned with the test; no production scheduling or persistence defect was identified in that run.
- Room 2.8.5, KSP 2.3.15, DataStore Preferences 1.3.0, domain models, repositories and Room schema v1 are present. NATIVE-05 reuses PlannerTask/DailyTaskStatus; no schema migration or new runtime dependency was introduced.
- The legacy MT5 NotificationListener remains disabled fail-closed in the Manifest. Persisted user consent does not enable it. Queue review/retention, service-side consent enforcement and pipeline tests are still required.
- Legacy WebView/Java/JavaScript remains as a transition/reference surface. No new product features should be built there.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI reliability: SYS-01 complete; repository branch protection remains an owner-only action.
- NATIVE-02 — Native shell/toolchain: DONE.
- NATIVE-04 — Room/DataStore foundation: DONE.
- NATIVE-03 — Onboarding, Settings and Permission Center: DONE; PR #66 merged and main CI/CodeQL verified.
- NATIVE-05 — Today dashboard, Planner, Calendar and Checklist: implementation and exact code-head CI DONE; PR #68 merge/main verification pending.
- NATIVE-06 onward — Sleep, habits, reminders, trading, MT5, health, backup, analytics and WebView retirement: NOT COMPLETE.

## Needs-User
- Enable main branch protection and require the PR CI check; the connected GitHub integration does not have Administration permission.
- Install the Debug APK after final PR merge and verify real-device rendering, RTL, scrolling, accessibility and persistence on the physical Android phone.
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
- PR #65: safe pruning of fully merged topic branches; remains separate from product milestones.
- PR #68: NATIVE-05 Today dashboard, Planner, Calendar and Checklist; code-head CI passed, documentation-inclusive CI and merge/main verification pending.
- PR #67 was closed as a duplicate of PR #68 without merging; its branch is preserved and was not deleted.

## Post-v1 backlog
Biometric lock, today widget, Jalali calendar display, weekly review, CSV export, additional broker formats, Health Connect, personal finance, nutrition and assistant features.

## Next step
Validate the documentation-inclusive exact head of PR #68. Merge only when all required checks pass and no blocking review remains; verify main CI after merge. Then continue with NATIVE-06. Keep MT5 listener disabled and record physical-device QA as pending until it is actually performed.
