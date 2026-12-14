# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: Room schema v14 · full-app backup codec v11.
CI: Exact-head Android Debug + Room schema passed for PRs #424/#426/#427/#428/#429 (#1787/#1790/#1797/#1801/#1811); main post-merge runs #1788/#1791/#1798/#1802/#1812 passed.
## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v14 / backup v11; migration, history and restore tests merged. |
| TRADE-EDIT B2/C | Partial | B2 integrated; Slice C closed-trade editor/history and open-position manual-mark Compose flows implemented; exact-head UI regression pending. |
| NATIVE-10 / MT5 | Partial | Parser/inbox/exact match/audit/Undo; physical notification lifecycle remains. |
| UI-I18N | Partial | Navigation, Wellness, Life, Today and Trading strings migrated; Personal, Reports, Backup, Settings, Planner and remaining Dashboard copy plus full-tree guard remain. |
| O4 | Blocked | Navigation Suite absent from pinned baseline; adaptive 1.3 needs AGP 9.1/SDK 37. |
| UI-MOTION | Partial | Local/system reduced-motion preference and runtime observer are merged; exact-head Android Debug + Room schema passed. |
| UI-A11Y | Partial | Shared switch/error/empty-state semantics are being strengthened; page audit and physical TalkBack remain. |
| UI-REFACTOR | Implemented | Wellness, Life and AppNavigation split into focused files; exact-head Android Debug + Room schema green and route regression merged. |
| UI-TODAY-TRADING | Partial | Today and Trading core refresh merged; compact/expanded, TalkBack and font-scale audit remain before new screenshots. |
| UI-SCREENSHOTS | Partial | README/mockup provenance audit complete; legacy WebView PNGs removed from current tree; fresh Native captures are blocked until section 6 responsive/accessibility passes. |
| NATIVE-15 / RC | Blocked | Needs MT5 + UI/UX, Heavy gate, owner device QA and production signing. |
## Verified main baseline
- Material vector navigation icons and paired English/Persian Navigation/Wellness/Life resources are merged.
- settings.localeTag configures Android resources and RTL/LTR; scanner covers migrated Navigation, Wellness and Life.
- Trade Edit B1 is merged with Room v14 / backup v11; legacy restore compatibility is covered.
- Only two documented Roborazzi renders are native evidence; neither is emulator nor physical-device QA.
## Open work / blockers
- UI-I18N: Personal, Reports, Backup, Settings, Planner and remaining Dashboard strings plus full-tree guard.
- O4: build a Bar/Rail shell using APIs on the pinned dependency baseline; hinge-safe Today/Trading panes remain.
- UI-MOTION: exact-head Android/Room gate and Heavy Compose suite pending; later screen-transition audit remains.
- A11Y, responsive UI/screenshot follow-up, Trade Edit Slice C exact-head regression, M3-M4 and MT5 lifecycle remain open.
## Needs-User
- Galaxy A53: MT5 notifications, TalkBack, font scale/RTL, Health Connect, SAF, alarms/Doze/reboot and install/upgrade.
- Production signing credentials, release settings and store publishing.
## Next
1. Verify Trade Edit Slice C Compose UI tests and exact-head Android Debug + Room schema, then close the group.
2. Finish Today/Trading responsive, TalkBack and font-scale audit; then unblock reproducible Native screenshots.
3. Continue the next Ready groups; O4 remains blocked on a compatible API.
