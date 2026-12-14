# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: VERSION 1.0-dev · Room schema v15 · full-app backup codec v11.
Room artifact: generated snapshots 1..15 are committed by KSP autorecord; the v15 non-bot Fast Gate is pending after documentation-validator corrections.
CI: exact SHA 89c8687 passed before the migration; Room v15 Fast Gate has not reached Gradle because documentation validators still need alignment.
Ruleset: live "Allow" (28878097) is disabled with no rules; branch-protection read returned HTTP 403.

## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v15، migration، revision history و backup v11. |
| TRADE-EDIT B2/C | Partial | B2 persistence موجود؛ Slice C تست stateless Dialog/Host و wiring می‌خواهد. |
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
- Candidate #434: draft باز؛ domain sizing و Room v15 profile storage از نو روی main پیاده شده؛ profile-aware backup/restore coverage و repository/UI wiring باقی است.
- Trade Edit Slice C و سپس RESCUE-6 طبق ترتیب PLAN.

## Needs-User
- GitHub Settings/ruleset: "Allow" enforcement=disabled و rules=[]؛ خواندن branch protection خطای HTTP 403 "Resource not accessible by integration" داد.
- QA فیزیکی Galaxy A53: MT5 lifecycle، TalkBack/font scale/RTL، Health Connect، SAF و alarms/Doze/reboot.

## Next
1. M3-M4: profile-aware backup/restore و data-preservation tests؛ سپس repository/UI wiring.
