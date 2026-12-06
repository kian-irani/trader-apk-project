# یکپارچه‌سازی وب و Android

- مخزن مرجع محصول: `trader-apk-project`.
- منبع canonical رابط وب/PWA: `web/`.
- نسخه Android WebView در `app/src/main/assets/` آینه می‌شود.
- اسکریپت همگام‌سازی: `scripts/sync_web_to_android.py`.
- وب از GitHub Pages همین مخزن منتشر می‌شود: `https://kian-irani.github.io/trader-apk-project/`.
- داده مرورگر و Android مستقل است و همگام‌سازی ابری خودکار وجود ندارد.
- اعلان‌های ورزشی در پنجره معاملاتی نباید به صف آلارم Android اضافه شوند.
- مخزن قدیمی `Trader-j-p-w-L` تا تأیید انتشار جدید حذف نمی‌شود؛ سپس به صفحه انتقال/آرشیو تاریخی تبدیل خواهد شد.


## استقرار GitHub Pages — 2026-12-06

- Repository Pages source: GitHub Actions (تنظیم‌شده در Repository Settings توسط مالک مخزن).
- Deploy workflow: `.github/workflows/deploy-web.yml`؛ دیگر تلاش نمی‌کند Pages site را با `GITHUB_TOKEN` ایجاد/فعال کند.
- نتیجه: PASS — run `47586006365` روی main commit `0ae83ae29c440ab45f24de20d720bbfa22e0a5cd`.
- Pages artifact: `15960486807`؛ archive SHA-256: `6b71bb27a31247afd40f57301974436aee9d61ce6b870ef063a5b14b68405da5`.
- Artifact log confirms `index.html`, `manifest.webmanifest`, `sw.js`, `icon.svg` and the application JavaScript assets were packaged.
- Environment URL reported by Actions: https://kian-irani.github.io/trader-apk-project/.
- External HTTP fetch of the deployed URL remains pending independent browser verification; successful Actions deployment is not represented as a successful device/offline QA test.


## اصلاح سربرگ‌های تکراری — PR مستقل

- زیرصفحه «گزارش» اکنون «آمار» نام دارد و عنوان گروه اصلی «گزارش» حفظ شده است.
- H2 صفحه گزارش به «خلاصه عملکرد» و H2 تحلیل به «تحلیل معاملات» تغییر کرده‌اند؛ شناسه‌ها و handlerها ثابت مانده‌اند.
- Service Worker از cache version lta-web-v2 به lta-web-v3 ارتقا یافته تا markup قبلی در نصب‌های PWA باقی نماند.
- اصلاح در شاخه fix/web-nav-duplicate-labels انجام شده؛ تا ادغام PR و Deploy موفق، main و وب عمومی همچنان نسخه قبلی‌اند.
- تست‌های رگرسیون به tests/static-assets.js افزوده شده‌اند؛ اجرای CI روی PR و تأیید Pages هنوز pending است.

