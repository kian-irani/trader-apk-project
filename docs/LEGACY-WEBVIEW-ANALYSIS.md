# تحلیل مرجع WebView و بسته اولیه — مبنای تطبیق Native

> بازبینی مستقیم: 2026-12-10  
> منبع: `my-project.zip`، 35 ورودی و 524,957 بایت. آرشیو در این نشست مستقیماً استخراج شد؛ فایل‌های Java، JavaScript، تست، Manifest و workflow بررسی شدند. برای رعایت سیاست مخزن، SHA و inventory هش فایل‌ها در مستند زنده نگهداری نمی‌شود.  
> تصمیم معماری: این بسته فقط مرجع رفتار و تست Legacy است. WebView، JavaScript Bridge، HTML، PWA یا شبکه Legacy به Android Native Runtime برنمی‌گردد.

## 1. فهرست منابع بررسی‌شده

| مسیر داخل ZIP | اندازه | بررسی |
|---|---:|---|---|
| `app/src/main/java/ir/trader/journal/MtListener.java` | 2,958 B | کامل |
| `docs/archive/legacy-web/android-assets/mt.js` | 6,836 B | کامل |
| `docs/archive/legacy-web/tests/mt.js` | 3,546 B | کامل؛ اجرا شد |
| `app/src/main/java/ir/trader/journal/MainActivity.java` | 6,774 B | کامل |
| `app/src/main/java/ir/trader/journal/Alarms.java` | 3,427 B | کامل |
| `docs/archive/legacy-web/android-assets/index.html` | 79,547 B | کامل |
| `app/src/main/AndroidManifest.xml` | 1,974 B | کامل |
| `README.md`, `README-APK.md`, Gradle و workflow | — | — | ساختار و ادعاهای build بررسی شد |

فایل‌های دیگر آرشیو شامل `Notes.java`، آیکون‌ها، تصاویر مستندات، تنظیمات Gradle و کپی workflow هستند. این فهرست، موجودی خود آرشیو است و به معنی قابل انتقال بودن آن‌ها به محصول Native نیست.

### تصاویر موجود در ZIP و ارتباط با درخواست عکس اعلان
آرشیو سه تصویر مستندات دارد: `docs/screenshots/today.png` (156,318 B)، `docs/screenshots/journal.png` (156,900 B) و `docs/screenshots/mt5.png` (178,408 B). هر سه Screenshot داخل ZIP از رابط خود نرم‌افزار هستند؛ `mt5.png` صفحه Positions/MT5 است و تصویر خام Notification اندروید نیست. علاوه بر ZIP، مالک در همین گفتگو دو Screenshot مستقل از Notification Shade گوشی ارسال کرد. در آن‌ها عنوان `LiteFinance-MT5-Demo` و پیام‌های واقعی Added Market، Deal entry/close، دو Position Modified و Added/Canceled Sell Limit دیده می‌شوند؛ متن/Regex و ترتیب رویدادهای قابل مشاهده با fixtureهای `docs/archive/legacy-web/tests/mt.js` تطبیق دارند. تصویرها شامل login کامل هستند؛ این شناسه در این سند، fixture، Log یا سورس تکرار نشده است. تست Legacy نیز تصریح می‌کند account در fixture جایگزین شده است.

## 2. موتور واقعی تشخیص اعلان MT5 در نسخه اولیه

### شواهد دو Screenshot مستقل اعلان گوشی

دو تصویر ارسالی، یک مجموعه هشت‌تایی از اعلان‌های MetaTrader 5 با منبع LiteFinance-MT5-Demo را نشان می‌دهند. پوشش بصری قابل‌مشاهده:

1. Added Market برای Buy و Sell؛
2. Deal برای هر دو جهت، همراه عبارت based-on-order؛
3. دو Position Modified مستقل: یکی فقط TP و دیگری فقط SL را تغییر می‌دهد و هر دو مقدار before/after دارند؛
4. Added Sell Limit و سپس Canceled همان سفارش معلق.

این شواهد، نیاز به parse جداگانه operation، order type، side، related order ticket و old/new SL/TP را تأیید می‌کنند. ترتیب نمایش اعلان‌ها در Notification Shade معکوس زمان است؛ موتور Native باید timestamp را حفظ کند و به ترتیب ظاهری لیست اعتماد نکند. تصویرها شامل شناسه حساب و داده معاملاتی هستند؛ هیچ تصویر، login، ticket، قیمت یا مقدار حساب از آن‌ها به repository منتقل نمی‌شود. fixtureهای Kotlin باید داده synthetic مستقل داشته باشند.


### 2.1 مسیر دریافت اعلان — `MtListener.java`

1. کلاس `MtListener` از `NotificationListenerService` ارث می‌برد.
2. در اتصال Listener، اعلان‌های فعال با `getActiveNotifications()` دوباره بررسی می‌شوند؛ در `onNotificationPosted` نیز اعلان جدید پردازش می‌شود.
3. نام package با `metaquotes` یا `metatrader` فیلتر می‌شود؛ اعلان Group Summary رد می‌شود.
4. متن ابتدا از `EXTRA_BIG_TEXT` و در نبود آن از `EXTRA_TEXT` خوانده می‌شود.
5. فقط متن منطبق با الگوی ابتدای پیام `'عدد' :` پذیرفته می‌شود؛ عنوان و زمان اعلان نیز نگه‌داری می‌شوند.
6. صف در SharedPreferences با کلید `q` نگه‌داری می‌شود و حداکثر 500 پیام را حفظ می‌کند.
7. dedupe دریافت‌کننده: متن دقیقاً برابر و اختلاف زمان کمتر از 60 ثانیه؛ نوشتن با `commit()` انجام می‌شود.
8. برای متن دارای `deal #` و `profit:` یک Notification تکمیل ژورنال نمایش داده می‌شود.

**نکته امنیتی مهم:** این Legacy متن خام اعلان را همراه عنوان و زمان در SharedPreferences ذخیره می‌کند و از Bridge به JavaScript برمی‌گرداند. بنابراین روش ذخیره‌سازی آن نباید به Native منتقل شود. مستند Native فعلی الزام می‌کند متن خام فقط transient باشد و فقط فیلدهای ساختاریافته مجاز و digest ذخیره شوند. همچنین حساب کامل در متن اعلان ورودی وجود دارد؛ در Legacy صرفاً بخشی از state پردازش به چهار رقم پایانی محدود می‌شود، نه صف خام.

### 2.2 Grammar — `mt.js`

Parser ابتدا پیشوند حساب را از متن جدا می‌کند، whitespace را فشرده می‌کند و سه خانواده اصلی را با Regex تشخیص می‌دهد:

- **ORDER:** `added | canceled | cancelled | modified | expired order #ticket`، جهت Buy/Sell، نوع اختیاری `stop limit | limit | stop`، حجم، نماد، قیمت یا عبارت market، و SL/TP اختیاری. نوع خالی در این grammar به معنی Market است.
- **DEAL:** شماره Deal، جهت، حجم، نماد، قیمت اجرا، profit/currency اختیاری و `based on order #...` اختیاری.
- **POSITION MODIFIED:** جهت، حجم، نماد و مقدارهای قدیم و جدید SL/TP در ساختار `modified: old -> new`.

نتیجه parse شامل account، kind و فیلدهای ساختاریافته است؛ متن نامنطبق با پیشوند حساب `null` و متن دارای پیشوند حساب ولی grammar ناشناخته با `kind: unknown` برمی‌گردد.

### 2.3 موتور state و تطبیق — `mt.js`

- state حافظه‌ای شامل `open`، `pend`، `ord`، `wait`، `seen` و `log` است؛ رابط آن را در localStorage نگه می‌دارد.
- رویدادهای یک batch بر اساس دقیقه، سپس rank نوع رویداد و زمان مرتب می‌شوند: order-added، deal بدون profit (ورود)، position-modified، deal دارای profit (خروج)، سپس بقیه.
- dedupe deal از چهار رقم آخر حساب + deal ticket استفاده می‌کند؛ برای سایر رویدادها متن نرمال‌شده و دقیقه در signature وارد می‌شود. این dedupe در سطح الگوریتم Legacy است و باید در Native با هویت کامل account/server و event ticket بازطراحی و تست شود.
- order ticket برای نگهداری اطلاعات SL/TP و سفارش معلق استفاده می‌شود؛ لغو/انقضا pending و order cache را حذف می‌کند.
- ورود با DEAL فاقد profit تشخیص داده می‌شود؛ order مرتبط از طریق `based on order` برای یافتن SL/TP اولیه استفاده می‌شود.
- Position Modified با ترکیب account چهاررقمی، server title، symbol، side و volume و سپس مقایسه SL/TP قبلی تطبیق داده می‌شود؛ اگر یک candidate یکتا باشد fallback انجام می‌شود.
- خروج با DEAL دارای profit تشخیص داده می‌شود؛ candidateها با account/server، symbol و جهت مخالف محدود می‌شوند، سپس علامت سود و حجم برای انتخاب تقریبی استفاده می‌شود.
- حجم خروج از حجم باز کم می‌شود؛ خروج جزئی، خروج بیش از حجم و چند candidate مشابه flag می‌گیرند.
- R با Entry و SL اولیه محاسبه می‌شود؛ SL دورتر شدن flag می‌گیرد و SL/TP جاری به‌روز می‌شوند.
- اگر خروج ورود متناظر نداشته باشد یا SL اولیه معتبر نباشد، خروج در `wait` باقی می‌ماند.

### 2.4 محدودیت‌های اثبات‌شده Parser/Matcher Legacy

این منطق مرجع ارزشمند است، اما تطبیق مالی قطعی یا قابل انتقال بدون اصلاح نیست:

1. وجود `profit` معیار تشخیص ورود/خروج است؛ چون profit در grammar اختیاری است، DEAL خروج بدون profit ممکن است اشتباهاً ورود شناخته شود.
2. در انتخاب candidate خروج، `based on order`/order ticket به‌عنوان کلید تطبیق نهایی استفاده نمی‌شود؛ تطبیق عمدتاً heuristic و مبتنی بر symbol/side/volume/profit است.
3. Position Modified فاقد position ticket در grammar است و با symbol/side/volume/SL/TP قبلی match می‌شود؛ چند پوزیشن مشابه می‌تواند مبهم باشد.
4. مقدار غایب و صفر صریح در parser با `num(undefined) = 0` یکسان می‌شوند؛ حذف SL/TP از مقدار اعلام‌نشده قابل تفکیک نیست.
5. ترتیب SL و TP در regex محدود است؛ ترتیب دلخواه، فیلدهای اضافه، قالب locale متفاوت و چند grammar ناشناخته پشتیبانی‌شده فرض نمی‌شوند.
6. sort فقط روی پیام‌هایی اثر دارد که هم‌زمان در یک batch به `apply` برسند؛ دریافت تک‌به‌تکِ خارج از ترتیب با sort قبلی اصلاح نمی‌شود.
7. order modified با امضای dedupe جداگانه مدیریت می‌شود و تاریخچه کامل تغییرات قبل/بعد به شکل event ledger نگهداری نمی‌شود.
8. signature غیر-DEAL به دقیقه وابسته است؛ دو تغییر مشابه در یک دقیقه ممکن است به‌اشتباه تکراری شوند. چهار رقم آخر حساب نیز شناسه یکتای کافی نیست.
9. cache سفارش محدود به 200 مورد است و `seen` تا 3000 مورد نگه‌داری می‌شود؛ سیاست eviction باید در Native آگاهانه و با حفظ رویدادهای unresolved طراحی شود.
10. خروج با نبود SL اولیه از open کم می‌شود و سپس در wait می‌ماند؛ این رفتار برای bookkeeping دقیق partial close و reconciliation چند deal نیازمند بازطراحی است.

### 2.5 تست‌های Legacy — `docs/archive/legacy-web/tests/mt.js`

فرمان `node docs/archive/legacy-web/tests/mt.js` در این بازبینی اجرا شد؛ 20 assertion چاپ‌شده PASS شدند. پوشش مشاهده‌شده:

- هشت اعلان نمونه: Added Market، Deal entry، دو Position Modified، Deal close، Added Buy Market، Added Sell Limit و Canceled.
- پردازش batch، تک‌به‌تک و batch معکوس؛ یک معامله بسته، مقدارهای Entry/Exit/SL اولیه/R/Profit.
- دو تغییر SL/TP، flag تغییر ازدست‌رفته و dedupe تحویل مجدد.
- عدم نگه‌داری شماره حساب کامل در state پردازش‌شده.
- pending order، خروج بدون ورود، SL دیرهنگام، دورترشدن SL و partial close.
- جداکننده هزارگان سود، متن نامرتبط و قالب ناشناخته.

**محدودیت تست:** «تک‌به‌تک» به معنی replay با ترتیب اصلی است، نه شبیه‌سازی تحویل تک‌به‌تکِ نامرتب. داده نمونه حساب را به `00000000` تغییر داده و عنوان سرور `LiteFinance-MT5-Demo` دارد. این تست‌ها رفتار Legacy را ثابت می‌کنند؛ صحت تطبیق خودکار در همه بروکرها یا payloadهای MT5 را ثابت نمی‌کنند.

## 3. اتصال WebView و Bridge — `MainActivity.java`

- Activity یک WebView می‌سازد، JavaScript و DOM Storage را فعال می‌کند و assetها را از host داخلی `appassets.androidplatform.net` سرو می‌کند.
- JavaScript interface با نام `Native` این عملیات را ارائه می‌دهد: خواندن صف اعلان‌ها، بررسی/بازکردن Notification Access، درخواست POST_NOTIFICATIONS، نمایش Notification، تنظیم و تست Alarm و ذخیره فایل با SAF.
- لینک خارجی از WebView خارج و در مرورگر سیستم باز می‌شود.
- فایل‌خوانی با chooser و فایل‌نویسی با `ACTION_CREATE_DOCUMENT` انجام می‌شود.
- رابط هر پنج ثانیه صف MT5 را poll می‌کند و هنگام بازگشت اپ نیز دوباره pull می‌کند.

این Bridge و WebView صرفاً توضیح معماری Legacy هستند؛ در Native باید از Repository، ViewModel، NotificationListenerService، SAF و Alarm/WorkManager متناسب با سیاست فعلی استفاده شود.

## 4. یادآورها — `Alarms.java`

- برنامه هفتگی بر مبنای `Asia/Tehran` و روز هفته با شنبه به‌عنوان index صفر محاسبه می‌شود.
- برای هر alarm، زمان بعدی با Calendar و timezone صریح محاسبه می‌شود.
- نزدیک‌ترین alarm با `setExactAndAllowWhileIdle` زمان‌بندی می‌شود؛ از Android 12 در صورت نداشتن اجازه exact alarm، مسیر inexact استفاده می‌شود.
- پس از fire، رویدادهای منطبق نمایش داده و زمان بعدی schedule می‌شود.
- اگر اعلان بیش از 15 دقیقه دیر برسد، reminder از دست‌رفته نمایش داده نمی‌شود.
- receiver به BOOT_COMPLETED و MY_PACKAGE_REPLACED متصل است؛ تست alarm جداگانه دو دقیقه بعد اجرا می‌شود.

**موارد نیازمند بازطراحی Native:** لغو PendingIntent وقتی دیگر alarm وجود ندارد، رفتار test alarm، خطاهای خاموش‌شده، reboot/timezone/DST، مجوزها و Doze باید با تست مشخص شوند. منطق Legacy مجوز یا رفتار Android جدید را به‌تنهایی اثبات نمی‌کند.

## 5. قابلیت‌های HTML و برنامه‌ریز — `index.html`

### 5.1 مقصدها و ورودی‌ها
هشت مقصد قابل مشاهده عبارت‌اند از Today، Checklist، Journal، Rules، Positions، Reports، Advanced Analytics و Routine Builder. فرم شروع اولیه نام نمایشی، ساعت بیداری/خواب، timezone سرور چارت و فعالیت‌های خارج از روتین را می‌گیرد.

### 5.2 قالب برنامه و زمان
- تنظیمات پیش‌فرض روتین در کد شامل wake/sleep و چهار مرز زمانی پنجره‌هاست؛ این‌ها default نسخه قدیمی‌اند و نباید به‌عنوان مقدار تأییدشده برای کاربر جدید استفاده شوند.
- تنظیمات قابل تغییر شامل ساعت خواب/بیداری، دو پنجره بازار، روزهای هفته، روزهای تمرین قدرتی و فعالیت‌های شخصی با عنوان/روز/شروع/پایان است.
- محاسبه برنامه از timezone `Asia/Tehran` استفاده می‌کند؛ روز هفته با شروع شنبه تعریف شده است.
- حالت DST برای لندن/نیویورک و حالت زمان ثابت تهران وجود دارد؛ کاربر می‌تواند زمان‌های بازار و تایم‌پوینت‌ها را تغییر دهد.
- خروجی شامل بلوک‌های روز، پنجره‌های معاملاتی، فعالیت‌های شخصی، هشدار تداخل، چک‌لیست روز و ICS هفتگی است.
- فعالیت‌های شخصی، زمان خواب/بیداری، آماده‌سازی خواب، تمرین و استراحت در تولید برنامه لحاظ می‌شوند.
- قالب برنامه باید در Native با `java.time` و IANA ZoneId بازنویسی و با DST/تغییر timezone تست شود؛ انتقال خط‌به‌خط JS مناسب نیست.

### 5.3 Checklist، Journal، Rules و Reports
- Checklist پنج دسته دارد: قبل از بازار، قبل از ورود، مدیریت معامله، پایان روز و مرور هفتگی؛ پاک‌سازی checklist ورود بعدی جداگانه وجود دارد.
- Journal فیلدهای symbol، side، volume، entry، SL، TP، risk، planned/actual R، emotion، setup، mistake، سه تأیید ورود، notes و تصاویر قبل/بعد دارد.
- Rules شامل ریسک هر معامله، سقف زیان روزانه، تعداد ضرر/معامله، تنظیمات قرارداد هر نماد، پنجره‌ها، خبرها و تایم‌پوینت‌هاست.
- Positions شامل فرم پوزیشن، SL/TP، احساس/ستاپ و هشدار قیمت دستی است؛ یک مسیر دریافت قیمت XAUUSD از endpoint بیرونی نیز در کد وجود دارد.
- Reports شامل هدف‌ها، فیلتر تاریخ، منحنی R، خلاصه روزانه و خروجی متنی است؛ Advanced Analytics برش‌های زمانی/رفتاری ارائه می‌دهد.
- backup/restore JSON و CSV در localStorage انجام می‌شود؛ restore قدیمی جایگزینی داده را با confirm انجام می‌دهد.
- تصویرها در نسخه وب به JPEG تبدیل و در localStorage نگه‌داری می‌شوند؛ این محدودیت حجم/حافظه باید در طراحی Native با Photo Picker و app-private storage بررسی شود.

### 5.4 مواردی که نباید منتقل شوند
- endpoint قیمت XAUUSD و هر fetch/network، چون با Offline-first ناسازگار است.
- Web Notification، vibration، beep، Service Worker، PWA و polling پنج‌ثانیه‌ای WebView.
- نگه‌داری raw notification text در SharedPreferences.
- قراردادهای فرضی، موجودی حساب یا مقادیر مالی پیش‌فرض؛ همه داده‌های مالی باید خالی بمانند تا کاربر وارد کند.
- هیچ مسیر بازکردن/ویرایش/بستن سفارش واقعی در Native ایجاد نمی‌شود؛ هر واژه «باز کردن پوزیشن» در UI Legacy فقط رفتار شبیه‌سازی/ژورنال محلی بوده و مجوز تعامل با بروکر نیست.

## 6. ماتریس Legacy به Native و ریزکارهای باقی‌مانده

| ID | رفتار/شاهد Legacy | مقصد Native | کار لازم / پذیرش |
|---|---|---|---|
| LEG-01 | Today، تایم‌لاین، وضعیت پنجره و برنامه روز | Today/Planner | تطبیق خروجی و وضعیت روز؛ UX و device QA باز |
| LEG-02 | پنج دسته Checklist | Trading Checklist | mapping آیتم‌ها، reset محدود و حفظ تاریخچه |
| LEG-03 | ژورنال با emotion/setup/mistake/evidence | Trading Journal | parity فیلدها، تصاویر، backup و گزارش |
| LEG-04 | SL اولیه و محاسبه R بر اساس آن | MT5/Journal domain | تفکیک Initial/Current و regression فرمول |
| LEG-05 | سقف ریسک/ضرر و تعداد معاملات | Risk rules | edge tests و هشدار محلی؛ بدون اجرای سفارش |
| LEG-06 | timezone سرور و تنظیم per-symbol | Trading settings | داده قراردادی فقط از کاربر؛ بدون پیش‌فرض خطرناک |
| LEG-07 | گزارش پنجره/روز/احساس/خطا/ستاپ | Reports | محاسبات، timezone، حساب/ارز و نمونه کم |
| LEG-08 | routine builder با wake/sleep و بازار | Planner templates | catalog، generator، preview و safe apply |
| LEG-09 | روزهای تمرین و استراحت | Fitness/Planner | اتصال برنامه تمرین به template و recovery |
| LEG-10 | فعالیت شخصی با روز/ساعت | Planner/Calendar | حفظ event دستی و اولویت تعهد ثابت |
| LEG-11 | هشدار پنجره، خبر و سقف ریسک | Native reminders | lifecycle، reboot، Doze، timezone و dedupe |
| LEG-12 | ICS هفتگی | Calendar export | تصمیم MVP؛ در غیر این صورت backlog جدا |
| LEG-13 | Backup JSON/CSV | Native backup/export | preview، تأیید، rollback، schema compatibility |
| LEG-14 | MT5 listener/parser/state | MT5 inbox/domain | parser Kotlin، identity، matcher و tests |
| LEG-15 | قیمت XAUUSD بیرونی | هیچ‌کدام | Out of scope؛ حفظ Offline-first |
| LEG-16 | WebView/Bridge/PWA | Native architecture | Out of scope؛ عدم بازگشت WebView |

## 7. ریزتسک‌های تأییدشده از ممیزی ZIP

### MT5
- [ ] **MT5-01.11** — تست صریح DEAL خروج بدون profit؛ classifier نباید صرفاً از وجود profit برای تشخیص ورود/خروج استفاده کند.
- [ ] **MT5-01.12** — test matrix برای فیلدهای SL/TP با ترتیب متفاوت، حذف SL، حذف TP، صفر صریح و فیلد غایب.
- [ ] **MT5-01.13** — تست خروج‌های متوالی/partial با order ticket متفاوت و چند پوزیشن هم‌نماد/هم‌جهت؛ تطبیق باید بر ticket/identity تکیه کند یا Review شود.
- [ ] **MT5-01.14** — replay نامرتب تک‌به‌تک، نه فقط batch معکوس؛ تعریف window/buffer و رفتار late event.
- [ ] **MT5-01.15** — تست collision در account suffix، server مختلف، دو رویداد مشابه در یک دقیقه و cache eviction.
- [ ] **MT5-01.16** — تست unsupported locale/decimal/thousands/extra fields و malformed payload؛ UNKNOWN نباید state مالی را تغییر دهد.
- [ ] **MT5-02.4** — event provenance و parse diagnostics بدون ذخیره raw text یا full account در log.
- [ ] **MT5-03.7** — اثبات اینکه order ticket در DEAL close به position/deal lifecycle متصل می‌شود و heuristic صرفاً fallback مبهم/Review است.
- [ ] **MT5-04.7** — ثبت event ledger تغییرات SL/TP با before/after، زمان و منبع؛ حفظ Initial SL/TP برای R و Risk-at-entry.
- [ ] **MT5-05.6** — privacy regression برای raw notification، account identifier، log و backup؛ تست redaction و حذف transient payload.

### Planner / Reminders
- [ ] **PLAN-01.5** — استخراج defaultهای Legacy به‌عنوان نمونه قابل ویرایش، نه مقدار تأییدشده؛ مقدارهای خالی/نامعلوم و عدم auto-assumption تست شوند.
- [ ] **PLAN-02.5** — قالب‌های جدا برای Trading day، Pre-market، Practice/Backtest، Non-trading، Rest/Personal و Custom با checklistهای متناظر.
- [ ] **PLAN-03.6** — تست DST لندن/نیویورک، timezone دستگاه متفاوت با Tehran، تغییر timezone و عبور از نیمه‌شب.
- [ ] **PLAN-05.4** — reminder reschedule/cancel، حذف آخرین reminder، تغییر روز/ساعت، reboot، app update، Doze و exact-alarm denied/inexact fallback.
- [ ] **PLAN-05.5** — تست reminder دیررس: رفتار skip window و نمایش missed activity بدون ادعای completion.

## 8. معیار تکمیل ممیزی
- [x] استخراج ZIP و شناسایی فایل‌های مرتبط انجام شد؛ SHA/file inventory در سند زنده ثبت نمی‌شود.
- [x] MtListener.java، mt.js و docs/archive/legacy-web/tests/mt.js خط‌به‌خط بررسی شدند.
- [x] MainActivity.java، Alarms.java و AndroidManifest.xml بررسی شدند.
- [x] index.html و ساختار workflow/build بررسی شدند.
- [x] تست Legacy با Node اجرا شد؛ هر 20 assertion موجود PASS شدند.
- [ ] fixtureهای Native مستقل با داده ساختگی و پوشش گپ‌های بخش 7 ساخته شوند.
- [ ] ماتریس LEG با مسیر سورس و تست Native موجود در هر PR پیاده‌سازی sync شود.
- [x] WebView/JS/PWA به‌عنوان مرجع باقی می‌مانند و به Runtime Native بازنمی‌گردند.
