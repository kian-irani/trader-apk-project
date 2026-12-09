# برنامه اجرایی پروژه — مرجع زنده

> آخرین بازبینی: 2026-12-10؛ ممیزی مستقیم ZIP کامل شد؛ ریزتسک‌های استخراج/بررسی سورس Legacy بسته و گپ‌های اثبات‌شده MT5 و Reminder به backlog افزوده شدند.
> مرجع وضعیت و موانع انتشار: [STATUS.md](STATUS.md)؛ معیارهای خروج فازها: [MASTER_ROADMAP.md](MASTER_ROADMAP.md).

## 0. وضعیت اجرایی جاری

- [x] **DOC-05 — همگام‌سازی handoff پس از PR #285 و #287**: PR #288 ادغام شد؛ STATUS/PLAN/ROADMAP با main SHA و ادغام‌های واقعی همگام شدند.
- [x] **SEC-BACKUP-01 — پاک‌سازی داده‌های حساس UI پشتیبان‌گیری**: PR #289؛ payload موقت export به ByteArray قابل صفرکردن تبدیل شد، buffer نوشتن پس از اتمام پاک می‌شود و state گذرواژه/restore هنگام خروج از صفحه reset می‌شود؛ بدون تغییر قالب فایل یا منطق رمزنگاری.
- [ ] **DEVICE-TEST-APK-01 — پذیرش APK آزمایشی روی Galaxy A53**: نصب/ارتقا، پایداری، مجوزها، MT5، Health Connect، Backup/Restore، اعلان و RTL/TalkBack؛ شواهد و بازخورد مالک محصول لازم است.
- [x] **QA-REPORT-01 — regression فیلتر گزارش**: تست Compose برای بازه ۷ روز و بازگشت به همه تاریخچه؛ بدون تغییر محاسبات تولید.
- [x] **UX-12 — هدرهای Trading/Reports**: PR #277 ادغام شد.
- [x] **UX-13 — هدرهای Onboarding/Settings**: PR #273 ادغام شد.
- [x] **UX-14 — هدرهای Life/Planner/Today**: PRهای #278/#279/#280 ادغام شدند.
- [ ] **DEVICE-ACCEPTANCE — پذیرش فیزیکی**: تست روی Galaxy A53 و شواهد واقعی برای مجوزها، NotificationListener، Health Connect، SAF، Doze/reboot، RTL/TalkBack و install/upgrade.
- [ ] **RELEASE-GATE — RC کامل**: تا بسته‌شدن تمام Gateهای STATUS و MASTER_ROADMAP مسدود است.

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

## 5. سوابق و تسک‌های اولویت‌دار قبلی

- [x] **UX-10 — Trading reports summary cards (PR #264)**: کارت‌های خلاصه به گزارش معاملاتی افزوده شدند؛ تست Compose با semantic tags و scroll-to-node اصلاح شد؛ Android CI و CodeQL روی exact head PASS.
- [x] **UX-11 — Shared design system adoption (PR #267–#270)**: Personal، Life، Wellness، Today و گزارش‌های زندگی/مالی به SectionHeader، MetricCard، EmptyState و StatusChip مشترک منتقل شدند؛ تست‌های regression مربوطه افزوده شدند.
- [x] **CI-03 — Safe branch cleanup API resilience (PR #272)**: مدیریت خطاهای گذرای API و رگرسیون policy؛ تمام checkهای exact head PASS.
- [x] **UX-12 — Trading/Reports section headers (PR #277)**: هدرهای مشترک در بخش Trading/Reports ادغام و تست شدند.
- [x] **UX-13 — Onboarding/Settings shared headers (PR #273)**: هدرهای مشترک Onboarding/Settings ادغام و بررسی‌های exact-head موفق شدند.

- [x] **DOC-02 — Post-PR #252 repository state and exact branch inventory**: STATUS/PLAN/Roadmap/Changelog/SYNC_REPORT synced; safe cleanup deleted only exact merged branches #250/#251 and preserved 73 refs.

## 6. بک‌لاگ فنی و پذیرش‌های باز

- [x] **QA-02 — Screen-level module independence regression (PR #251)**: Sleep/Habits در Life، Study و Fitness در Wellness بدون Planner بررسی شدند؛ empty state نیز پوشش داده شد. Exact-head checks PASS؛ post-merge Android CI `48305625324` و CodeQL `48305625258` نیز PASS شدند.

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

- [x] **PHASE-AJ-01 — ممیزی ابتدا تا انتهای فازهای A تا J**
  - نتیجه: وضعیت پیاده‌سازی، تست‌های ادغام‌شده و Gateهای باز برای هر ۱۰ فاز با سورس و Issueهای باز تطبیق داده شد؛ پیاده‌سازی ادغام‌شده از پذیرش نهایی/Device QA تفکیک شد.
  - مرجع: جدول Phase-by-phase acceptance audit در docs/STATUS.md و معیارهای خروج در docs/MASTER_ROADMAP.md.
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

- [x] **CI-02 — بازبینی وضعیت PRها و dependency branches**
  - پس از merge PR #248 فهرست زنده Pull Requestهای باز خالی بود.
  - PRهای dependency قدیمیِ دارای diff مستقل (از جمله نسخه‌های جلوتر از main) و policy branch `chore/disable-dependabot-automation` حفظ شدند؛ هیچ ارتقای Major برای Gradle/AGP/Kotlin بدون compatibility matrix انجام نمی‌شود.
  - حذف فقط با SHA دقیق ثبت‌شده، نبود PR باز، همان tip unchanged و اثبات merged PR/reachable merge commit یا diff خالی مجاز است.
  - نتیجه cleanup: run `48299182537` حذف ۱۶ و حفظ ۷۳؛ run `48300532638` حذف ۰ و حفظ ۷۴ به‌دلیل snapshot قدیمی؛ snapshot جدید ۷۴ ref در SYNC_REPORT برای دور بعد ثبت شد.


### P0 — تجربه و قابلیت‌های Native

- [x] **NATIVE-10.10 — MT5 consent gate regression (PR #259)**: برای سوییچ رضایت یک test tag پایدار اضافه شد؛ تست Compose غیرفعال‌بودن Android Notification Access تا opt-in داخل برنامه و persistence رضایت هنگام Save را بررسی می‌کند. تمام ۹ exact-head check از جمله Android unit tests/lint/Debug APK و CodeQL موفق شدند؛ merge SHA `df1db0c9bb595ac0e68ef9ec4db25e67d273ea3c`. این تست جایگزین grant/revoke و listener lifecycle QA روی دستگاه نیست.

- [x] **UX-09 — Explicit RTL assertion at 1.3x for Today and Trading (PR #258)**: تست‌های font scale 1.3x جهت RTL را صریحاً set و assert می‌کنند؛ merge SHA `cf62a74de8f76a95efa1aa1b00ffeedcdb6fa23e`. پوشش فقط Today و Trading است.

- [x] **UX-08 — Font scale 1.3x regression for Today and Trading (PR #257)**: تست‌های Compose/Robolectric در font scale برابر 1.3x با RTL فارسی، خلاصه/محتوای اصلی و دسترسی به اقدام اصلی افزوده شدند. Android Debug + Room schema، lint، CodeQL هر دو زبان، Documentation sync، Dependency Review، render و local-links روی exact head `691f3d181b009bce5c1781ff65591a0fe6bbc0e1` موفق؛ PR با merge SHA `a180805f0c787c87494eff6e4d01ba4e550835b1` ادغام شد. این پوشش فقط دو مقصد Today و Trading را تأیید می‌کند و جایگزین Device QA یا آزمون تمام صفحات نیست.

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
  - نتیجه ممیزی: Safe cleanup run `48128452407` موفق؛ `Deleted 0; preserved 111`. همه شاخه‌های باقی‌مانده diff/Commit منحصربه‌فرد یا PR باز دارند؛ شاخه‌های diverged عمداً حفظ شده‌اند. شاخه `chore/disable-dependabot-automation` نیز حذف نشد چون یک تغییر منحصربه‌فرد برای حذف `.github/dependabot.yml` دارد.
  - وضعیت: بررسی و اجرای پاک‌سازی امن انجام شد؛ بازبینی انسانی و تصمیم درباره شاخه‌های قدیمی diverged همچنان لازم است.

## 7. GitHub Issue tracker alignment

Issueهای Native مرتبط و وضعیت جاری آن‌ها (شامل موارد باز و تکمیل‌شده) با مسیر Native هم‌راستا شده‌اند:

| Issue | دامنه جاری |
|---|---|
| #52 | Native Design System، RTL، Accessibility و Device QA |
| #49 | Native MT5 dedupe، queue reliability و event review |
| #48 | Native MT5 opt-in و حفظ pending events؛ implementation انجام شده، QA باز |
| #51 | تکمیل‌شده؛ اعتبارسنجی Compose و خطاهای محلی‌سازی‌شده در PR #183؛ Issue بسته شد |
| #50 | Native Health Connect pagination، timezone و import integrity |
| #32 | Native runtime parity و Device QA |
| #47 | Native Settings و permission lifecycle |
| #46 | Health Connect Native sleep import و Device QA |
| #45 | Native MT5 consent controls و lifecycle QA |
| #44 | Native onboarding، settings و permission acceptance |
| #31 | UX umbrella برای معیارهای Native UX-00…07 |
| #4 | Native Today dashboard acceptance |

Issue #51 پس از تکمیل اعتبارسنجی Native trade form و ادغام PR #183 بسته شد. Issueهای #53 و #29 (PWA)، #2 (Legacy WebView baseline) و #30 (مهاجرت مخزن قدیمی) با دلیل not planned بسته شدند؛ هیچ Repository خارجی حذف یا Archive نشده است.

## 8. PRهای باز و تصمیم جاری

### ادغام‌شده
- #258 — Explicit RTL direction regression at 1.3x for Today and Trading؛ merge SHA `cf62a74de8f76a95efa1aa1b00ffeedcdb6fa23e`؛ exact-head checks PASS.
- #259 — MT5 dual-consent gate Settings regression؛ merge SHA `df1db0c9bb595ac0e68ef9ec4db25e67d273ea3c`؛ exact-head Android/CodeQL and all other checks PASS.
- #178 — Trading RTL/Font Scale regression؛ ادغام‌شده.
- #181 — Native Debug Preview publisher hardening؛ ادغام‌شده.
- #182 — Native product/repository documentation audit؛ ادغام‌شده.
- #183 — Native trade validation feedback tests؛ ادغام‌شده.
- #184 — Safe main-push topic branch cleanup؛ ادغام‌شده.
- #209 — MT5 close import guard: DEAL و تطبیق حجم کامل؛ ادغام‌شده.
- #211 — Reconcile docs after PR #209؛ ادغام‌شده.
- #212 — Require DEAL before importing open trade؛ ادغام‌شده.
- #214 — Bind imported journal trades to source MT5 account؛ Room schema v7 و migration 6→7؛ ادغام‌شده.
- #215 — Reconcile docs after MT5 account matching؛ ادغام‌شده.
- #216 — Hide journal import actions for ORDER notifications؛ تست‌های Compose مثبت/منفی؛ ادغام‌شده.
- #220 — Compose accessibility semantics and large-font regression coverage؛ squash merge SHA `8a32dd9a06e04ba82c5d6ee034f0e5f2d8a89b02`؛ exact-head checks PASS؛ post-merge CI/CodeQL در حال اجرا.
- #219 — Filter MT5 close candidates by full import eligibility؛ squash merge SHA `32938b8938373530016a21cea237380b87365cca`؛ تمام Checkهای exact-head PASS؛ post-merge CI/CodeQL در حال اجرا.

### باز
- #78 تا #88 (۱۱ PR): به‌روزرسانی GitHub Actions، Navigation Compose، Robolectric، Gradle، AGP و Kotlin؛ همه باید با main فعلی بازبینی شوند.
- همه PRهای Dependabot باید با SHA فعلی main مقایسه و روی head تازه اعتبارسنجی شوند.
- Gradle/AGP/Kotlin تغییرات هماهنگ Toolchain هستند و فقط با compatibility matrix و CI مستقل قابل Merge‌اند.
- PRهای #201، #203، #204، #209، #211، #212، #214، #215 و #216 ادغام شده‌اند. #209 Close را به DEAL و تطبیق حجم کامل محدود می‌کند؛ #212 ورود معامله باز را نیز به DEAL محدود می‌کند؛ #214 تطبیق دقیق account ticket برای معامله‌های MT5 متصل را اضافه می‌کند؛ #216 دکمه‌های open/close import را برای ORDER از UI حذف می‌کند. ORDER همچنان برای بررسی/ویرایش/حذف در صف می‌ماند و partial close تا زمان مدل‌سازی حجم باقیمانده Pending می‌ماند. یازده PR Dependabot از #78 تا #88 باز هستند و دست‌نخورده باقی مانده‌اند.

PR صرفاً با بازبودن یا سبز بودن Check قدیمی قابل Merge نیست؛ mergeability و تمام required checks باید روی آخرین head بررسی شوند.

## 9. ترتیب توسعه موازی و Integration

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

## 10. Definition of Done

یک تسک فقط وقتی Done است که:
1. معیارهای پذیرش کامل باشند.
2. تست هدفمند و Regression مرتبط موفق باشند.
3. CI اجباری روی آخرین SHA سبز باشد.
4. اسناد و وضعیت قابلیت به‌روز باشند.
5. Commit و PR قابل ردیابی باشند.
6. محدودیت‌های Device QA/Release صادقانه ثبت شوند.

یک فاز فقط بعد از Merge، بررسی post-merge روی main و تکمیل تمام Gateهای فاز Done می‌شود.

## 11. ممیزی مستندات

یافته‌ها و شواهد اصلاح اسناد در [PROJECT_AUDIT_2026-12-08.md](PROJECT_AUDIT_2026-12-08.md) ثبت شده‌اند.

## 12. Handoff — بازبینی 2026-12-09

- نقطه شروع: `docs/STATUS.md` و آخرین PRها/Actions روی exact SHA؛ از handoffهای تاریخی پایین‌تر به‌عنوان وضعیت زنده استفاده نکنید.
- PRهای #273، #275، #276، #277، #278، #279، #280، #282 و #285 ادغام شدند. PR #285 پس از موفقیت همه ۹ بررسی exact-head، تست فیلتر ۷روزه و همه سوابق گزارش معاملات را اضافه کرد؛ #283/#284 جایگزین و بدون ادغام بسته شدند.
- توسعه بعدی: تکمیل تست‌های مرزی محاسبات/فیلترهای Trading Journal و Reports و ممیزی Security/Accessibility/Native parity؛ هر تغییر کد باید topic branch، تست هدفمند و PR مستقل داشته باشد.
- Gateهای مالک‌محور: فعال‌سازی/تأیید Branch protection و required checks؛ تست فیزیکی Galaxy A53 برای MT5 permission/consent/reconnect و redaction، Backup/Restore، Health Connect، reminders/Doze/reboot، RTL/TalkBack و performance.
- Release Candidate تنها پس از عبور از Gateهای A–I، بررسی post-merge روی main و ثبت provenance، source SHA و SHA-256 مجاز است.
