# وضعیت پروژه — مرجع واحد جاری

  > آخرین بازبینی: 2026-12-08 (PRهای #201، #203، #204، #205 و #206 ادغام شده‌اند؛ post-merge CI روی main در حال اجراست)  
> مخزن: `kian-irani/trader-apk-project`  
> شاخه اصلی: `main`  
> آخرین main: `36638475059e74094b1b8c811cc9b6a1f7e6df31` (ادغام PR #206؛ CI پس از merge در حال اجراست)  
> آخرین SHA کد Native با CI کامل PASS قبلی: `b8f77b911e853a5285872aca42483b8421298509`؛ post-merge Android CI و CodeQL روی main مستنداتی `36638475059e74094b1b8c811cc9b6a1f7e6df31` نیز PASS شدند.

## خلاصه اجرایی

پروژه یک اپلیکیشن جامع **Native Android** با Kotlin و Jetpack Compose است. WebView و JavaScript Bridge جزو Runtime نیستند و هیچ قابلیت جدیدی روی WebView/HTML/JS/PWA ساخته نمی‌شود. Life Planner هسته محصول است؛ Trading و MT5 ماژول‌های مکمل هستند.

- NATIVE-01 تا NATIVE-09 در main ادغام شده‌اند.
- NATIVE-10 تا NATIVE-12 پیاده‌سازی شده‌اند؛ QA واقعی دستگاه و پذیرش‌های نهایی باز هستند.
- NATIVE-13 و UX-00…UX-07 هنوز در وضعیت Partial هستند.
- NATIVE-14: Native entry point، نبود WebView/JS bridge در سورس اجرایی و خارج‌کردن assetهای Legacy از APK با Gradle و CI guard تأیید شده؛ smoke/device QA و ممیزی باقیمانده‌های Legacy هنوز باز است.
- NATIVE-15: مسیر Native Debug Preview سخت‌سازی شده، اما انتشار Preview واقعی و RC کامل تا عبور از Gateها مجاز نیست.

## وضعیت Native و UX

| شناسه | وضعیت جاری | شواهد / مانده |
|---|---|---|
| NATIVE-01 | Done | ADR-0001 و تصمیم معماری Native |
| NATIVE-02 | Done | Kotlin/Compose shell و Design foundation |
| NATIVE-03 | Integrated; UX/device QA open | Onboarding، Settings و Permission Center |
| NATIVE-04 | Done | Domain، Room، DataStore و Repository؛ Schema v6؛ migration 5→6 در PR #201 |
| NATIVE-05 | Integrated; UX/device QA open | Today، Planner، Calendar و Checklist |
| NATIVE-06 | Pagination + structured provenance integrated; device QA open | PR #196 صفحه‌بندی و PR #201 ذخیره source record ID، provider package و start/end zone offsets را با migration 5→6 و backup schema v3 اضافه کردند؛ تست دستگاه واقعی و بررسی DST/overlap باز است |
| NATIVE-07 | Integrated; UX/device QA open | Workout، hydration، optional nutrition و focus |
| NATIVE-08 | Integrated; UX/device QA open | Tasks، Events و Finance |
| NATIVE-09 | Integrated; UX acceptance open | Manual trade journal، CRUD، checklist و R metrics |
| NATIVE-09.5 | Done | تست Compose برای BUY/SELL invalid geometry، عدم ذخیره، optional stops و P/L بدون Exit؛ PR #183 |
| NATIVE-10 | Implemented; physical lifecycle QA open | NotificationListener، dual consent، MT5 inbox، review/edit/discard و confirmed import |
| NATIVE-10.6 | Queue reliability + automated replay regression integrated; physical lifecycle QA open | PR #186: سقف ۵۰۰ Pending، dedupe پیش از ظرفیت، عدم حذف خودکار Pending و هشدار queue-full/storage failure؛ PR #204 بازپخش پس از ۲۴ ساعت را در تست coordinator پوشش می‌دهد؛ اتصال مجدد واقعی Listener و Device QA باز است |
| NATIVE-11 | Implemented; physical recovery QA open | Room + DataStore backup/restore، encryption، SAF و recovery journal؛ تست خودکار ادغام شده |
| NATIVE-12 | Implemented; correctness/UX QA open | گزارش‌های Trading/Life/Wellness/Finance و جداسازی حساب/ارز |
| NATIVE-13 | Partial | security guardrails موجود؛ TalkBack، RTL/font-scale، performance و Device QA باز |
| NATIVE-14 | Runtime boundary verified; final audit open | Manifest/NativeMainActivity، حذف APIهای WebView/Bridge و `assets.srcDirs = []`؛ Legacy source خارج از APK، smoke و audit نهایی باز |
| NATIVE-15 | Blocked by quality/device gates | publisher برای نسخه‌های Debug Preview سخت‌سازی شده؛ RC کامل هنوز مجاز نیست |

UX-00 تا UX-07 همگی Partial هستند؛ PR #191 فقط جهت ریشه Layout را از locale انتخابی مشتق می‌کند و ترجمه کامل متن‌ها را انجام نمی‌دهد؛ ادغام PRهای Design System، Settings و Planner به‌تنهایی معیار پذیرش کامل هر جریان را پوشش نمی‌دهد.

## CI — آخرین شواهد واقعی main

**Post-merge verification پس از PR #206:** روی main SHA `36638475059e74094b1b8c811cc9b6a1f7e6df31`، Android CI [48122505090](https://github.com/kian-irani/trader-apk-project/actions/runs/48122505090)، CodeQL [48122504966](https://github.com/kian-irani/trader-apk-project/actions/runs/48122504966)، Documentation link check [48122504996](https://github.com/kian-irani/trader-apk-project/actions/runs/48122504996) و Safe topic branch cleanup [48122504974](https://github.com/kian-irani/trader-apk-project/actions/runs/48122504974) همگی PASS شدند. بنابراین CI پس از merge روی این SHA تکمیل شده است. این نتیجه، PR #207 یا هر SHA بعدی را پوشش نمی‌دهد.


آخرین main: `2872039da1be94f2be4b10541111ff14f23f640f` (پس از ادغام PR #205؛ post-merge CI در حال اجرا)  
SHA کد Native: `2872039da1be94f2be4b10541111ff14f23f640f`؛ این تغییر صرفاً مستنداتی است و CI پس از merge هنوز در حال اجراست.

| Workflow | Run | نتیجه | پوشش مشاهده‌شده |
|---|---:|---|---|
| Android CI | [48079356351](https://github.com/kian-irani/trader-apk-project/actions/runs/48079356351) | PASS | Android Debug + Room schema، unit tests، Android lint، assembleDebug و Legacy regression/workflow lint روی SHA `95de29d` |
| CodeQL | [48079356369](https://github.com/kian-irani/trader-apk-project/actions/runs/48079356369) | PASS | تحلیل Java/Kotlin و JavaScript/TypeScript روی SHA `95de29d` |
| Documentation link check | [48079356452](https://github.com/kian-irani/trader-apk-project/actions/runs/48079356452) | PASS | لینک‌های مستندات روی SHA `95de29d` |
| Safe topic branch cleanup | [48079356334](https://github.com/kian-irani/trader-apk-project/actions/runs/48079356334) | PASS | پاک‌سازی امن پس از push به main روی SHA `95de29d` |

**CI پس از PR #204:** روی main SHA `65665bbc3b0142af9a148d91da87143be723abcd`، Android CI، CodeQL و safe topic branch cleanup در آخرین بررسی در حال اجرا بودند؛ Documentation link check موفق شده است. نتیجه نهایی Android CI و CodeQL هنوز ثبت نشده است. Runها: [Android CI](https://github.com/kian-irani/trader-apk-project/actions/runs/48117597064)، [CodeQL](https://github.com/kian-irani/trader-apk-project/actions/runs/48117597160)، [Documentation link check](https://github.com/kian-irani/trader-apk-project/actions/runs/48117597186)، [Safe topic branch cleanup](https://github.com/kian-irani/trader-apk-project/actions/runs/48117597187).

در Android CI روی SHA کد `b8f77b9` و سپس main مستنداتی `95de29d`، validate Room، Native privacy، Native-only runtime، Native security/quality، unit tests، Android lint، assembleDebug و Legacy regression/workflow lint موفق بوده‌اند. هر دو Job CodeQL روی هر دو SHA موفق‌اند. Checkهای PR #186 روی head `58f4ac7111e9bdee25feb59c58a74200cfb71c16` شامل Dependency Review، Documentation link check و Artwork export نیز موفق بوده‌اند (Runs: [48076907055](https://github.com/kian-irani/trader-apk-project/actions/runs/48076907055)، [48076906903](https://github.com/kian-irani/trader-apk-project/actions/runs/48076906903)، [48076906782](https://github.com/kian-irani/trader-apk-project/actions/runs/48076906782)).

این شواهد فقط SHA اعلام‌شده را پوشش می‌دهند؛ هر تغییر جدید باید روی exact head خودش اعتبارسنجی شود.

## Pull Requests

### ادغام‌شده در آخرین زنجیره

| PR | موضوع | نتیجه |
|---|---|---|
| [#178](https://github.com/kian-irani/trader-apk-project/pull/178) | Trading RTL / large-font regression | Merged؛ تست دسترس‌پذیری اصلاح شد |
| [#181](https://github.com/kian-irani/trader-apk-project/pull/181) | Native Debug Preview publisher hardening | Merged؛ انتشار واقعی همچنان gate دارد |
| [#182](https://github.com/kian-irani/trader-apk-project/pull/182) | Native product/repository documentation audit | Merged |
| [#183](https://github.com/kian-irani/trader-apk-project/pull/183) | Native trade validation feedback tests | Merged؛ exact-main CI موفق |
| [#184](https://github.com/kian-irani/trader-apk-project/pull/184) | Safe main-push topic branch cleanup | Merged؛ Workflow روی main فعال است |
| [#185](https://github.com/kian-irani/trader-apk-project/pull/185) | Reconcile live status, plan and roadmap | Merged؛ مستندات با شواهد قبل از PR #186 همگام شدند |
| [#186](https://github.com/kian-irani/trader-apk-project/pull/186) | MT5 pending inbox queue reliability | Merged؛ pending eviction متوقف شد و queue/storage warnings افزوده شدند؛ Device reconnect QA باز است |
| [#191](https://github.com/kian-irani/trader-apk-project/pull/191) | Locale-aware RTL/LTR root layout | Merged؛ exact-head Android CI و CodeQL PASS؛ localization کامل و Device QA باز است |
| [#193](https://github.com/kian-irani/trader-apk-project/pull/193) | MT5 pending inbox validation tests | Merged؛ دو regression test برای capture key/timestamp و invalid review mutation؛ exact-head Android CI و CodeQL PASS |
| [#195](https://github.com/kian-irani/trader-apk-project/pull/195) | Reconcile PLAN/ROADMAP/STATUS with main | Merged با SHA `a392d6a`؛ اصلاح یافته Health Connect و ثبت شواهد واقعی |
| [#201](https://github.com/kian-irani/trader-apk-project/pull/201) | Health Connect structured provenance | Merged؛ Room schema v6، migration 5→6 و backup schema v3 |
| [#203](https://github.com/kian-irani/trader-apk-project/pull/203) | Reconcile docs after Health Connect provenance | Merged |
| [#204](https://github.com/kian-irani/trader-apk-project/pull/204) | MT5 reconnect/replay after 24-hour delay | Merged؛ regression test روی exact head PASS؛ Device QA همچنان باز است |
| [#205](https://github.com/kian-irani/trader-apk-project/pull/205) | Reconcile docs after PR #204 | Merged |
| [#206](https://github.com/kian-irani/trader-apk-project/pull/206) | Reconcile live status after PR #205 | Merged؛ تمام ۸ check روی exact head موفق |

### PRهای باز

- PR #205 و PR #206 (همگام‌سازی وضعیت پس از PRهای #204 و #205) ادغام شده‌اند. در حال حاضر PR باز محصولی/عملیاتی دیگری ثبت نشده؛ ۱۱ PR باز Dependabot از #78 تا #88 باقی مانده‌اند.
- PRهای #201، #203، #204، #205 و #206 ادغام شده‌اند؛ #197 و #198 superseded/بسته‌اند و #199 نیز ادغام شده است.
- PR #192 بسته شد چون پس از merge شدن PR #191 شاخه‌اش stale شد؛ همان تغییر تستی بدون تغییر در PR #193 منتقل و ادغام شد.
- ۱۱ مورد Dependabot از #78 تا #88 هستند: #78 GitHub Script، #79 Navigation Compose، #80 Setup Python، #81 Setup Java، #82 Dependency Review، #83 Setup Go، #84 Setup Node، #85 Gradle Wrapper، #86 Robolectric، #87 AGP و #88 Kotlin.

PRهای فوق با main SHA `36638475059e74094b1b8c811cc9b6a1f7e6df31` مقایسه شدند: هر ۱۱ شاخه Dependabot یک Commit جلوتر و ۲۸ تا ۹۲ Commit عقب‌تر هستند؛ هرکدام فقط یک Commit تغییر دارند. Checkهای تاریخی #78، #80–#84 و #86 روی head قدیمی موفق‌اند؛ #79، #85، #87 و #88 دارای شکست در Android/Kotlin یا workflow lint هستند. این نتایج قدیمی، اعتبارسنجی روی main فعلی محسوب نمی‌شوند. هیچ PR یا شاخه Dependabot ادغام/حذف نشد.

**Branch cleanup audit:** Workflow [48122504974](https://github.com/kian-irani/trader-apk-project/actions/runs/48122504974) با موفقیت اجرا شد و گزارش نهایی آن `Deleted 0; preserved 110` بود. تمام شاخه‌های باقی‌مانده به‌علت PR باز یا diff/Commit منحصربه‌فرد حفظ شدند؛ حذف دستی شاخه‌های diverged خلاف سیاست مخزن است. شاخه `chore/disable-dependabot-automation` نیز یک Commit منحصربه‌فرد دارد که `.github/dependabot.yml` را حذف می‌کند؛ این تغییر در main ادغام نشده و عمداً دست‌نخورده باقی مانده است. فایل فعلی `.github/dependabot.yml` همچنان زمان‌بندی هفتگی دارد؛ توقف کامل زمان‌بندی نیازمند تصمیم/اقدام جداگانه مالک است.

## GitHub Issues

Issueهای باز Native: #52 (Design System/accessibility)، #50 (Health Connect pagination/time mapping)، #49 (MT5 queue reliability)، #48 (MT5 pending-event preservation)، #47 (Settings QA)، #46 (Health Connect device QA)، #45 (MT5 lifecycle QA)، #44 (onboarding/settings QA)، #32 (device QA/runtime parity)، #31 (UX umbrella) و #4 (Today acceptance).

Issue #51 مربوط به اعتبارسنجی معامله پس از تکمیل تست‌های Compose در PR #183 بسته شد. Issueهای Dependabot نیز در backlog باز هستند. شرح و معیار پذیرش هر Issue باید از همان Issue جاری خوانده شود؛ Legacy findings که با Native supersede شده‌اند، معیار فنی جاری محسوب نمی‌شوند.

## معماری و مرز Legacy

- Android entry point: `.NativeMainActivity`.
- Manifest فاقد WebView Activity و JavaScript Bridge است.
- Native runtime source با guard از importهای `android.webkit`، `@JavascriptInterface` و ساخت WebView محافظت می‌شود.
- Gradle با `assets.srcDirs = []` assetهای قدیمی Web/PWA را از APK خارج می‌کند.
- فایل‌های Legacy هنوز در repository source موجودند؛ صرف وجود فایل در Git به معنی بسته‌بندی‌شدن آن در APK نیست. حذف آن‌ها فقط پس از بررسی وابستگی‌های Regression/Workflow انجام شود.
- Offline-first/local-only؛ بدون INTERNET permission، analytics، account/cloud یا online market data.
- MT5 فقط‌خواندنی، opt-in و دوگیت؛ هیچ سفارش/پوزیشن باز، بسته یا ویرایش نمی‌شود.

## QA و Release باقیمانده

- MT5: اعطا/لغو مستقل Notification Access و consent داخل اپ، دریافت واقعی اعلان MetaTrader، restart/force-stop، dedupe، malformed/duplicate/reconnect و حفظ pending events.
- Backup/Restore: SAF export/import، passphrase درست/غلط، فایل خراب، process death، rollback و بازیابی Reminder.
- Reminders: reboot، Doze، timezone/DST، exact-alarm permission و fallback.
- UX/Accessibility: RTL/LTR، mixed financial values، font scale، TalkBack، touch targets، reduced motion و small-screen scrolling.
- Native parity: نصب تازه، upgrade، process death/restart و بررسی APK واقعی.
- Release: provenance، SHA-256، release notes و unsigned Debug Preview؛ هیچ ادعای Production signing یا Play Store بدون شواهد مجاز نیست.

تست‌های Robolectric/Compose و CI جایگزین Device QA فیزیکی نیستند.

## ریسک‌ها و نیازمندی مالک

1. UX acceptance debt در UX-00…UX-07.
2. رفتار reconnect/replay و چرخه‌عمر Listener MT5 روی گوشی واقعی؛ queue-full و persistence warning در PR #186 پوشش خودکار گرفته‌اند.
3. Device QA واقعی برای MT5، Backup/Restore، reminders و accessibility.
4. بررسی compatibility PRهای Dependabot بدون تغییر تصادفی Toolchain.
5. فعال‌سازی/تأیید Branch protection و required checks در GitHub Settings.
6. اجرای Branch inventory نهایی؛ Workflow #184 فقط شاخه‌های کاملاً contained در main را حذف می‌کند و شاخه‌های دارای diff منحصربه‌فرد را حفظ می‌کند.

## نقطه ادامه

1. post-merge Android CI، CodeQL، Documentation link check و safe cleanup روی main SHA `36638475059e74094b1b8c811cc9b6a1f7e6df31` همگی PASS شدند (Runs: 48122505090، 48122504966، 48122504996، 48122504974).
2. انجام Device QA برای Health Connect provenance، pagination، offsets، DST، overlap و حفظ رکوردهای دستی؛ Issueهای #50 و #46.
3. تکمیل reconnect/replay و lifecycle QA برای MT5؛ تست بازپخش ۲۴ ساعته PR #204 اضافه شده، اما آزمون اعلان واقعی، revoke/resume و force-stop روی گوشی لازم است؛ Issueهای #49 و #45.
4. ادامه UX-00…UX-07، Settings/Permission Center، Backup/Restore و Reminders با تست‌های مستقل و بدون ادعای Device QA پیش از اجرای واقعی.
5. بررسی ۱۱ PR Dependabot با compatibility matrix؛ به‌ویژه Kotlin 2.5، AGP 9.5 و Gradle 9.9 به‌صورت هماهنگ و بدون ادغام خودکار.
6. اجرای branch inventory؛ Workflow پاک‌سازی فعلی فقط شاخه‌های کاملاً contained در main را حذف می‌کند و شاخه‌های دارای diff منحصربه‌فرد یا PR باز را حفظ می‌کند. فعال‌سازی Branch protection/required checks توسط مالک باقی است.

