# Project status

Last reviewed: 2026-12-07

## Current reality
- `main` is the canonical integration branch.
- NATIVE-02, NATIVE-03, NATIVE-04, NATIVE-05, NATIVE-06 and SYS-01 are merged.
- NATIVE-05 is delivered as Native Compose Today dashboard, Planner, Calendar navigation and Checklist, backed by Room v1.
- NATIVE-06 is delivered as Native Sleep, Habits and Reminders:
  - Sleep sessions are imported read-only from Health Connect after explicit READ_SLEEP consent; no manual sleep-entry form is provided. Initial import is limited to the last 30 days and records are stored locally in Room.
  - Habits support create/edit, configurable unit/target, per-day progress and archive/reactivation.
  - Reminders use timezone-aware weekly recurrence, DataStore persistence, daily Done/Skipped history, AlarmManager scheduling, Done/Skip/Snooze notification actions and reboot/package-replacement/clock/timezone rescheduling.
- NATIVE-06 exact-head PR CI passed Android unit/Compose tests, Android lint, Debug APK assembly, Room schema preflight, Native privacy guards, legacy JS regression, workflow consistency validation and actionlint.
- Post-merge main CI and CodeQL were triggered; their final results must be checked on the latest main commit before declaring the integration pipeline fully green.
- Room schema remains v1; NATIVE-06 did not add a Room migration. Sleep and habit data reuse existing Room entities/repositories; reminders use DataStore Preferences.
- No INTERNET permission or cloud sync was added for Health Connect or reminders. The app reads sleep data only after user consent and rechecks permission before import.
- Exact alarms are used only when Android reports special access; otherwise reminders use inexact allow-while-idle scheduling. No restricted USE_EXACT_ALARM permission is declared.
- Legacy `Alarms.java` is not reused by Native reminders. Legacy MT5 NotificationListener remains disabled fail-closed; user consent alone does not activate it.
- Legacy WebView/Java/JavaScript remains a transition/reference surface. No new product features should be built there.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI reliability: SYS-01 guardrails complete; main branch protection remains an owner-only action. PR #65 branch-hygiene follow-up is still separate.
- NATIVE-02 — Native shell/toolchain: DONE.
- NATIVE-03 — Onboarding, Settings and Permission Center: DONE.
- NATIVE-04 — Room/DataStore foundation: DONE.
- NATIVE-05 — Today dashboard, Planner, Calendar and Checklist: DONE; PR #68 merged.
- NATIVE-06 — Sleep, Habits and Reminder Engine: DONE in code and exact-head CI; PR #69 merged. Physical-device QA remains pending.
- NATIVE-07 — Fitness, water/nutrition and Study/Focus: NEXT, not started.
- NATIVE-08 — Tasks, Events and Personal Finance: NOT STARTED.
- NATIVE-09 — Trading Planner, Risk, Checklist and Journal: NOT STARTED.
- NATIVE-10 onward — MT5 integration, reports/analytics, backup/restore, health integrations and WebView retirement: NOT COMPLETE.

## Needs-User
- Configure main branch protection/ruleset requiring PR CI checks; the connected GitHub integration cannot apply repository Administration settings.
- Install the Debug APK artifact from the successful PR #69 Actions run and test on the physical Android phone: Health Connect provider availability, READ_SLEEP grant/revocation, sleep import, RTL, scrolling, habit persistence, notification permission, reminder delivery, Doze delay, snooze, Done/Skip actions, reboot and timezone changes.
- Add a public privacy policy URL in Play Console before any production Health Connect release; the in-app rationale is not a substitute for store policy metadata.
- Add release-signing secrets only when a signed production release is required.
- Provide/approve a redistributable Vazirmatn font file if bundled font is required; system sans remains the fallback.

## Decisions
- One short-lived topic branch and one PR per coherent milestone; main is the only integration branch.
- Android Debug, Room schema preflight, Android lint, legacy regression and actionlint belong to PR CI.
- Release and Preview must use the committed Gradle Wrapper and the same Android SDK as CI.
- Shared scripts are the single source of truth for legacy JS syntax and regression commands.
- CodeQL runs on main pushes and weekly, not as a second PR build.
- Room schema JSON is generated output: regenerate with Room; never hand-edit.
- Health Connect sleep integration is read-only and opt-in; no background health reads or cloud sync.
- Reminder actions are local only; no external messaging or broker automation.
- MT5 integration stays read-only and opt-in; no automated order/position actions or broker credentials.

## Open pull requests
- PR #65: safe pruning of fully merged topic branches; remains separate from product milestones and requires revalidation against current main.
- PR #68: NATIVE-05 merged.
- PR #69: NATIVE-06 merged.
- PR #67: closed as a duplicate of PR #68; its branch is preserved for audit/recovery.

## Post-v1 backlog
Biometric lock, today widget, Jalali calendar display, weekly review, CSV export, additional broker formats, Health Connect history/extra data types, personal finance, nutrition and assistant features.

## Next step
Verify the post-merge main CI and CodeQL results after the latest documentation commit. Then start NATIVE-07. Keep physical-device QA and production signing as explicit owner actions; keep MT5 listener disabled until the separate security/consent milestone is complete.
