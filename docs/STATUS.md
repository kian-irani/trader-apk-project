# وضعیت جاری پروژه

State: Active delivery — Native Android، Persian-first و Offline-first.
Main: dcf1c92c18d9fe7a433f64b51b61276667a14357 at checkpoint start; Room schema v14 · full-app backup codec v11.
CI: PR #412 Trade Edit B1 passed Android Debug + Room schema on exact head a5ed84c; PR #415 vector navigation icons passed exact-head gate and merged as dcf1c92c.
Docs: Showcase diagram PR #413 merged; old status-only PR #414 is stale and superseded.

## Milestone states
| شناسه | وضعیت | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Domain Slice A + Room v14 / backup v11; migration and history tests merged. |
| TRADE-EDIT B2/C | Ready | Transactional repository, MT5 baseline preservation, Compose fa/en editor/history/manual mark. |
| NATIVE-10 / MT5 | Partial | Parser/inbox/exact matching/audit/Undo integrated; real notification lifecycle QA remains. |
| UX-00…UX-07 | Partial | Shared UI foundation exists; resource migration, adaptive layouts, motion, accessibility and Today/Trading visual redesign remain. |
| O4 | Ready | No window size classes, adaptive rail or foldable layouts yet. |
| NATIVE-13.1 | Partial | Shared semantics regressions exist; coverage and device TalkBack remain. |
| NATIVE-15 / RC | Blocked | Requires completed MT5 + UI/UX, full CI, owner device QA and production signing. |
| REPO-SHOWCASE | Implemented | Bilingual README/artwork flow and deterministic daily-planner diagram merged. |

## Verified changes on main
- Navigation uses Material vector ImageVector icons instead of text glyphs; PR #415 exact-head Android Debug + Room schema succeeded.
- Trade Edit B1: Room 13→14, schema v14, backup codec v11; PR #412 exact-head Android Debug + Room schema succeeded.
- Navigation destination labels/header and entry labels are being moved to paired English/Persian resources in the current localization PR; incremental scanner/tests are wired into native quality validation.
- docs/SCREENSHOTS.md confirms only two genuine Compose Roborazzi renders; these are not emulator or physical-device captures.

## Open work / blockers
- UI-I18N: only navigation files have been migrated in the current slice; all remaining UI Kotlin literals still need extraction. Full-tree scanner must eventually pass with no scope restriction.
- O4, motion and accessibility: existing reduced-motion helper and shared semantics cover only part of UI; tablet/foldable and full TalkBack coverage are not implemented.
- UI files remain large: WellnessScreens.kt ~700 lines, LifeScreens.kt ~570 lines, AppNavigation.kt ~630 lines before route extraction.
- Screenshot PNG/preview provenance still needs a file-by-file audit; do not call mockups device captures.
- MT5/Trade Edit B2/C and physical notification lifecycle remain open; old PR #404 targets a stale Room baseline and needs a fresh branch if resumed.

## Needs-User
- Galaxy A53: MT5 permission/lifecycle and real broker notification checks; TalkBack, font scale, RTL, Health Connect, SAF, alarms/Doze/reboot and install/upgrade.
- Release-only settings, signing keystore/credentials and store publishing; never claim release readiness before these owner actions.

## Next
1. Finish the navigation localization PR and verify its exact-head gate.
2. Continue all remaining UI resource extraction with scanner scope expanded file-by-file.
3. Implement O4, motion/accessibility, screen refactors and Today/Trading redesign; then Trade Edit B2/C and MT5 acceptance.
