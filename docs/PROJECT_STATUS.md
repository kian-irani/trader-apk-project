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


## بازبینی فاز ۲۹ — 2026-12-06

- شاخه فعال بازطراحی Android: `feat/android-native-ux-redesign`.
- PR #33 همچنان باز و Draft است؛ تا تکمیل مهاجرت صفحات Native نباید ادغام یا Done اعلام شود.
- اصلاح P1 ناوبری Native در Commit `a9e6bf5b495ec1d174d0928c67006d0fd59b85a0` انجام شد: برچسب‌های پنج مقصد اکنون newline واقعی را جدا می‌کنند و glyph/شکست خط به متن عنوان نشت نمی‌کند.
- assertion رگرسیون در `tests/static-assets.js` اضافه شد؛ head تأییدشده این تسک `f563874a798fb0c2b20b722e244197b9241c0bab` است.
- CI روی head فوق: JavaScript syntax/unit tests run `47583298641` PASS؛ Android Debug APK run `47583298621` PASS؛ Web PWA Validation run `47583298674` PASS؛ CodeQL run `47583298603` PASS برای Java/Kotlin و JavaScript/TypeScript.
- Artifact آزمایشی `TraderJournal-APK` با شناسه `15959246432` ساخته شده و منقضی نشده است. این Artifact، Debug/Test است و امضای Production محسوب نمی‌شود.
- محدودیت اصلی محصول همچنان پابرجاست: محتوای اصلی صفحات در WebView است. Toolbar و Bottom Navigation بومی به‌تنهایی معیار تجربه Android-first را برآورده نمی‌کنند.
- اولویت بعدی: Native Dashboard با داده‌های واقعی موجود؛ ساعت/تاریخ Asia/Tehran، وضعیت پنجره بازار، اقدام بعدی، خواب برنامه‌ریزی‌شده و تعداد فعالیت‌ها. مسیرهای ثبت خواب و جزئیات برنامه تا زمان مهاجرت مستقل باید حفظ شوند.
- Device QA، نصب/ارتقا، چرخه عمر Activity، دسترس‌پذیری و رفتار واقعی روی گوشی هنوز اجرا نشده‌اند و PASS محسوب نمی‌شوند.


## PHASE 29 — داشبورد خانه Native (2026-12-06)

- کلاس جدید `NativeDashboard.java` یک صفحه واقعی Android مبتنی بر ScrollView/LinearLayout/TextView/Button برای خانه ایجاد می‌کند؛ کارت‌ها شامل ساعت/تاریخ، وضعیت بازار، اقدام بعدی، خواب، تعداد فعالیت و سشن هستند.
- `MainActivity.java` مقصد خانه را بین داشبورد Native و جزئیات موجود در WebView جابه‌جا می‌کند؛ دکمه جزئیات امکانات ثبت خواب/برنامه را حفظ می‌کند و Back به داشبورد برمی‌گردد.
- داده‌ها از DOM جاری و با Bridge فقط‌خواندنی `Native.dashboard(JSON)` منتقل می‌شوند؛ هیچ localStorage/schema تغییر نکرده است.
- تست‌های Static Regression قرارداد NativeDashboard، داده زنده، Bridge و Back را پوشش می‌دهند.
- آخرین head کد: `6d6edddc11d448761e5a3d3bcae4c2e7455b2994`.
- JavaScript Tests run `47583872356`: PASS؛ Web PWA Validation run `47583872369`: PASS؛ Android Debug APK run `47583872329`: PASS؛ Artifact `15960005469` موجود؛ CodeQL run `47583872295`: PASS برای هر دو زبان.
- Device QA (نمایش واقعی، لمس، Back، تغییر اندازه/RTL و بازگشت از جزئیات) هنوز انجام نشده است. PR #33 باز و Draft می‌ماند.
- تسک بعدی: بازبینی و اصلاح تکرار سربرگ‌ها/زیرناوبری در تمام پنج مقصد و سپس مهاجرت صفحه برنامه به اجزای Native.


## بازبینی اولویت و تحویل — 2026-12-06

- Phase 29 در اولویت P0 باقی است؛ علت آن بازخورد کاربر از تجربه APK نسخه 0.26.0 است.
- داشبورد خانه اکنون Native است، اما برنامه/چک‌لیست/ترید/ژورنال/گزارش هنوز کامل Native نشده‌اند.
- Phase 28 نیز دارای موارد باز P0 در Pages/PWA و QA واقعی است؛ هیچ وضعیت نامشخصی Done تلقی نمی‌شود.
- PR #33 باز و Draft است؛ آخرین head مستندات پیش از این گزارش `fed7dffc28fd43619f4f893d7e9adf48a448e40e` است. CI جدید این head باید جداگانه بررسی شود.


## PHASE 29 — اصلاح سربرگ‌های تکراری (2026-12-06)

- ممیزی عنوان Toolbar، مقصدهای اصلی، زیرصفحه‌ها و اولین H2 در ۱۰ بخش انجام شد.
- دو تکرار دقیق اصلاح شد: صفحه گزارش «خلاصه عملکرد» و صفحه تحلیل «تحلیل معاملات».
- فقط متن H2 تغییر کرد؛ شناسه‌ها، handlerها، storage و داده‌ها دست‌نخورده‌اند.
- Bridge داشبورد نیز محدودیت 4096 کاراکتری برای payload دارد.
- JavaScript Tests run `47584455544`, Web PWA run `47584455527`, Android Debug run `47584455509` همگی PASS؛ Artifact `15959678239` موجود.
- CodeQL run `47584455550`: JavaScript و Java/Kotlin هر دو PASS.
- Device QA هنوز انجام نشده و PR #33 Draft باقی می‌ماند.


### نتیجه نهایی CodeQL — 2026-12-06
- CodeQL run `47584455550`: هر دو Job تحلیل Java/Kotlin و JavaScript/TypeScript با conclusion برابر success تکمیل شدند.
- آخرین head کد با CI کامل `ca5dda203be5e37ec746700b4f6f61208b3b37f4`؛ Artifact `15959678239` موجود است.
- PR #33 باز و Draft است؛ Device QA و مهاجرت سایر صفحات همچنان باز هستند.


## PHASE 29 — Native Planner Overview (2026-12-06)

- `NativePlannerDashboard.java` یک نمای Native مبتنی بر ScrollView و Android Views برای برنامه امروز فراهم می‌کند؛ فعالیت جاری مشخص و تعداد فعالیت‌ها با متن فارسی نمایش داده می‌شود.
- `MainActivity.java` مقصد برنامه را به Native Planner متصل می‌کند؛ جزئیات قابل‌ویرایش و نمای هفتگی همچنان از WebView موجود باز می‌شوند.
- `Native.planner(JSON)` snapshot فقط‌خواندنی را با سقف ورودی 16KB می‌پذیرد؛ داده از آرایه اصلی `S` می‌آید و هیچ Schema یا localStorage تغییر نکرده است.
- Back از جزئیات به Native Planner و از مقصد برنامه به خانه برمی‌گردد؛ snapshot نامعتبر/خالی پاک می‌شود.
- Commitهای تسک: `b549df4`, `0a9ce8b`, `ccdba56`, `c95eee9`, `89256d7`, `0d23cca`, `3d1851c`, `08e922b`.
- CI روی head `08e922b0462c260c69b4ef9a7b75d6b95cbe93c2`: JavaScript Tests `47584956109` PASS؛ Web PWA `47584956173` PASS؛ Android Debug APK `47584956106` PASS؛ CodeQL `47584956097` PASS برای هر دو زبان.
- Artifact آزمون Android: `15959014504`. PR #33 باز و Draft است. Device QA واقعی انجام نشده و باید قبل از اعلام تکمیل تجربه Native انجام شود.

## رخداد تاریخی — ایجاد اولیه GitHub Pages ناموفق بود؛ وضعیت بعدی اصلاح شد (2026-12-06)

- کاربر تنظیم Build and deployment را روی GitHub Actions تغییر داده است؛ بااین‌حال دسترسی عمومی وب هنوز برقرار نیست.
- Workflow `.github/workflows/deploy-web.yml` فعال است و روی Push به `main` اجرا می‌شود؛ تغییرات شاخه PR به‌تنهایی سایت را Deploy نمی‌کنند.
- آخرین اجرای Deploy روی main با Run ID `47581287425` و Source SHA `f0f2f707ca1584320106783df44defd756a54477` شکست خورد.
- مراحل همگام‌سازی 11 asset و بررسی syntax موفق بودند؛ شکست دقیقاً در `actions/configure-pages@v5` رخ داد: «Get Pages site failed: Not Found» و سپس «Create Pages site failed: Resource not accessible by integration»؛ Upload/Deploy به همین دلیل Skip شدند.
- نتیجه تاریخی: در آن اجرا، configure-pages نتوانست site اولیه را بسازد. پس از اصلاح تنظیمات و ادغام PR #40، Deploy Pages روی main با run 47592366686 موفق شد؛ بررسی HTTP/مرورگر واقعی همچنان pending است.
- تسک P0 بازیابی Pages در `docs/PLAN.md` ثبت شد. Web PWA Validation موفق، جایگزین تست دسترسی HTTP به سایت عمومی نیست.


## PHASE 29 — پنج داشبورد Native (2026-12-06)

- شاخه فعال: `feat/android-native-ux-redesign`؛ PR #33 باز و Draft است، ادغام نشده.
- آخرین head کد پیش از همگام‌سازی اسناد: `6eb981652caa9ef34c7332f448bbcf98e1897049`.
- مقصدهای Home، Planner، Checklist، Trading و Reports با کلاس‌های Android View پیاده شده‌اند؛ Home/Trading/Reports خلاصه‌های فقط‌خواندنی‌اند و Planner/Checklist کنترل بومی متصل به handlerهای موجود WebView دارند.
- کلاس‌های جدید این ادامه: `NativeChecklistDashboard.java`، `NativeTradingDashboard.java` و `NativeReportsDashboard.java`.
- `MainActivity.java` مقصدهای Native را به پنج مقصد Bottom Navigation متصل می‌کند؛ Back از فرم‌های WebView به داشبورد همان مقصد بازمی‌گردد.
- Bridgeها: `dashboard`, `planner`, `checklist`, `trading`, `reports`؛ payloadها محدود و صرفاً نمایشی‌اند. هیچ عملیات سفارش MT5 اضافه نشده است.
- فرم‌های ثبت/ویرایش، CRUD برنامه، ژورنال کامل، جزئیات پوزیشن و تحلیل تفصیلی همچنان WebView هستند؛ مهاجرت کامل UI انجام نشده است.
- Asset parity بررسی شد: `web/index.html` و `app/src/main/assets/index.html` برابرند؛ همین‌طور `web/sw.js` و mirror اندروید.
- Static regression assertions برای route، Bridge، Back، سقف payload، داده زنده و parity اضافه شده‌اند.
- **CI روی HEAD فعلی اجرا/ثبت نشده:** check-runs برای SHA بالا صفر است. آخرین اجراهای سبز روی head قدیمی‌تر `a5a6a0dfa3a79ab18411fc77cffb2dcd0f419f98` بوده‌اند و این تغییرات را پوشش نمی‌دهند.
- **Device QA انجام نشده:** نصب/ارتقا، RTL، اندازه کوچک، scrolling، touch target، Back، دسترس‌پذیری و حفظ داده باید روی Emulator یا گوشی ثبت شوند.
- PR #40 ادغام شده و عنوان زیرصفحه «گزارش» به «آمار» تغییر کرده است؛ H2ها نیز متمایز شده‌اند. Deploy Pages PASS است؛ بررسی HTTP مستقل pending است.
- هیچ نسخه Preview جدیدی از این head منتشر نشده است.


## PHASE 29 — تعامل بومی چک‌لیست (2026-12-06)

- ردیف‌های Native از نشانگر نمایشی به Android CheckBox واقعی تبدیل شدند.
- callback از MainActivity به TraderApp.setChecklistItem محدود به گروه‌های c0 تا c5 و index کمتر از 30 است.
- ذخیره‌سازی از همان handler موجود WebView و localStorage انجام می‌شود؛ storage مستقل ایجاد نشده است.
- شمارنده گروه و پیشرفت کلی بلافاصله پس از کلیک Native به‌روزرسانی می‌شوند؛ تغییرات WebView نیز snapshot را refresh می‌کنند.
- Commit تست‌های static: 4bde6561673d3998cd91ada2c47523997bb55cde.
- JavaScript Tests، Android Debug و CodeQL روی این head هنوز اجرا/تأیید نشده‌اند؛ Device QA نیز NOT RUN است.


## PHASE 29 — تعامل بومی برنامه روزانه (2026-12-06)

- Native Planner اکنون CheckBox واقعی برای تکمیل فعالیت دارد.
- هر snapshot شامل Planner.taskKey و status نرمال‌شده است؛ callback با JSONObject.quote و محدودیت طول key به TraderApp.setPlannerDone می‌رسد.
- ذخیره‌سازی فقط از طریق کلیدهای روزانه موجود rtd و rtst انجام می‌شود؛ storage/schema جدیدی ایجاد نشده است.
- شمارنده تکمیل در Native فوری به‌روز می‌شود و cache payload از rebuild و reset شدن scroll جلوگیری می‌کند.
- وضعیت‌های دیگر ویرایش و CRUD برنامه همچنان در WebView هستند.
- Commitهای کد: e00f601ff6c6593b963546ebbd4de6f95235a6ad (JS)، 5d59643f9b344538f3186d85c7bbfd48ebdc6e1a (MainActivity)، 830c477b132bf3773f32f5c5ff090b30611df56c (Native Planner).
- Commit تست static: c48b0bb60dfac766e43387c581b8af111b8b7149.
- CI روی head فعلی PR #33 و Device QA هنوز pending است.


## آخرین وضعیت یکپارچه پروژه — 2026-12-06

- PR #40 ادغام شده؛ اصلاح سربرگ‌ها در main است و Pages workflow با run 47592366686 موفق شده است. HTTP واقعی هنوز جداگانه تأیید نشده.
- PR #39 (Backup/Restore) در حال همگام‌سازی/اعتبارسنجی است؛ PR #33 (Native UX) باید پس از آن با main به‌روزرسانی شود تا workout-store، Backup و دستورالعمل‌های جدید حفظ شوند.
- PR #33 شامل پنج داشبورد Native است؛ Planner و Checklist اکنون کنترل تکمیل بومی دارند که از مسیر handlerهای WebView/localStorage موجود کار می‌کنند. Home، Trading و Reports فعلاً خلاصه‌های فقط‌خواندنی‌اند.
- هیچ Native storage مستقل یا عملیات سفارش MT5 اضافه نشده است.
- CI روی head فعلی PR #33 و Device QA هنوز pending است؛ تا آن زمان هیچ APK جدید/Release نهایی ادعا نمی‌شود.


## PHASE 29 — محافظت از تعامل Native در خطای ذخیره‌سازی (2026-12-06)

- Checklist: اگر sto کلید چک‌لیست شکست بخورد، handler مقدار و checkbox WebView را rollback می‌کند؛ نتیجه false به MainActivity می‌رسد و CheckBox Native نیز برمی‌گردد.
- Planner: نوشتن rtd و rtst بررسی می‌شود؛ شکست نوشتن دوم باعث rollback rtd می‌شود؛ MainActivity در صورت false، CheckBox Native را برمی‌گرداند.
- هر دو مسیر خطا Toast قابل مشاهده دارند و storage موازی ایجاد نشده است.
- بررسی ساختاری Java: braces/parentheses/brackets در MainActivity، NativeChecklistDashboard و NativePlannerDashboard متوازن بود؛ این بررسی جایگزین Android compile نیست.
- CI/Android compile و Device QA روی head فعلی همچنان pending است.



## وضعیت واقعی main پس از ادغام PRها — 2026-12-06
- PR #38 WorkoutStore: merged.
- PR #39 Backup/Restore: merged.
- PR #40 Web navigation headings: merged.
- Pages deploy run 47593215606 و Web PWA Validation run 47593215623 روی main SHA d11871ef8f12ff9371f183b0a95b5f8a0d41be68 هر دو PASS.
- PR #33 Native branch باید main را دریافت کند؛ Planner و Checklist native checkboxes از storage موجود استفاده می‌کنند؛ Home/Trading/Reports summary-only.
- CI روی head نهایی PR #33 و Device QA هنوز pending است.

## وضعیت شاخه Native پس از merge main — 2026-12-06

- Native branch با merge commit 556c07c0ea1a7b6d1288913c0260887c57c34f1a، main را دریافت کرده است؛ compare main...Native: ahead_by=148، behind_by=0.
- PR #33 همچنان باز و Draft است؛ head برابر 556c07c0ea1a7b6d1288913c0260887c57c34f1a و mergeable=true.
- WorkoutStore، Backup/Restore، release notes و workflowهای Phase 7 در شاخه Native حاضرند.
- web/index.html و app/src/main/assets/index.html برابرند؛ web/sw.js و Android mirror برابرند؛ cache version شاخه Native lta-web-v5 است.
- CI روی head جدید PR #33 هنوز اجرا/تأیید نشده است؛ Device QA نیز NOT RUN است.


## PHASE 29 — فرم ثبت معامله بومی (2026-12-06)

- Native Trading dashboard اکنون دکمه «ثبت معامله جدید» و NativeTradeEntryDialog دارد.
- فیلدهای فرم: نماد، جهت، پنجره، حجم، Entry، SL، TP، Risk، Plan R، Result R، Emotion، Setup، Mistake، سه تأیید و یادداشت.
- payload در Java و JavaScript اعتبارسنجی می‌شود؛ ذخیره فقط از طریق TraderApp.saveTrade و handler موجود sv.onclick انجام می‌شود.
- ذخیره journal ابتدا به localStorage نوشته می‌شود و فقط پس از موفقیت، آرایه in-memory جایگزین می‌شود؛ شکست ذخیره، فرم را حفظ می‌کند.
- Dialog فقط پس از ذخیره موفق بسته می‌شود؛ در شکست باز می‌ماند و خطا نشان می‌دهد.
- این فرم فقط ژورنال دستی است؛ هیچ دستور MT5 یا مدیریت پوزیشن اضافه نشده است.
- CI روی head فعلی PR #33 و Device QA هنوز pending است.

