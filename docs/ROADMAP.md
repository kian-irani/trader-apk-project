# نقشه راه محصول

این سند نسخه‌ها و ترتیب تحویل محصول Native Android را خلاصه می‌کند. دامنه و معیارهای خروج در [MASTER_ROADMAP.md](MASTER_ROADMAP.md)، وظایف اجرایی در [PLAN.md](PLAN.md) و وضعیت قابل اثبات در [STATUS.md](STATUS.md) نگهداری می‌شوند.

## نقشه نسخه‌ها

| نسخه | تمرکز | خروجی مورد انتظار |
|---|---|---|
| v0.1 | Life Planner Foundation | داشبورد، برنامه روزانه/هفتگی، خواب/بیداری و یادآورها |
| v0.2 | Habit & Health | عادت‌ها، ورزش، آب، تغذیه، مطالعه و تمرکز |
| v0.3 | Personal Management | وظایف، رویدادها، تقویم و امور مالی شخصی |
| v0.4 | Trading Planner | سشن‌ها، چک‌لیست، ژورنال دستی و پایه مدیریت ریسک |
| v0.5 | MT5 Journal | دریافت اختیاری اعلان، صف بازبینی و واردسازی صریح معامله با تأیید کاربر |
| v0.6 | Analytics | گزارش زندگی، رفتار و عملکرد معاملاتی |
| v0.7 | Smart Assistant | پیشنهاد برنامه و خودکارسازی کنترل‌شده |
| v0.8 | Stability & Security | Backup/Restore، امنیت، دسترس‌پذیری و QA |
| v0.9 | Release Candidate | تست نهایی، مستندات و آماده‌سازی انتشار Native |
| v1.0 | Public Release | محصول پایدار، مستند و قابل انتشار |

این جدول هدف نسخه‌ها را نشان می‌دهد؛ ادغام کد یا CI سبز به‌تنهایی به معنی تکمیل نسخه یا انتشار APK نیست.

## وضعیت واقعی در ۹ دسامبر ۲۰۲۶ — main `0059ce155225de7efba2990a7e398fd876798cc4`

- PR #246 ادغام شد؛ regression test تضمین می‌کند ورودی‌های فعال Life، Wellness و Personal در Today وقتی Planner خاموش است، نمایش داده شوند و callback درست اجرا شود.
- PR #248 Registry را اصلاح کرد تا Sleep/Habits/Fitness/Study/Personal مستقل از Planner باشند؛ dependencyهای واقعی Journal→Trading و Reports→Planner+Trading حفظ شدند.
- Exact-head Android CI، CodeQL Java/Kotlin و JavaScript/TypeScript، Dependency Review، Documentation Link Check و Artwork برای PR #248 PASS شدند.
- Post-merge CI `48300532780` و CodeQL `48300532697` هنگام snapshot در حال اجرا بودند؛ safe cleanup `48300532638` موفق شد اما با ۰ حذف / ۷۴ حفظ، چون snapshot شاخه‌ها هنوز از قبل از merge بود.
- Safe cleanup قبلی پس از #247: ۱۶ شاخه حذف و ۷۳ حفظ؛ snapshot جدید refها و tip SHAهای دقیق را برای پاک‌سازی شاخه‌های ادغام‌شده #247/#248 ثبت می‌کند.
- PHASE A پایه Native تکمیل؛ PHASE B/C یکپارچه و dependency registry اصلاح‌شده با پذیرش فیزیکی باز؛ PHASE D/G هسته ژورنال/گزارش با صحت محاسبات و UX باز؛ PHASE E/F پیاده‌سازی و تست خودکار با Device QA باز؛ PHASE H جزئی؛ PHASE I Runtime مرزبندی شده ولی audit نهایی باز؛ PHASE J تا عبور از Gateها مسدود است.
- MT5 automated close regressions: PR #237 ambiguity/safe selection، PR #242 breakeven/out-of-order و PR #244 explicit hedged selection.
- Health Connect و Backup/Restore پیاده‌سازی و تست خودکار دارند؛ اعتبارسنجی provider واقعی، permissions، interruptions و restore باید روی دستگاه انجام شود.
- Preview فعلی `v0.7.0-preview.2` فقط Wellness-only و unsigned Debug است؛ انتشار RC یا نسخه کامل ادعا نمی‌شود.
- وضعیت جزئی و Gateهای دقیق هر فاز در [STATUS.md](STATUS.md) و [MASTER_ROADMAP.md](MASTER_ROADMAP.md) است؛ CI به‌تنهایی به معنی تکمیل فاز نیست.
## اصول تحویل

1. مقصد محصول Native Android با Kotlin و Jetpack Compose است؛ قابلیت جدید روی WebView/PWA ساخته نمی‌شود.
2. داده‌ها Local-first و Offline-first می‌مانند؛ حساب آنلاین، Cloud Sync، رهگیری و ارسال داده به سرویس ثالث در MVP وجود ندارد.
3. دسترسی Notification Access اندروید و رضایت داخل برنامه دو شرط مستقل برای دریافت اعلان MT5 هستند؛ ثبت معامله نیازمند اقدام صریح کاربر است.
4. هیچ سفارش یا پوزیشن MT5 باز، بسته یا ویرایش نمی‌شود.
5. هر تغییر Schema به Migration، snapshot تولیدشده و تست حفظ داده نیاز دارد.
6. Build یا تست فقط وقتی PASS است که روی همان SHA اجرا و نتیجه آن تأیید شده باشد؛ اجرای در صف یا متعلق به SHA قدیمی موفق محسوب نمی‌شود.
7. انتشار Preview فقط از main تأییدشده و با برچسب Debug/Test انجام می‌شود؛ امضای تولیدی مسیر جداگانه دارد.

## دروازه‌های کیفیت

- **طراحی:** Compose، RTL، دسترس‌پذیری، حالت‌های خالی/خطا و مقیاس فونت.
- **داده:** اعتبارسنجی ورودی، سازگاری Schema، Backup/Restore و بازیابی خطا.
- **MT5:** رضایت قابل لغو، فیلتر منبع، idempotency، صف بازبینی و تست چرخه عمر Listener.
- **Android:** Alarm، Notification، Restart، محدودیت باتری و مجوزها روی دستگاه.
- **انتشار:** تست کامل روی SHA نهایی، SHA-256، Artifact و یادداشت تغییرات.
- **مستندات:** پس از هر فاز، PLAN، STATUS، FEATURES، MASTER_ROADMAP و اسناد متأثر همگام شوند.

## منابع اجرایی

- [وضعیت فعلی](STATUS.md)
- [برنامه اجرایی و چک‌لیست تسک‌ها](PLAN.md)
- [مستر رودمپ و معیارهای پذیرش](MASTER_ROADMAP.md)
- [فهرست قابلیت‌ها](FEATURES.md)
- [راهنمای معماری](ARCHITECTURE.md)
- [Build و تست](BUILD_AND_TEST.md)
