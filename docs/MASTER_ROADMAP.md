# MASTER ROADMAP
## LIFE & TRADING ASSISTANT

**نام فعلی:** Trader Journal  
**نام کامل محصول:** Life & Trading Assistant  
**مخزن:** https://github.com/kian-irani/trader-apk-project  
**پلتفرم‌ها:** Android و Web  
**معماری:** Hybrid — HTML/CSS/JavaScript + Android Java + WebView + JavaScript Bridge  
**زبان اصلی:** فارسی، RTL  
**منطقه زمانی اصلی:** Asia/Tehran؛ زمان بروکر مستقل و قابل تنظیم  
**سبک طراحی:** Professional, Minimal, Dark Trading & Productivity  
**وضعیت:** توسعه و بازطراحی مرحله‌ای  
**هدف نسخه اول:** دستیار روزانه پایدار با امکانات اصلی زندگی و ترید.

این سند مرجع جامع دامنه، معماری هدف، فازها و معیارهای پذیرش است. وضعیت تیک‌ها و اجرای روزانه در [PLAN.md](PLAN.md) نگهداری می‌شود.

---

## 1. مأموریت و تعریف محصول

محصول باید به کاربر کمک کند به‌موقع بیدار شود و بخوابد، برنامه روزانه داشته باشد، ورزش کند، آب و تغذیه را پیگیری کند، مطالعه را به عادت تبدیل کند، کارها و رویدادها را فراموش نکند، هزینه‌ها را ثبت کند، زمان را مدیریت کند، معاملات را منظم انجام دهد، قوانین ریسک را رعایت کند، ژورنال را تا حد امکان خودکار ثبت کند و عملکرد زندگی و ترید را روزانه و هفتگی ارزیابی کند.

### چرخه اصلی
**برنامه‌ریزی ← یادآوری ← اقدام ← ثبت ← ارزیابی ← اصلاح برنامه**

این چرخه برای هر حوزه برقرار است. یادآوری به‌معنای انجام کار نیست؛ فعالیت فقط با ثبت یا تأیید معتبر انجام‌شده محسوب می‌شود.

### اولویت محصول
1. مدیریت زندگی روزانه
2. مدیریت زمان و عادت‌ها
3. نظم و مدیریت معاملات
4. ژورنال خودکار و تحلیل عملکرد
5. هوشمندسازی و خودکارسازی پیشرفته

هیچ قابلیت جانبی نباید هسته اصلی را پیچیده، کند یا غیرقابل استفاده کند.

## 2. اصول غیرقابل نقض

- برنامه فعال و به‌موقع یادآوری کند، اما اعلان را معادل انجام فعالیت نداند.
- ثبت اطلاعات تا حد ممکن خودکار باشد، ولی داده ناقص یا نامطمئن برچسب بخورد.
- تمام خودکارسازی‌ها قابل تنظیم، خاموش‌کردن و اصلاح باشند.
- وضعیت‌های Planned، Started، Confirmed، Done، Skipped، Snoozed و Rescheduled از هم تفکیک شوند.
- برنامه ساده و سریع باشد؛ کاربر در چند ثانیه فعالیت بعدی، تأخیرها و وضعیت روز را بفهمد.
- Offline-first و local-first؛ داده شخصی و معاملاتی بدون رضایت ارسال نشود.
- هیچ سفارش MT5 در نسخه‌های اولیه باز، بسته یا ویرایش نشود.
- هیچ هدف سلامت، تغذیه، ریسک یا برنامه ثابت و غیرقابل تغییر به کاربر تحمیل نشود.
- قابلیت موجود بی‌دلیل حذف یا بازنویسی نشود؛ تغییرات حساس تست رگرسیون داشته باشند.

## 3. معماری و ساختار هدف

### معماری منتخب
- HTML/CSS/JavaScript برای رابط و منطق مشترک
- Android Java و WebView برای پوسته و قابلیت‌های بومی
- JavaScript Bridge محدود و اعتبارسنجی‌شده
- ذخیره‌سازی محلی با Schema versioning و migration
- سرویس‌های Notification و Alarm در Android
- Web/PWA برای قابلیت‌های مشترک

### ساختار هدف (پس از ممیزی و مهاجرت تدریجی)
```text
trader-apk-project/
├── AGENTS.md
├── README.md
├── .github/
│   ├── workflows/
│   ├── instructions/
│   └── ISSUE_TEMPLATE/
├── app/src/main/
│   ├── java/                 # bridge, notifications, alarms, storage, permissions, webview
│   └── assets/               # خروجی canonical وب برای Android
├── web/
│   ├── index.html
│   ├── css/                  # tokens, base, layout, components, pages
│   ├── js/                   # app, core, modules, services, data, integrations
│   └── assets/
├── tests/
│   ├── unit/
│   ├── integration/
│   ├── ui/
│   └── android/
└── docs/
    ├── product/
    ├── architecture/
    ├── testing/
    ├── security/
    └── releases/
```

این ساختار مقصد است، نه مجوز جابه‌جایی یک‌باره فایل‌ها. ابتدا ساختار واقعی بررسی شود؛ کد مشترک باید منبع canonical واحد داشته باشد و از دو نسخه دستی و واگرا جلوگیری شود.

### ماژول‌های محصول
1. Life Planner
2. Daily Routine
3. Habit Tracker
4. Health & Fitness
5. Nutrition & Water
6. Study Manager
7. Personal Finance
8. Calendar & Events
9. Trading Planner
10. Risk Manager
11. Trade Journal
12. MT5 Integration
13. Trading Analytics
14. Notifications
15. Reports
16. Settings
17. Backup & Restore

## 4. فازبندی جامع توسعه

هر فاز باید در [PLAN.md](PLAN.md) به تسک‌های قابل تیک‌زدن تبدیل شود. وضعیت این سند، تعریف دامنه و معیار پذیرش است؛ تیک اجرای کار فقط پس از انجام واقعی ثبت می‌شود.

### PHASE 00 — ممیزی و شناخت پروژه | P0
**هدف:** شناخت وضعیت واقعی پیش از بازطراحی.
- بررسی Repository، Branchها، Commitها و Workflowها
- بررسی HTML/CSS/JavaScript، mt.js، Java، Manifest و Gradle
- بررسی WebView، Bridge، ذخیره‌سازی، Notification و Alarm
- بررسی تست‌ها و Build APK
- تهیه Feature Inventory با وضعیت موجود/ناقص/خطادار/ناموجود/نیازمند بررسی
**خروجی:** PROJECT_AUDIT، FEATURE_INVENTORY، TECHNICAL_DEBT، ARCHITECTURE_CURRENT، BUILD_AND_TEST  
**پذیرش:** هیچ قابلیت موجودی بدون بررسی حذف یا بازنویسی نشود.

### PHASE 01 — تعریف محصول و برنامه‌ریزی | P0
- تثبیت Product Vision، کاربران هدف، User Stories و User Journey
- تعریف اولویت، Milestone، Issue، وابستگی و Acceptance Criteria
- تعریف نسخه‌ها، اصول حریم خصوصی و قواعد AI Agent
- نگهداری Backlog اجرایی در GitHub
**پذیرش:** هر قابلیت جایگاه، وضعیت و معیار پذیرش روشن داشته باشد.

### PHASE 02 — Design System و UI/UX | P1
- Dark Theme با Navy/Charcoal و Teal/Emerald
- فونت Vazirmatn، RTL و طراحی موبایل‌محور
- کارت‌های جمع‌وجور، نمودار خوانا، آیکون یکپارچه و حرکت محدود
- اجزای مشترک: Button, Card, Input, Select, Date/Time Picker, Navigation, Bottom Sheet, Modal, Chart, Table, Progress, Badge, Notification, Empty/Loading/Error
- طراحی ناوبری و داشبورد بر اساس کد و منابع موجود
**پذیرش:** صفحات از Design System مشترک استفاده کنند؛ UI و رفتار فعلی رگرسیون نداشته باشند.

### PHASE 03 — داشبورد مرکزی زندگی و ترید | P0
- ساعت/تاریخ، خواب، برنامه امروز، فعالیت بعدی و پیشرفت واقعی
- ورزش، آب، مطالعه، تغذیه و هزینه در صورت فعال بودن ماژول
- رویدادها و یادآورها
- وضعیت بازار، ریسک، معاملات و ژورنال فقط با داده معتبر
**پذیرش:** وضعیت روز در چند ثانیه قابل فهم باشد.

### PHASE 04 — سیستم زمان‌بندی و برنامه روزانه/هفتگی | P0
- CRUD فعالیت، مدت، اولویت، تکرار، یادآوری و روزهای فعال
- وضعیت انجام/انجام‌نشده/لغو/تعویق/انتقال
- نمای روزانه و هفتگی و جلوگیری از تداخل
- تشخیص عقب‌افتادگی و پیشنهاد زمان جایگزین
**پذیرش:** برنامه کاملاً قابل شخصی‌سازی و پس از Restart پایدار باشد.

### PHASE 05 — خواب و بیداری | P0
- هدف خواب و بیداری، یادآوری آماده‌سازی خواب
- ثبت زمان واقعی و کیفیت خوداظهاری
- Alarm، Snooze، تأیید بیداری و بازیابی پس از Restart
- تنظیم اولیه قابل تغییر: بیداری 07:30، خواب هدف 00:00
**پذیرش:** آلارم با محدودیت‌های Android سازگار و قابل اتکا باشد.

### PHASE 06 — عادت‌ها | P0
- دسته‌های سلامت، ورزش، مطالعه، تغذیه، آب، خواب، ترید و امور شخصی
- هدف، واحد، زمان، تکرار، مقدار و توضیحات
- Streak، درصد موفقیت، روزهای انجام‌شده/ازدست‌رفته و میانگین
**پذیرش:** تاریخچه حفظ شود؛ شکست یک روز سابقه را پاک نکند.

### PHASE 07 — ورزش و فعالیت بدنی | P0
- برنامه تمرین خانه و روز استراحت
- حرکت، گروه عضلانی، ست، تکرار، وزن، زمان استراحت
- پیاده‌روی و فعالیت هوازی
- یادآوری، ثبت واقعی و تحلیل استمرار/پیشرفت
- توسعه آینده: Health Connect و ساعت هوشمند
**یادداشت تحویل:** مدل، UI، ذخیره‌سازی و Backup/Restore نسخه‌بندی‌شده در PHASE 07.1 تا 07.4 پیاده‌سازی شده‌اند؛ یادآور تمرین و QA دستگاه در Plan باز هستند و تکمیل آن‌ها نباید از انتشار Preview نتیجه‌گیری شود.

### PHASE 08 — آب، تغذیه و سلامت روزانه | P1
- هدف آب قابل تنظیم، ثبت سریع، یادآوری و نمودار
- ثبت وعده، ساعت و توضیحات
- وزن و انرژی به‌صورت اختیاری
- توسعه آینده: کالری، درشت‌مغذی‌ها و Health Connect
**اصل:** هدف پزشکی یا تغذیه‌ای ثابت برای همه تعیین نشود.

### PHASE 09 — مطالعه و یادگیری | P0
- کتاب، مقاله، دوره، موضوع و کتابخانه شخصی
- هدف روزانه، تایمر Pomodoro/Focus/Break
- مدت، صفحه، پیشرفت، یادداشت و خلاصه
- Streak و گزارش ساعات/جلسات/پیشرفت
- توسعه آینده: AI notes، فلش‌کارت و مرور فاصله‌دار

### PHASE 10 — کارها و رویدادها | P1
- وظیفه، قرار، رویداد، تاریخ، ساعت، اولویت، دسته و مهلت
- تکرار، یادداشت و یادآوری قبل/روز موعد/پس از تأخیر
- تقویم ماهانه و هفتگی
- توسعه آینده: Android Calendar و Google Calendar با رضایت کاربر

### PHASE 11 — امور مالی شخصی | P1
- ثبت سریع هزینه: مبلغ، عنوان، دسته، تاریخ، روش پرداخت و توضیح
- درآمد و منبع
- بودجه ماهانه و سقف دسته
- گزارش روزانه/هفتگی/ماهانه و جریان مالی
- توسعه آینده: CSV، OCR رسید و اتصال بانکی معتبر با رضایت

### PHASE 12 — موتور برنامه‌ریزی هوشمند | P1
- تشخیص تداخل، زمان آزاد و عقب‌افتادگی
- اولویت ضروری/مهم/معمولی/قابل انتقال
- پیشنهاد انتقال با ظرفیت واقعی روز
- جلوگیری از فشرده‌سازی غیرمنطقی
- تأیید کاربر قبل از تغییر برنامه

### PHASE 13 — برنامه معاملاتی و زمان‌بندی بازار | P0
- ساعت تهران و بروکر، سشن فعلی و زمان باقی‌مانده
- سشن، خبر، استراحت و زمان ممنوعیت قابل تنظیم
- تنظیم اولیه قابل تغییر: XAUUSD، Intraday، سرور GMT+2، امکان US30 و EURUSD
- محاسبه با timezone واقعی و DST، نه اختلاف ثابت
**پذیرش:** تبدیل ساعت در تغییر فصل و منطقه زمانی درست باشد.

### PHASE 14 — مدیریت ریسک | P0
- ریسک هر معامله، سقف ضرر روزانه/هفتگی، هدف سود و تعداد معاملات
- ضرر متوالی، معاملات باز و ریسک مجموع
- کنترل زمان، نماد، SL، حجم، R/R و چک‌لیست
- هشدار مصرف/باقی‌مانده و تخطی با دلیل
**محدودیت:** فقط پایش، محاسبه، هشدار و ثبت؛ بدون اجرای سفارش یا بستن خودکار.

### PHASE 15 — چک‌لیست معاملاتی | P0
- پیش از ورود: زمان، سطح، ساختار، Trigger، SL/TP، حجم، ریسک، R/R و دلیل
- حین معامله: مدیریت، تغییر SL/TP و Partial
- پس از معامله: نتیجه، تصویر، دلیل خروج و ارزیابی
- قالب استراتژی، موارد ضروری و تاریخچه رعایت

### PHASE 16 — ثبت خودکار ژورنال MT5 | P0
- Notification Listener و پارسر موجود حفظ و تقویت شود.
- استخراج نماد، نوع، حجم، قیمت، SL/TP، P/L، زمان، شناسه، کمیسیون و Swap در صورت وجود
- Open، Modify، Partial/Full Close، Close By و تغییر SL/TP
- اعتبارسنجی، تطبیق، Deduplication و مدیریت ترتیب رویداد
- پوشش Hedging/Netting، چند ورود، پیام ناقص و ازدست‌رفته
- وضعیت Confirmed / Needs Review / Incomplete / Failed
- اصلاح دستی و توسعه Import History/CSV
**محدودیت:** اعلان‌ها همیشه تاریخچه کامل حساب نیستند.

### PHASE 17 — ژورنال و تحلیل رفتار | P1
- Setup، تایم‌فریم، بازار، دلیل ورود/خروج، احساس و تمرکز
- رعایت قانون، کیفیت اجرا، اشتباه و تصویر
- تحلیل FOMO، Revenge Trading، Overtrading، Early Exit، Oversizing و Rule Violation
- گزارش پایان روز و تحلیل عملکرد قانونمند در برابر غیرقانونمند
**اصل:** تشخیص احساس فقط با خوداظهاری؛ تحلیل الگویی باید درجه اطمینان داشته باشد.

### PHASE 18 — تحلیل و گزارش جامع | P1
- زندگی: برنامه، عادت، مطالعه، ورزش، خواب، آب و هزینه
- ترید: Win Rate، Net Profit، PF، Average R، Expectancy، Max DD، Average Win/Loss
- نمودار روزانه/هفتگی/ماهانه، Equity و Drawdown
- Daily/Weekly/Monthly، Trading، Habit و Finance Reports
**پذیرش:** فرمول هر شاخص مستند و با داده نمونه تست شود.

### PHASE 19 — دستیار هوشمند و اتوماسیون | P2
- خلاصه روز، فعالیت بعدی، اصلاح برنامه و گزارش شبانه
- کمک به مطالعه، سلامت، مالی و ترید با داده واقعی
- جداسازی fact از suggestion و کنترل رضایت
- عدم استفاده از AI برای محاسبات مالی قطعی یا تولید داده ساختگی

### PHASE 20 — اعلان‌ها و اتوماسیون Android | P0
- بیداری، خواب، ورزش، آب، غذا، مطالعه، رویداد، کار عقب‌افتاده، سشن، ریسک و مرور
- زمان‌بندی، تکرار، Snooze، دسته، اولویت و تنظیم صدا
- Critical/High/Normal/Low، ساعات سکوت و ادغام اعلان
- مجوز اعلان، Exact Alarm، Battery Optimization و بازیابی پس از Restart
**پذیرش:** اعلان قابل اتکا باشد اما هرگز Done خودکار ثبت نکند.

### PHASE 21 — ذخیره‌سازی، Backup و Restore | P0
- ذخیره محلی همه حوزه‌ها
- Export JSON/CSV، Import، Backup و Restore
- اعتبارسنجی فایل، نسخه Schema و Migration
- چند نسخه Backup و تأیید قبل از جایگزینی
**پذیرش:** بازیابی واقعی و Offline آزموده شود.

### PHASE 22 — امنیت و حریم خصوصی | P0
- محدودسازی JavaScript Bridge و URLهای WebView
- محافظت داده و فایل، کنترل مجوز و عدم ذخیره رمز بروکر
- بررسی Import و Logها
- توضیح داده‌های ذخیره/ارسال، امکان Export و حذف
- عدم ارسال اطلاعات بدون رضایت

### PHASE 23 — Web و PWA | P2
- نسخه Responsive، Offline، PWA و Installable
- Manifest و Service Worker
- Export/Import
- مشخص‌کردن قابلیت‌های اختصاصی Android؛ Notification Listener در Web در دسترس نیست.

### PHASE 24 — تست و کنترل کیفیت | P0
- محاسبات ریسک، حجم، P/L، R، DD و timezone
- برنامه، تکرار، اعلان، خواب، ورزش، مطالعه، آب، هزینه و رویداد
- MT5: Open/Close/Partial/Duplicate/Incomplete/SL/TP
- Android: Alarm، Notification، Restart، Permission، WebView، Bridge و Storage
- Backup، Import، Migration، Offline و UI/RTL
- دستگاه مرجع: Samsung Galaxy A53، در صورت دسترسی محیط تست

### PHASE 25 — بهینه‌سازی و UX | P1
- سرعت، RAM، باتری، نمودار و تصاویر
- Memory Leak و WebView
- انیمیشن و تعامل لمسی
- صفحات کوچک و استفاده طولانی‌مدت

### PHASE 26 — GitHub Actions و CI/CD | P0
- JavaScript Tests، Lint و Validation
- Android Debug Build بدون نیاز به Secret
- Release امضاشده فقط با Secret امن و trigger کنترل‌شده
- تست Android و artifact
- Security/Dependency checks در حد امکان
- جلوگیری از Release در صورت شکست تست/Build
- هیچ keystore یا Secret وارد Repository نشود.

### PHASE 27 — مستندات و انتشار | P1
- Product Vision، Roadmap، Architecture، Data Model و User Guide
- MT5، Backup، Privacy، README فارسی/انگلیسی و Changelog
- Version، Release Notes، APK امضاشده و تست نصب/ارتقا
- نگهداری امن کلید امضا برای نسخه‌های بعدی

### PHASE 28 — هویت محصول، تجربه وب و عملیات حرفه‌ای GitHub | P0

**دلیل اولویت:** قبل از گسترش قابلیت‌های کم‌اولویت، هویت قابل مشاهده محصول، تفکیک Android/PWA، کیفیت وب و ردیابی توسعه باید روشن و قابل اتکا شود.

- **28.1 مرجع محصول و مخازن — تکمیل ممیزی 2026-12-06:** `trader-apk-project` مرجع Android، مستندات و PWA canonical در `web/` است؛ `Trader-j-p-w-L` یک PWA مستقل/قدیمی و غیرمرجع است. Planها، معماری، شواهد تست، قرارداد نام «Life & Trading Assistant / دستیار زندگی و ترید»، زبان فارسی‌اول RTL، طراحی canonical، نسخه‌بندی Preview و مرز داده محلی مقایسه و در [قرارداد نقش مخازن](REPOSITORY_ROLES.md) ثبت شدند. ادغام/همگام‌سازی خودکار دو مخزن انجام نمی‌شود.
- **28.2 هویت بصری:** Brand Kit، نشان، بنر، تصاویر معرفی و Badgeهای واقعی؛ بررسی کنتراست، RTL/LTR، موبایل و حالت روشن/تاریک.
- **28.3 معرفی و مستندات:** README فارسی/انگلیسی هم‌ارز، معماری، امکانات موجود/آینده، نصب، دانلود، CI، مشارکت و لینک‌های عمومی تأییدشده.
- **28.4 وب/PWA:** ممیزی صفحات، ذخیره‌سازی، Service Worker، Manifest، Offline، دسترس‌پذیری و انتشار Pages؛ حفظ داده و مهاجرت امن؛ مستندسازی تفاوت داده Web و Android.
- **28.5 ارتباطات:** کانال و پشتیبانی رسمی، حمایت اختیاری و شفافیت رایگان/پولی، حریم خصوصی و داده محلی.
- **28.6 عملیات GitHub:** Description/Homepage/Topics، Labels، Issue/PR templates، Milestones/Backlog، Projects/Discussions در صورت دسترسی، CODEOWNERS و SECURITY/CONTRIBUTING.
- **28.7 CI/CD وب و انتشار:** CI مستقل وب، Deploy پس از Merge، لینک سلامت Deploy، نسخه/Changelog/Release Notes، Artifact و checksum؛ حفظ Secretهای امن.
- **28.8 QA و تحویل:** تست لینک، HTML/CSS، PWA، تصاویر، دوزبانگی، viewport موبایل/دسکتاپ و ثبت بدهی‌ها.

**معیار پذیرش:** وضعیت و قابلیت هر پلتفرم مستقل و دقیق باشد؛ معرفی محصول دوزبانه و مستندات هم‌ارز باشند؛ وب/PWA طبق محدوده واقعی Build/Validate و منتشر شود؛ هیچ Badge، لینک، قابلیت یا وضعیت CI ساختگی نباشد؛ مسیر کار از Issue تا PR و Release قابل ردیابی باشد.

**محدودیت اجرایی:** نوشتن GitHub Projects v2 و برخی Repository metadata ممکن است به مجوز/API جداگانه نیاز داشته باشد؛ تا زمان فراهم بودن ابزار و دسترسی، آن بخش باز می‌ماند و تکمیل‌شده اعلام نمی‌شود.

## 5. نقشه راه نسخه‌بندی

| نسخه | تمرکز |
|---|---|
| 0.1 | Life Planner Foundation: داشبورد، برنامه، یادآوری، بیداری و خواب |
| 0.2 | Habit & Health: عادت، ورزش، آب، تغذیه و مطالعه |
| 0.3 | Personal Management: هزینه، درآمد، رویداد و تقویم |
| 0.4 | Trading Planner: سشن، چک‌لیست و مدیریت ریسک |
| 0.5 | MT5 Journal: اعلان، تطبیق معامله، اصلاح و ژورنال |
| 0.6 | Analytics: تحلیل زندگی، رفتار و عملکرد |
| 0.7 | Smart Assistant: برنامه‌ریزی و تحلیل هوشمند |
| 0.8 | Stability & Security: QA، حریم خصوصی، Backup و Android |
| 0.9 | Release Candidate: تست نهایی و مستندات |
| 1.0 | Public Release: محصول پایدار و قابل انتشار |

نسخه‌ها خروجی‌محورند؛ تاریخ قطعی تا زمان برآورد فنی تعیین نمی‌شود.

## 6. اولویت اجرا

P0: ممیزی، معماری، داشبورد، برنامه روزانه، خواب/بیداری، اعلان، عادت، ورزش، مطالعه، مدیریت ریسک، چک‌لیست، MT5، ذخیره‌سازی، امنیت، QA و CI.  
P1: آب/تغذیه، وظایف/رویدادها، مالی، تحلیل رفتار، گزارش و بهینه‌سازی.  
P2: AI پیشرفته، PWA و همگام‌سازی چنددستگاهی.

## 7. تنظیمات اولیه قابل تغییر

- بیداری 07:30؛ خواب هدف 00:00
- ورزش خانگی
- منطقه زمانی Asia/Tehran
- نماد اصلی XAUUSD؛ Intraday
- زمان بروکر اولیه GMT+2، با امکان تغییر
- US30 و EURUSD به‌عنوان نمادهای اختیاری
- جلسات و محدودیت ریسک کاملاً قابل تنظیم
- اهداف آب، تغذیه و مطالعه قابل تنظیم
- واحد پول قابل تنظیم

## 8. ساختار اصلی صفحات

ناوبری پیشنهادی: خانه، برنامه، فعالیت‌ها، ترید، گزارش‌ها. تنظیمات، پروفایل، Backup و مدیریت ماژول‌ها در بخش فرعی.

## 9. سیستم پیشرفت

شاخص‌های روزانه: تکمیل برنامه، استمرار عادت، مطالعه، ورزش، خواب و پایبندی به پلن ترید.  
شاخص‌های هفتگی: روزهای موفق، جلسات ورزش، مطالعه، انجام برنامه و تخلف معاملاتی.

سود به‌تنهایی معیار موفقیت نیست؛ پایبندی به قوانین جداگانه سنجیده شود. استراحت برنامه‌ریزی‌شده شکست محسوب نشود و سیستم کاربر را به فعالیت ناسالم یا معامله بیشتر تشویق نکند.

## 10. معیارهای موفقیت نسخه 1.0

کاربر بتواند برنامه‌ریزی کند، یادآوری بگیرد، خواب و بیداری را ثبت کند، ورزش و سلامت و مطالعه را پیگیری کند، کارها و رویدادها و هزینه‌ها را مدیریت کند، پلن معاملاتی و ریسک را ببیند، چک‌لیست را تکمیل کند، اعلان MT5 را پردازش کند، ژورنال را اصلاح کند، گزارش روزانه/هفتگی بگیرد و از داده‌های خود Backup تهیه کند؛ قابلیت‌های محلی بدون اینترنت کار کنند.

## 11. دستورالعمل AI Development Agent

- قبل از تغییر، کد و تست موجود را بررسی کن.
- تغییرات کوچک، مرحله‌ای و قابل بازگشت باشند.
- منطق معاملاتی و ذخیره‌سازی بدون تست تغییر نکند.
- داده قبلی حفظ و Migration تعریف شود.
- برای قابلیت‌ها تست بنویس و اجرا کن.
- Build و تست را با نتیجه واقعی گزارش کن.
- قابلیت ناقص را کامل اعلام نکن.
- اطلاعات خصوصی را در لاگ یا سرویس خارجی قرار نده.
- برای هر فاز Issue و معیار پذیرش داشته باش.
- تغییرات کد در شاخه مستقل و PR انجام شوند؛ main مستقیماً دست‌کاری نشود.
- هیچ عملیات معاملاتی خودکار بدون طراحی، مجوز و تأیید روشن اجرا نشود.
- هیچ فعالیتی بدون شواهد ثبت به Done تغییر نکند.
- پس از اتمام هر فاز، README، Roadmap، Plan، Status و Feature Inventory به‌روز شوند.

## 12. تعریف نهایی

Trader Journal باید از یک ژورنال معاملاتی به دستیار شخصی زندگی و ترید تبدیل شود: صبح برای شروع روز، در طول روز برای زمان‌بندی و پیگیری فعالیت، هنگام مطالعه و ورزش برای استمرار، در امور شخصی برای کارها و هزینه‌ها، هنگام ترید برای نظم و ریسک، پس از معامله برای ثبت و در پایان روز/هفته برای ارزیابی. هدف، تبدیل قصدهای تکراری به فعالیت‌های زمان‌بندی‌شده، قابل پیگیری، قابل ثبت و قابل ارزیابی است.


## وضعیت اجرای بازطراحی Native Android — 2026-12-06

PR #42 با عنوان «feat(android): add native-first navigation and trading entry» مرحله اول معماری Android-first را ارائه می‌کند؛ این PR هنوز باز است و ادغام نشده است. محدوده آن شامل پوسته Native، پنج مقصد Bottom Navigation، صفحات خلاصه بومی Home/Planner/Checklist/Trading/Reports، کنترل‌های تکمیل Planner و Checklist با مسیر ذخیره‌سازی فعلی WebView، فرم ثبت دستی ژورنال و نرمال‌سازی ارقام فارسی/عربی است.

این تحویل به‌معنای Native شدن تمام صفحات نیست؛ CRUD تفصیلی، ویرایش معاملات/تصاویر و برخی زیرصفحه‌ها همچنان در WebView قرار دارند. هیچ فرمانی برای ارسال، ویرایش یا بستن سفارش/پوزیشن MT5 اضافه نشده است. چهار CI روی کد/تست SHA `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f` موفق‌اند: JavaScript `47627119581`، Android Debug `47627119548`، Web PWA `47627119527` و CodeQL `47627119508`. Device QA روی گوشی واقعی هنوز ثبت نشده و مانع اعلام تکمیل تجربه Native است.


## Product requirements added — 2026-12-06 (implemented in open PR #42; device QA pending)

### PHASE 00/02 — Welcome & Settings
- Add a first-run, resumable Welcome/Setup flow with editable profile, Asia/Tehran timezone default, sleep/wake goals, active symbols, broker server offset and notification preferences.
- Add a dedicated Settings destination and a permission/integration center with truthful Android permission states, rationale, system-settings deep links, refresh and disable/revoke guidance.
- Do not request sensitive permissions during the welcome screen; request only after a user-initiated integration action.

### PHASE 05 — Sleep data sources
- Keep manual sleep logging as a fallback, but add optional Health Connect read integration for sleep sessions/stages.
- Read only the minimum sleep permission after explicit consent; retain source/provenance, timezone and stable source identifiers; deduplicate imports and handle overlap/revocation/provider-unavailable states.
- Do not infer sleep quality or personal notes from imported sessions. Quality remains self-reported.

### PHASE 16 — MT5 journal discoverability
- Move the primary Auto Journal and Notification Listener access controls into Settings > Integrations > MetaTrader 5; expose separate system permission and in-app ingestion states.
- Retain the existing notification parser and local-only queue; no non-MT5 notification content may be stored.

Tracking: Issues [#44](https://github.com/kian-irani/trader-apk-project/issues/44), [#45](https://github.com/kian-irani/trader-apk-project/issues/45), [#46](https://github.com/kian-irani/trader-apk-project/issues/46). Implementation is present in PR #42; automated CI evidence and physical-device QA are tracked separately in `docs/PLAN.md`.


## Health Connect delivery — 2026-12-06

Issue #46 implementation is now present in the Native UX branch. The app uses Health Connect Jetpack 1.1.0 and requests only `READ_SLEEP`. The new Kotlin bridge checks provider/permission state and reads sleep sessions for the last 30 days after the user explicitly taps Import. Source package/ID, timestamps and original UTC offsets are retained in the local sleep record; duplicate/overlapping imports are skipped and manual entries are never overwritten. There is no background auto-sync. Manual entry remains supported.

Build configuration now uses compileSdk 36 while targetSdk remains 34 and minSdk 26. CI on `0910a07d...`: JavaScript `47631666994`, Android Debug `47631667060`, Web PWA `47631666985`, CodeQL `47631666980` — all PASS. Device validation with Health Connect and a synced health-source record remains open.


## Health Connect sync behavior clarification

The integration offers two user-controlled modes: manual import on demand, and optional foreground auto-sync when the app is opened/resumed. Foreground auto-sync is opt-in, requires READ_SLEEP already granted, and runs at most once per local day. No background service or scheduled health polling is enabled. The latest sleep-navigation fix is newer than the last green CI head and must be validated separately.


## Native Settings delivery — 2026-12-06

The Android Settings destination is now a true Native `NativeSettingsDashboard`; section 10 hides the WebView while the native screen is visible. It includes app notification status, MT5 listener access and Auto Journal switch, Health Connect READ_SLEEP status and foreground auto-sync, manual sleep import, and shortcuts to onboarding/trading/sleep settings. Web/PWA keeps its HTML fallback. Native preferences persist in SharedPreferences and are synchronized with WebView storage.

The first-run wizard visibility bug was fixed: it now overlays the Native Home correctly and restores the Native Home shell on finish/skip. CI on `a74a2e689cc5454c83b0c389984139202897d3aa`: JS `47634124197`, Android `47634124189`, PWA `47634124208`, CodeQL `47634124188` — all PASS. Test artifact `15980692770` expires 2026-12-20. Physical-device QA remains open.


## Sleep entry UX correction — 2026-12-06

The Native Settings shortcut to sleep previously attempted to scroll the WebView after a navigation helper had hidden it. PR #42 corrects the route by explicitly revealing editable Home details before scrolling to the sleep form. Manual logging controls (date, bedtime, wake time, reminder, quality and notes) remain WebView-backed; the navigation regression is covered by new static assertions. Exact-head CI and owner device QA are still required.


## Source audit priorities — 2026-12-06

The full code/UI/UX review is recorded in `docs/REPOSITORY_AUDIT_2026-12-06.md`. Execution order is risk-based:
1. P0 Issue #48 — make MT5 Auto Journal explicit opt-in and preserve queued records on disable.
2. P1 Issue #49 — event dedupe, package allowlist, persistence failure and ambiguous hedged/partial matching.
3. P1 Issue #50 — Health Connect pagination, timezone/DST and session validation.
4. P1 Issue #51 — Native trade SL/TP geometry and optional-field contract.
5. P1 Issue #52 — shared Android/Web design tokens, accessibility and physical-device visual QA.
6. P2 Issue #53 — PWA cache versioning, navigation-only offline fallback and update lifecycle.

Audit baseline HEAD `b95b02673eff04d8c214f5df215eb264f131b400` passed JS, Web PWA, Android Debug/JUnit/APK and CodeQL workflows. Device QA remains a separate release gate.


## P0 #48 and P1 #49 delivery update — 2026-12-06

P0 #48 implementation is present in PR #42 and passed exact-head JS, Web PWA, Android Debug/JUnit/APK and CodeQL workflows on `14107bab29fc2c34595edf3ba6eb819738f49f8b`. The remaining P0 gate is owner physical-device QA on Samsung Galaxy A53 and PR review/merge; no release is claimed.

P1 #49 has started. Exact package allowlisting is implemented through `MtNotificationPackagePolicy`, accepting only the official MetaQuotes MT4/MT5 package IDs, with unit tests. Remaining acceptance criteria are persistent event dedupe, reconnect replay safety, visible storage/queue failures and deterministic handling of ambiguous close/modify matching. See the executable checklist and handoff in `docs/PLAN.md`.


## Cross-cutting engineering policy — resilient long-task execution

All development phases use the Resilient Task Execution Protocol (RTEP), documented in `AGENTS.md` and `.github/skills/github-project-phase-delivery/SKILL.md`. Large tasks are decomposed into independently verifiable units without reducing scope. Each completed unit is checkpointed in `docs/PLAN.md` and committed; chat messages remain concise while detailed evidence stays in GitHub/CI. A disconnected chat is recovered from the latest committed handoff, not assumed to be running in the background. Checkpointing must not become a reason to stop: continue to the next planned unit unless blocked or explicitly asked to stop. This protocol improves recoverability and reduces oversized chat rendering, but cannot guarantee prevention of ChatGPT client/server crashes.


## P1 #49 — MT5 notification ingestion hardening

Implementation includes exact package allowlisting, stable deal/order fingerprints, reconnect replay prevention, atomic queue/ledger persistence, non-destructive queue backpressure, visible persistence failure feedback, and conservative unique-candidate close/modify reconciliation. Required JavaScript, Android JUnit/Debug APK, Web PWA and CodeQL workflows passed on SHA e68c491ff24063f2325c5dd42f60d4b326d02edf. The follow-up unit test for commit result mapping also passed. All four required workflows passed on final SHA f968456b947b3c39871be8ba6834d8c301ef52a1.


## HC-50 — Health Connect pagination and timezone-safe import

Implementation and required CI are complete on SHA `3ca0497f5da5862da8b6ace14e9776340b1e34bf`: JavaScript #47650218363, Android/JUnit #47650218287, Web PWA #47650218280 and CodeQL #47650218306 all passed. Remaining gate is physical Galaxy A53 QA and PR #42 merge; no Preview/Production release before P0 #48 is closed.
