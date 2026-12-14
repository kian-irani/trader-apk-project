# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Current candidate: Room schema v15 · full-app backup codec v12; merged main remains on the preceding v14/v11 baseline until merge.
CI: Main Android Debug + Room schema passed on the exact main head. The prior candidate head failed docs/showcase consistency before Gradle setup; compilation, unit tests and schema validation were skipped. The corrected documentation/validator commit requires a new exact-head result.
## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Persistence, revision history, migration and backup compatibility are on main. |
| TRADE-EDIT B2/C | Blocked | Compose dialog-host assertions cannot find the edit-history/manual-mark nodes after action taps; use an isolated Dialog/Host test strategy. |
| M3-M4 | Partial | Candidate contains profile domain/validation, offline sizing, Room migration/repositories and backup v12; profile-management UI, trade-selection UI and exact-head gate remain. |
| NATIVE-10 / MT5 | Partial | Parser/inbox, exact account+ticket matching, audit and conflict-safe Undo are integrated; real notification lifecycle/device QA remains. |
| UI-I18N | Partial | Navigation, Wellness, Life, Today and Trading resources migrated; other screens and full-tree scanner remain. |
| O4 | Blocked | Pinned Material3 dependencies lack Navigation Suite; adaptive navigation must retain the current AGP/SDK baseline. |
| UI-MOTION | Partial | Local/system reduced-motion preference and runtime observer integrated; screen-transition audit and Heavy suite remain. |
| UI-A11Y | Partial | Shared switch/error/empty semantics regressions integrated; page-level audit and physical TalkBack remain. |
| UI-REFACTOR | Implemented | Wellness, Life and AppNavigation are split into focused files with route regression coverage. |
| UI-TODAY-TRADING | Partial | Core dashboards and journal integrated; responsive, TalkBack and font-scale audit remain. |
| UI-SCREENSHOTS | Partial | Mockup provenance recorded and legacy WebView captures removed; Native captures await responsive/accessibility acceptance. |
| NATIVE-15 / RC | Blocked | Requires product quality closure, Heavy gate, owner device QA and production-signing inputs. |
## Verified main baseline
- Native runtime is Kotlin/Compose; WebView, HTML and JavaScript are outside Android feature scope.
- Main bottom navigation uses Material vector icons and migrated screens use paired Persian/English resources.
- TRADE-EDIT B2 persistence is integrated; Compose Slice C remains blocked and unmerged.
- The candidate sizing calculator is advisory-only, offline, same-currency and fail-closed; no sizing UI is available yet.
## Open work / blockers
- M3-M4 profile forms, confirmation, trade selection, integration tests and exact-head Android gate.
- UI-I18N remaining screens; O4 adaptive layouts; UI-MOTION, UI-A11Y and UI-TODAY responsive/accessibility coverage.
- Trade Edit Slice C test-host strategy; MT5 physical lifecycle; N1-N3 descriptive review.
## Needs-User
- Galaxy A53: MT5 lifecycle, TalkBack/font-scale/RTL, Health Connect, SAF, alarms/Doze/reboot and install/upgrade QA.
- Repository ruleset/protection (currently disabled), production signing credentials and store publishing.
## Next
1. Verify Android Debug + Room schema on the updated candidate exact head; do not merge before a green result and feature acceptance.
2. Complete M3-M4 profile UI, explicit trade linkage and integration coverage.
3. Continue the next Ready plan group and non-device UI/MT5 work; retain Trade Edit C and O4 blockers until their root causes are addressed.
