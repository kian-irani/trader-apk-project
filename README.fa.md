<div dir="rtl">

<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/banner.svg">
  <source media="(prefers-color-scheme: light)" srcset="assets/banner-light.svg">
  <img src="assets/banner.svg" alt="دستیار زندگی و ترید؛ برنامه‌ریزی روزانه و ثبت منظم معاملات" width="100%">
</picture>

<p align="center"><img src="assets/logo-mark.svg" alt="نشان برنامه دستیار زندگی و ترید" width="76"></p>

[![CI](https://img.shields.io/github/actions/workflow/status/kian-irani/trader-apk-project/ci.yml?branch=main&style=for-the-badge&label=CI)](https://github.com/kian-irani/trader-apk-project/actions/workflows/ci.yml)
[![مجوز](https://img.shields.io/badge/license-MIT-58A6FF?style=for-the-badge)](LICENSE)
[![حداقل اندروید](https://img.shields.io/badge/Android-min%2026-3FB950?style=for-the-badge)](docs/INSTALL.md)
[![ستاره‌ها](https://img.shields.io/github/stars/kian-irani/trader-apk-project?style=for-the-badge)](https://github.com/kian-irani/trader-apk-project/stargazers)
[![Issues](https://img.shields.io/github/issues/kian-irani/trader-apk-project?style=for-the-badge)](https://github.com/kian-irani/trader-apk-project/issues)
[![آخرین Commit](https://img.shields.io/github/last-commit/kian-irani/trader-apk-project/main?style=for-the-badge)](https://github.com/kian-irani/trader-apk-project/commits/main)
![پیش‌نمایش Native](https://img.shields.io/badge/Native%20Preview-Wellness%20only-2EA043?style=for-the-badge)
[![CodeQL](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml)

**[English](README.md) · [فارسی](README.fa.md)**

[⬇️ دانلود و نسخه‌ها](https://github.com/kian-irani/trader-apk-project/releases) · [🌐 صفحه معرفی](https://kian-irani.github.io/trader-apk-project/) · [📚 مستندات](docs/README.md) · [🗺️ نقشه راه](docs/MASTER_ROADMAP.md) · [📢 کانال تلگرام](https://t.me/kian_irani_cdn_f) · [💝 دونیت · TRON/TRC20](docs/community/DONATE.md)

</div>

---

# Life & Trading Assistant — دستیار زندگی و ترید

**یک فضای بومی اندروید برای نظم زندگی روزانه و معاملات منضبط.**

## این پروژه چیست؟

یک اپلیکیشن بومی اندروید با اولویت زبان فارسی که برنامه‌ریز روزانه، روتین‌ها، سوابق سلامت و ژورنال دستی معاملات را در یک محیط محلی کنار هم قرار می‌دهد.

## چرا ساخته شده است؟

انضباط معاملاتی فقط به زمان حضور پای چارت وابسته نیست؛ خواب، آمادگی، تمرکز، ورزش، مسئولیت‌های روزانه و بازبینی معاملات نیز اهمیت دارند. این برنامه کمک می‌کند این روندها در کنار ثبت دستی معاملات قابل مشاهده و پیگیری باشند؛ بدون اینکه بروکر یا سامانه معامله خودکار باشد.


<p align="center"><b>برنامه‌ریزی ← یادآوری ← اقدام ← ثبت ← بازبینی ← بهبود</b></p>

> **وضعیت فعلی تحویل**

برای آخرین وضعیت تأییدشده مخزن، مراحل توسعه و شواهد CI به [docs/STATUS.md](docs/STATUS.md) مراجعه کنید؛ تاریخچهٔ نتیجهٔ CI هر تسک در [docs/reports/PROGRESS.md](docs/reports/PROGRESS.md) و ممیزی حقیقت سورس و شاخه‌ها در [docs/reports/DOCS-AUDIT.md](docs/reports/DOCS-AUDIT.md) ثبت می‌شود. جدول خلاصه مراحل زیر همراه با همان مرجع به‌روز می‌شود.  
> اپلیکیشن Android فقط Native و مبتنی بر Kotlin/Jetpack Compose است. Room schema v15 و snapshotهای پیوستهٔ ۱ تا ۱۵ در main ثبت شده‌اند؛ سورس backup codec نسخهٔ ۱۲ پروفایل‌های حساب/ابزار و reference معامله را serialize می‌کند و decode نسخه‌های v1 تا v11 را حفظ می‌کند؛ Fast Gate این تغییر روی SHA دقیق را با موفقیت تأیید کرده؛ repository validation، فرم دوزبانهٔ مدیریت محلی پروفایل‌ها و انتخاب پروفایل‌های فعال/تأییدشده در trade editor همراه با پیش‌نمایش advisory و fail-closed ادغام شده‌اند؛ فقط گزارش چندحسابی باز است. ژورنال دستی، گزارش‌ها، backup/restore، Planner و واردسازی اعلان MT5 به‌صورت محلی در مخزن ادغام شده‌اند. فقط رویداد DEAL خروج کامل که با حساب دقیق و ticket منبع‌دار به‌صورت یکتا تطبیق کند خودکار ثبت می‌شود؛ هر ثبت خودکار audit قابل مشاهده و Undo محافظت‌شده دارد. رویداد مبهم یا پشتیبانی‌نشده در صف Review می‌ماند و متن خام اعلان ذخیره نمی‌شود. QA واقعی روی دستگاه، دسترس‌پذیری و پذیرش کامل UI همچنان بازند. نسخه Debug unsigned به معنی محصول کامل یا انتشار تولیدی نیست.
> ممیزی مخزن: همهٔ ۶۶ شاخهٔ غیر اصلی با شواهد C0–C4 بررسی شده‌اند؛ شش نامزد PLAN برای بازاستخراج مستقیم روی main حفظ شده‌اند. هیچ شاخهٔ حذف‌شده‌ای دوباره ساخته نمی‌شود و هیچ تگ archiveای حذف نمی‌شود.

## امکانات پیاده‌سازی‌شده در نسخه Native

| بخش | قابلیت‌های ادغام‌شده |
|---|---|
| زیرساخت | اپلیکیشن Kotlin و Jetpack Compose، ناوبری بومی و لایه ذخیره‌سازی محلی |
| راه‌اندازی و تنظیمات | راه‌اندازی اولیه، تنظیمات پایدار، منطقه زمانی، زبان، واحدها، پوسته، ماژول‌ها و توضیح مجوزها |
| خانه و برنامه‌ریزی | داشبورد امروز، برنامه‌ریز، ناوبری تقویم، کارهای تکرارشونده و چک‌لیست روزانه |
| خواب و عادت | دریافت اختیاری و فقط‌خواندنی خواب از Health Connect، پیگیری عادت‌ها و یادآورهای محلی وابسته به منطقه زمانی |
| سلامت و تمرکز | برنامه و جلسات ورزش و ست‌ها، ثبت آب، تغذیه اختیاری و جلسات مطالعه/تمرکز |
| مدیریت شخصی | وظایف، رویدادها، تقویم و ثبت امور مالی شخصی |
| پشتیبان‌گیری و بازیابی | پشتیبان کامل رمزگذاری‌شده Room/DataStore، SAF، پیش‌نمایش Restore و بازیابی امن پس از Crash؛ QA گوشی باقی است |
| ترید — NATIVE-09/10 | ژورنال دستی، مدیریت پیش‌نویس/تأیید پروفایل حساب و نماد، انتخاب پروفایل فعال در معامله و پیش‌نمایش advisory حجم بدون پرکردن خودکار فیلد حجم، گزارش چندحسابی جدا بر پایه شناسه پروفایل و ارز، چک‌لیست و معیارهای R و صف اعلان MT5؛ فقط DEAL خروج کامل با حساب و ticket منبع‌دارِ دقیق و تطبیق یکتا خودکار ثبت می‌شود و audit/Undo دارد؛ رویداد مبهم در Review می‌ماند |

این جدول وضعیت قابلیت‌های Native ادغام‌شده را نشان می‌دهد، نه تکمیل تمام اهداف محصول. فهرست دقیق‌تر در [FEATURES.md](docs/FEATURES.md) قرار دارد.

### تصاویر معرفی قابلیت‌ها

<picture><img src="assets/feature-planner.svg" alt="تصویر برنامه‌ریز روزانه، وظایف و یادآورها" width="49%"></picture>
<picture><img src="assets/feature-journal.svg" alt="تصویر ژورنال دستی معاملات با معیارهای نمونه R" width="49%"></picture>
<picture><img src="assets/feature-wellness.svg" alt="تصویر ورزش، آب و جلسات تمرکز" width="49%"></picture>
<picture><img src="assets/feature-privacy.svg" alt="تصویر حریم خصوصی و ذخیره‌سازی محلی" width="49%"></picture>

### پیش‌نمایش رابط Native

این تصاویر، پیش‌نمایش‌های برداری بر اساس متن‌ها و جریان‌های فعلی Compose هستند و از اجرای واقعی برنامه یا گوشی ثبت نشده‌اند.

![کلاژ سه نمای نمونه رابط](assets/showcase-collage.svg)

طرح مفهومی چیدمان دسکتاپ: [desktop-preview.svg](docs/screenshots/desktop-preview.svg) — این تصویر به معنی وجود نسخه دسکتاپ نیست.

| داشبورد امروز | ژورنال معاملاتی | تنظیمات |
|---|---|---|
| ![پیش‌نمایش رابط داشبورد](docs/screenshots/dashboard-preview.svg) | ![پیش‌نمایش رابط ژورنال](docs/screenshots/trading-preview.svg) | ![پیش‌نمایش رابط تنظیمات](docs/screenshots/settings-preview.svg) |

## ادامه مسیر توسعه

| تسک | محدوده | وضعیت |
|---|---|---|
| UX-00…UX-07 | سیستم طراحی، ماژول‌ها/تنظیمات، راه‌اندازی، داشبورد، ترید، برنامه‌ریز و دسترس‌پذیری | ناقص؛ معیارهای پذیرش باز هستند |
| NATIVE-10 | دریافت اعلان MT5، تطبیق دقیق و ثبت خودکار ممیزی‌پذیر | ناقص؛ ذخیره ساختاریافته رویداد، تطبیق یکتای account + ticket برای DEAL خروج کامل، audit قبل/بعد و Undo محافظت‌شده ادغام شده‌اند؛ چرخه کامل سایر رویدادها و QA گوشی باز است |
| NATIVE-10.9 | صلاحیت انتخاب معامله برای ثبت خروج | پیاده‌سازی شده؛ انتخاب معامله با policy دامنه و تست رگرسیون کنترل می‌شود |

| NATIVE-11 | پشتیبان‌گیری رمزگذاری‌شده Room/DataStore و بازیابی | پیاده‌سازی و تست خودکار انجام شده؛ QA گوشی باز |
| NATIVE-12 | گزارش زندگی، ترید، سلامت و مالی | ادغام شده؛ بررسی نهایی محاسبات و UX باز |
| NATIVE-13 | امنیت، دسترس‌پذیری و کارایی | ناقص؛ ممیزی کامل و تست دستگاه باز |
| NATIVE-13.1 | رگرسیون دسترس‌پذیری اجزای مشترک | تست‌های semantics و فونت بزرگ وجود دارند؛ QA گوشی باز است |

| NATIVE-14 | برابری Native و بازنشست‌سازی Legacy | ناقص — سورس، آینه asset و ۱۰ تست Legacy خارج APK آرشیو شده‌اند؛ تست فیزیکی گوشی باقی است |
| NATIVE-15 | نسخه آزمایشی نهایی Native | تا عبور از تمام Gateها مسدود است |
| TRADE-EDIT | ویرایش معامله بسته‌شده، تاریخچه append-only و R شناور دستی | Slice A/B1 و persistence تراکنشی B2 برای Repository، revision history و manual mark ادغام شده‌اند؛ محتوای Compose، host-state/callbackها و اتصال closed-edit/manual-mark به TradingScreen نیز تکمیل شده‌اند؛ Fast Gate سبز است؛ بررسی Dialog-window فقط Heavy و QA گوشی باز است |
| M3-M4 | فراداده حساب/نماد و محاسبه آفلاین حجم پوزیشن | تکمیل؛ domain validator/sizer، Room v15، backup codec v12، repository، رابط دوزبانهٔ profile، پیش‌نمایش fail-closed و گزارش چندحسابی جدا بر پایه شناسه profile/ارز از Fast Gate دقیق عبور کرده‌اند |

**مرز ایمنی معاملات:** پیش‌نمایش پیشنهادی حجم فقط پس از تکمیل و تأیید صریح پروفایل حساب و نماد، تطبیق دقیق نماد/ارز و ورود قیمت معتبر و حد ضرر در دسترس است. پیش‌نمایش هرگز فیلد حجم دستی معامله را پر یا تغییر نمی‌دهد. موجودی بروکر، مقدار قرارداد، قیمت، تبدیل ارز یا حجم لات حدس زده نمی‌شود. MT5 فقط‌خواندنی است؛ برنامه نباید رمز بروکر بگیرد یا سفارشی ثبت، ویرایش یا ببندد.

## اصول طراحی و حریم خصوصی

- **Native Android:** رابط و منطق اصلی با Kotlin، Jetpack Compose و APIهای بومی اندروید ساخته می‌شوند. WebView، HTML و JavaScript خارج از نقشه راه اپلیکیشن‌اند و قابلیت جدیدی در آن‌ها ساخته نمی‌شود.
- **Local-first و Offline-first:** اطلاعات شخصی و معاملاتی روی دستگاه نگهداری می‌شوند. Backend، حساب آنلاین و Cloud Sync جزو MVP فعلی نیستند.
- **فارسی و RTL درجه‌یک:** زبان فارسی و چیدمان راست‌چین اولویت دارند؛ قیمت‌ها، نمادها و مقادیر فنی با جهت صحیح نمایش داده می‌شوند.
- **مجوز با رضایت:** هر مجوز باید کاربرد مشخص داشته باشد، هنگام نیاز درخواست شود و امکان بررسی لغو آن وجود داشته باشد.
- **بدون معامله خودکار:** هیچ رمز بروکر، ثبت سفارش، تغییر یا بستن پوزیشن در محدوده محصول نیست.
- **ثبت صادقانه:** یادآور به معنی انجام فعالیت نیست؛ اعلان مبهم وارد ژورنال قطعی نمی‌شود و باید بازبینی شود.
- **بدون هدف‌سازی ساختگی:** مقادیر سلامت، تغذیه و ریسک از طرف برنامه حدس زده نمی‌شوند.

## معماری و فناوری

| بخش | فناوری و وضعیت |
|---|---|
| زبان و رابط | Kotlin · Jetpack Compose · Material 3 |
| ذخیره‌سازی | Room schema v15 · DataStore · Repository · full-app backup codec v12 |
| پلتفرم | APIهای Native اندروید؛ اعلان محلی و Health Connect اختیاری |
| ساخت | JDK 17 · Gradle Wrapper 8.14.8 · Android SDK 36 |
| کنترل کیفیت | Fast Gate روی push به main: تست‌های Room/داده/منطق و ساخت Debug؛ Heavy validation: رابط Compose، lint، Roborazzi، CodeQL و رگرسیون Legacy |

اصل پروژه آفلاین و محلی‌بودن داده‌هاست. افزودن دسترسی شبکه، همگام‌سازی ابری، جمع‌آوری آمار یا ارسال داده به سرویس ثالث نیازمند تصمیم محصول و بررسی حریم خصوصی است.

<picture><img src="assets/diagram-architecture.svg" alt="نمودار معماری Native شامل Compose، Domain، Repository، Room، DataStore و سرویس‌های Android" width="100%"></picture>

## روند کار در ۶۰ ثانیه

۱. زبان، منطقه زمانی، ترجیحات و ماژول‌های فعال را تنظیم کن.  
۲. وظایف و روتین‌های روز را برنامه‌ریزی کن.  
۳. عادت‌ها، خواب، ورزش، آب و تمرکز را پیگیری کن.  
۴. معاملات را دستی ثبت و چک‌لیست و معیارهای R را بررسی کن.  
۵. سوابق را مرور و برنامه بعدی را بهتر کن.

<picture><img src="assets/diagram-how-it-works.svg" alt="چرخه تنظیمات، برنامه‌ریزی، اقدام، ثبت، بازبینی و بهبود" width="100%"></picture>

<picture><img src="assets/diagram-routine-planner.svg" alt="ورودی‌های برنامه‌ریز شامل پنجره‌های معاملاتی و زمان آزادِ تعریف‌شده توسط کاربر، خواب و رویدادها برای ساخت برنامه روزانه محلی" width="100%"></picture>

```mermaid
flowchart TD
  A[تنظیمات] --> B[برنامه‌ریزی] --> C[اقدام] --> D[ثبت] --> E[بازبینی] --> F[بهبود]
```

## دانلود و نصب

| پلتفرم | فایل | توضیح |
|---|---|---|
| Android Native | [v0.7.0-preview.2](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.2) | APK آزمایشی Debug فقط برای Wellness فاز ۰۷؛ نه محصول کامل |
| پیش‌نمایش قدیمی اندروید | [صفحه Releases](https://github.com/kian-irani/trader-apk-project/releases) | نسخه‌های Legacy مبتنی بر Hybrid/WebView؛ نه اپ Native فعلی |
| دسکتاپ | موجود نیست | نسخه دسکتاپ پیاده‌سازی نشده است |

یک **پیش‌نمایش محدود Native برای Wellness فاز ۰۷** به‌صورت APK آزمایشی Debug منتشر شده است. این نسخه شامل محصول کامل، ژورنال MT5 یا Backup/Restore یکپارچه نیست. APK امضاشده تولیدی یا انتشار در فروشگاه‌ها ادعا نمی‌شود.

### شروع سریع برای کاربران

۱. صفحه [GitHub Releases](https://github.com/kian-irani/trader-apk-project/releases) را باز کن.  
۲. فقط نسخه‌ای را نصب کن که صریحاً **Native Preview** نام‌گذاری شده باشد.  
۳. پیش از نصب، یادداشت انتشار و SHA-256 را بررسی کن.  
۴. فقط هنگام فعال‌کردن قابلیت مربوط، مجوز Android موردنیاز را بده.

### نیازمندی‌های سیستم

| هدف | نیازمندی | وضعیت |
|---|---|---|
| Android | اندروید ۸ / API 26 یا جدیدتر | حداقل نسخه در تنظیمات ساخت |
| محیط ساخت | JDK 17 · Android SDK 36 | برای ساخت از سورس لازم است |
| دسکتاپ | کلاینت دسکتاپ وجود ندارد | پیاده‌سازی نشده |

### ساخت از سورس

نیازمندی‌ها: JDK 17، Android SDK Platform 36 و Gradle Wrapper موجود در مخزن.

```bash
git clone https://github.com/kian-irani/trader-apk-project.git
cd trader-apk-project
./gradlew --no-daemon -PfastCi=true testDebugUnitTest assembleDebug
```

فایل Debug در مسیر `app/build/outputs/apk/debug/app-debug.apk` ساخته می‌شود. این نسخه برای تست است و امضای تولیدی ندارد. راهنمای کامل در [BUILDING.md](docs/BUILDING.md).

## ساختار مخزن

```text
app/                 اپلیکیشن بومی Android با Kotlin و Compose
app/src/main/        Manifest، رابط کاربری، منطق و داده
app/src/test/        تست‌های JVM، Repository و Compose
app/schemas/         Snapshotهای Room
docs/                مستندات محصول، معماری و راهنماها
docs-site/           صفحه معرفی دوزبانه
assets/              هویت بصری و نمودارهای اختصاصی
store/               متن معرفی فروشگاه و گرافیک
scripts/             اسکریپت‌های تست و خروجی تصویر
.github/workflows/   CI، امنیت، Pages و انتشار
docs/archive/legacy-web/ آرشیو وب/PWA و تست‌های قدیمی؛ خارج از APK
```

## ثبت اعلان‌های MetaTrader

Listener بومی MT5 اختیاری است و هم‌زمان به مجوز Notification Access اندروید و رضایت داخل برنامه نیاز دارد. فیلدهای معنایی parse‌شده، هویت ticket منبع‌دار و digest تشخیص تکرار به‌صورت محلی ذخیره می‌شوند؛ متن خام اعلان فقط موقت پردازش می‌شود و هرگز در پایگاه داده ذخیره نمی‌شود. فقط DEAL خروج کامل که با حساب دقیق و ticket منبع‌دار به‌صورت یکتا تطبیق کند خودکار روی ژورنال اعمال می‌شود. قبل/بعد تغییر در audit ثبت می‌شود و Undo محافظت‌شده دارد؛ اگر معامله بعداً تغییر کرده باشد Undo رد می‌شود. رویدادهای مبهم، ناقص، پشتیبانی‌نشده، ORDER و POSITION_MODIFIED در صف Review می‌مانند و واردسازی دستی همچنان تأیید صریح کاربر می‌خواهد. برنامه هیچ سفارشی در بروکر ثبت یا ویرایش نمی‌کند. تست واقعی اعطا/لغو مجوز، Restart و قالب اعلان‌ها روی گوشی باقی است. جزئیات در [METATRADER-LOGGING.md](docs/METATRADER-LOGGING.md) آمده است.

## مستندات پروژه

| سند | توضیح |
|---|---|
| [محدوده محصول](docs/PRODUCT_SCOPE.md) | مأموریت، مرزها و موارد خارج از هدف |
| [برنامه اجرایی](docs/PLAN.md) | برد تسک‌های جاری، معیار پذیرش و اقدام بعدی |
| [مستررودمپ](docs/MASTER_ROADMAP.md) | فازها و معیارهای هر مرحله |
| [وضعیت فعلی](docs/STATUS.md) | وضعیت تأییدشده، محدودیت‌ها و موانع |
| [فهرست قابلیت‌ها](docs/FEATURES.md) | امکانات پیاده‌سازی‌شده، ناقص و برنامه‌ریزی‌شده |
| [معماری](docs/ARCHITECTURE.md) | معماری Native و مرز Legacy |
| [سیستم طراحی](docs/DESIGN_SYSTEM.md) | رنگ‌ها، RTL و راهنمای رابط |
| [ساخت و تست](docs/BUILD_AND_TEST.md) | روش ساخت و اعتبارسنجی محلی و CI |
| [تغییرات نسخه‌ها](CHANGELOG.md) | تاریخچه تغییرات |
| [حمایت و دونیشن](docs/community/DONATE.md) | راه‌های ارتباط و حمایت اختیاری |
| [راهنمای مطالعه](docs/GETTING_STARTED.md) | ترتیب پیشنهادی مطالعه برای کاربر و مشارکت‌کننده |
| [فهرست مستندات](docs/README.md) | راهنماهای کاربر، توسعه و مخزن |
| [راهنمای برند](docs/BRAND.md) | هویت محصول و سیستم بصری |
| [برنامه‌ریز روتین](docs/ROUTINE-PLANNER.md) | ورودی‌های برنامه‌ریزی و مرز قابلیت‌های فعلی |
| [ثبت MetaTrader](docs/METATRADER-LOGGING.md) | Listener بومی opt-in، صف ساختاریافته و QA گوشی |
| [تنظیمات ریپو](docs/REPO-SETTINGS.md) | متادیتا و تنظیمات مدیریتی GitHub |
| [تنظیمات صفحه ریپو](docs/REPOSITORY_PROFILE.md) | متن معرفی، Topicها و تصویر Social Preview |

## حریم خصوصی و امنیت

- ذخیره‌سازی محلی با Room و DataStore؛ بدون حساب Backend یا همگام‌سازی ابری در MVP فعلی.
- دریافت خواب از Health Connect اختیاری و فقط‌خواندنی است.
- دریافت اعلان MT5 به مجوز Android و رضایت مستقل داخل برنامه نیاز دارد؛ فقط رویداد ساختاریافته در حافظه محلی ذخیره می‌شود.
- بدون رمز بروکر، ثبت سفارش یا مدیریت خودکار پوزیشن.
- [حریم خصوصی](PRIVACY.md) و [سیاست امنیتی](SECURITY.md) را بخوان.

## روند توسعه

توسعه با commitهای مستقیم و کوچک روی شاخهٔ اصلی یگانهٔ `main` انجام می‌شود؛ هیچ شاخهٔ موقت، tag یا Pull Request ساخته نمی‌شود. هر task تنها پس از تکمیل پیاده‌سازی، تست‌های مرتبط و موفقیت گیت `Android Debug + Room schema` روی همان SHA ارسال‌شده کامل است. تاریخچهٔ Git نسخهٔ پشتیبان است؛ Plan و Roadmap کار جاری را نگه می‌دارند و STATUS مرجع وضعیت تأییدشده است.

- [Issues و پیگیری کارها](https://github.com/kian-irani/trader-apk-project/issues)
- [Commitهای main](https://github.com/kian-irani/trader-apk-project/commits/main)
- [GitHub Actions](https://github.com/kian-irani/trader-apk-project/actions)
- [Releases](https://github.com/kian-irani/trader-apk-project/releases)

## فعالیت مخزن

![نمودار تاریخچه ستاره‌ها](https://api.star-history.com/svg?repos=kian-irani/trader-apk-project&type=Date)

[نمای فعالیت GitHub](https://github.com/kian-irani/trader-apk-project/pulse) · [تاریخچه ستاره‌ها](https://star-history.com/#kian-irani/trader-apk-project&Date)

کد اختصاصی Repobeats برای این مخزن تنظیم نشده است؛ بنابراین آدرس ساختگی برای نمودار فعالیت درج نشده.

## مجوز و اعتبارها

این مخزن تحت [مجوز MIT](LICENSE) منتشر می‌شود. فناوری‌های اصلی شامل Kotlin، Jetpack Compose، AndroidX، Room و DataStore هستند. جزئیات پیاده‌سازی در سورس و [راهنمای معماری](docs/ARCHITECTURE.md) قرار دارد.

## مشارکت و گزارش مشکل

گزارش باگ، تست قابل بازتولید و مشارکت محدود و مشخص ارزشمند است. پیش از تغییرات بزرگ، [AGENTS.md](AGENTS.md)، [راهنمای مشارکت](docs/CONTRIBUTING.md) و [راهنمای عملیاتی](docs/governance/OPERATING_MANUAL.md) را بخوان. هیچ رمز، توکن، کلید امضا یا داده شخصی معاملاتی را در مخزن Commit نکن.

## ارتباط با توسعه‌دهنده

- **پروفایل GitHub:** [kian-irani](https://github.com/kian-irani)
- **کانال تلگرام:** [@kian_irani_cdn_f](https://t.me/kian_irani_cdn_f)
- **پشتیبانی مستقیم:** [@Kian_irani_t](https://t.me/Kian_irani_t)
- **اینستاگرام:** [@kian_ghoroneh_t](https://www.instagram.com/kian_ghoroneh_t/)

## 💝 حمایت مالی و دونیت

استفاده از Life & Trading Assistant رایگان است. دونیشن **کاملاً اختیاری** است و قابلیت خاصی را باز نمی‌کند، نقشه راه را تغییر نمی‌دهد و پشتیبانی ویژه را تضمین نمی‌کند. اگر این پروژه مستقل برایت مفید بوده، می‌توانی از توسعه آن حمایت کنی:

**شبکه TRON — استاندارد TRC20**

```text
TEVuoZ7574341zbc8pc5jrrBrgqGGMys5q
```

[💝 جزئیات کامل حمایت مالی](docs/community/DONATE.md) · [پشتیبانی تلگرام](https://t.me/Kian_irani_t)

> **نکته مهم انتقال:** فقط از شبکه TRON و استاندارد TRC20 استفاده کن. پیش از تأیید، شبکه و تمام حروف آدرس را در کیف پول بررسی کن. تراکنش‌های بلاک‌چینی معمولاً برگشت‌ناپذیرند؛ فقط مبلغی را ارسال کن که از دست‌دادنش برایت مشکل ایجاد نمی‌کند. این حمایت، خرید محصول، سرمایه‌گذاری یا وعده بازده مالی نیست.

---

## سلب مسئولیت

این برنامه ابزار برنامه‌ریزی شخصی و ثبت معاملات است؛ مشاوره مالی، بروکر، سرویس سیگنال یا سامانه معامله خودکار نیست. معامله‌گری ریسک قابل‌توجهی دارد و ممکن است به از دست‌رفتن سرمایه منجر شود. محاسبات را مستقل بررسی کن و برنامه را تنها مبنای تصمیم مالی قرار نده.

<div align="center">

**ساخته‌شده توسط [Kian Irani](https://github.com/kian-irani)**

[GitHub](https://github.com/kian-irani) · [کانال تلگرام](https://t.me/kian_irani_cdn_f) · [پشتیبانی](https://t.me/Kian_irani_t) · [English](README.md)

</div>

</div>
