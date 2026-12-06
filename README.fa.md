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

نسخه اندروید، فارسی‌محور و راست‌چین است و با پوسته سبک WebView و فایل‌های HTML/CSS/JavaScript اجرا می‌شود. نسخه وب/PWA در همین مخزن و در پوشه [web/](web/) نگهداری می‌شود.

> **وضعیت پروژه:** توسعه فعال. برنامه‌ریزی تمرین، ثبت جلسات، ذخیره‌سازی محلی نسخه‌بندی‌شده و Backup/Restore امن پیاده‌سازی و در CI بررسی شده‌اند. بازطراحی Native-first اندروید در [PR #42](https://github.com/kian-irani/trader-apk-project/pull/42) در حال بازبینی است و هنوز داخل APK Preview منتشرشده نیست. CI روی Commit کد/تست معتبر موفق است، اما همگام‌سازی شاخه و QA گوشی واقعی باقی مانده‌اند. نسخه وب داده محلی مستقل دارد و همگام‌سازی خودکار بین وب و اندروید وجود ندارد.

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
| ورزش | کاتالوگ حرکت، برنامه هفتگی، ثبت تمرین قدرتی/هوازی، ذخیره‌سازی نسخه‌بندی‌شده و Backup/Restore؛ یادآور تمرین و QA دستگاه باز است |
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
| [نقش مخازن](docs/REPOSITORY_ROLES.md) | مرجع کد Android/Web، نسخه‌بندی و مرز پلتفرم‌ها |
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

منبع اصلی نسخه وب در پوشه [`web/`](web/) قرار دارد و از GitHub Pages همین مخزن منتشر می‌شود: https://kian-irani.github.io/trader-apk-project/. فایل‌های Android WebView از همین منبع همگام می‌شوند. داده‌های مرورگر و Android جدا هستند؛ برای انتقال از پشتیبان‌گیری/خروجی برنامه استفاده کنید. [مستندات وب](docs/WEB_PWA.md).


آخرین نسخه آزمایشی: [Trader Journal 0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1) · [دانلود مستقیم APK](https://github.com/kian-irani/trader-apk-project/releases/download/v0.7.0-preview.1/app-debug.apk).


## وضعیت بازطراحی بومی اندروید

بازطراحی Android-first شامل پوسته بومی، نوار ناوبری پنج‌گانه و خلاصه صفحات اصلی در [PR شماره ۴۲](https://github.com/kian-irani/trader-apk-project/pull/42) در حال بررسی است. چهار بررسی JavaScript، ساخت Debug اندروید، Web PWA و CodeQL روی commit کد/تست معتبر موفق‌اند؛ اما PR هنوز ادغام نشده است. بخشی از CRUD و صفحات ثانویه همچنان در WebView قرار دارند و تست نصب/تعامل روی گوشی واقعی باز است. برای این تغییر هنوز نسخه Preview جدیدی منتشر نشده است.


## وضعیت شاخه توسعه — PR شماره ۴۲

شاخه Native UX شامل راه‌اندازی اولیه مرحله‌ای و قابل ادامه، داشبورد کاملاً Native تنظیمات و مجوزهای اندروید، کنترل جداگانه مجوز Notification Listener و سوییچ Auto Journal متاتریدر، و واردکردن اختیاری خواب از Health Connect است. این قابلیت‌ها در سورس پیاده‌سازی شده‌اند، اما PR هنوز ادغام نشده و در APK منتشرشده قرار ندارند. اصلاح جدید مسیر بازشدن فرم خواب و تست‌های رگرسیون آن هنوز به CI مستقل روی آخرین Commit نیاز دارند. تست گوشی واقعی نیز باقی است.


## تنظیمات و راه‌اندازی اولیه (PR باز شماره ۴۲)

در شاخه توسعه، راه‌اندازی اولیه، تنظیمات Native، کنترل جداگانه مجوز اعلان MT5 و Auto Journal، و اتصال فقط‌خواندنی Health Connect برای خواب پیاده‌سازی شده‌اند. این تغییرات در PR باز شماره ۴۲ هستند و هنوز وارد APK منتشرشده نشده‌اند. اصلاح اخیر مسیر تنظیمات خواب و تست‌های رگرسیون آن به CI تازه روی آخرین Commit نیاز دارند؛ تست گوشی واقعی نیز باقی است.


## Unreleased — Health Connect sleep import (PR #42)

### Added
- Optional Health Connect integration using read-only `READ_SLEEP` access.
- User-triggered import of SleepSessionRecord entries from the last 30 days.
- Local source provenance, timestamp/offset retention, duplicate/overlap protection and manual-record conflict handling.
- Health Connect rationale and permission-management entry from Settings.

### Build and validation
- compileSdk raised to 36 for Health Connect client 1.1.0; targetSdk 34 and minSdk 26 remain unchanged.
- JavaScript `47631666994`, Android Debug `47631667060`, Web PWA `47631666985`, CodeQL `47631666980` — PASS on `0910a07d...`.
- Test artifact `15979394103`; device QA pending. No public Preview release.

### Limitations
- Import is explicit/user-triggered; no background sync.
- The current sleep model stores one primary session per app date; additional same-day sessions are reported as conflicts.
- Third-party health apps must sync their records into Health Connect first.


## روش‌های همگام‌سازی خواب (شاخه توسعه)

کاربر می‌تواند خواب را دستی وارد کند یا پس از اعطای READ_SLEEP، همگام‌سازی خودکار هنگام بازشدن/بازگشت برنامه را فعال کند. این همگام‌سازی فقط در حالت foreground و حداکثر روزی یک بار اجرا می‌شود؛ سرویس پس‌زمینه وجود ندارد. این قابلیت در PR باز شماره ۴۲ قرار دارد و هنوز در APK منتشرشده نیست. آخرین اصلاح مسیر فرم خواب نیازمند CI تازه و تست گوشی است.


### Native Settings dashboard (PR #42)
- Added fully native RTL Android Settings screen with live permission states and actionable controls for app notifications, MT5 Auto Journal and Health Connect.
- Kept HTML Settings fallback for Web/PWA.
- Fixed fresh-install onboarding visibility over Native Home and Native shell restoration on finish/skip.
- CI on `a74a2e689cc5454c83b0c389984139202897d3aa`: JS `47634124197`, Android `47634124189`, Web PWA `47634124208`, CodeQL `47634124188` — all PASS.
- Test artifact `15980692770`; device QA pending. No public Preview release.


### اصلاح مسیر فرم خواب در تنظیمات (PR باز شماره ۴۲)

مسیر «تنظیمات ← خواب» اصلاح شد تا پیش از پیمایش به فرم خواب، محتوای قابل ویرایش WebView واقعاً نمایش داده شود. مسیر قبلی WebView را پشت داشبورد Native مخفی نگه می‌داشت. تست‌های ایستا، مسیر ناوبری و اتصال کنترل‌های تاریخ، ساعت خواب/بیداری، یادآوری، کیفیت، یادداشت و ذخیره را بررسی می‌کنند. CI روی آخرین Commit و تست دستگاه هنوز لازم است.


## آخرین ممیزی و CI — 2026-12-06

گزارش کامل بررسی سورس، طراحی و UX در [docs/REPOSITORY_AUDIT_2026-12-06.md](docs/REPOSITORY_AUDIT_2026-12-06.md) ثبت شده است. آخرین HEAD ممیزی تمام بررسی‌های JavaScript، PWA، ساخت Android/JUnit و هر دو تحلیل CodeQL را با موفقیت گذرانده است. PR شماره ۴۲ هنوز باز و ادغام‌نشده است؛ APK فقط artifact تست است و انتشار عمومی نیست. تست گوشی واقعی باقی است. یک مورد P0 نیز باز است: ثبت خودکار MT5 باید opt-in باشد و خاموش‌کردن آن نباید صف اعلان‌های ذخیره‌شده را حذف کند (Issue #48).


## تکمیل واردسازی Health Connect — PR باز #42

در شاخه توسعه، واردسازی خواب همه صفحه‌های Health Connect را با سقف مشخص، timeout و امکان لغو می‌خواند. زمان شروع و پایان با offset واقعی همان رکورد محاسبه می‌شود و مدت واقعی خواب در تغییر ساعت تابستانی حفظ می‌شود. offset ناموجود رد می‌شود؛ رکوردهای قدیمی بدون offset حذف نمی‌شوند و با هشدار بازبینی زمان نمایش داده می‌شوند. شمارش واردشده، تکراری، متداخل و نامعتبر در تنظیمات Native و Web دیده می‌شود و اطلاعات دستی بازنویسی نمی‌شود. CI نهایی و تست Galaxy A53 باقی است؛ این تغییر هنوز در APK منتشرشده نیست.
