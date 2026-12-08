> **Current execution snapshot — 2026-12-08:** Main is `8ff40ad2bc72ebb3d16f503eeec041b4838779fa`. PR #170 merged as `92f5cfd4be40f09019442564d88cebdae3b54ba6` (bilingual searchable Native Settings), PR #171 merged as `7c23885aa6ed8e1f718435d3470cdef1f287054c` (Planner/Today RTL and large-font reachability regression), and PR #165 merged as `8ff40ad2bc72ebb3d16f503eeec041b4838779fa` (account/currency normalization). Exact-head CI, CodeQL, Dependency Review, documentation and artwork checks passed for all three PRs. Post-merge main CI `48028864973` and CodeQL `48028864997` are still in progress. PR #169 UX-01 remains open at `ee0b4e60d64514e7e0e17fac6126118c4405ab85`; dedicated Roborazzi baseline run `48027875566` passed render, PNG commit, post-commit verify and artifact upload; exact-head CI `48028904846` and CodeQL `48028904852` are still running. NATIVE-10 lifecycle/device QA, NATIVE-11 physical-device recovery, remaining UX-00…UX-07 acceptance, NATIVE-13 TalkBack/performance and NATIVE-14/15 device/release gates remain open. No full-product Native release or device QA is claimed. See [STATUS.md](STATUS.md) and [PLAN.md](PLAN.md) for current evidence.
> **Historical snapshot — superseded:** The older `4327f8c...` status below predates the current Native and UX integrations. Use the current snapshot above and [STATUS.md](STATUS.md) for live status.

> **Current execution snapshot — 2026-12-08:** Main is `4327f8c255c1a095c6084196ee219e9ec27598f9`. PR #160 security/runtime guardrails and large-font Settings regression are merged; exact-head and post-merge CI passed. PR #156 Native-only Android runtime retirement and PR #154 large backup round-trip coverage are integrated. PR #157 reviewed-history cleanup is under CI after replacing a failing Dialog semantics assertion with an inline confirmation card. NATIVE-10 lifecycle/device QA, NATIVE-11 physical-device recovery, NATIVE-12 account/currency normalization, NATIVE-13 broad accessibility/performance, NATIVE-14 device smoke/parity and NATIVE-15 release gates remain open. No full-product Native release or device QA is claimed. See [STATUS.md](STATUS.md) and [PLAN.md](PLAN.md) for current evidence.

**نام فعلی:** Trader Journal  
**نام کامل محصول:** Life & Trading Assistant  
**مخزن:** https://github.com/kian-irani/trader-apk-project  
**پلتفرم هدف:** Native Android  
**معماری هدف:** Native Android — Kotlin-first، رابط بومی و Offline-first  
**زبان اصلی:** فارسی، RTL  
**منطقه زمانی اصلی:** Asia/Tehran؛ زمان بروکر مستقل و قابل تنظیم  
**سبک طراحی:** Professional, Minimal, Dark Trading & Productivity  
**وضعیت:** توسعه و بازطراحی مرحله‌ای  
**هدف نسخه اول:** دستیار روزانه پایدار با امکانات اصلی زندگی و ترید.

این سند مرجع جامع دامنه، معماری هدف، فازها و معیارهای پذیرش است. وضعیت تیک‌ها و اجرای روزانه در [PLAN.md](PLAN.md) نگهداری می‌شود.

---

## 0. Engineering execution and failure prevention

All milestones follow the root-cause-first engineering protocol in [AGENTS.md](../AGENTS.md), [Agent Operations](AGENT_OPERATIONS.md), the [delivery Skill](../.github/skills/github-project-phase-delivery/SKILL.md) and [Build/Test guide](BUILD_AND_TEST.md). A failed check is investigated from its exact SHA, run, job, step and first causal log entry; cascading failures are not misreported as independent defects. Fixes require regression protection, generated Room schemas are never hand-edited, and no test is weakened to obtain a green build. Parallel phases require disjoint file ownership and are integrated by one owner onto latest verified main; conflicting writes and merges are serialized. Only exact-head required checks establish merge readiness.

## 1. مأموریت و تعریف محصول

## تصمیم قطعی محصول — 2026-12-06

**هدف پروژه ساخت یک نرم‌افزار جامع Native Android است؛ نه وب‌اپ و نه Hybrid/WebView.** تمام قابلیت‌های اصلی باید با رابط و معماری بومی Android پیاده‌سازی شوند. WebView، HTML/JavaScript و PWA از مسیر اصلی توسعه خارج‌اند و قابلیت جدیدی روی آن‌ها ساخته نمی‌شود.

**وضعیت کاربران و داده:** در حال حاضر کاربر فعال یا داده عملیاتی وجود ندارد. بنابراین پروژه می‌تواند با رویکرد Greenfield به معماری Native منتقل شود؛ حفظ سازگاری با LocalStorage/SharedPreferences و مهاجرت داده‌های آزمایشی WebView شرط پذیرش نیست. منطق تجاری قبلی فقط پس از ممیزی و تست می‌تواند بازاستفاده شود؛ UI وب مبنای انتقال نیست. دیتابیس Native از ابتدا طراحی می‌شود، اما schema versioning و Backup/Restore معتبر از اولین نسخه الزامی است.

**پشته مصوب:** Kotlin-first، Jetpack Compose، Navigation بومی، Room، DataStore و لایه‌های Presentation/Domain/Data؛ نسخه‌های Toolchain و مرزهای معماری در ADR-0001 (NATIVE-01) ثبت و تأیید شده‌اند.

**اصول:** Local-first/Offline-first؛ فارسی/RTL درجه‌یک؛ مجوزها با توضیح و در زمان نیاز؛ بدون Backend/Cloud Sync/حساب آنلاین در MVP؛ اتصال MT5 فقط‌خواندنی و بدون ارسال یا تغییر سفارش.

**PRهای Hybrid:** ممیزی NATIVE-01 تکمیل شده است. PR #42 و #23 همچنان مقصد معماری نیستند و ادغام مستقیم نمی‌شوند؛ فقط اجزای مستقل مطابق ADR-0001 به‌صورت انتخابی منتقل خواهند شد.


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

**تصمیم مصوب:** [ADR-0001 — Native Android](adr/ADR-0001-native-android-architecture.md).

### معماری منتخب
- Kotlin-first و Jetpack Compose برای رابط Native.
- Navigation بومی و UI State قابل‌آزمایش؛ بدون WebView و JavaScript Bridge در Runtime نهایی.
- Room برای داده ساختاریافته، DataStore برای تنظیمات سبک و Repository برای دسترسی داده.
- لایه‌های Presentation، Domain، Data و Platform درون یک ماژول `:app`؛ multi-module فقط در صورت نیاز اثبات‌شده.
- Android APIs برای اعلان، آلارم، Boot، فایل و مجوزها؛ MT5 فقط‌خواندنی.
- Local-first/Offline-first؛ Backend و Cloud Sync جزو MVP نیستند.
- Web/PWA خارج از مسیر محصول و Deferred است.

### Toolchain هدف
- JDK 17، Gradle 8.14.8 و Android Gradle Plugin 8.13.2.
- Kotlin Gradle Plugin و Compose Compiler Plugin نسخه 2.3.0؛ Compose 1.11.4 stable line با BOM متناظر.
- compileSdk 36، targetSdk 36 و minSdk 26.
- Gradle Wrapper نسخه 8.14.8 با SHA-256 رسمی در NATIVE-02 به main اضافه شد؛ Build و JUnit از مسیر ./gradlew اجرا می‌شوند.
- نسخه Compose BOM و کتابخانه‌های دیگر در تسک پیاده‌سازی و با SDK هدف اعتبارسنجی می‌شوند.

### وضعیت موجود در برابر مقصد
وضعیت فوق snapshot اولیه معماری بود و اکنون superseded است. PR #156 مسیر Android WebView و پل JavaScript را حذف کرده؛ NativeMainActivity تنها launcher است. Web/PWA source برای تست/مسیر مستقل در مخزن باقی می‌ماند و در APK بسته‌بندی نمی‌شود. PR #42 و #23 بسته و ادغام‌نشده‌اند.

### ساختار منطقی پیشنهادی در ماژول app
- core: design، time، validation
- domain: model، repository contracts، usecase
- data: Room، DAO، repositories، backup
- feature: onboarding، settings، dashboard، planner، sleep، habits، workouts، trading، journal، reports
- platform: notifications، alarms، MT5، permissions، health

این ساختار راهنمای مسئولیت است؛ package و کلاس فقط هنگام نیاز واقعی ساخته می‌شوند. جزئیات و تصمیم‌های Reuse/Rewrite/Defer در ADR-0001 ثبت شده‌اند.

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
**وضعیت Native:** برنامه تمرین، جلسه/ست، تاریخچه، ویرایش و حذف امن در Native Compose پیاده‌سازی شده‌اند؛ داده در Room v2 و Wellness Backup codec نسخه‌دار ذخیره می‌شود. یادآور اختصاصی تمرین و QA دستگاه واقعی همچنان باز هستند. انتشار Preview قدیمی PHASE 07.1–07.4 مربوط به Hybrid است و نباید به‌عنوان Native release معرفی شود.

### PHASE 08 — آب، تغذیه و سلامت روزانه | Native logging delivered; reminders remain open
- ثبت مقدار آب و مجموع روزانه؛ ویرایش و حذف سوابق
- ثبت وعده، زمان و توضیحات؛ ویرایش/حذف؛ انرژی و درشت‌مغذی‌ها اختیاری
- ذخیره محلی در Room v2 و پوشش Wellness Backup codec
- یادآوری آب، نمودارهای بازه‌ای پیشرفته و Health Connect برای داده‌های بیشتر در backlog هستند
**اصل:** هیچ هدف پزشکی یا تغذیه‌ای ثابت یا مقدار تخمینی تحمیل نمی‌شود.

### PHASE 09 — مطالعه و یادگیری | Focus session foundation delivered
- ثبت موضوع/هدف و شروع/پایان جلسه تمرکز؛ ثبت مدت، وقفه و تاریخچه محلی
- ذخیره FocusSession در Room v2 و Wellness Backup codec
- کتابخانه کتاب/مقاله/دوره، هدف روزانه/صفحات، Pomodoro کامل، Streak و گزارش مطالعه در backlog باقی هستند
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

### PHASE 23 — Web و PWA | Deferred / P3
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

### PHASE 28 — هویت محصول و عملیات GitHub | Web/PWA Deferred

**دلیل اولویت:** قبل از گسترش قابلیت‌های کم‌اولویت، هویت قابل مشاهده محصول، تفکیک Android/PWA، کیفیت وب و ردیابی توسعه باید روشن و قابل اتکا شود.

- **28.1 مرجع محصول و مخازن:** تعیین نقش مخزن Android و مخزن PWA مستقل؛ تطبیق Plan و قابلیت‌ها؛ قرارداد نام، نسخه، زبان و طراحی.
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

NATIVE-01 (ADR-0001) و NATIVE-02 (Native Compose foundation) روی main تکمیل شده‌اند. main با SHA `5f3acf386899b70026a7c97382febf2996d2d2aa` شامل Gradle Wrapper 8.14.8، Kotlin/Compose 2.3.0، Compose BOM 2026.06.01، SDK 36، NativeMainActivity، RTL Theme و Navigation shell است. Android Debug/JUnit run `47667015833`، JavaScript Tests run `47667015818` و CodeQL run `47667015815` روی همین SHA موفق‌اند.

این پاراگراف snapshot تاریخی بلافاصله پس از NATIVE-02 است و وضعیت فعلی را توصیف نمی‌کند. وضعیت جاری در بخش PHASE 29 execution و handoffهای انتهایی همین سند نگهداری می‌شود. در وضعیت فعلی، NATIVE-02 تا NATIVE-06 ادغام شده‌اند و NATIVE-07 پیاده‌سازی و exact-head CI آن تکمیل شده است؛ Trading/Reports و مراحل بعدی همچنان باز هستند.

PR #42 و #23 بسته و ادغام‌نشده‌اند. ادغام مستقیم آن‌ها مجاز نیست؛ منطق مستقل فقط پس از ممیزی و تست در تسک Native مربوط منتقل می‌شود. PR #55 با Squash Merge در main ادغام شد.

## Cross-cutting engineering policy — resilient long-task execution

All development phases use the Resilient Task Execution Protocol (RTEP), documented in `AGENTS.md` and `.github/skills/github-project-phase-delivery/SKILL.md`. Large tasks are decomposed into independently verifiable units without reducing scope. Each completed unit is checkpointed in `docs/PLAN.md` and committed; chat messages remain concise while detailed evidence stays in GitHub/CI. A disconnected chat is recovered from the latest committed handoff, not assumed to be running in the background. Checkpointing must not become a reason to stop: continue to the next planned unit unless blocked or explicitly asked to stop. This protocol improves recoverability and reduces oversized chat rendering, but cannot guarantee prevention of ChatGPT client/server crashes.


## PHASE 29 — Comprehensive Native Android Application | P0 — Active

این پاراگراف تعریف اولیه PHASE 29 است. وضعیت اجرایی جاری: NATIVE-01 تا NATIVE-06 در main ادغام شده‌اند؛ NATIVE-07 پیاده‌سازی شده و exact-head CI موفق دارد؛ NATIVE-08 بعدی است. Trading/MT5/Analytics، QA، حذف WebView و Release Candidate هنوز کامل نیستند.

کاربر فعال و داده عملیاتی وجود ندارد؛ migration از LocalStorage/SharedPreferences یا Backupهای آزمایشی WebView در محدوده نیست. مدل Native تمیز طراحی می‌شود؛ schema versioning و Backup/Restore معتبر الزامی است. Web/PWA Deferred است. منطق قبلی فقط پس از ممیزی و تست قابل بازاستفاده است؛ UI وب و JS Bridge در معماری هدف نیستند.

زیرتسک‌ها: NATIVE-01 ممیزی/ADR؛ NATIVE-02 foundation/design system (Done)؛ NATIVE-04 domain/Room/DataStore (Done)؛ NATIVE-03 onboarding/settings/permissions (Done)؛ NATIVE-05 dashboard/planner/checklist (Done)؛ NATIVE-06 routine/sleep/habits/reminders (Done)؛ NATIVE-07 fitness/health/study-focus (Done; reminders/device QA backlog)؛ NATIVE-08 tasks/events/finance (Next); NATIVE-09 trading/risk/journal؛ NATIVE-10 MT5 read-only؛ NATIVE-11 backup/import/export؛ NATIVE-12 analytics؛ NATIVE-13 security/accessibility/performance/QA؛ NATIVE-14 حذف WebView؛ NATIVE-15 Native Preview/RC. معیارهای تفصیلی در PLAN.md هستند.


## PHASE 29 execution update — NATIVE-04 complete

NATIVE-04 is Done and merged through PR #61 (Squash) at main SHA fb817a050e452a8ff429c9761d0556592be76e08. PR-head and post-merge Android/JUnit, JavaScript and CodeQL checks all passed. Room v1 schema JSON is checked in and byte-for-byte identical to the generated CI snapshot. The Debug APK and schema artifacts were published by main CI. No signed release or physical-device QA is claimed. NATIVE-03, NATIVE-05 and NATIVE-06 have since merged. NATIVE-07 wellness screens and Room v2 are now implemented; NATIVE-08 Tasks/Events/Finance is the next Native milestone.


---

## Authoritative Native execution snapshot — 2026-12-07

This section supersedes earlier PHASE 29 execution snapshots and handoffs where they conflict. The historical notes remain for traceability.

### Verified progress

| Milestone | Current state | Evidence / scope |
|---|---|---|
| NATIVE-01 | DONE | Native architecture audit and ADR-0001 |
| NATIVE-02 | DONE | Compose shell and pinned toolchain |
| NATIVE-03 | DONE | Onboarding, persistent settings and permission rationale/status |
| NATIVE-04 | DONE | Room/DataStore foundation and schema validation |
| NATIVE-05 | DONE | Today, Planner, Calendar navigation and Checklist; PR #68 |
| NATIVE-06 | DONE | Sleep, habits and reminders; read-only opt-in Health Connect; PR #69 |
| NATIVE-07 | DONE | Workouts, hydration, optional nutrition, focus/study; Room v2; PR #73 |
| NATIVE-08 | DONE | Tasks, events and personal finance; PR #74 |
| NATIVE-09 | DONE | Native manual trade journal, checklist and R metrics; PR #75 |
| NATIVE-10 | PARTIAL — listener, consent, inbox and user-confirmed import integrated; PR #157 retention cleanup in CI | Physical-device lifecycle/revocation QA remains |
| NATIVE-11 | PARTIAL — unified encrypted backup, SAF, Settings and crash recovery integrated; PR #154 large-data test passed | Physical-device recovery QA remains |
| NATIVE-12 | OPEN | Analytics and reports |
| NATIVE-13 | PARTIAL — PR #160 merged | Security/runtime guardrails and large-font Settings coverage; broader accessibility/performance/device QA remain |
| NATIVE-14 | PARTIAL — runtime retired in PR #156 | Physical-device smoke QA and final parity acceptance remain |
| NATIVE-15 | OPEN | Native Release Candidate and verified preview |

### Main verification evidence

- Main SHA: `d3e9db5c50589deeba93f6abf904a8c35d70040f`.
- CI: [run 47815404603](https://github.com/kian-irani/trader-apk-project/actions/runs/47815404603) — success.
- CodeQL: [run 47815404631](https://github.com/kian-irani/trader-apk-project/actions/runs/47815404631) — success.
- NATIVE-09 PR: [#75](https://github.com/kian-irani/trader-apk-project/pull/75) — merged.

### Current release and QA boundaries

No Native public preview, production-signed APK, Play Store publication or physical-device QA is verified. Historical Releases are legacy Hybrid previews. Native preview publication remains gated by NATIVE-15 and the repository release policy. No checksum or artifact is attributed to this milestone because this task did not publish a release.

### Mandatory safety constraints

- MT5 remains read-only and opt-in; no broker credentials and no order/position execution.
- The current notification listener must remain disabled until the complete consent, parsing, durable queue and review path is tested.
- Monetary position sizing remains disabled until valid account balance and instrument contract metadata are supplied.
- Local-first/offline-first and no backend/cloud sync remain the MVP boundary.

### Immediate next milestone: NATIVE-10

Inspect the current listener, Manifest, settings/permission UX, Room persistence and legacy notification parsing behavior. Implement conservative parsing, explicit notification-access opt-in, idempotent durable ingestion, duplicate/incomplete-event handling, review/edit/delete, lifecycle/revocation handling and focused tests. Only then enable the service behind explicit user consent.


## Repository identity and launch surface

The public identity is **Life & Trading Assistant** with the tagline “Plan your day. Build routines. Trade with discipline.” / «برنامه‌ریزی زندگی، ساخت عادت‌های پایدار و ثبت منظم معاملات». The product remains native Android (Kotlin/Jetpack Compose), Persian-first, RTL-friendly and local-first. The brand system is documented in [BRAND.md](BRAND.md); repository metadata and owner-only actions are in [REPO-SETTINGS.md](REPO-SETTINGS.md). The static Pages site is a documentation/marketing landing page, not a desktop app or WebView runtime.


## UX redesign workstream — priority override (2026-12-07)

This workstream changes sequencing, not the existing NATIVE milestone definitions.

| UX milestone | Scope | State |
|---|---|---|
| UX-00 | Source audit, window theme, licensed fonts, Compose screenshot capture, lint and architecture foundations | In progress — PRs #91/#92/#93/#95/#96/#97/#98/#101 merged; golden PNGs and CI diff verification active; final visual QA remains open |
| UX-01 | Semantic Light/Dark/AMOLED design system, typography, formatters, shared components, motion and UI Gallery | Open |
| UX-02 | Feature registry, dependency behavior, typed DataStore settings and native searchable Settings | Open |
| UX-03 | Splash, skippable onboarding, permissions center and fail-closed MT helper | Open |
| UX-04 | Module-generated navigation and bento dashboard | Open |
| UX-05 | Trade entry, Journal and Analytics visual layer | Open |
| UX-06 | 24-hour Planner and lifestyle modules | Open |
| UX-07 | Accessibility, RTL, performance, motion and real screenshot QA | Open |

After UX-07, continue NATIVE-10 through NATIVE-15 using the established design system. Unified backup/restore and receiver, exact-alarm and MT5 privacy safety gates remain prerequisites before any public Native preview.


---

## Post-integration milestone checkpoint — 2026-12-07

| Milestone | Current verified state | Remaining acceptance |
|---|---|---|
| UX-00 | Fonts, screenshot infrastructure, golden baselines, lint and architecture gates integrated | Final visual QA: RTL, font scale, system bars, accessibility and theme edge cases |
| UX-01 | Partial semantic theme and settings foundation in repository history | Complete design system, shared components/gallery and verify all acceptance criteria |
| UX-02 | Typed module registry and dependency rules integrated; restoration fix in #115 | Finish registry-driven Settings/navigation and persisted enable/disable behavior |
| UX-03 | Skippable onboarding and optional permission flow integrated | Health Connect read-only consent/status follow-up; keep MT5 fail-closed |
| UX-04…UX-07 | UI slices integrated by PR #116: dashboard progress/timeline, planner semantics and trade-entry presentation | Audit remaining visual, interaction, accessibility and motion criteria before marking complete |
| NATIVE-01…09 | Core Native foundation and life/trading workflows integrated | Regression and end-to-end parity audit |
| NATIVE-10 | Conservative MT5 parser and Room inbox foundation integrated | Explicit consent, listener lifecycle/revocation, privacy, dedupe and event review/edit/delete before enabling listener |
| NATIVE-11 | Backup encryption foundation integrated | Complete versioned unified Room + DataStore backup/restore, validation, dry-run, rollback and migration coverage |
| NATIVE-12 | Deterministic trade analytics integrated | Confirm full report coverage and acceptance against source/tests |
| NATIVE-13 | Open | Security, accessibility, RTL, font scale, performance and QA |
| NATIVE-14 | Open | Prove Native feature parity, then retire WebView and legacy runtime safely |
| NATIVE-15 | Open / release blocked | Complete all prior acceptance, exact-head CI, post-merge main verification, physical-device QA and preview evidence |

### Integration evidence and boundaries
- PR #116 merged as `76d97a16c0035c2b0c9f49699099a7b259f00b87`; exact PR head `314cef6a527b09c6ad4d7563ad7063d5088703ce` passed required Android Debug + Room, legacy regression/workflow lint, CodeQL, dependency and documentation checks.
- Post-merge main CI, CodeQL and documentation link check were still running on the merge SHA at last observation; verify before subsequent integration.
- MT5 is read-only and opt-in. The parser/inbox foundation does not authorize enabling the listener until consent, review and privacy controls are complete.
- Encryption is only one part of Backup/Restore. No complete backup feature should be claimed until all persisted data and recovery cases are covered.
- `v0.7.0-preview.2` remains an unsigned Debug test artifact for the earlier wellness milestone, not a production release or completion of NATIVE-10…15.
- No physical-device QA, production signing or Play Store publication is claimed.

### Parallel workstream constraints
- Parallelize independent feature code and audits only when file ownership is disjoint.
- Serialize changes to Room schema/migrations, Gradle/toolchain, manifests, app container, settings contracts, navigation and canonical docs.
- Use one integrator to reconcile intended file paths on latest verified main; compare additions/modifications/deletions and preserve unrelated content.
- Never merge a stale tree or treat queued, cancelled, skipped, stale-SHA or still-running checks as PASS.
