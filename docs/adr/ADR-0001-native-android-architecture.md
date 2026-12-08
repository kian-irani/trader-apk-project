# ADR-0001: معماری Native Android

> **یادداشت تاریخی:** بخش 1 این ADR، وضعیت مخزن پیش از مهاجرت Native در 2026-12-06 را ثبت می‌کند و snapshot فعلی نیست. تصمیم معماری بخش 2 همچنان مرجع است؛ وضعیت سورس، Manifest، مجوز MT5 و Toolchain جاری را از [ARCHITECTURE.md](../ARCHITECTURE.md)، [STATUS.md](../STATUS.md) و فایل‌های فعلی بخوانید. مواردی مانند غیرفعال‌بودن MtListener و نبود Gradle Wrapper در بخش 1.4/1.1 مربوط به همان snapshot قدیمی‌اند.

- **وضعیت:** Accepted
- **تاریخ:** 2026-12-06
- **فاز:** PHASE 29
- **تسک:** NATIVE-01
- **دامنه:** معماری اجرایی Android، Toolchain، لایه‌بندی، استفاده مجدد از کد و تعیین تکلیف PRهای Hybrid

## 1. زمینه و شواهد ممیزی

### 1.1 وضعیت واقعی شاخه main

بررسی فایل‌های واقعی در main با مبنای main پس از ادغام PR #55 (`cb712c5d68d7d8b951945dc78cffc2f2f08e028b`) نشان داد:

| مؤلفه | مقدار مشاهده‌شده |
|---|---|
| Android Gradle Plugin | 8.13.0 |
| Gradle مورد استفاده CI | 8.13 |
| JDK در CI | Temurin 17 |
| compileSdk | 35 |
| targetSdk | 34 |
| minSdk | 26 |
| زبان Android | Java |
| Kotlin Gradle Plugin | در main فعال نیست |
| UI | WebView و HTML/CSS/JavaScript |
| Gradle Wrapper | gradlew و gradle/wrapper/gradle-wrapper.properties در ریشه موجود نیستند |
| ماژول Gradle | فقط :app |
| Build scripts | Groovy DSL |

فایل‌های مرجع بررسی‌شده: build.gradle، app/build.gradle، settings.gradle، app/src/main/AndroidManifest.xml، android-build.yml و codeql.yml.

Workflow فعلی، JDK 17، Android SDK 35 و Gradle 8.13 را نصب می‌کند و assembleDebug را اجرا می‌کند. ساخت محلی به Gradle نصب‌شده روی سیستم وابسته است؛ Wrapper هنوز اضافه نشده است.

### 1.2 وضعیت PR #42

PR #42 با HEAD برابر dedd408e2b0729a8bf6ee27217f6294cafa9334e شامل 71 فایل تغییرکرده و 342 Commit است. این شاخه موارد زیر را اضافه کرده است:

- Kotlin Android Plugin نسخه 2.3.0 و AGP نسخه 8.13.0
- Gradle 8.13، JDK 17 و compileSdk 36
- minSdk 26 و targetSdk 34
- Health Connect Client نسخه 1.1.0 و Coroutines Android نسخه 1.10.2
- هفت فایل تست JVM/JUnit در app/src/test/java/ir/trader/journal/
- صفحات Native برای Home، Planner، Checklist، Trading، Reports و Settings

اما این PR هنوز معماری Native مستقل نیست:
- MainActivity.java همچنان WebView را ایجاد و نگهداری می‌کند.
- مسیرهای جزئیات و CRUD هنوز به WebView و JavaScript Bridge وابسته‌اند.
- صفحات Native با Java Viewهای برنامه‌نویسی‌شده ساخته شده‌اند؛ Jetpack Compose و Compose Compiler Plugin در آن وجود ندارند.
- تکمیل Planner/Checklist از مسیر persistence وب استفاده می‌کند.
- کد Health Connect در Kotlin است، اما وجود Kotlin به‌معنای Compose یا معماری کامل Kotlin-first نیست.

چهار Workflow روی HEAD دقیق PR #42 موفق گزارش شده‌اند:
- JavaScript Tests: 47655950214 — PASS
- Android Debug/JUnit/APK: 47655950183 — PASS
- Web PWA Validation: 47655950184 — PASS
- CodeQL: 47655950373 — PASS

این شواهد، Build و تست شاخه Hybrid را تأیید می‌کنند؛ آن‌ها تکمیل معماری Native یا QA فیزیکی را ثابت نمی‌کنند.

### 1.3 وضعیت PR #23

PR #23 فقط سه فایل را تغییر می‌دهد: workouts.js، tests/workouts.js و docs/PLAN.md. تغییر اصلی، افزودن startMinute و reminderMinutes به مدل برنامه تمرین JavaScript است. این تغییر به UI و مدل داده Native متصل نیست. GitHub در زمان ممیزی mergeable=false گزارش می‌کند. رفتار زمان‌بندی آن می‌تواند به‌عنوان نیازمندی محصول بررسی شود، اما کد JavaScript آن مستقیماً وارد معماری مقصد نمی‌شود.

### 1.4 Manifest و دسترسی‌ها

Manifest فعلی شامل POST_NOTIFICATIONS، VIBRATE، RECEIVE_BOOT_COMPLETED، USE_EXACT_ALARM و SCHEDULE_EXACT_ALARM (با محدودیت maxSdkVersion=32) است؛ INTERNET در Manifest فعلی وجود ندارد. برنامه فعلی NotificationListenerService و Receiver آلارم را در Manifest اعلام می‌کند و allowBackup=false تنظیم شده است؛ سرویس MtListener تا زمان پیاده‌سازی opt-in Native و مدیریت صف با android:enabled=false غیرفعال نگه داشته می‌شود.

این مجوزها نباید بدون بررسی نیاز هر قابلیت به نسخه Native منتقل شوند. در MVP بدون Backend و WebView، مجوز INTERNET پیش‌فرض لازم نیست. مجوز اعلان، Notification Listener، Boot و Exact Alarm باید جداگانه، با توضیح و در زمان نیاز مدیریت شوند. استفاده از Exact Alarm باید با سیاست‌های Android و کاربرد واقعی محصول تطبیق داده شود.

## 2. تصمیم معماری

### 2.1 محصول و Runtime

- محصول نهایی یک اپلیکیشن مستقل Native Android است.
- WebView، HTML/CSS/JavaScript و JavaScript Bridge در Runtime نهایی قرار نمی‌گیرند.
- توسعه Web/PWA خارج از مسیر محصول و Deferred است.
- داده‌ها Local-first و Offline-first هستند؛ Backend، حساب آنلاین و Cloud Sync جزو MVP نیستند.
- MT5 فقط از طریق Notification Listener مجاز و با رضایت صریح کاربر خوانده می‌شود؛ هیچ سفارش یا پوزیشنی ارسال، ویرایش یا بسته نمی‌شود.

### 2.2 زبان و UI

- Kotlin-first برای کد جدید Android.
- Jetpack Compose برای UI و Design System بومی.
- Navigation بومی؛ وضعیت و رویداد UI با State قابل‌آزمایش مدیریت شود.
- Compose Compiler Gradle Plugin باید دقیقاً با نسخه Kotlin هماهنگ باشد.
- Compose 1.11.4 خط پایدار منتخب برای baseline compileSdk 36 است و BOM دقیق آن `2026.06.01` است. از Compose 1.12.0 به بعد، کتابخانه‌ها compileSdk 37 و AGP 9.2+ می‌خواهند؛ BOM فعلی 2026.11.01 نیز شامل Compose 1.13.1 و نیازمند compileSdk 37.1 است. بنابراین BOM 2026.11.01 نباید با SDK 36 استفاده شود. NATIVE-02 باید BOM دقیق متناظر با Compose 1.11.4 را از metadata رسمی تأیید و Build را اثبات کند.

### 2.3 Toolchain مصوب

| مؤلفه | تصمیم NATIVE | مبنا |
|---|---:|---|
| JDK | 17 | نسخه فعلی CI و حداقل موردنیاز AGP 8.13 |
| Gradle | 8.14.8 | آخرین Patch خط 8.x؛ maintenance-only با دریافت اصلاحات امنیتی/بحرانی؛ انتخاب برای ماندن در شاخه سازگار Kotlin 2.3 |
| Android Gradle Plugin | 8.13.0 | سقف رسمی سازگاری KGP 2.3.0؛ R8 8.13.19 از Kotlin 2.3 پشتیبانی می‌کند |
| Kotlin Gradle Plugin | 2.3.0 | نسخه استفاده‌شده در PR #42؛ Gradle 8.14.8 در بازه پشتیبانی KGP است؛ ترکیب دقیق با AGP 8.13.0 باید در CI تأیید شود |
| Compose Compiler Plugin | 2.3.0 | هم‌نسخه Kotlin |
| Compose BOM | 2026.06.01 | مدیریت نسخه‌های پایدار Compose؛ نسخه UI/Animation/Runtime برابر 1.11.4 |
| compileSdk | 36 | برای پشتیبانی از API 36 و وابستگی Health Connect 1.1.0 استفاده‌شده در PR #42 |
| targetSdk | 36 | حداقل هدف انتشار جدید در Google Play از 31 اوت 2026 |
| minSdk | 26 | حفظ کف پشتیبانی فعلی؛ تغییر فقط با نیاز محصول و بررسی دستگاه‌ها |
| Build DSL | Groovy | حفظ ساختار فعلی؛ مهاجرت به Kotlin DSL ارزش فوری ندارد |
| Activity Compose | 1.13.0 | نسخه پایدار؛ سازگار با مبنای compileSdk 36 |
| Navigation Compose | 2.9.8 | آخرین خط پایدار پیش از تغییر compileSdk 37 در Navigation 2.10؛ با SDK 36/AGP 8.13 |
| Gradle Wrapper | 8.14.8؛ committed in NATIVE-02 | ساخت بازتولیدپذیر؛ distribution SHA-256 رسمی در gradle-wrapper.properties pin شده است |

AGP 8.13 حداکثر API 36.1 را پشتیبانی می‌کند و حداقل Gradle موردنیاز آن 8.13 است. AGP 8.13.0 از R8 8.13.19 استفاده می‌کند که از Kotlin 2.3 پشتیبانی دارد. KGP 2.3.0 در بازه رسمی Gradle 7.6.3 تا 9.0.0 و AGP 8.2.2 تا 8.13.0 قرار دارد؛ بنابراین AGP 8.13.0 در سقف سازگاری fully-supported قرار می‌گیرد. AGP 8.13.2 با وجود انتشار Patch جدیدتر، خارج از سقف رسمی KGP 2.3.0 است و برای جلوگیری از ترکیب پشتیبانی‌نشده انتخاب نمی‌شود. Navigation 2.10.0 به بعد در مسیر Compose به compileSdk 37 و AGP 9.2 نیاز دارد؛ بنابراین Navigation Compose 2.9.8 انتخاب شده است. Gradle 8.14.8 آخرین Patch خط 8.x و در وضعیت maintenance-only است، اما اصلاحات امنیتی و بحرانی دریافت می‌کند. Google Play از 31 اوت 2026 برای اپلیکیشن‌های جدید و به‌روزرسانی‌ها target API 36 یا بالاتر را لازم می‌داند؛ بنابراین targetSdk 34 در PR #42 برای انتشار عمومی آینده کافی نیست.

### 2.4 ساختار و لایه‌بندی

در شروع، پروژه در همان یک ماژول :app باقی می‌ماند. جداسازی packageها و مسئولیت‌ها انجام می‌شود، اما multi-module Gradle تا زمانی که اندازه تیم، زمان Build یا استقلال ماژول‌ها آن را توجیه نکند ایجاد نمی‌شود.

مرزهای منطقی:

1. **Presentation:** Compose screens، navigation، UI state، theme و اجزای مشترک.
2. **Domain:** مدل‌ها، قوانین تجاری، validation و Use Caseهای مستقل از Android.
3. **Data:** Room، DAO، Repository، DataStore، Backup/Restore و Import/Export.
4. **Platform:** Notification Listener، Alarm/Reminder، Boot، Permission، فایل و اتصال Health Connect/MT5.

Room منبع اصلی داده ساختاریافته و DataStore محل تنظیمات سبک است. UI مستقیماً DAO را فراخوانی نمی‌کند. Schema versioning و Backup/Restore نسخه‌دار از اولین نسخه Native الزامی‌اند.

ساختار پیشنهادی درون ماژول:
- core: design، time و validation
- domain: model، repository contracts و usecase
- data: local database، DAO، repository و backup
- feature: onboarding، settings، dashboard، planner، sleep، habits، workouts، trading، journal و reports
- platform: notifications، alarms، MT5، permissions و health

این ساختار یک راهنمای مسئولیت است؛ هر package فقط در صورت وجود کد واقعی ساخته شود.

### 2.5 ذخیره‌سازی، حریم خصوصی و مجوزها

- Room برای داده‌های رابطه‌ای و تاریخچه؛ DataStore برای ترجیحات و تنظیمات.
- Backup/Restore با نسخه Schema، allowlist، اعتبارسنجی پیش از نوشتن و Import اتمیک.
- مهاجرت LocalStorage/Backup آزمایشی WebView لازم نیست؛ مالک محصول نبود کاربر فعال و داده عملیاتی را تأیید کرده است.
- داده Native از اولین انتشار باید قابل پشتیبان‌گیری و بازیابی باشد.
- مجوزها کمینه و فقط در زمان نیاز درخواست شوند؛ حالت Denied/Revoked در UI قابل مدیریت باشد.
- هیچ رمز بروکر یا Credential معاملاتی ذخیره یا درخواست نشود.
- هیچ داده شخصی یا معاملاتی بدون رضایت کاربر به شبکه ارسال نشود.

## 3. تصمیم درباره استفاده مجدد از کد و PRها

| بخش | تصمیم | دلیل / شرط |
|---|---|---|
| NativeNumberParser و تست آن | Reuse candidate | منطق مستقل و تست‌پذیر؛ بازبینی و انتقال به Kotlin در NATIVE-09 |
| NativeTradeValidation و تست آن | Reuse candidate | قواعد جهت SL/TP مستقل؛ قرارداد فیلدهای اختیاری هنوز باید در NATIVE-09 تثبیت شود |
| AutoJournalSettings | Reuse candidate | سیاست رضایت صریح؛ در NATIVE-10 با تست Native بازبینی شود |
| MtNotificationDeduplicator، PackagePolicy و QueuePolicy | Reuse candidate | منطق مستقل؛ محدودیت‌های Issue #49 و تست‌های idempotency/persistence باید پیش از پذیرش حل شوند |
| HealthConnectPagination | Reuse candidate | الگوریتم صفحه‌بندی مستقل؛ سیاست timezone/DST و خطاهای Import در NATIVE-07/10 باید کامل شوند |
| HealthConnectBridge.kt | Defer / conditional reuse | نیازمند بازبینی lifecycle، permission، dependency و سیاست داده در NATIVE-07 |
| NativeDashboard و Native Java Viewهای PR #42 | Prototype reference only | منطق UI سخت‌کدشده و معماری مبتنی بر View؛ در Compose بازنویسی شوند |
| MainActivity.java، WebView و JS Bridge | Rewrite | وابستگی مستقیم به Runtime وب؛ در معماری مقصد حذف می‌شوند |
| HTML/CSS/JS و Service Worker | Defer / legacy reference | محصول Native هدف است؛ توسعه وب در MVP انجام نمی‌شود |
| تغییر workouts.js در PR #23 | Defer; port behavior only | مدل و تست JavaScript به مدل Native تبدیل مستقیم نمی‌شوند؛ نیازمندی زمان‌بندی در NATIVE-06 بررسی شود |

### تعیین تکلیف Pull Requestها

- **PR #42:** ادغام مستقیم انجام نشود. با وجود CI سبز و قابلیت‌های مفید، شاخه هنوز Hybrid است، targetSdk آن 34 است و UI Compose ندارد. اجزای مستقل فقط طبق جدول بالا و در تسک Native مربوطه منتقل شوند.
- **PR #23:** ادغام مستقیم انجام نشود. تغییر آن صرفاً در مدل JavaScript است و GitHub در زمان ممیزی mergeable=false گزارش کرده است. نیازمندی زمان شروع و یادآور تمرین در NATIVE-06 بازطراحی شود.
- **PR #55:** این PR مستندات تصمیم Native، ADR و اصلاح تعارض‌های مستندات را نگهداری می‌کند؛ CI آن باید روی HEAD نهایی بررسی شود.

## 4. تست و CI

- CI باید JDK 17، Gradle 8.14.8، AGP 8.13.0 و Android SDK 36 را نصب کند.
- Gradle Wrapper با نسخه ثابت 8.14.8 و checksum رسمی در NATIVE-02 اضافه شود.
- اجرای testDebugUnitTest پیش از assembleDebug در Workflow Android الزامی است.
- تست‌های Domain و Parser به JVM Unit Test منتقل شوند؛ تست Room/Repository، Compose UI و Instrumentation در تسک‌های مربوط اضافه شوند.
- CodeQL برای Java/Kotlin حفظ شود؛ پس از مهاجرت، حذف مسیرهای Java/JS قدیمی فقط با شواهد استفاده‌نشدن انجام شود.
- تست‌های قدیمی JavaScript برای اثبات صحت Runtime Native کافی نیستند و نباید جایگزین تست Native شوند.

## 5. ریسک‌ها و کارهای بعدی

| ریسک | اولویت | اقدام |
|---|---|---|
| targetSdk 34 در PR #42 | P0 انتشار | targetSdk 36 و تست رفتارهای Android 16 پیش از Release |
| نبود Gradle Wrapper | P1 | افزودن Wrapper و checksum در NATIVE-02 |
| WebView و JS Bridge در PR #42 | P0 معماری | بازنویسی Native؛ عدم ادغام مستقیم |
| Exact Alarm و Notification Listener | P1 | بررسی مجوز، سیاست Android، opt-in و تست reboot/Doze در NATIVE-06/10 |
| ابهام در تطبیق رویداد MT5 | P1 | رفع موارد Issue #49 و Needs Review در NATIVE-10 |
| نگاشت تاریخ/منطقه زمانی Health Connect | P1 | تست DST، offset و pagination در NATIVE-07 |
| تست دستگاه واقعی | P1 | QA روی Samsung Galaxy A53 و حداقل یک دستگاه/Emulator با صفحه کوچک |

Issue #48 در PR #42 اصلاحات کد برای opt-in صریح، حفظ صف و حذف جداگانه با تأیید را دریافت کرده است؛ اما Issue هنوز باز است و QA مالک محصول روی دستگاه ثبت نشده. این مورد نباید به‌عنوان QA نهایی یا Release Gate بسته‌شده تلقی شود. Issueهای #49 تا #52 نیز باز هستند و یافته‌های مرتبط با منطق MT5، Health Connect، اعتبارسنجی ترید و دسترس‌پذیری باید در تسک‌های Native مربوط پوشش داده شوند. Issue #53 به‌دلیل Deferred بودن PWA از مسیر محصول خارج است.

## 6. منابع رسمی

- [Android Gradle Plugin 8.13 release notes](https://developer.android.com/build/releases/agp-8-13-0-release-notes)
- [Kotlin Gradle Plugin compatibility](https://kotlinlang.org/docs/gradle-configure-project.html)
- [Gradle 8.14.8 release notes](https://docs.gradle.org/8.14.8/release-notes.html)
- [Gradle release checksums](https://gradle.org/release-checksums/)
- [Compose BOM to library version mapping](https://developer.android.com/develop/ui/compose/bom/bom-mapping)
- [AndroidX stable releases](https://developer.android.com/jetpack/androidx/versions/stable-channel)
- [Jetpack Compose setup and compiler plugin](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler)
- [Compose UI release notes](https://developer.android.com/jetpack/androidx/releases/compose-ui)
- [Jetpack Compose November 2026 release](https://developer.android.com/blog/posts/jetpack-compose-november-2026-release)
- [Google Play target API level requirements](https://developer.android.com/google/play/requirements/target-sdk)
