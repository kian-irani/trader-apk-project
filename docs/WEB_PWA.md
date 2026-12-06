# یکپارچه‌سازی وب و Android

- مخزن مرجع محصول: `trader-apk-project`.
- منبع canonical رابط وب/PWA: `web/`.
- نسخه Android WebView در `app/src/main/assets/` آینه می‌شود.
- اسکریپت همگام‌سازی: `scripts/sync_web_to_android.py`.
- وب از GitHub Pages همین مخزن منتشر می‌شود: `https://kian-irani.github.io/trader-apk-project/`.
- داده مرورگر و Android مستقل است و همگام‌سازی ابری خودکار وجود ندارد.
- اعلان‌های ورزشی در پنجره معاملاتی نباید به صف آلارم Android اضافه شوند.
- مخزن قدیمی `Trader-j-p-w-L` تا تأیید انتشار جدید حذف نمی‌شود؛ سپس به صفحه انتقال/آرشیو تاریخی تبدیل خواهد شد.


## وضعیت انتشار و ناوبری — 2026-12-06

- GitHub Pages برای این مخزن در Workflow فعال است، اما آخرین Deploy روی main با run 47581287425 در configure-pages شکست خورد؛ Pages site lookup مقدار Not Found داد و مجوز ایجاد سایت در Integration رد شد. بنابراین URL عمومی فعلاً تأییدشده/قابل تحویل نیست.
- main هنوز برچسب «گزارش» را هم در سطح گروه اصلی و هم زیرصفحه گزارش نشان می‌دهد. شاخه PR #33 برچسب زیرصفحه را به «آمار» تغییر داده و headingهای گزارش/تحلیل را تفکیک کرده است؛ این اصلاح تا ادغام و Deploy موفق به وب عمومی منتقل نمی‌شود.
- در PR #33، web/index.html منبع canonical است و app/src/main/assets/index.html با آن mirror شده؛ Service Worker نیز باید همگام بماند.
- وب و Android ذخیره‌سازی محلی مستقل دارند. Native dashboardها از snapshotهای فقط‌خواندنی استفاده می‌کنند و هیچ همگام‌سازی ابری یا نوشتن داده از Bridge ایجاد نمی‌کنند.

