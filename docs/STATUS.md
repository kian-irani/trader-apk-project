# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: VERSION 1.0-dev · Room schema v15 · full-app backup codec v11.
Room artifact: generated snapshots 1..15 are committed by KSP autorecord; Room v15 validation passed on exact main SHA 8bb6ff0.
CI: Android Debug + Room schema passed on exact SHA 8bb6ff08; run 49373334984. Safe cleanup run 49373334988 also passed.
Ruleset: live "Allow" (28878097) is disabled with no rules; branch-protection read returned HTTP 403.

## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v15، migration، revision history و backup v11. |
| TRADE-EDIT B2/C | Partial | B2 persistence موجود؛ Slice C تست stateless Dialog/Host و wiring می‌خواهد. |
| M3-M4 | Partial | Domain validator/sizer و Room v15 profile storage/migration CI-green؛ profile-aware backup/restore و repository/UI wiring باز است. |
| NATIVE-10 / MT5 | Partial | Inbox، matching، audit و Undo حاضر؛ device lifecycle QA باز است. |
| UI-I18N | Partial | Navigation، Wellness، Life، Today و Trading localized؛ بقیه صفحه‌ها بازند. |
| O4 | Partial | NavigationBar در compact حاضر؛ NavigationRail برای Medium/Expanded با APIهای stable موجود باقی است. |
| UI-MOTION / UI-A11Y | Partial | reduced-motion و semantics مشترک حاضر؛ Heavy UI و audit صفحه‌ای باز است. |
| NATIVE-15 / RC | Blocked | Heavy gate، device QA، signing و پذیرش انتشار لازم‌اند. |

## Verified baseline
- Runtime بومی Kotlin/Compose؛ داده محلی Room/DataStore؛ بدون WebView در Android.
- Room schema v15، snapshotهای پیوسته 1..15؛ فایل‌ها فقط با KSP تولید می‌شوند.
- Backup codec v11؛ decoder نسخه‌های v1 تا v11 را می‌پذیرد.
- 613 کلید English/Persian جفت‌اند؛ bottom navigation از Material vector icons استفاده می‌کند.
- CI روی SHA دقیق؛ CI جایگزین تست فیزیکی یا release نیست.

## Open work
- Assumed: C2 branches are re-derived only as PLAN slices on main; no wholesale merge, no handwritten Room snapshot, and no old migration/version copy.
- Branch review: 66/66 کامل؛ C1=32، C2=6، C4=28، C0/C3=0. شش C2 برای re-derive طبق PLAN حفظ شده‌اند؛ هیچ ref/tag دستی ایجاد یا حذف نشده است.
- Candidate #434: draft باز؛ domain/sizer و Room v15 migration روی main re-derive و exact-SHA green شده‌اند؛ profile-aware backup/restore و repository/UI wiring باقی است.
- Trade Edit Slice C و سپس RESCUE-6 طبق ترتیب PLAN.

## Needs-User
- GitHub Settings/ruleset: "Allow" enforcement=disabled و rules=[]؛ خواندن branch protection خطای HTTP 403 "Resource not accessible by integration" داد.
- QA فیزیکی Galaxy A53: MT5 lifecycle، TalkBack/font scale/RTL، Health Connect، SAF و alarms/Doze/reboot.

## Next
1. M3-M4: profile-aware backup/restore v12 و data-preservation/compatibility tests؛ سپس repository mapping و UI wiring.
