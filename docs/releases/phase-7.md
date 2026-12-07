# PHASE 07 — Native Fitness and Wellness Preview

**Preview version:** `0.7.0-preview.2`  
**GitHub tag:** `v0.7.0-preview.2`  
**Release type:** unsigned Native Android Debug APK for preview/testing; not production-signed.

## Included Native functionality

- Native workout plans, workout sessions and exercise-set logging/history.
- Safe confirmation before deleting workout plans, sessions, sets and focus sessions.
- Hydration logging with daily totals, editing and confirmed deletion.
- Nutrition meal logging with optional calories/macros, editing and confirmed deletion; no automatic estimates or prescribed targets.
- Study/focus sessions with subject/goal, start/finish, interruption count and local history.
- Local Room v2 persistence and reviewed v1→v2 migration.
- Versioned Wellness Backup codec coverage for workouts, hydration, nutrition and focus.

## Validation

- Exact-head PR CI passed Android unit/Compose tests, Android lint, Debug APK assembly, Room schema preflight, Native privacy guardrails, legacy JavaScript regression, workflow consistency and actionlint.
- The release workflow must rerun the same Android test/lint/Debug build and Room/Native safety preflights on the exact main-derived release source before publishing.
- Physical-device QA is not represented by CI and remains an owner action.

## Important limitations

- This is an unsigned Debug preview for testing only, not a production-signed release.
- Trading, risk management, Native MT5 ingestion, reports, unified app-wide Backup/Restore and WebView retirement are not included.
- Workout-specific reminders, expanded hydration charts/targets, study library and full Pomodoro flows remain open.
- No cloud sync, network data transfer, broker credentials, order automation or medical/nutrition recommendations are introduced.
- Install/upgrade, RTL/font scaling, persistence, Health Connect permission lifecycle, notifications, Doze and reboot behavior must be tested on a physical Android device.
