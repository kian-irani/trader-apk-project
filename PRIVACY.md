# Privacy

## Current product behavior
Life & Trading Assistant is designed as a local-first Android application. Current personal, wellness and trading records are stored in the app's local Room database and preferences in DataStore. A backend, account service, cloud synchronization or analytics collection is not part of the current Native MVP.

## Data categories
Depending on enabled modules, records may include planner tasks, checklist states, sleep sessions imported from Health Connect, habits, workouts, hydration, optional nutrition notes, focus sessions, personal events, finance records and manually entered trade records and structured MT5 notification events.

## Health Connect
Sleep import is optional and read-only. The app requests Health Connect sleep-read permission and imports recent sessions after the user grants access. The app does not write sleep data back to Health Connect.

## Android permissions
- POST_NOTIFICATIONS: show app reminders and notifications on Android versions that require it.
- SCHEDULE_EXACT_ALARM: exact reminder scheduling where Android requires user-granted special access; an inexact fallback may be used.
- RECEIVE_BOOT_COMPLETED: restore local reminder schedules after restart.
- VIBRATE: notification feedback.
- READ_SLEEP: read sleep sessions from Health Connect after explicit consent.
- Notification Listener: the Native service is discoverable by Android but requires both the user's explicit in-app MT5 consent and Android Notification Access. Capture is limited to the allowlisted MetaTrader package(s), stores structured events in the local Room inbox, and does not execute or modify trades. Revoking either gate prevents capture.

## Sharing and deletion
The current architecture has no server endpoint, account service, cloud sync or analytics upload for app records. Users initiate full-app backup/export through Android's Storage Access Framework; exported backup files are versioned and encrypted with the passphrase chosen by the user. Restore validates and previews the file before explicit replacement confirmation. A temporary pre-restore recovery snapshot is kept in app-private no-backup storage using Android AtomicFile so an interrupted cross-store restore can be rolled back before the UI is exposed; this local journal is not an exported backup and is not cloud-synced. Android automatic backup and device-transfer of local app data remain disabled. Uninstalling may remove local app data and the local recovery journal; users should export a backup before uninstalling or changing devices.

## Security
Never submit broker passwords, wallet secrets, personal identifiers or real trading/health exports in public issues. Report vulnerabilities according to [SECURITY.md](SECURITY.md).

## Disclaimer
This application is not financial, medical or legal advice. Verify records and calculations independently.
