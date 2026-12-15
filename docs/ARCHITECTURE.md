# معماری محصول — Native Android

## تصمیم قطعی

محصول و Android Runtime فقط **Native Android** است. ورودی برنامه `NativeMainActivity` و UI با Kotlin/Jetpack Compose است. WebView Activity، JavaScript Bridge و web asset mirror از APK/runtime حذف شده‌اند و بخشی از مسیر توسعه فعلی نیستند. هیچ قابلیت جدیدی در WebView، HTML، JavaScript یا PWA ساخته نمی‌شود. کد Legacy باقی‌مانده خارج از APK است و فقط برای ممیزی حذف، تست تاریخی یا نگهداری لینک‌های قدیمی بررسی می‌شود.

کاربر فعال و داده عملیاتی از نسخه آزمایشی Legacy وجود ندارد؛ مهاجرت LocalStorage/SharedPreferences آزمایشی به Native لازم نیست. مدل داده Native مستقل و نسخه‌دار است.

## پشته فنی

- Kotlin و Jetpack Compose / Material 3
- AndroidX Activity و Navigation
- Room برای داده ساختاریافته؛ Room schema فعلی v15 با snapshotهای پیوستهٔ تولیدشده توسط KSP در `app/schemas`.
- full-app backup codec v12؛ serialize پروفایل‌های account/instrument و trade references؛ backward decode نسخه‌های v1 تا v11؛ PIN/تصاویر معامله وارد backup نمی‌شوند.
- DataStore Preferences برای تنظیمات سبک
- Coroutines و Flow
- JDK 17، Gradle Wrapper 8.14.8، AGP 8.13.0، Kotlin 2.3.0 و Android SDK 36 طبق Toolchain فعلی؛ پیش از تغییر، فایل‌های Gradle و ADR بررسی شوند.
- یک ماژول اصلی `:app` با packageهای مسئولیت‌محور؛ DI سبک از طریق `TraderAppContainer`، بدون افزودن Framework غیرضروری.

## مرزهای لایه‌ای

1. **Presentation:** Compose screen، UI state، Navigation و ViewModel/StateFlow در صورت نیاز.
2. **Domain:** مدل‌ها، قوانین scheduling، validation، risk/R metrics، parser و use caseهای مستقل از Android/UI.
3. **Data:** Room entities/DAO/database، Repository implementation، DataStore، backup codec و restore orchestration.
4. **Platform:** NotificationListenerService، Alarm/Reminder، Boot/timezone receiver، Health Connect، SAF و permission adapters.

UI مستقیماً DAO را فراخوانی نمی‌کند. منطق Domain به Compose یا Android lifecycle وابسته نمی‌شود. Repositoryها مرز دسترسی به داده‌اند. در Trading، `TraderAppContainer` مخزن `TradingProfilesRepository` را فراهم می‌کند؛ `AppNavigation` جریان‌های account/instrument را همراه archived records به `AppNavigationState` می‌رساند تا tradeهای قدیمی reference خود را حفظ کنند؛ `TradingProfilesSection` فقط profileهای غیرآرشیوی را مدیریت می‌کند و `TradeEditorDialog` برای لینک جدید فقط profile فعال/تأییدشده را می‌پذیرد، symbol/currency را دقیق می‌سنجد و preview را از `OfflinePositionSizer` می‌گیرد بدون تغییر volume دستی. `TradeAnalytics` گزارش را با `accountProfileId + profitCurrencyCode` گروه‌بندی می‌کند؛ وقتی profile ID وجود ندارد، alias نرمال‌شدهٔ legacy جایگزین می‌شود. حساب‌های profile-linked از aliasهای هم‌نام جدا می‌مانند و currencyهای متفاوت در هیچ metric پولی با هم جمع نمی‌شوند.

## ماژول‌های محصول

- **Onboarding / Settings:** راه‌اندازی قابل ردکردن، تنظیمات پایدار، registry ماژول‌ها و Permission Center.
- **Today / Planner / Calendar:** داشبورد روز، برنامه روز/هفته، رویداد و checklist.
- **Routine / Sleep / Habits:** روتین، وضعیت روزانه و واردسازی اختیاری خواب از Health Connect.
- **Wellness / Focus:** ورزش، جلسات/ست‌ها، آب، تغذیه اختیاری و جلسات تمرکز.
- **Personal / Finance:** وظایف، رویدادها، تقویم و ثبت امور مالی.
- **Trading / Reports:** ژورنال دستی، چک‌لیست، R metrics، مدیریت محلی پروفایل account/instrument، گزارش‌های زندگی/مالی/معاملاتی.
- **MT5 Inbox:** دریافت اعلان فقط‌خواندنی، parser محافظه‌کارانه، dedupe، صف Room و بازبینی/واردسازی تأییدشده.
- **Backup / Restore:** Snapshot کامل داده، DataStore، رمزگذاری فایل، SAF، preview و recovery.

### میزبان Dialogهای Trade Edit
`TradingScreen` یک `TradeEditDialogHost` با state immutable و تنها یک target فعال دارد: معامله بسته به editor/history revision-aware می‌رود و پوزیشن باز به manual mark. eligibility در state host کنترل می‌شود و callbackها به repository موجود وصل‌اند. Fast Gate state و callback contract را مستقل تست می‌کند؛ هیچ Dialog-window assertion از TradingScreen در Fast Gate اجرا نمی‌شود.

## ذخیره‌سازی و سازگاری

- Room مرجع اصلی داده ساختاریافته است؛ DataStore برای preferenceها.
- هر تغییر Schema باید Migration، snapshot تولیدشده توسط Room/KSP، migration tests و Backup/Restore compatibility tests داشته باشد.
- JSONهای `app/schemas` دستی ویرایش نمی‌شوند.
- Backup باید نسخه‌دار، allowlist-based و قبل از جایگزینی داده اعتبارسنجی شود.
- Restore بین Room و DataStore باید recovery journal داشته باشد و بعد از process death پیش از نمایش UI بازیابی شود.
- هیچ migration از storage آزمایشی WebView لازم نیست.

## اعلان، MT5 و Health Connect

### MT5
Android Notification Access و رضایت مستقل داخل برنامه هر دو لازم‌اند. `Mt5NotificationListenerService` قبل از دسترسی به متن اعلان از capture coordinator عبور می‌کند؛ source package allowlist و دو Gate بررسی می‌شوند. متن خام فقط به‌صورت transient پردازش می‌شود؛ Room فقط فیلدهای ساختاریافته و digest یک‌طرفه dedupe را ذخیره می‌کند. رویداد مبهم نباید به معامله نهایی تبدیل شود؛ ورود ژورنال فقط با تأیید کاربر است. لغو هر Gate باید Capture را متوقف کند.

### Health Connect
دریافت خواب اختیاری، read-only و وابسته به مجوز READ_SLEEP است. هیچ داده‌ای به Health Connect نوشته نمی‌شود.

### Reminders
Alarm/Notification باید وضعیت مجوز، Exact Alarm fallback، reboot، timezone change و Doze را مدیریت کند. یادآوری به‌تنهایی تکمیل فعالیت محسوب نمی‌شود.

## امنیت و مرزهای محصول

- Local-first/Offline-first؛ Backend، Cloud Sync، Analytics و داده بازار آنلاین در MVP وجود ندارد.
- هیچ رمز بروکر دریافت نمی‌شود و هیچ سفارش/پوزیشن MT5 باز، بسته یا ویرایش نمی‌شود.
- داده حساس اعلان/سلامت/مالی در Log، Screenshot یا Artifact عمومی قرار نمی‌گیرد.
- Position sizing پولی فقط پس از تکمیل و تأیید صریح پروفایل حساب و پروفایل ابزارِ منطبق از نظر نماد/ارز فعال می‌شود؛ هیچ balance، tick value یا lot size حدس زده نمی‌شود.
- Permissionها با rationale، اقدام صریح و امکان revoke مدیریت می‌شوند.

## تست و شواهد

- Domain/unit tests برای scheduling، parser، risk و validation.
- Room/repository/migration/backup tests.
- Compose/Robolectric tests برای UI state، semantics، navigation و font-scale.
- Roborazzi برای visual regression.
- Device QA برای Permission lifecycle، Alarm/Doze/Boot، SAF recovery، TalkBack و performance.
- Robolectric و CI جایگزین تست گوشی واقعی نیستند.

## تصمیم معماری

ADR اصلی: [ADR-0001 — Native Android Architecture](adr/ADR-0001-native-android-architecture.md).  
وضعیت اجرایی و Gateهای باز: [STATUS.md](STATUS.md).  
معیارها و ترتیب کار: [MASTER_ROADMAP.md](MASTER_ROADMAP.md) و [PLAN.md](PLAN.md).
