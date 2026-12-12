# برنامه اجرای پروژه — گروه‌های باز

> فقط گروه‌های باز و معیارهای قابل ارزیابی در این سند می‌مانند. ترتیب زیر اولویت قطعی اجراست؛ موارد تکمیل‌شده و تاریخچه در Git باقی می‌مانند.
> محصول Native Android، Kotlin/Compose، Room و DataStore، فارسی‌محور و Offline-first است.


## 2. UI-V2.2 — Today و قدم بعدی روز

- در `PlannerScreens.kt` همان مقصدی را پیدا کن که اکنون `DailyProgressRing` را نمایش می‌دهد و فقط هدر روز را با `TraderHeroCard` جایگزین کن؛ داده/فرمول پیشرفت موجود حفظ شود.
- عنوان Hero وضعیت سشن یا قدم بعدی را نشان دهد؛ headline نام کار بعدی باشد؛ محتوای کارت ساعت‌های سشن را از منبع فعلی Planner نمایش دهد.
- ردیف‌های Today با `Modifier.traderEnter(index)` وارد شوند؛ loading از `TraderSkeletonBlock` استفاده کند و empty/error/success با state واقعی داده تفکیک شود.
- فایل بزرگ Planner هنگام تغییر به فایل‌های featureمحور زیر ۴۰۰ خط شکسته شود؛ state، callback، navigation و test tags در extraction حفظ شوند.
- متن فارسی، ساعت/اعداد LTR، TalkBack، RTL و font scale 1.0 تا 1.8 حفظ شوند؛ تست‌های pure-domain در Fast Gate و Compose UI در Heavy باقی بمانند.
- **وابستگی:** UI-V2.1 foundation و stateهای فعلی Planner؛ بدون Room schema یا permission. **وضعیت:** Ready.

## 3. UI-V2.3 — Trading و Reports

- کارت‌های خلاصه موجود مانند `TradeSummaryMetricCard` با `TraderStatTile` جایگزین شوند؛ tone هر مقدار فقط از `TraderPresentation.pnlTone` و `traderSemanticColors()` تعیین شود.
- P/L و R با `TraderPresentation.formatSigned` قالب‌بندی شوند؛ مقدار null/غیرمعتبر unknown بماند و صفر فرض نشود.
- `TraderSparkline` در Reports فقط از R تجمعی معاملات ثبت‌شده و مرتب‌شده بر اساس زمان استفاده کند؛ با کمتر از دو نقطه، پیام empty resource نمایش بده و نمودار مصنوعی نساز.
- `TradingScreens.kt` و فایل‌های حجیم Reports به اجزای featureمحور زیر ۴۰۰ خط تقسیم شوند؛ توابع، callbackها و stateهای dialog جابه‌جا شده اما scope آن‌ها از دست نرود.
- حالت‌های loading/empty/no-data/error/success، اعداد LTR، RTL، TalkBack و font scale پوشش داده شوند؛ تست محاسبه/نرمال‌سازی در Fast Gate و screenshot/Compose در Heavy باشد.
- **وابستگی:** UI-V2.1 و مدل/analytics ثبت‌شده فعلی؛ بدون market data یا مقدار ساختگی. **وضعیت:** Ready.

## 4. UI-V2.4 — مرور معامله بدون تایپ

- بعد از ثبت یا import معامله و در جزئیات معامله، دکمه «مرور معامله» یک `ModalBottomSheet` با `TradeReviewContent` باز کند؛ ذخیره فقط با action صریح کاربر باشد.
- نگاشت resource مشترک خطاها باید در فایل جداگانه قابل‌دسترسی باشد (`internal` در package)؛ helper سطح فایل با `private` نباید از dialog جداشده فراخوانی شود.
- فهرست ستاپ‌ها از `TradeSetupRepository.observeSetups(includeArchived = false)` و گزینه‌های اشتباه از `TradeMistakeTag.entries` ساخته شوند؛ label هر مورد از resource موجود `mistakeTagResource` بیاید.
- ذخیره با `TradeReviewDraft.applyTo(trade, now)` و `TradeRepository.saveTrade` انجام شود؛ هیچ ورودی متنی اجباری نباشد و حالت no-setup نیز قابل استفاده بماند.
- در صورت تغییر setup، snapshot قوانین/چک‌لیست ستاپ تازه با همان الگوی `TradeEditorDialog` ساخته شود؛ snapshot قبلی بی‌صدا به setup جدید نسبت داده نشود.
- همه رشته‌های جدید فقط با پیشوند `v2_` در fa/en اضافه شوند؛ stateهای empty/loading/error، TalkBack، RTL و font scale تست شوند. Room/schema/backup تغییر نکند.
- **وابستگی:** UI-V2.1 و مدل فعلی Trade/Setup؛ تغییر Room ممنوع و غیرضروری است. **وضعیت:** Ready.

## 5. UI-V2.5 — Settings و قواعد ریسک

- ورودی درصد ریسک، تعداد معامله و cooldown دقیقه از کنترل‌های تایپی به `TraderStepper` منتقل شوند؛ مقدار جدید با `TraderPresentation.step` و حدود معتبر همان تنظیم محاسبه شود.
- دکمه‌های افزایش/کاهش، حداقل/حداکثر، step size و مقدار فعلی semantics و TalkBack دقیق داشته باشند؛ ورودی عددی بیرون محدوده ذخیره نشود.
- صفحه‌ها و sheetهای تنظیمات حالت‌های loading/empty/error/success/disabled را با اجزای مشترک نشان دهند؛ save failure قابل retry باشد.
- تمام رشته‌ها fa/en و با پیشوند `v2_` باشند؛ اعداد فنی LTR و motion تابع reduced-motion باشد.
- **وابستگی:** UI-V2.1 و قرارداد فعلی Settings/validation؛ بدون Room، permission یا dependency تازه. **وضعیت:** Ready.

## 6. UI-V2.6 — Welcome و Modules

- Welcome با `TraderHeroCard` و اجزای مشترک بازطراحی شود؛ مسیر Back/Skip/Resume و وضعیت first-run فعلی حفظ شود.
- فهرست Modules از `TraderChoiceChips`/اجزای مشترک و motion کوتاه استفاده کند؛ هر ماژول یک کنترل روشن/خاموش مستقل با state پایدار داشته باشد.
- خاموش‌کردن ماژول صفحه و وابستگی‌هایش را پنهان کند، اما هیچ داده‌ای حذف یا پاک‌سازی نشود؛ navigation deep-link به ماژول غیرفعال graceful باشد.
- onboarding از templateها و smart defaults استفاده کند تا routine/checklist بدون تایپ ساخته شود؛ هر مقدار قابل تغییر بماند و مقدار فنی ساختگی تولید نشود.
- stateهای loading/empty/error/success، ترجمه fa/en، RTL، TalkBack، font scale 1.8 و reduced-motion تست شوند.
- **وابستگی:** UI-V2.1 و registry/setting فعلی Modules؛ permission یا Room schema جدید نیاز نیست. **وضعیت:** Ready.

## 7. TRADE-EDIT (D5, D6) — ویرایش معامله بسته‌شده و محاسبه R شناور
- منطق domain و تست JVM برای ویرایش معامله بسته‌شده، validation و تاریخچه append-only ویرایش اضافه کن.
- R تحقق‌یافته پس از ویرایش از SL اولیه محاسبه شود؛ تغییرات SL جاری نباید ریسک اولیه را بازنویسی کند.
- برای پوزیشن باز، ورود دستی قیمت لحظه‌ای اختیاری باشد و فقط floating R آفلاین را محاسبه کند؛ قیمت یا داده بازار ساخته نشود.
- persistence تاریخچه را با جدول additive و backup/restore سازگار پیاده کن و UI fa/en با stateهای کامل ارائه بده.
- **وابستگی:** P1-B persistence و مدل پایدار معامله. **وضعیت:** Ready.

## 8. TRADE-SHOT (D2) — پیوست تصویر به معامله با Photo Picker
- انتخاب تصویر فقط با Android Photo Picker انجام شود؛ CAMERA و READ_MEDIA_* اضافه نشوند.
- تصویر در app-private storage کپی و به حداکثر ۱۶۰۰ پیکسل و JPEG تبدیل شود؛ سقف ۲۰ تصویر برای هر معامله enforce شود.
- فایل‌ها به‌طور پیش‌فرض از backup خارج باشند و حذف/جایگزینی پیوست فایل یتیم باقی نگذارد.
- تست‌های حد اندازه، سقف تعداد، خطای فایل/دسترسی و lifecycle ذخیره‌سازی اضافه کن؛ UI empty/error و دسترس‌پذیر باشد.
- **وابستگی:** مدل جزئیات معامله؛ بدون نیاز به permission جدید. **وضعیت:** Ready.

## 9. GOALS-ALERTS (D3, D4) — هدف‌های هفتگی/ماهانه و صدای هشدار
- هدف‌های هفتگی و ماهانه R، سود/زیان به تفکیک ارز، تعداد معاملات و نظم را با داده Room ذخیره کن.
- داده ناموجود را unknown نشان بده، نه صفر؛ محاسبات بین ارزهای متفاوت جمع نشوند.
- هدف‌ها در Today و Reports با progress و empty/loading/error state نمایش داده شوند.
- صدای هشدار از system ringtone picker و notification channel انتخاب شود؛ ترجیح کاربر پایدار بماند و permission تازه‌ای درخواست نشود.
- migration، backup/restore و تست‌های مرز هفته/ماه و چندارزی اضافه شوند.
- **وابستگی:** زیرساخت notification و مدل گزارش فعلی. **وضعیت:** Ready.

## 10. MODULES-SMART (D7, D9, D10) — مدیریت کامل ماژول‌ها و جریان‌های هوشمند
- تمام ماژول‌ها از Settings روشن/خاموش شوند؛ خاموش‌کردن، صفحه و وابستگی‌هایش را پنهان کند اما داده را حذف نکند.
- dependency graph برای جلوگیری از حالت ناسازگار و رفتار پیش‌فرض ماژول‌های وابسته تست شود.
- onboarding از templateها و چند انتخاب ساده، routine، برنامه و checklist اولیه بسازد؛ امکان Back/Skip/Resume حفظ شود.
- ورودی‌ها تا حد ممکن picker، chip، stepper، slider و default هوشمند باشند؛ free text اختیاری بماند.
- fa/en، RTL، TalkBack، stateهای کامل و تست process recreation ارائه شوند.
- **وابستگی:** registry و Design System v2. **وضعیت:** Ready.

## 11. MT5-AUTO (D1) — ثبت خودکار ممیزی‌پذیر و Review inbox
- فقط تطبیق دقیق account + ticket و رویداد غیرمبهم به‌صورت خودکار روی ژورنال اعمال شود؛ هیچ order action مجاز نیست.
- برای هر اعمال خودکار audit entry قابل مشاهده و Undo اتمیک فراهم کن.
- رویداد ناقص/مبهم/چندکاندیدایی به Review inbox برود و پیش از تأیید کاربر ژورنال را تغییر ندهد.
- متن خام اعلان فقط transient باشد و در Room، log یا backup ذخیره نشود.
- duplicate/replay، Undo، account mismatch، ambiguity و دو consent gate تست شوند.
- **وابستگی:** هر سه گروه P1-B persistence. **وضعیت:** Ready.

## 12. REPO-SHOWCASE (D11) — معرفی دوزبانه و دارایی‌های نمایشی پروژه
- README فارسی/انگلیسی را با وضعیت واقعی قابلیت‌ها، نصب، مرز Offline-first و لینک‌های canonical هم‌راستا کن.
- بنر، دیاگرام معماری/جریان داده و تصاویر نمایشی را با اسکریپت‌ها و assets خود مخزن تولید کن؛ تصویر ساختگی به‌عنوان screenshot واقعی محصول معرفی نشود.
- خروجی‌ها در مسیرهای مشخص، قابل بازتولید و با alt text و نسخه تاریک/روشن مناسب باشند.
- لینک‌های داخلی و اسکریپت render/export در تست مستندات بررسی شوند؛ URLهای مرده یا duplicate asset باقی نمانند.
- **وابستگی:** تثبیت UI-V2 برای تصاویر محصول. **وضعیت:** Ready.

## 13. M3-M4 — metadata و چندحسابی محلی
- account/instrument metadata فقط user-entered و nullable باشد؛ منبع و زمان تأیید مشخص بماند.
- position sizing تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر disabled بماند.
- محاسبه فقط با metadata کامل، synthetic fixtures و rounding/currency-unavailable tests فعال شود.
- چندحسابی و currency isolation در repository/reporting و backup تست شود؛ credentials ممنوع.
- **وابستگی:** TRADE-EDIT و مدل پایدار معامله. **وضعیت:** Ready.

## 14. N1-N3 — بینش و مرور هفتگی آفلاین
- correlation توصیفی sleep/habit/focus/hydration با trade outcomes، minimum sample و missing-data policy داشته باشد.
- متن «correlation is not causation» و ممنوعیت ادعای پزشکی/علیت رعایت شود.
- readiness/discipline score با formula versioned و وزن‌های قابل تنظیم و bounded باشد.
- weekly review محلی و قابل ویرایش؛ timezone و داده ناقص صریح باشند.
- **وابستگی:** داده‌های قابل اتکای Life و Trading. **وضعیت:** Ready.

## 15. O1 — قفل محلی اپ
- AppLockPolicy، BiometricPrompt، USE_BIOMETRIC، hash امن PIN و نگهداری state بدون ذخیره داده biometric یا PIN خام پیاده شود.
- lockout/backoff، timeout، clock rollback، background/resume، biometric unavailable/enrollment changed و recovery تست شوند.
- Permission Center، rationale و مسیر بازیابی روشن باشد؛ قفل هرگز باعث حذف یا قفل دائمی داده نشود.
- **وابستگی:** هسته domain موجود. **وضعیت:** Ready.

## 16. O2 — Widget، quick capture و Tile
- Today/Next task snapshot با empty/stale state نمایش داده شود و پس از تغییر داده به‌روز بماند.
- quick capture فقط task یا trade note بی‌خطر بسازد؛ هیچ order action نداشته باشد.
- Quick Settings Tile فقط navigation یا capture امن ارائه کند؛ متن حساس روی lock screen نمایش داده نشود.
- process death، update، privacy و disabled-module tests اضافه شوند.
- **وابستگی:** Today و MODULES-SMART. **وضعیت:** Ready.

## 17. O4 — Tablet/Foldable و تنظیمات حرکتی
- window size classes، fold/unfold، multi-window و adaptive navigation پشتیبانی شوند.
- dynamic color اختیاری باشد و semantic contrast در light/dark حفظ شود.
- reduced-motion preference تمام transitionها و progress animationها را پوشش دهد.
- RTL/LTR، TalkBack و font scale در اندازه‌های مختلف صفحه تست شوند.
- **وابستگی:** Design System v2. **وضعیت:** Ready.

## 18. O6 — پشتیبان‌گیری زمان‌بندی‌شده
- WorkManager محلی و بدون foreground service/INTERNET برای backup زمان‌بندی‌شده استفاده شود.
- SAF URI انتخاب‌شده کاربر با grant قابل revoke، atomic temp/replace و recovery مدیریت شود.
- آخرین backup status و هشدار «N روز بدون پشتیبان» صادقانه نمایش داده شود.
- retry، process death، reboot، storage full، SAF revoke و restore tests اضافه شوند.
- **وابستگی:** Backup/Restore فعلی. **وضعیت:** Ready.

## 19. O7 — یادآور زمینه‌ای
- ruleهای opt-in فقط از داده محلی و با rate limit ساخته شوند.
- quiet hours، dedupe، timezone، notification channel و snooze قابل تنظیم باشند.
- revoke/disable و تغییر timezone تست شوند؛ reminder هرگز completion یا انجام فعالیت را ثبت نکند.
- **وابستگی:** Planner و notification lifecycle. **وضعیت:** Ready.
