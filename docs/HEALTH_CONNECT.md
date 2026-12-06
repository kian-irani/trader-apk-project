# Health Connect sleep import

## Scope and permissions
- Read-only integration: only `READ_SLEEP` / `SleepSessionRecord`.
- Reads the last 30 days on explicit import or opt-in foreground sync. No background worker, write permission, cloud upload or direct Samsung Health API.
- Third-party health apps are visible only after they sync sleep sessions into Health Connect.

## Pagination and failure policy
- Page size 100; maximum 20 pages / 2,000 records; total timeout 60 seconds.
- Null or empty page token ends pagination. Repeated token, provider failure, timeout, permission revocation, cancellation or page/record cap aborts the whole read. Partial pages are never passed to storage.
- The Bridge permits one read at a time and cancels its coroutine scope with the Activity.

## Local-time and duration policy
- Use each record's `startZoneOffset` and `endZoneOffset` independently.
- Journal date is the local calendar date at the start endpoint. Bedtime uses start offset; wake time uses end offset.
- Elapsed duration is rounded from `endEpochMs - startEpochMs`, not reconstructed from wall-clock minutes; DST transitions therefore preserve actual elapsed time.
- Missing/invalid offsets, unsafe timestamps, sessions shorter than one minute or longer than 24 hours are rejected and counted.
- Fixed offsets are not IANA timezone identifiers. New imports do not infer a timezone such as `Asia/Tehran`. Legacy offset-less entries remain readable but are marked for time review.

## Import integrity and UI
- Duplicate source IDs and exact intervals are duplicates; overlapping intervals and same-date conflicts are conflicts.
- Existing manual sleep data on the same app date is authoritative and is never overwritten.
- The model stores one primary session per date; additional same-date sessions are reported, not merged.
- Imported/duplicate/conflict/invalid counts appear in Native and Web Settings. Provider details are not leaked to UI; data remains local.

## Tests
- Kotlin/JUnit: >100 records, empty/repeated tokens, caps, provider failure, permission revocation, cancellation and timeout.
- Node.js: source offsets, cross-midnight, spring/fall DST, missing offsets, unsafe epochs, >24-hour duration, exact duplicates, overlaps, legacy review and manual-record precedence.
- Static tests: pagination wiring, Native/Web result status, permission handling and mirror parity.

## Physical-device QA still required
On Samsung Galaxy A53 with Health Connect and a synced source app: grant/revoke READ_SLEEP; import a range with more than 100 sessions if available; check DST/cross-midnight records; verify counts and manual-record preservation; close/reopen during import and confirm no partial save.


## Final CI evidence

All four required workflows passed on SHA `3ca0497f5da5862da8b6ace14e9776340b1e34bf`: JavaScript #47650218363, Android/JUnit #47650218287, Web PWA #47650218280 and CodeQL #47650218306. APK artifact #15987577803 is an unsigned Debug test build (SHA-256 `746d715dbca0f2dcf4d67c6a54aaf980509f07f5ba18248b43da5662204fe667`). Physical Samsung Galaxy A53 QA remains required before release.
