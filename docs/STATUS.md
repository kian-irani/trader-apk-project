# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: VERSION 1.0-dev · Room schema v14 · full-app backup codec v11.
Room artifact: generated snapshots 1..14 are committed; KSP autorecord writes after Room pushes; next non-bot Fast Gate verifies.
CI: Android Debug + Room schema and Safe topic branch cleanup passed on the latest verified documentation SHA.
Ruleset: live "Allow" (28878097) is disabled with no rules; branch-protection read returned HTTP 403.

## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v14، migration، revision history و backup v11. |
| TRADE-EDIT B2/C | Partial | B2 persistence موجود؛ Slice C تست stateless Dialog/Host و wiring می‌خواهد. |
| NATIVE-10 / MT5 | Partial | Inbox، matching، audit و Undo حاضر؛ device lifecycle QA باز است. |
| UI-I18N | Partial | Navigation، Wellness، Life، Today و Trading localized؛ بقیه صفحه‌ها بازند. |
| O4 | Blocked | با APIهای Material3 موجود پیاده‌سازی adaptive shell لازم است. |
| UI-MOTION / UI-A11Y | Partial | reduced-motion و semantics مشترک حاضر؛ Heavy UI و audit صفحه‌ای باز است. |
| NATIVE-15 / RC | Blocked | Heavy gate، device QA، signing و پذیرش انتشار لازم‌اند. |

## Verified baseline
- Runtime بومی Kotlin/Compose؛ داده محلی Room/DataStore؛ بدون WebView در Android.
- Room schema v14، snapshotهای پیوسته 1..14؛ فایل‌ها فقط با KSP تولید می‌شوند.
- Backup codec v11؛ decoder نسخه‌های v1 تا v11 را می‌پذیرد.
- 613 کلید English/Persian جفت‌اند؛ bottom navigation از Material vector icons استفاده می‌کند.
- CI روی SHA دقیق؛ CI جایگزین تست فیزیکی یا release نیست.

## Open work
- Branch rescue: بررسی هر 66 شاخه با کلاس‌های C0–C4 و ثبت تصمیم LAND/LAND-PARTIAL/OBSOLETE در BRANCH-REVIEW.
- Candidate #434: draft باز؛ ارزش metadata/sizing باید با Room v14 و backup v11 دوباره استخراج شود.
- Trade Edit Slice C و سپس RESCUE-6 طبق ترتیب PLAN.

## Needs-User
- GitHub Settings/ruleset: "Allow" enforcement=disabled و rules=[]؛ خواندن branch protection خطای HTTP 403 "Resource not accessible by integration" داد.
- QA فیزیکی Galaxy A53: MT5 lifecycle، TalkBack/font scale/RTL، Health Connect، SAF و alarms/Doze/reboot.

## Next
1. Branch review batch 1/7: مقایسهٔ شاخه‌ها با main و ثبت C0–C4، evidence و نتیجه در docs/reports/BRANCH-REVIEW.md.
