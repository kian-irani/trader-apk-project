# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: VERSION 1.0-dev · Room schema v14 · full-app backup codec v11.
Room artifact: snapshots 1..14 are committed; the main-only KSP recorder writes generated snapshots after a Room push, and the next non-bot commit verifies them.
CI: Android Debug + Room schema, Workflow lint and Safe topic branch cleanup are green on current main.

## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v14، migration، revision history و backup v11؛ snapshot v14 ثبت شده است. |
| TRADE-EDIT B2/C | Partial | B2 persistence یکپارچه است؛ Slice C هنوز به تست مستقل Dialog/Host و wiring نیاز دارد. |
| NATIVE-10 / MT5 | Partial | Inbox، تطبیق دقیق account+ticket، audit و Undo؛ QA چرخه اعلان روی دستگاه باز است. |
| UI-I18N | Partial | Navigation، Wellness، Life، Today و Trading منابع جفت‌شده دارند؛ مهاجرت سایر صفحه‌ها باز است. |
| O4 | Blocked | Navigation Suite با dependency فعلی سازگار نیست؛ adaptive shell باید با Material3 موجود پیاده شود. |
| UI-MOTION / UI-A11Y | Partial | reduced-motion و semantics مشترک حاضرند؛ Heavy UI، audit صفحه‌ای و TalkBack باقی است. |
| NATIVE-15 / RC | Blocked | Heavy gate، QA فیزیکی، signing و پذیرش انتشار لازم‌اند. |

## Verified baseline
- Runtime بومی Kotlin/Compose و ذخیره‌سازی محلی Room/DataStore است؛ WebView در Android runtime نیست.
- Room schema v14 و snapshotهای پیوستهٔ 1..14 در main ثبت‌اند؛ snapshotها فقط توسط KSP تولید می‌شوند.
- Backup codec v11، نسخه‌های v1 تا v11 را decode می‌کند؛ مقدار نامعلوم جعل نمی‌شود.
- ۶۱۳ کلید English و Persian جفت‌اند؛ bottom navigation از Material vector icons استفاده می‌کند.
- آخرین Fast Gate، Workflow lint و Safe topic branch cleanup روی main موفق‌اند؛ هیچ device QA یا Release از این نتیجه استنباط نمی‌شود.

## Open work
- RESCUE-2.2/2.3: هم‌راستاسازی READMEها، راهنمای build، roadmap، تنظیمات و گزارش‌ها.
- RESCUE-3: بررسی محتوای یکتای draft candidate شماره 434 و re-derive کردن موارد ارزشمند روی Room v14 / backup v11.
- RESCUE-4.1/4.2: تعیین تکلیف مستند هر ۶۶ شاخه و تازه‌سازی manifest پاک‌سازی.
- Trade Edit Slice C و گروه‌های باقیماندهٔ PLAN طبق ترتیب همان سند ادامه می‌یابند.

## Needs-User
- تنظیمات مدیریتی GitHub و قواعد ruleset؛ وضعیت زنده و enforcement از دسترسی فعلی قابل‌تأیید نیست.
- QA فیزیکی Galaxy A53: MT5 lifecycle، TalkBack/font scale/RTL، Health Connect، SAF و alarms/Doze/reboot.

## Next
1. ادامهٔ RESCUE-2.2/2.3: تنظیمات مخزن، پروفایل، READMEها و build/roadmap را با مدل direct-main هم‌راستا کن.
