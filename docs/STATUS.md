# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: Room schema v14 · full-app backup codec v11.
CI: Android Debug + Room schema is green on the current main head; Workflow lint and Legacy regression passed after concurrency-policy alignment.
## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v14 / backup v11؛ migration، revision history و backward-restore tests یکپارچه‌اند. |
| TRADE-EDIT B2/C | Partial | B2 persistence یکپارچه است؛ Slice C در کد ادغام‌نشده با selectors نامرئی پس از action tap در Robolectric شکست می‌خورد؛ Dialog content مستقل لازم است. |
| NATIVE-10 / MT5 | Partial | Structured parser/inbox، exact account+ticket، audit و Undo؛ QA چرخه اعلان روی دستگاه باقی است. |
| UI-I18N | Partial | Navigation، Wellness، Life، Today و Trading منابع جفت‌شده دارند؛ سایر صفحه‌ها و اسکن کامل باقی است. |
| O4 | Blocked | Navigation Suite با baseline وابستگی سازگار نیست؛ adaptive shell باید با Material3 موجود ساخته شود. |
| UI-MOTION | Partial | local/system reduced-motion و observer یکپارچه‌اند؛ audit انتقال‌ها و Heavy suite باقی است. |
| UI-A11Y | Partial | semantics مشترک و regressionهای آن انجام شده؛ audit صفحه‌ای و TalkBack فیزیکی باقی است. |
| UI-REFACTOR | Implemented | Wellness، Life و AppNavigation به فایل‌های متمرکز تفکیک شده‌اند. |
| UI-TODAY-TRADING | Partial | dashboard و journal اصلی حاضرند؛ responsive، TalkBack و فونت بزرگ باقی است. |
| UI-SCREENSHOTS | Partial | provenance mockupها مشخص و PNGهای Legacy حذف شده؛ capture Native پس از پذیرش responsive/accessibility. |
| NATIVE-15 / RC | Blocked | به تکمیل کیفیت، Heavy gate، QA مالک و signing نیاز دارد. |
## Verified main baseline
- Runtime با Kotlin/Compose است؛ WebView/HTML/JavaScript جزو Android runtime نیست.
- Bottom navigation از Material vector icons استفاده می‌کند؛ متن‌های مهاجرت‌یافته منبع دوزبانه دارند.
- Trade Edit B2 و Room/backup سازگار یکپارچه‌اند؛ Slice C هنوز روی main نیست.
- screenshotهای Roborazzi شواهد UI خودکارند و QA دستگاه واقعی نیستند.
- Rescue inventory ثبت شده: ۶۶ شاخه غیر از main و ۱۱۶ تگ archive/؛ پس از cleanup خودکار، هیچ refی حذف نشد.
## Open work / blockers
- Rescue Step 2.1: AGENTS و Operating Manual با مدل main-only هم‌تراز شدند؛ بازنویسی راهنمای مشارکت، تنظیمات مخزن و READMEها باقی است.
- Rescue Step 3–4: تعیین تکلیف تغییر باز و ممیزی شاخه‌های موجود؛ کار منحصربه‌فرد باید جداگانه ارزیابی شود.
- M3-M4: metadata دستی و nullable و conservative sizing از Room v14 / backup v11 بازاستخراج شود؛ proposal قدیمی از snapshot gate عبور نکرد.
- UI-I18N، O4، UI-MOTION، UI-A11Y و UI-TODAY-TRADING: پذیرش کامل responsive، semantics و resourceها.
- Trade Edit Slice C: Dialog content مستقل، سپس تست state/host و wiring؛ تمام assertionها در Fast Gate بمانند.
## Needs-User
- Galaxy A53: MT5 notification lifecycle، TalkBack/font scale/RTL، Health Connect، SAF و alarms/Doze/reboot.
- Repository rules/security، milestones، production signing، Play Store و GitHub Release edits.
- حذف دستی refs و Dependabot approvals؛ عامل هیچ refی را دستی حذف نمی‌کند.
## Next
1. تکمیل بازنویسی governance و تمام راهنماهای زنده در Rescue Step 2.
2. تعیین تکلیف کارهای باز و ممیزی دقیق شاخه‌ها؛ عدم انتقال کورکورانه.
3. اجرای M3-M4 از baseline فعلی؛ سپس ادامه گروه‌های UI و MT5 طبق PLAN.
