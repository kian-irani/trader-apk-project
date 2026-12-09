# برنامه اجرایی پروژه — مرجع زنده

> آخرین بازبینی: 2026-12-10؛ مبنا شامل استخراج مستقیم ZIP، تحلیل Legacy و محدوده مصوب P0 تا P4 است.
> مرجع وضعیت: [STATUS.md](STATUS.md) · معیار خروج: [MASTER_ROADMAP.md](MASTER_ROADMAP.md).

## 0. وضعیت اجرایی جاری

- [x] **SCOPE-02.1 تا SCOPE-02.5 — ممیزی منبع Legacy**: ZIP استخراج شد؛ Java/JS/HTML/Manifest/Alarm و ماتریس Legacy→Native بررسی شدند.
- [x] **SCOPE-02.7 — baseline تست Legacy**: 19 assertion در `node tests/mt.js` روی آرشیو استخراج‌شده PASS شدند؛ این نتیجه فقط baseline Legacy است.
- [x] **SCOPE-02.8 — مرز شواهد تصویری**: ZIP سه تصویر رابط دارد و تصویر خام اعلان ندارد؛ fixture متنی به‌عنوان اعلان واقعی ناشناس‌شده معرفی شده است.
- [ ] **SCOPE-02.6 — fixtureهای Kotlin**: ساخت fixture ناشناس برای تمام grammarها، حالت‌های malformed و eventهای نامرتب.
- [ ] **P1 — MT5 engine**: parser operation/type، related ticket، Position Modified، matching قطعی، replay و SL/TP history.
- [ ] **P2 — automatic planner**: قالب‌های versioned، generator قطعی، Preview، conflict resolution و regeneration امن.
- [ ] **P3 — Welcome/Settings**: wizard قابل Resume، preview برنامه اولیه و Settings با منبع حقیقت واحد.
- [ ] **P4 — UI/UX and QA**: یکپارچگی screenها، RTL/LTR، font scale، TalkBack، state matrix و Debug APK.
- [ ] **CI gate**: همه Required Checks باید روی آخرین exact PR head اجرا و موفق شوند؛ نتیجه SHA قدیمی قابل استفاده نیست.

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
| NATIVE-01/02/04 | Implemented | تصمیم Native، Kotlin/Compose، Domain، Room/DataStore/Repository و Toolchain پایه در main |
| NATIVE-03 + UX-02/03 | Base integrated; full onboarding/settings completion planned | هسته Onboarding، Settings، module registry و Permission Center موجود است؛ معرفی چندمرحله‌ای، پروفایل اولیه، تنظیمات کامل و تولید برنامه از اطلاعات شروع هنوز باید تکمیل و آزمون شوند |
| NATIVE-05/06/07/08 | Core integrated; automatic template planner planned | Today/Planner/Calendar/Checklist، Life/Wellness/Personal و Health Connect موجودند؛ کاتالوگ قالب‌های آماده و موتور تولید/بازتنظیم خودکار برنامه هنوز پیاده‌سازی نشده است |
| NATIVE-09 + UX-05 | Core integrated; acceptance open | ژورنال دستی، validation و گزارش‌های پایه موجود؛ محاسبات/ارز/حساب/UX نهایی باز |
| NATIVE-10 | Capture/review integrated; parser and matching parity incomplete | Listener، رضایت دوگانه، inbox و واردسازی تأییدشده موجودند؛ استخراج کامل operation/order type، تغییرات SL/TP و تطبیق ticket محور خودکار هنوز پیاده‌سازی نشده‌اند |
| NATIVE-11 | Implemented; physical QA open | encrypted Room/DataStore backup، SAF و crash recovery؛ پذیرش واقعی دستگاه باز |
| NATIVE-12 | Integrated; correctness/UX open | گزارش‌های Trading/Life/Wellness/Finance ادغام شده‌اند؛ صحت و edge caseها باز |
| NATIVE-13 + UX-00…07 | Partial | PR #256 توکن‌های spacing را در دو صفحه مهاجرت داد؛ PR #257 آزمون 1.3x Today/Trading و PR #258 assert صریح RTL را افزودند؛ PR #259 رضایت دو مرحله‌ای MT5 را regression-test کرد؛ migration تمام screenها، localization، TalkBack و performance/device QA باز |
| NATIVE-14 | Runtime boundary complete; final audit open | WebView Activity/JS bridge از Runtime حذف شده؛ dependency/artifact و device smoke باز |
| NATIVE-15 | Blocked | RC کامل تا عبور از تمام کیفیت‌سنجی‌ها و Device QA مجاز نیست |

## 4. برنامه مصوب تکمیل محصول — 2026-12-10

این محدوده با تأیید مالک محصول فعال شده است. ترتیب زیر مبنای اجراست؛ هر ردیف به PR کوچک و مستقل شکسته می‌شود و هیچ قابلیت Planned نباید در FEATURES به‌عنوان تحویل‌شده معرفی شود.

### P0 — تثبیت مبنا و حفظ قابلیت‌های نسخه اولیه
- [x] **SCOPE-01 — ثبت محدوده مصوب در اسناد مرجع**: PLAN، MASTER_ROADMAP، FEATURES، CHANGELOG و راهنماهای مرتبط باید یک تعریف واحد از MT5، برنامه‌ریز، Onboarding و Settings داشته باشند.
- [ ] **SCOPE-02 — ماتریس تطبیق Legacy با Native**: رفتارهای MtListener.java، mt.js، tests/mt.js، Alarms.java، MainActivity.java و بخش‌های کاربردی index.html را به قابلیت‌های Native نگاشت کن؛ موارد موجود، ناقص، حذف‌شده و خارج از Scope را جدا کن. کد WebView/JavaScript به APK برنمی‌گردد.
- [ ] **SCOPE-03 — استخراج fixtureهای امن**: نمونه‌های اعلان و سناریوهای نسخه اولیه را با شناسه‌های ساختگی/ماسک‌شده به تست‌های Kotlin منتقل کن؛ متن خام یا شماره حساب واقعی در سورس، Log یا Artifact قرار نگیرد.

### P1 — موتور MT5: تشخیص، تطبیق و به‌روزرسانی امن
- [ ] **MT5-01 — Parser رویدادهای Order**: added/modified/canceled/expired و جهت Buy/Sell را استخراج کن؛ نوع سفارش را به MARKET، LIMIT، STOP و STOP_LIMIT تفکیک کن؛ قیمت Market را با قیمت Pending اشتباه نگیر.
- [ ] **MT5-02 — Parser تغییر پوزیشن و SL/TP**: قالب old -> new را برای SL و TP بخوان؛ مقدار ناموجود را از صفر صریح تفکیک کن؛ صفر به معنی حذف حد است، نه «داده موجود نیست».
- [ ] **MT5-03 — مدل رویداد ساختاریافته**: operation، order type، order/deal/position ticket، account/server identity، symbol، side، volume، price و تغییرات قبل/بعد را با nullableهای روشن مدل کن؛ داده ناموجود را حدس نزن.
- [ ] **MT5-04 — تطبیق قطعی و idempotent**: اولویت تطبیق بر اساس server/account و ticketهای معتبر باشد؛ symbol/side/volume/time فقط guard تکمیلی باشند. duplicate و out-of-order بی‌اثر یا Pending شوند؛ چند کاندیدای ممکن هرگز خودکار انتخاب نشوند.
- [ ] **MT5-05 — به‌روزرسانی ژورنال با بازبینی کاربر**: SL/TP فعلی را از مقادیر اولیه جدا نگه دار؛ تاریخچه تغییرات و زمان رویداد حفظ شود؛ تغییر تشخیص‌داده‌شده ابتدا Preview/Review شود و فقط با تأیید کاربر به رکورد ژورنال اعمال شود.
- [ ] **MT5-06 — برابری رفتار با موتور اولیه**: dedupe، ترتیب‌بندی دسته‌ای/تک‌به‌تک، pending order، خروج قبل از ورود، تغییر چندباره SL/TP، خروج جزئی و محاسبه R بر پایه حد اولیه را با تست‌های مصنوعی ارزیابی و به‌صورت امن منتقل کن. هر موردی که مدل فعلی پشتیبانی نمی‌کند تا تکمیل تست‌ها Pending بماند.
- [ ] **MT5-07 — تست رگرسیون و حریم خصوصی**: سناریوهای LiteFinance موجود در بسته مرجع را با داده ساختگی بازسازی کن؛ تست parser، repository، ambiguity، duplicate، out-of-order، حذف SL/TP، account mismatch و عدم ذخیره متن خام را اضافه کن.
- [ ] **MT5-08 — پذیرش روی دستگاه**: grant/revoke هر دو Gate، restart/reconnect، اعلان واقعی MT5، اعلان گروهی و privacy/log review روی Galaxy A53؛ این مورد Needs-User است.

### P2 — برنامه‌ریز خودکار و قالب‌های آماده
- [ ] **PLAN-01 — مدل تنظیمات برنامه‌ریز**: زمان بیداری/خواب، منطقه زمانی، روزهای فعال، نوع روز (معاملاتی/غیرمعاملاتی/تمرین/استراحت)، نمادها، پنجره‌های بازار، Pre-market و Post-market را به تنظیمات پایدار و قابل ویرایش وصل کن.
- [ ] **PLAN-02 — کاتالوگ قالب‌های داخلی**: قالب روز معاملاتی، روز بدون معامله، تمرین/Backtest، تعطیل و استراحت را با بلوک‌های آماده ورزش، آماده‌سازی بازار، پنجره‌های معاملاتی، مرور اخبار، ژورنال، مطالعه، خانواده و استراحت بساز.
- [ ] **PLAN-03 — تولید برنامه با Preview**: از تنظیمات و قالب انتخاب‌شده، برنامه روزانه/هفتگی پیشنهادی تولید کن؛ تداخل‌ها، زمان‌های نامعتبر و محدودیت‌های زمانی را نمایش بده؛ قبل از ذخیره، امکان ویرایش و تأیید بده.
- [ ] **PLAN-04 — بازتنظیم ایمن**: تغییر ساعت خواب، پنجره بازار یا روز تمرین فقط فعالیت‌های آینده و تولیدشده را بازتنظیم کند؛ سوابق انجام‌شده، رویدادهای شخصی و تغییرات دستی بدون اجازه حذف یا جابه‌جا نشوند.
- [ ] **PLAN-05 — زمان و تست**: timezone/DST، مرز روز، نیمه‌شب، تعطیلات، تعارض، تکرار، و حفظ داده در تولید مجدد را تست کن؛ یادآور هرگز به‌معنی انجام فعالیت ثبت نشود.

### P3 — Onboarding کامل و Settings مرجع
- [ ] **ONB-01 — Welcome و معرفی محصول**: صفحه خوشامد حرفه‌ای، معرفی Life Planner/Trading Journal/MT5 اختیاری، توضیح Local-first و مسیر شروع؛ فارسی و انگلیسی، RTL/LTR و قابل عبور.
- [ ] **ONB-02 — راه‌اندازی هدایت‌شده**: پروفایل پایه، ساعت خواب/بیداری، روزهای فعال، تمرین، بازارها، نمادها، timezone و انتخاب قالب را مرحله‌ای دریافت کن؛ امکان ردکردن بخش اختیاری و ادامه بدون مجوز وجود داشته باشد.
- [ ] **ONB-03 — Preview برنامه اولیه**: خروجی PLAN-03 را پیش از پایان راه‌اندازی نمایش بده؛ کاربر بتواند ویرایش، تأیید یا بعداً از Settings اصلاح کند.
- [ ] **SET-01 — گروه‌بندی Settings**: عمومی/زبان/زمان، ظاهر، برنامه روزانه، ترید، ریسک، اعلان‌ها، MT5، سلامت، ماژول‌ها، پشتیبان‌گیری و حریم خصوصی؛ فقط گزینه‌های واقعاً پیاده‌شده فعال باشند.
- [ ] **SET-02 — منبع حقیقت تنظیمات**: تنظیمات Typed و پایدار باشند؛ Onboarding و Settings از یک Repository/مدل استفاده کنند؛ reset و تغییر ماژول داده کاربر را پاک نکند.
- [ ] **SET-03 — Permission Center**: وضعیت واقعی دسترسی‌ها، دلیل، اقدام on-use و مسیر لغو را نشان بده؛ مجوز جدید بدون تأیید مالک اضافه نشود.

### P4 — تکمیل UI/UX و پذیرش
- [ ] **UX-15 — بازبینی تمام جریان‌ها**: Welcome، Onboarding، Today، Planner، Trading، MT5 Inbox، Reports و Settings را با Design System مشترک یکپارچه کن؛ header/tab تکراری و ورودی‌های بی‌دلیل دستی حذف شوند.
- [ ] **UX-16 — حالت‌های کامل صفحه**: Empty/Loading/Error/Disabled/Permission denied/No data و راهنمای شروع برای هر ماژول؛ هیچ کنترل نمایشی یا بی‌عملکرد باقی نماند.
- [ ] **QA-15 — تست خودکار**: unit/domain/repository/Compose regression برای جریان‌های جدید، فارسی/انگلیسی، RTL/LTR، Font Scale، TalkBack semantics و حفظ داده.
- [ ] **QA-16 — نسخه آزمایشی**: پس از سبزشدن Checkهای exact-head و CI روی main، Debug APK unsigned از CI برای نصب مالک آماده شود؛ ساخت APK ادعای Device QA یا Release نیست.
- [ ] **QA-17 — پذیرش فیزیکی**: نصب/ارتقا و سناریوهای واقعی روی Galaxy A53 توسط مالک؛ نتیجه و ایرادها قبل از RC ثبت شوند.

### قواعد تغییر داده و معماری برای این محدوده
- تا حد امکان از مدل‌ها و Repositoryهای فعلی استفاده کن؛ برای هر Room change، snapshot تولیدشده، migration، data-preservation test، backup codec version bump و backward-compatible restore test اجباری است.
- ترجیحات و قالب‌های قابل تنظیم کاربر در ذخیره‌سازی محلی بمانند؛ هیچ Backend، INTERNET، Analytics، حساب آنلاین یا Cloud SDK اضافه نشود.
- MT5 فقط‌خواندنی است: هیچ سفارش یا پوزیشنی باز/بسته/ویرایش نمی‌شود؛ import ژورنال فقط پس از Review و تأیید کاربر انجام می‌شود.
- هر PR یک concern، ترجیحاً کمتر از ۳۰۰ خط تغییر؛ مستندات رفتار/Scope در همان PR به‌روزرسانی شوند.
- معیار پایان هر زیرمرحله: تست‌های مرتبط و همه Required Checks روی exact head سبز؛ سپس squash merge و بررسی CI روی main.


## 4A. ریزتسک‌های اجرایی و وابستگی‌ها (مرجع اجباری اجرا)

> این بخش عمداً از عنوان‌های کلی به کارهای کوچک قابل تحویل شکسته شده است. هر ریزتسک باید در PR، commit، test و status قابل ردیابی باشد. «بررسی شد» بدون فایل/شاهد و «کار می‌کند» بدون تست، Done نیست.

### P0 — Legacy audit و آماده‌سازی fixture
- [x] **SCOPE-02.1 — استخراج مستقیم آرشیو**: ZIP واقعاً استخراج شد؛ 35 ورودی بررسی شدند و فایل‌های MtListener.java، mt.js، tests/mt.js، index.html، MainActivity.java، Alarms.java و AndroidManifest.xml بازبینی شدند. هیچ SHA/file inventory جداگانه‌ای در سند زنده نگهداری نمی‌شود؛ مرجع جزئیات docs/LEGACY-WEBVIEW-ANALYSIS.md است.
- [x] **SCOPE-02.2 — ممیزی HTML داخل ZIP**: هشت مقصد Today/Checklist/Journal/Rules/Positions/Reports/Advanced Analytics/Routine Builder، توابع کلیدی، storage helper و key allowlist، reminder hooks، backup/restore، CSV و ICS در LEGACY-WEBVIEW-ANALYSIS.md ثبت شدند؛ مسیر قیمت بیرونی XAUUSD صریحاً Out of scope است.
- [x] **SCOPE-02.3 — ممیزی مستقیم MT5 Legacy**: Regex و grammar مربوط به Order/Deal/Position Modified، queue با سقف 500، dedupe زمانی، sort/rank، state machine و assertionهای tests/mt.js استخراج شدند؛ محدودیت‌ها و regressionهای پوشش‌نداده‌شده نیز ثبت شدند.
- [x] **SCOPE-02.4 — ممیزی Activity/Alarm/Manifest**: WebView bridge، pending queue، file picker، Tehran weekly alarm، تأخیر 15 دقیقه، reschedule پس از BOOT_COMPLETED/MY_PACKAGE_REPLACED و permissionهای Legacy بررسی شدند؛ INTERNET و USE_EXACT_ALARM و سایر permissionهای قدیمی به Native منتقل نمی‌شوند.
- [x] **SCOPE-02.5 — ماتریس Legacy→Native**: رفتارهای Planner، Journal، Risk، Reports، MT5، Alarm و Web-only با مسیر Native فعلی، تست موجود، gap و Out-of-scope در docs/LEGACY-WEBVIEW-ANALYSIS.md نگاشت شدند؛ هر قابلیت Planned از Integrated تفکیک شد.
- [ ] **SCOPE-02.6 — fixtureهای ناشناس Kotlin**: از هشت رشته موجود tests/mt.js فقط نمونه‌های ساختگی بساز؛ account/server/ticket و timestamp را جایگزین کن؛ fixture جدا برای هر Operation، چهار Order Type، Deal entry/exit/zero-profit، Position Modified، explicit SL/TP removal و malformed بساز؛ هیچ login واقعی یا raw payload در production/log ذخیره نشود.
- [x] **SCOPE-02.7 — baseline regression Legacy**: `node tests/mt.js` روی فایل‌های استخراج‌شده اجرا شد؛ 20 assertion چاپ‌شده PASS شدند (batch، one-by-one، reversed batch، redelivery/dedupe، pending، exit-before-entry، late SL، widened SL، partial close و unknown format). محدودیت replay برای اصلاحات دیررس و fixtureهای Kotlin همچنان باز هستند؛ جزئیات در بخش 5 تحلیل Legacy ثبت شده‌اند.
- [x] **SCOPE-02.8 — مرز شواهد تصویری**: ZIP سه تصویر UI دارد و هیچ تصویر خام اعلان MT5 ندارد؛ توضیح tests/mt.js می‌گوید رشته‌های fixture از اعلان واقعی گوشی مالک آمده و شماره حساب جایگزین شده است. تطبیق تصویری با عکس اعلان تا دریافت فایل عکس مستقل قابل ادعا نیست.

### P1 — MT5 parser، مدل و تطبیق
- [x] **MT5-01.1 — grammar inventory از سورس واقعی**: grammar دقیق Legacy برای سرآیند account، Order operation/type، Deal/profit/related order و Position Modified old→new استخراج شد؛ gapهای Native در docs/LEGACY-WEBVIEW-ANALYSIS.md ثبت شدند.
- [ ] **MT5-01.2 — normalization**: فاصله، case، اعداد، جداکننده اعشار، نماد suffix/prefix و متن چندخطی را normalize کن؛ متن اصلی فقط در حافظه parser بماند.
- [ ] **MT5-01.3 — order operation parser**: Added/Modified/Canceled/Expired را استخراج کن؛ رویداد ناشناخته به UNKNOWN/Pending برود.
- [ ] **MT5-01.4 — order type parser**: Market/Limit/Stop/Stop Limit و Buy/Sell را جداگانه استخراج کن؛ type و side مستقل باشند.
- [ ] **MT5-01.5 — price semantics**: entry price، trigger price، execution price و deal price را جدا کن؛ برای Market بدون قیمت معتبر مقدار جعلی نساز.
- [ ] **MT5-01.6 — ticket extraction**: order/deal/position ticket را مستقل نگاشت کن؛ ticket به String بماند تا overflow یا leading-zero از بین نرود.
- [ ] **MT5-01.7 — account/server identity**: account alias، login حساس و server را جدا نگه دار؛ شناسه حساس در UI/log mask شود؛ matching فقط با identity معتبر انجام شود.
- [ ] **MT5-01.8 — position-modified parser**: قالب old -> new را برای SL و TP جدا parse کن؛ تغییر هم‌زمان هر دو حد و تغییر یک حد با حفظ دیگری تست شود.
- [ ] **MT5-01.9 — null/zero semantics**: سه حالت Unspecified، Set(value) و Remove(0 صریح) را مدل کن؛ فیلد غایب در پیام به‌اشتباه صفر تلقی نشود.
- [ ] **MT5-01.10 — volume/deal semantics**: حجم deal، حجم اولیه و حجم باقی‌مانده را جدا کن؛ partial close به close کامل تبدیل نشود.
- [ ] **MT5-01.11 — Added Market fixtures**: Buy و Sell، SL/TP موجود/غایب، فاصله‌های متفاوت و قیمت market بدون عدد را جدا تست کن؛ قیمت اجرا از قیمت سفارش استنتاج نشود.
- [ ] **MT5-01.12 — Pending order fixtures**: Buy/Sell Limit، Buy/Sell Stop و Buy/Sell Stop Limit را با trigger price، volume، SL و TP تست کن؛ ترتیب واژه‌های نوع سفارش دقیقاً با fixture تطبیق داشته باشد.
- [ ] **MT5-01.13 — Order lifecycle fixtures**: Canceled، Cancelled، Expired و Modified را برای سفارش pending و market تست کن؛ cancel/expire نباید پوزیشن اجراشده را ببندد.
- [ ] **MT5-01.14 — Modified Order semantics**: old/new price و SL/TP سفارش را جدا parse کن؛ تغییر سفارش معلق را به‌اشتباه Position Modified تلقی نکن.
- [ ] **MT5-01.15 — Deal semantics**: Deal entry با profit غایب، close با profit مثبت/منفی، close با profit صفر و پیام دارای based-on-order ticket را جدا تست کن؛ وجود profit صفر را با نبود profit یکی نگیر.
- [ ] **MT5-01.16 — Position Modified fixtures**: old/new SL و TP را در حالت تغییر هر دو، فقط SL، فقط TP، حفظ یک حد و صفر صریح تست کن.
- [ ] **MT5-01.17 — parser strictness**: پیام ناقص، suffix اضافه، چندخطی، duplicate field، عدد نامعتبر، symbol suffix و فاصله‌های متفاوت را تست کن؛ Regex نباید prefix معتبر را از پیام نامعتبر بپذیرد.
- [ ] **MT5-01.18 — numeric/currency compatibility**: profit منفی/صفر، currency معتبر/نامعتبر و جداکننده هزارگان مطابق fixture را تست کن؛ قالب ناشناخته به Pending برود، نه parse حدسی.
- [ ] **MT5-02.1 — typed event model**: event typeهای مستقل OrderAdded/Modified/Canceled/Expired، DealExecuted و PositionModified تعریف کن؛ parser مستقیماً Room/Journal را تغییر ندهد.
- [ ] **MT5-02.2 — parse diagnostics**: reason code برای UnsupportedFormat/MissingTicket/ConflictingFields/InvalidNumber بساز؛ فقط فیلد ساختاریافته و digest ذخیره شود.
- [ ] **MT5-02.3 — parser unit matrix**: هر event type در حالت کامل، ناقص، چندخطی، case متفاوت، عدد نامعتبر و متن اضافی تست شود.
- [ ] **MT5-02.4 — Legacy fixture parity tests**: fixtureهای SCOPE-02.6 را به parser Kotlin وصل کن؛ تمام 8 رشته مرجع و سناریوهای افزوده‌شده خروجی ساختاریافته مورد انتظار داشته باشند.
- [ ] **MT5-02.5 — batch/order parity**: یک مجموعه event را به‌صورت batch، تک‌به‌تک، معکوس و duplicate تحویل بده؛ نتیجه نهایی باید deterministic و بدون double import باشد.
- [ ] **MT5-03.1 — مدل lifecycle**: order/deal/position را entity مفهومی مستقل نگه دار؛ یک ticket مشترک برای هر سه نوع استفاده نکن.
- [ ] **MT5-03.2 — identity guard**: account/server mismatch، symbol mismatch و side mismatch را رد کن؛ نبود identity یا ticket را auto-match نکن.
- [ ] **MT5-03.3 — exact ticket matching**: ticket + account/server معتبر را اولویت قطعی قرار بده؛ چند حساب/سرور candidate فقط Review.
- [ ] **MT5-03.4 — fallback matching policy**: symbol/side/volume/time فقط برای candidate list باشند، نه auto-apply؛ confidence score مجوز تغییر خودکار ژورنال نیست.
- [ ] **MT5-03.5 — idempotency**: fingerprint ساختاریافته و unique constraint/transaction را بررسی کن؛ duplicate یک event نباید دو معامله یا دو history بسازد.
- [ ] **MT5-03.6 — out-of-order replay**: event قبل از open deal، cancel پس از modified و position update قبل از deal را Pending نگه دار و پس از رسیدن مرجع دوباره resolve کن.
- [ ] **MT5-03.7 — exact identity scope**: server و account کامل/محلی را در تطبیق لحاظ کن؛ چهار رقم آخر فقط برای نمایش masked است و هرگز کلید تطبیق یکتا نیست.
- [ ] **MT5-03.8 — related ticket matching**: order ticket، deal ticket و position identifier را جدا نگه دار؛ based-on-order و position reference را در صورت وجود مستقل parse و match کن.
- [ ] **MT5-03.9 — ambiguous candidate policy**: دو پوزیشن هم‌نماد/هم‌جهت/هم‌حجم را fixture کن؛ matcher باید ambiguity برگرداند و هیچ candidate را خودکار انتخاب نکند.
- [ ] **MT5-03.10 — late-event replay**: رویداد Position Modified یا Close که قبل از ورود رسیده است پس از ورود دوباره resolve شود؛ replay idempotent و محدود به account/server/ticket دقیق باشد.
- [ ] **MT5-04.1 — Initial/Current fields**: SL/TP اولیه و فعلی را مستقل مدل کن؛ R و risk-at-entry فقط از مقادیر اولیه محاسبه شوند.
- [ ] **MT5-04.2 — change history**: هر تغییر شامل before/after، event time، ticket، source event و review state باشد؛ history append-only باشد.
- [ ] **MT5-04.3 — review proposal**: تغییر پیشنهادی را قبل/بعد و معامله هدف نشان بده؛ تأیید/رد/ویرایش صریح کاربر الزامی است.
- [ ] **MT5-04.4 — journal transaction**: تأیید، اعمال تغییر و علامت‌گذاری event در transaction اتمیک باشد؛ Crash یا دوبار کلیک باعث دوبار اعمال نشود.
- [ ] **MT5-04.5 — partial close**: حجم بسته‌شده و باقی‌مانده و چند deal خروجی را ثبت کن؛ مجموع حجم خروج از حجم اولیه بیشتر نشود.
- [ ] **MT5-04.6 — initial-risk regression**: تغییر چندباره SL، حذف SL، جابه‌جایی به BE و partial close نباید R اولیه/ریسک اولیه را بازنویسی کند.
- [ ] **MT5-04.7 — order-vs-position update**: Modified Order فقط Order state را تغییر دهد؛ فقط Position Modified با identity معتبر می‌تواند current SL/TP پوزیشن را تغییر دهد.
- [ ] **MT5-04.8 — explicit SL/TP removal**: Set(value)، Remove(0 صریح) و Unspecified را جدا ذخیره کن؛ حذف SL نباید initial SL یا R تاریخی را پاک کند.
- [ ] **MT5-04.9 — entry/exit import guard**: repository متدهای open و close را با event semantics سازگار کن؛ close-like DEAL نباید به‌عنوان ورود جدید و entry-like DEAL نباید به‌عنوان خروج ثبت شود.
- [ ] **MT5-05.1 — Room impact audit**: پیش از migration، مدل فعلی و backup codec را بررسی کن؛ اگر مدل کافی است schema تغییر نده.
- [ ] **MT5-05.2 — Room migration (conditional)**: فقط در صورت نیاز schema را افزایش بده؛ migration، schema snapshot، old DB fixture، data-preservation و backup round-trip اضافه کن.
- [ ] **MT5-05.3 — inbox UI**: نوع رویداد، status، ticket ماسک‌شده، account alias، candidate و علت ambiguity را نشان بده؛ raw text ذخیره/نمایش نشود.
- [ ] **MT5-05.4 — lifecycle/device tests**: opt-in دوگانه، grant/revoke، process death، reboot، reconnect، queue full و notification grouping را تست کن.
- [ ] **MT5-05.5 — privacy audit**: Logcat، crash report، Room، backup، UI و test artifacts را برای raw notification text/login بررسی کن.
- [ ] **MT5-05.6 — listener source/payload coverage**: package allowlist، Group Summary، notification key، EXTRA_BIG_TEXT/EXTRA_TEXT و payload خالی/چندخطی را تست کن؛ متن اعلان فقط پس از دو consent gate خوانده شود.
- [ ] **MT5-05.7 — bounded queue and acknowledgement**: سقف Inbox، retention، duplicate notification key، redelivery و پاک‌سازی reviewed events را تست کن؛ دریافت هر 5 ثانیه نباید کل تاریخچه را بی‌نهایت reprocess کند.
- [ ] **MT5-05.8 — revoke race and process lifecycle**: revoke قبل از callback، حین parse و پیش از persist؛ process death/restart و listener reconnect را تست کن؛ پس از revoke هیچ Room write مجاز نیست.

### P2 — Planner templates و generator
- [ ] **PLAN-01.1 — input model**: wake/sleep، timezone، active/rest days، workout days، template type و duration را با validation تعریف کن.
- [ ] **PLAN-01.2 — trading settings model**: symbol، broker server timezone، market timezone، session windows، news blocks و chart timepoints را از کاربر بگیر؛ timezone بازار و GMT بروکر را یکی فرض نکن.
- [ ] **PLAN-01.3 — fixed commitments**: personal events، appointments و work/family blocks را non-movable constraint مدل کن.
- [ ] **PLAN-01.4 — activity provenance**: هر planner item دارای source=template/recurring/manual/personal و generation batch ID باشد.
- [ ] **PLAN-02.1 — template catalog**: قالب Trading Day، No-Trade Day، Pre-market، Practice/Backtest، Post-market، Rest Day و Personal Day را versioned تعریف کن.
- [ ] **PLAN-02.2 — activity catalog**: بیداری، آب/صبحانه، ورزش/ریکاوری، مطالعه، تمرین چارت، اخبار، Pre-market، پنجره لندن/آمریکا، ژورنال، خانواده، تفریح و خواب را با duration/flexibility تعریف کن.
- [ ] **PLAN-02.3 — editable templates**: زمان و مدت block قابل تغییر باشد؛ ویرایش کاربر نسخه پیش‌فرض داخلی را mutate نکند.
- [ ] **PLAN-02.4 — weekday variants**: تعطیلی بازار، آخر هفته، روز بدون ترید، روز تمرین و روز استراحت خروجی متفاوت داشته باشند.
- [ ] **PLAN-03.1 — deterministic generator**: ورودی و template version یکسان خروجی یکسان بدهد؛ وابسته به اینترنت/AI/market feed نباشد.
- [ ] **PLAN-03.2 — scheduling constraints**: خواب، تعهد ثابت، زمان خانواده و recovery بر بلوک‌های انعطاف‌پذیر اولویت داشته باشند.
- [ ] **PLAN-03.3 — conflict detection**: overlap، خارج از wake/sleep، duration نامعتبر و insufficient rest تشخیص داده شود؛ conflict بی‌صدا resolve نشود.
- [ ] **PLAN-03.4 — preview/edit**: شروع/پایان، دلیل جابه‌جایی و conflict نشان داده شود؛ کاربر پیش از apply بتواند اصلاح کند.
- [ ] **PLAN-03.5 — atomic apply**: ذخیره batch transaction باشد؛ Cancel/Back هیچ تغییری در Planner موجود ندهد.
- [ ] **PLAN-04.1 — safe regeneration**: فقط آیتم‌های template-generated آینده و untouched قابل جایگزینی باشند.
- [ ] **PLAN-04.2 — preserve manual/history**: Completed، skipped، historical، manually edited و personal events بدون تأیید حذف/ویرایش نشوند.
- [ ] **PLAN-04.3 — diff preview**: Added/Changed/Unchanged/Protected/Conflict پیش از ذخیره فهرست شوند.
- [ ] **PLAN-04.4 — duplicate prevention**: generation batch ID و stable key مانع تولید تکراری برای همان تاریخ/template شوند.
- [ ] **PLAN-05.1 — timezone/DST**: DST لندن/نیویورک، تهران ثابت، نیمه‌شب، ساعت مبهم/ناموجود و تغییر timezone دستگاه تست شود.
- [ ] **PLAN-05.2 — reminders**: یادآور با item ID پایدار ساخته شود؛ reschedule/cancel duplicate ایجاد نکند.
- [ ] **PLAN-05.3 — data tests**: حفظ Planner و recurring items در upgrade، backup/restore و regeneration ثابت شود.
- [ ] **PLAN-05.4 — overnight and week-boundary generation**: فعالیت عبوری از نیمه‌شب، هفته شنبه‌محور، روز تعطیل و برنامه خواب را تست کن؛ هر item به تاریخ محلی درست تعلق داشته باشد.
- [ ] **PLAN-05.5 — market timezone/DST matrix**: تغییر DST لندن و نیویورک، timezone ثابت Tehran، broker server GMT offset و تغییر timezone دستگاه را با تاریخ‌های زمستان/تابستان تست کن.
- [ ] **PLAN-05.6 — reminder reconciliation**: تغییر template یا زمان فعالیت، reminderهای آینده را با ID پایدار reschedule/cancel کند؛ reminder تکراری نسازد و رخداد گذشته را دوباره زمان‌بندی نکند.
- [ ] **PLAN-05.7 — Legacy parity and offline guard**: برنامه تولیدشده با ورودی‌های ثابت، فعالیت‌های شخصی و تعهدات ثابت را حفظ کند؛ هیچ fetch قیمت/خبر، اینترنت یا داده بیرونی در generator وجود نداشته باشد.

### P3 — Welcome / Onboarding / Settings
- [ ] **ONB-01.1 — Welcome screen**: معرفی Life & Trading Assistant، هدف Life Planner، ماژول‌های مکمل و Offline-first.
- [ ] **ONB-01.2 — module tour**: Today، Planner، Journal، Reports، MT5 opt-in و Health Connect read-only را کوتاه و قابل Skip معرفی کن.
- [ ] **ONB-02.1 — profile step**: نام نمایشی اختیاری، locale، timezone و first-day-of-week.
- [ ] **ONB-02.2 — daily routine step**: wake/sleep، روزهای فعال، workout/rest و زمان خانواده.
- [ ] **ONB-02.3 — trading step**: نمادها، broker label، server timezone، session windows و risk preferences؛ contract size/balance حدس زده نشود.
- [ ] **ONB-02.4 — template selection**: قالب معاملاتی/غیرمعاملاتی/تمرین/استراحت؛ گزینه فعلاً بدون قالب.
- [ ] **ONB-02.5 — navigation state**: Back/Next/Skip/Resume و process recreation؛ خروج از onboarding پاسخ‌های قبلی را پاک نکند.
- [ ] **ONB-03.1 — generated preview**: برنامه و تعارض‌ها نمایش داده شود؛ پیش از Confirm هیچ داده‌ای نوشته نشود.
- [ ] **ONB-03.2 — optional permissions**: Notification/MT5/Health Connect بعد از rationale و on-use؛ ردکردن مانع Life Planner نشود.
- [ ] **ONB-03.3 — completion transaction**: تنظیمات اولیه و برنامه پیشنهادی فقط پس از Confirm نهایی به‌صورت اتمیک ذخیره شوند؛ خروج یا Crash وسط Wizard داده ناقص نسازد.
- [ ] **ONB-03.4 — returning-user behavior**: اجرای دوباره Welcome برای کاربر موجود نباید تنظیمات/Planner را overwrite کند؛ فقط Reset صریح با تأیید جداگانه مجاز است.
- [ ] **SET-01.1 — settings taxonomy**: General، Language/Time، Appearance، Daily Plan، Trading، Risk، Reminders، MT5، Health، Modules، Backup، Privacy.
- [ ] **SET-01.2 — typed settings**: مدل strongly typed و DataStore keys با default امن؛ مقدار ناشناخته/مالی auto-populate نشود.
- [ ] **SET-01.3 — single source of truth**: Onboarding و Settings یک Repository/validation واحد استفاده کنند.
- [ ] **SET-01.4 — reset semantics**: reset preferences، reset template و clear user data جدا باشند؛ پاک‌سازی داده تأیید مستقل بخواهد.
- [ ] **SET-02.1 — module dependencies**: dependency graph و disabled navigation تست شود؛ غیرفعال‌سازی ماژول داده را حذف نکند.
- [ ] **SET-03.1 — permission center**: status واقعی، rationale، open Android Settings، refresh onResume و revoke handling.
- [ ] **SET-03.2 — permission denial**: denied/permanently denied/revoked و fallback بدون permission تست شود.
- [ ] **SET-03.3 — settings validation matrix**: timezone، wake/sleep، market windows، risk limits، quiet hours، symbol list و locale را برای مقدار خالی/نامعتبر/مرز نیمه‌شب تست کن.
- [ ] **SET-03.4 — backup/privacy controls**: export، restore، retention، پاک‌سازی و permission revoke از Settings قابل دسترسی باشند؛ هیچ account credential یا raw MT5 payload نمایش/ذخیره نشود.
- [ ] **SET-03.5 — settings persistence**: process recreation، reboot، timezone change و update app را تست کن؛ مقدارهای امن پیش‌فرض و گزینه‌های اختیاری حفظ شوند.

### P4 — UI/UX، تست و تحویل
- [ ] **UX-15.1 — screen inventory**: routeها و subrouteها، duplicate header/tab و مسیر dead-end ثبت شود.
- [ ] **UX-15.2 — design system coverage**: typography، spacing، colors، cards، forms، dialogs، chips و empty states در همه صفحات.
- [ ] **UX-15.3 — navigation audit**: bottom/nested navigation، system Back و deep link داخلی بدون loop.
- [ ] **UX-16.1 — state matrix**: Loading/Empty/Error/Disabled/Permission denied/No data/Success برای هر screen.
- [ ] **QA-15.1 — domain tests**: parser، matcher، planner generator، conflict resolver و risk math.
- [ ] **QA-15.2 — repository/database tests**: transaction، duplicate، migration، backup/restore و preservation.
- [ ] **QA-15.3 — Compose tests**: onboarding back/skip، preview confirm/cancel، settings save/reset، MT5 review/apply/reject و planner regeneration.
- [ ] **QA-15.4 — localization/accessibility**: fa/en، RTL/LTR، mixed numbers، font scale 1.0/1.3/1.8/2.0، TalkBack، focus order و touch target.
- [ ] **QA-15.5 — build gates**: Android Debug + Room schema، lint، unit/Compose tests، CodeQL، Dependency Review، docs sync/link/artwork روی exact head.
- [ ] **QA-16.1 — APK provenance**: source SHA، workflow run، artifact ID، SHA-256 و unsigned/debug status ثبت شود.
- [ ] **QA-17.1 — owner device test**: نصب تازه و upgrade روی Galaxy A53؛ MT5 real notification، permission revoke/regrant، Health Connect، backup restore، reminders reboot/Doze، RTL/TalkBack و performance.
- [ ] **QA-17.2 — issue closure**: نقص دستگاهی با مدل گوشی، Android version، steps، expected/actual و log redacted ثبت شود؛ تا رفع، RC blocked.

### ترتیب PR و قواعد merge
1. SCOPE-02.1–02.5 و SCOPE-02.7 ممیزی شده‌اند؛ ابتدا fixtureهای مستقل SCOPE-02.6 و regression gaps بخش 7 تکمیل شوند؛ هیچ Runtime Legacy منتقل نشود.
2. MT5 parser/model tests؛ سپس matcher/review/history؛ migration فقط در صورت ضرورت.
3. Planner data/template catalog؛ سپس generator/preview؛ سپس safe regeneration/reminders.
4. Welcome/onboarding flow؛ سپس typed Settings/Permission Center.
5. UI polish و accessibility regression؛ سپس APK handoff و device acceptance.
6. هر PR فقط یک concern و مالکیت فایل مشخص؛ PRهای هم‌زمان حق تغییر فایل مشترک یا Room schema/DI/Navigation مشترک را ندارند.
7. هر merge باید PLAN، FEATURES، STATUS و Changelog را با وضعیت واقعی همان merge همگام کند.

### Definition of Done برای هر ریزتسک
- تغییر سورس، commit/PR و test قابل اشاره دارد.
- تست مثبت، منفی و regression مرتبط دارد.
- داده قبلی/شخصی/تکمیل‌شده بدون رضایت کاربر حذف نمی‌شود.
- وضعیت Integrated/Partial/Planned دقیق است.
- exact-head CI سبز و post-merge main CI بررسی شده است.
- اگر Device QA لازم است، task همچنان Needs-User باقی می‌ماند.


## 5. ترتیب اجرای بعدی

1. تکمیل SCOPE-02.6: fixtureهای ساختگی برای Order Added/Modified/Canceled/Expired، چهار Order Type، Deal entry/exit/zero-profit، Position Modified، SL/TP removal و malformed.
2. اجرای MT5-01/02: typed event model و parser Kotlin با تست برای هر grammar؛ هیچ دسترسی مستقیم Parser به Room/Journal.
3. اجرای MT5-03/04: account/server/ticket matching، ambiguity-to-review، replay و حفظ Initial/Current SL/TP.
4. اجرای MT5-05: Inbox UI، privacy/retention و lifecycle؛ سپس تست‌های Repository/Compose.
5. اجرای PLAN-01 تا PLAN-05: ورودی‌ها، template catalog، generator، Preview، safe regeneration، timezone/DST و reminder reconciliation.
6. اجرای ONB/SET: Welcome، guided setup، برنامه اولیه، Settings واحد و Permission Center.
7. اجرای UX/QA: state matrix، RTL/LTR، TalkBack، font scale و Debug APK آزمایشی.
8. بعد از هر PR: بررسی exact-head checks؛ merge فقط وقتی تمام Required Checks سبز باشند؛ سپس CI روی main بررسی شود.

## 6. Needs-User و موارد مالک‌محور

- تست واقعی روی Galaxy A53: اعطا/لغو Notification Access، MT5 payload واقعی، Health Connect، SAF backup/restore، Doze/reboot/timezone، RTL/TalkBack/font scale و install/upgrade.
- تأیید مجوز جدید به‌جز USE_BIOMETRIC؛ هیچ مجوزی صرفاً برای تکمیل feature اضافه نمی‌شود.
- Production signing، Play Store، Release/RC approval، repository rulesets/security settings، milestone و Release editing.
- عکس خام اعلان MT5 فقط در صورتی لازم است که مالک بخواهد fixtureهای متنی را با تصویر اصلی تطبیق بصری دهد؛ در ZIP فعلی چنین تصویری وجود ندارد.

## 7. Definition of Done

- تست‌های هدفمند برای منطق جدید، edge caseها و داده نامعتبر.
- Required Checks روی exact head موفق؛ نتیجه اجرای SHA قبلی پذیرفته نیست.
- docs/FEATURES، PLAN، MASTER_ROADMAP، STATUS، CHANGELOG و راهنمای فنی مرتبط در همان PR به‌روز شوند.
- بدون INTERNET، Analytics، cloud SDK، broker credential یا اجرای سفارش.
- هر Room change: generated schema snapshot، migration، data-preservation test، backup version bump و backward-compatible restore test.
- هیچ داده خام اعلان MT5 در Room، Logcat، backup یا artifact ذخیره نشود.
- هیچ matching مبهم یا تغییر ژورنال بدون تأیید کاربر انجام نشود.
- هیچ planner regeneration نباید Completed، Historical، Manual یا Personal items را بدون تأیید تغییر دهد.
- Device QA، Production readiness و انتشار عمومی بدون شواهد واقعی ادعا نشوند.
