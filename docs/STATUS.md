# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: Room schema v14 · full-app backup codec v11.
CI: Reduced-motion PR exact-head Android Debug + Room schema passed; post-merge main CI is being checked.
## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v14 / backup v11; migration, history and restore tests merged. |
| TRADE-EDIT B2/C | Partial | Transactional repository, MT5 baseline, Compose editor/history/manual mark. |
| NATIVE-10 / MT5 | Partial | Parser/inbox/exact match/audit/Undo; physical notification lifecycle remains. |
| UI-I18N | Partial | Navigation, Wellness, Life migrated; Dashboard and full-tree string guard remain. |
| O4 | Blocked | Navigation Suite absent from pinned baseline; adaptive 1.3 needs AGP 9.1/SDK 37. |
| UI-MOTION | Partial | Local/system reduced-motion preference and runtime observer are merged; exact-head Android Debug + Room schema passed. |
| UI-A11Y | Partial | Shared switch/error/empty-state semantics are being strengthened; page audit and physical TalkBack remain. |
| UI-REFACTOR | Partial | Wellness and Life each split into four files (<400 lines) with exact-head Android Debug + Room schema green; AppNavigation remains. |
| NATIVE-15 / RC | Blocked | Needs MT5 + UI/UX, Heavy gate, owner device QA and production signing. |
## Verified main baseline
- Material vector navigation icons and paired English/Persian Navigation/Wellness/Life resources are merged.
- settings.localeTag configures Android resources and RTL/LTR; scanner covers migrated Navigation, Wellness and Life.
- Trade Edit B1 is merged with Room v14 / backup v11; legacy restore compatibility is covered.
- Only two documented Roborazzi renders are native evidence; neither is emulator nor physical-device QA.
## Open work / blockers
- UI-I18N: migrate Today/Dashboard, Personal, Reports, Backup, Settings, Planner and Trading; expand scanner to all UI Kotlin.
- O4: build a Bar/Rail shell using APIs on the pinned dependency baseline; hinge-safe Today/Trading panes remain.
- UI-MOTION: exact-head Android/Room gate and Heavy Compose suite pending; later screen-transition audit remains.
- UI-REFACTOR: Wellness and Life extractions are green on their exact-head Fast Gate; AppNavigation root/scaffold/route graph split remains.
- A11Y, screenshot provenance, Trade Edit B2/C, M3-M4 and MT5 lifecycle remain open.
## Needs-User
- Galaxy A53: MT5 notifications, TalkBack, font scale/RTL, Health Connect, SAF, alarms/Doze/reboot and install/upgrade.
- Production signing credentials, release settings and store publishing.
## Next
1. Split AppNavigation into root scaffold, route graph and feature route extensions; keep repository observation/wiring at the root and preserve route state.
2. Add the route regression and include every extracted route file in the localization guard; run exact-head Android Debug + Room schema.
3. Complete UI-REFACTOR, then proceed to UI-TODAY-TRADING and the remaining Ready groups; O4 stays blocked on a compatible API.
