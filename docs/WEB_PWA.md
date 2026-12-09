> **وضعیت فعلی:** اپلیکیشن Android اکنون Native Kotlin/Jetpack Compose است. WebView، JavaScript Bridge و آینه‌سازی assetهای وب در Android Runtime حذف شده‌اند (PR #156). این سند فقط سابقهٔ طراحی/انتشار وب و PWA را نگه می‌دارد؛ دستورهای آن را معماری یا مسیر فعال توسعهٔ اپ Android تلقی نکنید.

# Web/PWA — آرشیو تاریخی (خارج از مسیر توسعه Android)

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
- نتیجه: PASS — run `47592366686` روی main commit `7a7590387cdd3f672871c6d49fe70beaed7a71c0`؛ این اجرا پس از ادغام PR #40 انجام شد.
- Pages artifact: `15960486807`؛ archive SHA-256: `6b71bb27a31247afd40f57301974436aee9d61ce6b870ef063a5b14b68405da5`.
- Artifact log confirms `index.html`, `manifest.webmanifest`, `sw.js`, `icon.svg` and the application JavaScript assets were packaged.
- Environment URL reported by Actions: https://kian-irani.github.io/trader-apk-project/.
- External HTTP fetch of the deployed URL remains pending independent browser verification; successful Actions deployment is not represented as a successful device/offline QA test.


## اصلاح سربرگ‌های تکراری — همگام با PR #40

- زیرصفحه Reports به «آمار» تغییر کرد و گروه والد «گزارش» حفظ شد.
- H2ها به «خلاصه عملکرد» و «تحلیل معاملات» تغییر کردند.
- در شاخه Backup/Restore، تغییرات PR #40 روی canonical و mirror اعمال شدند؛ cache از v3 به v4 ارتقا یافت تا backup.js و workout-store.js هم حفظ شوند.
- PR #39 اکنون این اصلاح را نیز در خود دارد؛ CI روی head همگام‌شده باید پیش از ادغام بررسی شود.
- Deploy Pages روی main برای SHA 7a7590387cdd3f672871c6d49fe70beaed7a71c0 موفق است؛ HTTP مستقل هنوز pending است.

