# ممیزی ریشه‌ای کیفیت و خطاهای پروژه — 2026-12-06

## خلاصه اجرایی

این ممیزی نشان می‌دهد خطاهای تکرارشونده فقط ناشی از اشتباه در کدنویسی نیستند. پروژه هم‌زمان از چهار ضعف ساختاری رنج می‌برد: مسیرهای Build/Release ناهماهنگ، تست Native کم‌عمق، وابستگی بیرونی مستعد Rate Limit و فاصله زیاد بین پوسته فعلی و محصول Native مورد انتظار.

مبنای بررسی: شاخه `main` پس از ادغام CI stabilization، Commit `8f4f44b`. این سند ممیزی سورس و Workflow است؛ ادعای QA دستگاه واقعی ندارد.

## یافته‌ها بر اساس شدت

### P0 — تکمیل‌نشدن تجربه Native و نبود کنترل تغییرات

1. **صفحات اصلی هنوز Placeholder هستند.** در `AppNavigation.kt` هر شش مقصد با `DestinationPlaceholder` نمایش داده می‌شوند. Dashboard، Planner، Checklist، Trading، Reports و Settings هنوز صفحه عملیاتی نیستند.
2. **زیرساخت داده به UI وصل نشده است.** `NativeMainActivity` فقط Theme و `AppNavigation` را اجرا می‌کند؛ `TraderAppContainer`، Repositoryها و `AppSettingsRepository` هنوز به جریان UI تزریق نشده‌اند.
3. **Branch protection فعال نیست.** فهرست Branchهای GitHub مقدار `protected=false` را برای `main` نشان می‌دهد. خواندن endpoint مدیریتی از اتصال فعلی با 403 رد شد؛ فعال‌سازی باید توسط مالک مخزن انجام شود.
4. **سرویس MT5 در main بدون کنترل opt-in داده ذخیره می‌کرد.** در `MtListener.handle()` پس از فیلتر substring نام پکیج و الگوی متن، مستقیماً `add()` فراخوانی می‌شد؛ هیچ بررسی `autoJournalEnabled` انجام نمی‌شد. مقدار پیش‌فرض false در DataStore هم به سرویس متصل نبود و Native UI کنترل فعالی نداشت. بنابراین صرف فعال‌بودن Notification Listener سیستم می‌توانست اعلان‌های معاملاتی را در SharedPreferences صف کند.

### P1 — علت‌های مستقیم خطا و ضعف جلوگیری از Regression

5. **محدودیت Maven Central.** پس از ادغام PR #63، کامپایل Kotlin و KSP موفق بود، اما `testDebugUnitTest` هنگام دریافت `org.robolectric:nativeruntime-dist-compat:1.0.18` با HTTP 429 شکست خورد. این خطا از assertion یا کد برنامه نبود؛ وابستگی تست از مخزن بیرونی دانلود نشد.
6. **Toolchain بین CI و Release متفاوت بود.** CI از Wrapper نسخه 8.14.8 و Android SDK 36 استفاده می‌کرد، اما دو Workflow انتشار از Gradle نصب‌شده 8.13 و SDK 35 استفاده می‌کردند. این اختلاف می‌توانست انتشار را روی محیطی متفاوت از CI اجرا کند.
7. **فهرست تست‌ها بین Workflowها کپی شده و از هم واگرا شده بود.** CI و Preview ده Suite اجرا می‌کردند، ولی Release فقط شش Suite؛ بنابراین نسخه امضاشده الزاماً همان Regressionهای PR را اجرا نمی‌کرد.
8. **Android Lint در Gate اصلی اجرا نمی‌شد.** Workflow فقط Unit Test و assemble را اجرا می‌کرد؛ هشدارها و خطاهای Android Lint بخشی از شرط پذیرش نبودند.
9. **پوشش تست Native محدود بود.** روی main فقط دو فایل تست Kotlin با ۹ تست وجود داشت؛ تست Compose UI و پوشه `androidTest` وجود نداشت. تست‌های JavaScript قدیمی جای تست Native را نمی‌گیرند.
10. **تست اعتبارسنجی Domain کافی نبود.** مدل‌ها شرط‌های ورودی داشتند، اما برای بخش مهمی از invariantها تست مستقیم نداشتند. همچنین `TradeRecord` قبل از اصلاح فقط مثبت‌بودن SL/TP را بررسی می‌کرد و جهت آن‌ها را نسبت به BUY/SELL کنترل نمی‌کرد؛ `AppSettings` نیز timezone نامعتبر را می‌پذیرفت.

### P2 — نگهداری و قابلیت اطمینان تیمی

11. **تکثیر Branchها:** در Snapshot فعلی ۴۳ Branch شامل `main` و ۴۲ Branch غیر اصلی دیده شد. این عدد به‌تنهایی مجوز حذف نیست؛ Branchهای diverged باید با PR history و file diff جداگانه بررسی شوند.
12. **Issueهای باز و کارهای Native پراکنده‌اند.** ۱۶ Issue باز شامل موارد P0/P1 برای MT5، اعتبارسنجی معامله، Health Connect، UX و PWA وجود داشت. موارد Legacy وب نباید بدون تصمیم محصول دوباره وارد مسیر Native شوند.
13. **مستندات از وضعیت زنده عقب افتاده بودند.** `docs/STATUS.md` هنوز PR #63 را در انتظار CI نشان می‌داد، درحالی‌که ادغام شده بود. همچنین `docs/ARCHITECTURE.md` در توضیح Manifest مجوز INTERNET را ذکر می‌کرد، ولی Manifest فعلی چنین مجوزی ندارد.

## علت ریشه‌ای

| حوزه | علت | پیامد |
|---|---|---|
| کدنویسی/داده | Schema تولیدشده Room بدون Preflight قبلی وارد KSP شده بود | خطای Parse در KSP و شکست Build |
| هماهنگی ابزار | نسخه Gradle و Android SDK در Release با CI یکسان نبود | تفاوت محیط و شکست دیرهنگام انتشار |
| تست | تست‌های Native محدود و Android Lint خارج از Gate بود | خطاهای ورودی/رفتاری زود کشف نمی‌شدند |
| Workflow | دستورات تست در چند فایل کپی شده بودند | یک Workflow تست‌هایی را جا می‌انداخت |
| زیرساخت | دریافت مستقیم Maven Central با 429 محدود شد | شکست تست حتی بعد از کامپایل موفق |
| معماری محصول | UI، Container و Repository هنوز به هم متصل نشده‌اند | برنامه از نظر Runtime هنوز محصول قابل استفاده نیست |
| حاکمیت Git | main بدون Branch protection و Branchهای قدیمی زیاد | امکان ادغام تغییر ناپایدار و سردرگمی مبنای توسعه |
| مستندات | چند مرجع وضعیت به‌صورت مستقل به‌روزرسانی می‌شدند | وضعیت نادرست و handoff مبهم |

## اصلاحات آغازشده در شاخه SYS-01

- افزودن GCS Maven Central mirror پیش از Maven Central به‌عنوان مسیر اصلی دریافت، با Maven Central به‌عنوان fallback.
- ایجاد دو اسکریپت مشترک برای بررسی Syntax و اجرای هر ده Suite قدیمی JavaScript؛ Workflowها دیگر فهرست دستورات جداگانه ندارند.
- افزودن validator ایستا برای جلوگیری از drift در Android Workflowها: Wrapper 8.14.8، SDK 36، Room preflight و اسکریپت‌های مشترک باید در همه مسیرهای Android حفظ شوند.
- همسان‌سازی Release و Preview با Gradle Wrapper 8.14.8 و Android SDK 36.
- افزودن Room schema preflight به مسیرهای Release و Preview.
- غیرفعال‌کردن موقت `MtListener` در Manifest تا زمان پیاده‌سازی opt-in واقعی، Permission Center و مدیریت صف؛ افزودن تست ایستای Manifest برای جلوگیری از فعال‌سازی زودهنگام.
- افزودن `lintDebug` به CI اصلی و تست‌های Domain برای invariantهای مدل‌های Kotlin.
- به‌روزرسانی گزارش ریشه خطا و وضعیت پروژه.

## برنامه اصلاحات بعدی

**اقدام فوری ایمنی:** در SYS-01، سرویس `MtListener` با `android:enabled=false` در Manifest غیرفعال شده است. این یک محافظ موقت fail-closed است؛ فعال‌سازی مجدد فقط همراه با Settings Native، رضایت آگاهانه، وضعیت مجوز واقعی، dedupe پایدار، حفظ صف و تست‌های restart/queue مجاز است.

| اولویت | تسک | معیار پذیرش |
|---|---|---|
| P0 | NATIVE-03 — Welcome، Onboarding، Settings و Permission Center | جریان کاربر جدید/قدیمی، ذخیره تنظیمات، وضعیت مجوز و opt-in صریح با تست Compose UI |
| P0 | MT5 opt-in و Queue safety | اعلان‌های تکراری/مبهم حفظ شوند؛ هیچ رویدادی بدون رضایت کاربر فعال نشود؛ تست idempotency و restart |
| P1 | Native UI/Data integration | ViewModel/StateFlow، تزریق Container و اتصال واقعی صفحه‌ها به Repository؛ بدون Placeholder |
| P1 | پوشش تست Native | Domain، Repository/Room، Compose UI و مسیرهای permission/alarm با تست هدفمند |
| P1 | فعال‌سازی Branch protection | الزام CI موفق روی PR، جلوگیری از Push مستقیم به main و Require review متناسب با تک‌نفره بودن پروژه |
| P2 | Branch hygiene | مقایسه تازه هر Branch با main؛ حذف فقط Branchهای تأییدشده و بدون کار منحصربه‌فرد |
| P2 | پاک‌سازی مستندات | حذف ادعاهای کهنه و نگهداری یک handoff مرجع در STATUS/PLAN |

## موارد نیازمند مالک مخزن

- فعال‌سازی Branch protection در Settings → Branches یا Rulesets؛ اتصال فعلی مجوز Admin ندارد.
- افزودن Secretهای امضای Release فقط هنگام نیاز به انتشار امضاشده؛ هیچ Secret در مخزن یا چت قرار نگیرد.
- نصب APK و QA واقعی روی Samsung Galaxy A53؛ Build موفق جایگزین تست مجوزها، اعلان، آلارم، Doze و مصرف باتری نیست.
- اجرای پاک‌سازی Branchها فقط پس از Snapshot جدید و تأیید فایل‌به‌فایل؛ حذف انبوه ممنوع است.

## مرز این ممیزی

این سند خطاهای مشاهده‌شده و شکاف‌های قابل اثبات را از فرضیه‌ها جدا می‌کند. سبزشدن CI به معنی تکمیل قابلیت‌های محصول، امنیت کامل، انتشار امضاشده یا QA فیزیکی نیست.
