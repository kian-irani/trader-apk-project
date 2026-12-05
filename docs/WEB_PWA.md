# یکپارچه‌سازی وب و Android

- مخزن مرجع محصول: `trader-apk-project`.
- منبع canonical رابط وب/PWA: `web/`.
- نسخه Android WebView در `app/src/main/assets/` آینه می‌شود.
- اسکریپت همگام‌سازی: `scripts/sync_web_to_android.py`.
- وب از GitHub Pages همین مخزن منتشر می‌شود: `https://kian-irani.github.io/trader-apk-project/`.
- داده مرورگر و Android مستقل است و همگام‌سازی ابری خودکار وجود ندارد.
- اعلان‌های ورزشی در پنجره معاملاتی نباید به صف آلارم Android اضافه شوند.
- مخزن قدیمی `Trader-j-p-w-L` تا تأیید انتشار جدید حذف نمی‌شود؛ سپس به صفحه انتقال/آرشیو تاریخی تبدیل خواهد شد.


## پیش‌نیاز انتشار اولیه

GitHub Pages باید یک‌بار از تنظیمات مخزن فعال شود:

1. وارد Repository Settings شوید.
2. بخش Pages را باز کنید.
3. در Build and deployment، مقدار Source را روی GitHub Actions قرار دهید.
4. پس از ذخیره، Workflow با push بعدی یا اجرای دستی قابل استفاده است.

**دلیل:** ساخت اولیه Pages یک عملیات مدیریتی مخزن است و `GITHUB_TOKEN` اجازه ایجاد آن را ندارد. `enablement: true` با همین توکن خطای `Resource not accessible by integration` می‌دهد. برای این پروژه، فعال‌سازی یک‌باره از تنظیمات امن‌تر از افزودن PAT یا توکن مدیریتی است.

آخرین اجرای ناموفق: [Deploy Web PWA #1](https://github.com/kian-irani/trader-apk-project/actions/runs/47581287425). در آن اجرا، اعتبارسنجی همگام‌سازی ۱۱ فایل و JavaScript syntax موفق بود؛ فقط آماده‌سازی Pages شکست خورد.
