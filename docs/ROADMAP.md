# نقشه راه محصول

این سند نسخه‌ها و ترتیب تحویل محصول Native Android را خلاصه می‌کند. دامنه و معیارهای خروج در [MASTER_ROADMAP.md](MASTER_ROADMAP.md)، وظایف اجرایی در [PLAN.md](PLAN.md) و وضعیت قابل اثبات در [STATUS.md](STATUS.md) نگهداری می‌شوند.

## وضعیت آخرین ادغام — 2026-12-09

- آخرین main SHA: `2715d91f0e31c2e4d009d5e61cae7f62fa3c246d` (پس از ادغام PR #289).
- PR #285 ادغام شد: تست Compose فیلتر ۷ روز و «همه تاریخچه»؛ بدون تغییر محاسبات production.
- PR #287 و #288 ادغام شدند: handoff و اسناد وضعیت با ۹ بررسی exact-head موفق.
- PR #289 ادغام شد: پاک‌سازی payload و گذرواژه‌های موقت Backup UI؛ Android CI، lint، Room schema، CodeQL و سایر بررسی‌های exact-head موفق.
- CI پس از merge روی main باید قبل از انتشار Preview نیز سبز تأیید شود.
- UI consolidation: #273 و #275 تا #280 ادغام شده‌اند؛ #277 هدر Trading/Reports، #278 Life، #279 Planner و #280 Today را پوشش می‌دهند.
- آخرین بررسی Pull Requestهای باز، فهرست خالی برگرداند. این مورد باید پیش از هر merge/cleanup بعدی دوباره بررسی شود.
- CI سبز یا ادغام کد به‌تنهایی به معنی انتشار نیست. پذیرش واقعی دستگاه، مجوزها، MT5، Health Connect، Backup/Restore، accessibility و Doze همچنان مانع RC کامل‌اند.

## برنامه تکمیلی مصوب — 2026-12-10

این محدوده قبل از Release Candidate اولویت دارد و به‌صورت مرحله‌ای اجرا می‌شود:

| مرحله | شناسه‌های اجرایی | خروجی و وابستگی |
|---|---|---|
| P0 Legacy audit | SCOPE-02.1–02.7 | استخراج ZIP، تحلیل کامل فایل‌ها، ماتریس LEG، fixture ناشناس و baseline regression |
| P1 MT5 | MT5-01.1–MT5-05.5 | Parser، event model، ticket/account/server matching، SL/TP lifecycle، review و تست |
| P2 Planner | PLAN-01.1–PLAN-05.3 | تنظیمات، قالب‌ها، generator، conflict preview، safe regeneration و reminders |
| P3 Setup | ONB-01.1–ONB-03.2، SET-01.1–SET-03.2 | Welcome، onboarding قابل Resume/Skip، preview و Settings typed |
| P4 UX/QA | UX-15.1–UX-16.1، QA-15.1–QA-17.2 | تکمیل همه stateها، accessibility، exact-head CI و Galaxy A53 |

ریزتسک، مالکیت، ترتیب PR و Definition of Done در [PLAN.md بخش 4A](PLAN.md) است. تحلیل قابلیت‌های نسخه قدیمی و ماتریس انتقال در [LEGACY-WEBVIEW-ANALYSIS.md](LEGACY-WEBVIEW-ANALYSIS.md) قرار دارد. ZIP مستقیم هنوز نیازمند استخراج است و تا آن زمان ممیزی Java/JS آن باز می‌ماند.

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

## Historical snapshot — وضعیت قدیمی پیش از PRهای #273 تا #287 (superseded)

- PR #246 ورودی‌های فعال Life، Wellness و Personal در Today را هنگام خاموش‌بودن Planner تست می‌کند.
- PR #248 Registry را اصلاح کرد تا Sleep/Habits/Fitness/Study/Personal مستقل از Planner باشند؛ dependencyهای Journal→Trading و Reports→Planner+Trading حفظ شدند.
- PR #249 وضعیت فازها و inventory دقیق SHA شاخه‌ها را همگام کرد و با تمام بررسی‌های exact-head سبز ادغام شد.
- Post-merge Android CI `48301797829`، CodeQL `48301797881`، Documentation Link Check `48301798080` و Safe topic branch cleanup `48301797768` روی main همگی PASS هستند.
- Safe cleanup پس از PR #249 دقیقاً دو شاخهٔ ادغام‌شدهٔ #247 و #248 را حذف کرد و ۷۳ شاخه را حفظ کرد؛ unique/diverged/policy work محفوظ ماند.
- PHASE A پایه Native تکمیل؛ PHASE B/C یکپارچه و dependency registry اصلاح‌شده با پذیرش فیزیکی باز؛ PHASE D/G هسته ژورنال/گزارش با صحت محاسبات و UX باز؛ PHASE E/F پیاده‌سازی و تست خودکار با Device QA باز؛ PHASE H جزئی؛ PHASE I Runtime مرزبندی شده ولی audit نهایی باز؛ PHASE J تا عبور از Gateها مسدود است.
- MT5 automated close regressions: PR #237 ambiguity/safe selection، PR #242 breakeven/out-of-order و PR #244 explicit hedged selection.
- Health Connect و Backup/Restore پیاده‌سازی و تست خودکار دارند؛ اعتبارسنجی provider واقعی، permissions، interruptions و restore باید روی دستگاه انجام شود.
- Preview فعلی `v0.7.0-preview.2` فقط Wellness-only و unsigned Debug است؛ انتشار RC یا نسخه کامل ادعا نمی‌شود.
- UI integrations merged on 2026-12-09: #273, #275, #276, #277, #278, #279, #280. PR #280 merge SHA: `a92c5b72eab2e1ce7ba26779d53b84d7d23de65f`. Post-merge CI and CodeQL were still running at the latest checkpoint; cancelled runs are not PASS.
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

- PR #282 documentation handoff merged at `e52015b1f5ebb4f705443d5a19736750873ab074`.
- PR #285 merged at `905f8d82515d60044a2c76f58075f6b25686a152` after all nine exact-head checks passed; it adds Compose coverage for the 7-day and All-history filters without changing production calculations.
