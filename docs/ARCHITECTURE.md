# معماری محصول — Native Android

## تصمیم معماری

**هدف و Runtime فعلی: اپلیکیشن مستقل Native Android.** `NativeMainActivity` تنها launcher است. WebView Activity، JavaScript Bridge، legacy notification listener/alarm classes و mirror وب از APK/runtime حذف شده‌اند (PR #156). وب‌سایت/PWA می‌تواند به‌صورت مستقل در وب باقی بماند، اما بخشی از Android APK نیست.

کاربر فعال یا داده عملیاتی وجود ندارد؛ مهاجرت LocalStorage/SharedPreferences و Backupهای آزمایشی WebView لازم نیست. مدل داده Native از ابتدا طراحی می‌شود. منطق موجود فقط پس از ممیزی و تست قابل استفاده مجدد است؛ UI وب منتقل نمی‌شود.

## وضعیت قابلیت‌های Native — 2026-12-08

- NATIVE-03: onboarding، Settings، Permission Center و تنظیمات پایدار DataStore.
- NATIVE-05: Today، Planner، Calendar navigation و Checklist با Compose و Room.
- NATIVE-06: Health Connect sleep import فقط‌خواندنی و opt-in، عادت‌ها و یادآورهای محلی timezone-aware.
- NATIVE-07/08: planner، calendar، finance، workout plans/sessions/sets، hydration، nutrition اختیاری و focus/study؛ Room schema v4 و migration v1→v4.
- NATIVE-08: personal tasks، events و finance.
- NATIVE-09: Native manual trade CRUD، trading checklist پایدار، R metrics و directional SL/TP validation.
- NATIVE-10: Native NotificationListenerService با مجوز Android و رضایت مستقل داخل برنامه، allowlist بسته‌های MetaTrader، parser ساختاریافته، deduplication، Room inbox، review/edit/discard و واردسازی صریح معامله باز/خروج با تأیید کاربر؛ clear-reviewed-history در PR #157 در CI است. lifecycle و QA دستگاه بازند.
- NATIVE-11: snapshot تمام ۱۵ جدول Room و یادآورها/DataStore، فایل پشتیبان خارجی نسخه‌دار و passphrase-encrypted، SAF import/export، preview/confirmation، Settings integration و AtomicFile pre-restore journal با startup rollback؛ تست‌های migration، wrong password، corrupted/truncated، process-death و large dataset ادغام شده‌اند؛ QA دستگاه باز است.
- NATIVE-12: گزارش‌های Trading، Life، Wellness و Finance ادغام شده‌اند؛ نرمال‌سازی حساب/ارز و QA نهایی بازند.
- NATIVE-14: WebView Activity، JavaScript bridge و asset mirror از Android runtime حذف شده‌اند؛ Native parity و device smoke QA باقی است.
- NATIVE-12: گزارش‌های ترید، زندگی، سلامت و مالی ادغام شده‌اند؛ نرمال‌سازی حساب/ارز و QA نهایی بازند.
- NATIVE-13: PR #145 hardening مرز رضایت MT5 و guardrailهای privacy ادغام شده؛ ممیزی کامل accessibility، RTL/font-scale و performance باز است.
- NATIVE-14: PR #156 WebView Activity/bridge و asset mirror را از Android runtime حذف کرده؛ smoke QA و parity audit دستگاه باقی است.
- NATIVE-15: Native RC و release تا تکمیل UX acceptance و device QA مسدود است.

## مرزهای ایمنی و داده

- Local-first/Offline-first؛ Backend و Cloud Sync جزو MVP نیستند.
- هیچ رمز بروکر یا دسترسی معاملاتی دریافت نمی‌شود؛ هیچ سفارش یا پوزیشنی باز/بسته/ویرایش نمی‌شود.
- Monetary position sizing تا ورود موجودی حساب و مشخصات قراردادی معتبر نماد غیرفعال است.
- Health Connect فقط با رضایت و read-only؛ Notification Listener فقط با رضایت صریح و فقط برای خواندن اعلان‌های MT5.
- Permissionها باید با rationale، درخواست زمان‌مند و امکان مشاهده/تشخیص revoke مدیریت شوند.
- Room schema JSON generated است و فقط از مسیر Room به‌روزرسانی می‌شود.

## پشته فنی هدف

- Kotlin-first؛ Jetpack Compose انتخاب مصوب UI طبق ADR-0001 (NATIVE-01).
- Navigation بومی؛ بدون WebView/JS bridge در runtime نهایی.
- Room برای داده ساختاریافته؛ DataStore برای تنظیمات سبک.
- مرزهای Presentation، Domain، Data و Platform؛ Repository/UseCase متناسب با نیاز واقعی.
- Android APIs برای Notification Listener، Alarm/Reminder، Boot، Files و Permissions؛ WorkManager برای کارهای قابل‌تعویق و AlarmManager برای زمان‌بندی دقیق در صورت نیاز.
- Local-first/Offline-first؛ Backend و Cloud Sync جزو MVP نیستند.
- نسخه Gradle/AGP/JDK/compileSdk/minSdk/targetSdk/Kotlin/Compose باید در ADR ثبت شود؛ نسخه‌ها حدس زده نشوند.

## ساختار هدف پیشنهادی

```text
ir.trader.journal/
  app/                 # Application, NativeMainActivity, Compose navigation
  core/                # theme, design system, time, validation, common UI
  domain/              # entities, policies, use cases
  data/                # Room, DAO, repositories, backup/import/export
  features/            # onboarding, settings, dashboard, planner, sleep, habits,
                       # workouts, study, tasks, calendar, finance, trading, journal, reports
  platform/            # notifications, alarms, boot, MT5, permissions
```

ساختار بالا طبق ADR-0001 تثبیت شده است؛ شروع با یک ماژول :app و packageهای مسئولیت‌محور، بدون multi-module زودهنگام.

## ماژول‌ها

1. Onboarding/Settings: خوشامدگویی، تنظیمات اولیه، پروفایل محلی، فعال‌سازی ماژول‌ها، timezone/locale/units و Permission Center.
2. Dashboard/Planner: امروز و هفته، اولویت‌ها، فعالیت بعدی، routine و checklist.
3. Sleep/Habits: خواب/بیداری، عادت‌ها، ثبت انجام/رد/تعویق و مرور.
4. Fitness/Health: برنامه تمرین، جلسات، تاریخچه، آب و تغذیه اختیاری.
5. Study/Focus: هدف مطالعه، جلسات تمرکز و تاریخچه.
6. Tasks/Calendar/Finance: وظایف، رویدادها، درآمد/هزینه و مرور دوره‌ای.
7. Trading/Risk: سشن، نماد، چک‌لیست، قواعد ریسک و هشدار حدود؛ بدون اجرای سفارش.
8. MT5/Journal: خواندن اعلان، parser مستقل، deduplication، تطبیق و صف بررسی رویداد مبهم.
9. Reports/Backup: گزارش زندگی و ترید، Backup نسخه‌دار، Import/Export و بازیابی.

## قرارداد داده و امنیت

- Room مرجع اصلی داده ساختاریافته؛ UI مستقیماً DAO را فراخوانی نکند.
- DataStore برای تنظیمات سبک، locale، timezone، theme و notification preferences.
- رویداد MT5 شامل source، receivedAt، normalized payload، deduplication key و review status؛ رویداد ناقص به Needs Review برود.
- Backup از ابتدا versioned و allowlist-based؛ Import پس از اعتبارسنجی و در transaction/rollback.
- migration فقط بین نسخه‌های Native؛ migration از storage آزمایشی WebView لازم نیست.
- حداقل مجوز لازم با توضیح روشن؛ MT5 فقط‌خواندنی و بدون credential بروکر؛ داده حساس وارد log نشود.

## تست و مسیر اجرا

JVM unit tests برای domain/risk/time/parser؛ Room/repository tests؛ Compose UI tests؛ instrumentation برای alarm/notification/boot؛ RTL، font scaling، accessibility و offline. مسیر اجرا: NATIVE-01 → NATIVE-02 foundation → NATIVE-04 data → NATIVE-03 onboarding/settings → NATIVE-05/06 هسته زندگی → NATIVE-07 fitness/wellness → NATIVE-08 tasks/events/finance → NATIVE-09 trading → NATIVE-10/11 MT5 و Backup → NATIVE-12/13 گزارش و QA → NATIVE-14 حذف WebView → NATIVE-15 Preview.

## تصمیم معماری و Toolchain — NATIVE-01

تصمیم اجرایی در [ADR-0001 — Native Android](adr/ADR-0001-native-android-architecture.md) ثبت شده است. هدف، Kotlin-first + Jetpack Compose، Navigation بومی، Room، DataStore و لایه‌های Presentation/Domain/Data/Platform در یک ماژول :app است. WebView و JavaScript Bridge از Runtime نهایی حذف می‌شوند.

Snapshot پیش از NATIVE-02: Java/WebView، AGP 8.13.0، compileSdk 35، targetSdk 34، Gradle 8.13 در CI و بدون Wrapper. وضعیت فعلی main: Kotlin/Compose foundation، Wrapper 8.14.8، AGP 8.13.0، Kotlin/Compose Compiler 2.3.0، BOM 2026.06.01، Activity Compose 1.13.0، Navigation 2.9.8، JDK 17، compileSdk/targetSdk 36 و minSdk 26. NATIVE-02 تکمیل شده است.

PR #42 پوسته Hybrid و Native Viewهای اولیه است؛ مرجع رفتاری محدود محسوب می‌شود، نه معماری مقصد. تصمیم Reuse/Rewrite/Defer در ADR ثبت شده است.



## Implemented Native data foundation — NATIVE-04 (in progress)

The Native :app module now has a first data boundary:
- domain models and repository contracts for planner/status, sleep, habits/logs and trade records;
- Room v2 entities, DAO interfaces, database factory, reviewed v1→v2 migration and explicit foreign-key cascade behavior;
- DataStore Preferences repository for first-run state and user-configurable app preferences;
- a lightweight TraderAppContainer to compose repositories without introducing a DI framework.

Room schema export is configured through the Room Gradle Plugin. Schema version 1 is the initial Native schema; no WebView storage migration or destructive fallback is configured. The generated JSON snapshot and exact-head CI remain acceptance gates. Onboarding و Settings از TraderAppContainer و AppSettingsRepository استفاده می‌کنند و مستقیماً DAO را فراخوانی نمی‌کنند. NATIVE-05 باید برای Today/Planner/Checklist از PlannerRepository استفاده کند؛ دسترسی مستقیم UI به DAO ممنوع است.


## Native persistence boundary — implemented (NATIVE-04)

The Android Native app now has a layered local data foundation:
- Domain models: AppSettings, PlannerTask/DailyTaskStatus, SleepRecord, Habit/HabitLog and TradeRecord.
- Repository contracts are defined in the domain layer; Room implementations live in data/repository.
- Room v2 entities/DAOs and a singleton database factory live in data/local. Planner daily-status and habit-log rows use composite keys and cascading foreign keys; wellness tables cover workout plans/sessions/sets, hydration, nutrition and focus.
- Planner status writes use a Room transaction and reject unknown parent tasks.
- DataStore Preferences persists onboarding completion, timezone, locale, theme, primary symbol, broker UTC offset, enabled modules, auto-journal and notification preferences.
- TraderAppContainer composes repositories without introducing a DI framework.

Room schema export is enabled and the generated v1 JSON snapshot is checked in under app/schemas. No destructive migration is configured; there is no legacy WebView-storage migration. UI screens must depend on repository interfaces/container rather than accessing DAO instances directly.


## Native planner presentation and scheduling — NATIVE-05

The Today, Planner and Checklist destinations are Jetpack Compose screens. Navigation collects task and per-date status Flows from `PlannerRepository` and passes immutable snapshots plus suspend mutation callbacks to the screens. UI code does not access Room DAOs directly.

Scheduling decisions live in `domain/scheduling/PlannerSchedule.kt`: `repeatDaysMask` uses Monday bit 0 through Sunday bit 6; one-off tasks match only their configured date; recurring tasks do not appear before their configured start date. The same domain layer computes daily totals/progress and the next actionable task. NATIVE-05 reuses Room schema v1 and requires no migration. No network or broker interaction was added.

## UX design-system, Settings search and reporting checkpoint — 2026-12-08

- PR #170 integrates bilingual Settings search in the Compose presentation layer. Search normalization is a pure helper; query state filters existing controls and does not write DataStore or mutate AppSettings. The settings Save callback remains the sole persistence path.
- PR #171 adds UI regression coverage for RTL and large-font reachability on Today and Planner; this is test coverage, not a new domain or persistence layer.
- PR #165 adds nullable account-alias and explicit P/L-currency metadata to TradeRecord. Room migration v4→v5 is additive; Room/KSP generates the v5 snapshot. Backup codec and restore path carry the same optional metadata. Domain analytics require financial aggregation to stay within an explicit account/currency grouping; unknown monetary dimensions are not merged into a shared total.
- PR #169 remains open. Its proposed expanded semantic palette, complete Material 3 typography mapping, shape/spacing/motion tokens and reusable gallery components are pending exact-head CI/CodeQL and visual review. Do not treat PR branch source as integrated architecture until it lands on main.
