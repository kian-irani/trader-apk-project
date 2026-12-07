# Native user guide

This guide describes functionality found in Kotlin/Compose source. Some modules and integrations remain under development.

## First launch and settings
Complete onboarding and review language, timezone, units, theme, primary symbol and enabled modules. Settings are persisted locally. Grant permissions only when you choose the feature that needs them.

## Today and Planner
- Today shows the selected date, daily progress, next scheduled task and a short list of today's activities.
- Planner supports task creation, editing and deletion, date/week navigation, optional time/duration/priority and weekly recurrence.
- Checklist records each task's daily state. A reminder does not automatically mark a task complete.

## Sleep, habits and reminders
- Sleep can be read from Health Connect after explicit permission. The app reads sleep sessions; it does not write health records to Health Connect.
- Habits support a target/unit and date-based progress.
- Local reminders support complete, skip and snooze actions. Exact delivery depends on Android special access and OS power management.

## Wellness and focus
Workout plans, sessions and exercise sets are stored locally. Hydration, optional nutrition and study/focus sessions are user-entered records. The app does not prescribe calorie, macro, hydration or medical targets.

## Personal records
Personal tasks, calendar events and finance transactions are available in the Native personal area. Currency and amount values are user-provided; the app is not a banking integration.

## Trading journal
Trades are manually entered and can be edited/deleted. The trading checklist and R-multiple metrics support post-trade review. Monetary position sizing is intentionally unavailable until valid account balance and instrument contract metadata are explicitly configured and validated.

## MetaTrader
Native MT5 notification ingestion is not enabled. The service remains disabled in the manifest pending explicit Notification Access, parser validation, durable idempotent queueing and review/edit/discard flow.

## Data and privacy
Records are local-first. No cloud account, backend or multi-device sync is provided by the current Native MVP. Full app export/restore is a separate planned milestone.
