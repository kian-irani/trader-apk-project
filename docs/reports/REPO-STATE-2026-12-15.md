# گزارش وضعیت مخزن — 2026-12-15

## محدوده و روش
این گزارش وضعیت قابل‌مشاهدهٔ GitHub را در baseline زیر ثبت می‌کند. SHAها و شناسه‌های workflow فقط در این گزارش مجازند. ممیزی read-only بود؛ هیچ branch، tag، fork یا ref تازه‌ای ساخته نشد و هیچ تگی حذف نشد.

## شاخه، default branch و HEAD
- مخزن: `kian-irani/trader-apk-project`.
- Default branch: `main`.
- فهرست رسمی branchها دقیقاً یک مورد دارد: `main` با tip برابر `a7cb685a8ffe715d22f9a8906ea06834941bce6b`.
- branch object مقدار `protected=false` برگرداند. خواندن protection endpoint جداگانه با HTTP 403 رد شد؛ مقدار branch object اثبات جزئیات حفاظت نیست.
- HEAD ممیزی‌شده: `a7cb685a8ffe715d22f9a8906ea06834941bce6b` — `docs: align MT5 backup guide with codec v12 (PLAN M3-M4)`.

## CI روی HEAD دقیق
- `Android Debug + Room schema`: **success** روی SHA بالا؛ run `49415323990`، job `152101236499`.
- Stepهای documentation consistency، fast unit/safety tests و Debug assembly، Room snapshot validation و upload snapshotها همگی success بودند.
- `Safe topic branch cleanup`: **success** روی همان SHA؛ run `49415324026`، job `152101237569`.
- لاگ cleanup: `Deleted 0; preserved 1`؛ تنها branch مشاهده‌شده و حفظ‌شده `main` بود.
- CI دقیق فقط build/test روی همان SHA را اثبات می‌کند؛ device QA، انتشار یا production signing را اثبات نمی‌کند.

## پیوستگی PROGRESS
- آخرین SHA ثبت‌شده در ردیف task قبلی `docs/reports/PROGRESS.md`: `cc49543a3ecef323dcade3d8452cc82bf8e4d735`.
- GitHub compare برای آن SHA تا HEAD این گزارش وضعیت `ahead`، دو commit جلوتر و صفر commit عقب‌تر را برگرداند.
- بنابراین آخرین baseline ثبت‌شده در PROGRESS ancestor واقعی main است.

## Pull Request inventory
- REST API با `state=all` و صفحات ۱ تا ۵ (۱۰۰، ۱۰۰، ۱۰۰، ۱۰۰ و ۱۹ مورد) جمعاً **۴۱۹ PR** برگرداند.
- هر ۴۱۹ مورد بسته‌اند؛ ۰ مورد باز و ۰ مورد بدون `head.sha` مشاهده شد.
- #434 بسته، draft و merge‌نشده است؛ head آن `feat/trading-profiles-risk-sizing-20261214` با SHA `2e3a5e84be14204bc6246bdb5343ca93812e08de` است. head commit با SHA مستقیم قابل دریافت است؛ بسته‌شدن PR به معنی merge یا از دست‌رفتن commit نیست.

## تگ‌ها، manifest و بازیابی C2
- تعداد refهای `archive/*`: **۱۱۶**. این ممیزی هیچ tagی نساخت یا حذف نکرد.
- `docs/archive/branch-cleanup-candidates.txt` فقط comment دارد؛ هیچ نام branch فعالی در manifest وجود ندارد.
- هر شش tip در بخش Post-deletion recovery از `docs/reports/BRANCH-REVIEW.md` با SHA مستقیم fetch شدند:
  - O1 app-lock: `4851fc6d6250f140c1bd3c55bbbd7c89b9fb10bc`
  - N1–N3: `dbaeed8ea67965a4e496e72d85a177f4f0f1a967`
  - DailyTimeline: `a7c4114631a77212c44fa6bbc2520e634a6d9bb5`
  - legacy backup fixture: `344e93b58f4b962deadec10647252f04e4fd4b1e`
  - Trade Edit Slice C: `33a0649e2b93686cf5598449ad357843766dde5e`
  - trading profiles / #434: `2e3a5e84be14204bc6246bdb5343ca93812e08de`
- هیچ شاخه‌ای از این tipها بازسازی نشد. فقط acceptanceهای PLAN به‌صورت تغییرهای کوچک روی main بازاستخراج می‌شوند.

## Dependabot
- فایل `.github/dependabot.yml` در main وجود ندارد؛ GitHub contents endpoint پاسخ 404 / Not Found داد.
- D15 در DECISIONS و Operating Manual ثبت است: Dependabot غیرفعال و تغییر dependency/toolchain فقط task صریح PLAN است.
- فایل غایب به‌تنهایی وضعیت live گزینه‌های alerts/security updates را ثابت نمی‌کند؛ REPO-SETTINGS آن toggleها را خارج از دسترسی integration و unverified توصیف می‌کند.

## Room و backup
- `app/src/main/java/ir/trader/journal/data/local/RoomStorage.kt` مقدار `TraderDatabase.SCHEMA_VERSION = 15` دارد.
- snapshotهای committed در `app/schemas/ir.trader.journal.data.local.TraderDatabase/` دقیقاً نسخه‌های ۱ تا ۱۵ را شامل می‌شوند؛ بالاترین snapshot ۱۵ و برابر source است.
- `.github/workflows/room-schema-autorecord.yml` موجود و recorder فعال است؛ آخرین اجرای مشاهده‌شده success روی SHA `dcfab34e6a9723f3471f2688eff8f228c7e36afe`، run `49369072604`، job `151936661065` بود.
- `.github/workflows/room-schema-record.yml` باقی مانده اما retired و manual-only است؛ در ۳۰۰ run اخیرِ بررسی‌شده اجرای مستقلی برای آن دیده نشد.
- سورس full-app backup codec نسخهٔ ۱۲ است و decode نسخه‌های قدیمی v1 تا v11 را حفظ می‌کند. Restore/resilience tests و build روی exact main SHA این گزارش سبز هستند.

## Workflowهای وابسته به main پس از حذف branchها
| فایل | آخرین نتیجهٔ مشاهده‌شده | SHA اجرا |
|---|---|---|
| `delete-merged-topic-branch.yml` | Safe topic branch cleanup — success، run `49415324026` | `a7cb685a8ffe715d22f9a8906ea06834941bce6b` |
| `legacy-archive-validation.yml` | Legacy archive regression — success، run `49388829796`؛ event برابر pull_request | `1276769fb9674ade4a322fc9262831fc591516b3` |
| `pages.yml` | Deploy project landing page — success، run `49208138116` | `bdd8d3e6435ceaa4f0fd34fa54c7232f8658eebc` |
| `room-schema-record.yml` | retired / manual-only؛ در ۳۰۰ run اخیر، runی مشاهده نشد | unverified |
| `room-schema-autorecord.yml` | Record Room schema snapshots — success، run `49369072604` | `dcfab34e6a9723f3471f2688eff8f228c7e36afe` |

- Legacy archive regression یک اجرای push قبلی نیز success داشت؛ Pages به دلیل path filter لزوماً با هر commit اجرا نمی‌شود.
- cleanup روی SHA جاری main فقط main را preserve کرد. در workflowهای بررسی‌شده شکست ناشی از حذف branch مشاهده نشد.

## اسناد مالک‌مدیریت‌شده
- `AGENTS.md` سیاست main-only و D15 را منعکس می‌کند؛ D14 و D15 با عبارت دقیق در Operating Manual و DECISIONS هستند.
- Operating Manual بخش ۷ ماتریس مستندسازی task/phase و بخش ۹ تصمیم‌های D14/D15 را دارد.
- REPO-SETTINGS و REPOSITORY_PROFILE main را canonical/default می‌دانند؛ تنظیمات live GitHub را به‌عنوان owner/admin scope مشخص می‌کنند.
- manifest پاک‌سازی comment-only است. فایل‌های مالک‌مدیریت‌شده در این ممیزی بازنویسی نشدند.

## محدودیت اعتبارسنجی محلی
در این نشست clone محلی، Gradle یا Android SDK موجود نبود؛ validatorهای محلی اجرا نشدند. CI دقیق GitHub مرجع اجرای build/test است.

## Needs-User
- GitHub Settings: ruleset `Allow`، ID `28878097`، با `enforcement=disabled` و `rules=[]` مشاهده شد. درخواست `GET /repos/kian-irani/trader-apk-project/branches/main/protection` با خطای دقیق HTTP 403 برگشت: `Resource not accessible by integration`. فعال‌بودن حفاظت main تأیید نشده است.
- وضعیت live گزینه‌های Dependabot alerts/security updates از integration قابل خواندن نیست و unverified باقی می‌ماند.
- Galaxy A53 physical-device QA انجام نشده است.
