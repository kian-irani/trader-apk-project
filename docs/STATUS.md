# وضعیت پروژه — مرجع واحد جاری

  > آخرین بازبینی: 2026-12-08 (PR #201 ادغام شد؛ CI پس از merge در حال اجرا)  
> مخزن: `kian-irani/trader-apk-project`  
> شاخه اصلی: `main`  
> آخرین main: `c608239767290d195f61d1f65770e1239f12f0cc` (PR #201 ادغام شد؛ post-merge CI در حال اجراست)  
> آخرین SHA کد Native با CI کامل PASS: `b8f77b911e853a5285872aca42483b8421298509`

## خلاصه اجرایی

پروژه یک اپلیکیشن جامع **Native Android** با Kotlin و Jetpack Compose است. WebView و JavaScript Bridge جزو Runtime نیستند و هیچ قابلیت جدیدی روی WebView/HTML/JS/PWA ساخته نمی‌شود. Life Planner هسته محصول است؛ Trading و MT5 ماژول‌های مکمل هستند.

- NATIVE-01 تا NATIVE-09 در main ادغام شده‌اند؛ NATIVE-06.5 اکنون provenance ساختاریافته Health Connect را نیز در PR #201 دریافت کرده است.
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
| NATIVE-04 | Done | Domain، Room، DataStore و Repository؛ Schema v5 |
| NATIVE-05 | Integrated; UX/device QA open | Today، Planner، Calendar و Checklist |
| NATIVE-06 | Pagination + structured provenance integrated; device QA open | PR #196 pagination و PR #201 source record ID، provider package و start/end zone offsets را با Room migration 5→6 و backup schema v3 اضافه کردند؛ Device QA واقعی باز است |
| NATIVE-07 | Integrated; UX/device QA open | Workout، hydration، optional nutrition و focus |
| NATIVE-08 | Integrated; UX/device QA open | Tasks، Events و Finance |
| NATIVE-09 | Integrated; UX acceptance open | Manual trade journal، CRUD، checklist و R metrics |
| NATIVE-09.5 | Done | تست Compose برای BUY/SELL invalid geometry، عدم ذخیره، optional stops و P/L بدون Exit؛ PR #183 |
| NATIVE-10 | Implemented; physical lifecycle QA open | NotificationListener، dual consent، MT5 inbox، review/edit/discard و confirmed import |
| NATIVE-10.6 | Core queue fix merged; lifecycle QA open | PR #186: سقف ۵۰۰ Pending، dedupe پیش از ظرفیت، عدم حذف خودکار Pending، prune فقط history بازبینی‌شده و هشدار پایدار برای queue-full/storage failure؛ reconnect/replay و Device QA هنوز باز است |
| NATIVE-11 | Implemented; physical recovery QA open | Room + DataStore backup/restore، encryption، SAF و recovery journal؛ تست خودکار ادغام شده |
| NATIVE-12 | Implemented; correctness/UX QA open | گزارش‌های Trading/Life/Wellness/Finance و جداسازی حساب/ارز |
| NATIVE-13 | Partial | security guardrails موجود؛ TalkBack، RTL/font-scale، performance و Device QA باز |
| NATIVE-14 | Runtime boundary verified; final audit open | Manifest/NativeMainActivity، حذف APIهای WebView/Bridge و `assets.srcDirs = []`؛ Legacy source خارج از APK، smoke و audit نهایی باز |
| NATIVE-15 | Blocked by quality/device gates | publisher برای نسخه‌های Debug Preview سخت‌سازی شده؛ RC کامل هنوز مجاز نیست |

UX-00 تا UX-07 همگی Partial هستند؛ PR #191 فقط جهت ریشه Layout را از locale انتخابی مشتق می‌کند و ترجمه کامل متن‌ها را انجام نمی‌دهد؛ ادغام PRهای Design System، Settings و Planner به‌تنهایی معیار پذیرش کامل هر جریان را پوشش نمی‌دهد.

## CI — آخرین شواهد واقعی main

آخرین main: `6be49fd813b2a704e028c71b0322c36ebb27d27a` (PR #195 و #196؛ post-merge CI در حال اجرا)  
SHA کد Native تأییدشده پیشین: `b8f77b911e853a5285872aca42483b8421298509`

| Workflow | Run | نتیجه | پوشش مشاهده‌شده |
|---|---:|---|---|
| Android CI | [48079356351](https://github.com/kian-irani/trader-apk-project/actions/runs/48079356351) | PASS | Android Debug + Room schema، unit tests، Android lint، assembleDebug و Legacy regression/workflow lint روی SHA `95de29d` |
| CodeQL | [48079356369](https://github.com/kian-irani/trader-apk-project/actions/runs/48079356369) | PASS | تحلیل Java/Kotlin و JavaScript/TypeScript روی SHA `95de29d` |
| Documentation link check | [48079356452](https://github.com/kian-irani/trader-apk-project/actions/runs/48079356452) | PASS | لینک‌های مستندات روی SHA `95de29d` |
| Safe topic branch cleanup | [48079356334](https://github.com/kian-irani/trader-apk-project/actions/runs/48079356334) | PASS | پاک‌سازی امن پس از push به main روی SHA `95de29d` |

**CI پس از PR #196:** روی main SHA `6be49fd813b2a704e028c71b0322c36ebb27d27a`، Android Debug + Room schema، تحلیل Java/Kotlin، تحلیل JavaScript/TypeScript، Legacy regression/workflow lint و safe topic branch cleanup در آخرین بررسی در حال اجرا بودند؛ نتیجه نهایی هنوز ثبت نشده است.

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
| [#195](https://github.com/kian-irani/trader-apk-project/pull/195) | Reconcile PLAN/ROADMAP/STATUS with main | Merged با SHA `a392d6a`؛ اصلاح یافته Health Connect و ثبت شواهد واقعی |\n| [#201](https://github.com/kian-irani/trader-apk-project/pull/201) | Persist Health Connect sleep provenance | Merged با SHA `c608239`؛ Room migration 5→6، schema v6 و backup schema v3؛ Device QA باز |

### PRهای باز

- [#198](https://github.com/kian-irani/trader-apk-project/pull/198) — مستندات وضعیت پس از ادغام PR #196؛ شاخه قبلی به‌روزرسانی‌اش متوقف شد و PR جایگزین از main جدید ساخته می‌شود.
- [#199](https://github.com/kian-irani/trader-apk-project/pull/199) — جلوگیری از overwrite شدن ویرایش‌های دستی در import مجدد Health Connect؛ ادغام شد.
- [#197](https://github.com/kian-irani/trader-apk-project/pull/197) بسته و superseded شد؛ نباید ادغام شود.
- PR #195، #196 و #199 ادغام شدند و دیگر PR باز محسوب نمی‌شوند.
- PR #192 بسته شد چون پس از merge شدن PR #191 شاخه‌اش stale شد؛ همان تغییر تستی بدون تغییر در PR #193 منتقل و ادغام شد.
- ۱۱ مورد Dependabot از #78 تا #88 هستند: #78 GitHub Script، #79 Navigation Compose، #80 Setup Python، #81 Setup Java، #82 Dependency Review، #83 Setup Go، #84 Setup Node، #85 Gradle Wrapper، #86 Robolectric، #87 AGP و #88 Kotlin.

PRهای فوق باید با آخرین main مقایسه شوند. ارتقای Gradle/AGP/Kotlin به‌صورت هماهنگ و در یک compatibility matrix بررسی شود؛ ادغام گروهی یا Major upgrade بدون CI مستقل ممنوع است.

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

1. ادغام PR #198 مستندات وضعیت را پس از ادغام PR #196 به‌روزرسانی می‌کند؛ شاخه قبلی به علت جلو رفتن main superseded شد.nnect اکنون insert-only است و رکوردهای دستی را overwrite نمی‌کند؛ exact-head CI موفق بود.n را ثبت کن.
2. افزودن structured Health Connect provenance و zone offsets به Room با migration سازگار، idempotent import و حفظ رکوردهای دستی؛ سپس backup/restore و Device QA.
3. ادامه reconnect/replay و Device QA برای NATIVE-10.6 / Issue #49؛ PR #193 پوشش تستی اعتبارسنجی ورودی را اضافه کرد و CI exact-head آن PASS شد.
4. ادامه UX-00…UX-07 و NATIVE-10.5، NATIVE-11.5، NATIVE-12.4 و NATIVE-13/14 با مالکیت فایل/ماژول مستقل.
5. بررسی Dependabot compatibility matrix و Branch protection؛ سپس عبور از Gateهای NATIVE-15.
4. بررسی Dependabot compatibility matrix و Branch protection.
5. پس از عبور تمام Gateها، Native-15 Release Candidate و Preview کنترل‌شده.
