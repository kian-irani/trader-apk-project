> **وضعیت Native — 2026-12-08:** NATIVE-01 تا NATIVE-09 ادغام شده‌اند. NATIVE-10 شامل NotificationListenerService اختیاری، رضایت مستقل داخل برنامه و Android، فیلتر بسته‌های MT5، صف Room، بازبینی/ویرایش/حذف، تاریخچه و واردسازی صریح معامله باز یا خروج روی معامله انتخاب‌شده با تأیید کاربر است. PR #163 پاک‌سازی تأییدشدهٔ تاریخچه را اضافه کرده و نقص اسکرول صفحه ترید را رفع کرده است؛ اعلان‌های در انتظار بررسی حفظ می‌شوند. lifecycle و QA گوشی واقعی هنوز بازند. NATIVE-11 شامل snapshot تمام ۱۵ جدول Room و DataStore، رمزگذاری نسخه‌دار برای فایل پشتیبان خارجی، SAF import/export، پیش‌نمایش Restore، اتصال به Settings و AtomicFile recovery journal است؛ تست مهاجرت، خرابی/رمز اشتباه، process-death و مجموعه‌داده بزرگ پوشش داده شده‌اند؛ QA دستگاه باز است. NATIVE-12 شامل گزارش‌های Trading، Life، Wellness و Finance است؛ نرمال‌سازی حساب/ارز و QA نهایی بازند. NATIVE-13 امنیت/دسترس‌پذیری/کارایی در حال ممیزی است. NATIVE-14 WebView و JS bridge از Runtime حذف شده‌اند (PR #156)؛ smoke test دستگاه و parity audit باز است. NATIVE-15 release هنوز مسدود است.

> **وضعیت Native — 2026-12-08:** NATIVE-01 تا NATIVE-09 ادغام شده‌اند. NATIVE-10 شامل NotificationListenerService اختیاری، رضایت مستقل داخل برنامه، فیلتر بسته‌های MT4/MT5، صف Room، بازبینی/ویرایش/حذف، تاریخچه و واردسازی صریح معامله باز یا خروج روی معامله انتخاب‌شده با تأیید کاربر است؛ پاک‌سازی تاریخچه بررسی‌شده در PR #157 در حال بررسی CI است. lifecycle و QA گوشی واقعی هنوز بازند. NATIVE-11 شامل snapshot تمام ۱۵ جدول Room و DataStore، رمزگذاری نسخه‌دار برای فایل پشتیبان خارجی، SAF import/export، پیش‌نمایش Restore، اتصال به Settings و AtomicFile recovery journal است؛ تست مهاجرت، خرابی/رمز اشتباه، process-death و مجموعه‌داده بزرگ پوشش داده شده‌اند؛ QA دستگاه باز است. NATIVE-12 شامل گزارش‌های Trading، Life، Wellness و Finance است؛ نرمال‌سازی حساب/ارز و QA نهایی بازند. NATIVE-13 امنیت/دسترس‌پذیری/کارایی در حال ممیزی است. NATIVE-14 WebView و JS bridge از Runtime حذف شده‌اند (PR #156)؛ smoke test دستگاه و parity audit باز است. NATIVE-15 release هنوز مسدود است.

## تفسیر وضعیت با هدف Native — 2026-12-06

قابلیت‌های موجود در WebView/JavaScript صرفاً نمونه یا منطق فعلی هستند و تحویل Native محسوب نمی‌شوند. مقصد همه قابلیت‌ها Native Android است؛ WebView/PWA خارج از مسیر اصلی‌اند. کاربر فعال/داده عملیاتی وجود ندارد، پس migration از storage آزمایشی WebView لازم نیست. هر ماژول فقط پس از پیاده‌سازی و تست واقعی Native به وضعیت «موجود» تغییر می‌کند.


این فهرست بین وضعیت فعلی کد و هدف محصول تمایز می‌گذارد. وجود یک عنوان در این سند به‌معنای کامل‌بودن یا تست‌شدن آن قابلیت نیست.

راهنمای وضعیت:
- **موجود در کد:** ردپای قابلیت در فایل‌های فعلی دیده شده است؛ کیفیت و پوشش تست جداگانه بررسی می‌شود.
- **نیازمند ممیزی:** بخشی از قابلیت دیده شده اما رفتار کامل یا محدودیت‌ها باید بررسی شوند.
- **برنامه‌ریزی‌شده:** در چشم‌انداز محصول قرار دارد و هنوز نباید موجود فرض شود.

## هسته و زیرساخت

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| پوسته Android فعلی | Native-only runtime | NativeMainActivity تنها launcher است؛ MainActivity، JavaScript bridge و asset mirror از APK/runtime حذف شده‌اند (PR #156) |
| پل JavaScript/Java | موجود؛ Legacy | در معماری نهایی حذف می‌شود |
| ذخیره‌سازی محلی | موجود در کد | ساختار و مهاجرت داده نیازمند ممیزی |
| پشتیبان و بازیابی | Native پیاده‌سازی‌شده؛ QA دستگاه باز | Snapshot تمام ۱۵ جدول Room و DataStore reminders، فایل خارجی رمزگذاری‌شده، SAF export/import، preview/confirmation، Settings و AtomicFile recovery؛ تست مهاجرت/خرابی/رمز اشتباه/process-death و داده بزرگ ادغام شده‌اند |
| رابط ماژولار | برنامه‌ریزی‌شده | ابتدا نقشه‌برداری، سپس استخراج تدریجی |

## زندگی روزمره

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| برنامه روز و چک‌لیست | موجود در کد | رفتار فعلی ثبت و ارزیابی شود |
| روتین و یادآورها | موجود در کد | پایداری آلارم روی دستگاه واقعی بررسی شود |
| برنامه هفتگی | Native پیاده‌سازی‌شده؛ Device QA باز | Planner از تکرار هفتگی، انتخاب بازه و وضعیت روزانه پشتیبانی می‌کند |
| خواب و بیداری | Native پیاده‌سازی‌شده؛ Device QA باز | Health Connect فقط‌خواندنی با رضایت READ_SLEEP، واردسازی محلی و یادآورهای Native؛ بدون فرم ثبت خواب دستی |
| عادت‌ها با ثبت انجام/رد/تعویق | Native پیاده‌سازی‌شده؛ Device QA باز | ایجاد/ویرایش، هدف و واحد قابل تنظیم، ثبت روزانه، بایگانی/فعال‌سازی مجدد و تاریخچه Room |
| ورزش و تحرک | Native پیاده‌سازی‌شده؛ Device QA و یادآور اختصاصی تمرین باز | برنامه تمرین، ویرایش/فعال‌سازی/حذف امن، جلسه و ست، تاریخچه، Room v2 و Wellness Backup codec؛ PR #71 و #73 مسیرهای حذف/ویرایش را تکمیل می‌کنند |
| مطالعه و یادگیری | Focus session موجود؛ کتابخانه مطالعه برنامه‌ریزی‌شده | شروع/پایان جلسه تمرکز، موضوع/هدف، تاریخچه و شمارنده وقفه؛ کتابخانه، هدف صفحات و Pomodoro کامل هنوز پیاده‌سازی نشده‌اند |
| آب و تغذیه | Native پیاده‌سازی‌شده؛ بدون توصیه پزشکی | ثبت و ویرایش/حذف آب؛ ثبت و ویرایش/حذف وعده با کالری/درشت‌مغذی اختیاری؛ هیچ مقدار یا هدفی تخمین زده نمی‌شود |
| وظایف و رویدادها | Native پیاده‌سازی‌شده؛ Device QA باز | NATIVE-08 در PR #74 ادغام شده است |
| هزینه‌های شخصی | Native پیاده‌سازی‌شده؛ Device QA باز | ثبت امور مالی شخصی در NATIVE-08 ادغام شده است |

## ترید و MT5

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| دریافت اعلان MT5 در Android Native | پیاده‌سازی‌شده؛ opt-in و fail-closed | NotificationListenerService با رضایت مستقل داخل برنامه و Android؛ فعال‌سازی فقط با اقدام کاربر و بدون اجرای سفارش |
| فیلتر اعلان MT5 | Native پیاده‌سازی‌شده؛ قالب‌های واقعی نیازمند QA | فیلتر دقیق بستهٔ MetaTrader، parser ساختاریافته، deduplication و نگهداری محدود در Room؛ قالب‌های واقعی روی دستگاه باید بررسی شوند |
| پارسر اعلان MT5 | Native پیاده‌سازی‌شده؛ قالب‌های واقعی نیازمند QA | Parser ساختاریافته برای eventهای پشتیبانی‌شده، validation و deduplication؛ پیام‌های مبهم به صف بررسی می‌روند |
| ژورنال معاملات Native | پیاده‌سازی‌شده در NATIVE-09 | ثبت دستی، ویرایش/حذف، معیارهای R و تست‌های Domain/Compose؛ تطبیق خودکار MT5 در NATIVE-10 است |
| پاک‌سازی تاریخچه اعلان‌های بررسی‌شده | Native پیاده‌سازی‌شده در PR #163 | تأیید صریح پیش از حذف؛ فقط رویدادهای بررسی‌شده حذف می‌شوند و اعلان‌های در انتظار حفظ می‌شوند |
| محاسبه R | Native پیاده‌سازی‌شده؛ تحلیل جامع باز | معیارهای R و اعتبارسنجی جهت SL/TP موجود است؛ گزارش‌های جامع NATIVE-12 هستند |
| تصاویر و خروجی CSV | موجود در کد | آزمون رفت و برگشت داده لازم است |
| برنامه جلسات بازار | موجود در کد | زمان‌ها و تغییر منطقه زمانی ممیزی شوند |
| چک‌لیست معامله Native | پیاده‌سازی‌شده در NATIVE-09 | چک‌لیست پایدار در notes معامله ذخیره می‌شود؛ QA دستگاه باز است |
| برنامه‌ریزی ریسک Native | پایه پیاده‌سازی‌شده | اعتبارسنجی جهت SL/TP موجود است؛ position sizing و ریسک پولی تا ورود موجودی و contract metadata غیرفعال می‌ماند |
| واردسازی رویدادهای MT5 | Native پیاده‌سازی‌شده با تأیید کاربر | ثبت معامله باز یا خروج روی معاملهٔ انتخاب‌شده؛ رویداد مبهم خودکار به معامله متصل نمی‌شود؛ خروج جزئی/netting نیازمند QA بروکر است |
| اجرای خودکار سفارش | خارج از محدوده | برنامه نباید معامله را باز/بسته/ویرایش کند |

| Manifest و Service Worker برای PWA | در کد ارجاع شده اما فایل‌ها موجود نیستند | index.html به manifest.webmanifest و sw.js اشاره می‌کند؛ در PHASE 23 باید اضافه و تست شوند |

## گزارش و کیفیت

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| آمار ژورنال | موجود در کد | تعریف شاخص و صحت فرمول بررسی شود |
| گزارش هفتگی عادت‌ها | برنامه‌ریزی‌شده | پس از MVP زندگی روزمره |
| تحلیل رفتار معاملاتی | برنامه‌ریزی‌شده | مبتنی بر داده معتبر و قابل توضیح |
| Habit Tracker | موجود در کد | PHASE 06 تحویل شد؛ مدل دودویی/مقداری، ثبت روزانه، Streak، روند ۷/۳۰روزه، یادآوری و Backup؛ تست‌های واحد و Debug APK موفق |
| ثبت خواب و بیداری | موجود در کد | ثبت شروع/بیداری، محاسبه خواب شبانه، کیفیت خوداظهاری، اصلاح دستی، خلاصه هفتگی و یادآوری قابل تنظیم؛ Snooze و QA دستگاه باقی است |
| فعالیت‌های تکرارشونده | موجود در کد | CRUD، دسته‌بندی، روزهای تکرار، ساعت/مدت، اولویت، یادآوری، وضعیت‌های روزانه، نمای هفتگی، تعویق یک‌روزه با Alarm یک‌باره، چک‌لیست و Backup؛ Snooze اعلان در PHASE 20 |
| خلاصه داشبورد روزانه | پایه موجود در کد | تاریخ تهران، فعالیت بعدی، خواب برنامه‌ریزی‌شده، تعداد فعالیت و وضعیت سشن؛ اتصال داده‌های سلامت/مالی/عادت‌ها در فازهای بعد |
| طراحی بصری یکپارچه | موجود در کد | تم تاریک Navy/Teal، پنج مقصد اصلی، زیرصفحه‌ها، تاریخ تهران و کارت‌های داشبورد؛ QA بصری دستگاه در PHASE 24 |
| تست رگرسیون UI و Native | نیازمند ممیزی | پوشش تست فعلی محدود است |
| CI و Release | تکمیل‌شده برای PHASE 26 | PR #18 تا #21 ادغام؛ JavaScript/Debug/CodeQL/actionlint سبز روی main؛ Previewهای `v0.26.0-preview.1` و `.2` منتشر؛ Production Release همچنان دستی و نیازمند Secret امضا |

## قاعده به‌روزرسانی

پس از هر تغییر مهم، وضعیت قابلیت، مسیر کد، تست مرتبط و محدودیت شناخته‌شده در همین سند اصلاح شود.


## زیرساخت توسعه و انتشار

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| JavaScript CI | موجود و سبز روی main | بررسی Syntax و ۱۰ مجموعه تست Node در main؛ PR #42 مجموعه trade.js را اضافه کرده و به ۱۱ مجموعه می‌رساند |
| Android Debug CI | موجود و سبز روی main | اجرا روی Push و Pull Request، مستقل از Secret امضا |
| Signed Production Release | موجود؛ اجرای دستی | نیازمند Secretهای امن و معتبر Keystore |
| Phase Preview Release | سه انتشار موفق | `v0.26.0-preview.1`، `v0.26.0-preview.2` و `v0.7.0-preview.1`؛ آخرین انتشار به‌ترتیب زمان انتشار، Preview قدیمی Hybrid است: run `47593235668`، source `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`، artifact `15963113462`، SHA-256 `5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a` |
| GitHub agent skill | موجود در مخزن | `.github/skills/github-project-phase-delivery/SKILL.md` |


| Static HTML/CSS validation | پیاده‌سازی و CI سبز | `tests/static-assets.js`؛ توازن تگ‌ها، IDهای تکراری و CSS braces |
| GitHub Actions lint | CI سبز | actionlint در JavaScript workflow تمام YAMLهای workflow را lint می‌کند |
| CodeQL | CI سبز | Java/Kotlin و JavaScript/TypeScript؛ جزئیات alert باید در Security tab بازبینی شوند |
| Dependency Review | محدودیت مستند | GitHub Dependency Graph برای این مخزن فعال/پشتیبانی‌شده نیست؛ با اضافه‌شدن dependency بازبینی شود |
| Progress reporting policy | ثبت‌شده در Plan و Agent Skill | گزارش پس از هر ۳ تسک و پایان فاز؛ بازبینی مداوم Plan و ثبت بدهی فنی |


## وضعیت Native Android روی main — 2026-12-06

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| Gradle Wrapper و Toolchain | موجود در main | Gradle 8.14.8 با checksum؛ AGP 8.13.0؛ Kotlin/Compose 2.3.0؛ SDK 36 |
| Native Compose entry Activity | Native-only | `NativeMainActivity` تنها Activity ورودی محصول است؛ WebView Activity حذف شده است |
| RTL Theme و Typography tokens | foundation موجود | RTL صریح و dark Material 3 color scheme؛ FontFamily.SansSerif با fallback سیستم؛ فونت اختصاصی هنوز bundle نشده |
| Navigation | shell موجود | پنج مقصد اصلی + Settings؛ route metadata با سه JUnit test پوشش داده شده |
| صفحات اصلی محصول | Native پیاده‌سازی جزئی | Onboarding/Settings/Permission Center، Today/Planner/Checklist، Life/Sleep/Habits و Wellness/Focus در Compose فعال‌اند؛ Trading و Reports هنوز placeholder هستند |
| Data layer (Room/DataStore) | Native پیاده‌سازی‌شده | Room schema v4 شامل planner، sleep، habits، workouts، hydration، nutrition، focus، calendar، finance و MT5 inbox؛ migration chain v1→v4 تست دارد؛ DataStore برای settings/reminders |
| حذف WebView و assets قدیمی | انجام‌شده؛ smoke QA باز | PR #156؛ Activity/bridge و asset packaging از APK/runtime حذف شده‌اند؛ device smoke و parity audit باقی است |
| PR #42 و #23 | بسته، ادغام‌نشده | هیچ‌کدام مقصد ادغام نیستند؛ منطق مستقل فقط پس از بازبینی و تست منتقل می‌شود |

**شواهد:** main SHA `5f3acf386899b70026a7c97382febf2996d2d2aa`. Android Debug + JUnit run `47667015833` PASS؛ JavaScript Tests `47667015818` PASS؛ CodeQL `47667015815` PASS برای هر دو زبان. Device QA انجام نشده است.

## توسعه و نگهداری پروژه

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| بازیابی کارهای طولانی پس از قطع نشست (RTEP) | سیاست مستندشده | Checkpoint در Plan، Commitهای اتمیک، handoff دقیق و گزارش کوتاه؛ تضمین‌کننده رفع Crash خود اپ ChatGPT نیست |
| فهرست مهارت‌های مخزن | ممیزی‌شده | تنها Skill تأییدشده: `.github/skills/github-project-phase-delivery/SKILL.md`; کشف Skillهای جدید در شروع نشست الزامی است |


## Backlog قابلیت‌های Native

| حوزه | وضعیت Native | Task |
|---|---|---|
| Foundation و Design System | تکمیل‌شده در main | NATIVE-02؛ سه JUnit route test و CI موفق |
| Domain، Room، DataStore و Repository | تکمیل‌شده در main | NATIVE-04؛ schema v1 و Repository tests تأیید شده‌اند |
| Onboarding، Settings، Permission Center | پیاده‌سازی‌شده؛ CI سبز | NATIVE-03؛ PR #66 merged؛ Device QA هنوز pending |
| Dashboard، Planner، Calendar و Checklist | ادغام‌شده در main | NATIVE-05؛ Compose، Room repository و exact-head/post-merge CI؛ Device QA باقی است |
| Routine، Sleep، Habits و Reminder Engine | ادغام‌شده در main | NATIVE-06؛ Health Connect opt-in، DataStore reminders، AlarmManager و چرخه Done/Skip/Snooze؛ Device QA باقی است |
| Fitness، آب/تغذیه، Study/Focus | Native پیاده‌سازی‌شده؛ Device QA و چند توسعه تکمیلی باز | NATIVE-07؛ Room v2، Repository، Compose UI، migration/backup tests، workout CRUD، hydration/nutrition edit/delete و focus history؛ exact-head CI موفق؛ بدون ادعای Device QA |
| Tasks، Events و Finance | Native پیاده‌سازی‌شده | NATIVE-08 در PR #74 ادغام شده است |
| Trading Journal، Checklist و R metrics | Native پیاده‌سازی‌شده | NATIVE-09 در PR #75 ادغام شده است؛ گزارش‌ها در NATIVE-12 باز هستند |
| MT5 Listener فقط‌خواندنی | Native پیاده‌سازی‌شده؛ opt-in و fail-closed | رضایت داخل برنامه و Notification Access مستقل، deduplication، review/edit/discard و import تأییدشده؛ lifecycle و retention QA باز است |
| Backup/Restore و Import/Export | Native پیاده‌سازی‌شده؛ QA دستگاه باز | NATIVE-11؛ snapshot تمام Room/DataStore، فایل خارجی رمزگذاری‌شده، SAF، preview/confirmation، Settings و AtomicFile recovery؛ automated tests include 1,500 trades + 300 reminders |
| Reports و Weekly Review | برنامه‌ریزی‌شده | NATIVE-12 |
| Security، Accessibility، Performance و QA | برنامه‌ریزی‌شده | NATIVE-13 |
| حذف WebView از Runtime | انجام‌شده؛ smoke QA باز | PR #156؛ WebView Activity/bridge و asset packaging حذف شده‌اند؛ device smoke و parity audit باقی است |
| Native Preview/Release Candidate | برنامه‌ریزی‌شده | NATIVE-15 |


## Historical NATIVE-04 implementation checkpoint — superseded

Domain models now cover planner tasks and daily states, sleep records, habits and daily logs, app preferences and read-only trade journal records. Room v1 defines indexed tables and cascading foreign keys for planner status and habit logs. DataStore persists onboarding, timezone, locale, theme, primary symbol, broker offset, enabled modules, auto-journal and notification preferences.

This checkpoint predates the merged Native foundation and is retained for audit history only. NATIVE-04 is Done; current Room schema is v2 and current Native UI status is recorded in the table above.


## NATIVE-04 — delivered data foundation

The initial Native persistence boundary is merged into main and validated by PR and post-merge CI. It covers planner tasks/daily status, sleep records, habits/daily logs, trade records and app settings. Room schema v1 is checked in; DataStore holds onboarding and app preferences. This is infrastructure, not a claim that the corresponding end-user screens are complete.

**Still pending:** NATIVE-05 Today/Planner/Checklist screens; NATIVE-06 sleep/habits; NATIVE-09 trading journal UI; physical-device QA.


## NATIVE-05 — Native dashboard, planner and checklist

PR #68 is merged. Today dashboard, Planner and Checklist run in Jetpack Compose, backed by PlannerRepository and Room v1. The domain scheduling layer handles one-off and weekly tasks, start-date boundaries, daily progress and next-action selection. Planner supports task create/edit/delete, weekly navigation/date picker, optional time/duration/priority and recurrence. Checklist persists per-date status. Exact-head and post-merge CI passed; physical-device QA remains pending.

## Native UX and trading-report integration update — 2026-12-08

### Trade account and P/L currency — PR #165

Trade records now support a non-sensitive local account alias and an explicit nullable ISO-4217 P/L currency. Room migration v4→v5 is additive and the generated v5 schema is committed. Backup serialization preserves both new fields and null legacy values. MT5 import maps only explicit currency metadata; report groups are separated by account and currency. Financial records with unknown account/currency are isolated rather than combined, and unverified monetary totals display as unavailable instead of zero. Exact-head Android CI, schema, CodeQL, dependency, documentation and artwork checks passed; post-merge main CI/CodeQL and physical-device acceptance remain.

### Searchable Settings — PR #170

Native Settings now includes bilingual Persian/English search. Search normalizes whitespace and Persian ZWNJ, filters existing settings groups without changing saved preferences and displays an explicit no-results state. Functional and Compose regression tests cover normalization, filtering, empty results and preservation of state. Typed settings schema and complete module dependency/hide-not-delete behavior remain open UX-02 acceptance items.

### Planner and Today accessibility regression — PR #171

Automated Compose/Robolectric tests verify RTL direction and reachability of Planner/Today timeline and primary actions at large font scales. Timeline items expose a complete screen-reader announcement. This improves automated coverage but does not replace manual TalkBack, device-size, performance or physical-device testing.

### UX-01 design-system foundation — PR #169 merged

A separate open PR adds semantic Light/Dark/AMOLED roles, typography roles using the local Vazirmatn family, shared shape/spacing/motion tokens, reusable Compose components and an internal gallery. The dedicated Roborazzi baseline workflow committed and verified the updated onboarding screenshot; exact-head Android CI, CodeQL, dependency review, documentation links and artwork export passed. Full feature-screen theme migration and visual review remain open.
