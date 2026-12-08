# وضعیت پروژه — مرجع واحد جاری

> آخرین بازبینی: 2026-12-08  
> مخزن: `kian-irani/trader-apk-project`  
> شاخه اصلی: `main`  
> آخرین merge SHA روی main؛ post-merge CI/CodeQL/Docs PASS: `3b006eea20df654e5209beb713e7d733c762ede0`

## ممیزی مستندات

گزارش یافته‌ها و دامنه اصلاحات این نشست در [PROJECT_AUDIT_2026-12-08.md](PROJECT_AUDIT_2026-12-08.md) ثبت شده است.

## خلاصه

پروژه در مسیر ساخت **اپلیکیشن جامع Native Android** است. Android Runtime با Kotlin/Compose است؛ WebView و JavaScript Bridge از Runtime حذف شده‌اند. هیچ توسعه قابلیت محصول روی WebView/HTML/JS/PWA انجام نمی‌شود. Web/PWA قدیمی هدف محصول نیست.

NATIVE-01 تا NATIVE-09 ادغام شده‌اند. NATIVE-10 تا NATIVE-12 قابلیت‌های اصلی را دارند، اما پذیرش فیزیکی و QA نهایی باز است. NATIVE-13 و UX-00…UX-07 هنوز به‌طور کامل بسته نشده‌اند. NATIVE-15 تا عبور از Gateهای کیفیت و Device QA مسدود است.

## وضعیت Native

| شناسه | وضعیت | شواهد/باقی‌مانده |
|---|---|---|
| NATIVE-01 | Done | ADR-0001 و ممیزی معماری |
| NATIVE-02 | Done | Native shell و Design foundation |
| NATIVE-03 | Integrated; UX acceptance open | Onboarding، Settings و Permission Center؛ end-to-end lifecycle باز |
| NATIVE-04 | Done | Domain، Room، DataStore و Repository؛ Schema فعلی v5 |
| NATIVE-05 | Integrated; device/UX QA open | Today، Planner، Calendar و Checklist |
| NATIVE-06 | Integrated; device/UX QA open | Sleep/Health Connect read-only، Habits و reminders |
| NATIVE-07 | Integrated; device/UX QA open | Workout، hydration، optional nutrition و focus |
| NATIVE-08 | Integrated; device/UX QA open | Tasks، Events و Finance |
| NATIVE-09 | Integrated; UX acceptance open | Manual trade journal، checklist، R metrics |
| NATIVE-10 | Implemented; physical lifecycle QA open | Native NotificationListener، consent دوگانه، MT5 inbox، review/edit/discard و import تأییدشده |
| NATIVE-11 | Implemented; physical recovery QA open | Backup/Restore کامل Room + DataStore، encryption، SAF و recovery journal؛ تست خودکار migration/corruption/process-death/large data |
| NATIVE-12 | Implemented; final correctness/UX QA open | گزارش‌های Trading/Life/Wellness/Finance؛ تفکیک حساب و ارز صریح |
| NATIVE-13 | Partial | security guardrails موجود؛ TalkBack، full RTL/font-scale، performance و Device QA باز |
| NATIVE-14 | Runtime removal done; audit open | PR #156، حذف WebView Activity/JS bridge و asset mirror؛ parity/device smoke و Legacy dependency audit باز |
| NATIVE-15 | Blocked by gates | PR #179 سخت‌سازی Native Preview publisher؛ RC کامل تا تکمیل QA مجاز نیست |

## UX workstream

تمام موارد زیر **Partial** هستند تا معیارهای کاملشان با تست و بازبینی بصری تأیید شود:

- UX-00: Golden baseline و visual audit سراسری.
- UX-01: semantic theme، typography، components، gallery و پوشش تمام صفحه‌ها.
- UX-02: registry-driven Settings/Navigation، typed preferences و dependency behavior.
- UX-03: onboarding، permission rationale، opt-in/revocation lifecycle.
- UX-04: dashboard قابل تنظیم، empty/disabled states و navigation restoration.
- UX-05: trade CRUD، فیلتر/جزئیات، نمودار و accessibility.
- UX-06: planner/lifestyle end-to-end و persistence/scheduling.
- UX-07: RTL/LTR، اعداد مالی، font scale، TalkBack، reduced motion و performance.

PR #169 (Design System foundation)، #170 (Settings search) و #171 (Planner/Today accessibility regression) ادغام شده‌اند؛ این PRها به‌تنهایی کل UX milestoneها را Done نمی‌کنند.

## CI و PRهای باز

### main

- Android CI: Run [48051405629](https://github.com/kian-irani/trader-apk-project/actions/runs/48051405629) — PASS روی SHA `3b006eea20df654e5209beb713e7d733c762ede0`.
- CodeQL: Run [48051405663](https://github.com/kian-irani/trader-apk-project/actions/runs/48051405663) — PASS روی همان SHA.
- Documentation Link Check: Run [48051405493](https://github.com/kian-irani/trader-apk-project/actions/runs/48051405493) — PASS.
- این Runها وضعیت main پس از PR #181 را ثابت می‌کنند؛ هر تغییر جدید باید روی exact head خودش اعتبارسنجی شود.

### Pull Requests

| PR | موضوع | آخرین وضعیت مشاهده‌شده | اقدام |
|---|---|---|---|
| [#181](https://github.com/kian-irani/trader-apk-project/pull/181) | Native Preview publishing hardening | Merged با SHA `3b006eea20df654e5209beb713e7d733c762ede0`؛ شش Check و post-merge main CI/CodeQL/Docs PASS | workflow آماده است؛ انتشار واقعی تا NATIVE-15 مسدود |
| [#178](https://github.com/kian-irani/trader-apk-project/pull/178) | Trading RTL/large-font regression | Merged با SHA `98d51cc31821ec4045e29357ad16b5076ecac0a8`; پنج Check و post-merge CI/CodeQL PASS | Done |
| #182 | ممیزی و همگام‌سازی مستندات Native | شاخه جدید بر مبنای main `3b006eea`؛ PR در مرحله ساخت/اعتبارسنجی | پس از PR #182 exact-head checks |
| #81 | setup-java 5→6 | Open؛ base قدیمی | rebase/compatibility review |
| #78–#80، #82–#85 | GitHub Actions / Gradle | Open؛ چند مورد non-mergeable و base قدیمی | گروه‌بندی بر اساس runtime/toolchain و تست مستقل |
| #86 | Robolectric 4.16.1→4.18.1 | Open؛ base قدیمی | compatibility review |
| #87 | AGP 8.13.0→9.5.3 | Open؛ Major، non-mergeable | فعلاً Merge نشود |
| #88 | Kotlin 2.3.0→2.5.0 | Open؛ Major، non-mergeable | فعلاً Merge نشود |
| #65 | branch pruning | Open؛ non-mergeable و قدیمی | بازبینی ارزش/تداخل با Workflow فعلی |

### رفع شکست PR #178

- شکست اولیه در `TradingAccessibilityRegressionTest` به این دلیل بود که آیتم LazyColumn پیش از اسکرول کانتینر بیرونی در semantics tree قابل یافتن نبود.
- اصلاح: افزودن testTag به لیست و اسکرول کانتینر بیرونی پیش از assert؛ Assertionهای RTL، Font Scale و reachability حفظ شدند.
- PR #178 روی head `fd64f695e2745884a61f1c1d16fa9fc2accf44be` با پنج Check موفق و merge SHA `98d51cc31821ec4045e29357ad16b5076ecac0a8` ادغام شد.
- Post-merge main CI `48049541320` و CodeQL `48049541305` هر دو PASS شدند.

## GitHub Issues

**Open Native issues:** #52 (UX/accessibility), #49 (MT5 queue reliability), #48 (MT5 opt-in QA), #51 (trade geometry), #50 (Health Connect pagination/time mapping), #32 (Native device QA), #47 (Settings QA), #46 (Health Connect device QA), #45 (MT5 lifecycle QA), #44 (onboarding/settings QA), #31 (UX umbrella), #4 (Today acceptance).

**Closed as not planned:** #53 and #29 (PWA work), #2 (Legacy WebView baseline), #30 (old repository consolidation). Closing #30 does not archive/delete the separate legacy repository.

Detailed current acceptance criteria are in [PLAN.md](PLAN.md) and each linked issue.

## Release و Device QA

- یک Native Preview محدود Wellness-only و Debug/unsigned قبلی وجود دارد؛ این نسخه نماینده اپلیکیشن کامل نیست.
- PR #179 مسیر انتشار Preview را محدود به tag نسخه‌دار، HEAD دقیق main و checkهای موفق می‌کند؛ هنوز همه Gateهای PR تکمیل نشده‌اند.
- هیچ ادعایی درباره Production signing، Play Store release یا QA کامل گوشی واقعی وجود ندارد.
- Device QA باز: چرخه واقعی Notification Access/MT5، Backup/Restore و recovery، Alarm/Doze/Restart، TalkBack، Font Scale و performance.
- تست‌های Robolectric/Compose فقط QA خودکار هستند و جای تست روی گوشی واقعی را نمی‌گیرند.

## ریسک‌ها و موانع

1. **UX acceptance debt:** چندین PR مستقل ادغام شده‌اند، اما پوشش تمام صفحه‌ها و معیارهای end-to-end کامل نیست.
2. **MT5 real-world lifecycle:** تست واقعی grant/revoke/restart و payloadهای واقعی هنوز ثبت نشده است.
3. **Backup device recovery:** تست خودکار خوب است، اما SAF و recovery واقعی گوشی تأیید نشده است.
4. **Toolchain upgrade PRs:** چند PR Major/Actions stale و non-mergeable هستند؛ ادغام گروهی خطرناک است.
5. **Branch protection:** وضعیت Ruleset باید با دسترسی مالک در GitHub Settings بررسی و فعال شود؛ دسترسی Admin از اتصال فعلی اثبات نشده است.
6. **Legacy web residue:** WebView runtime حذف شده؛ باقی‌مانده‌های source/docs فقط با هدف حذف ایمن یا حفظ تست تاریخی ممیزی شوند، نه توسعه.

## Needs-User

- فعال‌سازی Branch protection/Ruleset از GitHub Settings با دسترسی مالک.
- انجام و ثبت تست روی دستگاه Android واقعی برای MT5، Backup/Restore، Reminder/Doze و TalkBack.
- در صورت نیاز به Production release، تنظیم Secretهای signing فقط در GitHub Actions Secrets؛ Secret در چت یا مخزن ارسال نشود.

## نقطه ادامه

1. تکمیل ممیزی/همگام‌سازی مستندات از شاخه `docs/native-plan-roadmap-reconciliation-2026-12-08`.
2. رفع ریشه‌ای QA-01 در PR #178.
3. تکمیل CodeQL و بازبینی نهایی PR #179.
4. بررسی Toolchain PRهای Dependabot با یک ماتریس سازگاری؛ بدون ارتقای تصادفی.
5. ادامه UX-00…UX-07 و NATIVE-10.5/11.5/12.4/13/14/15 با مالکیت فایل مستقل.
