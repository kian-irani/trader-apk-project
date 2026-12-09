# Master Roadmap — Life & Trading Assistant
> آخرین ممیزی فازها: 2026-12-09؛ PRهای #255 تا #259 ادغام شده‌اند؛ آخرین merge SHA ثبت‌شده `df1db0c9bb595ac0e68ef9ec4db25e67d273ea3c` است. PR #257 پوشش font scale 1.3x، PR #258 assert صریح RTL برای Today/Trading و PR #259 regression رضایت دو مرحله‌ای MT5 را اضافه کردند؛ پذیرش تمام صفحه‌ها و Device QA همچنان باز است.
> وضعیت جاری و پذیرش‌های باز: [STATUS.md](STATUS.md) · برد اجرایی: [PLAN.md](PLAN.md) · معیار خروج ۱۰ فاز در ادامه همین سند ثبت شده است.

## Latest phase acceptance audit — 2026-12-09 (post PR #259)

| فاز | وضعیت | موارد باقی‌مانده برای خروج |
|---|---|---|
| A — Foundation | Implementation complete | کنترل پیوسته Toolchain/CI و schema؛ بدون تغییر Major بدون ماتریس سازگاری |
| B — Onboarding/Settings/Permissions | Integrated; module dependency mismatch fixed in PR #248 | permission denied/revoked، resume/skip، timezone و permission lifecycle روی دستگاه؛ PR #259 تست خودکار gate رضایت MT5 را افزوده اما grant/revoke واقعی همچنان Device QA است؛ Issues #44/#47 |
| C — Life Core | Integrated; standalone module registry fixed in PR #248; Today entry test #246 | Today end-to-end، reminders، timezone/DST، restart و Health Connect واقعی؛ Issues #4/#46/#50 |
| D — Trading Journal/Risk | Core integrated; acceptance open | گزارش‌ها، حساب/ارز، edge cases مالی، filters، detail screens و UX نهایی؛ Issues #31/#52 |
| E — MT5 read-only | Pipeline integrated; physical QA open | independent consent grant/revoke، listener reconnect/restart، notification variants و عدم افشای raw payload؛ PR #259 consent gating/persistence را در Compose regression پوشش می‌دهد؛ grant/revoke واقعی و lifecycle هنوز Device QA هستند؛ Issues #45/#48/#49. Automated tests #237/#242/#244 cover ambiguity, breakeven, ordering and hedged selection |
| F — Backup/Restore | Implementation + automated recovery tests integrated | SAF/large dataset/corrupt or wrong-password file/process interruption/reminder restoration on physical device؛ Issue #32 |
| G — Reports | Basic reports integrated | calculation correctness, date-window edges, currency/account separation and empty/error UX |
| H — Security/Accessibility/Performance | Partial | full-screen semantic tokens/localization, RTL/LTR, TalkBack, focus/touch targets, 1.0x/1.3x/1.8x font scale and profiling; automated 1.3x coverage includes Today and Trading only, with explicit RTL assertions in PR #258; other destinations, TalkBack and physical QA remain open; Issues #31/#52/#32 |
| I — Native/Legacy retirement | Android Runtime boundary complete | dependency/APK audit and fresh install/upgrade/restart/device smoke; Issue #32 |
| J — Release Candidate | Blocked by A–I acceptance | device evidence, all exact-head/main gates, artifact provenance and explicit release approval; current v0.7.0-preview.2 remains Wellness-only unsigned Debug |

Automated CI and source audits are not substitutes for physical-device acceptance. No phase is marked fully accepted when its remaining device gates have no evidence.

## 1. تعریف محصول و تصمیم پلتفرم

Life & Trading Assistant یک **اپلیکیشن جامع Native Android** با اولویت فارسی است. هدف آن یکپارچه‌کردن مدیریت زندگی روزمره، عادت‌ها، برنامه‌ریزی، سلامت/ورزش، امور شخصی و ژورنال معاملاتی در یک تجربه بومی، سریع و قابل اعتماد است.

**WebView، JavaScript Bridge، HTML و PWA مسیر محصول نیستند.** هیچ قابلیت Android از طریق WebView ساخته نمی‌شود. Web/PWA قدیمی خارج از Runtime و Scope توسعه اپلیکیشن است؛ نگهداری موقت فایل‌های Legacy فقط برای تاریخچه، تست‌های باقیمانده یا حذف ایمن مجاز است. طرح دسکتاپ یا وب به معنی وجود کلاینت نیست.

چرخه اصلی محصول:

**برنامه‌ریزی ← یادآوری ← اقدام ← ثبت ← ارزیابی ← اصلاح**

اولویت محصول:
1. زندگی روزمره و مدیریت زمان
2. عادت‌ها، سلامت روزمره و تمرکز
3. وظایف، رویدادها و امور مالی شخصی
4. برنامه معاملاتی، ژورنال و گزارش
5. اتوماسیون و تحلیل پیشرفته

## 2. اصول غیرقابل نقض

- Kotlin-first و Android-native؛ UI با Jetpack Compose و Navigation بومی.
- Local-first/Offline-first؛ عدم افزودن Backend، حساب آنلاین، Cloud Sync، Analytics یا Network-dependent market data به MVP.
- فارسی/RTL درجه‌یک؛ مقادیر مالی و شناسه‌های فنی با جهت LTR صحیح.
- Room برای داده ساختاریافته و DataStore برای تنظیمات؛ هر تغییر Schema با migration، snapshot تولیدشده و تست حفظ داده.
- Permissionها فقط با توضیح، اقدام صریح و امکان لغو.
- MT5 فقط‌خواندنی؛ هیچ ارسال، بازکردن، بستن یا تغییر سفارش/پوزیشن.
- داده مبهم یا ناقص باید نامطمئن/نیازمند بازبینی باشد، نه اینکه به مقدار ساختگی تبدیل شود.
- یادآوری به‌معنی انجام فعالیت نیست.
- کیفیت UX، دسترس‌پذیری، کارایی و بازیابی داده بخشی از Definition of Done است.

## 3. معماری و پشته فنی

### پشته مصوب و مشاهده‌شده
- Kotlin + Jetpack Compose + Material 3
- AndroidX Navigation و Activity
- Room و DataStore
- Coroutines/Flow و معماری Presentation/Domain/Data
- JDK 17، Gradle Wrapper 8.14.8، AGP 8.13.0، Kotlin 2.3.0 و Android SDK 36 طبق وضعیت Toolchain فعلی ثبت‌شده در CI/ADR.
- Room schema فعلی v7؛ migration 5→6 در PR #201 و migration 6→7 در PR #214 ادغام شده‌اند؛ backup schema نسخه ۳ با فیلد nullable جدید و سازگاری backward باقی مانده است.

نسخه Toolchain تنها پس از بررسی سازگاری Kotlin/Compose/AGP/Gradle/JDK و CI تغییر می‌کند. PRهای Major Dependabot به‌صورت گروهی Merge نمی‌شوند.

### لایه‌های منطقی
1. Presentation: Compose screens، ViewModels/StateFlow، Navigation و UI state.
2. Domain: مدل‌ها، قوانین برنامه‌ریزی، محاسبه R، parser mapping و use cases مستقل از UI.
3. Data: Repository، Room DAO/database، DataStore، backup codec و Android platform adapters.
4. Platform integration: AlarmManager/Notifications، Health Connect، NotificationListenerService و Storage Access Framework.

### مرزهای داده و امنیت
- داده شخصی و معاملاتی در دستگاه باقی می‌ماند.
- Backup خارجی با رمز عبور کاربر، نسخه‌بندی و Restore preview/confirmation.
- بازیابی پس از توقف فرایند باید قبل از در دسترس قرارگرفتن UI تکمیل شود.
- MT5: مجوز Notification Access اندروید + رضایت مستقل داخل برنامه؛ هر کدام لغو شد Capture متوقف شود.
- از نگهداری متن خام اعلان و داده حساس غیرضروری خودداری شود؛ رویدادهای مبهم وارد صف بررسی شوند.
- Position sizing پولی تا زمان وجود موجودی و Contract metadata معتبر غیرفعال است.

## 4. نقشه ماژول‌های محصول

| ماژول | دامنه |
|---|---|
| Home / Today | خلاصه روز، اقدام بعدی، پیشرفت، هشدارهای مهم و دسترسی سریع |
| Planner / Calendar | برنامه روز/هفته، وظایف، رویدادها، تکرار و زمان‌بندی |
| Routines / Habits | فعالیت‌های تکرارشونده، وضعیت Done/Skip/Snooze و تاریخچه |
| Sleep / Wellness | Health Connect read-only import، pagination و structured provenance ادغام‌شده؛ Device QA، DST/overlap و revoke/resume باز؛ ورزش، آب و تغذیه اختیاری |
| Study / Focus | جلسه تمرکز، مطالعه و تاریخچه |
| Personal / Finance | وظایف، قرارها، رویدادها، هزینه و گزارش |
| Trading | پلن معاملاتی، چک‌لیست، ژورنال دستی، مدیریت ریسک و معیارهای R |
| MT5 Inbox | دریافت اعلان مجاز، parse محافظه‌کارانه، dedupe، review/edit/discard و import تأییدشده |
| Reports | گزارش زندگی، سلامت، مالی و ترید با جداسازی ارز/حساب |
| Settings / Permissions | تنظیمات پایدار، ماژول‌ها، مجوزها، Backup/Restore و حریم خصوصی |

## 5. فازبندی و معیار خروج

### PHASE A — Product & Architecture Foundation
**شناسه:** NATIVE-01/02/04  
**وضعیت:** ادغام‌شده  
خروجی: تصمیم معماری Native، Design System foundation، Domain/Room/DataStore/Repository و Toolchain پایدار.  
خروج: معماری قابل تست، Schema تولیدشده، Migration/Repository tests و CI.

### PHASE B — Onboarding, Settings & Permissions
**شناسه:** NATIVE-03 و UX-02/03  
**وضعیت:** هسته ادغام‌شده؛ تکمیل UX باز  
خروجی: onboarding قابل ردکردن، تنظیمات پایدار، Permission Center و ماژول registry.  
خروج: وضعیت مجوز واقعی، rationale، opt-in صریح، لغو/بازگشت و dependency-aware module navigation.

### PHASE C — Life Core
**شناسه:** NATIVE-05/06/07/08 و UX-04/06  
**وضعیت:** Health Connect pagination و structured provenance ادغام شده‌اند (PR #196 و #201)؛ Device QA، timezone/DST و UX acceptance باز  
خروجی: Today، Planner، Calendar، Checklist، Routine، ثبت خواب Health Connect و رکوردهای محلی، Habits، Wellness، Focus، Tasks، Events و Finance؛ Health Connect import فقط پس از تکمیل NATIVE-06.5.  
خروج: چرخه کامل برنامه‌ریزی/یادآوری/اقدام/ثبت، persistence، timezone، backup و UX بدون placeholder.

### PHASE D — Trading Journal & Risk
**شناسه:** NATIVE-09 و UX-05  
**وضعیت:** پیاده‌سازی پایه ادغام‌شده؛ تکمیل تجربه و پذیرش باز  
خروجی: ژورنال دستی، CRUD، checklist، R metrics، حساب و ارز صریح و گزارش‌های جداگانه.  
خروج: validation مالی، جلوگیری از جمع‌زدن ارز نامشخص، فیلتر/جزئیات/نمودار/Empty state و دسترس‌پذیری.

### PHASE E — MT5 Read-only Integration
**شناسه:** NATIVE-10  
**وضعیت:** pipeline Native پیاده‌سازی‌شده؛ Device QA باز  
خروجی: NotificationListenerService، دو Gate رضایت، allowlist بسته‌ها، parser ساختاریافته، dedupe، Room inbox، review/edit/discard و import صریح. واردسازی معامله باز فقط از DEAL انجام می‌شود؛ شناسه حساب MT5 روی رکورد واردشده ذخیره می‌شود و Close ژورنال فقط برای DEAL با حجم کامل و حساب منطبق پذیرفته می‌شود. در UI نیز دکمه‌های «ثبت معامله باز» و «ثبت خروج» فقط برای DEAL نمایش داده می‌شوند؛ ORDER فقط قابل اصلاح/بررسی/حذف است.  
خروج: اعطا/لغو مجوز، restart، عدم Capture پس از لغو، payloadهای واقعی و مبهم، retention و حریم خصوصی روی گوشی واقعی. PR #186 بخش bounded pending queue و هشدار queue-full/storage failure را پیاده‌سازی کرده؛ PR #204 بازپخش خودکار پس از ۲۴ ساعت و dedupe را با تست پوشش داده است؛ PR #209 نوع DEAL و حجم کامل را برای Close enforce می‌کند؛ PR #212 ORDER را از مسیر open import رد می‌کند؛ PR #214 تطبیق account ticket را با Room migration 6→7 و backup round-trip اضافه می‌کند؛ PR #216 گزینه‌های journal import را برای ORDER از UI حذف می‌کند و تست‌های Compose مثبت/منفی دارد. اتصال مجدد واقعی Listener و Device QA هنوز شرط خروج‌اند. Partial close هنوز پشتیبانی نمی‌شود و در Pending باقی می‌ماند؛ رکوردهای دستی/قدیمیِ بدون account binding فقط با تأیید صریح کاربر قابل انتخاب‌اند.

Workstream NATIVE-10.10: PR #259 با merge SHA `df1db0c9bb595ac0e68ef9ec4db25e67d273ea3c` test tag سوییچ consent و regression برای disabled/enabled Notification Access و persistence هنگام Save را اضافه کرد. این فقط رفتار UI/Settings را می‌سنجد؛ مجوز Android خودکار اعطا نمی‌شود و QA فیزیکی grant/revoke/restart همچنان شرط خروج است.

### PHASE F — Backup, Restore & Data Portability
**شناسه:** NATIVE-11  
**وضعیت:** پیاده‌سازی و تست خودکار ادغام‌شده؛ Device QA باز  
خروجی: Backup کامل Room/DataStore، رمزگذاری، SAF، Preview/Confirmation و Atomic recovery.  
خروج: آزمون روی گوشی واقعی، قطع فرایند، رمز اشتباه، فایل خراب، بازیابی Reminder و عدم از دست‌رفتن داده.

### PHASE G — Reports & Behavioral Review
**شناسه:** NATIVE-12  
**وضعیت:** گزارش‌های پایه ادغام‌شده؛ پذیرش نهایی باز  
خروجی: گزارش Trading، Life، Wellness و Finance.  
خروج: محاسبات قابل توضیح، جداسازی حساب/ارز، بازه‌های زمانی صحیح، Empty state و تست داده مصنوعی/Edge case.

### PHASE H — Security, Accessibility & Performance
**شناسه:** NATIVE-13 و UX-07  
**وضعیت:** Guardrailهای پایه ادغام‌شده؛ جهت RTL/LTR ریشه در PR #191 اصلاح شد؛ ممیزی جامع و Device QA باز  
خروج: بررسی مجوز/سرویس/exported components، storage/backup، parser، log redaction، RTL/LTR، Font Scale، TalkBack، reduced motion و profiling دستگاه.

Workstream موازی NATIVE-13.1: PR #220 با merge SHA `8a32dd9a06e04ba82c5d6ee034f0e5f2d8a89b02` ادغام شد. تست‌های semantics برای TalkBack در `TraderMetricCard` و `TraderStatusChip` و نمایش محتوا در fontScale=2.0 اضافه شده‌اند؛ تمام Checkهای exact-head و post-merge CI/CodeQL PASS هستند. این تست‌ها پوشش خودکار را افزایش می‌دهند اما جایگزین TalkBack و بررسی فونت روی دستگاه واقعی نیستند.

Workstream UX-09: PR #258 با merge SHA `cf62a74de8f76a95efa1aa1b00ffeedcdb6fa23e` در font scale 1.3x جهت RTL را در Today و Trading صریحاً set و assert می‌کند. این دو صفحه تنها پوشش جدید هستند و به معنی پذیرش تمام مقصدها نیست.

### PHASE I — Native Parity & Legacy Retirement
**شناسه:** NATIVE-14  
**وضعیت:** WebView/JS Bridge و asset mirror از Android Runtime حذف شده‌اند (PR #156)؛ ممیزی نهایی باز  
خروج: هیچ WebView، JS Bridge یا web asset در APK؛ dependency/Manifest audit؛ smoke test نصب، اجرا، restart، backup، reminders و MT5.  
**توضیح:** این فاز بازگشت به WebView یا توسعه PWA نیست. تنها بستن ریسک‌های باقی‌مانده و پاک‌سازی Legacy است.

### PHASE J — Release Candidate & Preview
**شناسه:** NATIVE-15  
**وضعیت:** publisher در PR #181 ادغام شده؛ NATIVE-15 تا عبور Gateهای کیفیت و Device QA مسدود است  
خروج: تمام فازهای لازم بسته، exact-head CI و main CI سبز، Device QA ثبت‌شده، artifact provenance و SHA-256، release notes و برچسب unsigned Preview. Workflow publisher روی main ادغام شده، اما هنوز Preview جدید منتشر نشده است.  
انتشار تولیدی امضاشده فرایندی جداگانه و نیازمند Secretهای امن است.

## 6. جریان‌های UX سراسری

| شناسه | خروجی مورد انتظار | وضعیت |
|---|---|---|
| UX-00 | Visual audit و golden baseline همه صفحه‌های اصلی | Partial |
| UX-01 | Design System، theme roles، typography، components و gallery | Partial |
| UX-02 | Registry-driven modules و Settings کامل | Partial |
| UX-03 | Onboarding، permission rationale و revocation | Partial |
| UX-04 | Dashboard و navigation یکپارچه و قابل تنظیم | Partial |
| UX-05 | Trading journal و analytics کامل و accessible | Partial |
| UX-06 | Planner و lifestyle flows end-to-end | Partial |
| UX-07 | RTL/LTR، TalkBack، font scale، reduced motion و performance | Partial؛ PR #191 جهت ریشه را بر اساس locale اصلاح کرد؛ localization کامل و Device QA باز |

هیچ UX milestone فقط با Merge شدن یک PR Done نمی‌شود؛ تمام معیارهای خروج و شواهد باید بررسی شوند.

## 7. محدوده خارج از محصول

- WebView/Hybrid Android، JavaScript Bridge و PWA به‌عنوان مسیر قابلیت: **لغو شده/خارج از Scope**.
- Android feature development روی HTML/JS: ممنوع.
- Desktop client: پیاده‌سازی نشده و در Roadmap فعلی نیست.
- Backend، cloud sync، online account، analytics tracking و market-data networking: خارج از MVP.
- Auto-trading، broker credentials و order execution: خارج از محدوده و ممنوع.
- توصیه پزشکی/سرمایه‌گذاری و محاسبات پولی بر پایه metadata حدسی: خارج از محدوده.

Static landing page یا اسناد عمومی GitHub، در صورت باقی‌ماندن، صرفاً سطح معرفی/مستندات مستقل هستند و بخشی از اپلیکیشن نیستند.

## 8. Release strategy

1. توسعه در topic branch و PR به main.
2. تست‌های هدفمند و سپس required CI روی exact head.
3. Merge پس از بررسی انسانی/CI و عدم وجود blocker.
4. تأیید workflowهای main روی merge SHA.
5. انتشار Preview فقط از main تأییدشده با Tag نسخه‌دار و immutable.
6. ثبت source SHA، workflow run، artifact URL، SHA-256 و محدودیت‌های Debug/unsigned.
7. Production signing فقط در workflow جداگانه و با Secretهای امن.

## 9. معیار موفقیت محصول

- برنامه‌ریزی و پیگیری روزانه بدون نیاز به چند ابزار پراکنده.
- یادآوری قابل اعتماد و وضعیت صادقانه انجام فعالیت.
- حفظ داده در Restart/Update و امکان Backup/Restore قابل اعتماد.
- ژورنال معاملاتی قابل ممیزی با اعداد و ارزهای دقیق.
- MT5 opt-in، محدود، قابل لغو و بدون اجرای سفارش.
- تجربه فارسی/RTL با دسترس‌پذیری و عملکرد مناسب روی گوشی واقعی.
- انتشار قابل نصب با provenance و وضعیت امنیتی روشن.
