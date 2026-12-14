# ساختار مخزن

Root مخزن محل فایل‌های ضروری Build، ورودی‌های استاندارد GitHub و معرفی پروژه است؛ Plan، وضعیت و گزارش‌های اجرایی فقط در مسیرهای مشخص docs/ نگهداری می‌شوند.

## Root allowlist

| مسیر | مسئولیت |
|---|---|
| `.github/` | Workflowها، Templateها، Skillها و تنظیمات GitHub |
| `app/` | سورس Native Android، تست‌ها و Room schema snapshots |
| `gradle/`, `gradlew`, `gradlew.bat` | Gradle Wrapper |
| `build.gradle`, `app/build.gradle`, `settings.gradle`, `gradle.properties` | پیکربندی Gradle |
| `README.md`, `README.fa.md` | معرفی اصلی دوزبانه |
| `AGENTS.md` | تنها ورودی دستورالعمل Agent در Root |
| `LICENSE`, `SECURITY.md`, `PRIVACY.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md` | اسناد استاندارد قانونی/جامعه |
| `CHANGELOG.md`, `VERSION` | تاریخچه تغییرات و نسخه |
| `assets/` | Artworkهای استفاده‌شده در README |
| `docs/` | تمام مستندات محصول و مهندسی |
| `docs-site/` | صفحه معرفی/مستندات مستقل؛ بخشی از APK یا کلاینت محصول نیست |

## مرز Legacy

`docs/archive/legacy-web/` محل نگهداری تاریخی Web/PWA، آینه قدیمی Android assets و هر ۱۰ مجموعه تست JavaScript است. این محتوا از سورس APK حذف شده، در Runtime استفاده نمی‌شود و مسیر توسعه محصول نیست. تست‌ها فقط از Workflow مستقل و path-filtered آرشیو اجرا می‌شوند؛ هیچ کد یا قابلیت جدیدی در این آرشیو ساخته نشود.

## Taxonomy مستندات

- اسناد جاری مرجع در ریشه `docs/`: STATUS، PLAN، MASTER_ROADMAP، FEATURES، ARCHITECTURE، BUILD_AND_TEST، DESIGN_SYSTEM، PRODUCT_SCOPE و این فایل.
- `governance/`: دستورالعمل‌های Agent و سیاست‌های پروژه.
- `community/`: اطلاعات حمایت اختیاری.
- `releases/`: اطلاعیه‌ها و سوابق نسخه‌ها.
- `screenshots/`: تصاویر و شواهد با منشأ مشخص.
- `reports/`: گزارش پیشرفت taskها (`PROGRESS.md`)، ممیزی جاری (`DOCS-AUDIT.md`) و گزارش‌های بسته‌شدن فازها (`phases/`)؛ SHAهای task در PROGRESS و SHAهای commit فاز در گزارش همان فاز ثبت می‌شوند.
- سایر راهنماهای تخصصی تا زمان مهاجرت لینک‌محور در `docs/` باقی می‌مانند.

## قواعد

1. سند بلند، Plan، Roadmap، handoff یا سیاست جدید به Root اضافه نشود.
2. برای وضعیت جاری، سند موازی ساخته نشود؛ فقط `docs/STATUS.md` به‌روز شود.
3. Workflow اجرایی فقط در `.github/workflows/` نگهداری شود.
4. پاک‌سازی مستندات نباید سورس، تست یا Room schema history را حذف کند.
5. هر جابه‌جایی فایل نیازمند اصلاح تمام لینک‌ها و عبور Documentation Link Check است.
6. ساختار فعلی سورس را بدون refactor مصوب به ساختار چندماژولی فرضی تبدیل نکن.
