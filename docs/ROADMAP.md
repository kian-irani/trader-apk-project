# نقشه راه محصول

این سند نسخه‌ها و ترتیب تحویل محصول Native Android را خلاصه می‌کند. دامنه و معیارهای خروج در [MASTER_ROADMAP.md](MASTER_ROADMAP.md)، وظایف اجرایی در [PLAN.md](PLAN.md) و وضعیت قابل اثبات در [STATUS.md](STATUS.md) نگهداری می‌شوند.

## نقشه نسخه‌ها

| نسخه | تمرکز | خروجی مورد انتظار |
|---|---|---|
| v0.1 | Life Planner Foundation | داشبورد، برنامه روزانه/هفتگی، خواب/بیداری و یادآورها |
| v0.2 | Habit & Health | عادت‌ها، ورزش، آب، تغذیه، مطالعه و تمرکز |
| v0.3 | Personal Management | وظایف، رویدادها، تقویم و امور مالی شخصی |
| v0.4 | Trading Planner | سشن‌ها، چک‌لیست، ژورنال دستی و پایه مدیریت ریسک |
| v0.5 | MT5 Journal | دریافت اختیاری اعلان، صف بازبینی و واردسازی صریح معامله با تأیید کاربر |
| v0.6 | Analytics | گزارش زندگی، رفتار و عملکرد معاملاتی |
| v0.7 | Smart Assistant | پیشنهاد برنامه و خودکارسازی کنترل‌شده |
| v0.8 | Stability & Security | Backup/Restore، امنیت، دسترس‌پذیری و QA |
| v0.9 | Release Candidate | تست نهایی، مستندات و آماده‌سازی انتشار Native |
| v1.0 | Public Release | محصول پایدار، مستند و قابل انتشار |

این جدول هدف نسخه‌ها را نشان می‌دهد؛ ادغام کد یا CI سبز به‌تنهایی به معنی تکمیل نسخه یا انتشار APK نیست.

## وضعیت واقعی در ۹ دسامبر ۲۰۲۶ — آخرین main `32938b8938373530016a21cea237380b87365cca`

- **NATIVE-01 تا NATIVE-09:** در main ادغام شده‌اند.
- **NATIVE-09.5:** تست‌های Compose اعتبارسنجی معامله (خطای SL/TP جهت BUY/SELL، معامله باز با SL/TP خالی، و P/L بدون Exit) در PR #183 ادغام شده‌اند؛ Android CI روی main جدید موفق بوده است.
- **NATIVE-10:** دریافت اعلان MT5 با دو Gate رضایت، صف بازبینی، تاریخچه، dedupe و واردسازی تأییدشده پیاده‌سازی شده است؛ چرخه واقعی مجوز و payloadهای واقعی به Device QA نیاز دارند.
- **NATIVE-10.7/10.8:** تطبیق حساب MT5 در Repository و محدودکردن عملیات import در UI به DEAL در PRهای #214 و #216 ادغام شده‌اند.
- **NATIVE-10.9:** PR #219 فهرست Close candidateها را با guardهای کامل Repository هم‌راستا کرد و حالت exitPrice بدون closedAt را نیز در Repository محافظت می‌کند؛ PR #219 با merge SHA `32938b8938373530016a21cea237380b87365cca` ادغام شد؛ head نهایی `a0ff38ac88bc0585f98163ca80377654e91765a9`. تست Dialog ناپایدار با domain policy خالص و تست ماتریسی جایگزین شد؛ تمام Checkهای exact-head PASS هستند. Post-merge Android CI `48197569461` و CodeQL `48197569460` هر دو PASS شدند؛ تسک روی main کامل است.
- **NATIVE-10.6:** هستهٔ queue reliability در PR #186 پیاده‌سازی و در main ادغام شد: سقف ۵۰۰ Pending، dedupe پیش از ظرفیت، عدم حذف خودکار Pending، prune فقط history بازبینی‌شده و هشدار پایدار queue-full/storage failure. reconnect/replay، تکرار بلندمدت و Device QA هنوز باز است.
- **NATIVE-11:** Full Room + DataStore backup/restore، رمزگذاری و recovery journal پیاده‌سازی و تست خودکار شده‌اند؛ SAF و recovery فیزیکی روی دستگاه باید تأیید شوند.
- **NATIVE-12:** گزارش‌های Trading/Life/Wellness/Finance ادغام شده‌اند؛ صحت نهایی edge caseها، UX و Device QA باز است.
- **NATIVE-13:** ممیزی امنیت، TalkBack، RTL/LTR، font scale، عملکرد و QA دستگاه تکمیل نشده است.
- **NATIVE-13.1:** PR #220 تست‌های خودکار TalkBack semantics برای metric/status و fontScale=2.0 را به‌عنوان workstream مستقل اضافه کرده؛ PR #220 با merge SHA `8a32dd9a06e04ba82c5d6ee034f0e5f2d8a89b02` ادغام شد و تمام Checkهای exact-head موفق‌اند؛ post-merge CI و CodeQL PASS شده‌اند؛ Device QA همچنان لازم است.
- **NATIVE-14:** WebView Activity و JavaScript Bridge از Android runtime حذف شده‌اند؛ Gradle asset mirror قدیمی را از APK کنار می‌گذارد و CI این مرز را کنترل می‌کند. Legacy source هنوز در مخزن است و فقط برای ممیزی/تست تاریخی باقی می‌ماند.
- **NATIVE-15:** Workflow انتشار Debug Preview در PR #181 سخت‌سازی و ادغام شده است؛ آخرین Preview محدود `v0.7.0-preview.2` (Wellness-only، unsigned Debug) موجود است؛ RC و Preview جدید تا تکمیل Gateها مسدود است.
- **UX-00 تا UX-07:** به‌صورت برش‌های مستقل پیش می‌روند؛ هیچ‌کدام صرفاً با ادغام یک PR Done محسوب نمی‌شوند.

## اصول تحویل

1. مقصد محصول Native Android با Kotlin و Jetpack Compose است؛ قابلیت جدید روی WebView/PWA ساخته نمی‌شود.
2. داده‌ها Local-first و Offline-first می‌مانند؛ حساب آنلاین، Cloud Sync، رهگیری و ارسال داده به سرویس ثالث در MVP وجود ندارد.
3. دسترسی Notification Access اندروید و رضایت داخل برنامه دو شرط مستقل برای دریافت اعلان MT5 هستند؛ ثبت معامله نیازمند اقدام صریح کاربر است.
4. هیچ سفارش یا پوزیشن MT5 باز، بسته یا ویرایش نمی‌شود.
5. هر تغییر Schema به Migration، snapshot تولیدشده و تست حفظ داده نیاز دارد.
6. Build یا تست فقط وقتی PASS است که روی همان SHA اجرا و نتیجه آن تأیید شده باشد؛ اجرای در صف یا متعلق به SHA قدیمی موفق محسوب نمی‌شود.
7. انتشار Preview فقط از main تأییدشده و با برچسب Debug/Test انجام می‌شود؛ امضای تولیدی مسیر جداگانه دارد.

## دروازه‌های کیفیت

- **طراحی:** Compose، RTL، دسترس‌پذیری، حالت‌های خالی/خطا و مقیاس فونت.
- **داده:** اعتبارسنجی ورودی، سازگاری Schema، Backup/Restore و بازیابی خطا.
- **MT5:** رضایت قابل لغو، فیلتر منبع، idempotency، صف بازبینی و تست چرخه عمر Listener.
- **Android:** Alarm، Notification، Restart، محدودیت باتری و مجوزها روی دستگاه.
- **انتشار:** تست کامل روی SHA نهایی، SHA-256، Artifact و یادداشت تغییرات.
- **مستندات:** پس از هر فاز، PLAN، STATUS، FEATURES، MASTER_ROADMAP و اسناد متأثر همگام شوند.

## منابع اجرایی

- [وضعیت فعلی](STATUS.md)
- [برنامه اجرایی و چک‌لیست تسک‌ها](PLAN.md)
- [مستر رودمپ و معیارهای پذیرش](MASTER_ROADMAP.md)
- [فهرست قابلیت‌ها](FEATURES.md)
- [راهنمای معماری](ARCHITECTURE.md)
- [Build و تست](BUILD_AND_TEST.md)
