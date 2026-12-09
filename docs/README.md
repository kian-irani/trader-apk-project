# Documentation hub

این صفحه فهرست مرجع مستندات پروژه است. برای جلوگیری از چندگانگی، هر سند فقط یک مسئولیت دارد. وضعیت زنده و تسک‌ها فقط از STATUS و PLAN خوانده شوند.

## منابع حقیقت

| سند | مسئولیت |
|---|---|
| [وضعیت جاری](STATUS.md) | آخرین وضعیت main، PR، CI، محدودیت‌ها و Needs-User |
| [برنامه اجرایی](PLAN.md) | تسک‌های فعال، معیار پذیرش و اقدام بعدی |
| [مستررودمپ](MASTER_ROADMAP.md) | دامنه محصول، معماری هدف، فازها و معیار خروج |
| [فهرست قابلیت‌ها](FEATURES.md) | موجود، ناقص، برنامه‌ریزی‌شده و خارج از Scope |
| [معماری](ARCHITECTURE.md) | لایه‌ها، ذخیره‌سازی و مرزهای Platform |
| [تصمیم معماری ADR-0001](adr/ADR-0001-native-android-architecture.md) | تصمیم قطعی Native Android |
| [محدوده محصول](PRODUCT_SCOPE.md) | مأموریت و اصول محصول |
| [سیستم طراحی](DESIGN_SYSTEM.md) | توکن‌ها، تایپوگرافی و قواعد UI |
| [فونت‌ها و مجوزها](FONTS.md) | منشأ، attribution و مجوز Vazirmatn/Inter |
| [تصمیم‌ها](DECISIONS.md) | تصمیم‌های طراحی و اجرایی ثبت‌شده |
| [بحث‌ها](DISCUSSIONS.md) | گفت‌وگوها و موضوعات تصمیم‌گیری |
| [راهنمای ساخت Native](BUILDING.md) | Build محلی Android و پیش‌نیازها |
| [ساخت و تست](BUILD_AND_TEST.md) | Toolchain، فرمان‌ها و Gateهای CI |
| [تغییرات](../CHANGELOG.md) | تاریخچه قابلیت‌ها و انتشار |

## راهنماهای کاربر و قابلیت‌ها

- [شروع و ترتیب مطالعه](GETTING_STARTED.md)
- [نصب و سیاست انتشار](INSTALL.md)
- [راهنمای کاربر Native](USER-GUIDE.md)
- [پرسش‌های متداول](FAQ.md)
- [عیب‌یابی](TROUBLESHOOTING.md)
- [ترجمه و RTL](TRANSLATIONS.md)
- [برنامه‌ریز روتین](ROUTINE-PLANNER.md)
- [ثبت اعلان MetaTrader](METATRADER-LOGGING.md)

## طراحی، کیفیت و عملیات

- [ممیزی UX](AUDIT_UX.md)
- [راهنمای برند](BRAND.md)
- [منشأ تصاویر و Screenshotها](SCREENSHOTS.md)
- [تحلیل شکست CI](CI_FAILURE_ANALYSIS.md)
- [ممیزی مستندات و ریپو — 2026-12-08](PROJECT_AUDIT_2026-12-08.md)
- [ساختار ریپو](STRUCTURE.md)
- [نقشهٔ فایل‌ها و branch snapshot](REPO_MAP.md)
- [Roadmap تاریخی](ROADMAP.md)
- [ممیزی شاخه‌های تاریخی](BRANCH_AUDIT_2026-12-06.md)
- [ممیزی کیفیت تاریخی](QUALITY_AUDIT_2026-12-06.md)
- [دستورالعمل جامع Agent](governance/MASTER_PROJECT_INSTRUCTIONS.md)
- [عملیات Agent](AGENT_OPERATIONS.md)
- [راهنمای مشارکت](CONTRIBUTING.md)
- [تنظیمات ریپو](REPO-SETTINGS.md)
- [متادیتای پروفایل مخزن](REPOSITORY_PROFILE.md)
- [افزونه پیشنهادی برای Profile README](PROFILE-README-SNIPPET.md)

## انتشار و جامعه

- [اطلاعیه APKهای قدیمی](releases/LEGACY_APK.md)
- [قالب Native Debug Preview](releases/native-preview-template.md)
- [یادداشت Phase 26 — CI/CD preview تاریخی](releases/phase-26.md)
- [یادداشت Phase 7 — preview تاریخی](releases/phase-7.md)
- [یادداشت Phase 7 Legacy preview](releases/phase-7-legacy-preview.md)
- [متن‌های فروشگاه](STORE-LISTING.md)
- [حمایت اختیاری](community/DONATE.md)

## اسناد آرشیوی و سیاست عدم‌تکرار

- [Web/PWA archive](WEB_PWA.md) صرفاً برای ثبت تاریخچه است؛ WebView/PWA مسیر توسعه Android نیست.
- [گزارش همگام‌سازی و snapshotهای Git](SYNC_REPORT.md) سوابق تاریخ‌دار است، نه مرجع وضعیت زنده.
- `PROJECT_STATUS.md` فقط compatibility pointer قدیمی به STATUS است و عمداً فهرست جداگانه ندارد.
- `issues-drafts.md` پیشنهادهای تأییدنشده‌اند و عمداً مانند Issue باز یا کار مصوب نمایش داده نمی‌شوند.

## قاعده استفاده

- وضعیت روز فقط از STATUS خوانده شود.
- تسک‌ها فقط در PLAN مدیریت شوند.
- Roadmap دامنه و ترتیب فازها را تعریف می‌کند و جایگزین وضعیت اجرایی نیست.
- گزارش‌های تاریخی صرفاً سابقه‌اند و بر main/Actions جاری اولویت ندارند.
- WebView/PWA هیچ مسیر توسعه محصول ندارند؛ اسناد آن‌ها فقط برای تاریخچه/ممیزی باقی می‌مانند.
