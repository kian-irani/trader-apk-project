# برنامه اجرایی پروژه — مرجع زنده

> آخرین بازبینی: 2026-12-09؛ main جاری `d569e45e8084277903785a03f3f88a9f4a0c1dcf` پس از ادغام PR #237 است. PR #237 تست‌های Parser/close-selection MT5 را با تمام exact-head checks موفق ادغام کرد؛ post-merge CI `48267978956` و CodeQL `48267979105` روی main جدید PASS شدند؛ cleanup `48267979150` نیز PASS شد اما ۰ حذف / ۸۲ حفظ داشت. ۱۱ شاخهٔ ادغام‌شده با exact tip SHA و merge reachability در `SYNC_REPORT.md` ثبت شدند تا پس از ادغام مستندات guarded cleanup آن‌ها را دوباره اعتبارسنجی کند. یک PR باز (#236 مستندات) و ۱۱ Issue باز؛ PR #238 closed-unmerged/superseded است.
> مخزن: [kian-irani/trader-apk-project](https://github.com/kian-irani/trader-apk-project)  
> شاخه ادغام: `main`  
> وضعیت مرجع: [STATUS.md](STATUS.md) · دامنه و ترتیب فازها: [MASTER_ROADMAP.md](MASTER_ROADMAP.md)

## 1. تصمیم قطعی محصول

**محصول فقط یک اپلیکیشن جامع Native Android است.** پشته هدف Kotlin، Jetpack Compose، AndroidX، Room و DataStore است. WebView، JavaScript Bridge، HTML و PWA جزو Runtime یا مسیر توسعه قابلیت‌های محصول نیستند. هیچ قابلیت جدیدی برای WebView/PWA ساخته نمی‌شود. هر کد وب باقی‌مانده صرفاً Legacy/تاریخی و خارج از APK است و فقط در حدی نگهداری می‌شود که حذف ایمن، تست یا لینک‌های تاریخی لازم دارند.

هسته محصول مدیریت زندگی روزمره است؛ ترید، ژورنال و یکپارچگی MT5 ماژول‌های مکمل‌اند. داده‌ها Local-first/Offline-first می‌مانند. MT5 فقط‌خواندنی است و هیچ سفارش یا پوزیشنی باز، بسته یا ویرایش نمی‌شود.

## 2. قواعد اجرای این برد

- این فایل فقط وضعیت جاری و تسک‌های قابل اقدام را نگه می‌دارد؛ گزارش نشست‌ها و Snapshotهای منسوخ در آن انباشته نمی‌شوند. Git history سوابق را نگه می‌دارد.
- `[x]` فقط برای کاری است که روی کد/مستندات و شواهد واقعی تأیید شده باشد. Merge به‌تنهایی معیار Done نیست.
- هر تسک باید Scope، معیار پذیرش، مسیرهای مالکیت و Validation داشته باشد.
- شاخه کوتاه‌مدت از آخرین `main` تأییدشده؛ Commit اتمیک؛ PR؛ بررسی Checkهای آخرین SHA؛ Merge؛ سپس بررسی CI روی main.
- توسعه موازی بر اساس مالکیت فایل/ماژول است. دو شاخه حق نوشتن هم‌زمان در فایل مشترک، Manifest، Room schema، DI، Navigation یا Workflow واحد را ندارند.
- Buildهای سنگین موازی اجرا نمی‌شوند. تحلیل و تست‌های مستقل را می‌توان موازی انجام داد؛ ادغام و تغییر Ref سریالی است.
- شکست CI با Run/SHA/Job/Step/اولین خطای علّی ریشه‌یابی می‌شود. تست یا Assertion برای سبزشدن Build تضعیف/حذف نمی‌شود.
- Device QA، TalkBack، امضای تولیدی و انتشار عمومی بدون شواهد واقعی PASS محسوب نمی‌شوند.

## 3. وضعیت کلان

| حوزه | وضعیت | توضیح |
|---|---|---|
| NATIVE-01 تا NATIVE-09 | پایه Native ادغام‌شده؛ Health Connect import اولیه موجود و pagination در حال اصلاح | ماژول‌های زندگی، شخصی، مالی و واردسازی اولیه خواب موجودند؛ تکمیل pagination، provenance و Device QA در NATIVE-06.5 باز است |
| NATIVE-10 | پیاده‌سازی یکپارچه؛ پذیرش دستگاه باز | Listener بومی، رضایت دوگانه، صف Room، بررسی/ویرایش/حذف و واردسازی تأییدشده؛ چرخه واقعی مجوز و قالب اعلان‌ها نیازمند Device QA |
| NATIVE-11 | پیاده‌سازی و تست خودکار ادغام‌شده | Backup کامل Room/DataStore، رمزگذاری، SAF، Preview/Restore و recovery؛ QA گوشی واقعی باز |
| NATIVE-12 | گزارش‌ها ادغام‌شده؛ پذیرش نهایی باز | Trading/Life/Wellness/Finance و جداسازی حساب/ارز؛ بازبینی صحت و UX نهایی |
| NATIVE-13 | در حال تکمیل | امنیت، دسترس‌پذیری، RTL/LTR، فونت بزرگ، TalkBack و کارایی |
| NATIVE-14 | حذف WebView از Android Runtime انجام‌شده؛ ممیزی نهایی باز | PR #156؛ فقط parity audit، بررسی وابستگی‌های Legacy و Device smoke باقی است؛ توسعه WebView ممنوع |
| NATIVE-15 | مسدود تا عبور از Gateها | publisher در PR #181 ادغام شده؛ آخرین Preview محدود `v0.7.0-preview.2` یک APK unsigned Debug و Wellness-only است؛ RC/Production تا QA و پذیرش نهایی مجاز نیست |
| UX-00…UX-07 | جزئی/در حال تکمیل | PR #191 جهت RTL/LTR را بر اساس locale اصلاح کرد؛ localization کامل و Device QA هنوز باز است |
| مستندات و ریپو | DOC-01..04 ادغام‌شده؛ نگهداری پیوسته فعال | PR #185 و این بازبینی پس از PR #186، STATUS/PLAN/ROADMAP را با main و CI واقعی همگام کردند |

## 4. تسک‌های اولویت‌دار

### P0 — ممیزی و همگام‌سازی مستندات

- [x] **DOC-01 — بازنویسی مرجع اجرایی Plan و Roadmap**
  - نتیجه: اسناد جاری از handoffهای تاریخی جدا و نقش PLAN/MASTER_ROADMAP/STATUS شفاف شد؛ PR #182 ادغام شد.
  - Validation: Documentation Link Check روی PR #182 و PR #184 موفق؛ وضعیت زنده اکنون در STATUS ثبت می‌شود.

- [x] **DOC-02 — تطبیق اسناد محصول و معماری با Native-only**
  - نتیجه: READMEهای دوزبانه، Features، Architecture، Product Scope، MetaTrader guide، Privacy، Install و راهنماهای اصلی با Kotlin/Compose و مرز Legacy همگام شدند؛ PR #182 ادغام شد.
  - Validation: Android Manifest، Native source و build packaging guard بازبینی شد؛ CI Native-only runtime روی main موفق است.

- [x] **DOC-03 — پاک‌سازی ساختار مستندات و فهرست**
  - نتیجه: taxonomy و root allowlist بازبینی شد؛ سندهای جاری/تاریخی تفکیک و PR #182 ادغام شد.
  - Validation: Documentation Link Check موفق؛ هیچ source، Room schema یا workflow به‌عنوان پاک‌سازی مستندات حذف نشد.

- [x] **DOC-04 — همگام‌سازی پیوسته شواهد و Snapshotهای جاری**
  - Scope: پس از هر merge، STATUS/PLAN/ROADMAP و جدول PR/CI با SHA و وضعیت واقعی به‌روز بمانند؛ متن‌های تاریخی از سند جاری جدا باشند.
  - پذیرش: هیچ PR ادغام‌شده به‌عنوان باز نمایش داده نشود؛ Run قدیمی به main جدید نسبت داده نشود؛ تناقض PLAN/ROADMAP/STATUS باقی نماند.
  - فایل‌ها: `docs/STATUS.md`, `docs/PLAN.md`, `docs/MASTER_ROADMAP.md`, `docs/ROADMAP.md`.
  - نتیجه: PRهای #205 و #206 پس از PR #204 ادغام شدند. مستندات با main SHA `36638475059e74094b1b8c811cc9b6a1f7e6df31` همگام شدند؛ Android CI، CodeQL، Documentation link check و safe cleanup پس از merge همگی PASS شدند (Runs: 48122505090، 48122504966، 48122504996، 48122504974).
  - Validation: Documentation link check، Android CI و CodeQL روی PR #206 exact head PASS؛ post-merge main CI روی SHA `36638475059e74094b1b8c811cc9b6a1f7e6df31` نیز PASS.

### P0 — کیفیت و انتشار

- [x] **CI-01 — Native Preview publisher hardening**
  - Scope: بررسی نهایی Workflow انتشار Debug Preview بدون امضای تولیدی.
  - پذیرش: محدود به tagهای `vX.Y.Z-preview.N`؛ Tag دقیقاً روی HEAD جاری main؛ Checkهای main موفق؛ اعتبارسنجی Wrapper/SDK/Room/Native safety؛ APK، SHA-256، SHA و Run metadata ثبت‌شده؛ هر انتشار immutable.
  - نتیجه: پیاده‌سازی workflow، validator و release-notes template در PR #181 ادغام شد؛ head `389a19332da8f5f4803ef67aeffd187fc703bc61` تمام Checkها را پاس کرد. Merge SHA: `3b006eea20df654e5209beb713e7d733c762ede0`. Post-merge main Android CI `48051405629`، CodeQL `48051405663` و Documentation Link Check `48051405493` همگی PASS هستند. Preview محدود `v0.7.0-preview.2` در 2026-12-07 منتشر شده است (Wellness-only، unsigned Debug، منبع `ab14049c2a4ee6d3876e4695b99a947a8aeb5fe9`). انتشار Preview جدید، RC و Production تا عبور از NATIVE-15/Device QA مسدود است.
  - ممنوع: معرفی Preview به‌عنوان Release تولیدی یا اپ کامل.

- [x] **QA-01 — رفع شکست PR #178 بدون تضعیف تست**
  - شاهد: Run `48045732333`، Job `147406289731`، Step 11؛ `testDebugUnitTest` با ۲۰۰ تست، ۱ شکست و ۱ skipped.
  - خطا: `TradingAccessibilityRegressionTest`، خط ۶۴؛ Assertion یافتن متن کارت `XAUUSD • خرید` شکست خورده است. تنظیم RTL در CompositionLocal صریح است؛ بنابراین فرضیه قبلیِ صرفاً RTL نبودن محیط تست، علت اثبات‌شده نیست.
  - اقدام: بررسی semantics و ساختار nested scroll/LazyColumn، fixture معامله و متن واقعی UI؛ بازتولید تست حداقلی؛ اصلاح علت و افزودن Regression Test.
  - نتیجه: افزودن testTag به LazyColumn و اسکرول کانتینر بیرونی پیش از assert؛ PR #178 روی head `fd64f695e2745884a61f1c1d16fa9fc2accf44be` با Android CI `48048649230`، CodeQL `48048649240`، Dependency Review `48048649237`، Docs `48048649218` و Artwork `48048649259` موفق و سپس با merge SHA `98d51cc31821ec4045e29357ad16b5076ecac0a8` ادغام شد. Post-merge main CI `48049541320` و CodeQL `48049541305` نیز PASS شدند.

- [x] **CI-02 — تکمیل dependency refreshهای سازگار و بستن ریسک نسخه‌های قدیمی**
  - PRهای سازگار روی baselineهای جدید بررسی و ادغام شدند: #228 `actions/dependency-review-action@v5`، #229 `actions/setup-go@v7`، #231 Robolectric `4.18.1`، #233 `actions/setup-java@v6` (۸ workflow) و #232 `actions/github-script@v9`.
  - PR #230 (setup-java refresh قدیمی) و #227 (github-script refresh قدیمی) بستهٔ بدون ادغام‌اند و با #233/#232 جایگزین شدند؛ آن‌ها را merged تلقی نکن.
  - #79، #85، #87 و #88 به‌عنوان تغییرات مستقل ناسازگار Gradle/AGP/Kotlin/Navigation/SDK بسته شدند؛ tipهای تاریخی در `docs/SYNC_REPORT.md` حفظ شوند. هر Toolchain upgrade بعدی باید با compatibility matrix یکپارچه و CI مستقل طراحی شود.
  - PR #232 exact head `8294d5c6d31fc13f23a707629ad22fe9f64fce8f`: CI `48258633110`، CodeQL `48258633189`، Docs `48258633065`، Dependency Review `48258633194` و Artwork `48258633134` PASS؛ merge SHA `e78a93963db4f48bbd67ab9bf96a2a66b825c3a0`.
  - Post-merge main e78: CI `48259314748`، CodeQL `48259314811` و cleanup `48259314817` PASS؛ cleanup ۰ حذف / ۱۲۹ حفظ.
  - Issue #224 در 2026-12-09 با reason=completed بسته شد؛ بدنه‌اش برای تمایز #230 closed-unmerged از #233 merged تصحیح شد. فایل `.github/dependabot.yml` دست‌نخورده باقی مانده و schedule هفتگی آن تا تصمیم مالک فعال است.
  - Latest baseline بعدی: PR #234 با head `3a2d51013b3080459d63b9f28ca67df9f96a284b` و merge SHA `765a14ef2ab53b0ee68e6479c8fc6224c055d4bc` تست Compose attribution فونت Settings را اضافه کرد؛ هر پنج exact-head checks موفق شدند. Post-merge CI `48260111185`، CodeQL `48260111148`، Docs `48260111630` و cleanup `48260111092` همگی PASS.
  - Latest baseline: PR #235 با head `ae1cc7bd6c20d9c8c05e43840344505dad78ea6e` و merge SHA `97a654cecc08009ca2d74b2af69d7f99824b27a5`؛ پنج exact-head checks PASS شدند. CI `48261318890` شامل تست Compose، lint، Room schema و Debug APK، CodeQL `48261318521`، Docs `48261318686`، Dependency Review `48261318557` و Artwork `48261318977` همگی موفق‌اند.
  - وضعیت snapshot: صفر PR باز و ۱۱ Issue باز؛ dependency refresh دیگری در صف PR نیست.


### P0 — تجربه و قابلیت‌های Native

- [ ] **UX-00 — پذیرش نهایی بصری و Golden Baselines**
  - پذیرش: همه صفحه‌های اصلی و حالت‌های Empty/Loading/Error/Disabled بررسی شوند؛ Screenshotها از Compose واقعی باشند؛ Baseline فقط پس از بازبینی تغییر مورد انتظار ثبت شود؛ Roborazzi روی head نهایی سبز باشد.

- [ ] **UX-01 — تکمیل Design System**
  - وضعیت سورس: تم‌های System/Light/Dark/AMOLED و palette true-black پیاده‌سازی شده‌اند؛ `TraderColorContrastTest` نسبت 4.5:1 را برای جفت‌های متنی اصلی در هر palette می‌سنجد. Vazirmatn چهار وزن و Inter Variable bundle شده‌اند؛ مجوزهای SIL OFL 1.1 و مستند `docs/FONTS.md` موجودند. انتساب Vazirmatn و Inter و مجوز SIL Open Font License 1.1 در صفحه Settings نمایش داده می‌شود؛ منابع بالادستی و متن کامل مجوزها در `docs/FONTS.md` و `docs/licenses/` نگهداری می‌شوند. مهاجرت همه Screenها به tokenها همچنان ناقص است.
  - پذیرش: Light/Dark/AMOLED، typography فارسی/لاتین، Vazirmatn/Inter، attribution داخل برنامه، spacing/shape/motion، contrast و component gallery در همه صفحه‌های اصلی یکپارچه باشند؛ صفحه‌ای با رنگ/فونت hard-coded خارج از قرارداد باقی نماند.

- [ ] **UX-02 — Registry و Settings**
  - پذیرش: module registry مرجع واحد Navigation، onboarding و Settings باشد؛ dependencyها درست فعال شوند؛ مخفی‌کردن ماژول داده را حذف نکند؛ جست‌وجوی فارسی/انگلیسی و empty state کار کنند؛ تنظیمات Typed و پایدار باشند.

- [ ] **UX-03 — Onboarding و Permission Center**
  - پذیرش: Skip و ادامه بدون مجوز ممکن باشد؛ هر مجوز rationale، اقدام صریح و وضعیت واقعی داشته باشد؛ وضعیت بعد از Resume و Revocation تازه شود؛ هیچ Permission/Settings intent هنگام Compose اولیه اجرا نشود.

- [ ] **UX-04 — Dashboard و Navigation**
  - پذیرش: Today خلاصه دقیق و قابل پیکربندی ارائه دهد؛ routeها از registry پیروی کنند؛ وضعیت Disabled/Empty و بازگشت Navigation پایدار باشد؛ هسته برنامه روزانه در اولویت بماند.

- [ ] **UX-05 — Trading و Reports**
  - پذیرش: ثبت/ویرایش/حذف معامله، فیلترها، جزئیات، نمودارها، empty/error state، فرمت عدد و ارز، تفکیک حساب/ارز و دسترس‌پذیری بررسی شوند؛ مجموع ارز نامشخص جعل نشود.

- [ ] **UX-06 — Planner و Lifestyle**
  - پذیرش: برنامه روزانه/هفتگی، روتین، عادت، خواب، ورزش، آب، تغذیه اختیاری، مطالعه، رویداد و یادآور end-to-end و پایدار باشند؛ انجام فعالیت فقط با ثبت معتبر تأیید شود.

- [ ] **UX-07 — RTL، Accessibility و Performance**
  - پذیرش: ماتریس فارسی/انگلیسی RTL/LTR، اعداد و مقادیر مالی، تاریخ/زمان، Font Scale بزرگ، TalkBack، Touch target، Reduced Motion و پروفایل کارایی روی دستگاه واقعی بررسی شوند. Robolectric جایگزین Device QA نیست.

### P1 — یکپارچگی و پذیرش دستگاه

- [x] **UX-07.a — جهت ریشه‌ای RTL/LTR بر اساس زبان انتخاب‌شده**
  - نتیجه: `TraderJournalTheme` اکنون `settings.localeTag` را دریافت می‌کند و `LayoutDirection` را از Android locale directionality تعیین می‌کند؛ تست Robolectric برای فارسی، عربی، عبری، اردو، انگلیسی، فرانسوی و آلمانی اضافه شد.
  - شاهد: PR #191 ادغام شد؛ head `5b1eff86dbfe73eae00bb3a46cab60efd0e1cf87` تمام Checkها از جمله Android Debug + Room schema و CodeQL را PASS کرد.
  - محدودیت: ترجمه کامل متن‌ها، قالب‌بندی locale-sensitive و Device QA هنوز بخشی از UX-07 باز هستند.

- [x] **NATIVE-06.5 — تکمیل پیاده‌سازی Health Connect Sleep Import و یکپارچگی داده (Device QA باز)**
  - نتیجه: مسیر Native availability و READ_SLEEP opt-in، واردسازی SleepSessionRecord، صفحه‌بندی pageToken، dedupe و حفظ manual rows ادغام شده‌اند.
  - Scope تکمیل‌شده: PR #196 صفحه‌بندی و تست ۱۲۵ session، blank terminal token، repeated token و dedupe را اضافه کرد؛ PR #201 source record ID، provider package، start/end zone offsets را در Room با migration 5→6 و backup schema v3 پایدار کرد. Device QA، DST/overlap و revoke/resume همچنان باز هستند.
  - پذیرش: بیش از ۱۰۰ session بدون truncation؛ blank terminal token پایان صفحه‌ها محسوب شود؛ token تکراری حلقه بی‌نهایت نسازد؛ timestampها از Instant منبع گرفته شوند و offset گمشده حدس زده نشود؛ manual/local rows حفظ شوند؛ منبع و زمان import قابل ممیزی باشد.
  - فایل‌ها: `data/health/HealthConnectSleepReader.kt`، مدل/DAO/Repository مربوط به Health Connect، Room migration 5→6، backup codec و تست‌های reader/repository/backup؛ پیاده‌سازی ساختاریافته در PR #201 ادغام شده است.
  - Validation خودکار: pagination، ۱۲۵ session، duplicate IDs، repeated token، invalid lookback، nullable offsets، repository mapping و backup regression؛ Device QA با Health Connect واقعی، revoke/resume، DST و overlap همچنان لازم است.
  - وضعیت: پیاده‌سازی و persistence ادغام‌شده؛ فقط Device QA و بررسی رفتار واقعی Health Connect/provider باز است.

- [x] **NATIVE-09.5 — تأیید UX و پوشش تست اعتبارسنجی معامله**
  - شاهد Issue #51: یافته قدیمی درباره Java `NativeTradeEntryDialog` به فرم فعلی Kotlin/Compose مربوط نیست. `TradeRecord.init` هم‌اکنون BUY/SELL geometry، مثبت/finite بودن قیمت‌ها و optional بودن SL/TP را enforce می‌کند؛ `TradeRiskCalculatorTest` نیز تست‌های Domain جهت‌دار دارد.
  - Scope: تست end-to-end مسیر Save در `TradeEditorDialog`؛ خطای Domain باید در UI قابل‌فهم نمایش داده شود و داده نامعتبر ذخیره نشود.
  - پذیرش: BUY باید SL < Entry و TP > Entry را برای فیلدهای واردشده رعایت کند؛ SELL برعکس؛ SL/TP خالی مجاز؛ معامله باز بدون Exit/P&L معتبر؛ P/L بدون Exit رد شود؛ هیچ lot/contract precision حدس زده نشود.
  - فایل‌ها: `TradingScreens.kt` و تست‌های Compose/Domain فقط در صورت نیاز.
  - Validation: تست Compose برای invalid BUY/SELL، error feedback، عدم فراخوانی onSave، optional fields و open/closed trade؛ از تکرار validator موجود در UI پرهیز شود.
  - نتیجه: PR #183 تست‌های Compose برای SL نامعتبر BUY، TP نامعتبر SELL، معامله باز بدون SL/TP و P/L بدون Exit را اضافه کرد؛ هر دو تست UI و عدم ذخیره در callback را بررسی می‌کنند. PR #183 ادغام شد و Android CI روی main جدید PASS است.

- [ ] **NATIVE-10.6 — تکمیل قابلیت اطمینان صف MT5 و چرخهٔ بازیابی**
  - شاهد Issue #49: allowlist دقیق، consent coordinator، digest dedupe و Room inbox در main ادغام شده‌اند.
  - Scope: نتیجه capture/persist به‌صورت قابل مشاهده و قابل بازیابی مدیریت شود؛ رویداد pending هرگز بی‌صدا حذف یا به معامله نهایی تبدیل نشود.
  - انجام‌شده: PR #186 سقف ۵۰۰ رویداد pending، جلوگیری از حذف بی‌صدای رویدادهای pending، آزادشدن ظرفیت پس از review، نتیجه‌های صریح duplicate/queue-full و warning پایدار جدا از Room برای queue-full/storage failure را پیاده‌سازی و تست کرد. PR #204 replay همان اعلان پس از ۲۴ ساعت را با یک رویداد منطقی و dedupe تأیید کرد.
  - پذیرش باقیمانده: malformed/grouped/unsupported notification، انتخاب دستی بین چند پوزیشن هم‌نماد، خطای واقعی DB و بازیابی Listener روی دستگاه؛ partial close تا زمان مدل‌سازی حجم باقیمانده در Pending می‌ماند؛ بدون افشای متن خام اعلان.
  - فایل‌ها: MT5 capture coordinator، Inbox repository/DAO، warning state، UI state و تست‌ها.
  - Validation خودکار: تست ظرفیت، عدم eviction، آزادشدن ظرفیت، warning persistence/dismissal، propagation خطای persistence و replay ۲۴ ساعته؛ Device QA فیزیکی همچنان لازم است.

- [x] **NATIVE-10.7 — تطبیق حساب MT5 در واردسازی ژورنال**
  - Scope: جلوگیری از اتصال اعلان خروج یک حساب MT5 به معامله‌ای که از حساب دیگری وارد شده است، بدون شکستن معاملات دستی و داده‌های قدیمی.
  - نتیجه: PR #214 فیلد nullable و اعتبارسنجی‌شده `mt5AccountTicket` را به مدل و `trade_records` افزود؛ migration 6→7 و snapshot تولیدشده Room v7 ثبت شدند. شناسه حساب روی معامله‌ای که از DEAL تأییدشده وارد می‌شود ذخیره می‌شود؛ Repository هنگام Close شناسه حساب را دقیقاً تطبیق می‌دهد و mismatch را رد می‌کند. UI گزینه‌های دارای حساب ناسازگار را پنهان و شماره حساب را به چهار رقم آخر محدود می‌کند.
  - سازگاری: رکوردهای دستی/قدیمی با حساب null حفظ می‌شوند و فقط با انتخاب صریح کاربر قابل انتخاب‌اند؛ هشدار می‌دهیم که حساب آن‌ها به MT5 پیوند نشده است. ویرایش و Full Backup/Restore شناسه اتصال را حفظ می‌کنند؛ بکاپ قدیمی و رکورد قدیمی مقدار null می‌گیرند.
  - Validation: تست mismatch که معامله و رویداد pending را بدون تغییر نگه می‌دارد؛ تست تطبیق مثبت same-account؛ تست migration از نسخه ۱ تا ۷؛ round-trip بکاپ و decode بکاپ legacy. تمام Checkهای exact-head PR #214 روی SHA `442fb555e5aae42cbd7786d7892b1b388001ea57` موفق و PR با merge SHA `cbfd63f9b88771c0c2268176602324200d351fff` ادغام شد.
  - محدودیت: این کار auto-matching تیکت/پوزیشن یا partial-close accounting را پیاده‌سازی نمی‌کند. معامله دستی/قدیمی account-bound نیست و تأیید کاربر همچنان ضروری است؛ Device QA واقعی باز است.

- [x] **NATIVE-10.8 — هم‌راستاسازی UI واردسازی MT5 با نوع رویداد**
  - Scope: UI نباید برای اعلان ORDER عملیاتی را پیشنهاد کند که Repository عمداً رد می‌کند.
  - نتیجه: PR #216 دکمه‌های «ثبت معامله باز» و «ثبت خروج» را فقط برای `DEAL` نمایش می‌دهد؛ `ORDER` همچنان قابل اصلاح، بررسی و حذف است و هیچ مسیر ثبت ژورنال از UI دریافت نمی‌کند.
  - Validation: تست Compose حالت مثبت DEAL (هر دو دکمه موجود) و حالت منفی ORDER (هر دو دکمه غایب، edit/review/delete موجود)؛ exact-head checks روی SHA `93d6cf6db98b7da5f0b7e6a06261146a8a5fe38a` همگی موفق؛ PR با merge SHA `4b8487aa3e08906819da7e6ffd117f5f82cb1da4` ادغام شد. Post-merge Android CI و هر دو CodeQL نیز روی main موفق‌اند.
  - محدودیت: تست Compose جایگزین Device QA برای اعلان واقعی، دسترس‌پذیری، فونت بزرگ و گردش کامل کاربر نیست.

- [x] **NATIVE-10.9 — هم‌راستاسازی کامل انتخاب Close در UI با eligibility Repository**
  - Scope: فهرست انتخاب معامله برای رویداد Close باید دقیقاً با guardهای import سازگار باشد؛ هیچ گزینه‌ای که Repository رد می‌کند نباید به کاربر پیشنهاد شود.
  - پیاده‌سازی در PR #219: فقط DEAL، account ticket عددی معتبر، قیمت/حجم finite و مثبت، معامله باز بدون exit price و closedAt، تطبیق نماد و حساب، تطبیق full-volume با tolerance مشترک، و timestamp رویداد پس از زمان بازشدن معامله. رکورد دستی/قدیمی بدون account binding فقط با انتخاب صریح کاربر باقی می‌ماند؛ حساب منبع و reference ticket در Dialog نمایش داده می‌شود.
  - Regression: رویداد Close نباید معامله‌ای را که exitPrice دارد—even اگر closedAt ناقص باشد—دوباره ببندد؛ تست Repository برای guard و تست domain policy برای eligibility matrix اضافه شده‌اند. Compose UI مستقیماً از همین policy استفاده می‌کند.
  - وضعیت: PR #219 با squash merge SHA `32938b8938373530016a21cea237380b87365cca` ادغام شد؛ head نهایی `a0ff38ac88bc0585f98163ca80377654e91765a9`. تمام Checkهای exact-head PASS شدند و ۲۳۳ تست Android با صفر شکست/یک skipped اجرا شدند؛ دو تست جدید policy نیز PASS شدند. Post-merge Android CI `48197569461` و CodeQL هر دو زبان `48197569460` PASS شدند؛ تسک روی main تأیید شد.
  - فایل‌ها: `Mt5NotificationImportRepository.kt`, `TradingScreens.kt`, `Mt5CloseCandidatePolicy.kt` و تست‌های Repository/domain policy.
  - محدودیت: partial close و auto-match بر اساس position ticket هنوز پیاده‌سازی نشده‌اند؛ partial close باید Pending بماند.
- [ ] **NATIVE-10.5 — MT5 listener lifecycle روی گوشی واقعی**
  - تست: اعطای Android Notification Access، فعال‌سازی رضایت داخل برنامه، دریافت اعلان MT5، لغو هر Gate به‌صورت مستقل، Force-stop/Restart و تأیید عدم Capture پس از خاموش‌شدن هر Gate.
  - پذیرش: فقط بسته‌های MetaTrader مجاز؛ هیچ متن خام/اطلاعات حساس در Log یا Artifact؛ dedupe و retention محدود؛ رویداد مبهم فقط در صف بررسی؛ هیچ معامله بدون تأیید کاربر ساخته نشود.

- [ ] **NATIVE-11.5 — Backup/Restore روی گوشی واقعی**
  - تست: SAF export/import، رمز صحیح/غلط، فایل خراب، توقف فرایند حین Restore، راه‌اندازی مجدد، بازیابی Room و DataStore، زمان‌بندی مجدد Reminder و Recovery UI.
  - پذیرش: داده ناقص/خراب جایگزین داده سالم نشود؛ Recovery قبل از نمایش UI انجام شود.

- [ ] **NATIVE-12.4 — گزارش و صحت مالی**
  - پذیرش: صحت محاسبات با داده مصنوعی و Edge case؛ تفکیک حساب و ISO currency؛ داده نامشخص در مجموع گمراه‌کننده ادغام نشود؛ فیلتر بازه و Empty state تست شود.

- [ ] **NATIVE-13 — Security, Accessibility, Performance**
  - پذیرش: permission/consent، exported components، storage، backup، logs، parser، dependency و attack surface ممیزی؛ TalkBack/RTL/Font Scale و performance profile ثبت شوند.

- [x] **NATIVE-13.1 — Regression semantics و Font Scale برای اجزای مشترک**
  - Scope: اجزای metric/status باید به TalkBack معنای مستقل از رنگ ارائه دهند و در system font scale بزرگ محتوای اصلی را از دست ندهند.
  - پیاده‌سازی: PR #220 تست Compose/Robolectric برای announcement ادغام‌شده `TraderMetricCard`، وضعیت متنی `TraderStatusChip` و نمایش label/value/supporting text در fontScale=2.0 اضافه کرده است.
  - وضعیت: PR #220 با squash merge SHA `8a32dd9a06e04ba82c5d6ee034f0e5f2d8a89b02` ادغام شد؛ تمام Checkهای exact-head موفق‌اند: Android CI `48195324206`، CodeQL `48195324122`، Documentation Link Check `48195324123`، Dependency Review `48195324112` و Artwork `48195324145`. Post-merge Android CI `48196233158` و CodeQL هر دو زبان `48196233352` موفق شدند؛ regression خودکار در main تأیید شد. TalkBack واقعی و font scale روی دستگاه همچنان لازم است.

- [ ] **NATIVE-14 — Native parity و حذف باقیمانده‌های Legacy**
  - پذیرش: هیچ WebView Activity/JS bridge یا asset وبی در APK/runtime نباشد؛ Manifest و Gradle dependency audit؛ smoke test نصب/اجرا/Upgrade/Backup/Reminder/MT5؛ legacy web source فقط در صورت نیاز تاریخی/تست باقی بماند و توسعه محصول روی آن متوقف باشد.

- [ ] **NATIVE-15 — Native Release Candidate**
  - وابستگی: DOC/QA/UX/NATIVE-10..14.
  - پذیرش: تمام Gateهای لازم روی آخرین main؛ Device QA ثبت‌شده؛ Debug Preview مستقل از امضای تولیدی؛ SHA-256 و provenance؛ release notes دقیق؛ هیچ ادعای production signing بدون Secret و workflow مجزا.

### P1/P2 — مخزن و عملیات

- [ ] **GIT-05 — Branch protection / Ruleset برای main**
  - پذیرش: Require PR، required checks واقعی، جلوگیری از force push/deletion و سیاست Review متناسب با مالکیت تک‌نفره.
  - وضعیت مشاهده‌شده: Ruleset `Allow` با شناسه `28878097` در مخزن موجود است، اما `enforcement=disabled` و `rules=[]` دارد. Branch protection API برای اتصال فعلی 403 می‌دهد؛ پس وجود protection فعال را نمی‌توان تأیید کرد.
  - اقدام مالک: در Settings → Rulesets / Branches، وجود قواعد فعال برای `main` را بررسی کند، required checks را پس از مشاهده نام دقیق Workflowها ثبت کند و enforcement را فقط بعد از آزمون Merge Queue/PR فعال کند.
  - محدودیت: تنظیمات Admin از اتصال فعلی قابل اعمال نیست؛ من هیچ قاعده محافظتی را تغییر نداده‌ام.

- [ ] **GIT-06 — Branch inventory تازه و پاک‌سازی امن**
  - پذیرش: هر Branch با PR باز و Diff فایل‌به‌فایل مقایسه شود؛ فقط Branch بدون PR باز، محافظت‌نشده و بدون Commit/File diff منحصربه‌فرد حذف شود؛ ancestry divergence ناشی از squash به‌تنهایی دلیل حذف/ادغام نیست.
  - نتیجه ممیزی جاری: cleanup run `48267979150` موفق؛ `Deleted 0; preserved 82`. یازده exact branch tip مربوط به PRهای merged و merge-reachable در `SYNC_REPORT.md` ثبت شده‌اند تا اجرای بعدی workflow آن‌ها را با re-fetch و open-PR/protection guard حذف کند. سایر شاخه‌های diverged/unique از جمله `chore/disable-dependabot-automation` تا بررسی محتوایی حفظ می‌شوند.
  - وضعیت: بررسی و اجرای پاک‌سازی امن انجام شد؛ بازبینی انسانی و تصمیم درباره شاخه‌های قدیمی diverged همچنان لازم است.

## 5. GitHub Issue tracker alignment

Issueهای باز Native و UX در مسیر اصلی محصول باقی مانده‌اند؛ inventory زندهٔ 2026-12-09 شامل ۱۱ Issue باز، یک PR باز (#236 مستندات)، ۸۲ branch ref و main SHA `d569e45e8084277903785a03f3f88a9f4a0c1dcf` است؛ PRهای #237 و #239 ادغام و PR #238 closed-unmerged/superseded شده است.

| Issue | دامنه جاری |
|---|---|
| #52 | Native Design System، RTL، Accessibility و Device QA |
| #50 | Native Health Connect pagination، timezone و import integrity |
| #49 | Native MT5 dedupe، queue reliability و event review |
| #48 | Native MT5 opt-in و حفظ pending events؛ implementation انجام شده، QA باز |
| #47 | Native Settings و permission lifecycle |
| #46 | Health Connect Native sleep import و Device QA |
| #45 | Native MT5 consent controls و lifecycle QA |
| #44 | Native onboarding، settings و permission acceptance |
| #32 | Native runtime parity و Device QA |
| #31 | UX umbrella برای معیارهای Native UX-00…07 |
| #4 | Native Today dashboard acceptance |
| #224 | dependency refresh — completed و closed در 2026-12-09 |
| #225 | branch cleanup 404 race — completed و closed در 2026-12-09 |

Issue #51 پس از تکمیل اعتبارسنجی Native trade form و ادغام PR #183 بسته شد. Issueهای #53 و #29 (PWA)، #2 (Legacy WebView baseline) و #30 (مهاجرت مخزن قدیمی) با دلیل not planned بسته شدند؛ هیچ Repository خارجی حذف یا Archive نشده است.



## 6. PRهای باز و تصمیم جاری

### ادغام‌شده در این reconciliation
- #228 — `actions/dependency-review-action@v5`؛ merged.
- #229 — `actions/setup-go@v7`؛ merged.
- #231 — Robolectric `4.18.1`؛ merged.
- #233 — `actions/setup-java@v6` در ۸ workflow؛ merge SHA `07d7846775a28ac54f2530c4e3ea794b664e27b9`.
- #232 — `actions/github-script@v9`؛ merge SHA `e78a93963db4f48bbd67ab9bf96a2a66b825c3a0`.
- #234 — Settings bundled-font attribution Compose regression؛ merge SHA `765a14ef2ab53b0ee68e6479c8fc6224c055d4bc`.
- #235 — Today loading / explicit empty-state Compose regressions؛ merge SHA `97a654cecc08009ca2d74b2af69d7f99824b27a5`.
- #239 — Evidence-based squash-merged branch cleanup؛ merge SHA `41531f82b5e9e0d850c722bfb1c42b564686cdc4`; cleanup run `48265932429` removed 53 / preserved 82.
- #226 — 404-safe cleanup race fix؛ merged؛ post-merge cleanup سبز است و Issue #225 بسته شد.
- #223، #221، #220، #219 و workstreamهای Native قبلی نیز طبق تاریخچهٔ main ادغام شده‌اند.

### باز
- PR #236 — docs reconciliation/reference audit باز است و باید exact-head CI/CodeQL و سایر required checks را PASS کند. PR #237 MT5 grouped-alert/ambiguous-close regression tests با موفقیت ادغام شد؛ PR #239 نیز ادغام و PR #238 نسخهٔ اولیهٔ ضعیف‌تر بدون ادغام بسته شد.
- #230 و #227 closed-unmerged هستند؛ به‌روزرسانی‌های جایگزین #233 و #232 ادغام شده‌اند.
- #79، #85، #87 و #88 closed-incompatible هستند؛ branch tipهای آن‌ها به‌عنوان سابقه حفظ شده‌اند.
- باز بودن Issueهای Native به معنی PR قابل ادغام نیست؛ UX و Device QA در Issueهای #4، #31، #32، #44–#50 و #52 ادامه دارند.

PR صرفاً با بازبودن یا سبز بودن Check قدیمی قابل Merge نیست؛ mergeability و تمام required checks باید روی آخرین head بررسی شوند.



## 7. ترتیب توسعه موازی و Integration

| Workstream | مالکیت | وابستگی/تداخل |
|---|---|---|
| مستندات DOC-04 | docs و README | نگهداری پیوسته STATUS/PLAN/ROADMAP پس از هر ادغام |
| NATIVE-09.5 | تست Trading اختصاصی | PR #183 ادغام‌شده؛ برای regression بعدی به تست‌های Compose موجود اضافه شود |
| CI-01 | release workflow و release docs | Workflow انتشار؛ با CI-02 در فایل‌های Workflow تداخل نکند |
| UX-00/01 | Design System و golden tests | Theme/Components؛ UX-02 روی Theme هم‌زمان ننویسد |
| UX-02/03 | Registry/Settings/Onboarding | Navigation/Settings/Manifest؛ با هم سریالی در فایل مشترک |
| NATIVE-10.5 | تست دستگاه و listener | Manifest/service/consent؛ تغییر مشترک فقط یک مالک |
| NATIVE-11.5 | تست دستگاه Backup | Restore/SAF؛ با تغییرات Room/DI هماهنگ شود |
| UX-04/05/06 | صفحه‌های مستقل Native | مالکیت مجزا بر اساس فایل/ماژول |
| UX-07/NATIVE-13 | تست و ممیزی QA | تست‌های مستقل؛ Workflow مشترک فقط توسط Integrator |

Integrator فقط تغییرات تأییدشده را روی آخرین main ادغام می‌کند. قبل از Merge، فهرست Added/Modified/Deleted باید با Scope PR تطبیق یابد. پس از هر سه تسک یا پایان فاز، اسناد وابسته دوباره همگام شوند.

## 8. Definition of Done

یک تسک فقط وقتی Done است که:
1. معیارهای پذیرش کامل باشند.
2. تست هدفمند و Regression مرتبط موفق باشند.
3. CI اجباری روی آخرین SHA سبز باشد.
4. اسناد و وضعیت قابلیت به‌روز باشند.
5. Commit و PR قابل ردیابی باشند.
6. محدودیت‌های Device QA/Release صادقانه ثبت شوند.

یک فاز فقط بعد از Merge، بررسی post-merge روی main و تکمیل تمام Gateهای فاز Done می‌شود.

## 9. ممیزی مستندات

یافته‌ها و شواهد اصلاح اسناد در [PROJECT_AUDIT_2026-12-08.md](PROJECT_AUDIT_2026-12-08.md) ثبت شده‌اند.

## 10. Handoff

- نقطه شروع: [STATUS.md](STATUS.md)، main SHA `d569e45e8084277903785a03f3f88a9f4a0c1dcf`. Post-merge CI `48267978956` و CodeQL `48267979105` PASS؛ cleanup `48267979150` با ۰ حذف / ۸۲ حفظ PASS شد. یازده exact merged-PR branch tip با SHA کامل و اثبات reachability در `SYNC_REPORT.md` ثبت شده‌اند و اجرای بعدی cleanup آن‌ها را دوباره اعتبارسنجی می‌کند؛ شاخه‌های diverged/unique نیازمند بررسی جداگانه‌اند.
- Dependency refresh (#228/#229/#231/#232/#233)، cleanup race (#226)، Settings font attribution regression (#234) و Today Loading/Empty-state fix (#235) روی main هستند؛ Issueهای #224 و #225 بسته شده‌اند.
- PR #236 آخرین reconciliation اسنادی است؛ پس از Merge و اجرای guarded cleanup، گام محصولی بعدی P0.5 semantic orphan/reference graph، UX acceptance و Device QA واقعی برای MT5، Backup/Restore، Health Connect، reminders و Accessibility است.
- نیاز به مالک: فعال‌سازی Branch protection، ایجاد/انتساب milestones، بررسی امنیت و انجام تست‌های فیزیکی Android/MT5/Backup/Health Connect.
