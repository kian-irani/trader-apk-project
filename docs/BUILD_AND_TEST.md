# Build and Test Baseline

## Repository baseline reviewed
- Android app: Java + WebView.
- UI asset: app/src/main/assets/index.html.
- MT5 parser: app/src/main/assets/mt.js.
- Parser tests: tests/mt.js.
- Android shell: MainActivity.java, MtListener.java, Alarms.java, Notes.java.
- Workflows: android-build.yml and build.yml.

## Known commands
- Parser tests: node tests/mt.js
- Debug APK: gradle --no-daemon clean assembleDebug
- Release APK: gradle :app:assembleRelease (requires signing configuration and secure Actions secrets).

## Previously observed Actions state (2026-12-05)
- Debug workflow run 47553665967 completed successfully and produced a Debug APK artifact.
- Release workflow run 47553665930 failed at Restore signing key because KEYSTORE_B64 was missing.
- This is historical evidence only. Re-run the workflow after relevant changes before claiming current success.

## Test policy
- Never claim a test passed unless its output or successful Actions run is available.
- Run parser tests for every parser change.
- Run Android Debug build for Android/asset integration changes.
- Release signing must remain separate from Debug and must not require secrets for local/debug validation.
- Never commit a keystore, password, token, or encoded signing key.
- UI source review is valid for implementation planning; device/emulator rendering is an additional QA layer, not a prerequisite for continuing code work.


## UI foundation branch validation (2026-12-05)
Branch: ui/design-system-refresh

- MT5 parser suite: PASS; all reported cases passed (recognized event formats, order/deal linking, SL/TP changes, duplicate delivery, account masking, pending orders, partial close, missing entry and unknown text).
- Inline JavaScript syntax compilation: PASS.
- Next-activity selection cases (before first activity, active activity, overnight activity, and end-of-day wrap): PASS.
- Dashboard checklist progress binding: source-level check PASS.
- CSS block brace balance and style-tag structure: PASS.
- Tehran date binding, dark-default tokens, reduced-motion and component-state styles: source checks PASS.
- Existing eight content sections remain present: PASS.
- MT5 parser file unchanged from main: PASS.
- Android Debug APK build: NOT RUN in this environment; must be verified by Android-capable CI before integration.
- Device/emulator visual QA: NOT RUN; source-level responsive/RTL checks are not a substitute for runtime rendering.


## Five-area navigation validation
- Inline JavaScript syntax: PASS.
- All five primary groups mapped: PASS.
- All eight legacy sections remain reachable: source-level mapping PASS.
- Browser back/forward history uses secondary tab state: source-level check PASS.
- Journal edit action routes to the Journal subpage: source-level check PASS.
- MT5 parser suite: PASS; parser source unchanged.
- Android Debug APK and live WebView interaction test: pending CI/device verification.


## Five-tab navigation runtime simulation (2026-12-05)
- Main navigation buttons: 5 — PASS.
- Secondary navigation buttons: 8 — PASS.
- Home, Trading, Positions and Reports selection: PASS.
- Only the selected legacy section remains visible: PASS.
- Subnavigation visibility and selected states: PASS.
- Browser history and journal-edit routing: source-level checks PASS.
- MT5 parser suite and inline JavaScript syntax: PASS.
- Android Debug APK for this navigation branch: pending merge-triggered CI.


## Phase 02 integrated validation
- Android Debug APK: PASS — Actions run 47564617808.
- Artifact: TraderJournal-APK (artifact ID 15951432789).
- Android Debug workflow: https://github.com/kian-irani/trader-apk-project/actions/runs/47564617808
- Release workflow: FAIL at signing-key restore because repository Secret KEYSTORE_B64 is not configured; no keystore or signing secret was added to source.
- MT5 parser tests: PASS; parser source unchanged by UI work.
- Inline JavaScript syntax, CSS structure, navigation routing simulation, overnight activity selection and eight-section reachability: PASS.
- Device/emulator visual QA: deferred to PHASE 24; not represented as passed.
