# MetaTrader notification logging

## Status
**Not implemented as an active Native feature.** `MtListener.java` is legacy code that stores candidate notification text in SharedPreferences. The Android manifest explicitly sets the service to `enabled=false`. A Native Settings consent preference exists, but it does not enable the service.

## Legacy behavior observed in source
- Package name must contain `metaquotes` or `metatrader`.
- Group-summary notifications are ignored.
- Text is accepted only when it matches the legacy pattern beginning with a quoted numeric ticket followed by a colon.
- The legacy queue is held in SharedPreferences under `mt/q`, capped at 500 entries, with a short time-window duplicate check.
- A legacy completion notification is shown for a narrow condition involving `deal #` and `profit:`.

This is not a supported-format guarantee. Broker/app versions, localization and notification layouts can change.

## Required Native design before enablement
1. Explicit in-app explanation and opt-in.
2. Android Notification Access granted by the user in system settings.
3. Service-side consent enforcement and fail-closed behavior after revocation.
4. Strict package/message filtering.
5. Conservative versioned parser with synthetic unit-test fixtures.
6. Durable Room inbox with stable idempotency key and bounded retention.
7. Review queue where each event can be inspected, edited, accepted or discarded.
8. No silent journal creation from ambiguous notifications.
9. Local deletion and privacy controls.
10. No broker credentials, INTERNET permission, order placement or position modification.

## Privacy
Notification text may reveal account identifiers, symbols, trade direction, prices and P/L. The user must understand this before granting access. Events remain local. A notification alone must never prove that a trade is complete.

Keep the service disabled until all acceptance criteria and tests pass.
