# Agent guide

This is the only repository-root agent instruction file. Long-form policy lives in [docs/governance/MASTER_PROJECT_INSTRUCTIONS.md](docs/governance/MASTER_PROJECT_INSTRUCTIONS.md).

## Start and source of truth
1. Read this file and [docs/STATUS.md](docs/STATUS.md).
2. Read the relevant skill in `.github/skills/` before using its workflow.
3. Use [docs/PLAN.md](docs/PLAN.md) for executable tasks and [docs/MASTER_ROADMAP.md](docs/MASTER_ROADMAP.md) for scope and sequencing.
4. Source code, tests, generated schemas and exact-head GitHub Actions are evidence. Old handoffs are historical, not current state.
5. After a disconnect, resume only from the latest committed branch/PR checkpoint. Never claim background work continued.

## Workflow
## پروتکل اجباری تشخیص ریشه‌ای خطا و اصلاح Build

این ترتیب برای هر خطای کدنویسی، تست، Gradle، CI، ادغام یا انتشار الزامی است:

1. **ثبت شواهد دقیق:** نام Workflow، Run ID، SHA دقیق، Job، Step، فرمان و نخستین خطای واقعی را ثبت کن. خلاصه قرمز/سبز یا آخرین خط Log کافی نیست.
2. **یافتن نخستین علت:** زنجیره خطا را از اولین خطای علّی دنبال کن؛ خطاهای بعدیِ وابسته را از علت اصلی جدا کن. یک شکست KSP/Room می‌تواند چند Job را قرمز کند، بدون آن‌که چند نقص مستقل وجود داشته باشد.
3. **طبقه‌بندی:** خطا را به کد/منطق، تست/assertion، داده/Schema، پیکربندی Gradle/Workflow، ناسازگاری نسخه/Toolchain، وابستگی/Repository، محیط/شبکه/Runner، مجوز/Secret، timeout، ناپایداری تست یا baseline بصری نسبت بده. اگر شواهد کافی نیست، علت را نامشخص نگه دار.
4. **بازسازی حداقلی:** کوچک‌ترین فرمان یا تستی را که شکست را بازتولید می‌کند اجرا کن. SHA، محیط، Cache، ورودی و تنظیمات را با آخرین اجرای موفق مقایسه کن.
5. **فرضیه قابل ابطال:** علت ریشه‌ای، شواهد، مسیرهای متأثر و آزمونی که فرضیه را تأیید/رد می‌کند در Plan یا تحلیل CI بنویس.
6. **اصلاح ریشه، نه علامت:** کوچک‌ترین اصلاح پایدار را انجام بده و Regression Test یا Guard اضافه کن. خاموش‌کردن تست/Lint، تضعیف Assertion، suppression یا baseline بی‌دلیل، catch خالی، ارتقای تصادفی نسخه، پاک‌کردن کورکورانه Cache، clean تکراری یا retry بی‌پایان راه‌حل نیست.
7. **اثبات اصلاح:** ابتدا همان تست حداقلی، سپس تست‌های مستقیم متأثر و در نهایت Gateهای اجباری PR را روی آخرین SHA اجرا کن. نتیجه قبلی پس از تغییر کد/پیکربندی برای SHA جدید معتبر نیست.
8. **تفکیک محیط از کد:** شبکه، DNS، Runner، rate limit، Secret و مجوز را نقص کد گزارش نکن. اجرای مجدد فقط پس از رفع/تغییر عامل محیطی موجه است.
9. **بستن حلقه:** تحلیل، اصلاح، تست رگرسیون، Commit و لینک شواهد را ثبت کن. اگر علت یا رفع اثبات نشده، تسک باز یا Blocked بماند.

### قواعد اختصاصی خطاهای پرتکرار
- **Gradle/Kotlin/KSP:** Wrapper، JDK، AGP، Kotlin/KSP، task graph و اولین exception را بررسی کن؛ Toolchain را بدون نیاز و سازگاری‌سنجی ارتقا نده.
- **Room:** Snapshot فقط با Room/KSP تولید شود؛ JSON را دستی اصلاح نکن. خطای parse، schema version، export path و migration را جدا بررسی کن. هر تغییر Schema به snapshot تولیدشده، Migration و تست حفظ داده نیاز دارد.
- **تست واحد/UI:** شکست منطق را از تست شکننده، clock/timezone، coroutine scheduling و baseline بصری جدا کن. Screenshot فقط پس از بازبینی تغییر مورد انتظار regenerate شود؛ verify روی head نهایی الزامی است.
- **Merge/Integration:** base، head و فایل‌های هر PR را مقایسه کن. Tree تلفیقی از آخرین main ساخته شود و فقط تغییرات موردنظر منتقل شوند. حذف‌های Branch قدیمی یا snapshot مستندات قدیمی کورکورانه اعمال نشوند.
- **CI:** Check در حال اجرا، queued، skipped یا متعلق به SHA قدیمی PASS نیست. همه Checkهای لازم باید روی head فعلی سبز باشند و پس از Merge نیز main بررسی شود.

## پروتکل توسعه موازی بدون تداخل

- کار را بر اساس مالکیت فایل/ماژول و وابستگی به واحدهای مستقل تقسیم کن؛ هر شاخه فهرست فایل‌های مجاز و خروجی قابل ادغام داشته باشد.
- شاخه‌های موازی از یک main تأییدشده مشترک ساخته شوند؛ شاخه وابسته بی‌دلیل روی شاخه ناپایدار stack نشود.
- دو شاخه هم‌زمان یک فایل یا قرارداد مشترک را تغییر ندهند. در صورت اجتناب‌ناپذیری، مالک واحد تعیین و تغییرات متداخل سریالی شوند.
- Read، تحلیل و تست سبک مستقل را می‌توان موازی کرد؛ نوشتن وابسته، Commitهای متوالی روی یک Ref، تغییر Ref و ادغام سریالی انجام شوند. Buildهای سنگین موازی اجرا نشوند مگر ظرفیت و ضرورت روشن باشد.
- یک Integrator مسئول ادغام باشد: تغییرات را با Diff فایل‌به‌فایل روی آخرین main اعمال کند؛ از Tree قدیمی، حذف ناخواسته یا جایگزینی کامل فایل‌های مشترک پرهیز کند.
- پیش از Commit تلفیقی، فهرست فایل‌های اضافه/تغییر/حذف با دامنه PRها تطبیق داده شود؛ فایل خارج از محدوده دلیل مستند داشته باشد.
- پس از ادغام، یک head نهایی بساز و تست‌های اجباری را روی همان SHA اجرا کن. با تغییر head، نتایج قبلی منقضی‌اند.
- Merge فقط از PR و پس از سبزشدن همه Checkهای الزامی روی آخرین head؛ سپس SHA و CI شاخه main ثبت شود.

## استاندارد کدنویسی و بازبینی

- قبل از تغییر، قراردادها، callerها، lifecycle، state، مسیر ذخیره‌سازی، permission و اثر روی داده موجود را بررسی کن.
- کوچک‌ترین تغییر منسجم را انجام بده؛ منطق Domain مستقل و قابل تست، UI بدون منطق تجاری پنهان، و خطاها صریح و قابل بازیابی باشند.
- ورودی‌ها و مرزهای اعتماد را validate کن؛ خطا را swallow نکن؛ log نباید داده شخصی، مالی یا Secret افشا کند.
- حالت‌های موفق، خالی، بارگذاری، خطا، قطع مجوز، داده ناقص، تکرار و مرزهای زمانی/عددی مهم را پوشش بده.
- هر Bug اصلاح‌شده باید تست رگرسیون داشته باشد مگر دلیل فنی مستند برای عدم امکان آن وجود داشته باشد.
- تغییرات Room/Backup، زمان‌بندی، اعلان و MT5 علاوه بر تست تابعی باید سازگاری، idempotency، privacy و recovery مربوط را پوشش دهند.
- متن UI فقط از منابع محلی fa/en؛ RTL، اعداد مالی LTR، accessibility و font scale رعایت شوند.

- Use a short-lived topic branch from latest verified `main`; one coherent milestone per PR. Never commit directly to `main`, force-push, or overwrite owner work.
- Plan each task with scope, acceptance criteria, files and validation. Commit completed slices and keep the handoff in `docs/STATUS.md`.
- Inspect the exact failed job, step and log before fixing CI. Queued or skipped checks are not passes.
- Preserve user data. Every Room schema change needs a generated snapshot, migration and migration test. Never hand-edit Room schema JSON.
- Keep documentation aligned with code; avoid new documents unless a code/governance change requires one.
- Do not put commit SHAs or Actions run IDs in long-lived plan text except dated current-status checkpoints.

## Product and security constraints
- Native Android target: Kotlin, Jetpack Compose, Room and DataStore. WebView Activity, JavaScript bridge and web assets have been removed from Android runtime (PR #156). No new WebView/HTML/PWA feature work; remaining web source is frozen Legacy outside the APK and is audited only for safe retirement.
- Offline-first/local-only: no `INTERNET` permission, analytics, tracking, accounts, cloud SDKs or network-dependent market data.
- MT5 is read-only and opt-in. Never store broker credentials or place, modify or close orders. The Native NotificationListener service may be declared in the Manifest, but capture must fail closed unless Android Notification Access and explicit in-app consent are both enabled; re-check both gates before persistence. Physical-device lifecycle QA remains required.
- Never invent account balances, contract sizes, lot sizes or monetary position sizing. Keep sizing disabled until valid account and instrument metadata exist.
- Explain permissions before requesting them; exact-alarm fallback and battery restrictions must be visible.
- Every user-visible string belongs in localized Android resources (fa/en). Keep RTL, LTR financial values and accessibility in scope.
- Bundle SIL OFL fonts locally: Vazirmatn for Persian and Inter for Latin; include licenses and in-app attribution.
- Do not claim device QA, production readiness, Native public release or real screenshots without evidence.

## Root and docs layout
See [docs/STRUCTURE.md](docs/STRUCTURE.md). Keep root limited to platform-required build/runtime files, GitHub configuration, bilingual primary README, standard legal/community entry points and this AGENTS file. Plans, policies, guides, release notes and operational records belong under `docs/`.

## Session handoff
At session end update `docs/STATUS.md` with completed work, exact branch/PR state, checks/failures, unverified items, Needs-User and one precise next action. Update `docs/PLAN.md` and `docs/MASTER_ROADMAP.md` when scope or sequencing changes. Report only committed and verified work.
