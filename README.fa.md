<div dir="rtl">

<div align="center">

<img src="docs/brand/hero.svg" alt="دستیار زندگی و ترید" width="100%">

[![ساخت اندروید](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml)
[![تست جاوااسکریپت](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml)
[![CodeQL](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml)

**[English](README.md) · [دانلود اندروید](https://github.com/kian-irani/trader-apk-project/releases) · [مستندات](docs/)**

</div>

---

## یک سیستم آرام‌تر برای زندگی و ترید

**Life & Trading Assistant — دستیار زندگی و ترید** برنامه‌ریزی روزانه و نظم معاملاتی را در یک فضای موبایل‌محور کنار هم قرار می‌دهد.

چرخه اصلی محصول:

<p align="center">
  <b>برنامه‌ریزی</b> ← <b>یادآوری</b> ← <b>اقدام</b> ← <b>ثبت</b> ← <b>بازبینی</b> ← <b>بهبود</b>
</p>

هدف قطعی محصول، ساخت یک **اپلیکیشن جامع Native Android** با رابط بومی، فارسی‌محور و راست‌چین است. نسخه Native اکنون راه‌اندازی اولیه و تنظیمات، داشبورد امروز و برنامه‌ریز، چک‌لیست، خواب و عادت‌ها، یادآورهای محلی، برنامه و جلسات تمرین، ثبت آب و تغذیه اختیاری و جلسات مطالعه/تمرکز را دارد. بخش‌های ترید و گزارش هنوز تکمیل نشده‌اند. Activity قدیمی WebView با `exported=false` و assets آن تا NATIVE-14 به‌عنوان کد انتقالی باقی می‌مانند. توسعه Web/PWA به تعویق افتاده است.

> **وضعیت پروژه:** تصمیم قطعی برای ساخت محصول Native ثبت شده است. کاربر فعال یا داده عملیاتی وجود ندارد؛ بنابراین مدل داده Native بدون مهاجرت از storage آزمایشی WebView طراحی می‌شود. کد Hybrid فعلی فقط مرجع است و منطق آن پس از ممیزی و تست قابل بازاستفاده خواهد بود.

## پیش‌نمایش محصول

<div align="center">

| امروز و روتین | متاتریدر و پوزیشن‌ها | ژورنال معاملات |
|:---:|:---:|:---:|
| <img src="docs/today.png" alt="داشبورد امروز" width="250"> | <img src="docs/mt5.png" alt="فعالیت متاتریدر" width="250"> | <img src="docs/journal.png" alt="ژورنال معاملاتی" width="250"> |

<sub>تصاویر، نمایی از رابط فعلی مخزن هستند؛ وضعیت دقیق هر نسخه را در یادداشت انتشار همان نسخه بررسی کن.</sub>

</div>

## قابلیت‌ها و وضعیت فعلی

جدول زیر فقط وضعیت کد Legacy موجود در مخزن را توصیف می‌کند و با قابلیت‌های Native جدید یکی نیست. وضعیت Native پس از این جدول جداگانه آمده است.

| بخش | وضعیت |
|---|---|
| ژورنال معاملاتی | ثبت و ویرایش معاملات، تصویر، فیلدهای R، CSV و مسیرهای پشتیبان‌گیری موجود در رابط فعلی |
| متاتریدر ۵ | پردازش فقط‌خواندنی اعلان‌های معاملاتی پشتیبانی‌شده با مجوز Notification Access اندروید |
| برنامه روزانه | فعالیت‌های تکرارشونده، وضعیت روزانه، نمای هفتگی و یادآور اندروید |
| خواب | ثبت خواب و بیداری، خلاصه مدت خواب و یادآور قابل تنظیم |
| عادت‌ها | پایه ثبت دودویی/مقداری، تاریخچه و Streak |
| ورزش | کاتالوگ حرکت، برنامه هفتگی، ثبت تمرین قدرتی/هوازی، ذخیره‌سازی نسخه‌بندی‌شده و Backup/Restore؛ یادآور تمرین و QA دستگاه باز است |
| ریسک و گزارش | ابزارهای موجود ژورنال و محاسبات؛ پیش از اتکا، با صورت‌حساب بروکر خود تطبیق بده |

فهرست دقیق قابلیت‌های تأییدشده در [FEATURES](docs/FEATURES.md) و وضعیت کارها در [PLAN](docs/PLAN.md) قرار دارد.

## وضعیت Native Android

- NATIVE-02 تا NATIVE-06 در `main` ادغام شده‌اند.
- NATIVE-07: برنامه تمرین، ثبت جلسه و ست، آب، تغذیه اختیاری و Focus/Study به Room v2 و Backup نسخه‌بندی‌شده متصل‌اند. ویرایش و حذف امن سوابق آب/تغذیه و تأیید حذف برنامه تمرین در PR #73 با CI موفق تکمیل شده‌اند؛ ادغام و بررسی main پس از آن انجام می‌شود.
- NATIVE-08 تا NATIVE-15 هنوز کامل نشده‌اند. اتصال MT5 همچنان فقط‌خواندنی و غیرفعال تا تکمیل کنترل‌های رضایت/صف است.
- تست CI جایگزین QA روی گوشی واقعی نیست؛ نصب، RTL، اعلان‌ها و پایداری باید جداگانه بررسی شوند.

## اصول ایمنی و حریم خصوصی

- **بدون معامله خودکار:** برنامه سفارش یا پوزیشن MT5 را باز، بسته یا ویرایش نمی‌کند.
- **بدون رمز بروکر:** رمز حساب معاملاتی درخواست نمی‌شود.
- **اولویت با داده محلی:** داده‌های شخصی و معاملاتی تا حد امکان روی دستگاه باقی می‌مانند؛ خروجی گرفتن یا قابلیت‌های آینده فقط طبق رضایت صریح انجام می‌شوند.
- **مزاحم نبودن هنگام ترید:** یادآوری‌های روتین و ورزش نباید وسط جلسه معاملاتی مزاحمت ایجاد کنند؛ رفتار اعلان باید قابل تنظیم و آگاه از زمینه باشد.
- **ثبت واقعی فعالیت:** اعلان یادآوری به‌معنای انجام‌شدن کار نیست.
- **مرز پلتفرم Legacy:** Web/PWA از MVP Native خارج و Deferred است. داده‌های نسخه قدیمی وب و Android جدا هستند و همگام‌سازی چنددستگاهی ادعا نمی‌شود.

## دریافت برنامه

<div align="center">

[![نسخه آزمایشی اندروید](https://img.shields.io/badge/Android-نسخه%20آزمایشی-76B900?style=for-the-badge&logo=android&logoColor=white)](https://github.com/kian-irani/trader-apk-project/releases)

</div>

- فایل‌های اندروید فعلی **Debug Preview و بدون امضای Production** هستند، مگر اینکه در صفحه انتشار همان نسخه خلاف آن صریحاً ذکر شده باشد.
- هنوز Native Preview منتشر نشده است. APKهای انتشار قدیمی، نسخه‌های آزمایشی Hybrid هستند و محصول Native جدید محسوب نمی‌شوند.
- پیش از نصب APK، [راهنمای ساخت و نصب اندروید](README-APK.md) را بخوان.

## مستندات

| سند | کاربرد |
|---|---|
| [محدوده محصول](docs/PRODUCT_SCOPE.md) | مأموریت، مرزها و موارد خارج از هدف |
| [برنامه اجرایی](docs/PLAN.md) | برد تسک‌های اولویت‌بندی‌شده |
| [مسترپلن](docs/MASTER_ROADMAP.md) | فازها و معیارهای پذیرش |
| [وضعیت پروژه](docs/PROJECT_STATUS.md) | وضعیت تأییدشده، ریسک‌ها و بدهی فنی |
| [فهرست قابلیت‌ها](docs/FEATURES.md) | تفکیک امکانات موجود و برنامه‌ریزی‌شده |
| [معماری](docs/ARCHITECTURE.md) | معماری هدف Native و وضعیت Legacy |
| [سیستم طراحی](docs/DESIGN_SYSTEM.md) | توکن‌ها، RTL و راهنمای اجزا |
| [ساخت و تست](docs/BUILD_AND_TEST.md) | دستورات بازتولیدپذیر و شواهد CI |
| [تاریخچه تغییرات](CHANGELOG.md) | سوابق نسخه‌ها |
| [راهنمای مشارکت](docs/CONTRIBUTING.md) | شاخه، Commit، تست و Pull Request |

## توسعه

معماری مصوب Kotlin و Jetpack Compose است. Native Foundation، DataStore، Room v2، داشبورد، برنامه‌ریز، خواب/عادت‌ها/یادآورها و ماژول Wellness در حال حاضر در مسیر Native پیاده‌سازی شده‌اند. ترید، MT5، Backup جامع و گزارش‌ها هنوز در تسک‌های بعدی‌اند. جزئیات در [ADR-0001](docs/adr/ADR-0001-native-android-architecture.md) و [وضعیت پروژه](docs/PROJECT_STATUS.md) آمده است. GitHub Actions مرجع Build و اعتبارسنجی است.

اجرای تست پارسر اعلان‌ها:

\`\`\`bash
node tests/mt.js
\`\`\`

ساخت Debug APK محلی (نیازمند JDK، Android SDK و Gradle سازگار):

\`\`\`bash
gradle --no-daemon clean assembleDebug
\`\`\`

کلید امضا، رمز، توکن یا Secret را وارد مخزن نکن. امضای نسخه Production به‌صورت جداگانه و با GitHub Actions Secrets محافظت‌شده انجام می‌شود.

## نقشه راه و مدیریت پروژه

برد اجرایی زنده در [docs/PLAN.md](docs/PLAN.md) قرار دارد. کارها با معیار پذیرش، تست و شواهد انتشار پیگیری می‌شوند. هر تغییر از شاخه مستقل و Pull Request عبور می‌کند و تنها پس از اعتبارسنجی واقعی تکمیل محسوب می‌شود.

- [Issues و درخواست‌ها](https://github.com/kian-irani/trader-apk-project/issues)
- [Pull Requests](https://github.com/kian-irani/trader-apk-project/pulls)
- [GitHub Actions](https://github.com/kian-irani/trader-apk-project/actions)
- [نسخه‌ها و دانلودها](https://github.com/kian-irani/trader-apk-project/releases)

## ارتباط و پشتیبانی

- **کانال تلگرام:** [@kian_irani_cdn_f](https://t.me/kian_irani_cdn_f)
- **پشتیبانی مستقیم:** [@Kian_irani_t](https://t.me/Kian_irani_t)
- **کد منبع:** [GitHub · kian-irani](https://github.com/kian-irani)

## حمایت اختیاری

استفاده از برنامه به دونیت وابسته نیست. اگر مایل بودی از هزینه‌های توسعه و زیرساخت حمایت کنی، صفحه [حمایت و دونیت](DONATE.md) را ببین. حمایت مالی هیچ قابلیت ویژه‌ای را فعال نمی‌کند و اولویت پشتیبانی را تغییر نمی‌دهد.

---

<div align="center">

**ساخته‌شده با دقت توسط [کیان ایرانی](https://github.com/kian-irani)**

[کانال تلگرام](https://t.me/kian_irani_cdn_f) · [پشتیبانی](https://t.me/Kian_irani_t)

</div>
</div>


## جهت پلتفرم

توسعه Web/PWA از مسیر اصلی خارج و Deferred شده است. پوشه `web/` و assetهای WebView فعلی فقط مرجع میراثی‌اند؛ قابلیت جدید محصول روی آن‌ها ساخته نخواهد شد.


آخرین نسخه آزمایشی قدیمی Hybrid (نه Native): [Trader Journal 0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1) · [دانلود مستقیم APK](https://github.com/kian-irani/trader-apk-project/releases/download/v0.7.0-preview.1/app-debug.apk).


## وضعیت بازطراحی بومی اندروید

[PR شماره ۴۲](https://github.com/kian-irani/trader-apk-project/pull/42) بخشی از صفحات Native را اضافه می‌کند، اما هنوز به WebView وابسته است. ممیزی NATIVE-01 در ADR-0001 تکمیل شده و تصمیم، عدم ادغام مستقیم و انتقال انتخابی منطق مستقل است.
