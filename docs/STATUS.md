# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: VERSION 1.0-dev · Room schema v15 · full-app backup codec v12.
Room artifact: generated snapshots 1..15 are committed by KSP autorecord; Room v15 matches the source schema.
CI: Android Debug + Room schema and Safe topic branch cleanup succeeded on current main; exact-SHA evidence is in reports/PROGRESS.md.
GitHub Settings: active branch protection cannot be verified through the integration; see Needs-User and REPO-STATE report.

## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v15، migration، revision history و backup v11. |
| TRADE-EDIT B2/C | Partial | B2 persistence موجود؛ Slice C تست stateless Dialog/Host و wiring می‌خواهد. |
| M3-M4 | Partial | Domain validator/sizer و Room v15 profile storage/migration CI-green؛ codec v12 پروفایل‌ها و trade references را serialize می‌کند و تست‌های restore/legacy در Fast Gate جاری‌اند؛ repository/UI wiring باز است. |
| NATIVE-10 / MT5 | Partial | Inbox، exact account+source-ticket matching و auto-apply محدود به DEAL خروج کامل با audit/Undo حاضر؛ device lifecycle QA باز است. |
| UI-I18N | Partial | Navigation، Wellness، Life، Today و Trading localized؛ بقیه صفحه‌ها بازند. |
| O4 | Partial | NavigationBar در compact حاضر؛ NavigationRail برای Medium/Expanded با APIهای stable موجود باقی است. |
| UI-MOTION / UI-A11Y | Partial | reduced-motion و semantics مشترک حاضر؛ Heavy UI و audit صفحه‌ای باز است. |
| NATIVE-15 / RC | Blocked | Heavy gate، device QA، signing و پذیرش انتشار لازم‌اند. |

## Verified baseline
- Runtime بومی Kotlin/Compose؛ داده محلی Room/DataStore؛ بدون WebView در Android.
- Room schema v15، snapshotهای پیوسته 1..15؛ فایل‌ها فقط با KSP تولید می‌شوند.
- Backup codec source v12؛ decoder نسخه‌های v1 تا v12 را می‌پذیرد؛ v1–v11 compatibility tests در Fast Gate همین commit در حال اعتبارسنجی‌اند.
- 613 کلید English/Persian جفت‌اند؛ bottom navigation از Material vector icons استفاده می‌کند.
- CI روی SHA دقیق؛ CI جایگزین تست فیزیکی یا release نیست.

## Open work
- Assumed: C2 branches are re-derived only as PLAN slices on main; no wholesale merge, no handwritten Room snapshot, and no old migration/version copy.
- Branch review: 66/66 کامل؛ C1=32، C2=6، C4=28، C0/C3=0. هر شش C2 tip با SHA قابل‌بازیابی‌اند؛ D14/D15 در DECISIONS و D15 handoff در REPO-SETTINGS ثبت‌اند؛ فقط main فعال است.
- Candidate #434: draft بسته و merge‌نشده؛ head commit با SHA قابل‌بازیابی است. domain/sizer و Room v15 migration روی main با CI سبز حاضرند؛ backup/restore v12 و repository/UI wiring باز است.
- RESCUE-4.2 بسته؛ ترتیب بعدی محصول: M3–M4 backup/restore و repository/UI wiring، سپس Trade Edit Slice C.

## Needs-User
- GitHub Settings/ruleset: "Allow" enforcement=disabled و rules=[]؛ خواندن branch protection خطای HTTP 403 "Resource not accessible by integration" داد.
- QA فیزیکی Galaxy A53: MT5 lifecycle، TalkBack/font scale/RTL، Health Connect، SAF و alarms/Doze/reboot.

## Next
1. M3-M4: تکمیل Fast Gate دقیق codec v12 و compatibility/restore tests؛ سپس repository mapping و UI wiring.
