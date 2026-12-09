# تحلیل مرجع WebView قدیمی — مبنای تطبیق Native

> تاریخ بازبینی مستقیم آرشیو: 2026-12-10  
> منبع: `my-project.zip`، اندازه 524,957 بایت، 35 ورودی آرشیو. فایل‌های Java، JavaScript، تست‌ها، Manifest و سه تصویر داخل آرشیو مستقیماً استخراج و بررسی شدند.  
> محدودیت شواهد تصویری: تصاویر `today.png`، `mt5.png` و `journal.png` اسکرین‌شات رابط برنامه‌اند؛ هیچ تصویر مستقلی از اعلان MT5 در ZIP وجود ندارد. بااین‌حال، توضیح ابتدای `tests/mt.js` می‌گوید رشته‌های اعلان تست از اعلان‌های واقعی گوشی مالک گرفته شده و شماره حساب جایگزین شده است. بنابراین رشته‌های متنی fixture شاهد مستقیم موجودند؛ تطبیق تصویری با عکس اعلان‌ها هنوز قابل تأیید نیست.  
> تصمیم معماری: این سند مرجع استخراج رفتار و تست است. WebView، JavaScript Bridge، HTML و PWA به Runtime Native برنمی‌گردند.

## 1. فایل‌های مستقیماً بررسی‌شده

| فایل | اندازه تقریبی در ZIP | نتیجه بررسی |
|---|---:|---|
| `app/src/main/java/ir/trader/journal/MtListener.java` | 2,958 B | فیلتر Package، استخراج متن اعلان، صف SharedPreferences و Deduplication |
| `app/src/main/assets/mt.js` | 6,836 B | Regex parser، state machine سفارش/پوزیشن، matching و محاسبه R |
| `tests/mt.js` | 3,546 B | fixtureهای متنی MT5 و regressionهای batch/order/partial close |
| `app/src/main/assets/index.html` | 79,547 B | هشت مقصد اصلی، تنظیمات، ژورنال، برنامه‌ریز و bridge calls |
| `MainActivity.java` | 6,774 B | WebView، JavaScript bridge، file picker، notification access |
| `Alarms.java` | 3,427 B | یادآور هفتگی در Asia/Tehran و reschedule |
| `AndroidManifest.xml` | — | permissionها و receiverهای نسخه قدیمی |
| `docs/today.png`, `docs/mt5.png`, `docs/journal.png` | — | تصاویر رابط قدیمی، نه تصویر خام اعلان |

## 2. شناسایی اعلان در MtListener.java

ترتیب واقعی دریافت:

1. در `onNotificationPosted` یا هنگام `onListenerConnected`، اعلان به `handle` داده می‌شود؛ هنگام اتصال، اعلان‌های فعال نیز دوباره پیمایش می‌شوند.
2. نام package به lowercase تبدیل می‌شود؛ هر نامی که شامل `metaquotes` یا `metatrader` باشد پذیرفته می‌شود. این یک substring check است، نه allowlist دقیق package.
3. اعلان‌های Group Summary رد می‌شوند.
4. متن ابتدا از `Notification.EXTRA_BIG_TEXT` و در صورت نبود از `Notification.EXTRA_TEXT` خوانده می‌شود؛ مسیرهای دیگر مانند `EXTRA_TEXT_LINES` در این کد پوشش داده نشده‌اند.
5. متن باید با الگوی `^\s*'\d+'\s*:.*` شروع شود. این Regex فقط شکل سرآیند حساب را کنترل می‌کند؛ تشخیص رویداد واقعی را به `mt.js` می‌سپارد.
6. عنوان اعلان به‌عنوان server/title و زمان اعلان یا post time ذخیره می‌شود.
7. صف `q` در SharedPreferences نگهداری و به 500 مورد محدود می‌شود.
8. اعلان تکراری وقتی متن دقیقاً برابر باشد و اختلاف زمان کمتر از 60 ثانیه باشد رد می‌شود.
9. اگر متن شامل `deal #` و `profit:` باشد، یادآور «معامله بسته شد» نمایش داده می‌شود.

**محدودیت‌های مهم Listener قدیمی**
- متن خام اعلان، شامل شماره کامل حساب، در SharedPreferences ذخیره می‌شود؛ این رفتار نباید منتقل شود.
- صف مصرف/acknowledge نمی‌شود؛ `Native.pending()` کل صف را برمی‌گرداند و UI هر 5 ثانیه آن را دوباره پردازش می‌کند. dedupe سمت JS جلوی ثبت مجدد را می‌گیرد، اما هزینه پردازش تکراری باقی است.
- package filter دقیق نیست و channel/source identity یا notification key در رکورد ذخیره نمی‌شود.
- خطاها با `catch (Exception ignored)` پنهان می‌شوند؛ تشخیص علت شکست دشوار است.
- این Listener رضایت دومرحله‌ای Native فعلی را ندارد؛ فقط Notification Access سیستم را بررسی می‌کرد.
- Deduplication بر اساس متن و پنجره زمانی می‌تواند دو رویداد مشروع با متن یکسان را نیز یکی فرض کند.

## 3. Grammar واقعی mt.js

همه پیام‌ها ابتدا باید سرآیند `'ACCOUNT' :` داشته باشند؛ سپس whitespace نرمال می‌شود.

### 3.1 Order
الگوی پشتیبانی‌شده:
- Operation: `added`, `canceled`, `cancelled`, `modified`, `expired`
- Ticket سفارش: `order #...`
- Side: `buy` یا `sell`
- Type: خالی برای Market یا یکی از `limit`, `stop`, `stop limit`
- Volume و Symbol
- Price: `market` یا عدد
- SL/TP اختیاری

نمونه شکل پیام:
```text
'ACCOUNT': added order #123 sell 0.02 BTCUSD at market sl: 43877.70 tp: 41452.12
'ACCOUNT': added order #124 sell limit 0.02 BTCUSD at 43042.03 sl: 43984.83 tp: 41477.83
'ACCOUNT': canceled order #124 sell limit 0.02 BTCUSD at 43042.03
```

### 3.2 Deal
الگو:
- `deal #TICKET buy|sell VOLUME SYMBOL at PRICE done`
- Profit و Currency اختیاری‌اند.
- `based on order #...` اختیاری است.

در state machine قدیمی، نبودن profit به‌عنوان entry و وجود profit (حتی صفر) به‌عنوان exit تفسیر می‌شود. این heuristic باید در Native با event semantics و تأیید کاربر محافظه‌کارانه بازطراحی شود.

### 3.3 Position Modified
الگو:
```text
'ACCOUNT': position sell 0.02 BTCUSD modified: sl: 43877.70, tp: 40822.16 -> sl: 43560.57, tp: 40822.16
```
موتور old/new SL/TP را استخراج می‌کند؛ ترتیب و وجود هر دو فیلد باید در تست‌ها پوشش داده شود.

## 4. State machine و رفتارهای آزموده‌شده در tests/mt.js

- eventها در batch بر اساس دقیقه، rank رویداد و timestamp مرتب می‌شوند؛ Added Order پیش از Deal، سپس Position Modified و خروج پردازش می‌شود.
- dedupe با `seen` انجام می‌شود؛ فهرست تا 3,000 signature نگهداری می‌شود.
- سفارش‌ها با account suffix چهاررقمی و ticket در `ord/pend` نگهداری می‌شوند.
- ورود Deal، سفارش pending مرتبط را حذف و پوزیشن باز می‌سازد.
- Position Modified با account suffix، server title، symbol، side، volume و old SL/TP جست‌وجو می‌شود.
- خروج Deal با جهت مخالف و symbol جست‌وجو می‌شود؛ profit sign فقط hint است و انتخاب نهایی با حجم/اولین candidate انجام می‌شود.
- خروج جزئی از حجم پوزیشن کم می‌کند و اگر کامل بسته نشود پوزیشن باز می‌ماند.
- R از Entry و SL اولیه محاسبه می‌شود، نه SL فعلی.
- خروج بدون ورود در `wait` نگهداری می‌شود.
- ورود بدون SL اولیه برای محاسبه R کامل تلقی نمی‌شود و به تکمیل دستی نیاز دارد.

### Assertionهای موجود
- 8 رشته اعلان در fixture اصلی: Added Market، Deal entry، دو Position Modified، Deal exit، Added Market، Added Sell Limit و Canceled Limit.
- همه 8 پیام باید شناخته شوند.
- یک batch، ورود تک‌به‌تک و batch معکوس باید یک خروجی بسته‌شده یکسان بسازند.
- تحویل دوباره همان پیام‌ها نباید معامله جدید بسازد.
- شماره کامل حساب نباید در state باقی بماند.
- pending order و exit-before-entry باید در wait/pending دیده شوند.
- late SL، دورترشدن SL، partial close و profit با جداکننده هزارگان تست شده‌اند.
- متن غیرمرتبط باید null و قالب ناشناخته باید unknown شود.

**پوشش ناقص fixtureها:** تست فعلی به‌صورت صریح همه Operationها، هر چهار Pending Type، هر دو Side برای هر نوع، Expired، Modified Order، حذف SL/TP با صفر، چند پوزیشن هم‌مشخصات، server/account collision و اصلاحات دیررس پس از پردازش batch را پوشش نمی‌دهد. وجود Regex برای یک قالب به‌تنهایی اثبات تست آن نیست.

## 5. ایرادهای منطقی Legacy که نباید به Native منتقل شوند

1. هویت حساب با چهار رقم آخر کوتاه می‌شود؛ دو حساب هم‌سرور با suffix یکسان ممکن است برخورد کنند.
2. در Position Modified، اگر چند candidate مقدار old SL/TP یکسان داشته باشند، `exact[0]` اولین مورد را انتخاب می‌کند؛ ابهام الزاماً متوقف نمی‌شود.
3. خروج با ticket پوزیشن به‌طور قطعی وصل نمی‌شود؛ symbol/side/volume و profit sign برای انتخاب استفاده می‌شوند.
4. خروج پیش از ورود در `wait` می‌ماند؛ در کد، replay خودکار قطعی پس از رسیدن ورود دیده نمی‌شود.
5. تغییر Position قبل از ورود می‌تواند «پوزیشن پیدا نشد» شود و رویداد برای replay ساختاریافته نگهداری نمی‌شود.
6. تغییر Order و تغییر Position دو event جدا هستند، اما state قدیمی بخشی از اطلاعات را در `ord` و بخشی را در `open` نگه می‌دارد؛ اصلاح Order همیشه معادل تغییر پوزیشن نیست.
7. نبود SL/TP و صفر صریح در مدل قدیمی به‌خوبی از هم تفکیک نشده‌اند؛ `num(undefined)` مقدار صفر می‌دهد.
8. خروجی چند پوزیشن مشابه ممکن است به اولین candidate وصل شود؛ flag هشدار بعد از انتخاب، جلوی انتخاب اشتباه را نمی‌گیرد.
9. رویدادهای دیررس پس از پردازش batch به‌صورت کامل و قطعی replay نمی‌شوند.
10. `log` متن پیام را با شماره حساب کوتاه‌شده نگه می‌دارد؛ Listener اولیه همچنان متن خام و login کامل را در صف ذخیره کرده است.
11. رویدادهای تکراری با یک متن در فاصله کمتر از یک دقیقه ممکن است به‌اشتباه duplicate فرض شوند.

## 6. Native فعلی در مقایسه با Legacy

مسیرهای بررسی‌شده در main:
- `Mt5NotificationListenerService.kt`
- `Mt5NotificationParser.kt`
- `Mt5NotificationCaptureCoordinator.kt`
- `Mt5PendingNotification.kt`
- `Mt5NotificationImportRepository.kt`
- `Mt5NotificationParserTest.kt`
- `Mt5NotificationCaptureCoordinatorTest.kt`

### آنچه Native فعلی دارد
- فیلتر منبع اعلان و دو Gate مستقل Android Notification Access و رضایت داخل برنامه.
- بررسی consent پیش از خواندن payload و بررسی مجدد پیش از persist.
- parser محدود برای قالب عمومی `order #...` و `deal #...`.
- validation عدد، timestamp، symbol، currency و جهت SL/TP.
- deduplication مبتنی بر digest و notification identity.
- ذخیره فیلدهای ساختاریافته، نه متن خام اعلان.
- Inbox و import با اقدام صریح کاربر؛ close import به انتخاب صریح معامله نیاز دارد.
- close import فعلی فقط full-volume را می‌پذیرد؛ partial close باید Pending بماند.

### Gapهای قطعی نسبت به Grammar Legacy
- `added/canceled/cancelled/modified/expired order` در enum/Parser Native وجود ندارد.
- نوع Market/Limit/Stop/Stop Limit در مدل Native وجود ندارد.
- `at market` و trigger price از execution price جدا نشده‌اند.
- `based on order #...` به‌عنوان related order ticket مستقل استخراج نمی‌شود.
- Position Modified با before/after SL/TP پشتیبانی نمی‌شود.
- صفر صریح برای حذف SL/TP قابل نمایش نیست؛ Native فعلی مقادیر SL/TP غیرمثبت را رد می‌کند.
- order/deal/position ticket در مدل واحد `referenceTicket` ادغام شده‌اند.
- تطبیق خودکار ticket محور و replay رویدادهای وابسته پیاده‌سازی نشده است.
- متدهای repository باید entry/exit semantics را به‌صورت صریح enforce کنند؛ صرف DEAL بودن برای تشخیص ورود کافی نیست.

## 7. نقشه انتقال به Kotlin — شناسه‌های اجرایی

| Legacy behavior | Native destination | ریزتسک مرجع |
|---|---|---|
| دریافت امن package/payload | Listener + CaptureCoordinator | MT5-05.6 تا MT5-05.8 |
| Grammar Order operation/type | Mt5NotificationParser + typed event | MT5-01.11 تا MT5-02.3 |
| Deal و related order ticket | typed event + lifecycle matcher | MT5-01.15، MT5-03.7 تا MT5-03.10 |
| Position Modified old/new | change event/history | MT5-01.16، MT5-04.1 تا MT5-04.8 |
| dedupe و out-of-order | Inbox repository + replay | MT5-03.5، MT5-03.6، MT5-05.7 |
| خروج کامل/جزئی | Trade domain + reviewed import | MT5-01.10، MT5-04.5، MT5-04.9 |
| Planner templates | Planner domain/Room/DataStore | PLAN-01 تا PLAN-05 |
| Full Welcome/Settings | Onboarding/Settings Compose | ONB-01 تا SET-03 |

## 8. index.html و منطق برنامه‌ریز

هشت مقصد ناوبری در فایل: Today، Checklist، Journal، Rules، Positions، Reports، Advanced Analytics و Routine Builder.

- Today: ساعت تهران، وضعیت پنجره معاملاتی، تایم‌لاین 24 ساعته، برنامه روز، چک‌لیست و پیشرفت هفتگی.
- Checklist: پنج مرحله Pre-market، قبل از ورود، مدیریت معامله، پایان روز و مرور هفتگی.
- Journal: CRUD معامله، سه شاهد/تأیید، احساس، ستاپ، خطا، یادداشت، تصاویر قبل/بعد، CSV و backup.
- Rules: پنجره لندن/آمریکا، خبر، تایم‌پوینت، سقف ریسک و تعداد معاملات.
- Positions: ثبت دستی پوزیشن، پایش SL/TP و هشدار رسیدن قیمت مرجع؛ مسیر قیمت مرجع XAUUSD از xaus.com به Native منتقل نمی‌شود.
- Reports/Analytics: Win Rate، مجموع R، Expectancy، Profit Factor، Drawdown و breakdown زمانی/رفتاری.
- Routine Builder: wake/sleep، روزهای تمرین، دو پنجره بازار، فعالیت‌های شخصی، Preview برنامه و خروجی ICS.
- storage مرورگر از helper `sto` و localStorage استفاده می‌کند؛ کلیدهای مجاز Backup شامل `cfg`, `journal`, `mt`, `open`, `tp`, `nw`, `lp`, `rtc`، کلیدهای روزانه و تصاویر `im...` هستند.

### منطق زمان‌بندی
- منطقه پایه `Asia/Tehran` و شروع هفته شنبه است.
- لندن و نیویورک در حالت timezone-aware با `Europe/London` و `America/New_York` محاسبه می‌شوند؛ زمان ثابت نیز وجود دارد.
- قالب روز از بیداری/خواب، روزهای تمرین، پنجره‌ها و فعالیت‌های شخصی ساخته می‌شود.
- فعالیت شخصی به برنامه افزوده و تداخل با بازار/خواب/بیداری هشدار داده می‌شود.
- ICS هفتگی با تکرار و VALARM تولید می‌شود.
- Native باید با `java.time` و timezone database اندروید بازپیاده‌سازی کند؛ نه با انتقال JavaScript یا API وب.

## 9. Alarms.java، MainActivity.java و Manifest قدیمی

- `Alarms.java`: یادآور هفتگی در `Asia/Tehran`؛ روز 0 شنبه؛ فقط نزدیک‌ترین زمان بعدی را با یک PendingIntent زمان‌بندی می‌کند؛ اگر بیش از 15 دقیقه دیر برسد، هشدار را رد می‌کند؛ بعد از هر اجرا مورد بعدی را زمان‌بندی می‌کند.
- `MainActivity.java`: WebView با JavaScript و DOM Storage فعال، bridge با نام `Native`، خواندن صف MT5، بررسی Notification Access، بازکردن تنظیمات سیستم، نمایش notification، ذخیره فایل و ثبت آلارم.
- Manifest قدیمی دارای INTERNET، POST_NOTIFICATIONS، VIBRATE، RECEIVE_BOOT_COMPLETED، USE_EXACT_ALARM و SCHEDULE_EXACT_ALARM است؛ `Alarms` برای BOOT_COMPLETED و MY_PACKAGE_REPLACED ثبت شده است.

**هیچ‌یک از permissionهای ممنوع/نامتناسب Legacy الگوی انتقال نیستند.** Native همچنان بدون INTERNET و بدون USE_EXACT_ALARM می‌ماند؛ مجوز جدید بدون rationale، on-use، revoke path و تأیید مالک اضافه نمی‌شود.

## 10. موارد خارج از انتقال

- WebView، JavaScript Bridge، HTML/PWA، Service Worker و Browser Notification API.
- دریافت قیمت بیرونی XAUUSD، خبر یا داده بازار از شبکه.
- انتقال خام LocalStorage یا متن خام اعلان به Room.
- انتقال مستقیم فرض‌های risk/contract/balance؛ داده مالی ناموجود باید خالی بماند.
- اجرای خودکار تغییر ژورنال از event مبهم یا بدون تأیید کاربر.

## 11. معیار پایان ممیزی
- [x] استخراج و بازبینی مستقیم ZIP و فایل‌های Java/JS/تست/Manifest.
- [x] ثبت Grammar واقعی و assertionهای موجود تست Legacy.
- [x] مقایسه parser و import فعلی Native با grammar قدیمی.
- [x] شناسایی تصاویر موجود و ثبت نبود screenshot مستقل اعلان در ZIP.
- [ ] ساخت fixtureهای ساختگی Kotlin برای تمام grammarهای تأییدشده.
- [ ] اجرای regression parity در PRهای کدنویسی MT5.
- [ ] همگام‌سازی FEATURES و راهنمای MT5 با وضعیت واقعی پس از هر PR.
