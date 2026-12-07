# Project status

Last reviewed: 2026-12-07

## Current reality
- `main` is the canonical integration and release branch; changes enter through topic branches and pull requests.
- NATIVE-02 through NATIVE-06 and SYS-01 are merged.
- NATIVE-05 delivers the Native Today dashboard, Planner, Calendar navigation and Checklist, backed by Room.
- NATIVE-06 delivers Health Connect read-only sleep import with explicit consent, habits and timezone-aware local reminders.
- NATIVE-07 is merged and integrated; Room v2 and Wellness backup codec are present.
- Native Wellness covers workout plans/sessions/sets, hydration, optional nutrition and study/focus sessions. Destructive actions require confirmation; hydration/nutrition edits preserve identity and timestamps.
- Room schema is v3 with reviewed v1→v2 and v2→v3 migrations. Wellness Backup codec still covers wellness records only; unified app-wide Backup/Restore remains NATIVE-11.
- NATIVE-08 Personal events/finance merged in PR #74 at main SHA 108732d649f1f6dbb6ad01bec51e69b8130c0756. Trading is being implemented under NATIVE-09; Reports remain NATIVE-12. Legacy WebView assets remain until NATIVE-14.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI reliability: SYS-01 guardrails complete; main branch protection remains an owner-only action. PR #65 branch-hygiene follow-up is separate.
- NATIVE-02 — Native shell/toolchain: DONE.
- NATIVE-03 — Onboarding, Settings and Permission Center: DONE.
- NATIVE-04 — Room/DataStore foundation: DONE.
- NATIVE-05 — Today dashboard, Planner, Calendar and Checklist: DONE.
- NATIVE-06 — Sleep, Habits and Reminder Engine: DONE; physical-device QA remains pending.
- NATIVE-07 — Fitness, hydration/nutrition and Study/Focus: DONE and merged.
- NATIVE-08 — Tasks, Events and Personal Finance: DONE; PR #74 merged after rebase; exact-head PR CI passed. Main CI is running on the merge SHA.
- NATIVE-09 — Trading Planner, Risk, Checklist and Journal: IN PROGRESS on `native/native-09-trading-risk-journal`.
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
- PR #74: NATIVE-08 merged; no longer open.
- PR #65: branch-hygiene follow-up; separate from product milestones.

## Next step
Finish NATIVE-09 trading planner/risk/checklist/journal on the topic branch; validate exact-head CI and merge only after required checks pass. Keep risk values unset until user-entered; do not activate MT5 listener or any order execution. Unified Backup/Restore and MT5 pipeline remain later milestones.


## NATIVE-08 merge checkpoint — 2026-12-07
- PR #74 rebased NATIVE-08 onto the latest main without reverting NATIVE-07 and merged successfully.
- Merge SHA: `108732d649f1f6dbb6ad01bec51e69b8130c0756`.
- Exact-head PR CI run `47791365814`: PASS (Android/Room, privacy preflight, JS regression and workflow lint).
- Post-merge main Android/Room and CodeQL workflows were running at the start of NATIVE-09; their final result must be verified before release.
- NATIVE-09 topic branch: `native/native-09-trading-risk-journal`, based on the NATIVE-08 merge SHA.
