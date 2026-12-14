# برنامه اجرای پروژه — گروه‌های باز

> این سند صف اجرایی واحد است؛ گروه‌های ادغام‌شده از صف خارج می‌شوند و سابقه در Git/CHANGELOG می‌ماند.
> محصول Native Android با Kotlin/Compose/Room/DataStore، فارسی‌محور و Offline-first است.
> ترتیب گروه‌ها اولویت اجراست؛ هر تغییر رفتاری در PR مستقل، تست‌دار و با گیت exact-head انجام می‌شود.

## 1. UI-I18N — انتقال کامل متن UI به Android resources
**وضعیت: In Progress — Navigation، Wellness و Life ادغام شده‌اند؛ سایر صفحه‌ها باز هستند.**

- [x] جایگزینی labelهای مقصدها با @StringRes و stringResource؛ آیکون‌ها مستقل از متن باشند.
- [x] انتقال عنوان بالای اپ، Back/Settings، labelهای ورودی Today و خطای قالب گم‌شده به منابع جفت‌شده values/strings.xml و values-fa/strings.xml.
- [x] مهاجرت کامل متن‌های نمایشی Wellness (Workout، Hydration، Nutrition و Focus)، پیام‌های خطا/خالی/بارگذاری، فرم‌ها و دیالوگ‌های حذف/ویرایش به ۱۰۴ کلید جفت‌شده؛ تست مسیر انگلیسی و حفظ رفتار داده‌ها.
- [x] مهاجرت Sleep، Habits و Reminders در LifeScreens شامل Health Connect permission/status/errors، فرم عادت/یادآور و روزهای هفته به ۶۷ کلید جفت‌شده؛ تست UI انگلیسی هر سه بخش.
- [x] حذف متن Placeholder قدیمی و بلااستفادهٔ مقصدها که با وضعیت Native فعلی تعارض داشت.
- [x] اعمال settings.localeTag روی Android Configuration/LocalContext و هم‌زمانی زبان متن با RTL/LTR؛ تست resolve واقعی رشتهٔ Today در en و fa و حفظ fontScale/ابعاد پنجره.
- [x] افزودن کنترل برابری کلیدهای English/Persian و اسکنر Kotlin برای string literal فارسی/عربی، از جمله raw string و Unicode escape؛ تست کامنت، char literal و escape.
- [x] اتصال اسکنر و تست policy به validate-native-quality.py؛ scope اکنون Navigation، Wellness و Life است؛ هر feature پس از مهاجرت و تست به scope اضافه می‌شود.
- [ ] گسترش اسکنر به تمام app/src/main/java/ir/trader/journal/ui/**/*.kt و رسیدن به صفر literal فارسی/عربی؛ حذف --paths از gate نهایی.
- [ ] مهاجرت صفحه‌ها به ترتیب: Today/Dashboard، Personal/Finance، Reports، Backup/Restore، Onboarding/Settings، Planner/Checklist و سپس Trading/MT5 dialogs.
- [ ] برای هر صفحه: متن عادی، placeholder، validation/error، empty/loading/permission state، accessibility description و محتوای dialog را استخراج کن؛ interpolation و %1$s/%1$d در دو locale یکسان بماند.
- [ ] تاریخ/عدد/ارز/جهت متن از locale و LTR/RTL پیروی کند؛ نام نماد، ticket و شناسهٔ فنی ترجمه نشود.
- **پذیرش:** اسکن کامل UI بدون --paths موفق؛ resource key parity و formatter tests سبز؛ در locale انگلیسی هیچ متن فارسی از UI code ظاهر نشود.

## 2. O4 — Tablet, Foldable و adaptive navigation
**وضعیت: Blocked — Navigation Suite با dependency baseline فعلی قابل resolve نیست؛ نسخه 1.3.0 به AGP 9.1 و compileSdk 37 نیاز دارد.**

- [x] نسخهٔ alpha و dependency ناسازگار به main وارد نشد؛ compileSdk 36 و AGP 8.13 حفظ می‌شوند.
- [ ] پیاده‌سازی NavigationBar در Compact و NavigationRail در Medium/Expanded با APIهای موجود و سازگار با Material3 BOM فعلی؛ بدون ارتقای toolchain صرفاً برای یک shell.
- [ ] حفظ route selection، module gating، back-stack save/restore و state حین resize.
- [ ] محدودیت عرض صفحهٔ تبلت و فاصله‌گذاری خوانا بدون کش‌آمدن کارت‌ها.
- [ ] Today و Trading دوپنلی در فضای Expanded با حفظ state؛ compact همان جریان تک‌ستونه.
- [ ] fold/unfold، hinge/occlusion، tabletop، multi-window و resize حین اجرا؛ محتوا زیر hinge قرار نگیرد.
- [ ] Compose tests برای Compact/Medium/Expanded، RTL/LTR و restore state؛ smoke و screenshot روی tablet/foldable.
- **رفع Blocked:** انتخاب API موجود و stable روی baseline فعلی، سپس اجرای exact-head Android Debug + Room schema قبل از ادغام.

## 3. UI-MOTION — حرکت هدفمند و reduced-motion کامل
**وضعیت: In Progress — ترجیح محلی، تنظیم سیستم و اجزای motion موجود در یک سیاست مشترک قرار گرفته‌اند.**

- [x] inventory کد Native: انیمیشن‌های اجرایی فعلی در TraderHeroCard (progress) و TraderMotionV2 (list entrance/skeleton) هستند؛ AnimatedVisibility/AnimatedContent یا transition مستقل دیگری در feature source یافت نشد.
- [x] افزودن ترجیح محلی reduceMotion با پیش‌فرض خاموش در AppSettings/DataStore و کنترل Settings > Appearance؛ هیچ Room/schema یا backup تغییر نکرد.
- [x] ترکیب ترجیح محلی با Settings.Global.ANIMATOR_DURATION_SCALE؛ تنظیم سیستم با مقدار صفر همیشه کاهش حرکت را فعال می‌کند، حتی اگر preference محلی خاموش باشد.
- [x] مشاهدهٔ تغییر Animator duration scale در زمان اجرا با ContentObserver و آزادسازی observer در onDispose.
- [x] list entrance هنگام تغییر preference دوباره‌سازی می‌شود؛ skeleton در reduced-motion ثابت می‌ماند و اصلاً InfiniteTransition ایجاد نمی‌کند؛ hero progress از snap policy موجود استفاده می‌کند.
- [x] تست‌های DataStore default/persistence/revoke، policy combination، Settings save و system setting observer در Compose/Robolectric اضافه شدند.
- [ ] audit نهایی بعد از ورود transitionهای جدید: هر animate*AsState/AnimatedVisibility/AnimatedContent باید از همین policy پیروی کند؛ انیمیشن تزئینی دائمی اضافه نشود.
- [ ] Heavy UI suite و regression صفحه‌های Today/Trading/Reports، fa/en، font scale و accessibility پس از تکمیل سایر گروه‌های UI.
- **پذیرش:** local preference و system scale هر دو در زمان اجرا اعمال شوند؛ در حالت reduced هیچ skeleton pulse یا entrance movement اجرا نشود و اطلاعات/تعامل باقی بماند.


## 4. UI-A11Y — دسترس‌پذیری و TalkBack
**وضعیت: In Progress — اصلاح semantics اجزای مشترک و آزمون کنترل‌های settings آغاز شده است؛ audit صفحه‌ای/device باقی است.**

- [x] Settings `SettingSwitch` متن برچسب را به control واحد متصل می‌کند؛ وضعیت On/Off و action از semantics خود Switch باقی می‌ماند.
- [x] TraderEmptyState descendants را گروه‌بندی می‌کند؛ TraderErrorState به‌صورت polite live region اعلام می‌شود تا خطاهای جدید از دید TalkBack پنهان نمانند.
- [x] Compose regression برای label/state/action کلیدهای toggle و announcement خطا اضافه شد.
- [ ] audit مقصدبه‌مقصد: نام کنترل، role، selected/checked/disabled، stateDescription، error و ارزش عددی قابل شنیدن باشد.
- [ ] آیکون تزئینی contentDescription نداشته باشد؛ آیکون کنش‌دار label روشن و مستقل داشته باشد؛ مسیر focus با ترتیب خواندن/دیداری یکسان شود.
- [ ] گروه‌بندی semantics کارت‌های آماری، نمودارها، sparkline، heatmap، فرم‌ها و آیتم‌های expandable؛ مقادیر مالی با locale درست و بدون عدد جعلی.
- [ ] هدف لمس حداقل 48dp، کنتراست معنایی AA، font scale از 1.0 تا 1.8، بدون clipping متن فارسی/انگلیسی.
- [ ] Compose semantics regression برای هر صفحه و control مهم؛ RTL/LTR، keyboard/switch access و حالت‌های loading/error/permission.
- **پذیرش CI:** semantics tests سبز. **پذیرش فیزیکی:** TalkBack، font scale و دسترسی‌پذیری در Galaxy A53 باید توسط مالک تست شود.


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
- [ ] Trading: responsive compact/expanded، dark/light، TalkBack و font scale؛ حالت‌های loading/error/empty/no results و فیلترها در اندازه‌های مختلف کامل شوند.
- [ ] برای هر صفحه: تست fa/en، light/dark، font scale و Compact/Expanded؛ هیچ تست یا golden پیش از بررسی شاهد ضعیف/حذف نشود.
- **پذیرش:** Today و Trading در موبایل و tablet قابل استفاده و یکپارچه؛ اعداد و stateها با domain/repository برابر باشند.
## 6. UI-SCREENSHOTS — موجودی تصاویر و شواهد تصویری
**وضعیت: Partial / Blocked — ممیزی و پاک‌سازی provenance انجام شد؛ capture جدید تا تکمیل responsive/accessibility در بخش 6 متوقف است.**

- [x] تمام ارجاعات تصویری README انگلیسی/فارسی، showcase validator، screenshot-record و artwork-export workflow بررسی شدند؛ READMEها فقط به چهار SVG preview وصل‌اند و workflowها به PNGهای Legacy WebView وابسته نیستند.
- [x] چهار SVG در `docs/screenshots/` به‌عنوان illustrative vector mockup مستند شدند؛ متن/اعداد آن‌ها synthetic است و به حساب، بازار، Health Connect یا دادهٔ Room متصل نیست.
- [x] سه PNG قدیمی Today/Journal/MT5 از مسیر فعلی حذف شدند؛ آن‌ها Legacy WebView و دارای account-identifying content بودند و هیچ provenance از Native/Compose capture نداشتند. Git history قدیمی در این PR پاک‌سازی نشده است.
- [x] provenance baselineهای قدیمی ثبت شد: Roborazzi/Robolectric، SDK 35، `w411dp-h891dp-mdpi`، source SHA و run ID؛ تست onboarding فعال است و settings به‌علت stale baseline با `@Ignore` خارج از اجراست.
- [ ] پس از تکمیل responsive، font scale و accessibility بخش 6، captureهای تازه با fixture مصنوعی برای Today، Trading، MT5 Review، Planner، Reports و Settings تولید کن.
- [ ] برای هر capture، source SHA، workflow run/artifact ID، test name، API/device profile، locale، theme، font scale و روش capture را ثبت و reproducibility را با اجرای مجدد تأیید کن.
- **پذیرش:** README یا showcase هیچ mockup/legacy image را به‌عنوان screenshot واقعی عرضه نکند؛ شواهد Native قابل‌بازتولید و بدون دادهٔ شخصی باشند.
## 7. TRADE-EDIT-B2/C — تکمیل چرخه ویرایش معامله
**وضعیت: Blocked — Fast Gate بعد از کلیک روی action، nodeهای `trade_edit_history_1`، `trade_manual_mark_price` و `trade_manual_mark_clear` را در Robolectric پیدا نکرد؛ دو تغییر در میزبان تست این خطا را برطرف نکردند. برای بازگشایی، مسیر تست مستقل Dialog/Host لازم است.**

- [x] Repository edit در یک Room transaction: revision پیوسته، append-only history، timestamp معتبر و rollback اتمیک.
- [x] NoChange/Rejected و شناسهٔ ناموجود بدون write؛ فیلدهای هویتی/immutable در مدل edit قابل patch نیستند؛ حذف trade تاریخچه را با FK cascade پاک می‌کند.
- [x] manual mark فقط برای پوزیشن باز و ورودی دستی؛ قیمت مثبت/متناهی و زمان ثبت؛ پاک‌کردن mark بدون تغییر SL اولیه.
- [x] MT5 import در اولین ثبت، initialStopLoss را از SL اولیهٔ رویداد ثبت می‌کند؛ close/Undo، initialStopLoss و trade_edit_history را بدون تغییر نگه می‌دارد.
- [ ] Slice C Compose fa/en: edit معامله بسته، reason اختیاری/قابل‌فهم، تاریخچهٔ تغییرات، R بر پایه initial SL؛ صفحه باز: set/replace/clear manual mark و floating R با timestamp.
- [ ] رویکرد بازگشایی: تست Dialog/Host را به‌صورت مستقل از `TradingScreen` و تست callback/list را جدا طراحی کن؛ هیچ regression از Fast Gate خارج نشود.
- [x] تست هم‌زمانی revision، rollback، delete cascade، close/Undo، backup/restore، bad history و mapping قدیمی/جدید.
- **پذیرش:** تمام محاسبات قابل ردیابی به داده ثبت‌شده؛ هیچ P/L یا order در MT5 به‌صورت خودکار تغییر نکند.
## 8. MT5-LIFECYCLE — تکمیل فنی و پذیرش اعلان MT5
**وضعیت: Partial؛ parser/inbox/matching/audit پیاده شده، lifecycle فیزیکی باز است.**

- [ ] regression برای broker formats، locale numbers، account+ticket exact match، partial/full close، duplicate، ambiguity و unsupported payload.
- [ ] permission دوگانهٔ Android Notification Access و consent درون‌برنامه؛ هر دو باید فعال باشند.
- [ ] رفتار grant/revoke، kill/restart، reboot، package update، notification grouping و permission loss در کد تست‌پذیر باشد.
- [ ] متن خام notification، credentials و account secrets در Room/log/backup ذخیره نشود؛ فقط digest و structured parsed fields.
- [ ] auto-apply تنها full-volume DEAL close با account+ticket یکتا؛ ORDER، modified، partial، ambiguous و unsupported در Review.
- [ ] روی Galaxy A53: grant/revoke/regrant، restart/force-stop، reboot، MetaTrader source packages، format اعلان واقعی و battery/background restriction تست شود.
- **پذیرش CI:** parser/repository/Room/Undo tests. **پذیرش فیزیکی:** owner-only، گزارش نتیجه و نسخه سیستم ثبت شود.

## 9. M3-M4 — metadata و چندحسابی محلی
**وضعیت: In Progress — مدل/اعتبارسنج پروفایل، محاسبه‌گر آفلاین، persistence در Room و backup در شاخه پیش‌نویس پیاده شده‌اند؛ رابط مدیریت پروفایل، انتخاب کاربرپسند برای معامله و پذیرش exact-head باز است.**

- [x] مدل Account و Instrument با فیلدهای nullable برای داده نامعلوم، شناسه، زمان ایجاد/ویرایش، زمان تأیید و بایگانی؛ مقادیر ناموجود صفر یا مقدار حدس‌زده‌شده تلقی نشوند.
- [x] اعتبارسنجی پروفایل: شناسه/نام/نماد، ISO-4217، اعداد مثبت و finite، حدود درصد ریسک و شروط کامل‌بودن قبل از confirmation.
- [x] محاسبه‌گر pure offline: انتخاب Balance یا Equity، درصد ریسک صریح، entry/SL معتبر و سازگار با BUY/SELL، تطابق دقیق ارز، tick size/value و floor حجم تا volume step؛ missing/invalid metadata یا خروج از min/max نتیجه را unavailable می‌کند.
- [x] Room 14→15: جدول‌های پروفایل حساب/نماد، DAO و Repository محلی؛ ستون‌های nullable برای اتصال شناسه پروفایل به رکورد معامله؛ بدون broker API یا credential.
- [x] Full-app backup codec v12: صدور و بازیابی پروفایل‌ها و شناسه‌های معامله؛ decoder نسخه‌های v1 تا v11 را می‌پذیرد و داده جدید در بکاپ‌های قدیمی خالی باقی می‌ماند.
- [x] تست‌های دامنه، اعتبارسنجی، migration و سازگاری backup در سورس اضافه شده‌اند؛ این علامت به معنی اجرای موفق آن‌ها روی آخرین SHA نیست.
- [ ] اجرای کامل Android Debug + Room schema روی exact head پس از اصلاح docs/showcase consistency؛ در اجرای قبلی، gate پیش از setup Java/Android/Gradle متوقف شد و compilation/unit/schema tests اجرا نشدند.
- [ ] رابط Compose برای ایجاد/ویرایش/بایگانی/تأیید حساب و نماد با validation، پیام خطا و منابع جفت‌شده fa/en؛ تا تکمیل این بخش sizing در UI در دسترس نباشد.
- [ ] انتخاب و اتصال صریح account/instrument profile به معامله؛ نمایش وضعیت تأیید/بایگانی و جلوگیری از استفاده پروفایل نامعتبر یا archived.
- [ ] تست integration برای CRUD/confirmation/archive، انتخاب پروفایل در معامله، migration/restore، رکوردهای قدیمی و جداسازی حساب/ارز؛ هیچ P/L یا sizing بین ارزهای مختلف جمع یا تبدیل نشود.
- **پذیرش:** محاسبه فقط با metadata کامل و تأییدشده، stop معتبر، ارز دقیقاً یکسان و حجم در min/max انجام شود؛ balance، price، contract، FX یا lot size از بروکر/شبکه دریافت یا حدس زده نشود.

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
**وضعیت: Blocked تا اتمام گروه‌های MT5 و UI/UX و QA مالک.**

- [ ] همه گروه‌های UI-I18N، O4، UI-MOTION، UI-A11Y، UI-TODAY-TRADING و UI-SCREENSHOTS تکمیل و ادغام شوند.
- [ ] TRADE-EDIT B2/C و MT5-LIFECYCLE code tests سبز؛ Fast Gate exact-head، Heavy/release gate و docs-sync سبز.
- [ ] هیچ literal فارسی UI باقی نماند؛ screenshot و changelog دقیق باشند؛ app version/release notes با قابلیت‌های واقعی برابر.
- [ ] مالک: نصب/upgrade و smoke روی Galaxy A53، TalkBack/font scale/RTL، MT5 lifecycle، Health Connect، SAF، alarms/Doze/reboot را انجام دهد.
- [ ] مالک: release settings، production keystore/signing، secret permissions و انتشار در store را فراهم کند.
- [ ] تا قبل از تکمیل آزمون فیزیکی و signing هیچ APK به‌عنوان Release/QA-approved معرفی نشود.
