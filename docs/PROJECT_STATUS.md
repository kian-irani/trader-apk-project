# وضعیت فعلی پروژه

## ادامه PHASE 29 — وضعیت تاریخی نشست قبلی (2026-12-06)

اطلاعات CI روی commit `410598e18f23f6cbbc07f0f6c1837800ed48c7dc` و اجرای Android/CodeQL در حال انجام، snapshot تاریخی است و با نتیجه نهایی‌تر ثبت‌شده در بخش «نتیجه نهایی CI اصلاح ناوبری Native» جایگزین شده است. وضعیت زنده PR، main، CI و مانع همگام‌سازی در آخرین handoff انتهای همین فایل ثبت می‌شود.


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

### علت ریشه‌ای شکست Build
- در Actions run `47571345373`، Job `apk` در Step «Restore signing key» به‌علت نبود Secret `KEYSTORE_B64` شکست خورد؛ Build کامپایل Android اجرا نشده بود.
- Debug APK و JavaScript Tests همان Push موفق بودند؛ بنابراین مشکل از منطق اپ یا کامپایل نبود، از وابستگی Release خودکار به Secret امضا بود.

### اصلاحات ادغام‌شده
- PR #18: Release امضاشده فقط دستی شد؛ Debug Build روی Pull Request فعال شد.
- PR #19: Skill قابل استفاده مجدد GitHub، Preview workflow نسخه‌بندی‌شده و Version Code سراسری اضافه شد.
- PR #20: مستندات انتشار و Changelog به‌روز شد.
- PR #21: اعتبارسنجی ساختاری HTML/CSS، actionlint و CodeQL اضافه شد.
- آخرین merge commit روی main: `30bd9264f7c5c1eeba5156024761a0eae3844da3`.

### CI نهایی روی main
- JavaScript Tests (شش مجموعه تست + static-assets + actionlint): run `47575197990` — PASS.
- Android Debug APK: run `47575198015` — PASS.
- CodeQL Java/Kotlin و JavaScript/TypeScript: run `47575197979` — PASS.
- Release امضاشده روی Push عادی اجرا نمی‌شود؛ فقط Workflow دستی با Secretهای معتبر مجاز است.

### محدودیت Dependency Review
- GitHub اعلام کرد Dependency Graph این مخزن فعال/پشتیبانی‌شده نیست؛ Workflow Dependency Review حذف شد تا check قرمز دائمی ایجاد نکند.
- در حال حاضر `app/build.gradle` وابستگی runtime ثالثی تعریف نمی‌کند؛ با اضافه‌شدن هر dependency باید Dependency Graph یا اسکن جایگزین فعال شود.
- موفقیت CodeQL به‌معنای نبود Alert نیست؛ جزئیات Alertها باید در GitHub Security بازبینی شوند.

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
- PHASE 07: مدل، UI، ذخیره‌سازی و Backup/Restore ورزش پیاده‌سازی و PR #39 ادغام شده‌اند؛ Preview `v0.7.0-preview.1` منتشر شده است. یادآور تمرین و QA گوشی باز هستند.
- PHASE 26: PR #18/#19 ادغام و نسخه Preview `v0.26.0-preview.1` منتشر شد. PR #21 برای head `471305c3237902ad827bfa2d00d45588d8f9e692`: JavaScript + static-assets + actionlint run `47574779251` PASS؛ Android Debug run `47574779314` PASS؛ CodeQL run `47574779316` PASS برای هر دو زبان. Dependency Review توسط GitHub به‌علت غیرفعال‌بودن Dependency Graph پشتیبانی نشد؛ workflow حذف و محدودیت ثبت شد. تکمیل‌شده؛ PR #21 ادغام و Preview اصلاحی `.2` منتشر شده است.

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

## نکته سازگاری WebView در رابط ورزش
- `MainActivity.java` یک `WebChromeClient` برای انتخاب فایل تنظیم می‌کند، اما `onJsConfirm` را override نکرده است؛ بنابراین نباید برای حذف داده به `window.confirm` تکیه شود.
- رابط ورزش از تأیید دومرحله‌ای دکمه حذف استفاده می‌کند (کلیک اول مسلح‌سازی، کلیک دوم حذف) تا در WebView اندروید نیز کار کند.
- این محدودیت در محدوده UI حل شده و نیازی به تغییر Native یا افزودن dialog bridge ندارد.

## قواعد گزارش و بازبینی مستمر
- در هر نشست، پس از هر ۳ تسک تکمیل‌شده گزارش پیشرفت ارائه می‌شود و کار بدون انتظار برای پاسخ ادامه می‌یابد.
- پایان هر فاز گزارش مستقل شامل Commit، PR، CI، نسخه Preview و محدودیت‌ها دارد.
- در هر ادامه، Plan با Master Roadmap، سورس، تست‌ها و Actions تطبیق داده می‌شود؛ مشکلات تازه مستند و به تسک قابل‌اجرا تبدیل می‌شوند.

## بدهی فنی تازه — داده ورزش و Backup
- `workouts.js`، `workout-ui.js` و `tests/workouts.js`/`tests/workout-ui.js` موجودند؛ UI ورزش در PR #27 به `index.html` متصل شده است. اتصال renderer به ناوبری اصلاح شد تا پس از init در دسترس باشد؛ ورودی هوازی ارقام فارسی/عربی و جداکننده اعشاری عربی را می‌پذیرد. JavaScript run `47578635226`، Android Debug run `47578635210` و CodeQL run `47578635219` روی SHA `de520cdda63b287ecb4e0458c7991ca93f051def` موفق شدند؛ ۸ تست ورودی UI و static-assets نیز سبز است. تست واقعی تعامل/دستگاه هنوز در PHASE 24 لازم است.
- مانع قبلی Backup ورزش در PR #39 رفع شد: `exercises`، `workoutPlans`، `workoutSessions` و `workoutSchemaVersion` در allowlist نسخه‌بندی‌شده قرار گرفتند؛ Backup قدیمی داده تمرین فعلی را حذف نمی‌کند و Import با journal/rollback/recovery انجام می‌شود.
- `normalizeSession` از `isValidIsoDate` برای اعتبارسنجی تاریخ واقعی Gregorian استفاده می‌کند؛ PHASE 07.1 تکمیل شده است.

## اعتبارسنجی ایستا و امنیتی فاز ۲۶
- `tests/static-assets.js`: ساختار HTML، توازن تگ‌ها، شناسه‌های تکراری و CSS braces.
- `actionlint`: تمام فایل‌های `.github/workflows/*.yml` در JavaScript CI.
- CodeQL: Java/Kotlin با build دستی Gradle و JavaScript/TypeScript.
- Dependency Review: محدودیت Dependency Graph در بالا ثبت شد.


## آخرین وضعیت انتشار وب — 2026-12-06

- PR #36 ادغام شد؛ Commit: `0ae83ae29c440ab45f24de20d720bbfa22e0a5cd`.
- GitHub Pages Deploy روی main موفق است: run `47586006365`، artifact `15960486807`.
- بسته منتشرشده شامل `web/index.html`، `manifest.webmanifest`، `sw.js`، `icon.svg` و ماژول‌های JavaScript است.
- URL اعلام‌شده توسط GitHub Actions: https://kian-irani.github.io/trader-apk-project/.
- دریافت HTTP از بیرون و نصب/آفلاین PWA هنوز QA مستقل نشده‌اند؛ تا آن زمان این موارد Done اعلام نمی‌شوند.


## سیاست اجباری گزارش‌دهی و همگام‌سازی مستندات — 2026-12-06

- پس از هر تسک تکمیل‌شده، گزارش مستقل فارسی شامل نتیجه، Commit SHA، تست/CI، PR و محدودیت‌ها باید به کاربر ارائه شود.
- پس از هر سه تسک یا پایان هر فاز (هرکدام زودتر رخ دهد)، تمام اسناد مرجع و مستندات متأثر پروژه باید با سورس و GitHub Actions تطبیق داده و Commit شوند؛ این کار به به‌روزرسانی Plan محدود نیست.
- دامنه بررسی شامل Plan، Master Roadmap، Project Status، Features، Architecture، Build/Test، READMEها، Changelog، Release Notes، Data Model، User Guide، Privacy و مستندات فنی/Workflowهای مرتبط است.
- این قاعده در `AGENTS.md`، `.github/skills/github-project-phase-delivery/SKILL.md` و بخش قوانین `docs/PLAN.md` ثبت شده است.
- در هر پایان نشست، handoff باید آخرین شاخه، Commit، PR، نتایج CI، فایل‌های تغییرکرده، محدودیت‌ها و اقدام دقیق بعدی را ثبت کند.

## وضعیت PHASE 07 — Workout Storage و Backup/Restore

- PR #38 و #39 ادغام شدند؛ PHASE 07.3 و 07.4 از نظر پیاده‌سازی/CI تکمیل‌اند.
- Merge Commit فاز 07.4: `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`.
- Backup/Restore نسخه‌بندی‌شده، legacy-compatible، اعتبارسنجی پیش از نوشتن، journal، rollback و recovery دارد.
- Preview `v0.7.0-preview.1` منتشر شد؛ run `47593235668`، artifact `15963113462`، APK SHA-256 `5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a`.
- یادآور تمرین PHASE 07.5 و QA گوشی واقعی PHASE 07.7/24 باز هستند.


## تحویل فاز 07 — 2026-12-06

- PR #39 merge commit: `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`.
- PR CI: JS `47593048997`، Android `47593048960`، Web PWA `47593048959`، CodeQL `47593048953` — PASS.
- Main CI: JS `47593215591`، Android `47593215567`، Web PWA `47593215623`، CodeQL `47593215581`، Pages `47593215606` — PASS.
- Preview run `47593235668`: [Release](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1)، artifact `15963113462`، APK SHA-256 `5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a`.
- اجرای مجدد با run `47593325506` به‌علت وجود Tag immutable متوقف شد؛ انتشار اصلی سالم ماند.
- APK یک Debug Preview بدون امضای Production است؛ تست فیزیکی گوشی به مالک محصول واگذار شده است.


## اصلاح رگرسیون ناوبری ثبت ژورنال Native — 2026-12-06

در بازبینی PR #42 مشخص شد callback ذخیره موفق فرم ژورنال Native، full `TraderApp.syncNative()` را اجرا می‌کند. این تابع در کنار refresh snapshotها، `Native.sectionChanged(0)` را ارسال می‌کند و مقصد فعال را ناخواسته از Trading به Home تغییر می‌دهد. اصلاح شد تا پس از ذخیره، فقط `TraderApp.navigate(2)` اجرا شود؛ مسیر `saveTrade` خودش snapshotهای Trading و Reports را به‌روزرسانی می‌کند.

- Fix commit: `876bbf004e8a11a337f074160d6f21ac8faf23a1`.
- Regression assertion: `tests/static-assets.js`، با commit نهایی تست `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f`.
- CI روی این HEAD: JavaScript Tests run `47627119581` PASS؛ Web PWA Validation run `47627119527` PASS؛ Android Debug run `47627119548` و CodeQL run `47627119508` هنگام ثبت گزارش هنوز در حال اجرا بودند.
- PR #42 باز است؛ Device QA روی Samsung Galaxy A53 انجام نشده و هیچ Preview جدیدی منتشر نشده است.


## نتیجه نهایی CI اصلاح ناوبری Native و وضعیت شاخه — 2026-12-06

اصلاح حفظ تب Trading پس از ذخیره ژورنال Native با تست رگرسیون تأیید شد. روی HEAD کد/تست `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f`، JavaScript run `47627119581`، Web PWA run `47627119527`، Android Debug run `47627119548` و CodeQL run `47627119508` همگی PASS شدند؛ CodeQL هر دو زبان Java/Kotlin و JavaScript/TypeScript را با موفقیت تحلیل کرد.

پس از این CI، فقط مستندات در سه commit `d6427aa3cc8587b1f65cf970b2c538924bc9b370`، `1188e141697f8e6bf38a43817938e81fbb5b9eb6` و `آخرین Commit مستنداتی شاخه (مقادیر HEAD را از خود PR بخوان)` تغییر کردند. PR #43 با merge commit `29318e9f068b1bf5799a5e889869e4fac542a417` روی main ادغام شده است. شاخه Native نسبت به main یک commit عقب و ۲۹ commit جلو است؛ PR #42 در آخرین بررسی `mergeable=false` گزارش شد. تا بررسی/رفع اختلاف شاخه و Device QA روی Galaxy A53، PR ادغام و Preview جدید منتشر نشود.


## بازبینی زنده PR #42 — 2026-12-06 (تصحیح شواهد)

- PR #42 در حال حاضر Open و غیر Draft است؛ آخرین HEAD پیش از این همگام‌سازی مستندات `a4c83844bf553b65d35b088636ee66b1b3430cc8` بود.
- `main` روی `29318e9f068b1bf5799a5e889869e4fac542a417` قرار دارد. شاخه PR نسبت به آن ۳۷ commit جلو و ۱ commit عقب است؛ GitHub compare وضعیت `diverged` و mergeability را `false` گزارش می‌کند.
- CI روی کد/تست HEAD `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f` موفق است: JavaScript `47627119581`، Android Debug `47627119548`، Web PWA `47627119527` و CodeQL `47627119508` — همگی PASS.
- پس از SHA معتبر CI، تغییرات مستنداتی انجام شده‌اند؛ هیچ ادعایی مبنی بر اجرای CI روی HEAD مستنداتی نهایی وجود ندارد.
- PR #43 با merge commit `29318e9f068b1bf5799a5e889869e4fac542a417` روی main ادغام شده است. اختلاف شاخه PR با main محدود به یک commit مستنداتی در main است، اما ۹ فایل مستنداتی مشترک تغییر کرده‌اند و باید تلفیق محتوایی شوند.
- اصلاح رگرسیون ذخیره ژورنال Native در کد/تست انجام شده است: پس از ذخیره موفق، تب Trading حفظ می‌شود و full sync که کاربر را به Home برمی‌گرداند اجرا نمی‌شود.
- تست نصب/ارتقا، حفظ داده و تعامل واقعی روی گوشی هنوز انجام نشده است. PR و انتشار Preview تا همگام‌سازی، CI مجدد و QA دستگاه باز می‌مانند.


## تصحیح وضعیت زنده PR #42 — 2026-12-06

- چهار CI روی کد/تست SHA `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f` موفق‌اند: JavaScript `47627119581`، Web PWA `47627119527`، Android Debug `47627119548` و CodeQL `47627119508`.
- PR #42 هنوز باز و ادغام‌نشده است. `main=29318e9f068b1bf5799a5e889869e4fac542a417`؛ شاخه PR در آخرین compare برابر ۳۷ جلو/۱ عقب، `diverged` و `mergeable=false` بوده است.
- CI فوق روی SHA کد/تست اجرا شده؛ Commitهای بعدی فقط مستندات را تغییر داده‌اند و CI روی آن‌ها هنوز اجرا نشده است.
- اصلاح حفظ تب Trading پس از ذخیره ژورنال Native در کد و تست موجود است.
- Device QA روی گوشی واقعی، از جمله نصب/ارتقا و حفظ داده، هنوز انجام نشده است؛ هیچ ادعای QA فیزیکی یا Preview جدید وجود ندارد.


## Branch reconciliation — Native UX PR #42 (2026-12-06)

- A content-preserving merge commit reconciled PR #43's `main` documentation commit with the Native UX branch: `c1d1b9c4786273bdb601869028f0115258f30521` (parents: feature `63a6507f154fae6c933417ede677c6dcdf39f259`, main `29318e9f068b1bf5799a5e889869e4fac542a417`).
- Branch ref update used an expected SHA; no force push was used.
- Compare is now `ahead` by 54 and `behind` by 0; merge-base equals current main; GitHub reports `mergeable=true`.
- Four PR workflows started on the merge commit: JavaScript `47628409385`, CodeQL `47628409315`, Android Debug `47628409306`, Web PWA `47628409300` (all in progress at the time of this update).
- The prior passing CI still applies to code/test SHA `75f2c092...`; the four new runs must complete successfully on the exact merge commit before merge.
- Physical-device QA remains unperformed and is still required before a Preview release or final Native UX completion.


## CI and installable test artifact — PR #42 (2026-12-06)

On PR HEAD `96300061adc0277c7cafad8306c874a81fea3e61`, all four required workflows passed: JavaScript `47628457273`, Android Debug `47628457253`, Web PWA `47628457366`, CodeQL `47628457260` (both Java/Kotlin and JavaScript/TypeScript).

The Android Debug workflow uploaded `TraderJournal-APK`, artifact ID `15978666448`, run `47628457253`, expires `2026-12-20T08:33:53Z`, archive digest `sha256:b5808e1a6f16626ec33d373b47242c4f03bd26981a787296c94c980bc54ad387`. Download from https://github.com/kian-irani/trader-apk-project/actions/runs/47628457253.

The branch is synchronized with main and GitHub reports mergeable. Physical-device QA is still pending; this artifact is for owner testing and is not a public Preview release. Documentation commits after this validated HEAD require fresh CI on the resulting head.


## Owner requirements and implementation status (2026-12-06)

Three new P0 work items were accepted and tracked: [#44 Welcome/Settings](https://github.com/kian-irani/trader-apk-project/issues/44), [#45 MT5 journal controls](https://github.com/kian-irani/trader-apk-project/issues/45), and [#46 Health Connect sleep import](https://github.com/kian-irani/trader-apk-project/issues/46).

Source and PR #42 now contain the requested first-run wizard, Native Settings dashboard, separate MT5 Notification Listener permission and Auto Journal switch, plus Health Connect READ_SLEEP import. These are implemented in the open PR, not in the published Preview. Physical-device QA and latest-head CI remain release gates.


## Latest delivery — 2026-12-06

The Native UX branch now includes a first-run welcome wizard, a dedicated Settings destination, and Settings-based MT5 Auto Journal controls. The wizard is resumable and editable from Settings; existing installations are not forced through onboarding. Android notification permission is no longer requested automatically at launch. MT5 Notification Listener permission and the in-app ingestion switch are separate; disabling Auto Journal prevents new notification collection.

Validation on the earlier code head `b80ac055...` passed all four workflows. Subsequent implementation added Native Settings and Health Connect import; latest exact-head CI evidence is recorded below. PR #42 remains open; device QA is pending.


## Health Connect sleep import — implementation status

| Capability | Status | Notes |
|---|---|---|
| Health Connect availability and permission status | Implemented in open PR #42 | READ_SLEEP only |
| User-triggered 30-day sleep import | Implemented in open PR #42 | SleepSessionRecord only |
| Provenance and deduplication | Implemented in open PR #42 | source ID/package, timestamps, offsets, overlap checks |
| Preserve manual data | Implemented in open PR #42 | existing manual record is not overwritten |
| Foreground auto-sync | Implemented in open PR #42 | Opt-in on app open/resume, at most once per local day after READ_SLEEP grant |
| Background sync | Not implemented | No background service or scheduled polling |
| Multiple sleep sessions per date | Current model limitation | one primary session per app date; conflicts reported |
| Device QA | Pending | requires Health Connect and a source app synced to it |

Health Connect reads from its shared on-device store. Apps such as Samsung Health are visible only if they write/sync compatible sleep records into Health Connect. Sleep quality and notes remain self-reported.


## Health Connect auto-sync refinement — pending CI

Added an opt-in foreground auto-sync setting. It only runs after the user has granted READ_SLEEP, when the app is opened/resumed, and at most once per local day. Manual import remains available. No background sync is claimed. This refinement was committed after the last validated code/config HEAD `0910a07d...`; CI on the latest branch head is pending.


## Current validated product changes — 2026-12-06

Health Connect now supports explicit 30-day import and optional foreground auto-sync, after the user separately grants READ_SLEEP and enables the local auto-sync toggle. Auto-sync runs on app open/resume at most once per local day; no background sync service exists. The latest code/config head `0b0b3f19...` passed JavaScript `47632120741`, Android Debug `47632120707`, Web PWA `47632120822`, and CodeQL `47632120843`. Test artifact `15980332453` expires 2026-12-20. Documentation-only commits after that code head require CI rerun; physical-device QA remains open.


## Latest verified CI and test APK — 2026-12-06

After aligning CodeQL with Android SDK 36, HEAD `757382ddfb72563626b29240cbedee490541af63` passed all required workflows: JS `47632531555`, Android Debug `47632531597`, Web PWA `47632531556`, CodeQL `47632531558`. Test APK artifact `15980163953` expires 2026-12-20. PR #42 remains open/unmerged and physical-device QA remains pending.


## Latest complete CI after docs sync — 2026-12-06

Latest branch HEAD `640ee5e7aa001943f4b1d8afe6e09fa66458b897` passed JavaScript `47632870163`, Android Debug `47632870147`, Web PWA `47632870149`, and CodeQL `47632870144`. Debug test artifact `15980755663` expires 2026-12-20. PR #42 remains open/unmerged; physical-device QA remains the outstanding owner action.


## Native Settings implementation status

| Feature | Status | Notes |
|---|---|---|
| Android Settings screen | Implemented in open PR #42 | Fully native RTL `NativeSettingsDashboard`; WebView hidden on Android |
| App notification permission | Implemented | Android permission status + user action |
| MT5 Notification Listener | Implemented | Android settings shortcut and independent Auto Journal switch |
| Health Connect | Implemented | READ_SLEEP status, foreground auto-sync toggle, explicit import |
| Onboarding review | Implemented | Reopens setup from Native Settings |
| Web/PWA Settings | Retained | HTML fallback remains for browser build |
| Device QA | Pending | Switch persistence, permission return, onboarding and RTL |


## Final Native Settings validation — 2026-12-06

Validated branch HEAD `7d02fb0276c3a5dc85dd43324f795116c7b0183d`: JavaScript `47634474345`, Android Debug `47634474376`, Web PWA `47634474346`, CodeQL `47634474322` — all PASS. Test artifact `15981153297` expires 2026-12-20. The next documentation commit records these results only; app code is unchanged. PR #42 remains open/unmerged and physical-device QA remains pending.


## مرجع مخازن و مرز پلتفرم‌ها — ممیزی 2026-12-06

- مخزن `trader-apk-project` مرجع کد Android، اسناد محصول و PWA canonical است.
- `web/` منبع وب/PWA و `app/src/main/assets/` آینه Android است؛ sync script برابری ۱۳ دارایی را کنترل می‌کند. در شاخه توسعه Native UX، دو نسخه `index.html` با Blob SHA یکسان تأیید شدند.
- `Trader-j-p-w-L` یک PWA مستقل/قدیمی با فایل HTML ریشه‌ای است؛ ساختار مشاهده‌شده فاقد سورس Android، تست‌ها و Workflow واقعی CI است. Plan و README-APK آن قدیمی‌اند و مدرک ساخت یا QA دستگاه نیستند.
- نام canonical محصول Life & Trading Assistant / دستیار زندگی و ترید، فارسی‌اول RTL است؛ مرجع طراحی `docs/DESIGN_SYSTEM.md` است.
- Android و Web داده محلی مستقل دارند؛ Backup/Restore مسیر انتقال است و همگام‌سازی ابری/زنده ادعا نمی‌شود.
- جزئیات شواهد، قرارداد Preview، لینک‌ها و قواعد جلوگیری از انحراف در [docs/REPOSITORY_ROLES.md](REPOSITORY_ROLES.md) ثبت شده‌اند.


## Latest PR #42 state after sleep navigation correction — 2026-12-06

- Canonical repository: `kian-irani/trader-apk-project` only. `Trader-j-p-w-L` is retired from all development, CI, deployment, release and documentation workflows; final repository deletion must be done manually in GitHub Settings because the connected integration has no delete-repository operation.
- PR #42 remains open and unmerged on `feat/native-ux-finalization`; latest code/test HEAD is `cb3d2486d16de6ab42cadd126eee1f670816578a`. Main remains `29318e9f068b1bf5799a5e889869e4fac542a417`.
- UX-SLEEP-01 fixes `MainActivity.openSleepSettings()`: it now reveals editable WebView details with `updateNativeNavigation(0)` before navigating/scrolling to `.sleep-panel`. Static assertions cover the route and sleep controls.
- Commits: Android fix `b26c571e49041fcb8142acea26883f43035b3f68`; static tests `cb3d2486d16de6ab42cadd126eee1f670816578a`.
- Last verified workflows on prior HEAD `e354f340...`: JS `47635919887` PASS; Android Debug/JUnit/APK `47635919934` PASS; Web PWA `47635919932` PASS; CodeQL `47635919941` PASS. These runs predate the sleep fix and do not validate `cb3d2486...`.
- No workflow run is yet associated with the latest code/test HEAD; do not claim exact-head CI success. Physical-device QA remains open for sleep manual save/edit/restart, onboarding, Native Settings, MT5 listener and Health Connect.


## Full source/UX audit — 2026-12-06

- Audit report: [REPOSITORY_AUDIT_2026-12-06.md](REPOSITORY_AUDIT_2026-12-06.md).
- Audit baseline: branch `feat/native-ux-finalization`, HEAD `b95b02673eff04d8c214f5df215eb264f131b400`; PR #42 remains open/unmerged.
- Scope covered: 128 repository tree entries, 41 PR files, Android Java/Kotlin shell and dashboards, WebView/Bridge, MT5 parser/listener, Health Connect/sleep, JS modules/storage, PWA/Service Worker, workflows/tests and project documentation.
- Final CI on audit HEAD: JavaScript Tests #47636921259 PASS; Web PWA #47636921262 PASS; Android Debug/JUnit/APK #47636921253 PASS; CodeQL #47636921268 PASS for Java/Kotlin and JS/TS.
- Test APK artifact #15981778307; SHA-256 `81d38b8e4b74b37a8b3e8c3ed3c739a262fc0e74bea2c8ef25d29962467f3492`; expires 2026-12-20. Test artifact only; no Preview/Production release.
- Highest-risk finding: Auto Journal defaults ON and disabling it clears the pending queue. This is P0 and tracked in Issue #48; no public release until corrected.
- Other audit issues: #49 MT5 event matching/queue reliability; #50 Health Connect pagination/timezone; #51 Native trade validation; #52 unified design/accessibility; #53 PWA cache/offline lifecycle.
- Device QA remains pending; no screenshots or physical interaction results are claimed.
- The retired repository Trader-j-p-w-L is excluded from all active product work; final deletion remains a manual owner action in GitHub Settings.


## P0 #48 implementation and exact-head validation — 2026-12-06

- Code/test SHA: `ed0fac420df3deb64121e136a4f29011093c3358` on PR #42 branch `feat/native-ux-finalization`.
- Auto Journal now requires explicit consent; new installs and legacy preferences without the marker are OFF. Listener permission alone cannot enable ingestion.
- Disabling ingestion preserves the stored notification queue. Queue clearing is a separate confirmation-gated Native Settings action showing the count and irreversible warning.
- Native Settings now shows listener permission, Auto Journal state, stored notification count and latest received timestamp. Opening Settings refreshes the snapshot.
- CI: JS #47639633355 PASS; Android Debug/JUnit/APK #47639633390 PASS; Web PWA #47639633382 PASS; CodeQL #47639633389 PASS.
- Test artifact #15982494991; SHA-256 `8da572abeaf62b8945e35a5a7261db5fceba5974a7a9869dc05fb8d846b1f14c`; expires 2026-12-20. Not a public release.
- Issue #48 and PR #42 remain open pending physical-device QA and owner review. No fresh-install/upgrade/restart/permission round-trip test was performed on the Samsung Galaxy A53 in this session.
- Next priority: Issue #49, hardening MT5 package allowlisting, stable dedupe, persistence failures and ambiguous position matching.


## آخرین وضعیت تأییدشده نشست — 2026-12-06 · HEAD `14107bab29fc2c34595edf3ba6eb819738f49f8b`

- PR #42 روی شاخه `feat/native-ux-finalization` باز و ادغام‌نشده است؛ main برابر `29318e9f068b1bf5799a5e889869e4fac542a417`.
- P0 #48 از نظر کد و CI تکمیل شده: Auto Journal فقط با consent صریح و مجوز Android فعال می‌شود؛ fresh install و legacy بدون consent خاموش‌اند؛ OFF صف را حذف نمی‌کند؛ پاک‌سازی نیازمند تأیید مستقل است. QA فیزیکی دستگاه هنوز مانده و Issue #48 باز است.
- P1 #49 شروع شده: `MtNotificationPackagePolicy` فقط packageهای رسمی `net.metaquotes.metatrader5` و `net.metaquotes.metatrader4` را می‌پذیرد؛ تست واحد `MtNotificationPackagePolicyTest` اضافه شده است. Dedupe، reconnect replay، storage failure و ambiguity matching باز هستند.
- CI دقیق HEAD: JS #47640258623 PASS؛ Web PWA #47640258630 PASS؛ Android Debug/JUnit/APK #47640258571 PASS؛ CodeQL #47640258577 PASS برای هر دو زبان.
- APK artifact #15983653065؛ SHA-256 `58dfa1bc13b05dc870c91312c1caae9c9f8b15379ed2c98a03731d25113ea1f3`؛ انقضا 2026-12-20T10:48:28Z. فقط artifact تست؛ انتشار عمومی نیست.
- هیچ QA فیزیکی Samsung Galaxy A53، Preview/Production release یا merge انجام نشده است.
- اقدام بعدی: ادامه Issue #49 در `MtListener.onListenerConnected()` و `MtListener.handle()` برای dedupe و جلوگیری از replay، سپس queue reliability و تطبیق امن رویدادها در `mt.js`.


## Resilient Task Execution Protocol — 2026-12-06

- مشکل گزارش‌شده: نشست‌های طولانی و پاسخ‌های حجیم ممکن است ChatGPT Android را فریز/بسته کنند و پس از بازگشت، صفحه در وضعیت در حال تولید باقی بماند. علت دقیق کلاینت/سرور از داخل ریپو قابل تشخیص یا اصلاح نیست.
- راهکار پروژه: پیشرفت از چت مستقل شد؛ Plan و GitHub commit مرجع بازیابی‌اند. کارهای بزرگ به واحدهای قابل‌تحویل تقسیم می‌شوند، checkpoint و commit ثبت می‌شود، گزارش‌های چت کوتاه می‌مانند و پس از قطع اتصال، کار از آخرین checkpoint ادامه می‌یابد.
- این پروتکل دامنه یا کیفیت را کم نمی‌کند و checkpoint به‌معنای توقف کار نیست. ادعای اجرای پس‌زمینه یا جلوگیری قطعی از Crash مجاز نیست.
- مرجع قوانین: `AGENTS.md`، `.github/skills/github-project-phase-delivery/SKILL.md` و ابتدای `docs/PLAN.md`.
- Skill inventory فعلی: فقط `github-project-phase-delivery` در مخزن با جست‌وجوی `SKILL.md` تأیید شد؛ ابزارهای عمومی GitHub یا قابلیت‌های مدل به‌عنوان Skill مستقل شمرده نمی‌شوند.
- وضعیت پیاده‌سازی: مستندات روی شاخه topic در حال ثبت؛ تا پایان CI و ادغام PR، وضعیت main تغییرکرده فرض نشود.


## Agent workflow governance — 2026-12-06
- Agent operating rules are indexed in .github/skills/README.md; the verified repository Skill is github-project-phase-delivery.
- The operational workflow is centralized in docs/AGENT_OPERATIONS.md and referenced by AGENTS.md, the delivery Skill, Plan, Build/Test and README.
- The protocol requires task-sized checkpoints, compact chat reporting, atomic documentation commits, exact-SHA CI evidence and recovery from the latest committed Plan handoff.
- This is repository process documentation, not an app runtime feature. It does not prevent ChatGPT client crashes or imply background execution.


## Agent governance and efficient validation — 2026-12-06
- Added `MASTER_PROJECT_INSTRUCTIONS.md` as a project-level collaboration charter; repository policy and operational references remain authoritative for repository work.
- Formalized risk-based validation in `docs/AGENT_OPERATIONS.md` and `docs/BUILD_AND_TEST.md`: documentation-only changes do not trigger app builds, isolated changes use targeted suites, and full suites/builds are reserved for integration, high-risk or release gates.
- This policy does not bypass required PR workflows or branch protection. Duplicate runs, unchanged reruns, redundant scanners and concurrent resource-heavy builds are discouraged.
- PR #54 head `62b8ecea2586ae9867c7`: JavaScript Tests run `47642887443` PASS; Android Debug Build run `47642887396` PASS; CodeQL run `47642887415` PASS. These runs are associated with this exact commit SHA.
- This is documentation/process work. No app runtime test or physical-device QA was required or claimed.


## P1 #49 — MT5 ingestion hardening progress

- Stable SHA-256 event fingerprints and bounded persistent dedupe ledger prevent reconnect/re-delivery duplicates; active historical notifications are no longer replayed on listener reconnect.
- Queue capacity is bounded at 500 without evicting older pending records. Queue-full and SharedPreferences commit failure states are surfaced to the user; queue and dedupe ledger commit together.
- Close/modify reconciliation now requires unique candidates. Ambiguous hedged/partial/zero-profit/out-of-order and oversized exits are held for manual review rather than arbitrarily mutating positions or creating false R.
- JavaScript Tests, Android JUnit/Debug APK, Web PWA and both CodeQL languages passed on code SHA e68c491ff24063f2325c5dd42f60d4b326d02edf. A follow-up JUnit test for commit outcome mapping was added and all four required workflows passed on final documentation/code SHA f968456b947b3c39871be8ba6834d8c301ef52a1.
- PR #42 remains open until review/merge; physical Galaxy A53 QA remains a separate owner task.


## HC-50 Health Connect hardening — 2026-12-06

- Implemented in open PR #42: bounded 100-record pages, 20-page/2,000-record cap, 60-second timeout, repeated-token detection and no partial import.
- Offset-aware start/end local time and epoch-derived duration preserve DST; missing offsets and sessions over 24 hours are invalid. Legacy offset-less entries are retained and visibly marked for review.
- Source-ID/exact-interval duplicates, interval overlaps and same-date conflicts are distinguished. Manual entries are never overwritten.
- Import counts appear in Native and Web Settings. Permission revocation during pagination is distinguished from transient read failures.
- Kotlin/JUnit and JS/static tests are added. All four required workflows passed on SHA 3ca0497f5da5862da8b6ace14e9776340b1e34bf (JS #47650218363, Android/JUnit #47650218287, Web PWA #47650218280, CodeQL #47650218306). Galaxy A53 QA remains pending; no Preview/Production release is claimed.
