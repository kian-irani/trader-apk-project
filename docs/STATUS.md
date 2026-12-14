# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: VERSION 1.0-dev · Room schema v14 · full-app backup codec v11.
Room artifact: source is v14; committed snapshots currently end at v13; Fast Gate generates and validates v14 on the runner.
CI: Android Debug + Room schema, Workflow lint and Safe topic branch cleanup are green on current main; legacy archive workflow is dispatch-only and read-only.
## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v14 / backup v11؛ migration، revision history و backward-restore tests در main هستند. |
| TRADE-EDIT B2/C | Partial | B2 persistence یکپارچه است؛ Slice C فقط در candidate ادغام‌نشده باقی مانده و خطای آن شکست main نیست؛ تست مستقل Dialog/Host و wiring لازم است. |
| NATIVE-10 / MT5 | Partial | Parser، inbox ساختاریافته، تطبیق دقیق account+ticket، audit و Undo؛ چرخه اعلان واقعی روی دستگاه نیازمند QA است. |
| UI-I18N | Partial | Navigation، Wellness، Life، Today و Trading منابع جفت‌شده دارند؛ مهاجرت سایر صفحه‌ها و اسکن کامل باز است. |
| O4 | Blocked | Navigation Suite با dependency baseline فعلی سازگار نیست؛ adaptive shell باید با Material3 موجود ساخته شود. |
| UI-MOTION | Partial | local/system reduced-motion و observer موجودند؛ audit انتقال‌ها و Heavy suite باقی است. |
| UI-A11Y | Partial | semantics مشترک و regressionها موجودند؛ audit صفحه‌ای و TalkBack فیزیکی باقی است. |
| UI-REFACTOR | Implemented | Wellness، Life و AppNavigation به فایل‌های متمرکز تفکیک شده‌اند. |
| UI-TODAY-TRADING | Partial | داشبورد و ژورنال اصلی حاضرند؛ responsive، TalkBack و فونت بزرگ باقی است. |
| UI-SCREENSHOTS | Partial | mockupها و provenance مستندند؛ capture Native پس از پذیرش responsive/accessibility باز است. |
| NATIVE-15 / RC | Blocked | پذیرش کیفیت، Heavy gate، QA مالک و signing لازم است. |
## Verified baseline
- Runtime بومی Kotlin/Compose و ذخیره‌سازی محلی Room/DataStore است؛ WebView در Android runtime نیست.
- ۶۱۳ کلید English و Persian جفت و یکسان‌اند؛ bottom navigation از Material vector icons استفاده می‌کند.
- Backup codec v11 decoder نسخه‌های v1 تا v11 را می‌پذیرد؛ مقادیر ناشناخته جعل نمی‌شوند.
- Fast Gate روی main سبز است؛ snapshot v14 در runner تولید و validate می‌شود، اما هنوز در tree ثبت‌شده نیست. Workflow lint، retry tests و cleanup policy نیز روی main سبز هستند. هیچ archive tag تازه‌ای در این task ایجاد نشد.
- آخرین cleanup خودکار: صفر ref حذف شد و ۶۷ ref حفظ شد؛ ممیزی جاری در docs/reports/DOCS-AUDIT.md است.
## Open work
- RESCUE-2.2/2.3: راهنماهای مشارکت، docs hub، تنظیمات، READMEها و Roadmap هنوز کامل هم‌راستا نشده‌اند.
- RESCUE-3: تنها candidate باز باید بسته شود؛ M3-M4 بعداً از Room v14 / backup v11 بازاستخراج می‌شود.
- RESCUE-4.1/4.2: ۶۶ شاخه واگرا هستند؛ تعیین تکلیف owner و اصلاح manifest باقی است.
- UI-I18N، O4، UI-MOTION، UI-A11Y و UI-TODAY-TRADING: معیارهای کامل UX، responsive و accessibility بازند.
- Trade Edit Slice C: فقط در کار ادغام‌نشده است؛ Dialog مستقل، تست Host/state و اتصال نهایی لازم است.
## Needs-User
- Galaxy A53: MT5 lifecycle، TalkBack/font scale/RTL، Health Connect، SAF و alarms/Doze/reboot.
- Repository rules/security/metadata، milestones، signing، Play Store و GitHub Release edits.
- حذف دستی refها و Dependabot approval.
## Next
1. بازنویسی docs/REPO-SETTINGS.md و docs/REPOSITORY_PROFILE.md بر اساس main-only، بدون الزام PR و با علامت‌گذاری تنظیمات مدیریتی به‌عنوان owner-only/unverified.
