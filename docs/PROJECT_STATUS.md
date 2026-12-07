# وضعیت پروژه — Project Status

> **Snapshot معتبر — 2026-12-07:** NATIVE-01 تا NATIVE-09 در `main` ادغام شده‌اند. NATIVE-09 از طریق PR #75 ادغام شده است. SHA اصلی: `d3e9db5c50589deeba93f6abf904a8c35d70040f`. اجرای CI شماره 47815404603 و CodeQL شماره 47815404631 روی همین SHA موفق‌اند. گام بعد NATIVE-10 است. NATIVE-11 تا NATIVE-15 باز هستند. هنوز Native Preview عمومی، APK امضاشده تولیدی یا QA روی گوشی واقعی تأیید نشده است. وضعیت قدیمی‌تر این سند تاریخچه است و در صورت تعارض، [STATUS.md](STATUS.md) مرجع جاری است.

## وضعیت Native تأییدشده

- NATIVE-01 تا NATIVE-04: ممیزی معماری، پوسته Native و زیرساخت داده.
- NATIVE-05: داشبورد امروز، Planner، Calendar navigation و Checklist.
- NATIVE-06: Health Connect خواب به‌صورت read-only و opt-in، عادت‌ها و یادآورهای محلی timezone-aware.
- NATIVE-07: برنامه و جلسات ورزش/ست‌ها، آب، تغذیه اختیاری و Focus/Study؛ Room v2 و Wellness Backup codec.
- NATIVE-08: وظایف، رویدادها و امور مالی شخصی.
- NATIVE-09: ژورنال دستی معاملات، CRUD، چک‌لیست پایدار و معیارهای R؛ اعتبارسنجی جهت SL/TP.
- NATIVE-10: اتصال اعلان MT5 هنوز کامل/فعال نشده؛ Listener موجود باید تا تکمیل رضایت، parser، صف پایدار و بازبینی fail-closed بماند.
- NATIVE-11: Backup/Restore فعلی فقط Wellness را پوشش می‌دهد؛ Backup یکپارچه همه داده‌ها باز است.
- NATIVE-12 تا NATIVE-15: Analytics، امنیت/دسترس‌پذیری/کارایی/QA، حذف WebView و Native RC باز هستند.

## دروازه‌های انتشار و ایمنی

- هیچ Native Preview عمومی منتشر نشده است؛ Releases قدیمی متعلق به نسخه Legacy Hybrid/WebView هستند.
- امضای Production، انتشار Play Store و QA گوشی واقعی تأیید نشده‌اند.
- محاسبه حجم پوزیشن و ریسک پولی تا ورود موجودی حساب و مشخصات قراردادی معتبر نماد غیرفعال است.
- MT5 فقط‌خواندنی و opt-in خواهد بود؛ بدون رمز بروکر و بدون ثبت/ویرایش/بستن سفارش.
- پروژه local-first/offline-first است؛ Backend و Cloud Sync جزو MVP نیستند.
- Room schema فقط با ابزار تولیدی Room به‌روزرسانی می‌شود؛ ویرایش دستی فایل generated ممنوع است.

---

## Historical checkpoints (superseded by the current snapshot)

- Current main: fb817a050e452a8ff429c9761d0556592be76e08.
- PR #61 merged: Native Room/DataStore foundation.
- Main CI on exact merge SHA: Android Debug + JUnit run 47672351268 PASS; JavaScript Tests 47672351230 PASS; CodeQL 47672351232 PASS.
- PR #61 exact-head checks: Android 47672007908 PASS; JavaScript 47672007910 PASS; CodeQL 47672008134 PASS.
- Build task completed: clean testDebugUnitTest assembleDebug; 50 actionable Gradle tasks; BUILD SUCCESSFUL.
- Room schema v1 is committed and matches the generated CI snapshot byte-for-byte (Git blob SHA d6a158bd3cd8c0a3318d4e0933e9f9ab6aa4ee24).
- Main Debug APK artifact: 15997556913; local APK SHA-256: 99c13cc5615b864fb70d2a4da29dcb0b192fa9873bbc08c31ca86d9aba1aabc5.
- NATIVE-04 is Done. NATIVE-03 is the next P0 task. No physical-device QA or signed release is claimed.

---

## Verified development checkpoint — 2026-12-06

- Current canonical main: 9440a7642e8a780fc4aa618af88816b88dfb443e.
- Main CI on that exact SHA: Android Debug run 47669531566 PASS; JavaScript Tests 47669531622 PASS; CodeQL 47669531632 PASS.
- Active topic branch: native/native-04-data-layer.
- NATIVE-04 implementation commit: 8ab18c3e7e34263450ab7bac42359c4d3b316e3e; Plan checkpoint commit: b1bb6d50062195b12f4c94080c34e0b1d72a9ea5.
- PR #61 is open. Exact head 2b7f925: JavaScript PASS (47671465639); Android Debug/JUnit IN_PROGRESS (47671465685); CodeQL IN_PROGRESS (47671465733). An earlier Kotlin compile error from a stale Room entity import was corrected in 2b7f925. NATIVE-04 remains In Progress until latest-head CI and the generated Room schema snapshot are verified.
- Current Native data foundation contains domain models, Room v1 entities/DAOs, repository implementations and DataStore preferences. UI integration, onboarding, migrations beyond initial schema and device QA remain open.

---

# وضعیت فعلی پروژه

## وضعیت اجرایی — PHASE 29 / Native Android


- **Default branch:** `main`
- **Default branch:** `main` تنها شاخه canonical برای ادغام و انتشار است.
- **وضعیت محصول Native:** NATIVE-02 تا NATIVE-06 در main ادغام شده‌اند. Compose شامل Onboarding/Settings/Permission Center، Today/Planner/Checklist، Sleep/Habits/Reminders و Wellness است. Trading و Reports هنوز کامل نیستند.
- **NATIVE-07:** workout plans/sessions/sets، ثبت آب، وعده‌های تغذیه اختیاری و focus sessions با Room v2 و Wellness Backup codec پیاده‌سازی شده‌اند. PR #71 تکمیل حذف سوابق را ادغام کرد؛ PR #73 تکمیل ویرایش آب/تغذیه و تأیید حذف برنامه/ثبت‌ها را دارد و exact-head CI آن سبز است؛ ادغام و post-merge verification مرحله بعدی است.
- **Room:** schema v2؛ migration v1→v2 تست‌شده و حفظ ردیف‌های قبلی؛ Backup codec سلامت/ورزش نسخه 1 است و جایگزین Backup جامع NATIVE-11 نیست.
- **Toolchain:** JDK 17، Gradle Wrapper 8.14.8، AGP 8.13.0، Kotlin/Compose Compiler 2.3.0، Compose BOM 2026.06.01، compileSdk/targetSdk 36 و minSdk 26.
- **NATIVE-01 تا NATIVE-06:** Done و ادغام‌شده؛ NATIVE-07 در PR #73 در مرحله نهایی است؛ NATIVE-08 بعدی است. PR #72 پیش‌نویس NATIVE-08 است و پس از ادغام NATIVE-07 باید با main به‌روز و CI آن مجدداً اجرا شود.
- **PRهای دیگر:** PR #65 branch-hygiene follow-up باز است؛ PR #42 و #23 بسته و ادغام‌نشده‌اند و فقط مرجع تاریخی هستند.
- **Main CI فعلی:** آخرین Android/Room CI و CodeQL روی main پیش از PR #73 موفق بوده‌اند؛ CI بعد از merge این PR باید دوباره بررسی شود.
- **Branch protection:** فعال‌سازی Required Checks برای main همچنان نیازمند دسترسی Admin مالک مخزن است؛ ابزار GitHub متصل مجوز Administration ندارد.
- **QA دستگاه:** هنوز انجام نشده؛ موفقیت CI به‌معنای تأیید RTL، اعلان‌ها، Doze، reboot یا پایداری روی گوشی واقعی نیست.

آخرین بازبینی: 2026-12-07

## جهت قطعی محصول — 2026-12-06

هدف محصول اپلیکیشن جامع Native Android است؛ Local-first/Offline-first، فارسی/RTL، بدون Backend/Cloud Sync در MVP و با اتصال MT5 فقط‌خواندنی. Web/PWA Deferred است. کاربر فعال یا داده عملیاتی وجود ندارد؛ مهاجرت storage آزمایشی WebView لازم نیست. منطق قبلی فقط پس از ممیزی و تست قابل بازاستفاده است.

## خلاصه

main اکنون Native Compose runtime دارد: onboarding/settings، Today/Planner/Checklist، Sleep/Habits/Reminders و Wellness. Trading/Reports، MT5، Backup جامع، Analytics و حذف WebView هنوز در فازهای بعدی‌اند. WebView/JavaScript موجود Legacy reference است و نباید با محصول Native کامل اشتباه گرفته شود.

## موجودی کد Legacy و مرزهای فعلی

موارد زیر توصیف کد Legacy هستند و وضعیت تحویل Native محسوب نمی‌شوند.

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
- JavaScript Tests در زمان PHASE26 (شش مجموعه + static-assets + actionlint): run `47575197990` — PASS؛ workflow فعلی main اکنون ۱۰ مجموعه تست اجرا می‌کند.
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
- اجرای تاریخی main در run `47575197990` موفق بود و آن زمان شش مجموعه تست داشت؛ workflow فعلی main اکنون ۱۰ مجموعه تست، `tests/static-assets.js` و actionlint را اجرا می‌کند.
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


## سابقه تاریخی — نمونه Native UX در PR #42 (بسته‌شده بدون ادغام)

> این بخش snapshot زمان بررسی PR #42 است؛ وضعیت فعلی مخزن در ابتدای همین سند ثبت می‌شود.

- PR #42: https://github.com/kian-irani/trader-apk-project/pull/42 — Closed، بدون Merge؛ HEAD تاریخی برابر dedd408e2b0729a8bf6ee27217f6294cafa9334e.
- محدوده تغییر: پوسته Native و پنج مقصد Bottom Navigation؛ صفحات خلاصه بومی خانه، برنامه، چک‌لیست، ترید و گزارش؛ کنترل Planner/Checklist با استفاده از مسیر persistence موجود؛ فرم ثبت دستی ژورنال؛ parser ورودی عددی فارسی/عربی؛ JUnit برای parser؛ همگام‌سازی assetهای Web/Android و cache.
- CI روی همین SHA: JavaScript Tests run 47655950214 PASS؛ Android Debug/JUnit run 47655950183 PASS؛ Web PWA Validation run 47655950184 PASS؛ CodeQL run 47655950373 PASS. شاخه PR شامل ۱۱ مجموعه تست JavaScript و ۷ فایل تست JVM/JUnit است.
- مرز عملکردی: برخی CRUDها، ویرایش معامله/تصاویر و صفحات ثانویه همچنان WebView هستند؛ PR ادعای Native کامل ندارد.
- مرز ایمنی: فرم Native صرفاً journal entry دستی می‌سازد و هیچ عملیات سفارش/پوزیشن MT5 انجام نمی‌دهد.
- تست نصب/ارتقا، ناوبری و تعامل واقعی روی Samsung Galaxy A53 هنوز توسط مالک محصول انجام/ثبت نشده است. هیچ ادعای Device QA یا Release جدید وجود ندارد.
- تصمیم تاریخی انتشار: از PR #42 نسخه Preview منتشر نشد. هر Preview Native فقط از main تأییدشده و پس از Gateهای PHASE 29 مجاز است.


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


## بازتنظیم مسیر توسعه

- قابلیت‌های Web/Hybrid قبلی تحویل Native محسوب نمی‌شوند؛ منطق مستقل و تست‌پذیر پس از ممیزی قابل انتقال است.
- هیچ الزام مهاجرت از داده‌های آزمایشی WebView وجود ندارد؛ دیتابیس Native تمیز و نسخه‌دار طراحی خواهد شد.
- کد PR #42 شامل جریان‌های وابسته به WebView است؛ چون PR بسته و ادغام‌نشده است، فقط منطق مستقل پس از بازبینی و تست به‌صورت انتخابی منتقل می‌شود.
- PR #23 نیز بسته و ادغام‌نشده است؛ تغییرات یادآور تمرین فقط به‌عنوان مرجع برای NATIVE-06/07 بررسی می‌شوند.
- QA فیزیکی Native کامل انجام نشده است.
