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
Trades can be entered manually and edited/deleted. Closed trades open the revision-aware editor and change history from the trade history. Open positions expose a manual-mark action to set, replace or clear a user-observed price; the saved mark includes its timestamp and floating R remains anchored to the original stop. These actions update the local journal only and never send broker orders. The trading checklist and R-multiple metrics support post-trade review. In Trading, use **Trading profiles** to add or edit account and instrument metadata that you enter yourself. Save incomplete values as drafts; unknown values remain blank. Explicit confirmation is accepted only when the relevant Domain validator passes. Archiving removes a profile from active selection while preserving historical trade references. In the trade editor, link only active, confirmed account and instrument profiles. The instrument symbol must exactly match the trade symbol; account currency and instrument tick-value currency must match exactly, with no FX conversion. A preview appears only after both profiles pass validation and valid entry/stop prices are present. It is advisory only and never fills or changes the manual volume field. An archived profile already linked to a historical trade remains attached when editing that record, but cannot be selected for a new link or used for sizing. In **Reports**, profile-linked trades are grouped by the stable account profile and P/L currency; different profiles with the same alias stay separate. Legacy trades without a profile ID keep their normalized account-alias grouping. Each currency has its own report group; no FX conversion or cross-currency total is produced. If a historical profile name is unavailable, the report shows an unavailable-profile label rather than exposing the raw ID. No balance, contract value, price or lot size is inferred.

## MetaTrader
MT5 notification capture is optional and requires both Android Notification Access and explicit in-app Auto Journal consent. The Native listener accepts supported MetaTrader 4/5 packages, parses recognized formats into a local Room inbox and never persists raw notification text. Only a full-volume close DEAL with a unique exact account plus source-backed ticket match can be applied automatically; the before/after audit and guarded Undo are retained. ORDER, POSITION_MODIFIED, partial, ambiguous and unsupported events remain in Review. Manual trade import remains user-controlled and requires confirmation. Real-device grant/revoke/restart and broker-format QA remain open.

## Data and privacy
Records are local-first. No cloud account, backend or multi-device sync is provided by the current Native MVP. Full-app Backup/Restore is implemented with encrypted SAF export/import and recovery safeguards; physical-device recovery QA remains open. Export a backup before uninstalling or changing devices.
