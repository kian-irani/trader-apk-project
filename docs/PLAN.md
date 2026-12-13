# برنامه اجرای پروژه — گروه‌های باز

> فقط گروه‌های باز و معیارهای قابل ارزیابی در این سند می‌مانند. ترتیب زیر اولویت قطعی اجراست؛ موارد تکمیل‌شده و تاریخچه در Git باقی می‌مانند.
> محصول Native Android، Kotlin/Compose، Room و DataStore، فارسی‌محور و Offline-first است.


## 1. TRADE-EDIT (D5, D6) — ویرایش معامله بسته‌شده و محاسبه R شناور
- Room v14 شامل سه ستون nullable initialStopLoss، manualMarkPrice و timestamp باشد؛ جدول trade_edit_history با FK cascade و unique (tradeId, revision) ایجاد شود؛ DAO فقط observe/read/insert و پاک‌سازی کامل برای restore داشته باشد.
- Migration افزایشی 13→14 برای legacy فقط initialStopLoss = stopLoss را وقتی SL موجود است backfill کند؛ این baseline تقریبی در DECISIONS ثبت شود؛ snapshot 14 فقط با KSP تولید و تست حفظ داده برای ردیف دارای/بدون SL اجرا شود.
- Full-app backup codec v11 سه فیلد و تاریخچه append-only را encode کند؛ decode فایل‌های v1 تا v10 با مقدار null/لیست خالی سازگار بماند؛ restore ابتدا trade و سپس history را درج کند؛ state قفل/PIN خارج از backup باقی بماند.
- B2 repository بعد از B1: editTrade در یک Room transaction، تاریخچه revision پیوسته و rollback اتمیک؛ NoChange/Rejected بدون write؛ حذف trade تاریخچه را cascade کند؛ manual mark فقط برای پوزیشن باز و ورودی دستی.
- MT5 import مقدار اولیه SL را در لحظه ورود ثبت کند؛ close/Undo فقط SL جاری و خروج را تغییر دهد و initialStopLoss/history دست‌نخورده بماند؛ تست regression اضافه شود.
- Slice C جداگانه: UI fa/en برای ویرایش معامله بسته‌شده، تاریخچه تغییرات، مقدار R بر اساس SL اولیه و ورود/پاک‌کردن قیمت دستی پوزیشن باز.
- **وابستگی:** Slice A domain روی main ادغام شده است. **وضعیت:** In Progress — B1 (Room/backup) در PR مستقل draft است؛ snapshot KSP v14 و Fast Gate exact-head لازم است؛ B2 (repository/MT5) و C (Compose fa/en) بعد از آن در sliceهای جدا اجرا می‌شوند.

## 2. REPO-SHOWCASE (D11) — معرفی دوزبانه و دارایی‌های نمایشی پروژه
- README فارسی/انگلیسی را با وضعیت واقعی قابلیت‌ها، نصب، مرز Offline-first و لینک‌های canonical هم‌راستا کن.
- بنر، دیاگرام معماری/جریان داده و تصاویر نمایشی را با اسکریپت‌ها و assets خود مخزن تولید کن؛ تصویر ساختگی به‌عنوان screenshot واقعی محصول معرفی نشود.
- خروجی‌ها در مسیرهای مشخص، قابل بازتولید و با alt text و نسخه تاریک/روشن مناسب باشند.
- لینک‌های داخلی و اسکریپت render/export در تست مستندات بررسی شوند؛ URLهای مرده یا duplicate asset باقی نمانند.
- **وابستگی:** تثبیت UI-V2 برای تصاویر محصول. **وضعیت:** Ready.

## 3. M3-M4 — metadata و چندحسابی محلی
- account/instrument metadata فقط user-entered و nullable باشد؛ منبع و زمان تأیید مشخص بماند.
- position sizing تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر disabled بماند.
- محاسبه فقط با metadata کامل، synthetic fixtures و rounding/currency-unavailable tests فعال شود.
- چندحسابی و currency isolation در repository/reporting و backup تست شود؛ credentials ممنوع.
- **وابستگی:** TRADE-EDIT و مدل پایدار معامله. **وضعیت:** Ready.

## 4. N1-N3 — بینش و مرور هفتگی آفلاین
- correlation توصیفی sleep/habit/focus/hydration با trade outcomes، minimum sample و missing-data policy داشته باشد.
- متن «correlation is not causation» و ممنوعیت ادعای پزشکی/علیت رعایت شود.
- readiness/discipline score با formula versioned و وزن‌های قابل تنظیم و bounded باشد.
- weekly review محلی و قابل ویرایش؛ timezone و داده ناقص صریح باشند.
- **وابستگی:** داده‌های قابل اتکای Life و Trading. **وضعیت:** Ready.

## 5. O1 — قفل محلی اپ
- AppLockPolicy، BiometricPrompt، USE_BIOMETRIC، hash امن PIN و نگهداری state بدون ذخیره داده biometric یا PIN خام پیاده شود.
- lockout/backoff، timeout، clock rollback، background/resume، biometric unavailable/enrollment changed و recovery تست شوند.
- Permission Center، rationale و مسیر بازیابی روشن باشد؛ قفل هرگز باعث حذف یا قفل دائمی داده نشود.
- **وابستگی:** هسته domain موجود. **وضعیت:** In Progress — PIN hash با HMAC مبتنی بر Android Keystore/PBKDF2، state محلی DataStore و تست‌های repository/lockout اضافه شده‌اند؛ اتصال BiometricPrompt، قفل lifecycle روی محتوای خصوصی، بازیابی واقعی device-credential و تست‌های Heavy UI باقی است.

## 6. O6 — پشتیبان‌گیری زمان‌بندی‌شده
- WorkManager محلی و بدون foreground service/INTERNET برای backup زمان‌بندی‌شده استفاده شود.
- SAF URI انتخاب‌شده کاربر با grant قابل revoke، atomic temp/replace و recovery مدیریت شود.
- آخرین backup status و هشدار «N روز بدون پشتیبان» صادقانه نمایش داده شود.
- retry، process death، reboot، storage full، SAF revoke و restore tests اضافه شوند.
- **وابستگی:** Backup/Restore فعلی. **وضعیت:** Ready.

## 7. O2 — Widget، quick capture و Tile
- Today/Next task snapshot با empty/stale state نمایش داده شود و پس از تغییر داده به‌روز بماند.
- quick capture فقط task یا trade note بی‌خطر بسازد؛ هیچ order action نداشته باشد.
- Quick Settings Tile فقط navigation یا capture امن ارائه کند؛ متن حساس روی lock screen نمایش داده نشود.
- process death، update، privacy و disabled-module tests اضافه شوند.
- **وابستگی:** Today و MODULES-SMART. **وضعیت:** Ready.

## 8. O4 — Tablet/Foldable و تنظیمات حرکتی
- window size classes، fold/unfold، multi-window و adaptive navigation پشتیبانی شوند.
- dynamic color اختیاری باشد و semantic contrast در light/dark حفظ شود.
- reduced-motion preference تمام transitionها و progress animationها را پوشش دهد.
- RTL/LTR، TalkBack و font scale در اندازه‌های مختلف صفحه تست شوند.
- **وابستگی:** Design System v2. **وضعیت:** Ready.

## 9. O7 — یادآور زمینه‌ای
- ruleهای opt-in فقط از داده محلی و با rate limit ساخته شوند.
- quiet hours، dedupe، timezone، notification channel و snooze قابل تنظیم باشند.
- revoke/disable و تغییر timezone تست شوند؛ reminder هرگز completion یا انجام فعالیت را ثبت نکند.
- **وابستگی:** Planner و notification lifecycle. **وضعیت:** Ready.
