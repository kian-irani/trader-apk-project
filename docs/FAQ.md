# FAQ

## Is a Native APK available?

A limited **Wellness-only Native Debug preview** is available from the official Releases page. It is unsigned/test-only and does not represent the complete Life & Trading Assistant. Older releases may be Hybrid/WebView builds; check each release note and SHA-256 before installation.

## Is this a desktop application?

No. The current product target is Native Android. A desktop client is not implemented or in the current roadmap.

## Does the app connect to my broker?

No. It does not request broker credentials or connect to a broker backend. MT5 integration reads supported notifications only; it never places, modifies or closes orders.

## Does MetaTrader auto-logging work?

The Native notification pipeline is implemented as an optional feature. It requires both Android Notification Access and explicit in-app Auto Journal consent. Supported notifications are parsed into a local Room review inbox; raw text is not persisted. Trade import requires explicit user confirmation. Real-device grant/revoke/restart and broker-format QA remain open.

## Are my records synced to the cloud?

No. No cloud account or synchronization service is part of the current Native MVP. Records are stored locally in Room/DataStore.

## Does it calculate position size?

Not in the current user-facing UI. A draft branch contains validated user-entered profiles and an offline calculator, but account/instrument profile creation, explicit confirmation and trade selection UI are still unfinished. The calculator does not read broker data or convert currencies.

## Is the app financial advice?

No. It is a personal planner and journaling tool. Trading involves risk.

## Why does Android ask for permissions?

Notifications, exact alarms, Health Connect sleep reads and MT5 Notification Access serve separate optional features. MT5 access additionally requires the in-app consent switch; either gate can be revoked.

## Can I donate?

Yes, optionally. See [Support / Donate](community/DONATE.md). Donations do not unlock features or guarantee support.
