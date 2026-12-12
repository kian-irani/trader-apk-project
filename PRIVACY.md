# Privacy

## Current product behavior

Life & Trading Assistant is a local-first Native Android application. Personal, wellness and trading records are stored in the local Room database; preferences are stored in DataStore. A backend, account service, cloud synchronization, analytics upload or network-dependent market-data service is not part of the current Native MVP.

## Data categories

Depending on enabled modules, local records may include planner tasks, checklist states, sleep sessions imported from Health Connect, habits, workouts, hydration, optional nutrition notes, focus sessions, personal events, finance records, manual trade records and structured MT5 notification events.

## Health Connect

Sleep import is optional and read-only. The app requests Health Connect sleep-read permission and imports recent sessions only after the user grants access. The app does not write sleep data back to Health Connect.

## Android permissions and integrations

- POST_NOTIFICATIONS: show app reminders and notifications on Android versions that require it.
- SCHEDULE_EXACT_ALARM: exact reminder scheduling where Android requires user-granted special access; an inexact fallback may be used.
- RECEIVE_BOOT_COMPLETED: restore local reminder schedules after restart.
- VIBRATE: notification feedback.
- READ_SLEEP: read sleep sessions from Health Connect after explicit consent.
- Notification Listener: the Native service requires both explicit in-app MT5 consent and Android Notification Access. The service capture coordinator checks both gates before reading notification text. It filters MetaTrader source packages, parses supported formats and stores structured fields plus a one-way deduplication digest in the local Room inbox; raw text is transient and is not persisted. Revoking either gate prevents capture.

## Sharing, backup and deletion

The current architecture has no server endpoint, account service, cloud sync or analytics upload for app records. Users initiate full-app backup/export through Android Storage Access Framework; exported backup files are versioned and encrypted with the passphrase chosen by the user. Restore validates and previews the file before explicit replacement confirmation. Discipline-score weights and weekly reflection drafts are stored in a separate local Preferences DataStore; they are currently not included in the encrypted full-app backup. Life/trading correlations use only existing records on this device. No external health source, broker service, upload or analytics endpoint is contacted.

A temporary pre-restore recovery snapshot is kept in app-private no-backup storage using Android AtomicFile so an interrupted cross-store restore can be rolled back before the UI is exposed. This local journal is not an exported backup and is not cloud-synced. Android automatic backup and device-transfer of local app data remain disabled. Uninstalling may remove local app data and the local recovery journal; export a backup before uninstalling or changing devices.

## Security

Never submit broker passwords, wallet secrets, personal identifiers or real trading/health exports in public issues. Report vulnerabilities according to [SECURITY.md](SECURITY.md).

## Disclaimer

This application is not financial, medical or legal advice. Verify records and calculations independently.
