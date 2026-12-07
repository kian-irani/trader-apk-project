<div dir="rtl">

<div align="center">

<img src="docs/brand/hero.svg" alt="دستیار زندگی و ترید — برنامه‌ریزی، معامله، بازبینی" width="100%">

[![ساخت اندروید](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml)
[![تست رگرسیون](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml)
[![CodeQL](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml)

**[English](README.md) · [نسخه‌ها و دریافت](https://github.com/kian-irani/trader-apk-project/releases) · [مستندات](docs/)**

</div>

---

# Life & Trading Assistant — دستیار زندگی و ترید

**یک فضای بومی اندروید برای نظم زندگی روزانه و معاملات منضبط.**

این پروژه برنامه‌ریزی شخصی، روتین‌ها، پیگیری سلامت و ورزش و ژورنال معاملاتی را در یک اپلیکیشن فارسی‌محور و راست‌چین کنار هم قرار می‌دهد. هدف فقط ساخت ابزار ترید نیست؛ مدیریت زندگی روزانه هسته اصلی محصول است.

<p align="center"><b>برنامه‌ریزی ← یادآوری ← اقدام ← ثبت ← بازبینی ← بهبود</b></p>

> **وضعیت پروژه — ۱۶ آذر ۱۴۰۵ / ۷ دسامبر ۲۰۲۶**  
> تسک‌های Native از NATIVE-01 تا NATIVE-09 در شاخه اصلی ادغام شده‌اند. NATIVE-09 پایه ژورنال معاملاتی و برنامه‌ریزی ریسک را اضافه کرده است. NATIVE-10 تا NATIVE-15 هنوز باز هستند. تاکنون Native Preview عمومی، APK امضاشده تولیدی یا QA روی گوشی واقعی تأیید نشده است.

## امکانات پیاده‌سازی‌شده در نسخه Native

| بخش | قابلیت‌های ادغام‌شده |
|---|---|
| زیرساخت | اپلیکیشن Kotlin و Jetpack Compose، ناوبری بومی و لایه ذخیره‌سازی محلی |
| راه‌اندازی و تنظیمات | راه‌اندازی اولیه، تنظیمات پایدار، منطقه زمانی، زبان، واحدها، پوسته، ماژول‌ها و توضیح مجوزها |
| خانه و برنامه‌ریزی | داشبورد امروز، برنامه‌ریز، ناوبری تقویم، کارهای تکرارشونده و چک‌لیست روزانه |
| خواب و عادت | دریافت اختیاری و فقط‌خواندنی خواب از Health Connect، پیگیری عادت‌ها و یادآورهای محلی وابسته به منطقه زمانی |
| سلامت و تمرکز | برنامه و جلسات ورزش و ست‌ها، ثبت آب، تغذیه اختیاری و جلسات مطالعه/تمرکز |
| مدیریت شخصی | وظایف، رویدادها، تقویم و ثبت امور مالی شخصی |
| ترید — NATIVE-09 | ثبت، ویرایش و حذف دستی معامله، چک‌لیست معاملاتی، اعتبارسنجی جهت SL/TP و معیارهای R |

این جدول وضعیت قابلیت‌های Native ادغام‌شده را نشان می‌دهد، نه تکمیل تمام اهداف محصول. فهرست دقیق‌تر در [FEATURES.md](docs/FEATURES.md) قرار دارد.

## ادامه مسیر توسعه

| تسک | محدوده | وضعیت |
|---|---|---|
| NATIVE-10 | دریافت اختیاری و فقط‌خواندنی اعلان‌های MetaTrader 5، صف بازبینی و اتصال به Room | گام بعدی |
| NATIVE-11 | پشتیبان‌گیری، بازیابی، Import و Export یکپارچه کل داده‌های اپ | برنامه‌ریزی‌شده |
| NATIVE-12 | گزارش و تحلیل زندگی، ترید، ریسک و رفتار | برنامه‌ریزی‌شده |
| NATIVE-13 | امنیت، دسترس‌پذیری، کارایی و QA | برنامه‌ریزی‌شده |
| NATIVE-14 | حذف WebView و کدهای Legacy پس از برابری قابلیت‌های Native | برنامه‌ریزی‌شده |
| NATIVE-15 | Release Candidate بومی، اعتبارسنجی نهایی و انتشار Preview | برنامه‌ریزی‌شده |

**مرز ایمنی معاملات:** محاسبه حجم پوزیشن و ریسک پولی تا زمان ورود موجودی معتبر حساب و مشخصات قراردادی نماد فعال نمی‌شود. اتصال MT5 فقط برای خواندن اعلان‌های پشتیبانی‌شده طراحی شده است؛ برنامه نباید رمز بروکر بگیرد یا سفارشی ثبت، ویرایش یا ببندد.

## اصول طراحی و حریم خصوصی

- **Native Android:** رابط و منطق اصلی با Kotlin، Jetpack Compose و APIهای بومی اندروید ساخته می‌شوند. WebView و HTML/JavaScript فقط مرجع Legacy هستند.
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
| ذخیره‌سازی | Room · DataStore · Repository |
| پلتفرم | APIهای Native اندروید؛ اعلان محلی و Health Connect اختیاری |
| ساخت | JDK 17 · Gradle Wrapper 8.14.8 · Android SDK 36 |
| کنترل کیفیت | تست‌های Android و Compose، Android lint، بررسی Schema دیتابیس، تست رگرسیون و CodeQL |

اصل پروژه آفلاین و محلی‌بودن داده‌هاست. افزودن دسترسی شبکه، همگام‌سازی ابری، جمع‌آوری آمار یا ارسال داده به سرویس ثالث نیازمند تصمیم محصول و بررسی حریم خصوصی است.

## دانلود و نصب

- **[صفحه نسخه‌ها در GitHub](https://github.com/kian-irani/trader-apk-project/releases)**
- **[راهنمای ساخت و نصب اندروید](README-APK.md)**

در حال حاضر **نسخه Native Preview منتشر نشده است**. APKهای قدیمی موجود در Releases، پیش‌نمایش‌های Legacy مبتنی بر Hybrid/WebView هستند و نباید با اپلیکیشن Native فعلی اشتباه گرفته شوند. نسخه آزمایشی آینده به‌وضوح به‌عنوان Debug/Test و بدون امضای تولیدی معرفی می‌شود، مگر اینکه اطلاعات امضای تولیدی صریحاً در همان Release اعلام شده باشد. انتشار تولیدی امضاشده یا انتشار در Play Store ادعا نمی‌شود.

## مستندات پروژه

| سند | توضیح |
|---|---|
| [محدوده محصول](docs/PRODUCT_SCOPE.md) | مأموریت، مرزها و موارد خارج از هدف |
| [برنامه اجرایی](docs/PLAN.md) | تسک‌های اولویت‌بندی‌شده، معیار پذیرش و نقطه ادامه |
| [مستررودمپ](docs/MASTER_ROADMAP.md) | فازها و معیارهای هر مرحله |
| [وضعیت فعلی](docs/STATUS.md) | وضعیت تأییدشده، محدودیت‌ها و موانع |
| [فهرست قابلیت‌ها](docs/FEATURES.md) | امکانات پیاده‌سازی‌شده، ناقص و برنامه‌ریزی‌شده |
| [معماری](docs/ARCHITECTURE.md) | معماری Native و مرز Legacy |
| [سیستم طراحی](docs/DESIGN_SYSTEM.md) | رنگ‌ها، RTL و راهنمای رابط |
| [ساخت و تست](docs/BUILD_AND_TEST.md) | روش ساخت و اعتبارسنجی محلی و CI |
| [تغییرات نسخه‌ها](CHANGELOG.md) | تاریخچه تغییرات |
| [حمایت و دونیشن](DONATE.md) | راه‌های ارتباط و حمایت اختیاری |
| [تنظیمات صفحه ریپو](docs/REPOSITORY_PROFILE.md) | متن معرفی، Topicها و تصویر Social Preview |

## روند توسعه

توسعه در شاخه‌های کوتاه‌مدت انجام می‌شود و فقط از طریق Pull Request وارد شاخه اصلی `main` خواهد شد. یک مرحله زمانی Done است که پیاده‌سازی، تست‌های مرتبط، CI روی آخرین commit، ادغام و بررسی پس از ادغام انجام شده باشد. گزارش‌های قدیمی برای حفظ تاریخچه باقی می‌مانند؛ آخرین Snapshot وضعیت، مرجع تصمیم‌گیری است.

- [Issues و پیگیری کارها](https://github.com/kian-irani/trader-apk-project/issues)
- [Pull Requests](https://github.com/kian-irani/trader-apk-project/pulls)
- [GitHub Actions](https://github.com/kian-irani/trader-apk-project/actions)
- [Releases](https://github.com/kian-irani/trader-apk-project/releases)

## مشارکت و گزارش مشکل

گزارش باگ، تست قابل بازتولید و مشارکت محدود و مشخص ارزشمند است. پیش از تغییرات بزرگ، [AGENTS.md](AGENTS.md)، [راهنمای مشارکت](docs/CONTRIBUTING.md) و [گردش‌کار تحویل](.github/skills/github-project-phase-delivery/SKILL.md) را بخوان. هیچ رمز، توکن، کلید امضا یا داده شخصی معاملاتی را در مخزن Commit نکن.

## ارتباط با توسعه‌دهنده

- **پروفایل GitHub:** [kian-irani](https://github.com/kian-irani)
- **کانال تلگرام:** [@kian_irani_cdn_f](https://t.me/kian_irani_cdn_f)
- **پشتیبانی مستقیم:** [@Kian_irani_t](https://t.me/Kian_irani_t)
- **اینستاگرام:** [@kian_ghoroneh_t](https://www.instagram.com/kian_ghoroneh_t/)

## حمایت از پروژه

استفاده از پروژه وابسته به پرداخت نیست. حمایت مالی کاملاً اختیاری است و قابلیت اضافه، اولویت پشتیبانی یا امتیاز ویژه‌ای ایجاد نمی‌کند.

**[جزئیات حمایت و آدرس TRON](DONATE.md)**

---

<div align="center">

**ساخته‌شده توسط [Kian Irani](https://github.com/kian-irani)**

[GitHub](https://github.com/kian-irani) · [کانال تلگرام](https://t.me/kian_irani_cdn_f) · [پشتیبانی](https://t.me/Kian_irani_t) · [English](README.md)

</div>

</div>
