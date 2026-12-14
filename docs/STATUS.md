# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Main: Room schema v14 · full-app backup codec v11.
CI: Latest main Fast Gate green; no open or merge-ready PR remains.

## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v14 / backup v11; migration, history and restore tests merged. |
| TRADE-EDIT B2/C | Partial | Transactional edit repository, MT5 baseline preservation and Compose editor/history/manual mark. |
| NATIVE-10 / MT5 | Partial | Parser/inbox/exact match/audit/Undo integrated; physical notification lifecycle QA remains. |
| UI-I18N | In Progress | Navigation, Wellness and Life migrated; Dashboard and remaining UI strings/full-tree guard remain. |
| O4 | Partial | Adaptive NavigationBar/Rail shell in validation; hinge-safe panes and device QA remain. |
| UI-MOTION / A11Y | Partial | Reduced-motion helper/shared semantics cover only part of UI; TalkBack and device validation remain. |
| NATIVE-15 / RC | Blocked | Needs completed MT5 + UI/UX, Heavy gate, owner device QA and production signing. |

## Verified changes on main
- Native navigation uses Material vector icons; destination labels and Navigation/Wellness/Life strings are paired English/Persian resources.
- settings.localeTag configures Android resource resolution and RTL/LTR together; incremental Kotlin literal scanner covers migrated Navigation, Wellness and Life.
- Trade Edit B1 persists append-only history in Room v14 and backup codec v11; older backup restore compatibility is covered.
- Only two documented Roborazzi/Robolectric renders are genuine native captures; neither is emulator nor physical-device QA.

## Open work / blockers
- UI-I18N: migrate Today/Dashboard, Personal/Finance, Reports, Backup, Settings, Planner and Trading; expand scanner until full-tree zero-literal.
- O4: initial responsive shell is under review; hinge avoidance, two-pane Today/Trading and real tablet/foldable validation remain.
- UI files still exceed the ~400-line standard; extract feature screens while preserving route/state behavior.
- Motion/accessibility: screen transition audit, reduced-motion coverage, semantics tests, full font-scale and TalkBack remain open.
- Screenshot provenance audit and native fa/en + light/dark golden captures remain open.
- Trade Edit B2/C, M3-M4 metadata and MT5 lifecycle regression/physical acceptance remain open.

## Needs-User
- Galaxy A53: MT5 permission/lifecycle, real notification formats, TalkBack, font scale/RTL, Health Connect, SAF, alarms/Doze/reboot and install/upgrade.
- Release-only settings, production signing credentials and store publishing.

## Next
1. Verify adaptive-navigation exact-head Android Debug + Room schema and merge only on green.
2. Continue UI-I18N with Today/Dashboard and widen the scanner one tested feature at a time.
3. Finish hinge-safe Today/Trading panes, UI motion/accessibility, Trade Edit B2/C and MT5 acceptance.
