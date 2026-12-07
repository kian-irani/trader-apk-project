# فهرست قابلیت‌ها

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
| پوسته Android فعلی | Native shell + Legacy transition | NativeMainActivity launcher است؛ MainActivity قدیمی WebView فقط کد انتقالی و non-exported است |
| پل JavaScript/Java | موجود؛ Legacy | در معماری نهایی حذف می‌شود |
| ذخیره‌سازی محلی | موجود در کد | ساختار و مهاجرت داده نیازمند ممیزی |
| پشتیبان و بازیابی | موجود در کد؛ CI سبز | Backup نسخه‌بندی‌شده، allowlist، validation، حفظ داده ورزش در legacy backup، Import اتمیک، journal، rollback و recovery؛ QA واقعی Restore روی گوشی باز است |
| رابط ماژولار | برنامه‌ریزی‌شده | ابتدا نقشه‌برداری، سپس استخراج تدریجی |

## زندگی روزمره

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| برنامه روز و چک‌لیست | موجود در کد | رفتار فعلی ثبت و ارزیابی شود |
| روتین و یادآورها | موجود در کد | پایداری آلارم روی دستگاه واقعی بررسی شود |
| برنامه هفتگی | نیازمند ممیزی | تکرارها و ویرایش برنامه تست شوند |
| خواب و بیداری | برنامه‌ریزی‌شده | قابل تنظیم و بدون فرض انجام خودکار |
| عادت‌ها با ثبت انجام/رد/تعویق | برنامه‌ریزی‌شده | چرخه کامل اقدام |
| ورزش و تحرک | موجود در کد؛ توسعه تکمیلی باز | کاتالوگ، برنامه هفتگی، ثبت قدرتی/هوازی، تاریخچه، storage نسخه‌بندی‌شده و Backup/Restore در PR #39 ادغام شده‌اند؛ یادآور تمرین و Device QA باز است |
| مطالعه و یادگیری | برنامه‌ریزی‌شده | هدف و زمان واقعی |
| آب و تغذیه | برنامه‌ریزی‌شده | یادآوری و ثبت اختیاری، بدون ادعای پزشکی |
| وظایف و رویدادها | برنامه‌ریزی‌شده | تاریخ، اولویت و یادآور |
| هزینه‌های شخصی | برنامه‌ریزی‌شده | ثبت و مرور دوره‌ای |

## ترید و MT5

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| دریافت اعلان MT5 | موجود در کد | نیازمند مجوز Notification Listener |
| فیلتر اعلان‌های معاملاتی | موجود در کد | در `MtListener` |
| پارسر اعلان | موجود در کد | `mt.js` و `tests/mt.js` |
| ژورنال معاملات | موجود در کد | سناریوهای ورود/خروج و اصلاح تست شوند |
| محاسبه R و آمار | نیازمند ممیزی | صحت محاسبات و داده ناقص بررسی شود |
| تصاویر و خروجی CSV | موجود در کد | آزمون رفت و برگشت داده لازم است |
| برنامه جلسات بازار | موجود در کد | زمان‌ها و تغییر منطقه زمانی ممیزی شوند |
| چک‌لیست معامله | موجود در کد | معیارهای تکمیل و تجربه کاربری بررسی شود |
| قوانین ریسک قابل تنظیم | نیازمند ممیزی | هیچ مقدار پیش‌فرض بدون تأیید قطعی نشود |
| تطبیق خودکار رویدادهای MT5 | نیازمند ممیزی | خروج جزئی، netting و قالب بروکر تست شوند |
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
| Native Compose entry Activity | موجود در main | `NativeMainActivity` launcher است؛ Activity قدیمی WebView non-exported باقی مانده |
| RTL Theme و Typography tokens | foundation موجود | RTL صریح و dark Material 3 color scheme؛ FontFamily.SansSerif با fallback سیستم؛ فونت اختصاصی هنوز bundle نشده |
| Navigation | shell موجود | پنج مقصد اصلی + Settings؛ route metadata با سه JUnit test پوشش داده شده |
| صفحات اصلی محصول | جزئی | Onboarding/Settings/Permission Center در NATIVE-03 پیاده‌سازی و merge شده‌اند؛ Today/Planner/Checklist/Trading/Reports هنوز placeholder هستند |
| Data layer (Room/DataStore) | پیاده‌سازی و بخشی متصل | NATIVE-04 Done؛ Onboarding/Settings به DataStore متصل‌اند؛ PlannerRepository و Room v1 برای NATIVE-05 آماده‌اند |
| حذف WebView و assets قدیمی | برنامه‌ریزی‌شده | NATIVE-14؛ تا تکمیل جایگزین‌های Native حذف نمی‌شوند |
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
| Dashboard، Planner، Calendar و Checklist | پیاده‌سازی شده؛ PR #68 | NATIVE-05؛ exact code-head CI سبز؛ merge/main و device QA pending |
| Routine، Sleep، Habits و Reminder Engine | برنامه‌ریزی‌شده | NATIVE-06 |
| Fitness، آب/تغذیه، Study/Focus | برنامه‌ریزی‌شده | NATIVE-07 |
| Tasks، Events و Finance | برنامه‌ریزی‌شده | NATIVE-08 |
| Trading، Risk و Journal | برنامه‌ریزی‌شده | NATIVE-09 |
| MT5 Listener فقط‌خواندنی | برنامه‌ریزی‌شده؛ منطق قبلی نیازمند ممیزی | NATIVE-10 |
| Backup/Restore و Import/Export | برنامه‌ریزی‌شده | NATIVE-11 |
| Reports و Weekly Review | برنامه‌ریزی‌شده | NATIVE-12 |
| Security، Accessibility، Performance و QA | برنامه‌ریزی‌شده | NATIVE-13 |
| حذف WebView از Runtime | برنامه‌ریزی‌شده | NATIVE-14 |
| Native Preview/Release Candidate | برنامه‌ریزی‌شده | NATIVE-15 |


## NATIVE-04 implementation checkpoint — pending validation

Domain models now cover planner tasks and daily states, sleep records, habits and daily logs, app preferences and read-only trade journal records. Room v1 defines indexed tables and cascading foreign keys for planner status and habit logs. DataStore persists onboarding, timezone, locale, theme, primary symbol, broker offset, enabled modules, auto-journal and notification preferences.

This is an implementation checkpoint on native/native-04-data-layer, not a released feature claim. Exact-head Android/JUnit CI and the generated Room schema JSON must pass/be committed before NATIVE-04 is marked Done. The UI remains placeholder until NATIVE-03/05/06/09.


## NATIVE-04 — delivered data foundation

The initial Native persistence boundary is merged into main and validated by PR and post-merge CI. It covers planner tasks/daily status, sleep records, habits/daily logs, trade records and app settings. Room schema v1 is checked in; DataStore holds onboarding and app preferences. This is infrastructure, not a claim that the corresponding end-user screens are complete.

**Still pending:** NATIVE-05 Today/Planner/Checklist screens; NATIVE-06 sleep/habits; NATIVE-09 trading journal UI; physical-device QA.


## NATIVE-05 — Native dashboard, planner and checklist

PR #68 implements the Today dashboard, Planner and Checklist in Jetpack Compose. The domain scheduling layer handles one-off and weekly tasks, start-date boundaries, daily progress and next-action selection. Planner supports task create/edit/delete, weekly navigation/date picker, optional time/duration/priority and recurrence. Checklist persists per-date status through PlannerRepository. Exact code-head Android tests, Compose UI tests, Android lint, Debug APK and legacy/workflow checks passed on run 47685873245. Physical-device QA and main merge verification remain pending.
