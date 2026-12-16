# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: VERSION 1.0-dev · Room schema v15 · full-app backup codec v12.
Room artifact: generated snapshots 1..15 are committed by KSP autorecord; Room v15 matches the source schema.
CI: Android Debug + Room schema و Safe topic branch cleanup روی latest main سبز هستند؛ خطای compile تست Trade Editor رفع و exact-head تأیید شد؛ docs-sync و suiteهای UI-I18N موفق‌اند.
GitHub Settings: active branch protection cannot be verified through the integration; see Needs-User and REPO-STATE report.

## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v15، migration، revision history و backup v12. |
| TRADE-EDIT B2/C | Implemented | stateless content، host-state/callbacks و closed-edit/manual-mark wiring در TradingScreen تکمیل؛ Dialog-window checks فقط Heavy. |
| M3-M4 | Implemented | تمام معیارهای domain، Room v15، backup v12، repository، profile UI، trade-editor sizing preview و گزارش جداگانهٔ هر profile/currency روی Fast Gate دقیق سبز هستند. |
| NATIVE-10 / MT5 | Partial | Inbox، exact account+source-ticket matching و auto-apply محدود به DEAL خروج کامل با audit/Undo حاضر؛ device lifecycle QA باز است. |
| UI-I18N | Partial | Navigation، Wellness، Life، Today/Dashboard، Personal/Finance، Reports، Backup/Restore، Onboarding/Settings، Planner، MT5 Inbox/confirmation، Trade Editor، حذف معامله، MT5 ticket و session accessibility localized؛ اسکن کامل UI tree باقی است. |
| O4 | Partial | NavigationBar در compact حاضر؛ NavigationRail برای Medium/Expanded با APIهای stable موجود باقی است. |
| UI-MOTION / UI-A11Y | Partial | reduced-motion و semantics مشترک حاضر؛ Heavy UI و audit صفحه‌ای باز است. |
| NATIVE-15 / RC | Blocked | Heavy gate، device QA، signing و پذیرش انتشار لازم‌اند. |

## Verified baseline
- Runtime بومی Kotlin/Compose؛ داده محلی Room/DataStore؛ بدون WebView در Android.
- Room schema v15، snapshotهای پیوسته 1..15؛ فایل‌ها فقط با KSP تولید می‌شوند.
- Backup codec v12؛ backward decode نسخه‌های v1 تا v11 در Fast Gate دقیق تأیید شد.
- 1113 کلید English/Persian جفت و یکتا هستند؛ Personal/Finance، Reports، Backup/Restore، Onboarding/Settings، Planner، Trading Editor، MT5 dialogs/ticket و session accessibility از منابع جفت‌شده استفاده می‌کنند؛ bottom navigation از Material vector icons استفاده می‌کند.
- CI روی SHA دقیق؛ CI جایگزین تست فیزیکی یا release نیست.

## Open work
- Assumed: C2 branches are re-derived only as PLAN slices on main; no wholesale merge, no handwritten Room snapshot, and no old migration/version copy.
- Branch review: 66/66 کامل؛ C1=32، C2=6، C4=28، C0/C3=0. هر شش C2 tip با SHA قابل‌بازیابی‌اند؛ D14/D15 در DECISIONS و D15 handoff در REPO-SETTINGS ثبت‌اند؛ فقط main فعال است.
- M3–M4 تکمیل شد: گزارش profile-linked accountها با شناسهٔ پایدار، fallback برای legacy alias، تفکیک جداگانهٔ هر P/L currency و عدم cross-currency aggregation تست و تأیید شده است.
- REPOSITORY-RESCUE تا 5.4 و Trade Edit Slice C بسته‌اند؛ host-state/callback tests در Fast Gate و host wiring در TradingScreen تأیید شده‌اند. Dialog-window assertions در Fast Gate وجود ندارند و هر بررسی window فقط Heavy است.

## Needs-User
- GitHub Settings/ruleset: "Allow" enforcement=disabled و rules=[]؛ خواندن branch protection خطای HTTP 403 "Resource not accessible by integration" داد.
- QA فیزیکی Galaxy A53: MT5 lifecycle، TalkBack/font scale/RTL، Health Connect، SAF و alarms/Doze/reboot.

## Next
1. UI-I18N: اسکن کامل تمام فایل‌های ui، انتقال متن‌های باقی‌مانده به منابع جفت‌شده و حذف --paths از gate.
