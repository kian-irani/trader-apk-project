# FAQ

## Is a Native APK available?
Not yet. Historical Releases contain legacy Hybrid/WebView previews. Wait for a release explicitly labelled Native Preview.

## Is this a desktop application?
No. The current implemented target is native Android. A desktop client is not present.

## Does the app connect to my broker?
No. It does not request broker credentials or connect to a broker backend.

## Does MetaTrader auto-logging work?
Not in the current Native build. The listener is disabled until opt-in, parser, Room queue and review controls are complete.

## Are my records synced to the cloud?
No cloud account or synchronization service is part of the current Native MVP. Current records are stored locally.

## Does it calculate position size?
Monetary position sizing is disabled until valid account balance and instrument contract metadata are explicitly available.

## Is the app financial advice?
No. It is a personal planner and journaling tool. Trading involves risk.

## Why does Android ask for permissions?
Notifications, exact alarms and Health Connect sleep reads each serve a separate feature. MT5 Notification Access is not active in the current Native build.

## Can I donate?
Yes, optionally. See [Support / Donate](community/DONATE.md). Donations do not unlock features or guarantee support.
