# MT5 Auto Journal — Consent and queue handling

## Default and consent

MT5 notification ingestion is **off by default** on fresh installs. Android stores a separate `auto_journal_consent` marker only when the user explicitly changes the Auto Journal switch. Ingestion requires both that marker and `auto_journal=true`.

For migration, a legacy `auto_journal=true` value without the consent marker is treated as **not consented** and therefore remains off. Earlier app versions wrote the setting during WebView startup, so the old boolean alone cannot prove that the user explicitly opted in. The user can enable ingestion again from Android Settings.

The Android Notification Listener permission and the Auto Journal switch are independent controls. Granting OS listener access does not enable ingestion. Both must be active.

## Turning ingestion off

Turning the switch off stops collecting new MT5 notifications. It does not delete or rewrite notifications already stored in the local queue. Existing records remain available for review and import.

## Clearing stored notifications

Queue clearing is a separate destructive action in Android Settings. The app displays the current number of stored notifications and requires an explicit confirmation that explains the deletion is irreversible. Cancelling the confirmation leaves the queue unchanged.

## Data handling

- Only supported MetaTrader notification messages are considered by the listener.
- The queue is stored locally in Android SharedPreferences.
- No broker credentials are requested or stored.
- The listener does not place, edit, or close MT5 orders or positions.
- Users can disable future ingestion without deleting existing records.

## Validation

Automated tests cover fresh-install default-off, legacy preference migration without consent, explicit opt-in, explicit opt-out, and the confirmation gate for queue clearing. Static regression checks verify that WebView startup does not write consent, Android and Web canonical assets match, and disabling ingestion does not clear the queue.


## Supported Android notification sources

The listener accepts only the official MetaQuotes Android package IDs:
- MetaTrader 5: `net.metaquotes.metatrader5`
- MetaTrader 4: `net.metaquotes.metatrader4`

Broker names and trading servers inside the official MetaTrader app do not change its Android package ID. Broker-branded or third-party MetaTrader builds are not accepted by substring matching; add a variant only after its exact package ID is verified and reviewed.


## Package allowlist validation — 2026-12-06

The Android listener now uses `MtNotificationPackagePolicy` rather than substring matching. The accepted package IDs are exactly `net.metaquotes.metatrader5` (MT5) and `net.metaquotes.metatrader4` (MT4). `MtNotificationPackagePolicyTest` verifies these official IDs and rejects unrelated package names. Broker-branded builds remain unsupported unless their exact Android package ID is verified and explicitly reviewed. This completes only the package-filter subtask of Issue #49; event dedupe, reconnect replay protection, queue reliability and ambiguous trade-event reconciliation remain open.


## Queue capacity and persistence failure behavior — P1 #49

The Android notification queue is capped at 500 pending records. When the queue is full, the listener applies backpressure: it does not append the new notification and does not evict or rewrite any older pending record. Native notification feedback tells the user that the queue is full and must be reviewed/imported or explicitly cleared from Settings before new events can be stored.

Queue and dedupe-ledger updates are committed together with `SharedPreferences.commit()`. A false commit result is surfaced as a storage-failure notification; parsing/storage exceptions are also surfaced instead of being silently swallowed. The existing queue remains unchanged on a failed commit. Queue clearing remains a separate explicit confirmation action.

Automated coverage:
- `MtQueuePolicyTest` verifies below-capacity and at/above-capacity behavior.
- `tests/static-assets.js` verifies no oldest-record eviction, visible queue-full and storage-failure feedback, and handling of the `commit()` result.
- Android JUnit, JavaScript and CodeQL must pass on the final PR head before this subtask is marked complete.

Limit: Android `SharedPreferences.commit()` reports success/failure but does not expose a recoverable reason. The UI therefore reports a generic storage failure, not a guessed cause such as low disk space.


## Conservative position reconciliation — P1 #49

Close and position-modification events must not mutate a position unless candidate selection is unique:
- A modification may use one exact previous-SL/TP candidate, one unique near candidate, or the sole matching open position. Multiple exact/near candidates are ambiguous and are not changed.
- A close may use one unique exact-volume candidate or one unique larger-volume candidate for a partial close. Multiple candidates at the selected priority are ambiguous; an exit larger than every matching open volume is held for review rather than consuming a smaller position.
- Zero-profit closes do not use profit sign as a direction filter; the direction and unique volume match still have to identify one position.
- An ambiguous or unmatched close is held in the existing wait/review queue. It must not reduce open volume, create a closed-trade record, or contribute R/statistics.
- A unique partial close reduces only the matched position's remaining volume.

Regression tests cover duplicate exact-volume positions, ambiguous modifications, multiple partial-close candidates and a unique zero-profit close. These tests are not considered passed until JavaScript CI runs on the final PR head.


## Final validation notes — P1 #49

The JavaScript, Android JUnit/Debug APK, Web PWA and CodeQL workflows passed on SHA e68c491ff24063f2325c5dd42f60d4b326d02edf. The Android Debug APK artifact is 15986968115 (SHA-256 91b680f5d8f0cea68620ff4f443fd2e1a8d30ccd20f79f1ec321cc8d33b3d478). A follow-up unit test for the successful/failed SharedPreferences commit-result mapping was added afterward; final issue closure waits for its exact-head CI.


## Final exact-head CI result — P1 #49

All required workflows passed on SHA f968456b947b3c39871be8ba6834d8c301ef52a1: JavaScript Tests #47648557131, Android Debug/JUnit/APK #47648557079, Web PWA #47648557058 and CodeQL #47648557135. JUnit includes both successful and failed SharedPreferences commit-result mapping. The Debug APK artifact is 15986983663 with SHA-256 18f6dd0302f4d107f82798d6275a8cd9caa456bc7dafd70ca71f4b388a657243. Issue #49 remains open until PR #42 is merged; P0 #48 physical-device QA remains separate.
