# برنامه اجرای پروژه — گروه‌های باز

> این سند صف اجرایی واحد است؛ گروه‌های ادغام‌شده از صف خارج می‌شوند و سابقه در Git/CHANGELOG می‌ماند.
> محصول Native Android با Kotlin/Compose/Room/DataStore، فارسی‌محور و Offline-first است.
> ترتیب گروه‌ها اولویت اجراست؛ هر تغییر رفتاری در PR مستقل، تست‌دار و با گیت exact-head انجام می‌شود.

## 1. UI-I18N — انتقال کامل متن UI به Android resources
**وضعیت: In Progress — Navigation و Wellness ادغام شده‌اند؛ Life در شاخهٔ بعدی و سایر صفحه‌ها باز هستند.**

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
**وضعیت: In Progress — responsive navigation shell پیاده‌سازی شده؛ hinge-aware panes و device QA باقی است.**

- [x] افزودن dependencyهای stable مربوط به Material 3 Adaptive و Navigation Suite؛ هیچ نسخه alpha وارد build اصلی نشده است.
- [x] محاسبه WindowAdaptiveInfo با currentWindowAdaptiveInfoV2 در سطح shell؛ تصمیم بر اساس عرض/ارتفاع پنجره و posture است، نه مدل دستگاه.
- [x] Compact: NavigationBar؛ Medium/Expanded: NavigationRail؛ حفظ selected route، module filtering و save/restore back stack در resize.
- [x] Settings/Backup/Onboarding/Welcome Tour بدون navigation suite؛ content width در پنجره‌های بزرگ حداکثر 1280dp و center-aligned.
- [x] Compose/Robolectric regression برای Compact/Medium/Expanded، tabletop posture، hidden navigation و انتخاب مقصد.
- [ ] hinge/fold/unfold و multi-window: بخش‌های تعاملی نباید زیر hinge جداکننده یا ناحیه occluding قرار گیرند؛ تست با folding-feature fixture و resize پیوسته اضافه شود.
- [ ] Today و Trading دوپنلی در فضای Expanded به UI-TODAY-TRADING واگذار شده‌اند؛ لیست/جزئیات و حفظ state هنگام تغییر اندازه در همان گروه پیاده شود.
- [ ] اجرای smoke و screenshot واقعی روی حداقل یک tablet/foldable؛ تنظیم density/font scale و RTL/LTR.
- **پذیرش:** navigation با window واقعی از Bar به Rail تغییر کند؛ محتوای عریض محدود بماند؛ no clipping/no overlap و restore state در resize سبز باشد.


## 3. UI-MOTION — حرکت هدفمند و reduced-motion کامل
**وضعیت: Ready؛ helper فعلی فقط بخشی از انیمیشن‌ها را پوشش می‌دهد.**

- [ ] فهرست‌برداری از تمام animate*AsState، AnimatedVisibility، AnimatedContent، progress، skeleton و navigation transitions.
- [ ] اتصال preference محلی به تنظیم سیستم کاهش حرکت/مدت انیمیشن؛ state بدون انیمیشن باید همان اطلاعات و امکان تعامل را ارائه کند.
- [ ] ورود/خروج بخش‌ها، تغییر state کارت، بازشدن filter/dialog و progress فقط با duration کوتاه و easing مشترک؛ از انیمیشن تزئینی دائم و جهش layout پرهیز شود.
- [ ] skeleton در reduced-motion ثابت باشد؛ infinite transition و parallax هنگام کاهش حرکت اجرا نشود.
- [ ] unit/Compose tests برای preference روشن/خاموش، تغییر حین اجرا و جلوگیری از animationهای غیرضروری.
- **پذیرش:** تمام حرکت‌های UI تحت یک سیاست reduced-motion باشند؛ هیچ مسیر عملکردی به اجرای انیمیشن وابسته نباشد.

## 4. UI-A11Y — دسترس‌پذیری و TalkBack
**وضعیت: Ready؛ semantics مشترک موجود است اما پوشش صفحه‌ای/دستگاهی ناقص است.**

- [ ] audit مقصدبه‌مقصد: نام کنترل، role، selected/checked/disabled، stateDescription، error و ارزش عددی قابل شنیدن باشد.
- [ ] آیکون تزئینی contentDescription نداشته باشد؛ آیکون کنش‌دار label روشن و مستقل داشته باشد.
- [ ] گروه‌بندی semantics کارت‌های آماری، نمودارها، sparkline، heatmap، کنترل‌های فرم و آیتم‌های expandable؛ ترتیب focus با ترتیب دیداری/خواندن منطبق باشد.
- [ ] هدف لمس حداقل 48dp، کنتراست معنایی AA، پشتیبانی font scale حداقل 1.0 تا 1.8 و عدم clipping متن فارسی/انگلیسی.
- [ ] Compose semantics regression برای هر صفحه و هر control مهم؛ متن TalkBack نمودار/مقادیر مالی بدون حدس یا مقدار جعلی.
- [ ] مسیرهای RTL/LTR، dynamic type، keyboard/switch access و stateهای loading/error/permission بررسی شوند.
- **پذیرش CI:** semantics tests سبز. **پذیرش فیزیکی:** TalkBack، font scale و دسترسی‌پذیری در Galaxy A53 باید توسط مالک تست شود.

## 5. UI-REFACTOR — شکستن فایل‌های بزرگ بدون تغییر رفتار
**وضعیت: Ready؛ فقط استخراج ساختاری، نه بازطراحی هم‌زمان.**

- [ ] WellnessScreens.kt را به screen entry، workout، hydration/nutrition و focus components تقسیم کن؛ هر فایل هدف کمتر از 400 خط.
- [ ] LifeScreens.kt را به Sleep، Habits و Reminders تقسیم کن.
- [ ] AppNavigation.kt را به root scaffold، route graph و extensionهای route به تفکیک feature تقسیم کن؛ wiring container/repository در سطح root بماند.
- [ ] private state و callbackها را از مرز feature عبور نده؛ state hoisting و lifecycle موجود حفظ شود.
- [ ] نام route، deep-link، module gating، save/restore، back stack و scroll state تغییر نکند.
- [ ] بعد از هر استخراج: تست قبلی + تست route و Fast Gate؛ یک feature در هر PR.
- **پذیرش:** هیچ فایل UI بالای 400 خط باقی نماند مگر دلیل مستند؛ رفتار و screenshot baseline تغییر ناخواسته نکند.

## 6. UI-TODAY-TRADING — بازطراحی داشبورد و تجربه ژورنال
**وضعیت: Ready؛ پس از تثبیت resources و adaptive shell.**

- [ ] Today: hero روز/سشن، خلاصهٔ پیشرفت واقعی، next action، agenda/timeline و میانبرهای ماژول؛ hierarchy بصری روشن و کارت‌های با تراکم کنترل‌شده.
- [ ] Trading: خلاصهٔ ژورنال، open/closed separation، risk/R snapshot، فهرست معاملات، filter و MT5 Review؛ کارت‌ها با تاکید بر وضعیت و خوانایی، نه dashboard شلوغ.
- [ ] از semantic color tokens موجود استفاده کن؛ gradient فقط ملایم و در لایه‌های تأکیدی، نه پشت همهٔ کارت‌ها.
- [ ] micro-animation فقط برای تغییر state یا ورود محتوا؛ reduced-motion و semantics از ابتدا لحاظ شوند.
- [ ] skeleton/loading/error/empty/no-data/disabled/permission denied هر صفحه جدا و صادقانه باشد.
- [ ] ارقام P/L، win rate، R و risk فقط از دادهٔ واقعی journal؛ هیچ نمونهٔ نمایشی شبیه دادهٔ کاربر یا مقدار پیش‌بینی‌شده در production نباشد.
- [ ] حفظ جداسازی account/currency، timezone، realized/unrealized و missing data؛ هیچ مجموع بین‌ارزی یا نتیجهٔ تخمینی تولید نشود.
- [ ] Compose tests برای مسیرهای کاربر، fa/en، light/dark، font scale و اندازه‌های Compact/Expanded؛ Roborazzi capture پس از تثبیت طرح.
- **پذیرش:** Today و Trading در موبایل و tablet قابل استفاده و یکپارچه؛ اعداد و stateها با domain/repository برابر باشند.

## 7. UI-SCREENSHOTS — شواهد بصری بدون گمراه‌سازی
**وضعیت: Ready؛ capture فعلی محدود است.**

- [ ] تمام docs/screenshots/*.png و فایل‌های preview را همراه تمام referenceهای README بررسی کن؛ provenance هر PNG و ارتباطش با Native مشخص شود.
- [ ] فایل فاقد provenance دستگاه/Roborazzi را به‌عنوان mockup/legacy برچسب بزن یا از جایگاه screenshot محصول خارج کن؛ فایل قدیمی به‌جای UI فعلی معرفی نشود.
- [ ] SVG previewها صریحاً illustrative/mockup بمانند؛ هیچ دادهٔ واقعی شخصی، سلامت یا معامله داخل asset نباشد.
- [ ] پس از UI-TODAY-TRADING، capture واقعی Compose با synthetic fixtures برای Today، Trading، MT5 Review، Planner، Reports و Settings؛ fa/en و light/dark در صورت پیاده‌سازی.
- [ ] provenance شامل source SHA، نوع capture (Robolectric/Emulator/physical)، device/API و دستور بازتولید؛ golden فقط پس از review عمداً نسخه‌بندی شود.
- **پذیرش:** README و SCREENSHOTS فقط تصاویری را screenshot می‌نامند که provenance معتبر دارند.

## 8. TRADE-EDIT-B2/C — تکمیل چرخه ویرایش معامله
**وضعیت: Ready؛ B1 در main ادغام شده است (Room v14 و backup v11).**

- [ ] Repository edit در یک Room transaction: revision پیوسته، append-only history، timestamp معتبر و rollback اتمیک.
- [ ] NoChange/Rejected بدون write؛ تغییر فیلدهای immutable رد شود؛ حذف trade تاریخچه را با FK cascade پاک کند.
- [ ] manual mark فقط برای پوزیشن باز و ورودی دستی؛ قیمت مثبت/متناهی و زمان ثبت؛ پاک‌کردن mark بدون تغییر SL اولیه.
- [ ] MT5 import در اولین ثبت، initialStopLoss را از SL اولیهٔ رویداد ثبت کند؛ اصلاحات بعدی SL فقط current SL را تغییر دهد.
- [ ] MT5 close/Undo فقط fields مجاز خروج/SL جاری را تغییر دهد؛ initialStopLoss و trade_edit_history حفظ شوند؛ duplicate event idempotent بماند.
- [ ] Slice C Compose fa/en: edit معامله بسته، reason اختیاری/قابل‌فهم، تاریخچهٔ تغییرات، R بر پایه initial SL؛ صفحه باز: set/replace/clear manual mark و floating R با timestamp.
- [ ] تست هم‌زمانی revision، rollback، delete cascade، close/undo، backup/restore و legacy baseline.
- **پذیرش:** تمام محاسبات قابل ردیابی به داده ثبت‌شده؛ هیچ P/L یا order در MT5 به‌صورت خودکار تغییر نکند.

## 9. MT5-LIFECYCLE — تکمیل فنی و پذیرش اعلان MT5
**وضعیت: Partial؛ parser/inbox/matching/audit پیاده شده، lifecycle فیزیکی باز است.**

- [ ] regression برای broker formats، locale numbers، account+ticket exact match، partial/full close، duplicate، ambiguity و unsupported payload.
- [ ] permission دوگانهٔ Android Notification Access و consent درون‌برنامه؛ هر دو باید فعال باشند.
- [ ] رفتار grant/revoke، kill/restart، reboot، package update، notification grouping و permission loss در کد تست‌پذیر باشد.
- [ ] متن خام notification، credentials و account secrets در Room/log/backup ذخیره نشود؛ فقط digest و structured parsed fields.
- [ ] auto-apply تنها full-volume DEAL close با account+ticket یکتا؛ ORDER، modified، partial، ambiguous و unsupported در Review.
- [ ] روی Galaxy A53: grant/revoke/regrant، restart/force-stop، reboot، MetaTrader source packages، format اعلان واقعی و battery/background restriction تست شود.
- **پذیرش CI:** parser/repository/Room/Undo tests. **پذیرش فیزیکی:** owner-only، گزارش نتیجه و نسخه سیستم ثبت شود.

## 10. M3-M4 — metadata و چندحسابی محلی
**وضعیت: Ready؛ PR قدیمی بر پایهٔ schema قبلی است و نباید مستقیم merge شود.**

- [ ] account/instrument metadata فقط user-entered و nullable؛ provenance و زمان تأیید ثبت شود؛ هیچ broker API/credential.
- [ ] position sizing تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر disabled.
- [ ] محاسبه فقط با metadata کامل و synthetic fixtures؛ rounding، currency unavailable و invalid contract tests.
- [ ] چندحسابی/currency isolation در repository، reporting و backup؛ بدون cross-currency conversion.
- [ ] PR تازه از main جاری و Room v14 ساخته شود؛ schema migration فقط با افزایش version، KSP snapshot و restore tests.

## 11. N1-N3 — تحلیل توصیفی و مرور هفتگی آفلاین
**وضعیت: Ready.**

- [ ] correlation فقط توصیفی بین sleep/habit/focus/hydration و trade outcomes؛ minimum sample و missing-data policy.
- [ ] هشدار صریح correlation is not causation؛ هیچ ادعای پزشکی، تشخیص یا علیت.
- [ ] readiness/discipline score با formula versioned، وزن‌های قابل تنظیم و محدودهٔ محدود؛ منبع هر feature قابل مشاهده.
- [ ] weekly review محلی و editable؛ timezone، بازه، دادهٔ ناقص و sample size روشن؛ نتیجهٔ خالی به صفر جعلی تبدیل نشود.
- [ ] unit/aggregation/locale/DST tests و backup compatibility در صورت نیاز.

## 12. O1 — قفل محلی اپ
**وضعیت: In Progress.**

- [ ] PIN فقط به‌صورت digest امن Keystore-peppered ذخیره؛ PIN خام و biometric data هرگز persist نشوند.
- [ ] اتصال BiometricPrompt و device credential؛ lock lifecycle هنگام background/resume و پوشاندن محتوای خصوصی.
- [ ] timeout، backoff/lockout، clock rollback، biometric unavailable/enrollment changed و recovery tests.
- [ ] Permission Center/rationale و راه بازیابی بدون حذف داده و بدون قفل دائمی.

## 13. O6 — پشتیبان‌گیری زمان‌بندی‌شده
**وضعیت: Ready.**

- [ ] WorkManager محلی؛ بدون foreground service یا network permission.
- [ ] SAF URI انتخابی کاربر با grant قابل revoke، atomic temp/replace و recovery.
- [ ] آخرین backup status و اخطار سن پشتیبان صادقانه؛ هرگز ادعای backup موفق بدون فایل معتبر.
- [ ] retry، process death، reboot، storage full، SAF revoke و restore tests؛ فیزیکی روی دستگاه.

## 14. O2 — Widget، quick capture و Tile
**وضعیت: Ready.**

- [ ] Today/Next task snapshot با empty/stale state و update پس از تغییر داده.
- [ ] quick capture فقط task یا trade note؛ هیچ order action و هیچ متن حساس روی lock screen.
- [ ] Quick Settings Tile فقط navigation یا capture امن؛ disabled-module behavior.
- [ ] process death، update، privacy و lifecycle tests.

## 15. O7 — یادآور زمینه‌ای
**وضعیت: Ready.**

- [ ] ruleهای opt-in فقط با دادهٔ محلی و rate limit؛ quiet hours، dedupe، timezone، channel و snooze.
- [ ] revoke/disable و timezone-change tests؛ reminder هرگز completion را ثبت نکند.

## 16. RC — نسخهٔ انتشار
**وضعیت: Blocked تا اتمام گروه‌های MT5 و UI/UX و QA مالک.**

- [ ] همه گروه‌های UI-I18N، O4، UI-MOTION، UI-A11Y، UI-REFACTOR، UI-TODAY-TRADING و UI-SCREENSHOTS تکمیل و ادغام شوند.
- [ ] TRADE-EDIT B2/C و MT5-LIFECYCLE code tests سبز؛ Fast Gate exact-head، Heavy/release gate و docs-sync سبز.
- [ ] هیچ literal فارسی UI باقی نماند؛ screenshot و changelog دقیق باشند؛ app version/release notes با قابلیت‌های واقعی برابر.
- [ ] مالک: نصب/upgrade و smoke روی Galaxy A53، TalkBack/font scale/RTL، MT5 lifecycle، Health Connect، SAF، alarms/Doze/reboot را انجام دهد.
- [ ] مالک: release settings، production keystore/signing، secret permissions و انتشار در store را فراهم کند.
- [ ] تا قبل از تکمیل آزمون فیزیکی و signing هیچ APK به‌عنوان Release/QA-approved معرفی نشود.
