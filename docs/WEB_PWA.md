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

- GitHub Pages برای این مخزن در Workflow فعال است؛ Deploy روی main پس از PR #40 با run 47592366686 موفق شد. بررسی مستقل HTTP/مرورگر و دریافت manifest/Service Worker هنوز pending است.
- PR #40 ادغام شده است: گروه اصلی «گزارش»، زیرصفحه «آمار»، H2 «خلاصه عملکرد» و H2 «تحلیل معاملات» هستند. Deploy Pages نیز PASS شده است.
- در PR #33، web/index.html منبع canonical است و app/src/main/assets/index.html با آن mirror شده؛ Service Worker نیز باید همگام بماند.
- وب و Android ذخیره‌سازی محلی مستقل دارند. در شاخه PR #33، Home/Trading/Reports از snapshotهای فقط‌خواندنی استفاده می‌کنند؛ Planner/Checklist کنترل بومی دارند اما نوشتن را از طریق handlerهای موجود WebView انجام می‌دهند. هیچ storage مستقل Native یا همگام‌سازی ابری ایجاد نشده است.


## Native interaction boundary — 2026-12-06

- Native Planner completion از طریق TraderApp.setPlannerDone و کلیدهای موجود rtd/rtst همان روز انجام می‌شود.
- Native Checklist completion از طریق TraderApp.setChecklistItem و handler موجود checkbox انجام می‌شود.
- هر دو مسیر از WebView/localStorage موجود استفاده می‌کنند؛ این قابلیت‌ها در مرورگر عادی بدون Native bridge اجرا نمی‌شوند و رفتار وب فعلی را تغییر نمی‌دهند.
- شاخه PR #33 هنوز باید با main و PR #39 (Backup/Restore) همگام شود؛ تا آن زمان mirror و cache version شاخه Native ممکن است از main عقب باشد.
- CI روی head فعلی PR #33 و Device QA هنوز pending است.

