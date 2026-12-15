# استاندارد طراحی UI/UX — Native Android

> بازبینی: 2026-12-12  
> محدوده: فقط رابط Native با Kotlin و Jetpack Compose. WebView، CSS و PWA خارج از نقشه راه اپلیکیشن‌اند.

## وضعیت فعلی

- پایهٔ semantic design system، palette، typography mapping، shape/spacing/motion tokens و component gallery در مخزن یکپارچه شده است.
- جست‌وجوی تنظیمات فارسی/انگلیسی به رابط افزوده شده است.
- تست رگرسیون RTL و Font Scale بزرگ برای Today/Planner اضافه شده است.
- مهاجرت تمام Feature screenها به توکن‌های مشترک و بازبینی بصری سراسری هنوز کامل نیست.
- تست Trading RTL/Font Scale اصلاح شده و با CI موفق شده است؛ این تست خودکار، جایگزین QA گوشی واقعی نیست.
- تست‌های Today و Trading، fontScale 1.3 و RTL را پوشش می‌دهند؛ P4 نیز missing-data state گزارش زندگی/سلامت، RTL/fontScale 1.8 برای Personal، Wellness، Reports، Backup و Welcome/Onboarding و مسیر بازگشایی Welcome از Settings را پوشش می‌دهد. full Heavy matrix، TalkBack و QA دستگاه همچنان پذیرش جداگانه‌اند.
- فایل‌های Vazirmatn Regular/Medium/SemiBold/Bold و Inter Variable در `app/src/main/res/font/` bundle شده‌اند؛ `TraderTypography` و `TraderLatinFontFamily` آن‌ها را مصرف/ارائه می‌کنند. Attribution در Settings به‌صورت قابل مشاهده نمایش داده می‌شود و تست `settingsShowBundledFontAttributionAndLicense` آن را بررسی می‌کند. متن کامل SIL OFL 1.1 برای هر دو خانواده در `docs/licenses/` و فهرست منابع در `docs/FONTS.md` موجود است. بنابراین انتساب فونت در رابط و مستندات انجام شده؛ QA بصری/دسترسی‌پذیری Settings همچنان بخشی از پذیرش سراسری UX است.

## اصول طراحی

1. **Native-first:** تمام صفحه‌ها و تعاملات محصول با Compose و APIهای بومی Android.
2. **Persian RTL واقعی:** ترتیب layout، آیکون، متن، gesture، اعداد و مقادیر مختلط فارسی/لاتین درست باشد.
3. **Financial LTR:** قیمت، حجم، نماد، P/L، درصد و کد ارز جهت LTR و قالب عددی پایدار داشته باشند.
4. **Mobile-first:** چیدمان برای گوشی کوچک و استفاده با یک دست؛ بدون اسکرول افقی ناخواسته.
5. **وضوح سلسله‌مراتب:** اقدام بعدی و وضعیت روز سریع دیده شوند؛ جزئیات در صفحات تخصصی.
6. **بازخورد صادقانه:** Empty/Loading/Error/Disabled/Permission-required به‌وضوح تفکیک شوند.
7. **Accessibility:** TalkBack، semantics، focus، contrast، touch target و font scaling از ابتدا بخشی از طراحی‌اند.
8. **No regressions:** تغییر ظاهر نباید ذخیره‌سازی، اعلان، ژورنال، Backup یا Navigation را مختل کند.

## زبان بصری و Theme

جهت بصری: Professional, Minimal, Dark Trading & Productivity.

- Navy/Charcoal برای پس‌زمینه و سطوح تیره.
- Teal/Emerald برای Primary action و وضعیت فعال.
- رنگ‌های موفقیت/هشدار/خطا فقط برای معنای واقعی؛ رنگ به‌تنهایی حامل معنی نباشد.
- تم‌های System، Light، Dark و AMOLED در `Theme.kt` پیاده‌سازی شده‌اند و از semantic Material 3 roles در `Color.kt` استفاده می‌کنند.
- `TraderAmoledPalette` پس‌زمینه و سطح true-black دارد؛ `TraderColorContrastTest` نسبت حداقل 4.5:1 را برای جفت‌های متنی اصلی در هر سه palette (Light/Dark/AMOLED) بررسی می‌کند. مهاجرت همه Screenها به این نقش‌ها و بررسی بصری همچنان باز است.
- توکن‌های Theme در کد منبع Compose مرجع نهایی‌اند؛ این سند جایگزین سورس token نیست.

## Typography و Locale

- فارسی از Vazirmatn و محتوای صریحاً لاتین/عددی از Inter استفاده می‌کند؛ هر دو فونت به‌صورت محلی bundle شده و تحت SIL OFL 1.1 هستند. انتساب و مجوز فونت در Settings قابل مشاهده است و با تست خودکار بررسی می‌شود؛ پذیرش بصری/دسترسی‌پذیری کامل Settings همچنان باز است.
- وزن/اندازه متن از Material 3 typography roles پیروی کند؛ اندازه‌های محلی و Hardcoded تا حد ممکن حذف شوند.
- 1.0x، 1.3x و 1.8x font scale بررسی شود. تست خودکار Today و Trading در 1.3x، جهت RTL را نیز صریحاً تثبیت و assert می‌کند. این پوشش به معنی تأیید سایر مقصدها یا QA روی دستگاه واقعی نیست.
- اعداد و واحدهای مالی LTR؛ متن پیرامونی فارسی RTL؛ از bidi isolation/semantic formatting متناسب استفاده شود.
- تاریخ و زمان با timezone انتخاب‌شده کاربر نمایش داده شوند؛ زمان بروکر مستقل از timezone دستگاه بماند.

## Spacing، Shape و Motion

- از توکن‌های `TraderSpacing` برای فاصله‌های پرتکرار استفاده شود:
  - 4dp → xs
  - 8dp → sm
  - 10dp → formGap (فرم‌ها)
  - 12dp → md
  - 14dp → sectionGap (فاصله بخش‌ها)
  - 16dp → lg
  - 20dp → xl
  - 24dp → xxl
  - 32dp → xxxl
- مقادیر component geometry، icon size، divider، bounded height و touch target spacing محسوب نمی‌شوند؛ آن‌ها را بدون بررسی قرارداد به توکن تبدیل نکن.
- Radius و elevation محدود و هم‌خانواده باشند.
- Motion کوتاه، هدفمند و قابل کاهش؛ از حرکت تزئینی دائمی پرهیز شود.

## Components و Screen states
### Components v2 — foundation

پیاده‌سازی پایه در `app/src/main/java/ir/trader/journal/ui/components/v2/` قرار دارد و منطق مستقل از UI در `domain/presentation/TraderPresentation.kt` است.

- `TraderHeroCard`، `TraderStatTile` و `TraderPnlText` برای هدر روز و سنجه‌های مالی؛ `TraderSparkline` فقط داده‌های ثبت‌شده را رسم می‌کند و با کمتر از دو نقطه پیام خالی نشان می‌دهد.
- `TraderStepper`، `TraderChoiceChips` و `TradeReviewContent` ورودی‌های انتخابی و بدون تایپ را فراهم می‌کنند.
- `TradingProfilesSection` از Card، AlertDialog اسکرول‌پذیر، OutlinedTextField، FilterChip و actionهای مجزای draft/confirm/archive در Material 3 استفاده می‌کند. `TradeEditorDialog` با FilterChip پروفایل‌های فعال/تأییدشده را انتخاب و وضعیت لینک تاریخی آرشیوشده را جداگانه نمایش می‌دهد؛ preview advisory در همان فرم و بدون دست‌کاری فیلد volume رندر می‌شود. مقادیر مالی/فنی LTR هستند؛ Compose tests هر دو مسیر را مستقیماً با `setContent` پوشش می‌دهند. TalkBack و QA فیزیکی جداگانه بازند.
- `ReportAccountGroup` نام حساب را از profile محلی resolve می‌کند؛ وقتی profile تاریخی در دسترس نیست label امن نشان می‌دهد و currency مستقل هر گروه را کنار metricها نمایش می‌دهد. گروه‌های دارای profile ID از legacy aliasها جدا هستند.
- `TradeClosedEditDialogContent` و `TradeEditRevisionHistory` محتوای فرم/تاریخچه را بدون state داخلی یا persistence رندر می‌کنند؛ `TradeManualMarkDialogContent` و `TradeManualMarkClearAction` قیمت دستی/پاک‌سازی را با immutable state و callbackهای تزریقی می‌گیرند. ورودی عددی LTR است؛ direct Compose و host/state/callback tests سبز هستند و `TradingScreen` میزبان را متصل می‌کند. Dialog-window assertion در Fast Gate قرار نمی‌گیرد و در صورت نیاز فقط Heavy است.
- `TraderSkeletonBlock` و `Modifier.traderEnter(index)` برای loading و ورود کوتاه لیست‌ها؛ `rememberReducedMotion()` حرکت را با تنظیم سیستم کاهش می‌دهد.
- `traderSemanticColors()` نقش‌های سود/ضرر/هشدار/خنثی را از palette روشن و تیره می‌گیرد. کنتراست WCAG AA و قواعد pure-domain در تست JVM پوشش داده شده‌اند.
- این ادغام، **foundation** است؛ اتصال صفحه‌های Today، Trading/Reports، مرور معامله، Settings و Welcome/Modules در گروه‌های مستقل UI-V2.2 تا UI-V2.6 در `PLAN.md` انجام می‌شود. وجود component به معنی تکمیل screen integration یا Device QA نیست.


کامپوننت‌های مشترک باید قرارداد روشن برای padding، semantics، enabled/disabled، loading و error داشته باشند. صفحه‌های اصلی باید حالت‌های زیر را پوشش دهند:
- Normal و selected
- Loading و refreshing
- Empty/no data
- Error/retry
- Permission required/denied/revoked
- Disabled module/dependency unavailable
- Save success و destructive confirmation

هیچ کنترل تزئینی یا بدون action واقعی نباید در رابط بماند.

## Accessibility و QA matrix

| محور | پوشش لازم |
|---|---|
| Direction | Persian RTL، English LTR و متن مختلط |
| Financial values | قیمت/نماد/P&L/درصد/کد ارز با LTR پایدار |
| Font scale | 1.0x، 1.3x، 1.8x؛ تست خودکار 1.3x برای Today و Trading حاضر است؛ سایر مقصدها و بررسی 1.0x/1.8x همچنان در ماتریس پذیرش باقی‌اند |
| TalkBack | ترتیب focus، label، role، state و action |
| Touch target | هدف حداقل 48dp؛ استثناها مستند شوند |
| Contrast | متن و وضعیت‌ها در Light/Dark/AMOLED؛ تست خودکار WCAG AA برای جفت‌های اصلی |
| Layout | عرض‌های کوچک و بزرگ، landscape و insetها |
| Motion | reduced motion و عدم حرکت مزاحم |
| Screens | Today، Planner، Calendar، Settings، Wellness، Personal، Trading و Reports |

## Visual regression

- Roborazzi baseline فقط پس از بازبینی screenshot مورد انتظار تغییر کند.
- baseline جدید از Native Compose screen واقعی ثبت شود؛ mockup یا تصویر طراحی به‌عنوان QA runtime معرفی نشود.
- Verify روی آخرین SHA الزامی است.
- Robolectric/Compose UI tests تست خودکارند؛ TalkBack، performance، battery/background و rendering گوشی نیازمند Device QA هستند.

## معیار پذیرش UX

1. همه صفحه‌های اصلی از semantic tokens مشترک پیروی کنند.
2. هیچ متن فارسی بریده/وارونه و هیچ مقدار مالی با جهت نادرست نمایش داده نشود.
3. فونت بزرگ و scroll reachability در تمام مسیرهای اصلی برقرار باشد.
4. حالت‌های Empty/Error/Disabled/Permission-required طراحی و تست شوند.
5. کنترل‌ها accessible و دارای action واقعی باشند.
6. screenshotهای مورد انتظار روی exact head verify شده و QA فیزیکی جداگانه ثبت شود.

Tracking: [PLAN.md](PLAN.md) UX-00…UX-07 و [STATUS.md](STATUS.md).
