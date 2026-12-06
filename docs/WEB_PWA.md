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


## وضعیت نهایی Phase 07 و Native branch — 2026-12-06
- PR #38 WorkoutStore و PR #39 Backup/Restore ادغام شده‌اند.
- PR #40 اصلاح سربرگ‌ها ادغام شده؛ Deploy Pages روی main با run 47593215606 موفق است و Web PWA Validation run 47593215623 نیز PASS است.
- main از workout-store.js، workout-ui.js و backup.js استفاده می‌کند؛ mirror Android و Service Worker باید این سه فایل را نگه دارند.
- Native branch پس از ادغام main از cache version lta-web-v5 استفاده می‌کند؛ CI و Device QA برای PR #33 همچنان pending هستند.

## وضعیت mirror پس از merge main در شاخه Native — 2026-12-06

- شاخه Native اکنون WorkoutStore، Workout UI و Backup/Restore ادغام‌شده را نیز دارد.
- Service Worker در شاخه Native روی lta-web-v5 است و فایل‌های workout-store.js، workout-ui.js و backup.js را cache می‌کند.
- web/index.html و app/src/main/assets/index.html برابرند؛ web/sw.js و app/src/main/assets/sw.js نیز برابرند.
- main با lta-web-v4 منتشر شده؛ ارتقای v5 در PR #33 است و تا ادغام PR #33 روی وب عمومی اعمال نمی‌شود.
- CI روی head جدید PR #33 و Device QA هنوز pending هستند.


## Locale-safe Native trade input — 2026-12-06
- NativeNumberParser ورودی فارسی/عربی، اعشار عربی، جداکننده هزارگان، فاصله و منفی Unicode را normalize می‌کند.
- تست JUnit این parser در Android build اجرا می‌شود؛ Preview Release نیز پیش از APK، تست‌های Android و هر ۱۰ suite جاوااسکریپت را اجرا می‌کند.
- نسخه Native branch هنوز باید پس از merge main با CI نهایی و Device QA بررسی شود.
