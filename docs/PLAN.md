# برنامه اجرای پروژه — گروه‌های باز

> فقط گروه‌های باز و معیارهای قابل ارزیابی در این سند می‌مانند. ترتیب زیر اولویت قطعی اجراست؛ موارد تکمیل‌شده و تاریخچه در Git باقی می‌مانند.
> محصول Native Android، Kotlin/Compose، Room و DataStore، فارسی‌محور و Offline-first است.


## 1. TRADE-EDIT (D5, D6) — ویرایش معامله بسته‌شده و محاسبه R شناور
- منطق domain و تست JVM برای ویرایش معامله بسته‌شده، validation و تاریخچه append-only ویرایش اضافه کن.
- R تحقق‌یافته پس از ویرایش از SL اولیه محاسبه شود؛ تغییرات SL جاری نباید ریسک اولیه را بازنویسی کند.
- برای پوزیشن باز، ورود دستی قیمت لحظه‌ای اختیاری باشد و فقط floating R آفلاین را محاسبه کند؛ قیمت یا داده بازار ساخته نشود.
- persistence تاریخچه را با جدول additive و backup/restore سازگار پیاده کن و UI fa/en با stateهای کامل ارائه بده.
- **وابستگی:** P1-B persistence و مدل پایدار معامله. **وضعیت:** Blocked — `FullAppRoomBackupRepository.kt:185-186`: unresolved reference `TradeRecordAuditCodec`; two CI fix cycles exhausted.

## 2. M3-M4 — metadata و چندحسابی محلی
- account/instrument metadata فقط user-entered و nullable باشد؛ منبع و زمان تأیید مشخص بماند.
- account identity پایدار به trade وصل شود؛ legacy trades بدون accountId و بدون مهاجرت اجباری alias باقی بمانند.
- position sizing فقط پس از تأیید account و instrument و تکمیل equity یا balance، currency، contract/tick size و value، lot step/min/max فعال شود.
- equity اولویت دارد و balance فقط fallback است؛ tick-value currency باید با account currency برابر باشد؛ FX conversion یا market/broker data حدس زده نشود.
- حجم بر اساس lot step رو به پایین گرد شود تا risk از مقدار درخواستی بیشتر نشود؛ خروجی خارج از min/max به‌جای clamp شدن disabled بماند.
- synthetic tests برای account mismatch، metadata ناقص/تأییدنشده، ارز متفاوت، rounding، min/max و legacy restore اضافه شود.
- multi-account و currency isolation در repository/reporting و backup تست شود؛ credentials ممنوع.
- **وابستگی:** TRADE-EDIT Blocked است؛ این گروه به‌صورت additive و مستقل از trade-edit history پیاده می‌شود. **وضعیت:** In Progress — domain، Room v14 و Backup v11 پایه‌گذاری شده‌اند؛ UI، migration/restore tests و Fast Gate باقی است.

## 3. N1-N3 — بینش و مرور هفتگی آفلاین
- correlation توصیفی sleep/habit/focus/hydration با trade outcomes، minimum sample و missing-data policy داشته باشد.
- متن «correlation is not causation» و ممنوعیت ادعای پزشکی/علیت رعایت شود.
- readiness/discipline score با formula versioned و وزن‌های قابل تنظیم و bounded باشد.
- weekly review محلی و قابل ویرایش؛ timezone و داده ناقص صریح باشند.
- **وابستگی:** داده‌های قابل اتکای Life و Trading. **وضعیت:** Ready.

## 4. O1 — قفل محلی اپ
- AppLockPolicy، BiometricPrompt، USE_BIOMETRIC، hash امن PIN و نگهداری state بدون ذخیره داده biometric یا PIN خام پیاده شود.
- lockout/backoff، timeout، clock rollback، background/resume، biometric unavailable/enrollment changed و recovery تست شوند.
- Permission Center، rationale و مسیر بازیابی روشن باشد؛ قفل هرگز باعث حذف یا قفل دائمی داده نشود.
- **وابستگی:** هسته domain موجود. **وضعیت:** Ready.

## 5. O2 — Widget، quick capture و Tile
- Today/Next task snapshot با empty/stale state نمایش داده شود و پس از تغییر داده به‌روز بماند.
- quick capture فقط task یا trade note بی‌خطر بسازد؛ هیچ order action نداشته باشد.
- Quick Settings Tile فقط navigation یا capture امن ارائه کند؛ متن حساس روی lock screen نمایش داده نشود.
- process death، update، privacy و disabled-module tests اضافه شوند.
- **وابستگی:** Today و MODULES-SMART. **وضعیت:** Ready.

## 6. O4 — Tablet/Foldable و تنظیمات حرکتی
- window size classes، fold/unfold، multi-window و adaptive navigation پشتیبانی شوند.
- dynamic color اختیاری باشد و semantic contrast در light/dark حفظ شود.
- reduced-motion preference تمام transitionها و progress animationها را پوشش دهد.
- RTL/LTR، TalkBack و font scale در اندازه‌های مختلف صفحه تست شوند.
- **وابستگی:** Design System v2. **وضعیت:** Ready.

## 7. O6 — پشتیبان‌گیری زمان‌بندی‌شده
- WorkManager محلی و بدون foreground service/INTERNET برای backup زمان‌بندی‌شده استفاده شود.
- SAF URI انتخاب‌شده کاربر با grant قابل revoke، atomic temp/replace و recovery مدیریت شود.
- آخرین backup status و هشدار «N روز بدون پشتیبان» صادقانه نمایش داده شود.
- retry، process death، reboot، storage full، SAF revoke و restore tests اضافه شوند.
- **وابستگی:** Backup/Restore فعلی. **وضعیت:** Ready.

## 8. O7 — یادآور زمینه‌ای
- ruleهای opt-in فقط از داده محلی و با rate limit ساخته شوند.
- quiet hours، dedupe، timezone، notification channel و snooze قابل تنظیم باشند.
- revoke/disable و تغییر timezone تست شوند؛ reminder هرگز completion یا انجام فعالیت را ثبت نکند.
- **وابستگی:** Planner و notification lifecycle. **وضعیت:** Ready.
