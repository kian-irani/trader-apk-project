# برنامه اجرای پروژه — گروه‌های باز

> فقط گروه‌های باز و معیارهای قابل ارزیابی در این سند می‌مانند. ترتیب زیر اولویت قطعی اجراست؛ موارد تکمیل‌شده و تاریخچه در Git باقی می‌مانند.
> محصول Native Android، Kotlin/Compose، Room و DataStore، فارسی‌محور و Offline-first است.

## 1. P1-B-MIG78 — بازتولید و اصلاح persistence رویدادهای MT5 در migration 7→8
- ابتدا یک تست fixture-level با JSON مصنوعیِ موجود/تکمیل‌شده در `app/schemas` بنویس که دقیقاً خرابی مسیر 7→8 و از دست‌رفتن یا decode نادرست فیلدهای معنایی را بازتولید کند؛ تا قبل از شکست قابل مشاهده، production code را تغییر نده.
- تغییر Room را additive نگه دار: جدول جدید یا ستون nullable؛ داده‌های قدیمی، identity حساب/سرور/ticket و تفاوت null با صفر حفظ شوند.
- schema snapshot را فقط با KSP تولید کن؛ migration و preservation tests برای ردیف‌های موجود و داده‌های جدید اضافه شوند.
- backup codec را با backward restore سازگار ارتقا بده و fixture نسخه‌های قبلی را در Fast Gate نگه دار.
- **وابستگی:** هیچ‌کدام. **وضعیت:** Ready.

## 2. P1-B-MIG89 — بازتولید و اصلاح persistence در migration 8→9
- قبل از تغییر کد، JSON fixture از schema نسخه 8 در `app/schemas` بساز و تست شکست migration 8→9 را با داده واقعیِ مصنوعی و ناشناس بازتولید کن.
- تغییر را additive نگه دار و فیلدهای semantic price، exact identity، partial-close fills و Initial/Current SL/TP را بدون overwrite یا حدس حفظ کن.
- preservation tests برای همه ردیف‌های قدیمی، nullableها، مقدار صفر صریح و ترتیب تاریخچه اضافه کن.
- snapshot تولیدی و backup codec bump را همراه با backward-compatible restore fixtures تحویل بده.
- **وابستگی:** پس از ادغام P1-B-MIG78؛ فایل‌های Room/schema مشترک هم‌زمان در دو شاخه ویرایش نشوند. **وضعیت:** Ready پس از رفع وابستگی.

## 3. P1-B-BACKUP — سازگاری decode پشتیبان‌های قدیمی
- ابتدا fixture JSON رمزگشایی‌شده از نسخه پشتیبان قدیمی را در تست قرار بده و شکست decode را پیش از اصلاح decoder بازتولید کن.
- decoder را به‌صورت version-aware و fail-closed اصلاح کن؛ ورودی خراب، ناقص یا آینده‌نسخه نباید هیچ mutation جزئی ایجاد کند.
- restore سازگار برای مدل‌های قدیمی، null/zero، identity و ترتیب رویدادها را با تست JVM و repository پوشش بده.
- در صورت نیاز به تغییر Room فقط راه additive را انتخاب کن؛ backup codec versioning و حفظ داده در هر دو جهت تست شود.
- **وابستگی:** P1-B-MIG78 و P1-B-MIG89 برای فیلدهای پایدارشده؛ با شاخه‌های آن‌ها روی فایل‌های backup مشترک موازی نشود. **وضعیت:** Ready پس از وابستگی.

## 4. UI-V2 — Design System v2 و بازطراحی جریان‌های اصلی
- Design System v2 را با semantic tokens روشن/تیره، رنگ‌های سود/ضرر/خنثی/هشدار، تایپوگرافی و اجزای مشترک `ui/components` تثبیت کن؛ صفحه‌ها ظاهر اختصاصی نسازند.
- Welcome، Today، Trading، Planner، Settings و Modules را بر اساس اجزای مشترک بازطراحی کن؛ عمل اصلی هر صفحه در دسترس و متن فارسی کوتاه و طبیعی باشد.
- تمام مقصدها loading، empty، error و success قابل دسترس داشته باشند؛ motion کوتاه و معنادار باشد و reduced-motion رعایت شود.
- `TradingScreens`، `PlannerScreens` و `OnboardingSettingsScreens` را هنگام تغییر به فایل‌های featureمحور زیر ۴۰۰ خط تقسیم کن.
- همه رشته‌ها در fa/en، مقادیر مالی LTR، RTL، TalkBack و font scale تا ۱.۸ تست شوند.
- **وابستگی:** ندارد؛ فایل‌های UI از P1-B persistence جدا هستند و می‌توانند موازی پیش بروند. **وضعیت:** Ready.

## 5. TRADE-EDIT — ویرایش معامله بسته‌شده و محاسبه R شناور
- منطق domain و تست JVM برای ویرایش معامله بسته‌شده، validation و تاریخچه append-only ویرایش اضافه کن.
- R تحقق‌یافته پس از ویرایش از SL اولیه محاسبه شود؛ تغییرات SL جاری نباید ریسک اولیه را بازنویسی کند.
- برای پوزیشن باز، ورود دستی قیمت لحظه‌ای اختیاری باشد و فقط floating R آفلاین را محاسبه کند؛ قیمت یا داده بازار ساخته نشود.
- persistence تاریخچه را با جدول additive و backup/restore سازگار پیاده کن و UI fa/en با stateهای کامل ارائه بده.
- **وابستگی:** P1-B persistence و مدل پایدار معامله. **وضعیت:** Ready پس از وابستگی.

## 6. TRADE-SHOT — پیوست تصویر به معامله با Photo Picker
- انتخاب تصویر فقط با Android Photo Picker انجام شود؛ CAMERA و READ_MEDIA_* اضافه نشوند.
- تصویر در app-private storage کپی و به حداکثر ۱۶۰۰ پیکسل و JPEG تبدیل شود؛ سقف ۲۰ تصویر برای هر معامله enforce شود.
- فایل‌ها به‌طور پیش‌فرض از backup خارج باشند و حذف/جایگزینی پیوست فایل یتیم باقی نگذارد.
- تست‌های حد اندازه، سقف تعداد، خطای فایل/دسترسی و lifecycle ذخیره‌سازی اضافه کن؛ UI empty/error و دسترس‌پذیر باشد.
- **وابستگی:** مدل جزئیات معامله؛ بدون نیاز به permission جدید. **وضعیت:** Ready.

## 7. GOALS-ALERTS — هدف‌های هفتگی/ماهانه و صدای هشدار
- هدف‌های هفتگی و ماهانه R، سود/زیان به تفکیک ارز، تعداد معاملات و نظم را با داده Room ذخیره کن.
- داده ناموجود را unknown نشان بده، نه صفر؛ محاسبات بین ارزهای متفاوت جمع نشوند.
- هدف‌ها در Today و Reports با progress و empty/loading/error state نمایش داده شوند.
- صدای هشدار از system ringtone picker و notification channel انتخاب شود؛ ترجیح کاربر پایدار بماند و permission تازه‌ای درخواست نشود.
- migration، backup/restore و تست‌های مرز هفته/ماه و چندارزی اضافه شوند.
- **وابستگی:** زیرساخت notification و مدل گزارش فعلی. **وضعیت:** Ready.

## 8. MODULES-SMART — مدیریت کامل ماژول‌ها و جریان‌های هوشمند
- تمام ماژول‌ها از Settings روشن/خاموش شوند؛ خاموش‌کردن، صفحه و وابستگی‌هایش را پنهان کند اما داده را حذف نکند.
- dependency graph برای جلوگیری از حالت ناسازگار و رفتار پیش‌فرض ماژول‌های وابسته تست شود.
- onboarding از templateها و چند انتخاب ساده، routine، برنامه و checklist اولیه بسازد؛ امکان Back/Skip/Resume حفظ شود.
- ورودی‌ها تا حد ممکن picker، chip، stepper، slider و default هوشمند باشند؛ free text اختیاری بماند.
- fa/en، RTL، TalkBack، stateهای کامل و تست process recreation ارائه شوند.
- **وابستگی:** registry و Design System v2. **وضعیت:** Ready.

## 9. MT5-AUTO — ثبت خودکار ممیزی‌پذیر و Review inbox
- فقط تطبیق دقیق account + ticket و رویداد غیرمبهم به‌صورت خودکار روی ژورنال اعمال شود؛ هیچ order action مجاز نیست.
- برای هر اعمال خودکار audit entry قابل مشاهده و Undo اتمیک فراهم کن.
- رویداد ناقص/مبهم/چندکاندیدایی به Review inbox برود و پیش از تأیید کاربر ژورنال را تغییر ندهد.
- متن خام اعلان فقط transient باشد و در Room، log یا backup ذخیره نشود.
- duplicate/replay، Undo، account mismatch، ambiguity و دو consent gate تست شوند.
- **وابستگی:** هر سه گروه P1-B persistence. **وضعیت:** Ready پس از وابستگی.

## 10. REPO-SHOWCASE — معرفی دوزبانه و دارایی‌های نمایشی پروژه
- README فارسی/انگلیسی را با وضعیت واقعی قابلیت‌ها، نصب، مرز Offline-first و لینک‌های canonical هم‌راستا کن.
- بنر، دیاگرام معماری/جریان داده و تصاویر نمایشی را با اسکریپت‌ها و assets خود مخزن تولید کن؛ تصویر ساختگی به‌عنوان screenshot واقعی محصول معرفی نشود.
- خروجی‌ها در مسیرهای مشخص، قابل بازتولید و با alt text و نسخه تاریک/روشن مناسب باشند.
- لینک‌های داخلی و اسکریپت render/export در تست مستندات بررسی شوند؛ URLهای مرده یا duplicate asset باقی نمانند.
- **وابستگی:** تثبیت UI-V2 برای تصاویر محصول. **وضعیت:** Ready پس از وابستگی.

## 11. M3-M4 — metadata و چندحسابی محلی
- account/instrument metadata فقط user-entered و nullable باشد؛ منبع و زمان تأیید مشخص بماند.
- position sizing تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر disabled بماند.
- محاسبه فقط با metadata کامل، synthetic fixtures و rounding/currency-unavailable tests فعال شود.
- چندحسابی و currency isolation در repository/reporting و backup تست شود؛ credentials ممنوع.
- **وابستگی:** TRADE-EDIT و مدل پایدار معامله. **وضعیت:** Ready پس از وابستگی.

## 12. N1-N3 — بینش و مرور هفتگی آفلاین
- correlation توصیفی sleep/habit/focus/hydration با trade outcomes، minimum sample و missing-data policy داشته باشد.
- متن «correlation is not causation» و ممنوعیت ادعای پزشکی/علیت رعایت شود.
- readiness/discipline score با formula versioned و وزن‌های قابل تنظیم و bounded باشد.
- weekly review محلی و قابل ویرایش؛ timezone و داده ناقص صریح باشند.
- **وابستگی:** داده‌های قابل اتکای Life و Trading. **وضعیت:** Ready.

## 13. O1 — قفل محلی اپ
- AppLockPolicy، BiometricPrompt، USE_BIOMETRIC، hash امن PIN و نگهداری state بدون ذخیره داده biometric یا PIN خام پیاده شود.
- lockout/backoff، timeout، clock rollback، background/resume، biometric unavailable/enrollment changed و recovery تست شوند.
- Permission Center، rationale و مسیر بازیابی روشن باشد؛ قفل هرگز باعث حذف یا قفل دائمی داده نشود.
- **وابستگی:** هسته domain موجود. **وضعیت:** Ready.

## 14. O2 — Widget، quick capture و Tile
- Today/Next task snapshot با empty/stale state نمایش داده شود و پس از تغییر داده به‌روز بماند.
- quick capture فقط task یا trade note بی‌خطر بسازد؛ هیچ order action نداشته باشد.
- Quick Settings Tile فقط navigation یا capture امن ارائه کند؛ متن حساس روی lock screen نمایش داده نشود.
- process death، update، privacy و disabled-module tests اضافه شوند.
- **وابستگی:** Today و MODULES-SMART. **وضعیت:** Ready پس از وابستگی.

## 15. O4 — Tablet/Foldable و تنظیمات حرکتی
- window size classes، fold/unfold، multi-window و adaptive navigation پشتیبانی شوند.
- dynamic color اختیاری باشد و semantic contrast در light/dark حفظ شود.
- reduced-motion preference تمام transitionها و progress animationها را پوشش دهد.
- RTL/LTR، TalkBack و font scale در اندازه‌های مختلف صفحه تست شوند.
- **وابستگی:** Design System v2. **وضعیت:** Ready پس از وابستگی.

## 16. O6 — پشتیبان‌گیری زمان‌بندی‌شده
- WorkManager محلی و بدون foreground service/INTERNET برای backup زمان‌بندی‌شده استفاده شود.
- SAF URI انتخاب‌شده کاربر با grant قابل revoke، atomic temp/replace و recovery مدیریت شود.
- آخرین backup status و هشدار «N روز بدون پشتیبان» صادقانه نمایش داده شود.
- retry، process death، reboot، storage full، SAF revoke و restore tests اضافه شوند.
- **وابستگی:** Backup/Restore فعلی. **وضعیت:** Ready.

## 17. O7 — یادآور زمینه‌ای
- ruleهای opt-in فقط از داده محلی و با rate limit ساخته شوند.
- quiet hours، dedupe، timezone، notification channel و snooze قابل تنظیم باشند.
- revoke/disable و تغییر timezone تست شوند؛ reminder هرگز completion یا انجام فعالیت را ثبت نکند.
- **وابستگی:** Planner و notification lifecycle. **وضعیت:** Ready.
