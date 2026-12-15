# Master Roadmap — Life & Trading Assistant
> آخرین بازبینی: 2026-12-15؛ baseline جاری main برابر Room schema v15 و full-app backup codec v12 است؛ decoder نسخه‌های قبلی v1 تا v11 را حفظ می‌کند. migration افزایشی 14→15، profile storage و backup serialization/restore محلی تکمیل شده‌اند؛ repository validation، رابط دوزبانهٔ پروفایل، انتخاب profile در trade editor، preview fail-closed و multi-account reporting با جداسازی شناسهٔ حساب و ارز روی Fast Gate دقیق تأیید شده‌اند. ممیزی مستقیم ZIP، dependency proof بازنشستگی Legacy و قابلیت‌های پایه Planner/Welcome/Settings تکمیل شده‌اند؛ persistence و revision history ویرایش معامله ادغام شده‌اند؛ Compose Slice C هنوز تحویل نشده؛ پذیرش UI و Device QA همچنان باز است.
> وضعیت جاری و پذیرش‌های باز: [STATUS.md](STATUS.md) · برد اجرایی: [PLAN.md](PLAN.md) · معیار خروج ۱۰ فاز در ادامه همین سند ثبت شده است.

## Direct ZIP audit — confirmed findings (2026-12-10)

- آرشیو ۳۵ ورودی داشت؛ سورس Listener، parser، تست‌ها، Activity/Bridge، Alarm، Manifest و HTML مستقیماً بررسی شده‌اند. SHA/file inventory در سند زنده نگهداری نمی‌شود.
- Legacy parser سه خانواده ORDER/DEAL/POSITION MODIFIED را دارد؛ ورود/خروج را از وجود profit حدس می‌زند، close matching ticket قطعی ندارد، position modification را با symbol/side/volume/old SL/TP heuristic match می‌کند و null/zero را تفکیک نمی‌کند.
- اجرای node docs/archive/legacy-web/tests/mt.js روی آرشیو استخراج‌شده 20 assertion را PASS کرد؛ این فقط baseline Legacy است، نه پذیرش Native یا CI اندروید.
- صف Legacy متن خام اعلان را در SharedPreferences نگه می‌دارد؛ این رفتار ممنوع است و Native باید raw text را transient نگه دارد.
- Alarms نسخه قدیمی Tehran/Saturday based است و exact/inexact fallback، skip دیرکرد ۱۵ دقیقه و receiver reboot/update دارد؛ Native باید lifecycle را با تست مستقل بازتولید کند.
- تمام جزئیات اجرایی باز، از جمله سه علت مستقل persistence و موارد UI/UX، فقط در docs/PLAN.md ثبت می‌شوند؛ این Roadmap معیارهای مرحله‌ای و زمینه محصول را نگه می‌دارد.

## Phase acceptance audit — 2026-12-15

| فاز | وضعیت | موارد باقی‌مانده برای خروج |
|---|---|---|
| A — Foundation | Integrated | Toolchain pin ثابت؛ Room schema v15 و backup codec v12 با backward decode v1–v11؛ Android Debug + Room schema و snapshot validation روی exact main SHA سبز؛ تغییر نسخه فقط با ماتریس سازگاری |
| B — Onboarding/Settings/Permissions | Integrated | permission denied/revoked، resume/skip، timezone و permission lifecycle روی دستگاه؛ grant/revoke واقعی همچنان Device QA است |
| C — Life Core | Integrated | Today end-to-end، reminders، timezone/DST، restart و Health Connect واقعی؛ Device QA و UX acceptance باز است |
| D — Trading Journal/Risk | Core + revision persistence integrated; acceptance open | ویرایش معامله بسته با revision/history و manual mark در لایه داده ادغام شده؛ Compose Slice C هنوز باز است؛ M3–M4 شامل metadata، sizing، Room/backup، repository، profile UI، trade-editor preview و multi-account reporting تکمیل شده؛ UX/accessibility و Device QA همچنان بازند |
| E — MT5 read-only | Pipeline integrated; physical QA open | parser/inbox و تطبیق یکتای account + source-backed ticket حاضرند؛ فقط full-volume DEAL close با match یکتا auto-apply می‌شود و before/after audit و Undo دارد؛ Position Modified برای Review می‌ماند، partial close پشتیبانی نمی‌شود و lifecycle واقعی نیازمند QA است |
| F — Backup/Restore | Profile-aware codec v12 and automated recovery tests integrated; acceptance open | codec v12 و backward decode نسخه‌های v1–v11 تأیید شده‌اند؛ profile repository/UI ادغام شده‌اند؛ SAF/process/physical recovery QA باز است |
| G — Reports | K3 implemented; profile-aware account/currency grouping integrated; Heavy QA open | stop-based R drawdown, loss streak, symbol/weekday, low-sample warning, stable profile-ID grouping with legacy alias fallback, per-currency separation and DST-safe local-calendar boundaries |
| H — Security/Accessibility/Performance | Partial | reduced-motion policy و semantics اجزای مشترک ادغام شده‌اند؛ localization صفحه‌ای، RTL/LTR، TalkBack، focus/touch targets، font scale، Heavy matrix و physical QA بازند |
| I — Native/Legacy retirement | Legacy archive and regression harness integrated; device QA open | clean install/upgrade/restart، backup، reminders و MT5 باید روی دستگاه واقعی بررسی شوند |
| J — Release Candidate | Blocked by A–I acceptance | device evidence، تمام Gateهای exact-SHA روی main، artifact provenance، نسخه/برچسب دقیق و تأیید صریح انتشار هنوز لازم‌اند؛ هیچ Preview/RC بدون بررسی همان SHA پذیرفته نمی‌شود |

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
- تاریخچه migrationهای اولیه در Git/CHANGELOG نگهداری می‌شود؛ baseline جاری Room schema v15 و full-app backup codec v12 است. KSP snapshotها تولیدی‌اند و دستی ویرایش نمی‌شوند؛ decoder نسخه‌های قبلی v1 تا v11 را پوشش می‌دهد.

Dependabot غیرفعال است. هر تغییر dependency یا toolchain فقط به‌عنوان task صریح PLAN، پس از بررسی سازگاری Kotlin/Compose/AGP/Gradle/JDK و CI انجام می‌شود؛ ارتقای خودکار یا دسته‌ای انجام نمی‌شود.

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
- Position sizing پولی تا تکمیل و تأیید صریح هر دو profile حساب و ابزار، و تطبیق نماد/ارز، غیرفعال است؛ هیچ مقدار مالی یا قراردادی حدس زده نمی‌شود.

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
**وضعیت:** Health Connect pagination و structured provenance ادغام شده‌اند؛ Device QA، timezone/DST و UX acceptance باز 
خروجی: Today، Planner، Calendar، Checklist، Routine، ثبت خواب Health Connect و رکوردهای محلی، Habits، Wellness، Focus، Tasks، Events و Finance؛ Health Connect import فقط پس از تکمیل NATIVE-06.5. 
خروج: چرخه کامل برنامه‌ریزی/یادآوری/اقدام/ثبت، persistence، timezone، backup و UX بدون placeholder.

### PHASE D — Trading Journal & Risk
**شناسه:** NATIVE-09 و UX-05 
**وضعیت:** ژورنال، risk metrics و TRADE-EDIT B2 persistence ادغام شده‌اند؛ Slice C رابط Compose به‌علت regression تست Dialog/Host در Robolectric Blocked و ادغام‌نشده است؛ پذیرش UX/device باز است 
خروجی: ژورنال دستی، CRUD، checklist، R metrics، حساب/ارز صریح، ویرایش معامله بسته با revision و history، و ثبت دستی قیمت مشاهده‌شده برای floating R آفلاین. 
خروج: validation مالی و جداسازی ارز/حساب، فیلتر/جزئیات/نمودار/Empty state، UX responsive، localization، semantics و accessibility؛ metadata و position sizing پس از تکمیل M3-M4.

### PHASE E — MT5 Read-only Integration
**شناسه:** NATIVE-10 
**وضعیت:** pipeline Native پیاده‌سازی‌شده؛ Device QA باز 
خروجی: NotificationListenerService، دو Gate رضایت، allowlist بسته‌ها، parser ساختاریافته، dedupe، Room inbox، review/edit/discard و import صریح. واردسازی معامله باز فقط از DEAL انجام می‌شود؛ شناسه حساب MT5 روی رکورد واردشده ذخیره می‌شود و Close ژورنال فقط برای DEAL با حجم کامل و حساب منطبق پذیرفته می‌شود. در UI نیز دکمه‌های «ثبت معامله باز» و «ثبت خروج» فقط برای DEAL نمایش داده می‌شوند؛ ORDER فقط قابل اصلاح/بررسی/حذف است. 
خروج: اعطا/لغو مجوز، restart، عدم Capture پس از لغو، payloadهای واقعی و مبهم، retention و حریم خصوصی روی گوشی واقعی. Pending queue، replay/dedupe، exact account + source-backed ticket matching و auto-apply محدود به full-volume DEAL با audit/Undo در source حاضرند؛ ORDER و Position Modified خودکار اعمال نمی‌شوند و partial close fail-closed می‌ماند.

Workstream NATIVE-10.10: تست‌های consent gate برای disabled/enabled Notification Access و persistence هنگام Save وجود دارند؛ مجوز Android خودکار اعطا نمی‌شود و grant/revoke/restart واقعی همچنان Device QA است.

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
**وضعیت:** Guardrailهای پایه ادغام‌شده؛ جهت RTL/LTR ریشه بر اساس locale اصلاح شد؛ ممیزی جامع و Device QA باز 
خروج: بررسی مجوز/سرویس/exported components، storage/backup، parser، log redaction، RTL/LTR، Font Scale، TalkBack، reduced motion و profiling دستگاه.

Workstream موازی NATIVE-13.1: تست‌های semantics برای TalkBack در اجزای مشترک و نمایش محتوا در font scale بزرگ اضافه شده‌اند؛ این تست‌ها پوشش خودکار را افزایش می‌دهند اما جایگزین TalkBack و بررسی فونت روی دستگاه واقعی نیستند.

Workstream UX-09: در Today و Trading رگرسیون‌های RTL و font scale افزوده شده‌اند؛ این پوشش محدود به معنی پذیرش تمام مقصدها نیست.

### PHASE I — Native Parity & Legacy Retirement
**شناسه:** NATIVE-14 
**وضعیت:** dependency proof بازنشستگی تکمیل شده است؛ root Web/PWA، asset mirror و workflow قدیمی در مسیرهای فعال وجود ندارند؛ سورس و ۱۰ suite زیر docs/archive/legacy-web باقی‌اند و workflowهای build/release/phase/heavy فقط از مسیر آرشیو استفاده می‌کنند؛ Device smoke مالک‌محور باقی است 
خروج: هیچ WebView، JS Bridge یا legacy asset در APK؛ dependency/Manifest guard؛ smoke test نصب، اجرا، restart، backup، reminders و MT5. 
**توضیح:** این فاز بازگشت به WebView یا توسعه PWA نیست. تنها بستن ریسک‌های باقی‌مانده و پاک‌سازی Legacy است.

### PHASE J — Release Candidate & Preview
**شناسه:** NATIVE-15 
**وضعیت:** publisher ادغام شده؛ NATIVE-15 تا عبور Gateهای کیفیت و Device QA مسدود است 
خروج: تمام فازهای لازم بسته، CI روی SHA دقیق main سبز، Device QA ثبت‌شده، artifact provenance و SHA-256، release notes و پذیرش unsigned Preview. Workflow publisher روی main ادغام شده، اما هنوز Preview جدید منتشر نشده است. 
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
| UX-07 | RTL/LTR، TalkBack، font scale، reduced motion و performance | Partial؛ ادغام‌ها و آزمون‌های ثبت‌شده جهت ریشه را بر اساس locale اصلاح کرد؛ localization کامل و Device QA باز |

هیچ UX milestone فقط با ثبت یک commit روی main Done نمی‌شود؛ تمام معیارهای خروج و شواهد باید بررسی شوند.

## 7. محدوده خارج از محصول

- WebView/Hybrid Android، JavaScript Bridge و PWA به‌عنوان مسیر قابلیت: **لغو شده/خارج از Scope**.
- Android feature development روی HTML/JS: ممنوع.
- Desktop client: پیاده‌سازی نشده و در Roadmap فعلی نیست.
- Backend، cloud sync، online account، analytics tracking و market-data networking: خارج از MVP.
- Auto-trading، broker credentials و order execution: خارج از محدوده و ممنوع.
- توصیه پزشکی/سرمایه‌گذاری و محاسبات پولی بر پایه metadata حدسی: خارج از محدوده.

Static landing page یا اسناد عمومی GitHub، در صورت باقی‌ماندن، صرفاً سطح معرفی/مستندات مستقل هستند و بخشی از اپلیکیشن نیستند.

## PHASE P — تکمیل محصول مصوب پیش از Release Candidate

**وضعیت:** Approved scope / Planned implementation 
**هدف:** بازگرداندن قابلیت‌های کاربردی ازدست‌رفته در انتقال محصول اولیه به Native، بدون بازگرداندن WebView و بدون نقض Offline-first.

### P0 — مرجع‌سازی و تطبیق Legacy
- P0.1 ثبت محدوده و معیارهای پذیرش در PLAN، FEATURES، CHANGELOG و راهنماهای فنی.
- P0.2 تهیه ماتریس رفتار بین بسته اولیه و Native: اعلان MT5، رویدادهای سفارش/معامله، اصلاح SL/TP، pendingها، dedupe، ترتیب رویدادها، قالب‌های روزانه، Pre-market، Trading Windows، تمرین و یادآورها.
- P0.3 انتقال fixtureهای ماسک‌شده به تست‌های Kotlin؛ هیچ HTML/JavaScript یا WebView وارد Runtime اندروید نمی‌شود.

### P1 — MT5 event intelligence (read-only)
- P1.1 تشخیص operationهای added/modified/canceled/expired و نوع MARKET/LIMIT/STOP/STOP_LIMIT برای Buy/Sell.
- P1.2 تشخیص DEAL و Position Modified؛ استخراج مقدار قبل/بعد SL و TP، با تمایز null از صفر صریح (حذف حد).
- P1.3 مدل‌سازی ticketهای order/deal/position و هویت server/account؛ داده ناقص یا مبهم هرگز با حدس تکمیل نمی‌شود.
- P1.4 تطبیق idempotent و ترتیب‌پذیر با اولویت ticket و account/server؛ تطبیق چندکاندیدایی به صف Review می‌رود.
- P1.5 نگهداری Initial SL/TP، Current SL/TP و تاریخچه تغییرات جداگانه؛ پیشنهاد تغییر به کاربر نمایش داده می‌شود و اعمال به ژورنال نیازمند تأیید اوست.
- P1.6 انتقال امن قابلیت‌های نسخه اولیه شامل duplicate suppression، event ordering، pending/wait queues و بررسی partial close؛ هر قابلیت تا عبور از تست‌های مالی و حفظ داده فعال نمی‌شود.
- P1.7 تست fixtureهای مصنوعی، account mismatch، duplicate/out-of-order، حذف حد، تغییر چندباره حد، ابهام و privacy؛ سپس Device QA توسط مالک.

### P2 — Template-driven automatic planner
- P2.1 تنظیمات پایه شامل wake/sleep، timezone، روزهای فعال، نمادها، بازارها و نوع روز.
- P2.2 قالب‌های داخلی قابل ویرایش: trading day، non-trading day، pre-market preparation، practice/backtest، post-market review، rest day و personal day.
- P2.3 تولید برنامه روزانه/هفتگی با بلوک‌های آماده برای ورزش، تمرین، اخبار، پنجره‌های معاملاتی، ژورنال، مطالعه، خانواده، آب/تغذیه اختیاری و استراحت.
- P2.4 نمایش Preview، تشخیص تداخل و تأیید قبل از ذخیره؛ تغییر تنظیمات فقط آینده را بازتنظیم می‌کند و سوابق/فعالیت‌های شخصی را حفظ می‌کند.
- P2.5 تست timezone/DST، مرز روز، تکرار، تعارض، حفظ تاریخچه و عدم ثبت خودکار completion.

### P3 — Welcome, guided setup and complete Settings
- P3.1 معرفی برنامه، مأموریت، ماژول‌ها، Local-first و تفاوت MT5 read-only در Welcome.
- P3.2 راه‌اندازی مرحله‌ای برای پروفایل، برنامه روزانه، تمرین، بازار، نماد، پنجره زمانی و انتخاب قالب.
- P3.3 نمایش Preview برنامه اولیه؛ امکان Skip/Back و ادامه بدون فعال‌کردن مجوزهای اختیاری.
- P3.4 Settings مرجع واحد و Typed برای عمومی، زبان/زمان، ظاهر، برنامه، ترید، ریسک، اعلان‌ها، MT5، سلامت، ماژول‌ها، Backup و Privacy.
- P3.5 Permission Center با rationale، درخواست on-use، وضعیت واقعی و revoke path؛ هیچ مجوز جدیدی بدون owner approval.

### P4 — UI/UX and quality closure
- P4.1 یکپارچه‌سازی Welcome، Onboarding، Today، Planner، Trading، MT5 Inbox و Settings با Design System و حذف header/tab تکراری.
- P4.2 تکمیل Empty/Loading/Error/Disabled/Permission-denied و first-use guidance.
- P4.3 تست unit/domain/repository/Compose برای مسیرهای مثبت/منفی، fa/en، RTL/LTR، font scale و TalkBack semantics.
- P4.4 تولید Debug APK unsigned از CI پس از سبزشدن checkهای exact-SHA روی main؛ نصب، upgrade، مجوزها و پذیرش فیزیکی Galaxy A53 توسط مالک انجام می‌شود.

### قواعد مشترک و معیار خروج
- هر task یک concern کوچک و مستقل است؛ ترتیب از PLAN پیروی می‌کند و commit مستقیماً روی main انجام می‌شود.
- MT5 فقط‌خواندنی و opt-in با دو Gate باقی می‌ماند؛ هیچ سفارش یا پوزیشنی باز، بسته یا ویرایش نمی‌شود.
- رویدادهای MT5 مبهم فقط Pending/Review می‌مانند؛ هیچ تغییر ژورنالی بدون تأیید کاربر اعمال نمی‌شود.
- برنامه‌ریز از قالب‌های محلی و تنظیمات کاربر استفاده می‌کند؛ بدون شبکه، market feed یا trade signal.
- هر Room change نیازمند generated schema، migration، data-preservation test، backup version bump و backward-compatible restore test است.
- هیچ مجوز، SDK ابری، اینترنت، Analytics یا credential broker اضافه نمی‌شود.
- هر task پس از تست‌های مرتبط و Required Checks روی همان SHA ارسالی به main بسته می‌شود؛ Device QA و انتشار تولیدی Owner-only است.

## 8. Release strategy

1. هر task کوچک مستقیماً با یک commit روی main تحویل می‌شود؛ برای توسعه شاخه یا tag ساخته نمی‌شود.
2. تست‌های هدفمند و Required Checks روی همان SHA ارسال‌شده اجرا می‌شوند.
3. در صورت شکست، علت ریشه‌ای اصلاح یا commit شکسته با commit جدید revert می‌شود؛ تغییر بعدی تا سبزشدن main شروع نمی‌شود.
4. نتیجهٔ workflowهای main باید روی SHA دقیق همان commit تأیید شود.
5. Preview فقط از main تأییدشده و در فاز انتشار ثبت‌شده مجاز است؛ گردش‌کار روزمره برچسب انتشار ایجاد یا جابه‌جا نمی‌کند.
6. source SHA، workflow run، artifact URL، SHA-256 و محدودیت‌های Debug/unsigned در گزارش فاز ثبت می‌شوند.
7. Production signing فقط در workflow جداگانه و با Secretهای امن انجام می‌شود.

## 9. معیار موفقیت محصول

- برنامه‌ریزی و پیگیری روزانه بدون نیاز به چند ابزار پراکنده.
- یادآوری قابل اعتماد و وضعیت صادقانه انجام فعالیت.
- حفظ داده در Restart/Update و امکان Backup/Restore قابل اعتماد.
- ژورنال معاملاتی قابل ممیزی با اعداد و ارزهای دقیق.
- MT5 opt-in، محدود، قابل لغو و بدون اجرای سفارش.
- تجربه فارسی/RTL با دسترس‌پذیری و عملکرد مناسب روی گوشی واقعی.
- انتشار قابل نصب با provenance و وضعیت امنیتی روشن.

## Approved Native completion sequence — P0 to P4

این مسیر پیش از RC و مطابق تأیید مالک اجرا می‌شود. هر مرحله فقط پس از خروج مرحله قبل وارد پیاده‌سازی می‌شود؛ جزئیات اجرایی باز، مالکیت فایل و تست‌ها در [PLAN.md](PLAN.md) نگهداری می‌شوند.

| مرحله | تحویل قابل مشاهده | وابستگی و Gate خروج |
|---|---|---|
| P0 — Legacy evidence | استخراج واقعی ZIP، grammar اعلان، behavior matrix، مقایسه Native و fixtureهای ناشناس | منبع و شواهد باید مشخص باشند؛ نبود عکس اعلان در ZIP ثبت شده؛ fixtureهای Kotlin قبل از parser port ساخته شوند |
| P1 — MT5 event engine | Order operation/type، Deal relation، Position Modified، ticket/account/server matching، replay، initial/current SL/TP و review proposal | parser tests + matcher tests + privacy tests؛ ابهام فقط Pending؛ Room migration فقط در صورت نیاز و با تمام الزامات backup |
| P2 — Automatic planner | قالب‌های آماده، generator قطعی، conflict preview، regeneration امن و reminder reconciliation | tests برای تاریخ/هفته، timezone/DST، نیمه‌شب، تعهد ثابت و preservation؛ no network |
| P3 — Welcome and Settings | Welcome چندمرحله‌ای، onboarding قابل Resume، Preview برنامه، Settings گروه‌بندی‌شده و single source of truth | DataStore/Compose tests، skip/denied/revoked، process recreation؛ permission جدید بدون approval ممنوع |
| P4 — UX and handoff | یکپارچگی صفحات، حالت‌های Empty/Error/Disabled، RTL/LTR، فونت، TalkBack و Debug APK | fast gate و required checks روی exact head؛ Device QA فقط با شواهد مالک؛ APK unsigned تستی است نه RC |

### P0/P1 — نکات فنی غیرقابل حذف
- Legacy Listener فقط package substring و header حساب را فیلتر می‌کرد و متن خام را در صف 500تایی SharedPreferences نگه می‌داشت؛ Native باید package filter دقیق، دو consent gate، payload transient، dedupe پایدار و retention محدود داشته باشد.
- Legacy parser از `added/canceled/cancelled/modified/expired order`، چهار pending type، Deal، Position Modified و old/new SL/TP پشتیبانی می‌کرد؛ Native فعلی هنوز این grammar را پوشش نمی‌دهد.
- Legacy matching با چهار رقم آخر حساب و candidate اول می‌توانست collision/ambiguous match بسازد؛ این رفتار مرجع parity نیست و نباید به Kotlin منتقل شود.
- Related order/deal/position tickets مستقل بمانند؛ symbol/side/volume/time فقط candidate guard هستند، نه مجوز auto-apply.
- مقدار SL/TP ناموجود، صفر صریح (Remove) و مقدار مثبت (Set) سه وضعیت متفاوت‌اند؛ Initial values و history هرگز با current values بازنویسی نمی‌شوند.
- هیچ معامله‌ای خودکار و بی‌بازبینی به ژورنال نوشته نمی‌شود؛ event parsing/matching می‌تواند خودکار باشد اما import/change به Preview و تأیید کاربر نیاز دارد.

### P2/P3 — نکات محصولی غیرقابل حذف
- قالب پیش‌فرض باید روز معاملاتی، بدون معامله، تمرین/Backtest، تعطیل و استراحت را پوشش دهد؛ ساعت‌ها از timezoneهای IANA و ورودی کاربر ساخته شوند، نه از ثابت‌های غیرقابل ویرایش.
- regeneration فقط آینده و template-generated/untouched را تغییر می‌دهد؛ Completed، Historical، Manual، Personal و Fixed Commitment حفظ می‌شوند.
- Onboarding و Settings باید از یک مدل/Repository استفاده کنند؛ بازگشت، Skip، Resume، denial و process recreation نباید داده کاربر را پاک کنند.
- مجوزهای Notification/MT5/Health Connect اختیاری‌اند؛ نبود آن‌ها نباید Life Planner را مسدود کند.

### خروج از P4 و آمادگی نسخه آزمایشی
- تمام unit/domain/repository/Compose tests و required checks روی SHA دقیق commit main موفق باشند.
- Room تغییرکرده فقط با schema snapshot تولیدشده، migration، data-preservation، backup version bump و restore compatibility پذیرفته شود.
- APK Debug unsigned از CI برای نصب مالک آماده شود؛ Device QA روی Galaxy A53، signing، Play Store و انتشار عمومی Owner-only هستند.
- تا بسته‌شدن Gateهای A–I و پذیرش واقعی، RC/Production آماده اعلام نمی‌شود.

## 10. فازهای کیفیت و قابلیت‌های آفلاین — K تا O

این فازها در Scope فعلی و پس از Step A اجرا می‌شوند. هر تغییر با اصل Offline-first، privacy و data-preservation سازگار است.

### K — Quality closure
- **K1 Docs-sync guard:** schema version و milestone state در README/FEATURES/STATUS یکسان؛ docs-sync محلی و سریع با regression برای drift.
- **K2 Accessibility release suite:** تمام مقصدهای Planner، Calendar، Personal، Wellness، Reports، MT5 Inbox، Backup، Settings و Onboarding در RTL/LTR، font scale 1.0/1.3/1.8 و TalkBack semantics؛ Heavy suite فقط.
- **K3 Reports correctness:** تکمیل شد؛ win rate، expectancy، profit factor، absolute P/L drawdown، stop-based R drawdown، longest loss streak، count of valid R، account/currency isolation، low-sample warning ۱–۲۹، symbol/close-weekday breakdown و local-calendar/DST boundaries؛ درصد DD بدون starting balance ممنوع.
- **K4 Backup resilience:** encode/decode bounded size، corrupt/wrong-password/tampered/truncated/future-version no-mutation، legacy v4 end-to-end repository restore، large dataset، injected Room transaction failure rollback و interrupted recovery journal retry؛ implementation در main ادغام شده و Fast Gate روی main موفق است؛ پذیرش فیزیکی SAF باز است.
- **K5 Device acceptance:** چک‌لیست و اجرای مالک روی Galaxy A53 برای MT5، Health Connect، SAF، alarms/Doze/reboot، RTL/TalkBack و performance؛ Needs-User.
- **K6 Persian calendar:** Jalali/Gregorian conversion، Persian-digit parsing/formatting و Planner Jalali picker با Saturday-first week؛ stored dates همچنان Gregorian و dependency جدید اضافه نشده است.

### L — Professional trade journal
هر تغییر Room مشمول schema snapshot تولیدشده، migration، data-preservation test، backup codec version bump و backward restore test است.
- **L1 Playbook — integrated:** کاتالوگ ستاپ‌های قابل‌تعریف، قوانین حداکثر ۱۲تایی، selection per-trade، snapshot عناوین قوانین و checklist نرم؛ win rate و average realized R فقط از معاملات بسته با stop اولیه معتبر محاسبه می‌شوند.
- **L2 Psychology — integrated:** emotion قبل/بعد ۱ تا ۵، mistake tags محدود به واژگان مشخص و plan-adherence اختیاری؛ تمام فیلدها محلی و nullable هستند و داده تاریخی بدون این فیلدها معتبر می‌ماند.
- **L3 Statistics v2:** expectancy، profit factor، max drawdown in R، streaks، symbol/session/weekday و heatmap ساعت×روز محلی؛ minimum-sample warning.
- **L4 Saved filters/export:** فیلترهای ذخیره‌شده و CSV/Markdown export از طریق SAF.
- **L5 Screenshot attachments — Needs-Owner:** ADR درباره backup inclusion/size پیش از پیاده‌سازی؛ پس از پذیرش، Photo Picker و app-private storage.
- **L6 Local search:** `PersianTextNormalizer` domain core integrated؛ wiring به notes/tags/symbol search و saved filters باقی است؛ بدون شبکه.

### M — Risk rules و Prop-firm tracker
- **M1 Rules:** daily/weekly loss، max trades/day و cooldown با DataStore، editor و هشدارهای Trading/Today پیاده‌اند؛ فقط داده‌های ثبت‌شده/ارز معتبر ارزیابی می‌شوند و هشدارها ذخیره یا سفارش را مسدود نمی‌کنند.
- **M2 Profiles:** پروفایل دستی با موجودی اولیه و currency واردشده محاسبه افت را فقط از P/L ثبت‌شده انجام می‌دهد؛ missing/mixed results ناشناخته می‌مانند، بدون account connection یا سفارش.
- **M3 Position sizing:** فقط پس از account + instrument metadata معتبر؛ در غیر این صورت disabled؛ تست با داده مصنوعی.
- **M4 Multi-account:** نماها و گزارش‌های محلی با جداسازی حساب/ارز.

### N — Life-trading insights
- **N1 Correlations:** sleep/habit/focus/hydration در برابر outcome ثبت‌شده، حداقل نمونه، متن «correlation is not causation»، بدون توصیه پزشکی.
- **N2 Readiness score:** یک فرمول مستند با وزن‌های قابل‌ویرایش و داده‌های محلی.
- **N3 Weekly review:** مرور هفتگی مبتنی بر template محلی.
- **N4 Extra Health Connect reads — Needs-Owner:** exercise/steps/heart rate فقط read-only؛ هر permission جدا، rationale و Play declaration review.

### O — Daily-use UX and security
- **O1 App lock:** `AppLockPolicy` domain core integrated؛ BiometricPrompt/USE_BIOMETRIC، secure PIN hash storage، Permission Center، background/resume/recovery UI wiring open؛ biometric data و plaintext PIN هرگز ذخیره نمی‌شود.
- **O2 Widgets/quick capture/Tile:** خلاصه محلی، quick capture امن و Quick Settings Tile بدون افشای اطلاعات حساس.
- **O3 Session clocks:** London/NY/Tokyo/Tehran با IANA timezone و DST دستگاه، کاملاً offline.
- **O4 Adaptive UI:** tablet/foldable، dynamic color و reduced motion.
- **O5 At-rest DB encryption — ADR only / Needs-Owner:** threat model، performance، migration و recovery بررسی؛ SQLCipher/dependency بدون پذیرش کتبی اجرا نشود.
- **O6 Scheduled local backup:** WorkManager به SAF انتخاب‌شده کاربر، بدون foreground service/INTERNET؛ یادآور «N روز بدون backup».
- **O7 Contextual reminders:** opt-in، rule-based، rate-limited، deduplicated و سازگار با quiet hours.

### ترتیب اجرای این فازها
Step A: WORKFLOW-02، dependency proof گروه REPO-01، DOC-03/K1، O3 و K3 تکمیل شده‌اند؛ BRANCH-01 safe reference-cleanup به‌عنوان guard باقی است و روی موجودی main-only هیچ refی را حذف نمی‌کند. Step B: K4/K6، L1-L2، L3 و L4/L6 تکمیل شده‌اند؛ K5 و Heavy UI همچنان QA مالک‌محورند. Step C: M1/M2 تکمیل شده‌اند؛ M3/M4 نیز کامل است: domain sizing، Room v15، backup codec v12، repository/UI، trade-editor advisory preview و multi-account/currency-isolated reports روی Fast Gate دقیق تأیید شده‌اند. ترتیب اجرایی PLAN: Trade Edit Slice C، O4، MT5 lifecycle regressionهای بدون دستگاه، UI-I18N، UI-MOTION، UI-A11Y و UI-TODAY-TRADING؛ N1–N3 و گروه‌های بعدی پس از آن طبق PLAN. O4 با APIهای stable موجود Material3 (NavigationBar/NavigationRail) بدون ارتقای toolchain قابل‌پیاده‌سازی است. K2 فقط در release preparation و با دستور مالک. L5، N4 و O5 فقط پس از ADR/تأیید مالک و در غیر این صورت Needs-Owner باقی می‌مانند؛ PLAN.md فقط گروه‌های اجرایی باز را دارد.

## 11. نقشه پس از انتشار — Q تا U (Planned؛ اجرا ممنوع تا Gate مالک)

**Governance gate:** Q–U فقط پس از عبور Release Candidate Native از تمام Gateهای A–J، انتشار Preview، تکمیل Device QA توسط مالک و تأیید کتبی مالک آغاز می‌شوند. ADR پیشنهادی [Connected features after release](ADR-CONNECTED-FEATURES-AFTER-RELEASE.md) دو flavor offline/connected، data minimization، consent، secret storage و rollback را تعریف می‌کند و تا پذیرش مالک Proposed می‌ماند. ترتیب وابستگی Q → R → S → T است؛ AI پیش از Cloud sync و platform expansion قرار می‌گیرد. Heavy suite برای هر Release در این فازها اجباری است.

### Q — Connected foundation (بعد از Gate)
- **Q1 Flavors:** offline/connected؛ CI ثابت کند offline فاقد INTERNET و network library است.
- **Q2 Network controls:** per-feature opt-in، activity log قابل‌مشاهده، global kill switch؛ بدون analytics.
- **Q3 Secret vault:** BYO keys در Android Keystore، masked/revocable و خارج از backup/log/crash.
- **Q4 Privacy:** PRIVACY و data-safety متن flavor connected با data flow واقعی به‌روز شوند.

### R — AI assistant via OpenRouter (وابسته به Q)
- **R1 BYO key/model:** کلید OpenRouter متعلق به کاربر؛ بدون key مشترک/proxy؛ انتخاب مدل و اطلاعات provider/cost.
- **R2 Consent/redaction:** preview دقیق payload و تأیید per-request/per-feature؛ redact identifiers/balance/names/private notes؛ health/finance/trading toggles پیش‌فرض خاموش.
- **R3 Journal assistant:** ساخت draft معامله، پیشنهاد فیلد/tag ناقص و خلاصه هفته؛ تأیید کاربر، بدون جعل قیمت/نتیجه.
- **R4 Planning assistant:** پیشنهاد کار/غذا/ورزش بر پایه داده واردشده؛ preview/diff قابل قبول/ویرایش/رد؛ بدون توصیه پزشکی.
- **R5 Plan adaptation:** پیشنهاد تغییر routine/trading plan در صورت تغییر برنامه کاری؛ proposal-only.
- **R6 Safety:** عدم دسترسی broker/order، بدون signal/financial advice؛ AI label، graceful failure، rate/cost limits و offline کامل در حالت disabled.
- **R7 Evals:** فقط synthetic data؛ اثبات redaction پیش از ساخت request.
- **R8 News digest:** وابسته به S4؛ خبر انتخابی با source links، اطلاعاتی و بدون trade recommendation.

### S — Sync and data services (connected, opt-in)
- **S1 E2E sync:** sync بین دستگاه‌های خود کاربر؛ ADR برای cloud storage در برابر self-hosted، conflict resolution و تست.
- **S2 Cloud backup:** backup رمزگذاری‌شده به Drive/Dropbox انتخابی کاربر.
- **S3 Calendar sync:** device/cloud opt-in با ADR و permission/conflict rules.
- **S4 Read-only market/news:** market data، economic calendar و news sources با نمایش Tehran time؛ هرگز ورودی order.
- **S5 Background refresh:** فقط WorkManager با retry/backoff و opt-in network.

### T — Other platforms (وابسته به S؛ ابتدا ADR)
- **T1 Architecture ADR:** Kotlin/Compose Multiplatform shared domain/data در برابر native clients؛ sync/backup contract.
- **T2 Shared extraction:** استخراج shared module بدون تغییر رفتار Android و با parity tests.
- **T3 Windows/macOS:** کلاینت‌ها؛ MT5 فقط report/history file import، بدون notification capture.
- **T4 iOS:** نیازمند Mac، Apple Developer و App Store review (Owner-only)؛ HealthKit و MT5 report files.
- **T5 Parity:** ماتریس قابلیت، privacy/permission docs و release process هر پلتفرم.

### U — Deferred ideas (هر مورد نیازمند تصمیم مالک و ADR مستقل)
Community/analysis sharing، billing/subscriptions، multi-broker connectors، on-device OCR (ML Kit/TFLite review)، Wear OS، FOREGROUND_SERVICE، WAKE_LOCK و Health Connect write access. USE_EXACT_ALARM مجاز نیست؛ SCHEDULE_EXACT_ALARM با fallback آشکار حفظ می‌شود.

## 12. Owner-only acceptance and release gates

Only these actions require owner direct access and must never be reported as completed by CI: (1) physical acceptance on Galaxy A53 (MT5 consent/revoke/restart, Health Connect, SAF, alarms/Doze/reboot, RTL/TalkBack/font scale and install/upgrade); (2) GitHub Settings verification/configuration, including rulesets, required checks, security settings, repository metadata, Pages and social preview. CI does not prove physical acceptance, production signing or store publication; those remain explicit release gates and cannot be inferred from a green build.
