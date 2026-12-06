# Project status

Last reviewed: 2026-12-06

## Current reality
- Native launcher is a Jetpack Compose shell with five primary destinations and a Settings placeholder; feature screens are not complete.
- Native data foundation exists: Room 2.8.5, KSP 2.3.15, DataStore Preferences 1.3.0, repositories and Room schema v1.
- MT5 parser and regression scenarios still exist in JavaScript; Kotlin parity is not complete.
- Legacy WebView/Java/JavaScript remains as a reference and transition surface. No new product features should be built there.
- The current `main` Room schema snapshot parses as valid JSON. A historical topic-branch revision contained malformed JSON and caused KSP failures.
- Latest reviewed `main` Android Debug, JavaScript regression and CodeQL runs passed. Historical PR-head failures are documented in `docs/CI_FAILURE_ANALYSIS.md`.
- No physical-device QA or signed production release is claimed.

## Milestones
- M0 — Process/build/CI cleanup: IN PROGRESS; CI stabilization PR awaiting exact-head validation.
- M1 — Native foundation: IN PROGRESS; Room/DataStore baseline exists.
- M2 — Trading and journal: NOT STARTED.
- M3 — MT5 read-only pipeline: NOT STARTED.
- M4 — Routine, planner and reminders: NOT STARTED.
- M5 — Health, backup and WebView retirement: NOT STARTED.

## Needs-User
- Enable main branch protection and require the single CI check (GitHub Admin access).
- Add release-signing secrets before a signed production release is needed.
- Install the Debug APK and verify real-device rendering, alarms, notification access and battery-management guidance.
- Provide/approve a redistributable Vazirmatn font file if bundled font is required; system sans remains fallback.

## Decisions
- One branch and one PR per milestone; no per-task PRs.
- Android Debug/JUnit, Room schema preflight, legacy JS regression and workflow lint belong to the main PR CI workflow.
- CodeQL runs on main pushes and weekly, not as a second PR build gate.
- Keep manual signed Release, versioned phase Preview, legacy web validation/deploy and safe branch cleanup workflows.
- Preserve legacy JS regression tests until behavior is ported and covered by Kotlin tests.
- Room schema JSON is generated output: regenerate with Room; never hand-edit.

## Post-v1 backlog
Biometric lock, today widget, Jalali calendar display, weekly review, CSV export, additional broker formats, Health Connect, personal finance, nutrition and assistant features.

## Next step
Review the CI stabilization PR's exact-head Android Debug + Room schema and legacy regression/actionlint jobs. Fix only failures supported by logs; merge only after required checks pass, then verify main-branch CI and CodeQL.