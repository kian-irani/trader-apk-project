# وضعیت فعلی پروژه

آخرین بازبینی مستندات: 2026-12-06

## خلاصه

مخزن در حال حاضر یک اپ اندرویدی ژورنال تریدر با رابط WebView، پردازش اعلان‌های MT5 و ابزارهای برنامه روزانه/یادآور است. چشم‌انداز توسعه، گسترش آن به **دستیار یکپارچه زندگی و ترید** است.

## آنچه در کد دیده شده

- app/src/main/assets/index.html اکنون حدود ۷۸ کیلوبایت است؛ رابط و بخش زیادی از منطق هنوز در یک فایل قرار گرفته‌اند.
- CSS فعلی از تم تاریک Navy/Charcoal، Accent فیروزه‌ای Teal/Emerald، override روشن، فونت Vazirmatn، عرض حداکثر ۷۶۰ پیکسل و کنترل‌های حداقل ۴۴ پیکسلی استفاده می‌کند.
- ساختار محتوایی ۹ بخش دارد؛ ناوبری اصلی ۵ مقصد دارد و زیرصفحه‌ها شامل خانه، برنامه/عادت‌ها، چک‌لیست، ترید و گزارش هستند.
- رابط فعلی در داشبورد ساعت تهران، پنجره‌های بازار، برنامه روزانه، چک‌لیست و روند روز را نمایش می‌دهد.
- پارسر اعلان MT5 در app/src/main/assets/mt.js قرار دارد و به‌صورت توابع مستقل JavaScript نوشته شده است.
- توابع خالص خلاصه داشبورد و انتخاب فعالیت بعدی در app/src/main/assets/dashboard.js قرار دارند و tests/dashboard.js آن‌ها را پوشش می‌دهد.
- تست پارسر در tests/mt.js اجرا می‌شود و سناریوهایی از جمله ورود/خروج، اصلاح SL/TP، خروج جزئی، رویداد تکراری، رویداد بدون ورود متناظر و قالب ناشناخته را پوشش می‌دهد.
- پوسته اندروید و پل WebView در MainActivity.java است.
- دریافت اعلان‌ها در MtListener.java و یادآورها در Alarms.java مدیریت می‌شوند.
- رابط از پل Native برای خواندن صف اعلان‌ها، تنظیم آلارم، دسترسی‌های اندروید و ذخیره فایل استفاده می‌کند.
- مستندات Master Roadmap اکنون در docs/MASTER_ROADMAP.md قرار دارد و وضعیت تسک‌ها در docs/PLAN.md دنبال می‌شود.

## وضعیت CI مشاهده‌شده

PR #18 و #19 در `main` ادغام شده‌اند؛ آخرین merge commit برابر `ac709595a175d955ac0b2a97c547c1a7768d84fa` است. JavaScript Tests در run `47573954309` و Android Debug APK در run `47573954214` هر دو موفق شدند. Release امضاشده از Push عادی جدا شده و فقط دستی اجرا می‌شود.

سه Workflow مستقل تعریف شده‌اند:
1. `.github/workflows/javascript-tests.yml`: تست‌های MT5، Dashboard، Planner، Sleep، Habits و Workouts روی Push و Pull Request.
2. `.github/workflows/android-build.yml`: ساخت Debug APK بدون Secret امضا روی Push به `main`، Pull Request به `main` و اجرای دستی.
3. `.github/workflows/build.yml`: ساخت و انتشار Release امضاشده فقط با اجرای دستی؛ به Secretهای امن `KEYSTORE_B64` و `KEYSTORE_PASS` نیاز دارد.

### علت ریشه‌ای قرمزشدن Build
- در اجرای [47571345373](https://github.com/kian-irani/trader-apk-project/actions/runs/47571345373)، Job `apk` با شناسه `145834674696` در Step «Restore signing key» شکست خورد.
- لاگ صریحاً اعلام می‌کند Secret `KEYSTORE_B64` وجود ندارد. Step ساخت Release اجرا نشد؛ این شکست، خطای کامپایل Android یا Debug APK نبود.
- در همان مجموعه اجرا، Debug APK در [47571345333](https://github.com/kian-irani/trader-apk-project/actions/runs/47571345333) و JavaScript Tests در [47571345278](https://github.com/kian-irani/trader-apk-project/actions/runs/47571345278) موفق بودند.

### اصلاح در شاخه کاری
- شاخه `chore/ci-stability-agent-handoff` ساخته شده است.
- Release از Push عادی جدا و به `workflow_dispatch` محدود شده است.
- قبل از Gradle Release، وجود هر دو Secret، صحت Base64، خالی‌نبودن فایل Keystore و وجود alias مورد انتظار `trader` بررسی می‌شود.
- Debug Build به Pull Request اضافه شده تا قبل از ادغام، APK ساخته شود.
- PR #18 برای head `77916fc40345919ecf71d63ebfdc7e48eb39defd`: JavaScript Tests در run `47573170907` موفق؛ Android Debug APK در run `47573170927` موفق و Artifact `15954952339` تولید شد. آخرین Commit Plan/هندآف پس از این اجراها ایجاد شده و نیازمند اجرای مجدد PR checks است. ادغام تا تأیید همان head نهایی انجام نمی‌شود.

## ریسک‌ها و بدهی فنی اولیه

| اولویت | موضوع | اقدام پیشنهادی |
|---|---|---|
| بالا | فایل HTML بزرگ و درهم‌تنیدگی منطق/UI | نقشه‌برداری و ماژولارسازی تدریجی با تست |
| بالا | صحت پردازش اعلان MT5 | ماتریس نمونه‌های واقعی و تست سناریوها |
| بالا | پل Native در WebView | محدودسازی ورودی‌ها و بررسی مسیرهای بارگذاری |
| بالا | پایداری آلارم و مجوزهای Android | تست روی نسخه‌های واقعی Android |
| بالا | ۸ بخش محتوایی و ناوبری چندسطحی | پنج مقصد اصلی و زیرصفحه‌ها پیاده‌سازی؛ تست رگرسیون کامل باقی است |
| متوسط | دو workflow با هدف متفاوت | CI روشن برای تست، Debug و Release |
| متوسط | پشتیبان و سازگاری داده | تست restore و نسخه‌بندی داده |
| متوسط | QA بصری روی دستگاه | در PHASE 24 روی دستگاه/شبیه‌ساز انجام شود |

## وضعیت فازها

- PHASE 00: ممیزی اولیه ساختار، کدهای اصلی، Java، WebView، Manifest، Gradle، تست‌ها و CI انجام شده؛ اجرای مجدد تست‌ها و مستند تکمیلی Build/Test باقی است.
- PHASE 01: چشم‌انداز، محدوده، معماری، Design System اولیه، فهرست قابلیت‌ها، برنامه اجرایی و Master Roadmap ثبت شده؛ ریزکردن همه تسک‌ها به Issue و هم‌راستاسازی نهایی باقی است.
- PHASE 02: تکمیل شد؛ Design System تاریک، ناوبری پنج‌گانه، سربرگ، تاریخ تهران، کارت اقدام بعدی، بازه فعالیت و نوار پیشرفت پیاده‌سازی شدند. تست پارسر، بررسی نحوی JavaScript و Android Debug Build موفق‌اند. QA بصری دستگاه به PHASE 24 منتقل شد.
- PHASE 03: پایه داشبورد تحویل شد؛ خلاصه خواب برنامه‌ریزی‌شده، تعداد فعالیت، سشن، فعالیت بعدی و پیشرفت چک‌لیست نمایش داده می‌شوند. dashboard.js با ۱۰ تست واحد اضافه شده و Debug APK موفق است؛ اتصال ماژول‌های سلامت/عادت/مالی در فازهای وابسته باقی است.
- PHASE 04: تکمیل؛ برنامه‌ریز ساختاریافته، CRUD، وضعیت روزانه، نمای هفتگی، انتقال یک‌روزه، یادآور و Backup پیاده‌سازی شده‌اند؛ تست‌ها و Debug Build موفق‌اند.
- PHASE 05: تکمیل؛ ثبت خواب واقعی، اصلاح دستی، کیفیت، خلاصه هفتگی و یادآوری پیش از خواب پیاده‌سازی شده‌اند؛ تست‌ها و Debug Build موفق‌اند.
- PHASE 06: تکمیل؛ Habit Tracker دودویی/مقداری، تاریخچه، Streak، آمار، یادآوری و Backup پیاده‌سازی شده‌اند؛ ۲۰ تست اختصاصی، JavaScript CI و Debug APK موفق‌اند.
- PHASE 07: آغاز؛ مدل تمرین، برنامه هفتگی، ثبت قدرتی/هوازی و تحلیل پایه در `workouts.js` پیاده‌سازی شده و ۱۷ تست محلی موفق‌اند؛ اتصال UI، Backup و یادآور باقی است.
- PHASE 26: PR #18/#19 ادغام و نسخه Preview `v0.26.0-preview.1` منتشر شد. PR #21 برای head `471305c3237902ad827bfa2d00d45588d8f9e692`: JavaScript + static-assets + actionlint run `47574779251` PASS؛ Android Debug run `47574779314` PASS؛ CodeQL run `47574779316` PASS برای هر دو زبان. Dependency Review توسط GitHub به‌علت غیرفعال‌بودن Dependency Graph پشتیبانی نشد؛ workflow حذف و محدودیت ثبت شد. منتظر ادغام PR #21 و انتشار Preview اصلاحی `.2`.

## یافته تکمیلی ممیزی وب/PWA

- index.html به manifest.webmanifest و sw.js ارجاع می‌دهد، اما در فهرست فعلی app/src/main/assets فایل‌های index.html، mt.js، dashboard.js و planner.js و آیکون برنامه وجود دارند، اما manifest.webmanifest و sw.js در مسیر مورد انتظار موجود نیستند. این مورد در PHASE 23 باید پیاده‌سازی و تست شود.

## مواردی که هنوز آزموده نشده‌اند

- پوشش کامل تمام قالب‌های اعلان MT5 و همه انواع حساب.
- صحت همه محاسبات ریسک و شاخص‌ها در داده‌های مرزی.
- عملکرد آلارم در تمام نسخه‌های Android و شرایط محدودیت باتری.
- سازگاری کامل پشتیبان بین نسخه‌ها.
- موفقیت ساخت Release امضاشده با Secrets معتبر.
- رندر نهایی UI روی تمام اندازه‌ها و دستگاه‌ها؛ سورس کد مبنای توسعه است و تست بصری واقعی در محیط دستگاه/شبیه‌ساز هرگاه در دسترس باشد تکمیل می‌شود.

این موارد تا زمان آزمون نباید به‌عنوان قابلیت تضمین‌شده معرفی شوند.


## سیاست نسخه‌بندی و تحویل فاز
- هر فاز پس از تکمیل معیارهای پذیرش، تست و ادغام، یک GitHub Prerelease با APK نوع Debug و برچسب Preview/Test دریافت می‌کند.
- نام نسخه: `0.<phase>.0-preview.<sequence>`؛ Tag: `v0.<phase>.0-preview.<sequence>`.
- این APK امضای تولیدی ندارد و نباید Release عمومی/Production معرفی شود.
- Workflow: `.github/workflows/phase-preview-release.yml`; دستورالعمل قابل استفاده مجدد: `.github/skills/github-project-phase-delivery/SKILL.md`.
- نسخه امضاشده Production فقط از Workflow دستی و Secretهای امن ساخته می‌شود.


## نسخه‌های آزمایشی فاز ۲۶

| نسخه | GitHub Release | Run | Source SHA | Artifact | SHA-256 APK |
|---|---|---|---|---|---|
| 0.26.0-preview.1 | [Release](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.26.0-preview.1) | 47574052781 | `ac709595a175d955ac0b2a97c547c1a7768d84fa` | 15955841310 | `efccad3c3a1f09213b950e7f4961ab47b8b4d75a27aa7e84633bdc6f8cd627d6` |
| 0.26.0-preview.2 | [Release](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.26.0-preview.2) | 47575354843 | `30bd9264f7c5c1eeba5156024761a0eae3844da3` | 15955922994 | `725187d74981ae197fb3a9f5250660ad6d7e169c9a742a2d3477c4ce1d19a169` |

هر دو نسخه APK از نوع Debug و بدون امضای Production هستند؛ برای Preview/Test، نه انتشار عمومی نهایی.

## وضعیت نهایی PHASE 26
- PR #21 با merge commit `30bd9264f7c5c1eeba5156024761a0eae3844da3` ادغام شد.
- JavaScript Tests روی main: run `47575197990` موفق؛ شامل شش مجموعه تست، `tests/static-assets.js` و actionlint.
- Android Debug APK روی main: run `47575198015` موفق.
- CodeQL روی main: run `47575197979` موفق برای Java/Kotlin و JavaScript/TypeScript.
- Dependency Review توسط GitHub پشتیبانی نشد چون Dependency Graph این مخزن فعال/پشتیبانی‌شده نیست؛ Workflow حذف شد. در حال حاضر `app/build.gradle` وابستگی runtime ثالثی ندارد؛ با اضافه‌شدن هر dependency باید اسکن وابستگی فعال شود.
- تحلیل موفق CodeQL به‌معنای نبود Alert نیست؛ جزئیات Alertها باید در GitHub Security بازبینی شوند.
- نتیجه: PHASE 26 تکمیل شد؛ محدودیت Dependency Review مستند است و برای اضافه‌شدن dependency جدید یک شرط بازبینی دارد.

## اعتبارسنجی ایستا و امنیتی فاز ۲۶
- `tests/static-assets.js`: ساختار HTML، توازن تگ‌ها، شناسه‌های تکراری و CSS braces.
- `actionlint`: تمام فایل‌های `.github/workflows/*.yml` در JavaScript CI.
- CodeQL: Java/Kotlin با build دستی Gradle و JavaScript/TypeScript.
- Dependency Review: محدودیت Dependency Graph در بالا ثبت شد.
