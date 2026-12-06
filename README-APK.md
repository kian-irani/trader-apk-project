# Android APK — وضعیت انتشار و راهنمای نسخه‌های قدیمی

> **هشدار وضعیت:** هنوز Native Preview منتشر نشده است. آخرین APK منتشرشده، نسخه قدیمی Hybrid/WebView است و محصول Native هدف پروژه محسوب نمی‌شود.

## وضعیت نسخه فعلی

آخرین انتشار به‌ترتیب زمان انتشار:

- Tag: [v0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1)
- نوع: Android Debug APK بدون امضای Production؛ فقط برای Preview/آزمایش
- Commit مبنا: d11871ef8f12ff9371f183b0a95b5f8a0d41be68
- Workflow: 47593235668
- Artifact: 15963113462
- SHA-256: 5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a

این نسخه پیش از بازطراحی جامع Native ساخته شده است. نصب آن به‌معنای دریافت اپلیکیشن Native نیست.

## محدودیت‌های مهم

- این APK برای استفاده عملیاتی یا معاملات زنده توصیه نمی‌شود.
- مسیر Auto Journal و دسترسی Notification Listener در نسخه Legacy هنوز معیارهای حریم خصوصی و QA نهایی محصول Native را طی نکرده‌اند؛ برای این Preview دسترسی Notification Listener متاتریدر را فعال نکن.
- PR #42 اصلاحات opt-in و حفاظت از صف را در شاخه‌ای ادغام‌نشده دارد؛ این اصلاحات داخل انتشار v0.7.0-preview.1 نیستند.
- داده‌های نسخه Legacy بر پایه WebView و ذخیره‌سازی محلی قدیمی‌اند. مهاجرت آن‌ها به معماری Native در محدوده محصول جدید نیست.
- APK Debug بدون امضای Production است؛ نصب روی نسخه‌ای با امضای متفاوت ممکن است به حذف نسخه قبلی نیاز داشته باشد. حذف برنامه می‌تواند داده محلی همان نصب را پاک کند.
- هیچ APK امضاشده Production یا Native Release Candidate از این وضعیت نتیجه‌گیری نمی‌شود.

## نصب فقط برای آزمایش نسخه Legacy

اگر با آگاهی از محدودیت‌ها قصد آزمایش نسخه قدیمی را داری:

1. از صفحه [GitHub Release v0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1) فایل app-debug.apk را دریافت کن.
2. SHA-256 فایل را با مقدار بالا تطبیق بده. در Linux/macOS از فرمان sha256sum app-debug.apk و در Windows از فرمان certutil -hashfile app-debug.apk SHA256 استفاده کن.
3. فایل را به گوشی Android منتقل و نصب کن؛ در صورت نیاز اجازه نصب از همان منبع را در تنظیمات Android فعال کن.
4. این نسخه را برای Auto Journal، ثبت خودکار معامله یا استفاده زنده به‌کار نبر و دسترسی Notification Listener متاتریدر را فعال نکن.

## مسیر انتشار Native

نسخه Native پس از تکمیل PHASE 29، تست‌های لازم، CI سبز روی SHA نهایی، QA دستگاه و انتشار Preview مستقل ارائه خواهد شد. تا آن زمان، لینک Releaseهای موجود فقط آرشیو نسخه‌های Legacy است.

## ساخت و انتشار توسعه

- مخزن و GitHub Actions مرجع ساخت هستند؛ مخزن جدید نساز و فایل‌های سورس را روی main آپلود نکن.
- Debug Build از مسیر CI و بدون Secret امضای Production ساخته می‌شود.
- امضای Production فقط از Workflow کنترل‌شده و Secretهای امن GitHub Actions انجام می‌شود.
- هیچ Keystore، رمز یا Token را Commit یا در Issue/Log منتشر نکن.
