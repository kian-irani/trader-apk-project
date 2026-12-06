# فهرست قابلیت‌ها

این فهرست بین وضعیت فعلی کد و هدف محصول تمایز می‌گذارد. وجود یک عنوان در این سند به‌معنای کامل‌بودن یا تست‌شدن آن قابلیت نیست.

راهنمای وضعیت:
- **موجود در کد:** ردپای قابلیت در فایل‌های فعلی دیده شده است؛ کیفیت و پوشش تست جداگانه بررسی می‌شود.
- **نیازمند ممیزی:** بخشی از قابلیت دیده شده اما رفتار کامل یا محدودیت‌ها باید بررسی شوند.
- **برنامه‌ریزی‌شده:** در چشم‌انداز محصول قرار دارد و هنوز نباید موجود فرض شود.

## هسته و زیرساخت

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| پوسته Android و WebView | موجود در کد | `MainActivity` |
| پل JavaScript/Java | موجود در کد | باید مرز امنیتی آن بررسی شود |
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
| JavaScript CI | موجود و سبز روی main | بررسی نحوی و شش مجموعه تست Node |
| Android Debug CI | موجود و سبز روی main | اجرا روی Push و Pull Request، مستقل از Secret امضا |
| Signed Production Release | موجود؛ اجرای دستی | نیازمند Secretهای امن و معتبر Keystore |
| Phase Preview Release | دو انتشار موفق | `v0.26.0-preview.1` و `v0.26.0-preview.2`؛ APK Debug بدون امضای Production، Tag نسخه‌بندی‌شده، SHA-256 و GitHub Prerelease |
| GitHub agent skill | موجود در مخزن | `.github/skills/github-project-phase-delivery/SKILL.md` |


| Static HTML/CSS validation | پیاده‌سازی و CI سبز | `tests/static-assets.js`؛ توازن تگ‌ها، IDهای تکراری و CSS braces |
| GitHub Actions lint | CI سبز | actionlint در JavaScript workflow تمام YAMLهای workflow را lint می‌کند |
| CodeQL | CI سبز | Java/Kotlin و JavaScript/TypeScript؛ جزئیات alert باید در Security tab بازبینی شوند |
| Dependency Review | محدودیت مستند | GitHub Dependency Graph برای این مخزن فعال/پشتیبانی‌شده نیست؛ با اضافه‌شدن dependency بازبینی شود |
| Progress reporting policy | ثبت‌شده در Plan و Agent Skill | گزارش پس از هر ۳ تسک و پایان فاز؛ بازبینی مداوم Plan و ثبت بدهی فنی |


## Native-first Android UX — PR #42 (در حال بازبینی)

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| پوسته Native و Bottom Navigation پنج‌مقصدی | پیاده‌سازی در PR باز | Toolbar و ناوبری بومی با RTL و آیکن‌های ترسیمی؛ هنوز در main ادغام نشده |
| داشبوردهای خلاصه Native | پیاده‌سازی در PR باز | Home، Planner، Checklist، Trading و Reports؛ جزئیات CRUD و برخی صفحات ثانویه همچنان WebView هستند |
| تکمیل Planner/Checklist از Native | پیاده‌سازی در PR باز | از مسیر persistence فعلی استفاده می‌کند و در شکست write باید rollback شود |
| ثبت دستی ژورنال Native | پیاده‌سازی در PR باز | فقط ثبت دستی؛ هیچ سفارش یا پوزیشن MT5 را تغییر نمی‌دهد |
| parser ارقام فارسی/عربی | پیاده‌سازی و تست CI سبز روی SHA کد/تست | تست JUnit و تست ایستای رگرسیون navigation موجود است |
| Device QA | باز | نصب/ارتقا، حفظ داده، RTL، Back/Bottom navigation و تعامل فرم باید روی گوشی واقعی بررسی شوند |

PR #42 هنوز Open و merge نشده است. CI سبز به کد/تست SHA `75f2c092f91f63f2e9dd650d6aa5f6b5d29f8e8f` تعلق دارد؛ تغییرات مستنداتی بعدی CI مستقل ندارند. این قابلیت‌ها تا ادغام PR و QA، جزو نسخه منتشرشده محسوب نمی‌شوند.


## New requested capabilities — planned

| Capability | Status | Tracking |
|---|---|---|
| First-run welcome and resumable setup wizard | Implemented in open PR #42 | Three steps, resumable, skip/edit, existing installs preserved; device QA pending |
| Dedicated Settings screen and permission center | Implemented in open PR #42 | Native Android dashboard; HTML fallback for Web/PWA; device QA pending |
| MT5 auto-journal control discoverable in Settings | Implemented in open PR #42 | Separate Notification Listener permission and Auto Journal switch; device QA pending |
| Health Connect sleep-session import | Implemented in open PR #42 | READ_SLEEP only; 30-day import and opt-in foreground auto-sync; device QA pending |

Health Connect must be optional and read-only for sleep. Imported sessions require provenance and deduplication; sleep quality/notes remain self-reported. Permission denied/provider unavailable must not break manual sleep logging.


## Latest implementation status — 2026-12-06

| Feature | Status | Notes |
|---|---|---|
| First-run welcome wizard | Implemented in open PR #42 | Three steps, resumable, skip/edit, existing installs preserved |
| Dedicated Settings destination | Implemented in open PR #42 | NativeSettingsDashboard; WebView hidden on Android; HTML fallback for Web/PWA |
| App notification permission control | Implemented in open PR #42 | Permission status and user-triggered request; no startup prompt |
| MT5 Auto Journal Settings | Implemented in open PR #42 | Listener permission and ingestion toggle separate; disabled listener stops queueing |
| Health Connect sleep import | Implemented in open PR #42 | Explicit 30-day import, provenance, deduplication and optional foreground auto-sync |

CI on HEAD `e354f340...`: JavaScript, Android Debug, Web PWA and CodeQL all PASS. The later sleep-navigation fix/test commits are newer than this validated HEAD and require fresh CI. Device QA is pending.


## Health Connect architecture — implemented in PR #42

- Android dependency: `androidx.health.connect:connect-client:1.1.0`; Kotlin plugin `2.3.0`; coroutines Android `1.10.2`.
- `compileSdk=36` is required by this Health Connect client release; `targetSdk=34` and `minSdk=26` are unchanged.
- `HealthConnectBridge.kt` is the Android boundary. It reports SDK/provider availability, asynchronously checks `READ_SLEEP`, and reads only `SleepSessionRecord` in a bounded 30-day range.
- Manifest permission is read-only: `android.permission.health.READ_SLEEP`. Provider package visibility and Android 13 legacy rationale/Android 14 permission-usage activity are declared.
- User opens Health Connect permission management from Settings; after return the app refreshes granted state. Import is a separate explicit action, not an automatic background task.
- `Sleep.importSessions` validates date/time/provenance, keeps Health Connect source ID/package, epoch times, source offsets and timezone, and rejects duplicates/overlaps. It will not overwrite a manual entry on the same date.
- Imported records are stored in the existing local `sleepLog` store and are included in existing local export/backup paths. No cloud transmission is added.
- The current sleep model has one record per app date. Additional same-date sessions are surfaced as conflicts; merging naps/split sessions is future work.


## Health Connect sync modes

| Mode | Status | Behavior |
|---|---|---|
| Manual import | Implemented in open PR #42 | User taps Import for last 30 days |
| Foreground auto-sync | Implemented in open PR #42 | Opt-in; runs on app open/resume at most once per local day after READ_SLEEP grant |
| Background sync | Not implemented | No background service or WorkManager job |



## Native Settings architecture — PR #42

- `NativeSettingsDashboard.java` is a native Android `ScrollView` with RTL cards and real controls. `MainActivity.updateNativeNavigation(10)` shows this dashboard and hides the WebView; the WebView section 10 remains the browser/PWA fallback.
- Permission states are read from Android at display time (`POST_NOTIFICATIONS`, Notification Listener access, Health Connect READ_SLEEP). SharedPreferences are not used as a substitute for OS permission state.
- Auto Journal and Health foreground auto-sync are persisted to Native SharedPreferences first, then synchronized with the existing WebView config. On WebView startup, Native values are read before config initialization to avoid stale localStorage overwrites.
- The Native dashboard actions route to Android settings, Health Connect import, onboarding wizard, and existing trading/sleep detail pages.
- The onboarding wizard remains HTML-rendered, but the Native shell is hidden and the WebView is brought above the Native Home dashboard while it is active; finish/skip restores Native Home.


## Sleep entry navigation regression — 2026-12-06

- The sleep entry form remains WebView-backed and includes date, bedtime, wake time, reminder, quality and notes controls with manual save/start/wake handlers.
- `MainActivity.openSleepSettings()` previously called `navigateToSection(0)`, which reset `showingHomeDetails` and kept the editable WebView hidden behind Native Home. This route is fixed in PR #42 by setting the detail state and calling `updateNativeNavigation(0)` before scrolling to `.sleep-panel`.
- Static regression assertions now cover the navigation state and sleep control wiring. Static regression assertions are covered by exact-head JavaScript CI #47640258623 PASS; Android/Web navigation behavior still requires physical-device QA.


## MT5 Auto Journal consent hardening — P0 #48

- **Implemented in open PR #42:** fresh installs default OFF; a separate consent marker is required alongside the enabled preference.
- Legacy `auto_journal=true` without the marker is treated as not opted in because earlier versions could write that preference during WebView startup.
- Android Notification Listener permission and the Auto Journal switch are independent gates.
- Turning Auto Journal off stops new ingestion and preserves stored notifications.
- Native Settings reports listener permission, Auto Journal state, stored queue count and latest received time; queue deletion is a separate confirmation-gated action.
- JavaScript, Android JUnit/APK, Web PWA and CodeQL all passed on code SHA `ed0fac420df3deb64121e136a4f29011093c3358`. Physical-device QA remains pending.


## MT5 package allowlist — P1 #49 (partial)
- Implemented in PR #42: `MtNotificationPackagePolicy` accepts only official MetaQuotes Android package IDs `net.metaquotes.metatrader5` and `net.metaquotes.metatrader4`.
- Added `MtNotificationPackagePolicyTest` for accepted official IDs and rejection of unrelated/broker-branded package names.
- Exact-head Android/JUnit/APK and CodeQL passed on `14107bab29fc2c34595edf3ba6eb819738f49f8b`.
- Remaining P1 #49 scope: stable event dedupe, reconnect replay protection, queue persistence/error reporting and safe ambiguous position matching.


## توسعه و نگهداری پروژه

| قابلیت | وضعیت | یادداشت |
|---|---|---|
| بازیابی کارهای طولانی پس از قطع نشست (RTEP) | سیاست مستندشده | Checkpoint در Plan، Commitهای اتمیک، handoff دقیق و گزارش کوتاه؛ تضمین‌کننده رفع Crash خود اپ ChatGPT نیست |
| فهرست مهارت‌های مخزن | ممیزی‌شده | تنها Skill تأییدشده: `.github/skills/github-project-phase-delivery/SKILL.md`; کشف Skillهای جدید در شروع نشست الزامی است |


| قابلیت | وضعیت | یادداشت |
|---|---|---|
| MT5 event deduplication and reconnect safety | پیاده‌سازی و CI تأییدشده | Fingerprint نسخه‌دار SHA-256، ledger پایدار محدود و عدم replay اعلان‌های فعال |
| MT5 queue reliability | پیاده‌سازی و CI تأییدشده | صف ۵۰۰تایی بدون eviction؛ backpressure و گزارش queue-full/storage failure |
| Conservative MT5 close/modify reconciliation | پیاده‌سازی و CI تأییدشده | candidate یکتا، Needs Review برای ابهام و جلوگیری از R جعلی؛ commit-failure mapping با JUnit و CI تأیید شد |


## HC-50 Health Connect hardening — open PR #42

- All SleepSessionRecord pages are read with explicit page/record caps, timeout, repeated-token detection and cancellation; partial reads never reach storage.
- Start/end offsets determine local clock values independently; elapsed duration comes from epoch timestamps and remains correct across DST. Missing offsets and durations over 24 hours are rejected.
- Duplicate IDs/exact intervals, overlaps and same-date conflicts are distinguished. Manual records remain authoritative; legacy entries are retained with a time-review warning.
- Imported/duplicate/conflict/invalid counts appear in Native and Web Settings. Maximum 2,000 records per import; one primary sleep session per app date.


- HC-50 Health Connect import hardening: implementation and exact-head CI verified on `3ca0497f5da5862da8b6ace14e9776340b1e34bf`; physical Galaxy A53 QA remains pending before release.
