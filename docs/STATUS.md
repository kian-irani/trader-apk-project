# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Main: 39e688891cee457b34a6d375902ec4d4653569a0; Room schema v14 · full-app backup codec v11.
CI: PRs #412, #415, #417 and #418 passed Android Debug + Room schema on exact heads; #418 merged as 39e68889; #419 ready for review; exact-head CI is pending.

## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Domain Slice A + Room v14 / backup v11; migration and history tests merged. |
| TRADE-EDIT B2/C | Partial | Transactional repository, MT5 baseline preservation, Compose fa/en editor/history/manual mark. |
| NATIVE-10 / MT5 | Partial | Parser/inbox/exact matching/audit/Undo integrated; real notification lifecycle QA remains. |
| UX-00…UX-07 | Partial | Shared UI foundation exists; resource migration, adaptive layouts, motion, accessibility and Today/Trading visual redesign remain. |
| O4 | Partial | No window size classes, adaptive rail or foldable layouts yet. |
| NATIVE-13.1 | Partial | Shared semantics regressions exist; coverage and device TalkBack remain. |
| NATIVE-15 / RC | Blocked | Requires completed MT5 + UI/UX, full CI, owner device QA and production signing. |
| REPO-SHOWCASE | Implemented | Bilingual README/artwork flow and deterministic daily-planner diagram merged. |

## Verified changes on main
- Navigation uses Material vector ImageVector icons instead of text glyphs; PR #415 exact-head Android Debug + Room schema succeeded.
- Trade Edit B1: Room 13→14, schema v14, backup codec v11; PR #412 exact-head Android Debug + Room schema succeeded.
- Navigation and Wellness use vector icons/resources as applicable and paired English/Persian strings; settings.localeTag configures Android resources and RTL/LTR together; incremental scanner/tests are wired into native quality validation.
- docs/SCREENSHOTS.md confirms only two genuine Compose Roborazzi renders; these are not emulator or physical-device captures.

## Open work / blockers
- UI-I18N: Navigation and Wellness are merged; Life source now uses paired English/Persian resources with an English UI regression and scanner scope expansion in the current PR. Dashboard/other screens and full-tree zero-literal gate remain open.
- O4, motion and accessibility: existing reduced-motion helper and shared semantics cover only part of UI; tablet/foldable and full TalkBack coverage are not implemented.
- UI files remain large: WellnessScreens.kt ~730 lines after resource references, LifeScreens.kt ~610 lines after extraction of 67 strings; screen extraction/refactor remains open.
- Screenshot PNG/preview provenance still needs a file-by-file audit; do not call mockups device captures.
- MT5/Trade Edit B2/C and physical notification lifecycle remain open; old PR #404 targets a stale Room baseline and needs a fresh branch if resumed.

## Needs-User
- Galaxy A53: MT5 permission/lifecycle and real broker notification checks; TalkBack, font scale, RTL, Health Connect, SAF, alarms/Doze/reboot and install/upgrade.
- Release-only settings, signing keystore/credentials and store publishing; never claim release readiness before these owner actions.

## Next
1. Finish Life localization exact-head CI and merge; migrate Today/Dashboard next.
2. Expand scanner to Personal/Reports/Settings/Planner/Trading one tested feature at a time.
3. Implement O4, motion/accessibility, screen refactors and Today/Trading redesign; then Trade Edit B2/C and MT5 acceptance.
