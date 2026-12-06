# راهنمای ساخت APK — منسوخ

> **این سند تاریخی و منسوخ است.** دستورهای ساخت مخزن جدید، آپلود مستقیم روی `main`، فایل `signing-key (private).txt` و ساخت قدیمی APK دیگر روش پشتیبانی‌شده پروژه نیستند. فایل کلید یا رمز را هرگز در مخزن قرار ندهید.

## روش فعلی

1. برای دریافت نسخه آزمایشی موجود، از [صفحه GitHub Releases](https://github.com/kian-irani/trader-apk-project/releases) استفاده کنید. APKهای Preview از نوع Debug و بدون امضای Production هستند.
2. برای ساخت Debug APK، از Workflow [Trader APK Build](https://github.com/kian-irani/trader-apk-project/actions/workflows/android-build.yml) استفاده کنید؛ این مسیر به Secret امضا وابسته نیست.
3. نسخه Production امضاشده فقط از Workflow کنترل‌شده [Build APK](https://github.com/kian-irani/trader-apk-project/actions/workflows/build.yml) و GitHub Actions Secrets امن ساخته می‌شود.
4. پیش از نصب روی نسخه قبلی، از داده‌ها Backup بگیرید. Android و Web ذخیره‌سازی محلی جداگانه دارند؛ همگام‌سازی ابری وجود ندارد.
5. برای نصب، مجوزها و آزمون‌های پس از نصب به [راهنمای اصلی](README.md) و [Build & Test](docs/BUILD_AND_TEST.md) مراجعه کنید.

## محدودیت‌ها

- APKهای Debug/Preview امضای Production ندارند و برای تست هستند.
- ساخت موفق CI جایگزین تست نصب/ارتقا، حفظ داده، اعلان‌ها و تعامل روی گوشی واقعی نیست.
- برنامه سفارش یا پوزیشن MT5 را باز، بسته یا ویرایش نمی‌کند.
