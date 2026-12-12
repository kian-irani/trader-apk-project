# برنامه اجرایی پروژه — مرجع زنده

> آخرین بازبینی: 2026-12-10؛ مبنا شامل استخراج مستقیم ZIP، تحلیل Legacy و محدوده مصوب P0 تا P4 است.
> مرجع وضعیت: [STATUS.md](STATUS.md) · معیار خروج: [MASTER_ROADMAP.md](MASTER_ROADMAP.md). تکمیل ممیزی Legacy و baseline آن در docs/LEGACY-WEBVIEW-ANALYSIS.md ثبت شده است؛ PLAN فقط کارهای باز را نگه می‌دارد.

## 0. وضعیت اجرایی جاری

- [ ] **P1 — MT5 engine**: parser operation/type، related ticket، Position Modified، matching قطعی، replay و SL/TP history؛ MT5-01.5b.2 موقتاً Blocked است و import guard به آن وابسته می‌ماند.
  - [x] **MT5-01.4b — Market marker**: `at market` به `MARKET` نگاشت می‌شود؛ `price=null` در inbox ذخیره می‌شود؛ هیچ صفر/قیمت ساختگی تولید نمی‌شود.
  - [x] **MT5-01.5a — nullable Market price**: Room v8 با Migration 7→8 قیمت‌های قبلی را حفظ می‌کند؛ Backup v4 قیمت Nullable را round-trip می‌کند؛ تست migration و restore اضافه شد.
  - [ ] **MT5-01.5b — semantic price fields**: entry/trigger/execution/deal price را در parser، inbox و import مستقل کن؛ فیلد مبهم `price` منبع تصمیم مالی باقی نماند.
    - [x] **MT5-01.5b.1 — parser/domain mapping**: فقط LIMIT→entryPrice، STOP→triggerPrice و DEAL→dealPrice؛ STOP_LIMIT و UNKNOWN بدون انتساب حدسی؛ executionPrice تا marker صریح null.
    - [ ] **MT5-01.5b.2 — inbox persistence [BLOCKED]**: تغییر persistence فیلدهای معنایی، Migration 8→9، Backup v5 و snapshot تولیدی را آماده کرده است؛ CI پس از سه چرخهٔ اصلاح هنوز در دو تست Migration و تست سازگاری Backup شکست دارد. تا رفع علت و سبزشدن exact-head، ادغام ممنوع است.
    - [ ] **MT5-01.5b.3 — import guard [BLOCKED by .2]**: پس از ادغام persistence، ورود فقط با entryPrice و خروج فقط با dealPrice معتبر؛ legacy price صرفاً نمایشی؛ null/unknown/STOP_LIMIT بدون import؛ تست duplicate، chronology و user review.
- [ ] **P2 — automatic planner**: قالب‌های versioned، generator قطعی، Preview، conflict resolution و regeneration امن.
- [ ] **P3 — Welcome/Settings**: wizard قابل Resume، preview برنامه اولیه و Settings با منبع حقیقت واحد.
- [ ] **P4 — UI/UX and QA**: یکپارچگی screenها، RTL/LTR، font scale، TalkBack، state matrix و Debug APK.
- [x] **WORKFLOW-02**: Fast Gate و Heavy suite تفکیک شدند؛ Required PR check پایدار `Android Debug + Room schema` و aggregate Heavy check برابر `Heavy validation / Heavy gate` است.
- [x] **CI gate**: تنها check موردنظر برای Required PR برابر `Android Debug + Room schema` است؛ `Heavy validation / Heavy gate` فقط روی preview tag، schedule هفتگی یا workflow_dispatch اجرا می‌شود. انتشار Preview و Release فقط با هر دو Check موفق روی همان source SHA مجاز است؛ تغییر Ruleset مالک‌محور است.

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

### P1 — MT5 parser، مدل و تطبیق
- [x] **MT5-01.2 — normalization**: whitespace و line-breakهای continuation، حروف، ارقام فارسی/عربی و جداکننده اعشار U+066B canonical شدند؛ symbol prefix/suffix حفظ می‌شود و separator مبهم/grouped event رد می‌شود. raw notification فقط ورودی موقت parser است و به Event/Room افزوده نمی‌شود.
- [x] **MT5-01.3 — order operation parser**: Added/Modified/Canceled/Cancelled/Expired به enum مستقل نگاشت شدند؛ operation غایب یا ناشناخته UNKNOWN می‌شود و event سفارش فقط Pending باقی می‌ماند. Deal با operation prefix رد می‌شود.
- [ ] **MT5-01.4 — order type parser**: Market/Limit/Stop/Stop Limit و Buy/Sell را جداگانه استخراج کن؛ type و side مستقل باشند.
  - [x] **MT5-01.4a — pending type grammar**: Limit/Stop/Stop Limit و side مستقل parse می‌شوند؛ چهار نوع token و هر دو سمت در fixture پوشش دارند.
  - [x] **MT5-01.4b — Market marker**: `at market` به `MARKET` نگاشت می‌شود و با `price=null` در صف Pending باقی می‌ماند؛ هیچ قیمت ساختگی تولید نمی‌شود.
- [x] **MT5-01.5a — nullable Market price**: Room v8 با Migration 7→8 قیمت‌های قبلی را حفظ می‌کند؛ Backup v4 قیمت Nullable را round-trip می‌کند.
- [ ] **MT5-01.5b — semantic price fields**: entry/trigger/execution/deal price را در parser، inbox و import مستقل کن؛ فیلد مبهم `price` منبع تصمیم مالی باقی نماند.
  - [x] **MT5-01.5b.1 — parser/domain mapping**: LIMIT→entryPrice، STOP→triggerPrice و DEAL→dealPrice؛ STOP_LIMIT و UNKNOWN بدون انتساب حدسی؛ executionPrice تا marker صریح null.
  - [ ] **MT5-01.5b.2 — inbox persistence [BLOCKED]**: تغییر persistence فیلدهای معنایی، Migration 8→9، Backup v5 و snapshot تولیدی را آماده کرده است؛ CI پس از سه چرخهٔ اصلاح هنوز در دو تست Migration و تست سازگاری Backup شکست دارد. تا رفع علت و سبزشدن exact-head، ادغام ممنوع است.
  - [ ] **MT5-01.5b.3 — import guard [BLOCKED by .2]**: پس از ادغام persistence، ورود فقط با entryPrice و خروج فقط با dealPrice معتبر؛ legacy price صرفاً نمایشی؛ null/unknown/STOP_LIMIT بدون import؛ تست duplicate، chronology و user review.
- [ ] **MT5-01.6 — ticket extraction**: order/deal/position ticket را مستقل نگاشت کن؛ ticket به String بماند تا overflow یا leading-zero از بین نرود.
  - [x] **MT5-01.6a — order/deal ticket identity**: ticket سربرگ بر اساس نوع رویداد به `orderTicket` یا `dealTicket` نگاشت می‌شود؛ `based on order #ticket` فقط به‌عنوان `relatedOrderTicket` صریح استخراج می‌شود؛ مقدار String، صفرهای ابتدایی و ارقام بلند حفظ می‌شوند؛ metadata تکراری رد می‌شود.
  - [ ] **MT5-01.6b — position ticket**: فقط پس از تعریف grammar رویداد Position Modified در MT5-01.8، `positionTicket` مستقل استخراج شود؛ تا آن زمان هیچ order/deal ticket به‌عنوان position ticket تفسیر نشود.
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
- [x] **MT5-01.17 — parser strictness**: پیام ناقص، suffix اضافه، چندخطی، duplicate field، عدد نامعتبر، symbol suffix و فاصله‌های متفاوت تست شدند؛ tail فقط tokenهای DONE/SL/TP/PROFIT و metadata شناخته‌شده `based on order #ticket` را می‌پذیرد؛ suffix ناشناخته، متن اضافه یا marker تکمیل تکراری رد می‌شود.
- [x] **MT5-01.18 — numeric/currency compatibility**: profit مثبت/منفی/صفر و هزارگان space/comma با grouping معتبر تست شد؛ grouping نامعتبر رد می‌شود؛ currency فقط در صورت ISO-4217 معتبر ذخیره می‌شود. Fast Gate روی SHA `3c175abe147ad39fba5228b8784ae12c40eb0b6f` سبز شد.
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
1. P0 Legacy fixture mapping تکمیل شده است؛ هشت نمونه تصویری به grammarهای کاملاً ساختگی نگاشت شده‌اند و تست، نمونه‌های پشتیبانی‌شده را با assertion فیلدهای ساختاریافته و نمونه‌های خارج از parser فعلی را با نتیجه null تثبیت می‌کند. هیچ Runtime Legacy منتقل نمی‌شود.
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



## 4B. فازهای کیفیت، تکمیل ژورنال و قابلیت‌های آفلاین (K تا O)

> این فازها طبق ترتیب Manual اجرا می‌شوند. هر زیرتسک باید PR مستقل و معیار پذیرش قابل‌آزمون داشته باشد. K2 فقط در مسیر Heavy/Release اجرا می‌شود. K5 و تست فیزیکی Needs-User هستند. هیچ‌یک از این موارد مجوز افزودن Permission جدید نیست.

### Step A — تثبیت فرایند و ساختار (قبل از قابلیت‌ها)
- [x] **WORKFLOW-02.1 — ثبت baseline workflowها**: تمام workflowهای فعال، triggerها، check nameها، permissions، path dependencies و مصرف‌کنندگان workflow را از سورس استخراج کن؛ هیچ check موجودی را صرفاً بر اساس نام حذف نکن.
- [x] **WORKFLOW-02.2 — تعریف Fast Gate**: یک workflow PR با نام پایدار ایجاد/تنظیم کن که Python validatorهای Room، Native safety/runtime/quality و docs-sync محلی را اجرا کند.
- [x] **WORKFLOW-02.3 — Gradle fast mode**: testDebugUnitTest و assembleDebug را بدون lintDebug، Roborazzi verify و suite سنگین Compose/Robolectric اجرا کن؛ migration/schema، backup/restore، MT5 consent/parser و domain/formula tests داخل Fast Gate باقی بمانند.
- [x] **WORKFLOW-02.4 — Heavy suite routing**: lint، Roborazzi، UI/RTL/font-scale/TalkBack، CodeQL، Dependency Review، لینک‌ها، GraphQL PR/SHA، Artwork و Legacy JS را فقط به release tags، schedule هفتگی و workflow_dispatch وصل کن.
- [x] **WORKFLOW-02.5 — exact tagged-SHA release gate**: انتشار Preview/Release باید Heavy suite موفق را روی همان SHA تگ‌شده الزام کند؛ tag قابل جابه‌جایی یا نتیجه SHA دیگر پذیرفته نیست.
- [x] **WORKFLOW-02.6 — path filters و concurrency**: PR concurrency با cancel-in-progress، حداقل permissions و path filter مجزا برای Legacy، actionlint و Artwork اضافه کن؛ مسیرهای مشترک و reusable workflowها را در نظر بگیر.
- [x] **WORKFLOW-02.7 — validator policy tests**: validate-android-workflows.py را طوری تغییر بده که Fast/Heavy split، release dependency، exact-SHA و عدم اجرای Heavy روی PR عادی را assert کند؛ تست‌های validator برای workflow اشتباه اضافه کن.
- [x] **WORKFLOW-02.8 — workflowهای منسوخ**: مصرف‌کنندگان room-schema-record، screenshot-baseline-commit و screenshot-record را جست‌وجو کن؛ فقط پس از اثبات بی‌مصرفی آن‌ها را manual-only یا حذف کن؛ workflowهای انتشار دستی حفظ شوند.
- [x] **WORKFLOW-02.9 — مستندات و تحویل check names**: BUILD_AND_TEST، README/README.fa، BUILDING، PLAN، AGENTS و CHANGELOG در PRهای تغییر CI به‌روز شدند؛ STATUS در handoff docs بلافاصله پس از merge ثبت شد. نام دقیق check اجباری در PR و STATUS درج شد.
- [x] **WORKFLOW-02.10 — phase preview trigger audit**: workflow مربوط به release/phase-* را بررسی کن؛ heavy suite نباید با push هر شاخه اجرا شود. آن را به workflow_dispatch یا tag immutable منتقل کن و مسیر انتشار دستی Preview را حفظ کن.
- [x] **WORKFLOW-02.11 — signed manual release gate**: build.yml را طوری اصلاح کن که پیش از دسترسی به signing secrets، اجرای Heavy suite موفق روی همان source SHA را الزام کند؛ workflow دستی حفظ شود و هیچ راه bypass برای Release باقی نماند.
- [x] **WORKFLOW-02.12 — exact tagged-SHA heavy suite**: release.yml باید Heavy suite را روی خود tag SHA اجرا یا با نتیجه موفق همان SHA require کند؛ صرفاً بررسی checkهای قبلی main کافی نیست. CodeQL، Dependency Review، لینک/GraphQL، Artwork، Legacy و Android UI/lint/screenshot verification باید پوشش داده شوند.
- [x] **WORKFLOW-02.13 — scheduled/manual heavy workflow**: schedule هفتگی و workflow_dispatch برای اجرای کامل Heavy suite با artifact و retention روشن اضافه کن؛ workflow نباید روی PR عادی اجرا شود.

> پیاده‌سازی WORKFLOW-02 با validator policy و Actionlint روی PR و Fast Gate روی PR و main تأیید شد. اجرای end-to-end خود Heavy suite هنوز روی tag یا workflow_dispatch انجام نشده؛ تا آن اجرا، نتیجه Heavy/Release یا Device QA ادعا نمی‌شود.

- [x] **REPO-01.1 — reference scan پیش از جابه‌جایی**: ۵۳ سند Markdown و ارجاع‌های README، CODEOWNERS، workflow، Python، Skill و Governance بررسی شدند؛ وابستگی‌های زنده و نامزدهای Archive در docs/archive/REPO_REFERENCE_SCAN.md ثبت شدند. هیچ فایل زنده یا مرجع build بدون جایگزین جابه‌جا نشد.
- [ ] **REPO-01.2 — archive reports**: docs/archive/ بساز و گزارش‌های نقطه‌ای را با حفظ Git history منتقل کن.
  - [x] **REPO-01.2a — independent historical reports**: AUDIT_UX، BRANCH_AUDIT، PROJECT_AUDIT، QUALITY_AUDIT، CI_FAILURE_ANALYSIS و issues-drafts منتقل و لینک‌های زنده اصلاح شدند.
  - [x] **REPO-01.2b — inventory reports**: پس از حذف وابستگی cleanup به SYNC_REPORT، هر دو snapshot تاریخی به docs/archive منتقل شدند؛ exclusionهای غیرضروری docs-sync حذف و CODEOWNERS، REPO-SETTINGS و index آرشیو به‌روز شدند.
- [x] **REPO-01.3 — canonical docs audit**: `PROJECT_STATUS.md` و `ROADMAP.md` فقط compatibility pointer هستند و سند وضعیت/رودمپ مستقلی ندارند؛ `BUILDING.md` یک quickstart کوتاه است که READMEها و SCREENSHOTS به آن لینک می‌دهند، درحالی‌که `BUILD_AND_TEST.md` راهنمای کامل CI/امنیت/QA است. هر دو مکمل‌اند، نه محتوای تکراری؛ حفظ شدند. مرجع canonical به‌ترتیب STATUS، MASTER_ROADMAP و BUILD_AND_TEST است.
- [x] **REPO-01.4 — screenshots**: سه تصویر مستندات به `docs/screenshots/` منتقل شدند؛ تنها ارجاع زنده در Legacy audit اصلاح شد؛ جست‌وجوی مخزن، مصرف‌کننده runtime/build دیگری نشان نداد.
- [x] **REPO-01.5 — governance consolidation**: قواعد معتبر دو راهنمای قدیمی در Manual یگانه ادغام شد؛ نسخه‌های اصلی بدون حذف محتوا به آرشیو منتقل شدند و ارجاعات زنده اصلاح شدند.
  - [x] **REPO-01.5a — preserve unique rules**: قاعده جداسازی زمان دستگاه/تهران/سرور و ماتریس کیفیت UI به Manual منتقل شد.
  - [x] **REPO-01.5b — archive Agent Operations**: نسخه کامل در `docs/archive/AGENT_OPERATIONS.md` نگهداری و مسیر زنده حذف شد.
  - [x] **REPO-01.5c — archive Master Project Instructions**: نسخه کامل در `docs/archive/governance/MASTER_PROJECT_INSTRUCTIONS.md` نگهداری و مسیر زنده حذف شد.
- [x] **REPO-01.6 — delivery Skill pointer**: Skill فقط به Manual یگانه ارجاع می‌دهد؛ README و index نیز همان مرجع را معرفی می‌کنند.
- [ ] **REPO-01.7 — Legacy dependency proof (NATIVE-14)**: مرز APK و مصرف‌کننده‌های CI را جداگانه اثبات کن؛ فقط پس از پاک‌شدن ارجاعات فعال، archive move مجاز است.
  - [x] **REPO-01.7a — APK boundary**: `app/build.gradle` با `assets.srcDirs = []` mirror قدیمی را از APK خارج می‌کند؛ `validate-native-runtime.py`، `NativeMainActivity` و Manifest نبود WebView/JS Bridge را guard می‌کنند. این فقط مرز بسته‌بندی/Runtime را ثابت می‌کند، نه حذف فایل‌های Legacy از مخزن.
  - [ ] **REPO-01.7b — CI dependency map**: در شاخهٔ مهاجرت، سه workflow فعال build/manual-release، phase-preview و Heavy suite به اسکریپت‌های آرشیوشده هدایت می‌شوند؛ workflow قدیمی web-validation به‌عنوان فایل تاریخی زیر آرشیو منتقل می‌شود و هیچ مسیر Sync به APK باقی نمی‌ماند.
  - [ ] **REPO-01.7c — archive-safe harness**: تمام ۱۰ suite، سورس Web/PWA، Android asset mirror، سه helper و workflow قدیمی به `docs/archive/legacy-web/` منتقل شوند؛ requireها به android-assets آرشیو اشاره کنند؛ syntax/test runner مستقل از CWD باشد؛ workflow path-filtered آرشیو تمام تست‌ها را اجرا کند. تستی خاموش یا تضعیف نشود.
  - [ ] **REPO-01.7d — final reference proof**: جست‌وجوی مسیرهای قدیمی در build/manifest/source/workflows/scripts/docs؛ صفر ارجاع فعال به مسیرهای حذف‌شده و Fast Gate/Heavy policy validator سبز.
- [ ] **REPO-01.8 — dedicated legacy retirement PR**: یک PR مستقل برای انتقال ۴۳ فایل Legacy و اصلاح CI/docs؛ پذیرش فقط با Fast Gate، Actionlint/policy validator، Legacy archive regression روی head دقیق و صفر ارجاع فعال به مسیرهای قدیمی.
- [x] **BRANCH-01.1 — حذف bookkeeping تکراری**: cleanup workflow دیگر SYNC_REPORT یا فهرست SHA را نمی‌خواند؛ exact tip از GitHub و exact PR head، reachability merge commit، protected/main/open-PR، tip recheck و compare کامل fail-closed حفظ شدند. docs-sync در Fast Gate همچنان local-only است؛ انتقال/آرشیو گزارش‌های تاریخی در REPO-01.2b پس از حذف consumerها انجام می‌شود.
- [x] **BRANCH-01.2 — merge cleanup trigger**: اجرای push به main پس از merge، پاک‌سازی خودکار را فعال می‌کند؛ رفتار روی merge واقعی تأیید شد. workflow فقط شاخه‌های exact-head ادغام‌شده با merge commit قابل‌دسترسی یا شاخه‌های دارای diff کامل و خالی را حذف می‌کند و main/protected/open-PR/tip-drift/404 را حفظ می‌کند.
- [x] **BRANCH-01.3 — one-time archive script**: یک script واحد بساز که branchهای کاملاً merged را دسته‌بندی کند و برای branchهای diverged پیش از حذف، annotated tag archive/<branch> بسازد؛ هیچ unique work از بین نرود.
- [x] **BRANCH-01.4 — cleanup policy regression**: تست‌های Node (`node --test`) در Workflow lint اجرا می‌شوند و main/protected/open-PR، PR غیرادغام‌شده/مقصد اشتباه، fork head، exact tip mismatch، merge reachability، diff مستقل/ناقص، 404 و retry محدود 429/5xx را پوشش می‌دهند؛ خطاهای نامشخص و مقایسه ناقص fail-closed می‌مانند.
- [ ] **BRANCH-01.5 — owner deletion of legacy refs at project end**: workflow جداگانهٔ `archive-legacy-branches.yml` روی push به `main` و اجرای دستی، برای شاخه‌های موجود و واجد شرایط در snapshot قدیمی annotated tag با نام `archive/<branch>` می‌سازد و هیچ legacy branch refی را حذف نمی‌کند؛ `main`، protected و open-PR heads حفظ می‌شوند. حذف خودکار شاخه‌های topic ادغام‌شده خارج از snapshot قدیمی در workflow عادی `delete-merged-topic-branch.yml` باقی می‌ماند؛ اعضای manifest با guard صریح از حذف خودکار مستثنا هستند. فقط در پایان پروژه، مالک پس از بررسی dry-run، فرمان `python3 scripts/branch-cleanup-once.py --apply` را با GitHub CLI احراز‌شده اجرا کند؛ هر دو نوع شاخهٔ ادغام‌شده و واگرا فقط پس از تأیید annotated tag متناظر با tip دقیق حذف می‌شوند. حذف legacy refs Needs-User است چون connector امکان نوشتن/حذف Git refs ندارد.
- [ ] **DOC-03.1 — schema drift**: اختلاف schema v5/v7 را با Room snapshot تولیدشده و build config حل کن؛ schema را دستی ویرایش نکن.
- [ ] **DOC-03.2 — Plan structure**: headingهای تکراری ## 4 و ترتیب شماره‌گذاری Plan را اصلاح کن.
- [ ] **DOC-03.3 — Status cleanup**: session log، known issues و handoff منسوخ را حذف/ادغام کن؛ STATUS جاری حدود ۶۰ خط بماند.
- [ ] **DOC-03.4 — docs-sync schema parity**: guard اضافه کن که README، FEATURES و STATUS نسخه schema و milestone state یکسان داشته باشند.
- [ ] **DOC-03.5 — local-only docs guard**: docs-sync فقط schema، milestone، README/FEATURES/STATUS و donation parity را بررسی کند؛ GraphQL PR/SHA به Heavy suite منتقل شود.
- [ ] **DOC-03.6 — roadmap registration**: فازهای K–O را Current/Planned و Q–U را Post-release/Owner approval required در PLAN، MASTER_ROADMAP و FEATURES ثبت کن.
- [ ] **DOC-03.7 — Proposed ADR registration**: ADR مربوط به connected features بعد از Release Candidate را با وضعیت Proposed ثبت کن؛ تا پذیرش کتبی مالک هیچ تغییر connected اجرا نشود.

### Step B — K: بستن کیفیت و صحت
- [ ] **K1.1** — schema version را از Room generated snapshots استخراج و با FEATURES/README/STATUS مقایسه کن؛ منبع دستی جدا نساز.
- [ ] **K1.2** — milestone stateهای قابل‌اعتبارسنجی را از STATUS استخراج و با README تطبیق بده؛ قالب parser را با تست ثابت کن.
- [ ] **K1.3** — docs-sync را برای schema/milestone/README parity با fixtureهای mismatch و success تست کن.
- [ ] **K2.1** — تست‌های destinationهای Planner و Calendar را در font scaleهای 1.0/1.3/1.8 و RTL/LTR اضافه کن؛ فقط در Heavy suite.
- [ ] **K2.2** — تست Personal و Wellness را برای RTL/LTR، اندازه فونت، empty/error/disabled و semantics اضافه کن؛ فقط در Heavy suite.
- [ ] **K2.3** — تست Reports و MT5 Inbox را برای متن مالی LTR داخل رابط RTL، TalkBack labels و font scale اضافه کن؛ فقط در Heavy suite.
- [ ] **K2.4** — تست Backup، Settings و Onboarding را برای focus order، permission denied، بزرگ‌نمایی و semantics اضافه کن؛ فقط در Heavy suite.
- [ ] **K2.5** — ماتریس مقصدها را در validator/مستندات تثبیت کن تا صفحه جدید بدون تست دسترس‌پذیری وارد release نشود.
- [ ] **K3.1** — فرمول R را برای Long/Short، SL نامعتبر/صفر، Entry=SL و داده ناقص با edge/property tests تثبیت کن.
- [ ] **K3.2** — Win rate را برای tradeهای بسته، بدون R، breakeven و مجموعه خالی تعریف و تست کن.
- [ ] **K3.3** — P/L را بر اساس account و currency جداگانه گروه‌بندی کن؛ ارز null/متفاوت هرگز با هم جمع نشوند.
- [ ] **K3.4** — مرز روز/هفته، timezone محلی، DST و معامله عبوری از نیمه‌شب را برای گزارش‌ها تست کن.
- [ ] **K3.5** — فرمول‌ها، مخرج، سیاست داده نامعتبر و معنی sample size را در مستند گزارش‌ها بنویس.
- [ ] **K4.1** — backup خراب، magic/version نامعتبر و checksum اشتباه را تست کن؛ restore نباید DB فعلی را تغییر دهد.
- [ ] **K4.2** — passphrase اشتباه، فایل truncated و payload ناقص را تست کن؛ خطا باید بدون افشای جزئیات حساس نمایش داده شود.
- [ ] **K4.3** — dataset بزرگ و محدودیت حافظه/زمان را با fixture مصنوعی تست کن.
- [ ] **K4.4** — قطع فرایند در هر مرحله restore، rollback/startup recovery و عدم نیمه‌نویسی را تست کن.
- [ ] **K4.5** — restore از نسخه‌های قدیمی‌تر را با fixture نسخه‌دار و حفظ داده تست کن.
- [ ] **K6.1** — نیازمندی Jalali calendar را در Date domain/formatting جدا از storage میلادی تعریف کن.
- [ ] **K6.2** — تبدیل Jalali/Gregorian، leap year، ماه‌های مرزی، timezone و DST را با جدول آزمون تثبیت کن.
- [ ] **K6.3** — Persian digits را در نمایش و ورودی normalize کن؛ ذخیره‌سازی عددی/ISO و شناسه‌های مالی canonical باقی بماند.
- [ ] **K6.4** — RTL/LTR و TalkBack برای DatePicker/Calendar فارسی regression بگذار؛ اگر dependency جدید لازم شد ADR پیش از افزودن.
- [ ] **K5.1 — owner checklist**: چک‌لیست مورد انتظار grant/revoke/restart/reconnect MT5، Health Connect، SAF backup/restore، alarms/Doze/reboot، RTL/TalkBack و performance را با نتیجه مورد انتظار هر گام آماده کن.
- [ ] **K5.2 — owner device execution**: مالک چک‌لیست را روی Galaxy A53 اجرا و نتیجه/نسخه Android/app/source را ثبت کند؛ Agent حق ادعای اجرای این QA را ندارد؛ Needs-User.

### Step C — L: ژورنال حرفه‌ای، سپس M/N/O
- [ ] **L1.1** — مدل Playbook setup محلی با نام، توضیح، فعال/غیرفعال و ترتیب نمایش تعریف کن.
- [ ] **L1.2** — rule checklist هر setup را با شناسه پایدار و متن قابل‌ویرایش بساز.
- [ ] **L1.3** — setup انتخابی و snapshot چک‌لیست را به Trade متصل کن؛ تغییر بعدی Playbook سوابق قبلی را تغییر ندهد.
- [ ] **L1.4** — اجرای checklist را Soft enforcement کن: ذخیره معامله همیشه مجاز؛ ناقص‌بودن فقط warning و flag پایدار تولید کند.
- [ ] **L1.5** — وضعیت checklist ناقص را در جزئیات معامله و آمار setup نمایش بده.
- [ ] **L1.6** — win rate و average R هر setup را فقط از داده معتبر محاسبه کن؛ نمونه کم هشدار داشته باشد.
- [ ] **L1.7** — Room impact audit؛ اگر schema تغییر کرد migration، generated snapshot، data-preservation، backup version bump و backward restore test اجباری است.
- [ ] **L2.1** — emotion قبل/بعد معامله را optional و nullable تعریف کن؛ نبود مقدار معادل صفر یا خنثی فرض نشود.
- [ ] **L2.2** — mistake tags محلی و قابل‌ویرایش با stable ID بساز؛ حذف tag نباید متن snapshot معاملات قبلی را پاک کند.
- [ ] **L2.3** — plan-adherence flag را با حالت‌های صریح Yes/No/Unknown تعریف کن.
- [ ] **L2.4** — فرم ثبت/ویرایش معامله را با فیلدهای اختیاری سازگار کن؛ هیچ فیلدی مانع ذخیره معامله نشود.
- [ ] **L2.5** — backup codec، migration و تست حفظ داده برای فیلدهای جدید اضافه کن.
- [ ] **L3.1** — Expectancy را با تعریف Rهای معتبر، breakeven و داده خالی مستند و تست کن.
- [ ] **L3.2** — Profit Factor را با gross profit/loss و حالت مخرج صفر/بدون loss تست کن؛ مقدار بی‌نهایت را بی‌توضیح نمایش نده.
- [ ] **L3.3** — max drawdown را فقط بر مبنای توالی معاملات بسته و R ثبت‌شده محاسبه کن؛ ترتیب زمانی پایدار باشد.
- [ ] **L3.4** — win/loss streak را برای breakeven، داده ناقص و مرز حساب مستقل تست کن.
- [ ] **L3.5** — breakdown نماد، session و weekday را با timezone محلی و DST تست کن.
- [ ] **L3.6** — heatmap ساعت × روز هفته را با داده مصنوعی و عدم وجود معامله در خانه‌ها تست کن؛ واحد و timezone در UI مشخص باشد.
- [ ] **L3.7** — minimum sample warning و empty state را برای هر شاخص تعریف کن؛ نمونه کم نباید نتیجه قطعی القا کند.
- [ ] **L3.8** — فرمول‌ها و limitations را در مستندات Reports ثبت کن؛ داده واقعی کاربر وارد fixture نشود.
- [ ] **L4.1** — فیلترهای ترکیبی تاریخ/نماد/حساب/ستاپ/نتیجه را به‌صورت محلی تعریف کن.
- [ ] **L4.2** — ذخیره، rename، duplicate و delete فیلتر را تست کن؛ حذف فیلتر داده معامله را حذف نکند.
- [ ] **L4.3** — CSV export را با UTF-8، escaping، Persian digits policy و LTR مالی تست کن.
- [ ] **L4.4** — Markdown export را با RTL، تاریخ، مقادیر مالی و فیلدهای nullable تست کن؛ خروجی فقط از طریق SAF نوشته شود.
- [ ] **L5.1 — Needs-Owner**: ADR درباره اندازه فایل، تعداد attachment، backup inclusion، restore behavior و حذف/retention را بنویس؛ تا پذیرش کتبی مالک پیاده‌سازی نکن.
- [ ] **L5.2 — after ADR only**: در صورت پذیرش، Photo Picker، copy به app-private storage، MIME/size validation، thumbnail و حذف امن را بدون READ_MEDIA/CAMERA پیاده‌سازی کن.
- [ ] **L5.3 — after ADR only**: backup codec، restore compatibility، quota و orphan cleanup attachmentها را تست کن.
- [ ] **L6.1** — جست‌وجوی local روی notes/tags/symbols را با index و pagination طراحی کن.
- [ ] **L6.2** — normalization فارسی ی/ي، ک/ك، Persian/Arabic-Indic digits و ZWNJ را به‌صورت search key اعمال کن؛ متن اصلی را تغییر نده.
- [ ] **L6.3** — query خالی، عبارت چندکلمه‌ای، نیم‌فاصله، اعداد و نتیجه بدون match را تست کن.
- [ ] **L6.4** — هیچ query یا محتوای ژورنال به شبکه/Log/Analytics ارسال نشود؛ privacy regression اضافه کن.

### M — قوانین ریسک و Prop-firm tracker (هشدار محلی، بدون سفارش)
- [ ] **M1.1** — مدل rule برای max daily/weekly loss، max trades/day و cooldown را با واحد و timezone صریح تعریف کن.
- [ ] **M1.2** — محاسبه وضعیت rule فقط از معاملات ثبت‌شده و ورودی کاربر باشد؛ balance/contract/lot حدس زده نشود.
- [ ] **M1.3** — هشدار محلی برای نزدیک‌شدن/عبور از threshold با dedupe و quiet hours اضافه کن؛ هیچ order action وجود نداشته باشد.
- [ ] **M1.4** — تغییر rule، روز معاملاتی، DST، معامله حذف‌شده و داده ناقص را تست کن.
- [ ] **M2.1** — فرم پروفایل Prop Firm کاملاً دستی با نام، currency، daily/overall drawdown و reset timezone بساز.
- [ ] **M2.2** — profile را versioned و local-only نگه دار؛ قوانین شرکت از اینترنت یا پیش‌فرض فرضی دریافت نشوند.
- [ ] **M2.3** — threshold alerts را با داده واردشده و warning-only تست کن؛ breach هیچ سفارش یا معامله‌ای را مسدود/تغییر ندهد.
- [ ] **M2.4** — تغییر profile و اختلاف timezone/reset day را با synthetic fixtures تست کن.
- [ ] **M3.1** — metadata حساب و ابزار را به‌صورت nullable و user-entered مدل کن؛ منبع و زمان آخرین تأیید ثبت شود.
- [ ] **M3.2** — پیش‌شرط sizing را fail-closed کن: account balance/equity، tick/contract size، tick value، lot step/min/max و currency باید معتبر باشند.
- [ ] **M3.3** — محاسبه را فقط پس از تکمیل metadata فعال کن؛ داده ناقص یا ناسازگار باید disabled و explanatory باشد.
- [ ] **M3.4** — فرمول‌ها را با synthetic fixtures، rounding، currency conversion unavailable و حدود lot تست کن؛ هیچ مقدار واقعی/فرضی ساخته نشود.
- [ ] **M4.1** — چند حساب محلی و alias را بدون ذخیره broker credentials پشتیبانی کن.
- [ ] **M4.2** — فیلتر و گزارش حساب را مستقل نگه دار؛ currencyهای متفاوت جمع نشوند.
- [ ] **M4.3** — migration/backup compatibility و account isolation tests را اجرا کن.

### N — بینش زندگی و ترید (آفلاین و شفاف)
- [ ] **N1.1** — ورودی‌های ثبت‌شده sleep/habit/focus/hydration را با trade outcome از طریق بازه زمانی صریح join کن.
- [ ] **N1.2** — حداقل sample size و missing-data policy برای هر correlation تعریف کن.
- [ ] **N1.3** — فقط correlation توصیفی نمایش بده و متن «همبستگی علت و معلول نیست» را در UI بیاور؛ هیچ توصیه پزشکی ارائه نشود.
- [ ] **N1.4** — timezone، روز ناقص، داده بدون sleep و حساب/نمادهای متعدد را تست کن.
- [ ] **N2.1** — readiness/discipline score واحد با formula versioned و مستند تعریف کن.
- [ ] **N2.2** — وزن‌ها را user-editable و bounded کن؛ مجموع وزن صفر/نامعتبر و داده مفقود را مدیریت کن.
- [ ] **N2.3** — score را فقط از داده ثبت‌شده محاسبه کن؛ هیچ health inference یا financial advice نده.
- [ ] **N2.4** — synthetic tests برای formula، weight extremes، missing data و نسخه فرمول بنویس.
- [ ] **N3.1** — قالب weekly review محلی برای planner، habit، wellness و trading تعریف کن.
- [ ] **N3.2** — بازه هفته، timezone و داده ناقص را صریح نمایش بده؛ گزارش بدون داده را خالی نشان بده.
- [ ] **N3.3** — خروجی مرور را پیش‌نویس قابل‌ویرایش و export محلی قرار بده؛ خودکار داده‌ای را تغییر نده.
- [ ] **N4.1 — Needs-Owner**: نیاز permissionهای اضافی Health Connect (exercise/steps/heart rate)، rationale و Play declaration را بررسی و ADR/درخواست مالک آماده کن.
- [ ] **N4.2 — Needs-Owner**: بدون approval کتبی و بررسی Play policy هیچ permission جدیدی اضافه نشود؛ پس از approval هر permission جداگانه و read-only پیاده شود.

### O — UX روزمره و امنیت آفلاین
- [ ] **O1.1** — BiometricPrompt با USE_BIOMETRIC را با fallback PIN محلی و fail-closed behavior طراحی کن.
- [ ] **O1.2** — lock timeout، app background/resume، biometric unavailable/enrollment changed و recovery flow را تست کن.
- [ ] **O1.3** — وضعیت lock و راهنمای بازیابی را در Settings/Permission Center توضیح بده؛ secret یا biometric data ذخیره نشود.
- [ ] **O2.1** — widgetهای خلاصه Today/Next task را با data snapshot محلی و empty state طراحی کن.
- [ ] **O2.2** — quick capture برای task/trade note را بدون بازکردن مسیر order execution پیاده کن.
- [ ] **O2.3** — Quick Settings Tile را فقط برای actionهای بی‌خطر (بازکردن صفحه/quick capture) طراحی کن؛ هیچ متن حساس روی lock screen نشت نکند.
- [ ] **O2.4** — widget update، process death، stale data و privacy preview را تست کن.
- [ ] **O3.1** — session clock لندن/نیویورک/توکیو/تهران را با IANA ZoneId دستگاه محاسبه کن.
- [ ] **O3.2** — DST و تغییرات آینده timezone را از داده منطقه زمانی سیستم بگیر؛ offset ثابت را برای London/NY hardcode نکن.
- [ ] **O3.3** — اختلاف زمان سرور بروکر را جدا و user-configurable نگه دار؛ نمایش offline و بدون market data باشد.
- [ ] **O3.4** — مرز روز، DST switch و timezone change را با unit tests پوشش بده.
- [ ] **O4.1** — adaptive layout برای tablet/foldable و window size classes اضافه کن.
- [ ] **O4.2** — dynamic color را opt-in و سازگار با contrast semantic حفظ کن.
- [ ] **O4.3** — reduced-motion setting/system preference را برای animationها رعایت کن.
- [ ] **O4.4** — resize، fold/unfold، multi-window، RTL/LTR و font scale را در Heavy UI suite تست کن.
- [ ] **O5.1 — Needs-Owner / ADR only**: گزینه‌های encryption-at-rest، threat model، performance، migration و recovery را در ADR مقایسه کن؛ SQLCipher یا dependency را بدون پذیرش مالک اضافه نکن.
- [ ] **O5.2 — Needs-Owner**: تا تصمیم کتبی مالک، دیتابیس فعلی را تغییر نده.
- [ ] **O6.1** — WorkManager backup policy با زمان‌بندی محلی و بدون foreground service تعریف کن.
- [ ] **O6.2** — SAF destination را با user-granted URI permission نگه دار؛ revoke/invalid destination را قابل‌بازیابی کن.
- [ ] **O6.3** — backup را با codec فعلی و atomic temp/replace اجرا کن؛ فایل ناقص جایگزین آخرین backup نشود.
- [ ] **O6.4** — آخرین backup time، نتیجه، خطا و «بدون پشتیبان برای N روز» را محلی نمایش بده.
- [ ] **O6.5** — process death، reboot، WorkManager retry، storage full، SAF revoke و restore compatibility را تست کن.
- [ ] **O7.1** — contextual reminder rules را فقط از رویدادها/داده محلی و opt-in تولید کن.
- [ ] **O7.2** — rate limit، dedupe، quiet hours، timezone و notification channel را اعمال کن.
- [ ] **O7.3** — snooze/disable/revoke و عدم نمایش هنگام quiet hours را تست کن؛ reminder هیچ‌وقت completion را ثبت نکند.

## 4C. نقشه پس از انتشار — Q تا U (ثبت‌شده، اجرا ممنوع)

> وضعیت همه این موارد Planned — Post-release, owner decision required است. Governance gate: فازهای Q–U فقط پس از تکمیل Gateهای A–J، عبور Native Release Candidate، انتشار Preview، انجام Device QA توسط مالک و تأیید کتبی او آغاز می‌شوند. در این گفتگو هیچ task از Q–U پیاده‌سازی نمی‌شود.

- [ ] **POST-RELEASE-ADR.1** — سند docs/ADR-CONNECTED-FEATURES-AFTER-RELEASE.md را با وضعیت Proposed، دو flavor، جداسازی permission/network، data minimization، consent، secret storage و rollback نگه دار؛ فقط پس از پذیرش کتبی مالک در PR مستقل Accepted شود.
- [ ] **Q1.1** — offline/connected product flavors را طراحی کن؛ flavor offline همان محصول امروز و فاقد INTERNET permission باقی بماند.
- [ ] **Q1.2** — CI manifest و dependency graph هر flavor را بررسی کند؛ offline نباید INTERNET یا network library داشته باشد.
- [ ] **Q1.3** — build/install/test هر flavor و عدم نشت کد connected به offline را تست کن.
- [ ] **Q2.1** — network layer opt-in به تفکیک feature و default-off طراحی کن.
- [ ] **Q2.2** — network activity log قابل‌مشاهده و global kill switch بساز؛ analytics ممنوع بماند.
- [ ] **Q2.3** — disable/revoke/offline transition و عدم network call پس از kill switch را تست کن.
- [ ] **Q3.1** — BYO secrets را در Android Keystore-backed vault طراحی کن؛ key material در source/build ممنوع.
- [ ] **Q3.2** — secret را در backup، log، crash report و clipboard ناخواسته مستثنا کن؛ UI masked و revoke پذیر باشد.
- [ ] **Q3.3** — lockscreen/device change/key invalidation و deletion را تست کن.
- [ ] **Q4.1** — PRIVACY و data-safety متن flavor connected را با data flow واقعی به‌روز کن.
- [ ] **Q4.2** — offline/connected permissions، network destinations، retention و consent را در docs و UI شفاف کن.
- [ ] **R1.1** — OpenRouter BYO key، انتخاب مدل توسط کاربر و نمایش provider/cost metadata را طراحی کن؛ هیچ key مشترک یا proxy پروژه‌ای نباشد.
- [ ] **R1.2** — secret را فقط از Q vault بخوان؛ key هرگز در prompt، log یا analytics ظاهر نشود.
- [ ] **R2.1** — پیش‌نمایش دقیق payload ارسالی قبل از هر request بساز؛ approval per feature/request الزامی باشد.
- [ ] **R2.2** — redaction پیش‌فرض برای account/MT5 identifiers، balance، names و private notes بساز.
- [ ] **R2.3** — health/finance/trading data را toggleهای جدا و default-off قرار بده.
- [ ] **R2.4** — تست کن redaction پیش از ساخت request اجرا می‌شود؛ synthetic data فقط.
- [ ] **R3.1** — Journal assistant را برای draft ساختاریافته از یادداشت کاربر طراحی کن.
- [ ] **R3.2** — missing fields/tags را پیشنهاد بده و خلاصه هفتگی را draft کن؛ هیچ تغییر ژورنال بدون تأیید نوشته نشود.
- [ ] **R3.3** — تست کن قیمت، نتیجه، balance یا fact ناموجود جعل نمی‌شود.
- [ ] **R4.1** — Planning assistant پیشنهاد کار/غذا/ورزش را فقط از داده واردشده بسازد.
- [ ] **R4.2** — خروجی را preview/diff قابل قبول/ویرایش/رد قرار بده؛ توصیه پزشکی ممنوع و disclaimer روشن.
- [ ] **R5.1** — تغییر ساعت کاری/برنامه را به proposal برای routine/trading plan تبدیل کن؛ هیچ auto-apply انجام نشود.
- [ ] **R5.2** — diff و حفظ completed/manual/personal activities را تست کن.
- [ ] **R6.1** — safety boundary را در prompt/API/UI enforce کن: بدون broker access، order action، signal یا financial advice.
- [ ] **R6.2** — AI output را label کن؛ timeout/error، rate limit، cost estimate و graceful offline fallback بساز.
- [ ] **R6.3** — تست کن AI disable شده کاملاً offline می‌ماند و هیچ broker/account integration ندارد.
- [ ] **R7.1** — eval suite را فقط با synthetic journal/planner/health fixtures بساز.
- [ ] **R7.2** — redaction-before-request، draft-only writes و non-fabrication را به eval gates تبدیل کن.
- [ ] **R8.1** — فقط پس از S4، digest خبرهای انتخابی کاربر را با source links بساز.
- [ ] **R8.2** — محتوا را اطلاعاتی نگه دار؛ هیچ trade recommendation یا signal تولید نشود.
- [ ] **S1.1** — ADR برای user-owned cloud storage در برابر self-hosted server و E2E encryption بنویس.
- [ ] **S1.2** — conflict resolution، device identity، key rotation و backup compatibility را طراحی کن.
- [ ] **S1.3** — sync opt-in، merge conflict و حذف/restore را با دو دستگاه مصنوعی تست کن.
- [ ] **S2.1** — encrypted cloud backup به Drive/Dropbox را فقط پس از consent و انتخاب کاربر طراحی کن.
- [ ] **S2.2** — revoke، provider outage، duplicate backup و restore conflict را تست کن.
- [ ] **S3.1** — ADR تقویم device/cloud، permission و conflict policy را بنویس.
- [ ] **S3.2** — calendar sync را opt-in و قابل revoke بساز؛ eventهای شخصی بدون رضایت export نشوند.
- [ ] **S4.1** — ADR برای read-only market data/economic calendar/news sources بنویس؛ منطقه زمانی نمایش Tehran باشد.
- [ ] **S4.2** — source attribution، freshness، missing data و provider outage را نمایش بده.
- [ ] **S4.3** — هیچ market/news data به order placement یا سیگنال تبدیل نشود.
- [ ] **S5.1** — refresh زمان‌بندی‌شده را فقط با WorkManager و constraints مناسب طراحی کن.
- [ ] **S5.2** — retry/backoff، battery، network opt-in و kill switch را تست کن.
- [ ] **T1.1** — ADR انتخاب Kotlin/Compose Multiplatform shared domain/data در برابر native clients جداگانه بنویس.
- [ ] **T1.2** — sync contract و backup-format compatibility را قبل از استخراج module تعریف کن.
- [ ] **T2.1** — shared module را بدون تغییر رفتار Android استخراج کن؛ parity tests نگه داشته شوند.
- [ ] **T2.2** — dependency graph و platform-specific boundary را در CI enforce کن.
- [ ] **T3.1** — Windows/macOS client scope و privacy/release model را تعریف کن.
- [ ] **T3.2** — MT5 desktop import فقط از report/history file باشد؛ notification capture و broker command وجود نداشته باشد.
- [ ] **T4.1** — iOS فقط با Mac، Apple Developer account و تأیید مالک شروع شود؛ HealthKit جایگزین Health Connect شود.
- [ ] **T4.2** — MT5 در iOS فقط از report/history file import شود؛ notification capture وجود نداشته باشد.
- [ ] **T4.3** — parity matrix و privacy/permission/release docs برای هر platform بساز.
- [ ] **U1.1** — scope و data-sharing boundary برای Community/analysis sharing تعریف و threat model بنویس؛ پیش‌فرض private بماند.
- [ ] **U1.2** — consent، preview، revoke/delete و moderation/abuse handling را در ADR مستقل تعریف کن؛ بدون approval چیزی share نشود.
- [ ] **U2.1** — billing/subscription model، entitlement و store policy را در ADR بررسی کن؛ offline core بدون paywall اجباری بماند.
- [ ] **U2.2** — purchase validation، restore purchase، cancellation و data minimization را فقط پس از owner approval طراحی کن.
- [ ] **U3.1** — هر broker connector را جداگانه به‌عنوان read-only adapter با data contract و permission audit تعریف کن.
- [ ] **U3.2** — credentials ممنوع؛ اگر provider نیازمند credential باشد، task تا ADR امنیتی و approval متوقف بماند.
- [ ] **U3.3** — import dedupe، account isolation، source provenance و user review را با synthetic fixtures تست کن.
- [ ] **U4.1** — OCR on-device را از نظر model size، offline inference، retention و حذف تصویر threat-model کن.
- [ ] **U4.2** — ML Kit/TFLite را از نظر license، dependency، privacy و performance در ADR مقایسه کن؛ هیچ تصویر به cloud ارسال نشود.
- [ ] **U4.3** — خروجی OCR فقط draft قابل‌تأیید باشد؛ confidence پایین و فیلد نامعلوم به Review برود.
- [ ] **U5.1** — Wear OS parity/use cases و داده حداقلی مورد نیاز را در ADR تعریف کن.
- [ ] **U5.2** — sync/companion behavior را فقط پس از S1 و با consent جدا طراحی کن.
- [ ] **U6.1** — FOREGROUND_SERVICE و WAKE_LOCK را از نظر Play policy، battery impact و necessity بررسی کن؛ ADR و owner approval لازم است.
- [ ] **U6.2** — تا approval کتبی هیچ manifest permission یا foreground service اضافه نکن.
- [ ] **U7.1** — Health Connect write access را با purpose limitation، consent، revoke و Play declaration بررسی کن.
- [ ] **U7.2** — USE_EXACT_ALARM ممنوع باقی بماند؛ SCHEDULE_EXACT_ALARM و fallback فعلی حفظ شوند.

## 5. ترتیب اجرای بعدی

1. **دامنه مصوب P0–P4 اولویت جاری است:** P0 Legacy fixture mapping تکمیل شد؛ ادامه به‌ترتیب P1 MT5 parser/matching/SL-TP lifecycle → P2 Planner templates/generator → P3 Welcome/Onboarding/Settings → P4 UI/UX/QA.
2. **Step A بعد از تکمیل P0–P4:** WORKFLOW-02 تکمیل شده؛ سپس REPO-01 → BRANCH-01 → DOC-03 طبق Manual.
3. **Step B:** K1 → K3 → K4 → K6 → L1 → L2 → L3 → L4 → L6 → K5. K2 فقط در Release preparation و با دستور مالک اجرا می‌شود.
4. **Step C:** M1–M4 → N1–N3 → O1–O4 → O6–O7. L5، N4 و O5 تا ADR و approval کتبی مالک Needs-Owner می‌مانند.
5. **Step D / Release preparation:** فقط با درخواست مالک؛ K2، Heavy suite و Preview/RC. Device QA و Production signing مالک‌محورند.
6. **Q–U:** فقط ثبت‌شده در roadmap؛ اجرای آن‌ها تا عبور از Governance gate و approval کتبی مالک ممنوع است.
7. بعد از هر PR: بررسی Required Checks روی exact head؛ merge فقط با سبزشدن تمام checkهای لازم؛ سپس بررسی CI روی main.

## 6. Needs-User و موارد مالک‌محور

- تست واقعی روی Galaxy A53: اعطا/لغو Notification Access، MT5 payload واقعی، Health Connect، SAF backup/restore، Doze/reboot/timezone، RTL/TalkBack/font scale و install/upgrade.
- تأیید مجوز جدید به‌جز USE_BIOMETRIC؛ هیچ مجوزی صرفاً برای تکمیل feature اضافه نمی‌شود.
- Production signing، Play Store، Release/RC approval، repository rulesets/security settings، milestone و Release editing.
- هنگام فعال‌سازی main ruleset فقط Fast Gate اجباری باشد؛ Heavy checks هرگز روی PR required نشوند. بررسی monthly grouped Dependabot updates توصیه است، نه تغییر خودکار config.
- اجرای one-time branch archive/delete script و تأیید/refresh کردن Dependabot PRهای قدیمی (از جمله Issue #224) با مالک است؛ Agent می‌تواند فقط branch/PR آماده را بررسی کند.
- دو Screenshot مستقل اعلان MT5 از مالک دریافت و با fixtureهای متنی مقایسه شدند؛ login کامل و raw payload نباید در repo، test fixture یا log ذخیره شوند.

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
