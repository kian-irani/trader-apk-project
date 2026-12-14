# گزارش وضعیت مخزن — 2026-12-15

## محدوده ممیزی
این گزارش وضعیت قابل‌مشاهدهٔ GitHub در زمان ممیزی را ثبت می‌کند. SHA و شناسهٔ اجرا فقط در این گزارش مجازند. ممیزی فقط‌خواندنی بود؛ هیچ branch، tag، fork یا ref جدیدی ساخته نشد و هیچ tagی حذف نشد.

## شاخه، default و HEAD
- مخزن: `kian-irani/trader-apk-project`.
- Default branch: `main`.
- فهرست رسمی branchها دقیقاً یک مورد دارد: `main` با tip برابر `faa54ea8072f2d76534c68246010159fcd93f7f3`.
- شیء branch مقدار `protected=false` برگرداند. خواندن endpoint حفاظت شاخه با خطای HTTP 403 رد شد؛ جزئیات آن در Needs-User آمده است.
- HEAD فعلی: `faa54ea8072f2d76534c68246010159fcd93f7f3` — commit «Delete dependabot.yml»، ثبت‌شده در 2026-12-14T21:32:41Z.

## CI روی HEAD دقیق
- `Android Debug + Room schema`: **success** روی `faa54ea8072f2d76534c68246010159fcd93f7f3`؛ workflow run `49398151679`، job `152040840413`.
- `Safe topic branch cleanup`: **success** روی همان SHA؛ run `49398151174`، job `152040281621`.
- لاگ پاک‌سازی: `Deleted 0; preserved 1`؛ تنها branch دیده‌شده و حفظ‌شده `main` بود.
- نتیجهٔ سبز CI فقط به همین SHAها نسبت داده می‌شود؛ از آن نتیجه برای device QA یا release ادعایی نمی‌شود.

## بررسی پیوستگی PROGRESS
- آخرین SHA ثبت‌شده در `docs/reports/PROGRESS.md`: `8bb6ff08c3f64670bce1cc2b15d7151db3e52318`.
- مقایسهٔ GitHub نشان داد این commit ancestor واقعی HEAD است: وضعیت `ahead`، تعداد ۷ commit جلوتر و صفر commit عقب‌تر.
- بنابراین سابقهٔ سبز قبلی از تاریخچه حذف نشده و main ادامهٔ همان زنجیره است.

## Pull Requestها
- فهرست کامل REST با `state=all` و صفحات ۱ تا ۵ (۱۰۰، ۱۰۰، ۱۰۰، ۱۰۰ و ۱۹ مورد) جمعاً **۴۱۹ PR** برگرداند؛ صفحهٔ ۶ خالی بود.
- هر ۴۱۹ مورد بسته‌اند؛ ۰ مورد باز و ۰ مورد بدون `head.sha` مشاهده شد.
- PR #434 بسته، draft و merge‌نشده است. head branch آن `feat/trading-profiles-risk-sizing-20261214` و head SHA آن `2e3a5e84be14204bc6246bdb5343ca93812e08de` است. این commit از API با SHA مستقیم قابل بازیابی است؛ بسته‌شدن PR به معنی merge یا از دست‌رفتن commit نیست.

## تگ‌ها و manifest پاک‌سازی
- تعداد refهای `archive/*`: **۱۱۶**. این ممیزی هیچ tagی نساخت یا حذف نکرد.
- `docs/archive/branch-cleanup-candidates.txt` فقط سه خط comment دارد و هیچ نام branch فعالی در manifest نیست.
- اجرای Safe topic branch cleanup روی HEAD فعلی، صفر حذف و یک حفظ (main) ثبت کرده است.
- این گزارش هیچ ref قدیمی را احیا نمی‌کند؛ بازیابی فقط از commit SHA و port کردن تغییرات به main انجام می‌شود.

## Dependabot
- `.github/dependabot.yml` با پاسخ GitHub API برابر HTTP 404 / Not Found غایب است.
- D15 در Operating Manual می‌گوید Dependabot غیرفعال است و dependency/toolchain changes باید PLAN task باشند.
- وجود یا نبود config فایل، به‌تنهایی وضعیت live گزینه‌های Dependabot alerts و security updates در GitHub Settings را اثبات نمی‌کند؛ مستند تنظیمات نیز آن گزینه‌ها را خارج از دسترسی integration و unverified توصیف می‌کند.

## Room schema
- منبع `app/src/main/java/ir/trader/journal/data/local/RoomStorage.kt` مقدار `TraderDatabase.SCHEMA_VERSION = 15` را تعریف می‌کند.
- snapshotهای committed در `app/schemas/ir.trader.journal.data.local.TraderDatabase/` شامل نسخه‌های ۱ تا ۱۵ هستند؛ بالاترین snapshot برابر ۱۵ و با source برابر است.
- `.github/workflows/room-schema-autorecord.yml` موجود و recorder فعال است؛ آخرین اجرای مشاهده‌شده success روی SHA `dcfab34e6a9723f3471f2688eff8f228c7e36afe`، run `49369072604` بود.
- `.github/workflows/room-schema-record.yml` باقی مانده اما محتوا آن را retired و manual-only معرفی می‌کند؛ اجرای مستقلی برای آن در ۳۰۰ run اخیرِ بررسی‌شده پیدا نشد. recorder اصلی همان autorecord است.

## Workflowهایی که پس از حذف branchها بررسی شدند
| فایل | آخرین نتیجهٔ مشاهده‌شده | SHA اجرا |
|---|---|---|
| `delete-merged-topic-branch.yml` | Safe topic branch cleanup — success، run `49398151174` | `faa54ea8072f2d76534c68246010159fcd93f7f3` |
| `legacy-archive-validation.yml` | Legacy archive regression — success، run `49258895946` | `c0e090c15badd278df7f3d7742b468509ce91854` |
| `pages.yml` | Deploy project landing page — success، run `49208138116` | `bdd8d3e6435ceaa4f0fd34fa54c7232f8658eebc` |
| `room-schema-record.yml` | retired / manual-only؛ در ۳۰۰ run اخیر، runی دیده نشد | unverified |
| `room-schema-autorecord.yml` | Record Room schema snapshots — success، run `49369072604` | `dcfab34e6a9723f3471f2688eff8f228c7e36afe` |

سه workflow اول روی رویدادهای main یا pathهای main اجرا می‌شوند؛ لاگ‌های مشاهده‌شده شکست ناشی از حذف branch نشان نمی‌دهند. Pages و Legacy لزوماً با هر commit اجرا نمی‌شوند، چون path filter دارند. Room recorder فعال نیز صریحاً فقط main را دنبال می‌کند.

## اسناد مالک‌مدیریت‌شده
- `AGENTS.md` مدل main-only، عدم ساخت ref و خاموش بودن Dependabot را در قواعد اجرایی منعکس می‌کند.
- `docs/governance/OPERATING_MANUAL.md` تصمیم‌های D14/D15 و ماتریس به‌روزرسانی اسناد در بخش ۷ را نگه می‌دارد.
- `docs/REPO-SETTINGS.md` حذف branchها، manifest خالی و D15 را شرح می‌دهد و تنظیمات live را صریحاً unverified می‌داند.
- `docs/REPOSITORY_PROFILE.md` main را default و تنها branch معرفی می‌کند.
- manifest پاک‌سازی comment-only و خالی است.
- این پنج فایل مالک‌مدیریت‌شده در این ممیزی بازنویسی نشدند؛ تغییر لازم برای واقعی‌بودن وضعیت در فایل‌های گزارش/برنامه انجام می‌شود.

## محدودیت اعتبارسنجی محلی
در این نشست clone محلی، Gradle یا Android SDK در دسترس نبود؛ validatorهای محلی اجرا نشدند. CI دقیق GitHub مرجع اجرای build/test است.

## Needs-User
- GitHub branch-protection settings: درخواست `GET /repos/kian-irani/trader-apk-project/branches/main/protection` با خطای دقیق HTTP 403 برگشت: `Resource not accessible by integration`. مقدار `protected=false` در branch list، جایگزین بررسی جزئیات ruleset/protection نیست.
- وضعیت live گزینه‌های Dependabot alerts/security updates نیز از مستندات فعلی integration قابل‌تأیید نیست و باید به‌عنوان GitHub Settings / unverified باقی بماند.
- Galaxy A53 device QA در این ممیزی انجام نشده است.
