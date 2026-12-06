<div dir="rtl">

<div align="center">

<img src="docs/brand/hero.svg" alt="دستیار زندگی و ترید" width="100%">

[![ساخت اندروید](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml)
[![تست جاوااسکریپت](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/javascript-tests.yml)
[![CodeQL](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml/badge.svg?branch=main)](https://github.com/kian-irani/trader-apk-project/actions/workflows/codeql.yml)

**[English](README.md) · [نسخه وب](https://kian-irani.github.io/trader-apk-project/) · [دانلود اندروید](https://github.com/kian-irani/trader-apk-project/releases) · [مستندات](docs/)**

</div>

---

## یک سیستم آرام‌تر برای زندگی و ترید

**Life & Trading Assistant — دستیار زندگی و ترید** برنامه‌ریزی روزانه و نظم معاملاتی را در یک فضای موبایل‌محور کنار هم قرار می‌دهد.

چرخه اصلی محصول:

<p align="center">
  <b>برنامه‌ریزی</b> ← <b>یادآوری</b> ← <b>اقدام</b> ← <b>ثبت</b> ← <b>بازبینی</b> ← <b>بهبود</b>
</p>

نسخه اندروید در حال تبدیل به تجربه ترکیبی Native و WebView است. بازطراحی Android-first در [PR شماره ۳۳](https://github.com/kian-irani/trader-apk-project/pull/33) اکنون پنج داشبورد Native برای خانه، برنامه، چک‌لیست، ترید و گزارش دارد؛ برنامه و چک‌لیست کنترل تکمیل بومی دارند و خانه/ترید/گزارش فعلاً خلاصه‌های فقط‌خواندنی‌اند؛ فرم‌های قابل‌ویرایش فعلی همچنان در WebView باقی مانده‌اند. این PR هنوز Draft است و تغییرات جدید داشبوردها هنوز CI و QA واقعی دستگاه را نگذرانده‌اند. نسخه وب/PWA به‌صورت مستقل در پوشه [web/](web/) نگهداری می‌شود.

> **وضعیت پروژه:** توسعه فعال. پوسته Native اندروید و پنج داشبورد خلاصه در PR شماره ۳۳ در حال بازبینی‌اند. ثبت/ویرایش معامله، CRUD برنامه، گزارش تفصیلی و بخش‌های تکمیل‌نشده هنوز در WebView هستند. تغییرات جدید Native هنوز CI و QA روی Emulator/گوشی را نگذرانده‌اند. ذخیره‌سازی Android و Web جداست و همگام‌سازی خودکار بین آن‌ها وجود ندارد.

## پیش‌نمایش محصول

<div align="center">

| امروز و روتین | متاتریدر و پوزیشن‌ها | ژورنال معاملات |
|:---:|:---:|:---:|
| <img src="docs/today.png" alt="داشبورد امروز" width="250"> | <img src="docs/mt5.png" alt="فعالیت متاتریدر" width="250"> | <img src="docs/journal.png" alt="ژورنال معاملاتی" width="250"> |

<sub>تصاویر، نمایی از رابط فعلی مخزن هستند؛ وضعیت دقیق هر نسخه را در یادداشت انتشار همان نسخه بررسی کن.</sub>

</div>

## قابلیت‌ها و وضعیت فعلی

| بخش | وضعیت |
|---|---|
| ژورنال معاملاتی | ثبت و ویرایش معاملات، تصویر، فیلدهای R، CSV و مسیرهای پشتیبان‌گیری موجود در رابط فعلی |
| متاتریدر ۵ | پردازش فقط‌خواندنی اعلان‌های معاملاتی پشتیبانی‌شده با مجوز Notification Access اندروید |
| برنامه روزانه | فعالیت‌های تکرارشونده، وضعیت روزانه، نمای هفتگی و یادآور اندروید |
| خواب | ثبت خواب و بیداری، خلاصه مدت خواب و یادآور قابل تنظیم |
| عادت‌ها | پایه ثبت دودویی/مقداری، تاریخچه و Streak |
| ورزش | رابط برنامه‌ریزی و جلسه تمرین در حال توسعه؛ ذخیره‌سازی/یادآورهای باقی‌مانده و QA دستگاه در پلن پیگیری می‌شوند |
| ریسک و گزارش | ابزارهای موجود ژورنال و محاسبات؛ پیش از اتکا، با صورت‌حساب بروکر خود تطبیق بده |

فهرست دقیق قابلیت‌های تأییدشده در [FEATURES](docs/FEATURES.md) و وضعیت کارها در [PLAN](docs/PLAN.md) قرار دارد.

## اصول ایمنی و حریم خصوصی

- **بدون معامله خودکار:** برنامه سفارش یا پوزیشن MT5 را باز، بسته یا ویرایش نمی‌کند.
- **بدون رمز بروکر:** رمز حساب معاملاتی درخواست نمی‌شود.
- **اولویت با داده محلی:** داده‌های شخصی و معاملاتی تا حد امکان روی دستگاه باقی می‌مانند؛ خروجی گرفتن یا قابلیت‌های آینده فقط طبق رضایت صریح انجام می‌شوند.
- **مزاحم نبودن هنگام ترید:** یادآوری‌های روتین و ورزش نباید وسط جلسه معاملاتی مزاحمت ایجاد کنند؛ رفتار اعلان باید قابل تنظیم و آگاه از زمینه باشد.
- **ثبت واقعی فعالیت:** اعلان یادآوری به‌معنای انجام‌شدن کار نیست.
- **عدم ادعای همگام‌سازی:** داده وب و اندروید فعلاً جداست؛ مسیر انتقال موجود، خروجی/پشتیبان‌گیری است مگر قابلیت همگام‌سازی واقعاً طراحی و پیاده‌سازی شود.

## دریافت برنامه

<div align="center">

[![نسخه آزمایشی اندروید](https://img.shields.io/badge/Android-نسخه%20آزمایشی-76B900?style=for-the-badge&logo=android&logoColor=white)](https://github.com/kian-irani/trader-apk-project/releases)
[![نسخه وب](https://img.shields.io/badge/Web-اجرای%20PWA-1F6FEB?style=for-the-badge&logo=pwa&logoColor=white)](https://kian-irani.github.io/trader-apk-project/)

</div>

- فایل‌های اندروید فعلی **Debug Preview و بدون امضای Production** هستند، مگر اینکه در صفحه انتشار همان نسخه خلاف آن صریحاً ذکر شده باشد.
- نسخه وب یک PWA جداگانه است و در مرورگر سازگار قابل نصب است.
- پیش از نصب APK، [راهنمای ساخت و نصب اندروید](README-APK.md) را بخوان.

## مستندات

| سند | کاربرد |
|---|---|
| [محدوده محصول](docs/PRODUCT_SCOPE.md) | مأموریت، مرزها و موارد خارج از هدف |
| [برنامه اجرایی](docs/PLAN.md) | برد تسک‌های اولویت‌بندی‌شده |
| [مسترپلن](docs/MASTER_ROADMAP.md) | فازها و معیارهای پذیرش |
| [وضعیت پروژه](docs/PROJECT_STATUS.md) | وضعیت تأییدشده، ریسک‌ها و بدهی فنی |
| [فهرست قابلیت‌ها](docs/FEATURES.md) | تفکیک امکانات موجود و برنامه‌ریزی‌شده |
| [معماری](docs/ARCHITECTURE.md) | ساختار Android/WebView/JavaScript |
| [سیستم طراحی](docs/DESIGN_SYSTEM.md) | توکن‌ها، RTL و راهنمای اجزا |
| [ساخت و تست](docs/BUILD_AND_TEST.md) | دستورات بازتولیدپذیر و شواهد CI |
| [تاریخچه تغییرات](CHANGELOG.md) | سوابق نسخه‌ها |
| [راهنمای مشارکت](docs/CONTRIBUTING.md) | شاخه، Commit، تست و Pull Request |

## توسعه

پروژه اندروید از Java، Gradle و فایل‌های HTML/CSS/JavaScript استفاده می‌کند. GitHub Actions مسیر مرجع ساخت و اعتبارسنجی است.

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


## نسخه وب

منبع اصلی نسخه وب در پوشه [`web/`](web/) قرار دارد و برای انتشار از GitHub Pages تنظیم شده است: https://kian-irani.github.io/trader-apk-project/. آخرین Workflow انتشار Pages روی main با run 47592366686 موفق شده است؛ بررسی مستقل HTTP/مرورگر هنوز pending است. فایل‌های Android WebView از همین منبع همگام می‌شوند. داده‌های مرورگر و Android جدا هستند؛ برای انتقال از پشتیبان‌گیری/خروجی برنامه استفاده کنید. [مستندات وب](docs/WEB_PWA.md).

> **آخرین وضعیت (۱۴۰۵/۰۹/۱۵):** PR شماره ۴۰ ادغام شده و Workflow انتشار Pages موفق بوده است (run 47592366686)؛ بررسی مستقل HTTP هنوز pending است. در شاخه بازطراحی Native، برنامه و چک‌لیست اکنون کنترل تکمیل بومی دارند که از handlerهای ذخیره‌سازی فعلی WebView استفاده می‌کنند. PR بازطراحی Native همچنان به CI روی HEAD فعلی و QA دستگاه نیاز دارد.


**وضعیت ادغام‌شده main:** WorkoutStore در PR #38، Backup/Restore در PR #39 و اصلاح سربرگ‌ها در PR #40 ادغام شده‌اند. Deploy Pages و Web PWA Validation روی main موفق‌اند (runهای 47593215606 و 47593215623). PR شماره ۳۳ تا همگام‌سازی شاخه، اجرای CI و QA دستگاه در حالت Draft باقی می‌ماند.

> **همگام‌سازی شاخه Native:** PR شماره ۳۳ اکنون آخرین وضعیت main را نیز دارد (WorkoutStore، Backup/Restore و اصلاح سربرگ‌ها). HEAD شاخه: 556c07c0ea1a7b6d1288913c0260887c57c34f1a؛ قابل ادغام است اما در حالت Draft باقی مانده. CI روی HEAD جدید و QA دستگاه هنوز pending است. Cache شاخه Native برابر v5 است.

> **به‌روزرسانی Native Trading:** فرم بومی ثبت دستی معامله از داشبورد ترید اضافه شده است. ذخیره از مسیر handler فعلی ژورنال در WebView انجام می‌شود و هیچ سفارش MT5 ارسال یا تغییری در پوزیشن ایجاد نمی‌کند. CI و QA دستگاه برای این تغییر pending است.


## آخرین نسخه آزمایشی
[Trader Journal 0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1) · [دانلود APK](https://github.com/kian-irani/trader-apk-project/releases/download/v0.7.0-preview.1/app-debug.apk). این نسخه Debug آزمایشی و بدون امضای Production است.

> **به‌روزرسانی ورودی فارسی:** فرم ثبت ژورنال ارقام فارسی و عربی را می‌پذیرد و برای parser آن تست JUnit اختصاصی اضافه شده است. CI روی HEAD نهایی پس از همگام‌سازی pending است.
