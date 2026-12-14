# Documentation hub

این صفحه فهرست مرجع مستندات پروژه است. برای جلوگیری از چندگانگی، هر سند فقط یک مسئولیت دارد.

## منابع حقیقت

| سند | مسئولیت |
|---|---|
| [وضعیت جاری](STATUS.md) | وضعیت main، CI، محدودیت‌ها و Needs-User |
| [برنامه اجرایی](PLAN.md) | تسک‌های فعال، معیار پذیرش و اقدام بعدی |
| [مستررودمپ](MASTER_ROADMAP.md) | دامنه محصول، معماری هدف، فازها و معیار خروج |
| [فهرست قابلیت‌ها](FEATURES.md) | موجود، ناقص، برنامه‌ریزی‌شده و خارج از Scope |
| [تحلیل WebView قدیمی](LEGACY-WEBVIEW-ANALYSIS.md) | ماتریس رفتار Legacy به Native و موارد خارج از Scope |
| [ADR قابلیت‌های متصل پس از انتشار](ADR-CONNECTED-FEATURES-AFTER-RELEASE.md) | پیشنهاد دو flavor؛ Proposed و بدون مجوز اجرا تا Gate و تأیید مالک |
| [معماری](ARCHITECTURE.md) | لایه‌ها، ذخیره‌سازی و مرزهای Platform |
| [محدوده محصول](PRODUCT_SCOPE.md) | مأموریت و اصول محصول |
| [سیستم طراحی](DESIGN_SYSTEM.md) | توکن‌ها، تایپوگرافی و قواعد UI |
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

- [راهنمای برند](BRAND.md)
- [منشأ تصاویر و Screenshotها](SCREENSHOTS.md)
- [ساختار ریپو](STRUCTURE.md)
- [راهنمای عملیاتی Agent — Revision 4، مرجع یگانه](governance/OPERATING_MANUAL.md)
- [اسناد عملیاتی قدیمی (آرشیو تاریخی)](archive/README.md) — مرجع اجرایی نیستند.
- [دستورالعمل Agent](../AGENTS.md)
- [راهنمای مشارکت](CONTRIBUTING.md)
- [تنظیمات ریپو](REPO-SETTINGS.md)
- [متادیتای پروفایل مخزن](REPOSITORY_PROFILE.md)

## گزارش‌ها و سوابق

- [گزارش وضعیت مخزن ۲۰۲۶-۱۲-۱۵](reports/REPO-STATE-2026-12-15.md) — شواهد شاخه‌ها، PRها، CI، تگ‌ها، Dependabot، Room و workflowها پس از پاک‌سازی.

- [گزارش پیشرفت taskها](reports/PROGRESS.md) — نتیجهٔ CI و SHA دقیق هر task.
- [ممیزی جاری مخزن](reports/DOCS-AUDIT.md) — شواهد baseline، گردش‌کارها، درخواست‌های باز و موجودی شاخه‌ها.
- [گزارش تصمیم شاخه‌ها](reports/BRANCH-REVIEW.md) — طبقه‌بندی C0–C4، تصمیم هر شاخه و شواهد مقایسه با main.
- [الگوی گزارش فاز](reports/phases/_TEMPLATE.md) — قالب استاندارد ثبت معیار پذیرش، commitها، تست و CI، blockerها و اقدام بعدی.
- [موجودی rescue اولیه](archive/RESCUE-INVENTORY.md) — snapshot تاریخی ممیزی اولیهٔ مخزن؛ مرجع زنده نیست.
- [فهرست آرشیو گزارش‌ها](archive/README.md) — ممیزی‌ها و snapshotهای تاریخی؛ مرجع وضعیت جاری نیستند.

## انتشار و جامعه

- [اطلاعیه APKهای قدیمی](releases/LEGACY_APK.md)
- [متن‌های فروشگاه](STORE-LISTING.md)
- [حمایت اختیاری](community/DONATE.md)

## قاعده استفاده

- وضعیت روز فقط از STATUS خوانده شود.
- تسک‌ها فقط در PLAN مدیریت شوند؛ گروه‌های تکمیل‌شده در PLAN باقی می‌مانند.
- Roadmap دامنه و ترتیب فازها را تعریف می‌کند و جایگزین وضعیت اجرایی نیست.
- SHAهای task در `reports/PROGRESS.md` و SHAهای commitهای هر فاز در گزارش همان فاز ثبت می‌شوند؛ living docs وضعیت را بدون SHA نگه می‌دارند.
- گزارش‌های تاریخی صرفاً سابقه‌اند و بر main/Actions جاری اولویت ندارند.
- WebView/PWA هیچ مسیر توسعه محصول ندارند؛ اسناد آن‌ها فقط در صورت نیاز تاریخی باقی می‌مانند.
- تحلیل مستقیم ZIP قدیمی، grammar اعلان MT5، رفتار صف و gapهای Native فقط در [LEGACY-WEBVIEW-ANALYSIS.md](LEGACY-WEBVIEW-ANALYSIS.md) ثبت می‌شوند؛ WebView/JS به Runtime بازنمی‌گردند.
