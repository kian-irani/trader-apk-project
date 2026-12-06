# PHASE 07 — Workout and Backup/Restore Preview

**Preview version:** `0.7.0-preview.1`  
**GitHub tag:** `v0.7.0-preview.1`  
**Release type:** unsigned Android Debug APK for preview/testing; not production-signed.

## Delivered

- Workout catalog, weekly plans, strength/cardio sessions and workout history.
- Versioned workout storage with validated snapshots, legacy migration and crash recovery.
- Versioned backup/restore allowlist including exercises, workout plans, workout sessions and workout schema version.
- Validation of imported backup structure and workout references before writes.
- Legacy backup compatibility: backups created before workout storage do not erase current workout records.
- Recoverable import journal with rollback when a write fails; internal recovery journals are never exported.
- Recovery of interrupted restore operations before the application UI initializes.
- In-app restore confirmation that works without relying on `window.confirm` in Android WebView.
- Canonical Web assets mirrored to Android and backup module included in the PWA offline cache.
- Automated regression coverage for backup/restore, workout storage/UI and static asset parity.

## Validation

The preview workflow must run the same ten JavaScript/static suites as the primary JavaScript CI before building:
`mt`, `dashboard`, `planner`, `sleep`, `habits`, `workouts`, `workout-ui`, `workout-store`, `backup` and `static-assets`.

The PR validation additionally requires Android Debug APK, Web PWA Validation and CodeQL to pass on the final PR head. Main-branch CI is verified after merge.

## Important limitations

- The APK is an unsigned Debug preview for testing only, not a production-signed release.
- Physical-device interaction, restore behavior and persistence QA are intentionally left for the product owner to execute on the target Android phone; automated CI does not replace this testing.
- Android/Web data remain local and separate; no cloud sync is introduced.
- No MT5 order or position automation is included.


## Published preview evidence

- GitHub Release: https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1
- Successful workflow run: `47593235668`.
- Source commit on main: `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`.
- Workflow artifact ID: `15963113462`.
- APK SHA-256: `5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a`.
- A subsequent duplicate trigger (run `47593325506`) was safely rejected because the immutable tag already existed; the original release was not modified.

The APK is an unsigned Debug preview for testing only. Workout reminders and real-device QA remain open; the owner will perform physical-device testing.
