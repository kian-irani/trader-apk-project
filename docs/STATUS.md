# Project status

Last reviewed: 2026-12-07

## Current reality
- `main` is the canonical integration and release branch; changes enter through topic branches and pull requests.
- NATIVE-02 through NATIVE-06 and SYS-01 are merged.
- NATIVE-05 delivers the Native Today dashboard, Planner, Calendar navigation and Checklist, backed by Room.
- NATIVE-06 delivers Health Connect read-only sleep import with explicit consent, habits and timezone-aware local reminders.
- NATIVE-07 implementation is complete in PR #73; exact-head Android/Compose tests, Android lint, Debug APK, Room schema preflight, Native privacy guards, legacy JS regression, workflow consistency and actionlint passed. The PR merge and post-merge main checks are the integration gate.
- Native Wellness covers workout plans/sessions/sets, hydration, optional nutrition and study/focus sessions. Destructive actions require confirmation; hydration/nutrition edits preserve identity and timestamps.
- Room schema is v2 with a reviewed v1→v2 migration. Wellness Backup codec covers wellness records only; unified app-wide Backup/Restore remains NATIVE-11.
- Trading and Reports remain unfinished Native destinations. Legacy WebView assets remain until NATIVE-14.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI reliability: SYS-01 guardrails complete; main branch protection remains an owner-only action. PR #65 branch-hygiene follow-up is separate.
- NATIVE-02 — Native shell/toolchain: DONE.
- NATIVE-03 — Onboarding, Settings and Permission Center: DONE.
- NATIVE-04 — Room/DataStore foundation: DONE.
- NATIVE-05 — Today dashboard, Planner, Calendar and Checklist: DONE.
- NATIVE-06 — Sleep, Habits and Reminder Engine: DONE; physical-device QA remains pending.
- NATIVE-07 — Fitness, hydration/nutrition and Study/Focus: implementation and exact-head CI DONE; merge/main verification pending at this checkpoint.
- NATIVE-08 — Tasks, Events and Personal Finance: draft PR #72 exists; its exact-head CI passed on an earlier main base. Rebase/update and rerun required after NATIVE-07 merges.
- NATIVE-09 — Trading Planner, Risk, Checklist and Journal: NOT STARTED.
- NATIVE-10 onward — MT5 integration, unified backup/restore, reports/analytics, security/QA, WebView retirement and Native RC: NOT COMPLETE.

## Needs-User
- Configure main branch protection/ruleset requiring PR CI checks; the connected GitHub integration cannot apply repository Administration settings.
- Install a verified Debug APK and test on the physical Android phone: onboarding, RTL/font scaling, persistence, Health Connect consent/revocation, sleep import, reminders/Doze/snooze/reboot/timezone, workout/hydration/nutrition/focus CRUD and accessibility.
- Add a public privacy policy URL in Play Console before any production Health Connect release.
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
- PR #73: NATIVE-07 implementation and exact-head checks complete; merge and post-merge verification pending at this checkpoint.
- PR #72: draft NATIVE-08; requires update/rebase after NATIVE-07 integration.
- PR #65: branch-hygiene follow-up; separate from product milestones.

## Next step
Merge PR #73 only with its documentation-inclusive exact-head checks green; verify main CI and CodeQL, then publish an explicitly unsigned Native wellness preview with clear limitations. After that, update/rebase PR #72 against the verified main. Keep physical-device QA and production signing as owner actions; keep MT5 listener disabled until its separate security/consent milestone is complete.
