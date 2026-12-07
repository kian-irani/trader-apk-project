# Privacy

## Current product behavior
Life & Trading Assistant is designed as a local-first Android application. Current personal, wellness and trading records are stored in the app's local Room database and preferences in DataStore. A backend, account service, cloud synchronization or analytics collection is not part of the current Native MVP.

## Data categories
Depending on enabled modules, records may include planner tasks, checklist states, sleep sessions imported from Health Connect, habits, workouts, hydration, optional nutrition notes, focus sessions, personal events, finance records and manually entered trade records.

## Health Connect
Sleep import is optional and read-only. The app requests Health Connect sleep-read permission and imports recent sessions after the user grants access. The app does not write sleep data back to Health Connect.

## Android permissions
- POST_NOTIFICATIONS: show app reminders and notifications on Android versions that require it.
- SCHEDULE_EXACT_ALARM: exact reminder scheduling where Android requires user-granted special access; an inexact fallback may be used.
- RECEIVE_BOOT_COMPLETED: restore local reminder schedules after restart.
- VIBRATE: notification feedback.
- READ_SLEEP: read sleep sessions from Health Connect after explicit consent.
- Notification Listener: declared as disabled in the manifest; not an active Native feature.

## Sharing and deletion
The current architecture has no server endpoint for uploading app records. Users manage local records in the app; uninstalling may remove local app data. Full app backup/restore is still planned; do not assume the wellness backup covers every data category.

## Security
Never submit broker passwords, wallet secrets, personal identifiers or real trading/health exports in public issues. Report vulnerabilities according to [SECURITY.md](SECURITY.md).

## Disclaimer
This application is not financial, medical or legal advice. Verify records and calculations independently.
