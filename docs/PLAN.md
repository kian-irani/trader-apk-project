# برنامه اجرای پروژه — گروه‌های باز

Next action: inspect exact-SHA Heavy JUnit artifact for code SHA dd7f753 and verify Settings/Personal viewport and Tehran semantic substring fixes. Keep Compose runtime and remaining page regressions open until Heavy evidence. Dependency Review HTTP 403 remains owner-only; O4 hinge/occlusion remains separate and uses stable APIs only.

> این سند صف اجرایی واحد است؛ گروه‌های تکمیل‌شده در Plan باقی می‌مانند و وضعیت آن‌ها فقط پس از CI سبز روی همان commit بسته می‌شود.
> محصول Native Android با Kotlin/Compose/Room/DataStore، فارسی‌محور و Offline-first است.
> ترتیب گروه‌ها اولویت اجراست؛ هر تسک با commit کوچک روی main، تست و گیت exact-head تحویل می‌شود.

## 0. REPOSITORY-RESCUE — بازگردانی نظم مخزن و تعیین تکلیف کارهای موجود
**وضعیت: Done — تمام آیتم‌های REPOSITORY-RESCUE تا RESCUE-5.4 تکمیل و روی main تأیید شدند؛ hostهای closed-edit و manual-mark به TradingScreen متصل‌اند و Fast Gate دقیق سبز است.**

- [x] RESCUE-0: ممیزی وضعیت main و CI، درخواست باز، وضعیت Room/backup/toolchain/SDK/resources، ۶۶ شاخه با مقایسهٔ تازه و ۱۱۶ تگ archive/ در `docs/reports/DOCS-AUDIT.md` ثبت شد؛ گزارش قبلی فقط snapshot تاریخی است.
- [x] RESCUE-1: Fast Gate، Legacy archive validation و Workflow lint در pushهای main اجرای قبلی را لغو نمی‌کنند؛ لغو فقط برای pull_request است. Pages عمداً latest-deployment-wins دارد و screenshot-baseline-commit فقط دستی اجرا می‌شود؛ validator و Workflow lint سبز هستند.
- [x] RESCUE-2.1: بازنویسی `AGENTS.md` (کمتر از ۸۰ خط) و Operating Manual Revision 4 با مدل main-only و ۱۴ بخش؛ حفظ Hard Rules، D1–D13، Fast/Heavy gates، Room/Backup/MT5، UX و owner-only.
- [x] RESCUE-2.2: هم‌راستاسازی AGENTS/Operating Manual، دو contribution guide، docs hub/structure/decisions، REPO-SETTINGS و REPOSITORY_PROFILE با main-only؛ تنظیمات GitHub به‌عنوان unverified/owner-only و قواعد Fast Gate، منع force-push/deletion و bypass محدود bot مستند شد.
- [x] RESCUE-2.3: READMEهای دوزبانه، BUILD_AND_TEST، MASTER_ROADMAP، FEATURES و ARCHITECTURE با direct-main/exact-SHA هماهنگ شدند؛ ارجاعات عددی PR از DESIGN_SYSTEM و METATRADER-LOGGING حذف شد؛ Changelog به یک Unreleased تبدیل، phase-report template به docs hub لینک و DOCS-AUDIT تازه شد.
- [x] RESCUE-2.4: workflow قدیمیِ تگ‌ساز فقط manual/read-only است؛ script یک‌بارهٔ قدیمی هیچ refی را ایجاد یا حذف نمی‌کند؛ validator، Node policy test و Python retry tests سیاست no-new-tags را enforce می‌کنند و guardهای safe reference cleanup حفظ شده‌اند.
- [x] RESCUE-2.5: بازبینی PLAN بر پایهٔ ممیزی شواهد؛ حفظ ترتیب و محدودهٔ گروه‌ها، افزودن یک Next action روشن، نرمال‌سازی وضعیت‌ها و ثبت تعارض workflow تگ‌ساز به‌عنوان task جدا.
- [x] RESCUE-3 review: the reserved draft is closed unmerged; its head commit remains retrievable by SHA. Its unique M3–M4 value is accepted for main-only re-derivation; no old schema/migration artifacts were copied.
- [x] RESCUE-4.1: بازبینی همهٔ ۶۶ شاخهٔ non-main و ثبت شواهد C0–C4 در `docs/reports/BRANCH-REVIEW.md`؛ نتیجه C1=32، C2=6، C4=28، C0/C3=0. هیچ شاخه‌ای کورکورانه port نشد.
- [x] RESCUE-4.2: وضعیت پس از حذف بررسی شد: فقط `main` باقی است، manifest کاملاً comment-only است، `.github/dependabot.yml` وجود ندارد، هیچ PR بازی باقی نمانده و safe reference-cleanup workflow روی SHA دقیق با `0 deleted / 1 preserved (main)` موفق شد؛ هیچ ref/tag دستی ساخته یا حذف نشد. وضعیت کامل و شواهد در `docs/reports/REPO-STATE-2026-12-15.md` است.
- [x] RESCUE-4.3: factual documentation was reconciled with current Room/backup source and MT5 code; D14/D15 were restored in DECISIONS and the completed D15 handoff was reflected in REPO-SETTINGS. Room v15, backup codec v12 with backward decode v1–v11, exact account+source-ticket matching, full-volume DEAL auto-apply, before/after audit/Undo and explicit profile confirmation before sizing are documented.
- [x] RESCUE-5.1: محتوای stateless و مستقل از persistence برای فرم و تاریخچهٔ ویرایش معاملهٔ بسته، ثبت قیمت دستی و action پاک‌سازی استخراج شد؛ state و callbackها از طریق immutable state/callback objects تزریق می‌شوند؛ JVM regression نگاشت فیلدهای تاریخچه و timezone formatter در Fast Gate سبز است.
- [x] RESCUE-5.2: محتوای history، فرم معاملهٔ بسته، manual-price و actionهای clear با `composeTestRule.setContent` مستقل از TradingScreen تست شدند؛ ۶/۶ تست در Fast Gate اجرا و PASS شدند (۰ failure، ۰ skipped).
- [x] RESCUE-5.3: immutable host-state transitions برای closed-trade/manual-mark eligibility، انحصار یک dialog فعال و dismiss idempotent؛ تمام ۱۲ callback و ۴ callback قیمت دستی به‌صورت مستقل تست شدند؛ ۱۱/۱۱ تست در Fast Gate PASS، بدون حذف/تضعیف assertion.
- [x] RESCUE-5.4: اتصال host/dialogهای closed-edit و manual-mark به TradingScreen؛ وضعیت و callbackها مستقل از Dialog window تست شدند؛ Android Debug + Room schema روی exact main commit سبز است. بررسی Dialog-window از Fast Gate خارج و فقط در صورت نیاز در Heavy انجام می‌شود.

## 1. UI-I18N — انتقال کامل متن UI به Android resources
**وضعیت: In Progress — اسکن کامل Native UI tree و parity منابع سبز؛ Fast Gate روی exact main با ۴۹۳ تست/۷۲ suite، صفر failure/error/skip، build APK و Room snapshots 1..15 سبز است؛ Compose runtime در Heavy و audit صفحه‌ای RTL/font-scale/accessibility هنوز باز است.**

- [x] جایگزینی labelهای مقصدها با @StringRes و stringResource؛ آیکون‌ها مستقل از متن باشند.
- [x] انتقال عنوان بالای اپ، Back/Settings، labelهای ورودی Today و خطای قالب گم‌شده به منابع جفت‌شده values/strings.xml و values-fa/strings.xml.
- [x] مهاجرت کامل متن‌های نمایشی Wellness (Workout، Hydration، Nutrition و Focus)، پیام‌های خطا/خالی/بارگذاری، فرم‌ها و دیالوگ‌های حذف/ویرایش به ۱۰۴ کلید جفت‌شده؛ تست مسیر انگلیسی و حفظ رفتار داده‌ها.
- [x] مهاجرت Sleep، Habits و Reminders در LifeScreens شامل Health Connect permission/status/errors، فرم عادت/یادآور و روزهای هفته به ۶۷ کلید جفت‌شده؛ تست UI انگلیسی هر سه بخش.
- [x] حذف متن Placeholder قدیمی و بلااستفادهٔ مقصدها که با وضعیت Native فعلی تعارض داشت.
- [x] اعمال settings.localeTag روی Android Configuration/LocalContext و هم‌زمانی زبان متن با RTL/LTR؛ تست resolve واقعی رشتهٔ Today در en و fa و حفظ fontScale/ابعاد پنجره.
- [x] افزودن کنترل برابری کلیدهای English/Persian و اسکنر Kotlin برای string literal فارسی/عربی، از جمله raw string و Unicode escape؛ تست کامنت، char literal و escape.
- [x] اتصال اسکنر و تست policy به validate-native-quality.py؛ scope اکنون Navigation، Wellness، Life، Personal/Finance، Reports، Backup/Restore، تمام فایل‌های Onboarding/Settings، پنج فایل Planner و Mt5InboxEditDialog/Mt5NotificationDialogHost است؛ featureهای بعدی پس از مهاجرت افزوده می‌شوند.
- [x] گسترش اسکنر به تمام ۸۴ فایل Kotlin در app/src/main/java/ir/trader/journal/ui/**/*.kt؛ Fast Gate بدون --paths اجرا شد و صفر literal فارسی/عربی یافت؛ برابری resource keyها تأیید شد.
- [x] مهاجرت Today/Dashboard به منابع جفت‌شده و پوشش تست locale.
- [x] مهاجرت Personal/Finance به منابع جفت‌شده، انتقال متن‌های validation/error/empty/loading و تست Compose برای locale انگلیسی و فارسی.
- [x] مهاجرت Reports (Life/Wellness/Finance) به منابع جفت‌شده و تست locale انگلیسی/فارسی، توضیح تفکیک ارز و حالت‌های خالی.
- [x] مهاجرت Backup/Restore: عنوان‌ها، گذرواژه، validation، وضعیت/خطا، preview، warning و تأیید restore به منابع جفت‌شده منتقل شدند؛ English-locale Compose regression و Fast Gate دقیق موفق‌اند.
- [x] مهاجرت Onboarding/Settings: header راه‌اندازی، برچسب‌ها و تنظیمات، جست‌وجوی دوزبانهٔ بخش‌ها/ماژول‌ها، MT5 consent و Permission Center به منابع جفت‌شده منتقل شدند؛ English-locale regression و اسکن تمام فایل‌های onboarding موفق‌اند.
- یادداشت آزمون: شناسه‌های تست چیپ‌های گروه تنظیمات اکنون با شناسهٔ واقعی گروه ساخته می‌شوند؛ Fast Gate روی commit اصلاح، ۴۹۳ تست/۷۲ گزارش را بدون شکست اجرا کرد و APK و snapshotهای Room را ساخت؛ اجرای Compose assertions این صفحه همچنان Heavy-only و runtime-تأییدنشده است.
- [x] مهاجرت صفحه‌های Planner و Daily Checklist: برچسب‌ها، خلاصه‌ها، empty/loading، stateهای فعالیت و فرمت تاریخ با منابع دوزبانه؛ English-locale regression و اسکن سورس موفق‌اند.
- [x] مهاجرت TaskEditorDialog و PlannerTemplateGenerationDialog: فرم، validation، خطاهای ذخیره/حذف، preview، conflict، template edit/delete و confirmation به منابع جفت‌شده منتقل شدند؛ خطاهای action-time از `stringResource` locale فعال Compose resolve می‌شوند؛ fixtureهای انگلیسی Planner با `TraderJournalTheme(localeTag = "en-US")` صریح اصلاح شدند و Fast Gate دقیق سبز است؛ اجرای Compose runtime در Heavy هنوز تأیید نشده است.
- [x] مهاجرت دیالوگ‌های MT5 inbox edit، clear-history، import-open و import-close به منابع جفت‌شده؛ validation و توضیحات exact-account/explicit-confirmation حفظ شدند؛ چهار English-locale regression اضافه و Fast Gate دقیق سبز شد.
- [x] رفع خطای کامپایل Fast Gate در TradeEditorProfileSelectionTest با حذف importهای تکراری Configuration، Locale و Compose؛ همهٔ regression testها حفظ شدند و اجرای exact-head سبز شد.
- [x] مهاجرت TradeEditorDialogs، TradeManagementDialogHost و trading accessibility strings به منابع جفت‌شده؛ validation هنگام Save از منابع locale فعال Compose resolve می‌شود؛ fixtureهای انگلیسی Trade Editor و چهار دیالوگ MT5 locale را صریح به Theme می‌دهند؛ MT5 ticket با assertion انگلیسی در TradingScreen پوشش داده شد. Fast Gate دقیق سبز؛ اجرای Compose runtime در Heavy باقی است.
- [x] انتقال متن‌های داخلی DesignSystemGallery و اعلان دسترس‌پذیری metric card، stat tile و stepper به منابع جفت‌شده؛ تست‌های locale انگلیسی اضافه شدند و مقادیر ساختگی balance/win-rate به placeholder تبدیل شدند. جداکنندهٔ TalkBack در منابع en/fa با `\u0020` صریح حفظ شده و تست‌های SessionClock/Personal fragmentهای توضیح کامل semantics را بررسی می‌کنند؛ Fast Gate سبز، Heavy هنوز در حال اجراست.
- [x] انتقال DateFormatter به الگوهای جفت‌شدهٔ تاریخ بلند جلالی، ماه/سال و مدت؛ استفادهٔ مجدد از آرایه‌های ماه/روز دوزبانه و پوشش تست JVM برای فرمت فارسی و انگلیسی.
- [x] توضیح TalkBack پیش‌نمایش تغییرات MT5 به جملهٔ کامل جفت‌شدهٔ en/fa منتقل شد؛ regression جداگانه برای عبارت اتصال هر دو زبان افزوده شد.
- [x] تاریخ و ساعت رکورد خواب و زمان شروع تمرین تکمیل‌شده با locale فعال قالب‌بندی می‌شوند؛ چهار regression Compose برای fa/en در Sleep و Workout اضافه شد.
- [x] تاریخ/زمان جلسهٔ فعال Workout، Focus، Hydration و Nutrition از locale فعال تنظیمات پیروی می‌کند؛ regressionهای fa/en برای timestampهای Wellness اضافه شدند.
- [x] ردیف نوع وعده و زمان Nutrition از resource جفت‌شده استفاده می‌کند و آخرین فراخوانی DateFormatter بدون locale صریح حذف شد.
- [x] قالب‌بندی زمان‌های نمایشی Planner، Daily Checklist و Today با locale فعال؛ ورودی TaskEditor با formatter اصلی HH:mm لاتین حفظ شد؛ تست JVM formatter در Fast Gate اجرا و PASS شد؛ regressionهای Compose fa/en اضافه و compile شدند.
- [x] ساعتِ فهرست یادآورها با locale فعال قالب‌بندی می‌شود؛ ورودی و parsing ساعت یادآور همچنان HH:mm لاتین است؛ regressionهای Compose fa/en اضافه و compile شدند.
- [x] اصلاح test-host هفت کلاس Compose/Robolectric با تزریق `LocalActivityResultRegistryOwner` از Activity واقعی؛ هیچ تست یا assertion حذف/تضعیف نشد؛ Fast Gate روی exact main با ۴۸۹ تست/۷۱ suite، صفر failure/error/skip، assembleDebug و Room snapshots 1..15 سبز شد.
- [x] آزمون‌های خالص JVM برای `DateFormatter` صریحاً `fa-IR` و `en-US` را برای تاریخ/زمان Jalali/Gregorian و timezone بررسی می‌کنند؛ فایل از درخت `ui/` به `domain/presentation` منتقل شد تا Fast Gate هر دو تست را اجرا کند؛ exact-head با ۴۹۱ تست/۷۲ suite و صفر failure/error/skip سبز شد.
- [ ] اجرای Heavy validation روی exact main پس از اصلاح Activity Result owner و اصلاح مستقل شکست‌های باقی‌مانده از نخستین خطای علّی؛ ابزار فعلی connector برای workflow_dispatch موجود نیست و اجرای مجدد SHA قدیمی جایگزین نمی‌شود؛ Dependency Review به دلیل مجوز GitHub (403) owner-only است.
- [ ] اجرای Compose regressionهای fa/en برای Planner/Checklist/Today، SessionClock، DailyTimeline، ReminderSection، TradingReportsScreen، FullAppBackupScreen، LifeAndFinanceReportsScreen، PersonalScreens، TradingProfilesSection، Mt5ChangePreviewCard، WellnessScreensTest، DesignSystemGalleryTest و TraderV2ComponentsTest در Heavy؛ Gallery/StatTile با resources جفت‌شده fa/en، Review با choice/save tag و تست system animator observer با AtomicBoolean و بررسی مقدار واقعی Settings.Global اصلاح شده‌اند؛ viewport assertionهای Settings/Personal نیز به scroll parent متصل شدند؛ runtime همه کلاس‌ها Heavy-only و روی exact main هنوز تأیید نشده است؛ connector ابزار workflow_dispatch ندارد، پس اجرای stale SHA جایگزین نمی‌شود.
- [ ] برای هر صفحه: متن عادی، placeholder، validation/error، empty/loading/permission state، accessibility description و محتوای dialog را استخراج کن؛ interpolation و %1$s/%1$d در دو locale یکسان بماند.
- [x] محور ساعت heatmap گزارش و ساعت در اعلان دسترس‌پذیری با locale فعال قالب‌بندی می‌شوند؛ ساعت ۰۰ تا ۲۳ و ترتیب LTR محور حفظ شده است؛ regressionهای fa/en اضافه و compile شدند؛ تست Teheran SessionClock اکنون fragment `13:30` را از توضیح کامل بررسی می‌کند.
- [ ] تاریخ/عدد/ارز/جهت سایر بخش‌ها از locale و LTR/RTL پیروی کند؛ نام نماد، ticket و شناسهٔ فنی ترجمه نشود.
- [x] timestamp خروجی Backup preview با تاریخ/ساعت timezone دستگاه و locale فعال نمایش داده می‌شود؛ تعداد جدول‌ها و شمارش یادآورها با ارقام locale قالب‌بندی می‌شوند؛ schema version و نام جدول‌ها شناسهٔ فنی باقی می‌مانند؛ regressionهای Compose fa/en اضافه و compile شدند.
- [x] مقادیر مالی Finance و شمارنده‌های sleep/habit و calories در گزارش‌های Life/Wellness با رقم‌های locale فعال نمایش داده می‌شوند؛ جداکننده‌های عددی ثابت و جهت LTR مبالغ حفظ شده‌اند؛ آزمون JVM مستقل fa/en در Fast Gate سبز است و assertion رابط مالی برای ارقام فارسی به‌روزرسانی شد؛ اجرای Compose همچنان Heavy-only است.
- [x] مبالغ خلاصه و فهرست Personal Finance با ارقام و گروه‌بندی locale فعال و دقت اعشاری ISO currency نمایش داده می‌شوند؛ مقدار/کد ارز LTR است؛ ورودی قابل‌ویرایش و تبدیل ارقام فارسی برای parsing حفظ شد؛ تست JVM fa/en و regression رابط فارسی افزوده و Fast Gate دقیق سبز شد.
- [x] شمارنده‌های پیشرفت Today، خلاصه Planner و شمارنده Checklist با `formatReportNumber` و `localeTag` صریح نمایش داده می‌شوند؛ placeholderهای دوزبانه به `%s` تغییر کردند و regressionهای فارسی برای تعداد/درصد و انگلیسی برای متن پیشرفت حفظ شدند؛ Fast Gate دقیق سبز شد.
- [x] شمارنده‌ها و مدت‌های باقی‌ماندهٔ گزارش‌های Wellness (تعداد تمرین، حجم hydration، وعده‌ها و focus، مدت Workout/Focus) و تعداد تراکنش‌های Finance با ارقام locale فعال قالب‌بندی می‌شوند؛ placeholderهای جفت‌شدهٔ منابع به نوع String تغییر کردند و regressionهای عددی fa/en اضافه شدند؛ اجرای Compose همچنان Heavy-only است.
- [x] شمارنده‌های Hydration/Nutrition/Workout/Focus و ورودی‌های عددی مرتبط با ارقام locale فعال قالب‌بندی می‌شوند؛ ورودی‌های حجم و وزن و پارامترهای تمرین ارقام فارسی/عربی و جداکننده اعشار فارسی را قبل از parsing نرمال می‌کنند؛ regressionهای fa/en دو زبان در Fast Gate اضافه شدند.
- [x] متن‌های Health Connect rationale و کانال/اکشن‌های notification بومی به منابع جفت‌شدهٔ en/fa مهاجرت کردند؛ localization guard کامل و پاریتی کلیدها سبز است.
- [x] پیشرفت Habit و مدت خواب با ارقام locale فعال نمایش داده می‌شوند؛ ورودی عددی هدف Habit جهت LTR دارد و ارقام فارسی/عربی به ASCII و جداکنندهٔ اعشار فارسی به نقطه نرمال می‌شوند؛ Compose regressionهای fa/en برای مدت خواب و ثبت هدف ۸٫۵ با ورودی فارسی اضافه و در Fast Gate کامپایل شدند؛ اجرای UI همچنان Heavy-only است.
- **پذیرش:** اسکن کامل UI بدون --paths موفق؛ resource key parity و formatter tests سبز؛ در locale انگلیسی هیچ متن فارسی از UI code ظاهر نشود.

## 2. O4 — Tablet, Foldable و adaptive navigation
**وضعیت: In Progress — adaptive shell با APIهای stable و فعلی حفظ شده؛ Today و Trading در >=840dp دوپنلی هستند و compact flow حفظ می‌شود؛ fold/hinge و Heavy/device acceptance هنوز باز است.**

- [x] نسخهٔ alpha و dependency ناسازگار به main وارد نشد؛ compileSdk 36 و AGP 8.13 حفظ می‌شوند.
- [x] پیاده‌سازی NavigationBar در Compact و NavigationRail در Medium/Expanded با APIهای موجود و سازگار با Material3 BOM فعلی؛ بدون ارتقای toolchain صرفاً برای یک shell.
- [x] حفظ route selection، module gating، back-stack save/restore و state حین resize در adaptive shell موجود؛ test threshold Compact/Medium/Expanded اضافه و در Fast Gate قرار گرفت.
- [x] محدودیت عرض محتوای تبلت با حداکثر 1200dp در adaptive shell؛ فاصله‌گذاری و weight موجود حفظ شدند تا کارت‌ها کش‌آمده نشوند.
- [x] Today و Trading دوپنلی در فضای Expanded با حفظ state؛ compact همان جریان تک‌ستونه. Today از >=840dp برنامه/Timeline را در pane اصلی و Life/Wellness/Personal را در pane دوم نشان می‌دهد؛ Trading کنترل‌ها/profile/summary/setup/MT5/filter را در pane اصلی و History را در pane دوم نشان می‌دهد؛ هر دو تا 839dp fallback تک‌ستونه دارند، scroll state paneها و `LazyListState` تاریخچه hoisted هستند؛ boundaryهای JVM 839/840 در Fast Gate سبز است.
- [ ] fold/unfold، hinge/occlusion و tabletop با آگاهی از occlusion؛ تغییر LocalConfiguration عرض برای resize/multi-window دو layout فعلی را recompute می‌کند، اما hinge geometry در dependencies فعلی موجود نیست؛ WindowManager اضافه نشده تا محدودیت dependency نقض نشود.
- [ ] Compose tests برای Compact/Medium/Expanded، RTL/LTR و restore state؛ screen-level tests برای Today در 599/839/840dp، Trading در 839/840dp و حفظ selected date/open review sheet طی resize در همان composition نوشته شده‌اند؛ fixture جهت Trading اکنون LocalLayoutDirection را پس از Theme اعمال می‌کند تا RTL/LTR واقعاً اعمال شود؛ Fast Gate روی exact main سبز است اما runtime این کلاس‌ها Heavy-only و هنوز اجرا نشده؛ foldable/tablet smoke/screenshot نیازمند Heavy/device QA است.
- یادداشت اجرایی: اقدام ثبت دستی معامله با tag پایدار `trade_add` در پنل اصلی بازگردانده شد و از ویرایشگر محلی موجود و resource جفت‌شدهٔ `trade_editor_new_title` استفاده می‌کند؛ Fast Gate روی SHA اصلاحی سبز است. چون Heavy run `7c09ffc` پیش از این commit اجرا شد، runtime این مسیر جدید هنوز تأیید نشده است.
- **رفع Blocked:** انتخاب API موجود و stable روی baseline فعلی، سپس اجرای exact-head Android Debug + Room schema قبل از ادغام.

## 3. UI-MOTION — حرکت هدفمند و reduced-motion کامل
**وضعیت: In Progress — ترجیح محلی، تنظیم سیستم و اجزای motion موجود در یک سیاست مشترک قرار گرفته‌اند.**

- [x] inventory کد Native: انیمیشن‌های اجرایی فعلی در TraderHeroCard (progress) و TraderMotionV2 (list entrance/skeleton) هستند؛ AnimatedVisibility/AnimatedContent یا transition مستقل دیگری در feature source یافت نشد.
- [x] افزودن ترجیح محلی reduceMotion با پیش‌فرض خاموش در AppSettings/DataStore و کنترل Settings > Appearance؛ هیچ Room/schema یا backup تغییر نکرد.
- [x] ترکیب ترجیح محلی با Settings.Global.ANIMATOR_DURATION_SCALE؛ تنظیم سیستم با مقدار صفر همیشه کاهش حرکت را فعال می‌کند، حتی اگر preference محلی خاموش باشد.
- [x] مشاهدهٔ تغییر Animator duration scale در زمان اجرا با ContentObserver و آزادسازی observer در onDispose.
- [x] list entrance هنگام تغییر preference دوباره‌سازی می‌شود؛ skeleton در reduced-motion ثابت می‌ماند و اصلاً InfiniteTransition ایجاد نمی‌کند؛ hero progress از snap policy موجود استفاده می‌کند.
- [x] تست‌های DataStore default/persistence/revoke، policy combination، Settings save و system setting observer در Compose/Robolectric اضافه شدند.
- [x] audit نهایی motion: فقط animateFloatAsState، Animatable و rememberInfiniteTransition در TraderMotionV2/TraderHeroCard باقی مانده‌اند؛ entrance/skeleton/hero هر سه reduced-motion یا static/snap policy را استفاده می‌کنند.
- [ ] Heavy UI suite و regression صفحه‌های Today/Trading/Reports، fa/en، font scale و accessibility پس از تکمیل سایر گروه‌های UI.
- **پذیرش:** local preference و system scale هر دو در زمان اجرا اعمال شوند؛ در حالت reduced هیچ skeleton pulse یا entrance movement اجرا نشود و اطلاعات/تعامل باقی بماند.


## 4. UI-A11Y — دسترس‌پذیری و TalkBack
**وضعیت: In Progress — اصلاح semantics اجزای مشترک و آزمون کنترل‌های settings آغاز شده است؛ audit صفحه‌ای/device باقی است.**

- [x] Settings `SettingSwitch` متن برچسب را به control واحد متصل می‌کند؛ وضعیت On/Off و action از semantics خود Switch باقی می‌ماند.
- [x] TraderEmptyState descendants را گروه‌بندی می‌کند؛ TraderErrorState به‌صورت polite live region اعلام می‌شود تا خطاهای جدید از دید TalkBack پنهان نمانند.
- [x] Compose regression برای label/state/action کلیدهای toggle و announcement خطا اضافه شد.
- [x] audit shared-components: SettingSwitch، metric/stat tile، loading/empty/error، sparkline و stepper نام، state، label و ارزش قابل شنیدن را با semantics/localized strings پوشش می‌دهند.
- [x] آیکون‌های تزئینی در navigation و entry cards بدون `contentDescription` استفاده می‌شوند؛ آیکون کنش‌دار در controlهای Material label مستقل دارد و مسیر focus shared.
- [x] semantics کارت‌های آماری، sparkline و stateها merge یا announcement صریح دارند؛ مقادیر مالی و ارقام locale-aware در presentation/shared components با locale درست باقی می‌مانند.
- [ ] هدف لمس حداقل 48dp، کنتراست معنایی AA، font scale از 1.0 تا 1.8، بدون clipping متن فارسی/انگلیسی.
- [ ] Compose semantics regression برای هر صفحه و control مهم؛ RTL/LTR، keyboard/switch access و حالت‌های loading/error/permission.
- **پذیرش CI:** semantics tests سبز. **پذیرش فیزیکی:** TalkBack، font scale و دسترسی‌پذیری در Galaxy A53 باید توسط مالک تست شود.
- یادداشت regression: `TraderV2ComponentsTest.reviewContentReturnsTheTappedSelectionsOnSave` اکنون `TradeReviewContent` را داخل والد scrollable مطابق قرارداد KDoc قرار می‌دهد و قبل از Save آن را به viewport می‌آورد؛ Fast Gate روی `d30d00b7` سبز است، اما این تست Heavy-only است و اجرای runtime آن هنوز تأیید نشده است.


## 5. UI-TODAY-TRADING — بازطراحی داشبورد و تجربه ژورنال
**وضعیت: In Progress — هستهٔ Today و Trading پیاده‌سازی شده؛ گیت exact-head و ریزآزمون‌های responsive/accessibility باقی است.**

- [x] Today: progress فقط از PlannerDaySummary (completed/total/progressPercent) نمایش داده شود و در no-data/loading/error مخفی بماند؛ next action و SessionClock از داده/زمان واقعی باقی بمانند.
- [x] Today: title/subtitle، empty/disabled، schedule، action و module entryها به منابع جفت‌شدهٔ en/fa منتقل شدند؛ DailyTimeline stateها و TalkBack announcement نیز localized شدند.
- [x] Today: entry cardها از Material vector icons و semantic surface tokens استفاده می‌کنند؛ text glyph و label فارسی hardcode حذف شد.
- [ ] Today: responsive compact/expanded، dark/light، TalkBack و font scale؛ مسیرهای فعال/غیرفعال ماژول و empty/error/retry روی صفحهٔ کوچک/بزرگ تکمیل شود.
- [x] Trading: تاریخچه به open positions و closed trades با section/count/status مستقل تقسیم شد؛ تعریف closed همان closedAt یا exitPrice موجود است و فیلترها ترتیب داخلی هر گروه را حفظ می‌کنند.
- [x] Trading: open/closed count و realized R / max drawdown R فقط از دادهٔ واقعی journal؛ R snapshot در هر account/currency group و هیچ جمع P/L بین ارزها ساخته نمی‌شود.
- [x] Trading: header، تاریخچه، جهت/قیمت/ریسک/خروج، MT5 event/status/CTA به منابع جفت‌شدهٔ en/fa منتقل شد؛ MT5 همچنان review/import/undo/discard صریح و بدون ارسال سفارش است.
- [x] Trading: native localization guard به فایل‌های Trading گسترش یافت؛ regression برای open/closed separation، account/currency isolation، English + dark theme و MT5 inbox اضافه شد.
- [ ] Trading: responsive compact/expanded، dark/light، TalkBack و font scale؛ حالت‌های loading/error/empty/no results و فیلترها در اندازه‌های مختلف کامل شوند. expanded summary stat grid 600dp+ در Fast Gate پوشش داده شد.
- [ ] برای هر صفحه: تست fa/en، light/dark، font scale و Compact/Expanded؛ هیچ تست یا golden پیش از بررسی شاهد ضعیف/حذف نشود.
- **پذیرش:** Today و Trading در موبایل و tablet قابل استفاده و یکپارچه؛ اعداد و stateها با domain/repository برابر باشند.
## 6. UI-SCREENSHOTS — موجودی تصاویر و شواهد تصویری
**وضعیت: In Progress — provenance و mockupهای مصنوعی مستندند؛ capture جدید تا تکمیل responsive/accessibility و provenance قابل‌بازتولید انجام نمی‌شود.**

- [x] تمام ارجاعات تصویری README انگلیسی/فارسی، showcase validator، screenshot-record و artwork-export workflow بررسی شدند؛ READMEها فقط به چهار SVG preview وصل‌اند و workflowها به PNGهای Legacy WebView وابسته نیستند.
- [x] چهار SVG در `docs/screenshots/` به‌عنوان illustrative vector mockup مستند شدند؛ متن/اعداد آن‌ها synthetic است و به حساب، بازار، Health Connect یا دادهٔ Room متصل نیست.
- [x] سه PNG قدیمی Today/Journal/MT5 از مسیر فعلی حذف شدند؛ آن‌ها Legacy WebView و دارای account-identifying content بودند و هیچ provenance از Native/Compose capture نداشتند. تاریخچهٔ Git برای حذف این فایل‌ها بازنویسی نشده است.
- [x] provenance baselineهای قدیمی ثبت شد: Roborazzi/Robolectric، SDK 35، `w411dp-h891dp-mdpi`، source SHA و run ID؛ تست onboarding فعال است و settings به‌علت stale baseline با `@Ignore` خارج از اجراست.
- [ ] پس از تکمیل responsive، font scale و accessibility بخش 6، captureهای تازه با fixture مصنوعی برای Today، Trading، MT5 Review، Planner، Reports و Settings تولید کن.
- [ ] برای هر capture، source SHA، workflow run/artifact ID، test name، API/device profile، locale، theme، font scale و روش capture را ثبت و reproducibility را با اجرای مجدد تأیید کن.
- **پذیرش:** README یا showcase هیچ mockup/legacy image را به‌عنوان screenshot واقعی عرضه نکند؛ شواهد Native قابل‌بازتولید و بدون دادهٔ شخصی باشند.
## 7. TRADE-EDIT-B2/C — تکمیل چرخه ویرایش معامله
**وضعیت: Done — Slice C stateless Compose content، immutable host-state، callback contracts و اتصال closed-edit/manual-mark به TradingScreen ادغام و در Fast Gate تأیید شده‌اند؛ Dialog-window assertion در Fast Gate اجرا نمی‌شود.**

- [x] Repository edit در یک Room transaction: revision پیوسته، append-only history، timestamp معتبر و rollback اتمیک.
- [x] NoChange/Rejected و شناسهٔ ناموجود بدون write؛ فیلدهای هویتی/immutable در مدل edit قابل patch نیستند؛ حذف trade تاریخچه را با FK cascade پاک می‌کند.
- [x] manual mark فقط برای پوزیشن باز و ورودی دستی؛ قیمت مثبت/متناهی و زمان ثبت؛ پاک‌کردن mark بدون تغییر SL اولیه.
- [x] MT5 import در اولین ثبت، initialStopLoss را از SL اولیهٔ رویداد ثبت می‌کند؛ close/Undo، initialStopLoss و trade_edit_history را بدون تغییر نگه می‌دارد.
- [x] Slice C Compose fa/en: edit معامله بسته، reason اختیاری/قابل‌فهم، تاریخچهٔ تغییرات، R بر پایه initial SL؛ صفحه باز: set/replace/clear manual mark و floating R با timestamp.
- [x] ادامهٔ Slice C: تست‌های host/state و callback/list مستقل از `TradingScreen` اجرا شدند؛ محتوای Dialog و پنج regression مربوط به host/callback مجموعاً ۱۱/۱۱ در Fast Gate موفق‌اند؛ هیچ regression موجودی حذف یا تضعیف نشد.
- [x] تست هم‌زمانی revision، rollback، delete cascade، close/Undo، backup/restore، bad history و mapping قدیمی/جدید.
- **پذیرش:** تمام محاسبات قابل ردیابی به داده ثبت‌شده؛ هیچ P/L یا order در MT5 به‌صورت خودکار تغییر نکند.
## 8. MT5-LIFECYCLE — تکمیل فنی و پذیرش اعلان MT5
**وضعیت: In Progress — parser/inbox/matching/audit در کد حاضرند؛ regression تکمیلی و lifecycle فیزیکی مالک باقی است.**

- [ ] regression برای broker formats، locale numbers، account+ticket exact match، partial/full close، duplicate، ambiguity و unsupported payload.
- [ ] permission دوگانهٔ Android Notification Access و consent درون‌برنامه؛ هر دو باید فعال باشند.
- [ ] رفتار grant/revoke، kill/restart، reboot، package update، notification grouping و permission loss در کد تست‌پذیر باشد.
- [ ] متن خام notification، credentials و account secrets در Room/log/backup ذخیره نشود؛ فقط digest و structured parsed fields.
- [ ] auto-apply تنها full-volume DEAL close با account+ticket یکتا؛ ORDER، modified، partial، ambiguous و unsupported در Review.
- [ ] روی Galaxy A53: grant/revoke/regrant، restart/force-stop، reboot، MetaTrader source packages، format اعلان واقعی و battery/background restriction تست شود.
- **پذیرش CI:** parser/repository/Room/Undo tests. **پذیرش فیزیکی:** owner-only، گزارش نتیجه و نسخه سیستم ثبت شود.

## 9. M3-M4 — metadata و چندحسابی محلی
**وضعیت: Done — M3-M4 account/instrument metadata، Room v15، backup codec v12، repository validation، bilingual profile UI، confirmed trade-editor links، advisory sizing و multi-account/currency-isolated reporting همگی با تست و Fast Gate دقیق تأیید شده‌اند.**

- [x] account/instrument metadata فقط user-entered و nullable؛ provenance و زمان تأیید ثبت شده؛ هیچ broker API/credential.
- [x] validator و offline position sizer با تست JVM: فقط پروفایل confirmed و کامل، ارز کاملاً یکسان، قیمت هم‌تراز tick و حجم floored بر پایه minimum/step تأییدشده.
- [x] UI باید تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر، advisory sizing را unavailable نگه دارد؛ پس از تکمیل نیز فقط preview نشان دهد و حجم معامله را خودکار پر یا تغییر ندهد.
- [x] محاسبه فقط با metadata کامل و synthetic fixtures؛ تست‌های rounding بر پایه minimum/step، currency mismatch و invalid/incomplete contract metadata.
- [x] چندحسابی/currency isolation در repository، reporting و backup؛ بدون cross-currency conversion.
- [x] Room slice: migration افزایشی 14→15، دو جدول profile، nullable trade references/indices، DAOها و data-preservation fixture برای v14؛ Fast Gate و اعتبارسنجی زنجیرهٔ snapshotهای 1..15 سبز شده‌اند؛ snapshot v15 فقط توسط KSP recorder تولید شده است.
- [x] Backup slice: codec v12 پروفایل‌های account/instrument و trade references را serialize/restore می‌کند؛ decode نسخه‌های قبلی v1..v11 حفظ شده و restore/data-preservation، wrong-password، corrupt/truncated و future-version tests روی Fast Gate دقیق موفق شده‌اند.
- [x] Repository slice: domain↔Room mapping، persistence/provenance، archive semantics، و کنترل existence/confirmation/active state هنگام ایجاد trade link؛ تطبیق دقیق symbol و currency و منع cross-currency conversion. `RoomTradingProfilesRepositoryTest` و trade repository regressionها روی Fast Gate سبز هستند.
- [x] Profile-management UI: فرم دوزبانهٔ account/instrument برای ایجاد/ویرایش/بایگانی، ذخیرهٔ مقادیر نامشخص به‌صورت null و draft، تأیید صریح فقط پس از عبور از validatorهای Domain؛ Compose tests برای draft، داده ناقص و confirmation موفق در Fast Gate سبز هستند.
- [x] Trade-editor profile wiring and sizing preview: حفظ referenceهای موجود از جمله archive؛ انتخاب جدید فقط از profileهای active/confirmed؛ تطبیق دقیق symbol و currency؛ fail-closed تا تکمیل هر دو profile و اعتبار entry/stop؛ preview advisory بدون پرکردن یا تغییر volume. پنج Compose regression مستقیماً Dialog را با `setContent` اجرا می‌کنند و مسیرهای تطبیق/عدم تطبیق و archive preservation را پوشش می‌دهند؛ Fast Gate سبز است.
- [x] Multi-account reporting: تفکیک profile-linked accounts از legacy aliases و گزارش مستقل هر account/currency؛ هیچ تبدیل یا تجمیع بین‌ارزی انجام نشود. Domain tests جداسازی profile ID، alias قدیمی و currency را ثابت می‌کنند؛ Compose report test نام و P/L دو حساب با alias یکسان را جداگانه assert می‌کند؛ Fast Gate سبز است.

## 10. N1-N3 — تحلیل توصیفی و مرور هفتگی آفلاین
**وضعیت: Ready.**

- [ ] correlation فقط توصیفی بین sleep/habit/focus/hydration و trade outcomes؛ minimum sample و missing-data policy.
- [ ] هشدار صریح correlation is not causation؛ هیچ ادعای پزشکی، تشخیص یا علیت.
- [ ] readiness/discipline score با formula versioned، وزن‌های قابل تنظیم و محدودهٔ محدود؛ منبع هر feature قابل مشاهده.
- [ ] weekly review محلی و editable؛ timezone، بازه، دادهٔ ناقص و sample size روشن؛ نتیجهٔ خالی به صفر جعلی تبدیل نشود.
- [ ] unit/aggregation/locale/DST tests و backup compatibility در صورت نیاز.

## 11. O1 — قفل محلی اپ
**وضعیت: In Progress.**

- [ ] PIN فقط به‌صورت digest امن Keystore-peppered ذخیره؛ PIN خام و biometric data هرگز persist نشوند.
- [ ] اتصال BiometricPrompt و device credential؛ lock lifecycle هنگام background/resume و پوشاندن محتوای خصوصی.
- [ ] timeout، backoff/lockout، clock rollback، biometric unavailable/enrollment changed و recovery tests.
- [ ] Permission Center/rationale و راه بازیابی بدون حذف داده و بدون قفل دائمی.

## 12. O6 — پشتیبان‌گیری زمان‌بندی‌شده
**وضعیت: Ready.**

- [ ] WorkManager محلی؛ بدون foreground service یا network permission.
- [ ] SAF URI انتخابی کاربر با grant قابل revoke، atomic temp/replace و recovery.
- [ ] آخرین backup status و اخطار سن پشتیبان صادقانه؛ هرگز ادعای backup موفق بدون فایل معتبر.
- [ ] retry، process death، reboot، storage full، SAF revoke و restore tests؛ فیزیکی روی دستگاه.

## 13. O2 — Widget، quick capture و Tile
**وضعیت: Ready.**

- [ ] Today/Next task snapshot با empty/stale state و update پس از تغییر داده.
- [ ] quick capture فقط task یا trade note؛ هیچ order action و هیچ متن حساس روی lock screen.
- [ ] Quick Settings Tile فقط navigation یا capture امن؛ disabled-module behavior.
- [ ] process death، update، privacy و lifecycle tests.

## 14. O7 — یادآور زمینه‌ای
**وضعیت: Ready.**

- [ ] ruleهای opt-in فقط با دادهٔ محلی و rate limit؛ quiet hours، dedupe، timezone، channel و snooze.
- [ ] revoke/disable و timezone-change tests؛ reminder هرگز completion را ثبت نکند.

## 15. RC — نسخهٔ انتشار
**وضعیت: In Progress — پذیرش انتشار پس از تکمیل گروه‌های MT5 و UI/UX، Heavy gate و QA/signing مالک ممکن است.**

- [ ] همه گروه‌های UI-I18N، O4، UI-MOTION، UI-A11Y، UI-TODAY-TRADING و UI-SCREENSHOTS تکمیل و ادغام شوند.
- [ ] TRADE-EDIT B2/C و MT5-LIFECYCLE code tests سبز؛ Fast Gate exact-head، Heavy/release gate و docs-sync سبز.
- [ ] هیچ literal فارسی UI باقی نماند؛ screenshot و changelog دقیق باشند؛ app version/release notes با قابلیت‌های واقعی برابر.
- [ ] مالک: نصب/upgrade و smoke روی Galaxy A53، TalkBack/font scale/RTL، MT5 lifecycle، Health Connect، SAF، alarms/Doze/reboot را انجام دهد.
- [ ] مالک: release settings، production keystore/signing، secret permissions و انتشار در store را فراهم کند.
- [ ] تا قبل از تکمیل آزمون فیزیکی و signing هیچ APK به‌عنوان Release/QA-approved معرفی نشود.
