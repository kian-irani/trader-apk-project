# ثبت اعلان‌های MetaTrader در اپلیکیشن Native

## وضعیت فعلی

قابلیت دریافت اعلان MT5 در Android Native پیاده‌سازی شده و فقط‌خواندنی است. کلاس اصلی سرویس `Mt5NotificationListenerService` است. در Manifest سرویس با مجوز سیستمی `BIND_NOTIFICATION_LISTENER_SERVICE` تعریف شده است؛ این تعریف به معنی دسترسی خودکار نیست.

**برای Capture هر دو شرط لازم‌اند:**
1. کاربر دسترسی Notification Access را در تنظیمات Android اعطا کرده باشد.
2. کاربر گزینه رضایت MT5/Auto Journal را داخل خود برنامه فعال کرده باشد.

در نبود هرکدام، Capture باید متوقف بماند. کاربر می‌تواند هر Gate را مستقل لغو کند. تست چرخه واقعی اعطا/لغو و Restart روی گوشی هنوز باز است.

## جریان فنی

1. Android اعلان را به Native NotificationListenerService می‌رساند.
2. فیلتر بسته در مرز callback فقط منبع MetaTrader مجاز را می‌پذیرد.
3. Capture coordinator وضعیت Android access و in-app consent را بررسی می‌کند؛ متن اعلان فقط پس از عبور از هر دو Gate خوانده می‌شود.
4. متن خام به‌صورت transient به parser محافظه‌کارانه داده می‌شود.
5. فقط فیلدهای ساختاریافته معتبر و digest یک‌طرفه deduplication به Room می‌روند؛ متن خام اعلان در Room ذخیره نمی‌شود.
6. رویداد جدید در صف بررسی قرار می‌گیرد. کاربر می‌تواند آن را اصلاح، تأیید، حذف یا به‌صورت صریح به معامله ژورنال متصل کند. واردسازی معامله باز فقط برای DEAL مجاز است. هنگام این واردسازی، شناسه عددی حساب MT5 در فیلد جداگانه `mt5AccountTicket` روی رکورد ژورنال ذخیره می‌شود؛ متن خام اعلان ذخیره نمی‌شود.
7. در UI، دکمه‌های «ثبت معامله باز» و «ثبت خروج» فقط برای رویدادهای DEAL نمایش داده می‌شوند. اعلان ORDER فقط گزینه‌های اصلاح، بررسی و حذف را دارد و هیچ گزینه واردسازی ژورنال برای آن نمایش داده نمی‌شود .
8. ثبت Close در ژورنال از رویداد DEAL، نماد و حجم کامل استفاده می‌کند و برای معامله‌ای که MT5 account binding دارد، شناسه حساب اعلان باید دقیقاً با شناسه حساب رکورد برابر باشد.
9. پاک‌سازی تاریخچه فقط رویدادهای بررسی‌شده را با تأیید کاربر حذف می‌کند؛ pendingها باقی می‌مانند.

## محدوده Parser

Parser فقط قالب شناخته‌شده و محدود اعلان MetaTrader را استخراج می‌کند: account/ticket، نوع order/deal، side، volume، symbol، price و فیلدهای اختیاری SL/TP/profit/currency. مقدار ناموجود حدس زده نمی‌شود. فیلد تکراری، malformed، ناسازگار یا خارج از قواعد اعتبارسنجی باید رد شود و هرگز به معامله قطعی تبدیل نشود.

قالب اعلان می‌تواند بر اساس نسخه برنامه، بروکر، زبان و تنظیمات کاربر تغییر کند. پشتیبانی از تمام قالب‌ها ادعا نمی‌شود؛ نمونه‌های واقعی فقط با حذف اطلاعات شناسایی‌کننده و در تست کنترل‌شده قابل افزودن‌اند.

## منطق امن تطبیق و ثبت در ژورنال

- اپلیکیشن هیچ دستور معاملاتی به بروکر ارسال نمی‌کند؛ هیچ پوزیشن واقعی را باز، بسته یا ویرایش نمی‌کند.
- رویداد `ORDER` اجرای قطعی معامله نیست؛ نه می‌تواند Close ژورنال اعمال کند و نه می‌تواند با مسیر واردسازی معامله باز، رکورد معامله ایجاد کند. در UI نیز دکمه‌های ثبت معامله باز و ثبت خروج برای آن نمایش داده نمی‌شوند؛ فقط رویداد `DEAL` به گزینه‌های واردسازی ژورنال دسترسی دارد.
- بستن رکورد ژورنال فقط با انتخاب صریح کاربر، رویداد `DEAL`، نماد منطبق، زمان معتبر و حجم برابر با حجم باز انجام می‌شود.
- برای رکوردی که از MT5 وارد شده و `mt5AccountTicket` دارد، حساب اعلان Close باید دقیقاً برابر با حساب ذخیره‌شده روی معامله باشد؛ Repository این قاعده را مستقل از فیلتر UI اجرا می‌کند و mismatch را رد می‌کند.
- رابط انتخاب Close گزینه‌های مربوط به حساب MT5 ناسازگار را نشان نمی‌دهد؛ شناسه حساب را فقط با چهار رقم پایانی نمایش می‌دهد. شناسه کامل در داده محلی ساختاریافته نگهداری می‌شود.
- رکوردهای دستی/قدیمی که `mt5AccountTicket = null` دارند برای سازگاری حفظ می‌شوند؛ آن‌ها به‌صورت خودکار به حسابی نسبت داده نمی‌شوند و فقط پس از انتخاب صریح کاربر، با برچسب «حساب پیوند نشده» قابل انتخاب‌اند.
- رویداد `DEAL` با حجم کمتر/بیشتر از حجم باز تا زمان پشتیبانی کامل از Partial Close در صف Pending باقی می‌ماند؛ کل معامله به‌اشتباه بسته نمی‌شود.
- اگر ارز سود اعلان با ارز رکورد ناسازگار باشد، P/L ناسازگار وارد نمی‌شود و هشدار در یادداشت ژورنال ثبت می‌شود.
- تست‌های Room/Robolectric محدودیت نوع/حجم Close را برای ORDER و Partial Close پوشش می‌دهند؛ ORDER از مسیر open import رد می‌شود؛ فیلد حساب، migration تاریخی 6→7، رد Close بین حساب‌ها، مسیر same-account و حفظ آن در backup آزموده شده‌اند؛ تست Compose مثبت DEAL/منفی ORDER ثابت می‌کند که UI برای ORDER گزینه واردسازی ژورنال ندارد.
- Full App Backup/Restore فیلد `mt5AccountTicket` و referenceهای nullable پروفایل معامله را صادر و بازیابی می‌کند؛ بکاپ‌های قدیمی که این فیلدها را ندارند با مقدار null باقی می‌مانند. Room schema فعلی v15 و backup codec نسخهٔ 12 است.
- تطبیق خودکار در Native پیاده‌سازی شده اما fail-closed است: فقط رویداد DEAL با account معتبر و ticket منبع‌دار که به دقیقاً یک هویت ذخیره‌شده برسد می‌تواند به مرحلهٔ بعد برود؛ ambiguity یا نبود ticket هیچ‌وقت با symbol/side/volume حدس زده نمی‌شود. قبل از ثبت خودکار، Listener هر دو رضایت را دوباره بررسی می‌کند. فقط close با حجم کامل و قیمت/زمان معتبر اعمال می‌شود؛ audit قبل/بعد و Undo محافظت‌شده ثبت می‌شوند. ORDER، POSITION_MODIFIED، partial close، currency متعارض و رویدادهای ناقص/مبهم در Review می‌مانند.

## وضعیت پیاده‌سازی فعلی و محدودهٔ باقی‌مانده

- Parser Native رویدادهای `ORDER`، `DEAL` و `POSITION_MODIFIED` را به مدل typed تبدیل می‌کند؛ operationهای Added/Modified/Canceled/Cancelled/Expired، نوع‌های Market/Limit/Stop/Stop Limit و decimalهای محلیِ پشتیبانی‌شده را parse می‌کند. قیمت entry، trigger و deal از هم جدا هستند؛ معنای ناکافی به `null` تبدیل می‌شود، نه قیمت ساختگی.
- هویت order/deal/position به‌صورت ticketهای مستقل String نگهداری می‌شود تا صفرهای ابتدایی حذف نشوند. `based on order #ticket` به‌صورت `relatedOrderTicket` ثبت می‌شود.
- `POSITION_MODIFIED` شامل old/new SL و TP است؛ حالت نامشخص، Set(value) و Remove(0 صریح) از هم جدا و در Room/backup برای Review ذخیره می‌شوند. این رویداد به‌طور خودکار SL/TP ژورنال را تغییر نمی‌دهد.
- Matcher برای نتیجهٔ Exact به account عددی معتبر و ticket منبع‌دار نیاز دارد. Server فقط وقتی هر دو طرف آن را دارند مقایسه می‌شود. برخورد چندمعامله‌ای Ambiguous است؛ symbol/side/volume فقط hint هستند و مجوز auto-apply نیستند.
- Listener پس از ثبت event و بازبینی مجدد دو consent، مسیر transactional auto-apply را فراخوانی می‌کند. فقط DEAL خروج کامل با تطبیق یکتای account + source-backed ticket و دادهٔ قیمت/زمان/ارز معتبر مجاز است. before/after audit و Undo محافظت‌شده ذخیره می‌شوند.
- Partial-close accounting، خودکارسازی تغییرات Position Modified در ژورنال، و تطبیق کامل همهٔ سناریوهای out-of-order/replay همچنان بازند؛ این رویدادها باید fail-closed و قابل Review بمانند.

### قرارداد تست

- added/modified/canceled/expired برای Market و هر نوع Pending.
- BUY و SELL برای LIMIT، STOP و STOP_LIMIT.
- SL/TP اختیاری، مقدار صفر برای حذف، تغییر فقط SL، فقط TP و هر دو.
- چند تغییر متوالی، اعلان تکراری، ترتیب معکوس، ورود/خروج خارج از ترتیب و چند پوزیشن مشابه.
- account/server/ticket mismatch، چند کاندیدا و نبود ticket.
- حفظ initial stop، current stop، تاریخچه و R؛ هیچ مقدار مالی یا قیمت ناموجود حدس زده نشود.
- خروج جزئی فقط پس از مدل‌سازی حجم باقی‌مانده، تاریخچه و restore سازگار فعال شود.
- متن خام اعلان، شماره حساب واقعی و شناسه‌های قابل‌شناسایی در تست‌ها یا Logها ذخیره نشوند.

پیاده‌سازی باید در Kotlin Native انجام شود؛ فایل mt.js فقط مرجع رفتاری برای انتقال سناریوهاست و نباید به APK یا WebView برگردد.

## ایمنی و حریم خصوصی

- هیچ رمز بروکر یا اطلاعات ورود حساب درخواست نمی‌شود.
- هیچ متن خام اعلان در Log، Crash report یا Artifact تست قرار نمی‌گیرد.
- فقط فیلدهای لازم برای ژورنال و digest dedupe ذخیره می‌شوند.
- صف Room محدود و قابل بازبینی/حذف است.
- داده‌ها محلی می‌مانند؛ هیچ ارسال شبکه‌ای در مسیر اعلان وجود ندارد.

## QA باز

- اعطای Android Notification Access و رضایت داخل برنامه به‌صورت مستقل.
- لغو هرکدام در حالی که دیگری روشن است.
- Force-stop، restart و اتصال مجدد Listener.
- اعلان تکراری، گروهی، malformed و اعلان اپلیکیشن غیر MetaTrader.
- قالب‌های واقعی MT5 و محدودیت‌های نسخه/بروکر.
- اصلاح/حذف/واردسازی تأییدشده و نگهداری صف pending.
- آزمون Close برای حساب یکسان و متفاوت؛ اطمینان از اینکه mismatch رکورد و رویداد Pending را بدون تغییر نگه می‌دارد.
- آزمون سازگاری رکورد دستی/قدیمی بدون account binding و تأیید صریح کاربر.
- آزمون backup/restore رکورد MT5-linked و decode بکاپ قدیمی بدون فیلد حساب.
- آزمون Compose: گزینه‌های ثبت معامله باز/خروج برای DEAL قابل مشاهده و برای ORDER غایب باشند؛ گزینه‌های اصلاح/بررسی/حذف برای ORDER فعال باقی بمانند.
- بررسی Logها برای عدم افشای متن خام.

این قابلیت فقط پس از عبور از تست‌های فیزیکی و پذیرش امنیتی برای انتشار کامل تلقی می‌شود.


## تطبیق مستقیم با بسته Legacy بررسی‌شده در 2026-12-10

فایل `my-project.zip` مستقیماً استخراج شد. `MtListener.java` اعلان‌های packageهایی را که نامشان شامل metaquotes/metatrader است می‌گرفت، Group Summary را رد می‌کرد، متن را از BIG_TEXT سپس TEXT می‌خواند و پیام‌هایی را می‌پذیرفت که با `'account':` شروع می‌شدند. صف SharedPreferences تا 500 پیام را با متن خام نگه می‌داشت؛ duplicate متن یکسان در فاصله کمتر از 60 ثانیه حذف می‌شد. WebView کل صف را هر 5 ثانیه می‌خواند و صف را acknowledge نمی‌کرد.

`mt.js` grammarهای زیر را parse می‌کرد:
- Order: added/modified/canceled/cancelled/expired؛ Buy/Sell؛ Market یا Limit/Stop/Stop Limit؛ volume/symbol/price/SL/TP.
- Deal: deal ticket، side، volume، symbol، price، profit/currency و based-on-order ticket اختیاری.
- Position Modified: before/after برای SL و TP در قالب old → new.

تست Legacy شامل 8 رشته اعلان بود و batch، one-by-one، reversed delivery، redelivery، pending order، exit-before-entry، late SL، widened SL، partial close و profit هزارگان‌دار را بررسی می‌کرد. پوشش صریح تمام Order Typeها و Operationها هنوز ناقص بود.

### اختلاف دقیق با Native فعلی

Native دیگر در مرحلهٔ parser عمومی ORDER/DEAL متوقف نیست: operation/type، قیمت‌های معنایی، ticketهای مستقل، related-order ticket و Position Modified old/new را به‌صورت ساختاریافته نگهداری می‌کند. همچنین مسیر exact account + source ticket و auto-apply محدود به full-volume DEAL با audit/Undo وجود دارد. تفاوت‌های باز با بستهٔ Legacy، تطبیق/حسابداری partial close، اجرای امن sequenceهای پیچیده و out-of-order، و تصمیم‌گیری دربارهٔ ثبت تغییرات SL/TP در ژورنال است؛ این موارد تا داشتن مدل و تست سازگار در Review باقی می‌مانند.

**شواهد تصویری:** ZIP سه تصویر UI دارد؛ مالک دو Screenshot مستقل Notification Shade نیز ارسال کرده است. این تصاویر هشت اعلان را نشان می‌دهند: Market Buy/Sell، Dealهای دارای based-on-order، دو Position Modified (یکی تغییر SL و دیگری تغییر TP) و Added/Canceled Sell Limit. این‌ها نیازهای grammar را تأیید می‌کنند؛ login، ticket، قیمت و مقدار مالی تصویرها در سند یا fixture کپی نمی‌شوند.

مرجع ریزتسک‌ها: [PLAN.md بخش 4A](PLAN.md)؛ مرجع کامل grammar و ایرادهای state machine: [LEGACY-WEBVIEW-ANALYSIS.md](LEGACY-WEBVIEW-ANALYSIS.md).
