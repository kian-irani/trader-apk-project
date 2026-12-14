# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Current delivery candidate: Room schema v15 · full-app backup codec v12; main remains v14/v11 until merge.
CI: Main Android Debug + Room schema is green on the verified main head. Trade Edit Compose Fast Gate is red; the failing dialog-host regression is recorded below.
## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v14 / backup v11; migration, revision history and backward-restore tests are integrated. |
| TRADE-EDIT B2/C | Blocked | B2 persistence is integrated; Fast Gate cannot find `trade_edit_history_1`, `trade_manual_mark_price` or `trade_manual_mark_clear` after action taps; isolated Dialog/Host test strategy required. |
| M3-M4 | Partial | Explicit account/instrument profiles, sizing, Room 14→15 and backup codec v12 are implemented in PR; exact-head validation is pending. |
| NATIVE-10 / MT5 | Partial | Structured parser/inbox, exact account+ticket matching, audit and conflict-safe Undo; physical notification lifecycle remains. |
| UI-I18N | Partial | Navigation, Wellness, Life, Today and Trading resources migrated; remaining screens and full-tree guard remain. |
| O4 | Blocked | Material Navigation Suite is absent from pinned dependencies; adaptive implementation must preserve the current AGP/SDK baseline. |
| UI-MOTION | Partial | Local/system reduced-motion preference and runtime observer are integrated; full screen-transition audit and Heavy suite remain. |
| UI-A11Y | Partial | Shared switch/error/empty semantics regressions are integrated; page-level audit and physical TalkBack remain. |
| UI-REFACTOR | Implemented | Wellness, Life and AppNavigation are split into feature-focused files with route regression coverage. |
| UI-TODAY-TRADING | Partial | Core dashboards and journal are integrated; responsive, TalkBack and font-scale audit remain. |
| UI-SCREENSHOTS | Partial | Mockup provenance is documented and legacy WebView captures are removed; Native captures await responsive/accessibility acceptance. |
| NATIVE-15 / RC | Blocked | Requires product quality closure, Heavy gate, owner device QA, provenance and production-signing inputs. |
## Verified main baseline
- Native runtime uses Kotlin/Compose; WebView, HTML and JavaScript are outside Android feature scope.
- Bottom navigation uses Material vector icons; migrated screens use paired Persian/English resources and locale-aware RTL/LTR.
- Trade Edit B2 persistence, Room migration and backup compatibility are integrated; Compose Slice C is unmerged because its Robolectric dialog-host assertions still fail.
- M3-M4 uses explicit user-confirmed profiles, exact currency matching, floor-to-step sizing and no broker/FX inference; merge is still gated by Fast Gate.
- Only documented Roborazzi renders are current Native visual evidence; they are not emulator or physical-device QA.
## Open work / blockers
- UI-I18N: migrate Personal, Reports, Backup, Settings, Planner/Checklist and remaining Dashboard text; remove scanner path limits.
- O4: build compatible Bar/Rail navigation and hinge-aware layouts without a toolchain upgrade.
- UI-MOTION/UI-A11Y/UI-TODAY-TRADING: finish full-screen motion, semantics, responsive and large-font coverage.
- Trade Edit Slice C is Blocked on dialog-host semantics; MT5 lifecycle, M3-M4 metadata/sizing and N1-N3 descriptive review remain open.
## Needs-User
- Galaxy A53: MT5 notifications, TalkBack/font scale/RTL, Health Connect, SAF, alarms/Doze/reboot and install/upgrade checks.
- Production signing credentials, repository security/ruleset settings and store publishing.
## Next
1. Start the first Ready PLAN group: M3-M4 account/instrument metadata and conservative offline sizing.
2. Continue UI-I18N, motion, accessibility and MT5 work that does not require owner device access.
3. Reopen Trade Edit Slice C only with an isolated Dialog/Host test strategy; keep all regression tests in Fast Gate.
