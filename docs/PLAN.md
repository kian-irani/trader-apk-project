> **Current execution note — 2026-12-08:** `main` is `bd3ddbc60f9c30bc817dc2599e132d18b87c7abe`. PR #177 merged as `bd3ddbc60f9c30bc817dc2599e132d18b87c7abe` (final Trading spacing-token adoption); PR #173 merged as `a76ecb575e84037fe48fd8780795ed5bb812cb49` (MT5 capture coordinator ordering and lifecycle regression); PR #174 merged as `536525d4480e169f52f2d4b5372d7a5e7fd2eed9` (shared Compose spacing-token adoption); PR #175 merged as `edcd0a9a901c43f7c62f4ed0bc8266c2516e32a7` (Registry-backed module persistence); PR #176 merged as `2a3c132d2d986552a0a4714ef730de8f3f2897a4` (searchable nine-module picker, dependencies, Navigation, Life/Wellness and Reports visibility). Exact-head required checks passed for all five PRs. PR #176 final head `2c5cd99fc1f2a7cbbc7b349975cfc5aed3313c3c` passed Android Debug/Room, JS/workflow lint, both CodeQL languages, Dependency Review, documentation links and artwork export. PR #177 final head `b6972360dba17d1f9e4c69ac51f8a2171d01441e` passed Android/Room, JS/workflow lint, both CodeQL languages, Dependency Review, docs and artwork. Post-merge main CI `48045750118` and CodeQL `48045750113` passed on `bd3ddbc60f9c30bc817dc2599e132d18b87c7abe`. UX-01.3, UX-02.1 and UX-02.2 are complete; parent UX-01 remains partial for broad theme/visual/accessibility QA and parent UX-02 remains partial until instant DataStore application and permission-attention UX are accepted. NATIVE-10/11 device safety, NATIVE-13 TalkBack/performance, NATIVE-14 device parity and NATIVE-15 physical-device/release gates remain open. No full-product Native release or device QA is claimed.

## Active continuation — Native lifecycle, backup and reporting | P1

- [x] **NATIVE-10.4 — Robolectric permission/consent regression coverage.** PR #139 is integrated; tests cover exact listener component matching, grant/revocation state, Settings navigation and consent persistence/revocation across repository recreation. Physical-device E2E remains separate.
- [ ] **NATIVE-10.5 — Physical-device permission lifecycle QA.** Verify real notification access grant, revoke, app restart, consent revoke and no-capture behavior after either gate is disabled.
  - Device acceptance: grant Android Notification Access, enable in-app auto-journal consent, receive an MT5 notification, revoke each gate independently, force-stop/restart the app and confirm capture remains disabled whenever either gate is off.
  - Evidence: record Android version, MT5 package, permission state before/after, app restart result and whether any new inbox row was created. Do not use real account credentials or expose private notification content in test artifacts.
- [x] **NATIVE-10.6 — Reviewed-history retention UX.** PR #163 merged as `7361a5e9c14f24d54315ea0191bf44c58f111a1e`; the Trading screen is scrollable, the clear action is reachable, confirmation is explicit, and pending events remain intact. Exact-head tests/lint/Debug APK and all PR checks passed; post-merge CI/CodeQL passed on the PR #163 merge SHA, while current main CI/CodeQL after PR #165 remain in progress.
- [x] **NATIVE-11.4a — SAF file import/export and user-facing restore preview.** PR #146 is integrated.
- [x] **NATIVE-11.4b — Durable cross-store restore journal.** PR #150 is merged; it atomically persists the pre-restore Room + DataStore snapshot, rolls both stores back on startup after process death, and gates app UI until recovery succeeds. Exact-head CI passed; physical-device recovery acceptance remains open.
- [x] **NATIVE-11.5a — Automated backup recovery acceptance.** Room migration v1→v4, wrong passphrase, tampered/truncated ciphertext, malformed/unsupported schema, process-death rollback and large dataset round-trip (1,500 trades + 300 reminders) are covered by tests; PR #154 exact-head CI passed.
- [ ] **NATIVE-11.5b — Physical-device backup recovery acceptance.** Verify SAF import/export, passphrase handling, interrupted restore/restart, reminder rescheduling and recovery UI on a physical Android device.
- [x] **NATIVE-12.1 — Native trading reports UI.** PR #141 is integrated; exact-head Android CI, Compose tests, lint, Debug APK and CodeQL passed.
- [x] **NATIVE-12.2 — Native life, wellness and finance reports.** PR #144 is integrated; reports use existing Room records, keep currencies separate and do not infer missing sleep/activity values.
- [x] **NATIVE-12.3 — Trade account and P/L currency normalization (PR #165 merged).** Add a non-sensitive local account alias and explicit ISO-4217 P/L currency to trade records; keep historical unknown values null; never infer account or currency from symbol or notification wording. Add Room migration + generated schema, full backup/restore round-trip coverage, manual trade editor/import mapping, and report grouping by account/currency. Never convert currencies without a sourced rate; mixed or unknown currencies must not be summed into a misleading total.
  - Delivered: additive Room v4→v5 migration + generated schema v5; null legacy account/currency values preserved; backup codec/import/editor/report grouping updated; unknown monetary values are isolated and unverified currency totals display as `—`, not a fabricated zero. Exact-head Android CI/CodeQL and all PR checks passed; post-merge main CI/CodeQL must also pass.
# برنامه اجرایی و وضعیت تسک‌ها

> **یادداشت تاریخی:** checkpointهای قدیمی PR #115/#116 در ادامه سند برای ردگیری سابقه حفظ شده‌اند؛ وضعیت زنده و اولویت اجرا فقط از [STATUS.md](STATUS.md)، آخرین main و PR/Actions با SHA دقیق خوانده شود.

## تصمیم قطعی محصول — 2026-12-06

**هدف پروژه ساخت یک نرم‌افزار جامع Native Android است؛ نه وب‌اپ و نه Hybrid/WebView.** تمام قابلیت‌های اصلی باید با رابط و معماری بومی Android پیاده‌سازی شوند. WebView، HTML/JavaScript و PWA از مسیر اصلی توسعه خارج‌اند و قابلیت جدیدی روی آن‌ها ساخته نمی‌شود.

**وضعیت کاربران و داده:** در حال حاضر کاربر فعال یا داده عملیاتی وجود ندارد. بنابراین پروژه می‌تواند با رویکرد Greenfield به معماری Native منتقل شود؛ حفظ سازگاری با LocalStorage/SharedPreferences و مهاجرت داده‌های آزمایشی WebView شرط پذیرش نیست. منطق تجاری قبلی فقط پس از ممیزی و تست می‌تواند بازاستفاده شود؛ UI وب مبنای انتقال نیست. دیتابیس Native از ابتدا طراحی می‌شود، اما schema versioning و Backup/Restore معتبر از اولین نسخه الزامی است.

**پشته مصوب:** Kotlin-first، Jetpack Compose، Navigation بومی، Room، DataStore و لایه‌های Presentation/Domain/Data؛ نسخه‌های Toolchain و مرزهای معماری در ADR-0001 (NATIVE-01) ثبت و تأیید شده‌اند.

**اصول:** Local-first/Offline-first؛ فارسی/RTL درجه‌یک؛ مجوزها با توضیح و در زمان نیاز؛ بدون Backend/Cloud Sync/حساب آنلاین در MVP؛ اتصال MT5 فقط‌خواندنی و بدون ارسال یا تغییر سفارش.

**PRهای Hybrid:** ممیزی NATIVE-01 تکمیل شده است. PR #42 و #23 همچنان مقصد معماری نیستند و ادغام مستقیم نمی‌شوند؛ فقط اجزای مستقل مطابق جدول Reuse/Rewrite/Defer در ADR-0001 به‌صورت انتخابی منتقل خواهند شد.

## پروتکل اجرای مقاوم و بازیابی نشست‌های طولانی (RTEP)

این پروتکل برای جلوگیری از وابستگی پیشرفت پروژه به بازماندن صفحه چت اجباری است؛ **محدوده کار، تست، کیفیت یا ادامه اجرا هرگز برای سبک‌کردن چت کاهش داده نمی‌شود.**

- [x] **RTEP-01 — ثبت و استقرار پروتکل مقاوم:** ثبت قوانین در `AGENTS.md`، Skill، همین Plan و مستندات فنی؛ تقسیم کار بزرگ به واحدهای قابل‌تحویل؛ Checkpoint و Commit در مرزهای پایدار؛ بازیابی از آخرین وضعیت Commit‌شده؛ گزارش کوتاه؛ عدم ادعای اجرای پس‌زمینه؛ ادامه پس از Checkpoint تا تکمیل یا مانع واقعی.
  - معیار پذیرش: هیچ پیشرفت تکمیل‌شده‌ای فقط در متن چت باقی نماند؛ handoff دقیق و قابل بازیابی باشد؛ گزارش‌ها کوتاه و فاقد dump بزرگ باشند؛ اجرای کار به‌دلیل محدودیت چت متوقف نشود.
  - فایل‌ها: `AGENTS.md`, `.github/skills/github-project-phase-delivery/SKILL.md`, `docs/PLAN.md`, `docs/MASTER_ROADMAP.md`, `docs/PROJECT_STATUS.md`, `docs/FEATURES.md`, `docs/ARCHITECTURE.md`, `docs/BUILD_AND_TEST.md`, `CHANGELOG.md`.
  - اعتبارسنجی: بازخوانی فایل‌های تغییرکرده از Branch؛ بررسی لینک‌ها/Markdown و اجرای CIهای PR؛ هیچ تست برنامه‌ای را صرفاً به‌دلیل این تغییر مستنداتی ادعای اجراشده نکن.


این فایل برد اجرایی زنده پروژه است. تعریف کامل دامنه و همه فازها در [مسترپلن جامع](MASTER_ROADMAP.md) نگهداری می‌شود. وضعیت هر تسک فقط پس از انجام واقعی تغییر می‌کند.

## پروتکل اجباری شروع نشست — ابتدا AGENTS و Skill

**این دو فایل در ابتدای هر نشست و پیش از هر عملیات GitHub باید کامل خوانده شوند؛ مراجعه به خلاصه چت قبلی جایگزین آن‌ها نیست.**

1. `AGENTS.md` — قوانین سطح مخزن، ترتیب منابع حقیقت، شاخه/Commit، امنیت، تست، CI و کیفیت UI.
2. `.github/skills/github-project-phase-delivery/SKILL.md` — گردش‌کار اجرایی ایجنت: بازیابی نشست، Plan-first، گزارش پس از هر ۳ تسک، معیار Done، PR/CI، انتشار Preview و تحویل.
3. سپس همین `docs/PLAN.md` از ابتدا تا انتهای بخش handoff، و بعد `docs/MASTER_ROADMAP.md`، `docs/PROJECT_STATUS.md`، `docs/FEATURES.md`، `docs/ARCHITECTURE.md` و `docs/BUILD_AND_TEST.md` خوانده و با کد و Actions تطبیق داده شوند.

**قانون یادآوری:** در هر نشست، ایجنت باید قبل از کدنویسی در گزارش آغازین تأیید کند که AGENTS و Skill را در همین نشست خوانده است. اگر هر کدام تغییر کرد، نسخه جاری همان شاخه دوباره خوانده شود. در صورت تعارض، قوانین AGENTS و Skill همراه شواهد زنده مخزن ملاک‌اند؛ Plan فقط وضعیت و ترتیب تسک‌ها را تعیین می‌کند.

## قوانین اجباری اجرا برای تمام ایجنت‌ها و نشست‌ها

این بخش قرارداد اجرایی مخزن است. هیچ ایجنت انسانی یا هوش مصنوعی حق ندارد برای سرعت، ترتیب یا قواعد زیر را دور بزند. در تعارض بین پیام‌های قدیمی، این قوانین و وضعیت واقعی کد/تست‌ها، ابتدا این قوانین و سپس شواهد مخزن ملاک‌اند.

### 1) شروع هر نشست و بازیابی وضعیت
- [x] پیش از هر تغییر، همین فایل، `docs/MASTER_ROADMAP.md`، `docs/PROJECT_STATUS.md`، `docs/FEATURES.md`، `docs/ARCHITECTURE.md` و `docs/BUILD_AND_TEST.md` خوانده شوند.
- [x] شاخه فعال، آخرین Commit، وضعیت PR و آخرین اجرای GitHub Actions بررسی شود؛ به خلاصه نشست قبلی اکتفا نشود.
- [x] فایل‌ها و تست‌های واقعی مرتبط با تسک خوانده شوند؛ از حدس‌زدن نام فایل، ساختار یا قابلیت خودداری شود.
- [x] اولین اقدام اجرایی، انتخاب اولین تسک باز و قابل انجام از همین Plan باشد؛ کار خارج از Plan فقط پس از ثبت تسک در Plan مجاز است.

### 2) شاخه و Commit
- [x] هر موضوع کاری در شاخه مستقل با نام روشن انجام شود؛ تغییر مستقیم روی `main` ممنوع است.
- [x] هر تغییر کد، تست، CI یا مستندات باید Commit شود؛ هیچ تغییر ناتمام یا بدون Commit رها نشود.
- [x] Commitها کوچک، اتمیک و با پیام معنادار و پیشوند استاندارد `feat:`، `fix:`، `test:`، `ci:`، `docs:` یا `refactor:` باشند.
- [x] ابتدا تست‌های مرتبط اجرا شوند؛ سپس تغییر و تست مجدد انجام شود؛ نتیجه تست و شناسه اجرای CI در Plan ثبت شود.
- [x] تغییرات فقط از مسیر Pull Request وارد `main` شوند؛ ادغام تنها پس از موفقیت بررسی‌های الزامی انجام شود.

### 3) چرخه اجباری هر تسک
- [x] قبل از کدنویسی: تسک، وابستگی، فایل‌های درگیر، معیار پذیرش و تست موردنیاز در Plan مشخص شوند.
- [x] حین اجرا: فقط محدوده همان تسک تغییر کند؛ رفتار موجود و داده کاربر حفظ شود.
- [x] پس از کدنویسی: تست واحد، تست رگرسیون، بررسی نحوی/استاتیک و Build متناسب با تغییر اجرا شوند.
- [x] پس از موفقیت واقعی: همان لحظه چک‌باکس تسک در Plan تیک بخورد و نتیجه/Commit ثبت شود.
- [x] اگر تست شکست خورد: تسک باز بماند؛ لاگ کامل خوانده شود؛ علت ریشه‌ای اصلاح و تست تکرار شود.
- [x] اگر کار نیمه‌تمام ماند: فایل/تابع، آخرین اقدام، علت توقف، وضعیت تست و اقدام دقیق بعدی در بخش «وضعیت نشست و تحویل به ایجنت بعدی» ثبت شود.

### 4) پایان فاز و مستندات
- [x] هر فاز معیار پذیرش مستقل داشته باشد؛ تا همه معیارهای لازم و تست‌هایش پاس نشده‌اند، فاز تکمیل اعلام نشود.
- [x] پس از پایان هر فاز، `PLAN.md`، `PROJECT_STATUS.md`، `FEATURES.md`، `ARCHITECTURE.md` و در صورت ارتباط `README.md`، `ROADMAP.md` و `BUILD_AND_TEST.md` به‌روزرسانی شوند.
- [x] مستندات باید وضعیت واقعی کد را نشان دهند؛ متن قدیمی، شمار تست نادرست و لینک CI نامرتبط اصلاح شوند.
- [x] تمام فازها و زیرتسک‌های Master Roadmap باید در همین Plan نیز چک‌لیست اجرایی داشته باشند؛ هیچ فاز بدون تسک اجرایی رها نشود.

### 5) دروازه‌های کیفیت و CI
- [x] JavaScript CI و Android Debug APK باید روی Pull Request اجرا شوند؛ Debug Build نباید به Secret امضا وابسته باشد.
- [x] Release امضاشده فقط با اجرای کنترل‌شده و Secretهای امن مجاز است؛ نبود Secret نباید Push عادی یا Debug Build را قرمز کند.
- [x] برای هر شکست Actions، Job و Step ناموفق و لاگ واقعی بررسی شود؛ صرفاً از روی نشان قرمز یا عنوان Workflow نتیجه‌گیری نشود.
- [x] پیش از ادغام، تمام Workflowهای مربوط به PR باید موفق باشند؛ نتیجه اجرا نشده، موفق محسوب نمی‌شود.
- [x] هیچ Keystore، رمز، Token یا Secret در کد، Log، Issue، Commit یا Artifact عمومی قرار نگیرد.

### 6) اصول غیرقابل نقض محصول
- [x] درخواست اسکرین‌شات یا تأیید مرحله‌ای برای کارهایی که از مخزن قابل انجام و بررسی‌اند ممنوع است.
- [x] عدم اجرای خودکار سفارش، بستن/ویرایش پوزیشن یا تغییر حساب MT5 حفظ شود.
- [x] داده شخصی و معاملاتی کاربر حفظ شود؛ تغییر Schema نیازمند Migration و تست Backup/Restore است.
- [x] اعلان یا یادآوری به‌تنهایی به‌معنای انجام فعالیت نیست؛ تکمیل فقط با ثبت معتبر کاربر انجام شود.
- [x] قابلیت ناقص، تست‌نشده یا صرفاً مدل داده به‌عنوان قابلیت تحویل‌شده معرفی نشود.

### 7) تحویل پایان هر نشست
- [x] آخرین Branch و Commit، PR و وضعیت آن ثبت شوند.
- [x] فایل‌های تغییرکرده و Commit هر تغییر فهرست شوند.
- [x] تست‌های اجراشده با PASS/FAIL/SKIPPED و لینک/شناسه Actions ثبت شوند.
- [x] اولین تسک بعدی با مسیر فایل و اقدام دقیق، بدون نیاز به پرسش از کاربر نوشته شود.
- [x] این بخش باید در انتهای هر نشست به‌روز شود تا ایجنت بعدی دقیقاً از همان نقطه ادامه دهد.

### 8) نسخه‌بندی و انتشار پس از فاز
- [x] پس از تکمیل واقعی هر فاز، یک نسخه قابل نصب آزمایشی از Commit تأییدشده `main` منتشر شود؛ تا پیش از تکمیل معیارها، فاز Done اعلام نشود.
- [x] نسخه آزمایشی با GitHub Prerelease و APK نوع Debug بدون امضا منتشر شود و صریحاً Preview/Test برچسب بخورد؛ نسخه تولیدی امضاشده مسیر جداگانه دارد.
- [x] قالب نام‌گذاری: `versionName=0.<phase>.0-preview.<sequence>` و Tag برابر `v0.<phase>.0-preview.<sequence>`؛ برای هر بازنشر همان فاز، sequence افزایش یابد.
- [x] هر انتشار باید تست کامل، Build، SHA-256، Commit مبنا، Run ID، Artifact/Release URL و یادداشت تغییرات داشته باشد.
- [x] نسخه یا Tag منتشرشده هرگز بازنویسی نشود؛ شکست انتشار یعنی فاز باز می‌ماند و علت/اقدام بعدی ثبت می‌شود.
- [x] راهنمای قابل استفاده مجدد در `.github/skills/github-project-phase-delivery/SKILL.md` نگهداری شود؛ ایجنت‌ها باید آن را پیش از اجرای کار GitHub بخوانند.

### 9) گزارش پس از هر تسک و بازبینی مستمر
- [x] **پس از هر تسک واقعاً تکمیل‌شده، بلافاصله گزارش فارسی مستقل** ارائه شود؛ شامل نتیجه، Commit SHA، تست/CI، PR و محدودیت باقی‌مانده. گزارش سه‌تسکی جای گزارش تک‌تسک را نمی‌گیرد.
- [x] پس از هر **۳ تسک تکمیل‌شده یا پایان هر فاز، هرکدام زودتر رخ دهد**، پیش از شروع تسک بعدی، همگام‌سازی کامل مستندات پروژه انجام شود.
- [x] همگام‌سازی کامل باید دست‌کم این اسناد را بررسی کند: `docs/PLAN.md`، `docs/MASTER_ROADMAP.md`، `docs/PROJECT_STATUS.md`، `docs/FEATURES.md`، `docs/ARCHITECTURE.md`، `docs/BUILD_AND_TEST.md`، README اصلی و ترجمه‌ها، `CHANGELOG.md`، Release Notes و اسناد Data Model/User Guide/Privacy و Workflowهای مرتبط. هر سند متأثر باید اصلاح شود؛ سند بدون تغییر نیز با دلیل در handoff فهرست شود.
- [x] در این بازبینی، تیک‌ها، قابلیت واقعی، تست‌شمار، SHA، PR، run/job/artifact، نسخه، checksum و لینک‌ها فقط با شواهد زنده سورس و GitHub Actions تطبیق داده شوند؛ ادعای قدیمی/نامعتبر اصلاح شود.
- [x] پس از همگام‌سازی، Commit مستندات ثبت و گزارش شامل فهرست اسناد بررسی/تغییریافته و SHA ارائه شود.
- [x] پس از تکمیل هر فاز، گزارش مستقل شامل دامنه انجام‌شده، Commit/PR، نتایج CI روی head نهایی و main، نسخه Preview، checksum و بدهی‌های باقی‌مانده ارائه شود.
- [x] ابتدای هر ادامه، تسک‌های باز Plan و Master Roadmap با سورس، تست، PR و Actions تطبیق داده شوند؛ تسک‌های منسوخ اصلاح و موارد جاافتاده اضافه شوند.
- [x] هر مشکل جدید باید در سند فنی ثبت و به تسک قابل‌اجرا با معیار پذیرش، فایل‌های درگیر و تست مشخص تبدیل شود.
- [x] گزارش پس‌زمینه/زمان‌بندی‌شده ادعا نمی‌شود؛ گزارش‌ها در مرز هر تسک، هر سه تسک و پایان فاز در جریان کار ارائه می‌شوند و ادامه بدون انتظار برای پاسخ کاربر انجام می‌شود، مگر مانع واقعی یا تصمیم برگشت‌ناپذیر وجود داشته باشد.

### 10) چک‌لیست اجباری قبل از Commit و ادغام
- [ ] Plan به‌روز و معیار پذیرش روشن است.
- [ ] تست مرتبط و تست رگرسیون اجرا شده‌اند.
- [ ] Debug APK در صورت اثرگذاری بر Android ساخته شده است.
- [ ] تمام مستندات مرتبط به‌روز شده‌اند.
- [ ] هیچ Secret یا داده حساس وارد مخزن نشده است.
- [ ] PR و CI بررسی شده‌اند؛ ادغام فقط با CI سبز انجام می‌شود.

## وضعیت کلان فازها

| فاز | عنوان | وضعیت |
|---|---|---|
| 00 | ممیزی و شناخت پروژه | ممیزی اولیه انجام شده؛ چند مورد تست/مستندسازی باقی است |
| 01 | تعریف محصول و برنامه‌ریزی | مستندات پایه و مسترپلن تکمیل؛ Backlog ریزتر باقی است |
| 02 | Design System و UI/UX | نمونه فعلی عمدتاً WebView است؛ باید در Native بازپیاده‌سازی شود |
| 03 | داشبورد زندگی و ترید | نمونه فعلی تحویل Native محسوب نمی‌شود؛ بازپیاده‌سازی در NATIVE-05 |
| 04–12 | برنامه‌ریزی زندگی، خواب، عادت، سلامت، مطالعه، امور شخصی و موتور هوشمند | PHASE 04، 05 و 06 تکمیل؛ PHASE 07.1 تا 07.4 پیاده‌سازی و Preview شده؛ یادآور و QA دستگاه باز است |
| 13–17 | برنامه معاملاتی، ریسک، چک‌لیست، MT5 و ژورنال رفتاری | بخشی موجود؛ تکمیل و تست مرحله‌ای |
| 18–25 | گزارش، AI، Android، داده، امنیت، وب، QA و بهینه‌سازی | برنامه‌ریزی‌شده / نیازمند ممیزی مرحله‌ای |
| 26 | CI/CD | تکمیل‌شده؛ PRهای #18 تا #21 ادغام، CI/CodeQL/actionlint سبز، دو نسخه Preview منتشر شد؛ Dependency Review به‌دلیل غیرفعال‌بودن Dependency Graph محدودیت مستند دارد |
| 27 | مستندات و انتشار | مستمر؛ انتشار نهایی در انتهای مسیر |
| 28 | هویت محصول و عملیات GitHub | وب Deferred؛ عملیات و مستندات فقط در پشتیبانی مسیر Native |

## PHASE 28 — هویت محصول، تجربه وب و عملیات حرفه‌ای GitHub | P0

این فاز به درخواست مالک محصول به اولویت اجرایی بالاتر از توسعه قابلیت‌های جدید غیرضروری منتقل شده است. هدف، حرفه‌ای‌سازی محصول قابل مشاهده و مدیریت آن است؛ بدون ادعای قابلیت‌هایی که هنوز پیاده‌سازی یا تست نشده‌اند.

### 28.1 — ممیزی و تعیین مرجع محصول
- [ ] تعیین نقش قطعی `trader-apk-project` به‌عنوان مخزن مرجع Android و اسناد محصول.
- [ ] تعیین نقش `Trader-j-p-w-L` به‌عنوان PWA مستقل تا زمان تصمیم فنی مستند درباره ادغام/اشتراک کد.
- [ ] تطبیق Plan دو مخزن و ثبت اختلاف وضعیت‌ها، قابلیت‌ها و تست‌ها.
- [ ] تعیین قرارداد مشترک نسخه، نام محصول، زبان‌ها، طراحی و لینک‌های رسمی.
**معیار پذیرش:** هیچ قابلیت PWA و Android به‌اشتباه معادل یا همگام معرفی نشود؛ وضعیت هر پلتفرم قابل تشخیص باشد.

### 28.2 — هویت بصری و دارایی‌های برند | P0
- [ ] تعریف Brand Kit مشترک با تم تیره حرفه‌ای، سبز/Teal کنترل‌شده، تایپوگرافی فارسی/لاتین و قواعد RTL/LTR.
- [ ] طراحی/تکمیل نشان محصول، بنر ریپو، تصاویر معرفی و کارت‌های قابلیت.
- [ ] ساخت مجموعه Badgeهای معتبر برای Build، Tests، Android، Web، Release و زبان‌ها.
- [ ] بازبینی خوانایی، کنتراست، نمایش موبایل و حالت روشن/تاریک.
**معیار پذیرش:** دارایی‌ها در README، وب‌سایت و صفحه ریپو یک هویت ثابت داشته باشند؛ هیچ Badge یا وضعیت ساختگی نباشد.

### 28.3 — صفحه معرفی ریپو و مستندات دوزبانه | P0
- [ ] بازطراحی README انگلیسی به‌عنوان صفحه اصلی معرفی محصول با انتخاب زبان واضح.
- [ ] ایجاد/تکمیل README فارسی هم‌ارز با محتوای انگلیسی.
- [ ] افزودن Hero، خلاصه محصول، تصاویر واقعی، امکانات موجود در برابر برنامه آینده، معماری، دانلود، مستندات، وضعیت CI و راه مشارکت.
- [ ] افزودن لینک‌های عمومی تأییدشده: کانال تلگرام، پشتیبانی و حمایت اختیاری؛ بدون درج اطلاعات محرمانه یا ادعاهای تبلیغاتی نامعتبر.
- [ ] افزودن راهنمای نصب و لینک Release با برچسب دقیق Preview/Production.
**معیار پذیرش:** لینک‌ها معتبر، محتوا دوزبانه و هم‌ارز، ادعاها منطبق با کد و وضعیت انتشار، و README روی موبایل قابل پیمایش باشد.

### 28.4 — وب‌سایت/PWA حرفه‌ای | Deferred / P3 — خارج از مسیر محصول
- [ ] ممیزی کامل صفحات، جریان‌ها، ذخیره‌سازی، Service Worker، Manifest، دسترس‌پذیری و رفتار آفلاین نسخه وب.
- [ ] بازطراحی صفحه وب با هویت مشترک محصول و UX موبایل‌محور؛ صفحه معرفی، امکانات، راهنما و دانلود باید روشن باشند.
- [ ] حفظ قابلیت‌های فعلی وب و داده‌های ذخیره‌شده؛ هر تغییر ساختار داده باید migration و تست داشته باشد.
- [ ] بررسی سازگاری فارسی/انگلیسی و RTL/LTR.
- [ ] تعیین و پیاده‌سازی مسیر انتشار پایدار GitHub Pages برای وب، همراه با CI و بررسی لینک‌ها.
- [ ] مستندسازی تفاوت داده محلی Android و Web؛ همگام‌سازی فقط پس از طراحی امنیتی و پیاده‌سازی واقعی اعلام شود.
**معیار پذیرش:** Build/validation وب موفق، PWA قابل نصب و آفلاین طبق محدوده فعلی، صفحات اصلی responsive، و انتشار Pages قابل دسترسی باشد.

### 28.5 — معرفی و ارتباطات محصول
- [ ] افزودن لینک کانال عمومی `@kian_irani_cdn_f` و پشتیبانی `@Kian_irani_t` در بخش مناسب.
- [ ] افزودن لینک دونیت اختیاری به سند مستقل و بدون قرار دادن آدرس کیف پول در متن رابط ترید.
- [ ] افزودن راه‌های ارتباطی دیگر فقط در صورت ارتباط مستقیم با محصول تریدر.
- [ ] افزودن شفافیت درباره رایگان/پولی بودن، حریم خصوصی، داده‌های محلی و وضعیت پروژه.
**معیار پذیرش:** لینک‌های ارتباطی به‌درستی کار کنند؛ CTAها مزاحم تجربه ترید نباشند و حمایت کاملاً اختیاری معرفی شود.

### 28.6 — مدیریت حرفه‌ای GitHub | P1
- [ ] تکمیل Description، Homepage، Topics و تنظیمات عمومی مخزن اصلی و مخزن وب.
- [ ] استانداردسازی Labels برای نوع کار، اولویت، حوزه، وضعیت و نوع انتشار.
- [ ] ایجاد Issue Forms/Templates برای Bug، Feature، UX، Docs و Release.
- [ ] تبدیل Backlog اولویت‌دار به Issues با معیار پذیرش و ارتباط با Milestoneها.
- [ ] ایجاد/تکمیل GitHub Projects v2 مرکزی برای محصول و اتصال مخازن مرتبط، در صورت فراهم بودن دسترسی نوشتن به Projects API.
- [ ] استفاده از Discussions برای بازخورد و تصمیم‌های محصولی، در صورت نیاز و فعال بودن.
- [ ] تکمیل CODEOWNERS، SECURITY، CONTRIBUTING و Pull Request Template متناسب با تیم تک‌نفره/مشارکت‌کنندگان.
**معیار پذیرش:** کارها از Issue تا PR و Release قابل ردیابی باشند؛ هیچ مخزن نامرتبط صرفاً برای تزئین به برد متصل نشود.

### 28.7 — CI/CD وب و بسته انتشار | Deferred / P3
- [ ] جداسازی CI وب از Android و اجرای lint/validation/test متناسب با ساختار واقعی.
- [ ] انتشار خودکار وب پس از Merge به شاخه اصلی و بررسی سلامت deployment.
- [ ] هماهنگ‌سازی نسخه، changelog، Release notes و لینک دانلود در دو پلتفرم.
- [ ] اعتبارسنجی Artifact، checksum و منشأ Commit برای هر انتشار.
- [ ] حفظ مسیر امن امضای Production با GitHub Secrets؛ هیچ Secret در کد/Log/README قرار نگیرد.
**معیار پذیرش:** هر Release به Commit، CI run، Artifact و checksum مشخص متصل باشد.

### 28.8 — QA بصری و تحویل
- [ ] اجرای تست لینک‌ها، HTML/CSS، PWA، تصاویر و دوزبانگی.
- [ ] بررسی صفحات در viewport موبایل و دسکتاپ از طریق تست‌های قابل اجرا در CI.
- [ ] بررسی نهایی README، وب‌سایت، GitHub metadata، Release و مستندات.
- [ ] ثبت بدهی‌ها و کارهای خارج از محدوده در Plan با اولویت مشخص.
**معیار پذیرش:** هیچ خطای بحرانی در مسیر معرفی، راهنمایی، نصب و دانلود باقی نماند؛ موارد تست‌نشده صریحاً مستند شوند.

### محدودیت ابزار GitHub
- در نشست فعلی ابزار متصل GitHub امکان خواندن مخازن، مدیریت فایل/شاخه/PR/Issue و بررسی Actions را دارد؛ اما عملیات نوشتن GitHub Projects v2 و برخی تنظیمات Repository metadata در رابط ابزار موجود نیست. این بخش تا فراهم شدن مسیر API/مجوز مناسب باز می‌ماند و با تغییرات دستی ادعای انجام‌شدن نمی‌شود.

---

## PHASE 00 — ممیزی و شناخت پروژه | P0

### تسک‌ها
- [x] شناسایی ساختار Repository و شاخه‌های موجود.
- [x] بررسی index.html و قابلیت‌ها و تب‌های اصلی رابط فعلی.
- [x] بررسی mt.js و مسیر پردازش اعلان MT5.
- [x] بررسی تست‌های پارسر در tests/mt.js.
- [x] بررسی کلاس‌های Java: MainActivity، MtListener، Alarms و Notes.
- [x] بررسی معماری WebView و JavaScript Bridge.
- [x] بررسی Manifest، Gradle و ساختار Android.
- [x] بررسی Workflowهای GitHub Actions و تفکیک خطای Debug/Release.
- [x] ثبت بدهی‌های فنی و ریسک‌های اصلی در مستندات.
- [ ] اجرای مجدد تست‌ها و Build روی هر تغییر مؤثر و ثبت خروجی واقعی.
- [ ] تکمیل نقشه دقیق جریان داده و فهرست قابلیت‌ها با وضعیت هر قابلیت.

### خروجی‌ها
- [x] ARCHITECTURE.md
- [x] FEATURES.md
- [x] PROJECT_STATUS.md
- [x] ثبت معماری فعلی و ریسک‌ها
- [ ] BUILD_AND_TEST.md به‌عنوان گزارش تفصیلی ساخت/تست

**معیار پایان:** هیچ قابلیت فعلی بدون بررسی حذف یا بازنویسی نشود؛ مسیرهای حیاتی و ریسک‌های تست‌نشده مشخص باشند.

## PHASE 01 — تعریف محصول و برنامه‌ریزی | P0

### تسک‌ها
- [x] تثبیت چشم‌انداز Life & Trading Assistant.
- [x] تعریف چرخه Plan → Remind → Act → Record → Evaluate → Adjust.
- [x] تعیین اولویت مدیریت زندگی روزانه.
- [x] تعیین اصول داده واقعی، کنترل کاربر، Offline-first و حریم خصوصی.
- [x] تفکیک امکانات فعلی از قابلیت‌های آینده.
- [x] تعریف معماری فعلی و معماری هدف.
- [x] تعریف مسیر نسخه‌ها و معیارهای کیفیت.
- [x] انتقال Master Roadmap کامل به سند مستقل.
- [ ] تبدیل تمام فازها به Issueهای ریز و قابل اجرا و اتصال به Milestoneهای GitHub.
- [ ] بازبینی هم‌راستایی همه اسناد و حذف تعارض‌ها.

### خروجی‌ها
- [x] README.md
- [x] PRODUCT_SCOPE.md
- [x] PLAN.md
- [x] ROADMAP.md
- [x] ARCHITECTURE.md
- [x] DESIGN_SYSTEM.md
- [x] FEATURES.md
- [x] PROJECT_STATUS.md
- [x] MASTER_ROADMAP.md

**معیار پایان:** هر قابلیت جایگاه، وضعیت و معیار پذیرش روشن داشته باشد؛ قابلیت برنامه‌ریزی‌شده به‌عنوان قابلیت موجود معرفی نشود.

## PHASE 02 — Design System و رابط کاربری | P1 — تکمیل شد
- [x] ممیزی DOM، CSS، توکن‌ها، کامپوننت‌ها و ناوبری فعلی.
- [x] بررسی تصاویر موجود today.png، journal.png و mt5.png در docs/ به‌عنوان خط پایه بصری.
- [x] تثبیت سبک Professional, Minimal, Dark Trading & Productivity.
- [x] تعریف Navy/Charcoal و Teal/Emerald با کنتراست معتبر.
- [x] حفظ Vazirmatn و اعمال مقیاس پایه تایپوگرافی، فاصله، شعاع، سایه و مرز در CSS.
- [x] تعریف پایه اجزای مشترک و حالت‌های focus، disabled، hover، loading، empty، error، success و reduced-motion در CSS.
- [x] پیاده‌سازی ناوبری پنج‌بخشی خانه، برنامه، چک‌لیست، ترید و گزارش؛ زیرصفحه‌های ژورنال/قوانین/پوزیشن و گزارش/تحلیل در نوار دوم.
- [x] پیاده‌سازی سربرگ محصول، پوسته بصری داشبورد، کارت زنده «اقدام بعدی»، تاریخ شمسی تهران، نمایش بازه فعالیت و نوار پیشرفت چک‌لیست روز با حفظ منطق فعلی برنامه.
- [x] تکمیل سلسله‌مراتب داشبورد و بازآرایی ناوبری به پنج مقصد بدون حذف هشت مسیر فعلی.
- [x] بررسی سورس برای RTL، اندازه لمس ۴۴ پیکسل، واکنش‌گرایی و ناحیه امن.
- [x] تعیین شد اعتبارسنجی رندر دستگاه/شبیه‌ساز در PHASE 24 انجام شود؛ نبود دستگاه مانع ادامه توسعه نیست.
- [x] اجرای تست پارسر MT5 و بررسی نحوی اسکریپت داخلی؛ منطق MT5 بدون تغییر مانده است.
- [x] ساخت Android Debug APK در GitHub Actions موفق شد (run 47564617808).
- [ ] تست رفتاری کامل WebView روی دستگاه واقعی در PHASE 24.

**معیار پایان:** ظاهر یکپارچه و حرفه‌ای باشد، مسیرهای موجود کار کنند و UI موبایل/Web قابل استفاده بماند.

## PHASE 03 — داشبورد مرکزی | پایه تحویل شد
- [x] نمایش تاریخ و ساعت تهران.
- [x] نمایش خلاصه واقعی امروز: خواب برنامه‌ریزی‌شده، تعداد فعالیت‌های برنامه و وضعیت سشن.
- [x] نمایش اولویت و فعالیت بعدی بر اساس برنامه زمان‌بندی‌شده.
- [x] نمایش پیشرفت واقعی چک‌لیست روز.- [x] نمایش وضعیت معاملاتی و هشدارهای ریسک از guard موجود، بدون ساخت داده جدید.
- [x] تعریف حالت بدون برنامه و خواب تنظیم‌نشده.
- [x] استخراج توابع خالص خلاصه داشبورد و انتخاب فعالیت بعدی به dashboard.js.
- [x] افزودن ۱۰ تست واحد برای خلاصه، سشن، برنامه خالی و فعالیت‌های شبانه.
- [ ] اتصال داده عادت‌ها، ورزش، مطالعه، آب، تغذیه، رویداد و هزینه پس از تکمیل ماژول‌های وابسته در فازهای 06 تا 11.
- [ ] تکمیل رندر و تعامل زنده روی دستگاه/شبیه‌ساز در PHASE 24.

**معیار پایان:** داشبورد فقط داده معتبر موجود را نشان دهد؛ ماژول‌های آینده بدون داده ساختگی به آن متصل شوند.

## PHASE 04 — زمان‌بندی و برنامه روزانه/هفتگی — تکمیل شد
- [x] مدل داده فعالیت با شناسه پایدار و اعتبارسنجی مستقل در planner.js.
- [x] ایجاد، ویرایش، حذف و فعال/غیرفعال‌کردن فعالیت.
- [x] تعیین روزهای تکرار، ساعت شروع، مدت، اولویت، دسته‌بندی، یادآوری پیش از شروع و توضیحات.
- [x] ادغام فعالیت‌های ساختاریافته با برنامه روزانه و چک‌لیست موجود.
- [x] حفظ سابقه تکمیل فعالیت هنگام ویرایش با شناسه پایدار.
- [x] ثبت وضعیت تکمیل روزانه در چک‌لیست موجود.
- [x] اضافه‌کردن داده فعالیت‌ها به Backup/Restore و اعتبارسنجی داده واردشده.
- [x] زمان‌بندی یادآور پیش از شروع و مدیریت عبور زمان یادآوری از نیمه‌شب.
- [x] تشخیص تداخل زمانی و نمایش هشدار؛ بدون جابه‌جایی خودکار فعالیت‌ها.
- [x] حفظ سازگاری تنظیمات روتین و قالب قدیمی فعالیت‌های متنی.
- [x] حفظ خروجی هفتگی ICS موجود.
- [x] افزودن ۲۶ تست واحد برای اعتبارسنجی، تکرار، دسته‌بندی، وضعیت، جابه‌جایی یک‌روزه، یادآوری یک‌باره، جلوگیری از اعلان تکراری و تداخل.
- [x] وضعیت‌های Planned، Started، Done، Skipped، Cancelled و Rescheduled؛ داده‌های boolean قدیمی به Done/Planned نگاشت می‌شوند.
- [ ] جابه‌جایی یک‌روزه، تعویق و Snooze فعالیت.
- [x] نمای هفتگی درون برنامه با نمایش فعالیت‌های هر روز؛ خروجی ICS قدیمی حفظ شده است.
- [x] Android Debug APK برای این برش در Actions run 47565598489 ساخته شد.
- [x] Android Debug APK شامل یادآور یک‌باره و جلوگیری از اعلان تکراری در Actions run 47566734033 موفق شد.
- [ ] تست ماندگاری، Alarm و تعامل فرم روی دستگاه واقعی/شبیه‌ساز در PHASE 24.

**معیار پایان:** فعالیت‌ها با شناسه پایدار، تکرار، یادآوری، وضعیت و بازیابی مطمئن مدیریت شوند؛ داده قدیمی حفظ شود.

## PHASE 05 — خواب و بیداری — تکمیل شد
- [x] هدف خواب و بیداری از طریق تنظیمات روتین قابل تغییر است؛ پیش‌فرض جدید ۰۰:۰۰ خواب و ۰۷:۳۰ بیداری است و مقدار هدف با ثبت واقعی اشتباه گرفته نمی‌شود.
- [x] یادآوری آماده‌سازی خواب قابل تنظیم: خاموش، ۱۵، ۳۰، ۴۵ یا ۶۰ دقیقه قبل از خواب.
- [x] مدل ثبت خواب با زمان شروع، زمان بیداری، مدت محاسبه‌شده، کیفیت اختیاری و یادداشت.
- [x] ثبت سریع شروع خواب و ثبت بیداری با اقدام صریح کاربر.
- [x] محاسبه مدت خواب با عبور از نیمه‌شب.
- [x] اصلاح دستی تاریخ و ساعت خواب/بیداری برای هفت روز اخیر.
- [x] ثبت کیفیت خواب از ۱ تا ۵ و یادداشت اختیاری.
- [x] نمایش خواب واقعی، تاریخ آخرین ثبت، خلاصه هفتگی و تاریخچه روی داشبورد.
- [x] افزودن sleepLog و sleepSettings به Backup/Restore با اعتبارسنجی.
- [x] حفظ Alarm بیداری و بازیابی برنامه هفتگی پس از Restart؛ Alarm به‌تنهایی بیداری را ثبت نمی‌کند.
- [x] افزودن ۱۵ تست واحد برای مدت شبانه، ثبت شروع/بیداری، اصلاح دستی، کیفیت و میانگین هفتگی.
- [ ] Snooze و اقدام تعاملی روی اعلان به PHASE 20 منتقل شده است.
- [ ] بررسی Exact Alarm، محدودیت باتری و تست تحویل اعلان روی دستگاه به PHASE 24 منتقل شده است.
- [x] Android Debug APK در Actions run 47567509237 موفق شد؛ artifact 15952074717.

**معیار پایان:** خواب واقعی فقط با ثبت کاربر ذخیره شود؛ داده ناقص ناشناخته بماند و گزارش هفتگی فقط از خواب‌های تکمیل‌شده محاسبه شود.

## PHASE 06 — Habit Tracker
- [x] مدل Habit با شناسه پایدار، عنوان، دسته، نوع دودویی/مقداری، هدف، واحد، روزهای فعال، یادآوری و تاریخ ایجاد.
- [x] ساخت، ویرایش، فعال/غیرفعال‌سازی، بایگانی و بازگردانی؛ سوابق قبلی حذف نمی‌شوند.
- [x] ثبت وضعیت روزانه: Planned، Started، Done، Partial، Skipped و Missed.
- [x] عادت دودویی و عادت دارای مقدار/هدف.
- [x] ثبت سریع روزانه و نمایش وضعیت روی کارت هر عادت.
- [x] Streak با عبور از روزهای استراحت بدون شکستن زنجیره.
- [x] درصد تحقق ۷ و ۳۰ روزه، میانگین هفتگی و روند ماهانه.
- [x] روزهای قبل از ایجاد عادت از آمار و Missed حذف می‌شوند.
- [x] نمایش خلاصه عادت‌های امروز روی داشبورد و صفحه مستقل عادت‌ها.
- [x] یادآوری تکرارشونده Android؛ اعلان هرگز عادت را خودکار Done نمی‌کند.
- [x] افزودن habits و habitLog به Backup/Restore با اعتبارسنجی.
- [x] افزودن JavaScript Tests workflow برای اجرای MT5، Planner، Sleep و Habits روی push و pull request.
- [x] افزودن ۲۰ تست واحد برای مدل، تاریخچه، استریک، روز استراحت، روند و یادآوری.
- [x] Android Debug APK برای کامیت `6a758ecc3f352534de9bcdee54996cedbb40cbe9` در Actions run `47568442685` موفق شد؛ Artifact `15952687686`.
- [x] JavaScript CI برای MT5، Planner، Sleep و Habits در Actions run `47568442353` موفق شد.
- [x] تست عدم رگرسیون Planner، Sleep و MT5 در workflow تست JavaScript اجرا شد.
- [ ] QA آلارم و تعاملات روی دستگاه واقعی/شبیه‌ساز در PHASE 24.

**معیار پذیرش:** روز استراحت شکست محسوب نشود؛ Missed فقط برای روز برنامه‌ریزی‌شده گذشته و بدون ثبت ایجاد شود؛ تغییر یا بایگانی عادت سوابق قبلی را حذف نکند.

## PHASE 07 — ورزش و فعالیت بدنی | Native implementation delivered; reminder and device QA open
- [x] مدل تمرین، کاتالوگ، برنامه هفتگی، ثبت جلسه قدرتی/هوازی، تاریخچه و تحلیل پایه.
- [x] PHASE 07.1 — اعتبارسنجی تاریخ واقعی ISO و تست تاریخ‌های مرزی.
- [x] PHASE 07.2 — اتصال مدل به رابط، CRUD تمرین، خلاصه ۷روزه و تست‌های UI.
- [x] PHASE 07.3 — ذخیره‌سازی محلی نسخه‌بندی‌شده، مهاجرت Legacy، validation، journal، rollback و اتصال واقعی UI؛ PR #38 ادغام شد.
- [x] PHASE 07.4 — Backup/Restore نسخه‌بندی‌شده با allowlist ورزش، validation پیش از نوشتن، حفظ داده در backup قدیمی، Import اتمیک، journal، rollback/recovery و تأیید داخلی سازگار با WebView.
- [x] تست Backup/Restore شامل round-trip معنایی، legacy، JSON خراب، key ناشناخته، schema آینده، ارجاع نامعتبر، quota failure، rollback و recovery.
- [x] همگام‌سازی Web/Android و parity validation.
- [x] Workflow انتشار Preview به اجرای همان ۱۰ مجموعه تست CI ارتقا یافت: mt، dashboard، planner، sleep، habits، workouts، workout-ui، workout-store، backup و static-assets.
- [x] PR #39 ادغام شد؛ Merge Commit: `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`.
- [x] PR CI: JS `47593048997`، Android `47593048960`، Web PWA `47593048959`، CodeQL `47593048953` — PASS.
- [x] Main CI: JS `47593215591`، Android `47593215567`، Web PWA `47593215623`، CodeQL `47593215581`، Pages `47593215606` — PASS.
- [x] Preview `v0.7.0-preview.1` منتشر شد؛ run `47593235668`، source `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`، artifact `15963113462`، SHA-256 `5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a`.
- [x] Native Wellness: برنامه تمرین، ویرایش و حذف امن برنامه، شروع/پایان جلسه، ثبت/حذف ست و تاریخچه در Compose/Room v2.
- [x] Native Hydration: ثبت سریع، مجموع روزانه، ویرایش و حذف با تأیید؛ ذخیره محلی و بازه ۳۰ روزه.
- [x] Native Nutrition: ثبت وعده و ویرایش/حذف؛ انرژی و درشت‌مغذی‌ها nullable و بدون تخمین خودکار.
- [x] Native Study/Focus foundation: شروع/پایان جلسه با موضوع/هدف، شمارنده وقفه و تاریخچه محلی.
- [x] Room v1→v2 migration و Wellness Backup codec round-trip/validation tests برای workout، hydration، nutrition و focus.
- [x] PR #71 و PR #73 مسیرهای حذف/ویرایش امن و تست‌های Compose/Room را تکمیل کردند؛ exact-head CI برای PR #73 سبز است.
- [ ] PHASE 07.5 — یادآور اختصاصی تمرین، به‌روزرسانی/لغو آلارم و مجوزها.
- [ ] PHASE 07.7 — QA گوشی واقعی؛ تست تعامل، Restore، ماندگاری داده، Alarm و reboot توسط مالک محصول انجام می‌شود.
- [ ] Health Connect و ساعت هوشمند خارج از محدوده فعلی.

**یادداشت:** اجرای تکراری Preview با run `47593325506` به‌دلیل وجود Tag immutable متوقف شد؛ انتشار اصلی سالم ماند و overwrite نشد.

## PHASE 08 — آب و تغذیه
- [x] Native: ثبت مقدار آب، مجموع روزانه، ویرایش و حذف.
- [x] Native: ثبت وعده و ویرایش/حذف؛ کالری و درشت‌مغذی‌ها اختیاری و nullable.
- [x] ذخیره محلی Room v2 و پوشش Wellness Backup codec.
- [ ] هدف/یادآوری قابل تنظیم و نمودارهای بازه‌ای پیشرفته.
- [x] عدم تجویز هدف پزشکی یا تغذیه‌ای ثابت؛ هیچ مقدار تغذیه‌ای به‌صورت خودکار تخمین زده نمی‌شود.

## PHASE 09 — مطالعه و یادگیری
- [x] Native foundation: شروع/پایان Focus session با موضوع و هدف اختیاری، وقفه و تاریخچه.
- [ ] ثبت کتاب، مقاله، دوره و کتابخانه منابع.
- [ ] هدف مطالعه/صفحات، تایمر Pomodoro کامل و استراحت.
- [ ] گزارش ساعات، جلسات و پیشرفت هفتگی.
- [ ] توسعه آینده: خلاصه‌سازی، فلش‌کارت و مرور فاصله‌دار.

## PHASE 10 — وظایف و رویدادها
- [ ] ثبت وظیفه، قرار و رویداد با تاریخ/ساعت.
- [ ] اولویت، دسته، مهلت و تکرار.
- [ ] یادآوری قبل، هنگام موعد و پس از تأخیر.
- [ ] نمای تقویم ماهانه و هفتگی.
- [ ] خروجی تقویم استاندارد و تست منطقه زمانی.
- [ ] توسعه آینده: Android Calendar و Google Calendar با رضایت کاربر.

## PHASE 11 — امور مالی شخصی
- [ ] ثبت سریع هزینه با مبلغ، عنوان، دسته و تاریخ.
- [ ] ثبت درآمد و منبع.
- [ ] بودجه ماهانه و سقف دسته‌ها.- [ ] گزارش روزانه، هفتگی و ماهانه.
- [ ] واحد پول قابل تنظیم و CSV import/export.
- [ ] رسید تصویری اختیاری.
- [ ] توسعه آینده: OCR و اتصال بانکی معتبر با رضایت.

## PHASE 12 — موتور برنامه‌ریزی هوشمند
- [ ] تشخیص تداخل و زمان آزاد.
- [ ] تشخیص فعالیت عقب‌افتاده.
- [ ] تفکیک ضروری، مهم، معمولی و قابل انتقال.
- [ ] پیشنهاد زمان جایگزین با ظرفیت واقعی روز.
- [ ] جلوگیری از فشرده‌سازی غیرمنطقی برنامه.
- [ ] تأیید کاربر پیش از اعمال پیشنهاد جابه‌جایی.

## PHASE 13 — برنامه معاملاتی و زمان بازار
- [ ] نمایش زمان تهران و زمان بروکر.
- [ ] استفاده از IANA timezone و DST به‌جای اختلاف ثابت.
- [ ] نماد اصلی XAUUSD و امکان افزودن US30/EURUSD.
- [ ] سشن‌ها و بازه‌های مجاز/ممنوع قابل تنظیم.
- [ ] نمایش زمان خبر، استراحت، بک‌تست و ژورنال.
- [ ] تست تغییر ساعت فصلی و مرز روز.
- [ ] تنظیم اولیه قابل تغییر: Intraday و سرور GMT+2.

## PHASE 14 — مدیریت ریسک
- [ ] تنظیم ریسک هر معامله و سقف ضرر روزانه/هفتگی.
- [ ] تنظیم هدف سود، تعداد معامله و ضرر متوالی.
- [ ] محاسبه ریسک باز و باقی‌مانده.
- [ ] کنترل زمان، نماد، SL، حجم، R/R و چک‌لیست.
- [ ] هشدار نزدیک‌شدن/عبور از محدودیت.
- [ ] ثبت تخلف و دلیل خوداظهاری.
- [ ] عدم ارسال، بستن یا تغییر سفارش در MT5.

## PHASE 15 — چک‌لیست معاملاتی
- [ ] چک‌لیست پیش از معامله قابل شخصی‌سازی.
- [ ] چک‌لیست مدیریت معامله.
- [ ] چک‌لیست پس از معامله.
- [ ] قالب استراتژی و موارد ضروری.
- [ ] تاریخچه رعایت چک‌لیست و گزارش تخلف.

## PHASE 16 — ثبت ژورنال از MT5
- [x] پارسر اولیه اعلان در کد موجود است.
- [x] تست‌های اولیه پارسر در مخزن موجود است.
- [ ] پوشش قالب‌های واقعی و بروکرهای بیشتر.
- [ ] تست ورود، خروج، تغییر SL/TP و خروج جزئی.
- [ ] مدیریت Hedging/Netting و چند معامله هم‌نماد.
- [ ] تشخیص Duplicate، ترتیب اشتباه و رویداد ناقص.
- [ ] وضعیت Confirmed / Needs Review / Incomplete / Failed.
- [ ] اصلاح دستی و تطبیق تاریخچه.
- [ ] مسیر Import History/CSV به‌عنوان منبع تکمیلی.

## PHASE 17 — ژورنال و تحلیل رفتار
- [ ] ثبت دلیل ورود، Setup، تایم‌فریم و شرایط بازار.
- [ ] ثبت احساسات و تمرکز به‌صورت خوداظهاری.
- [ ] ثبت کیفیت اجرا، اشتباه و رعایت قوانین.
- [ ] تحلیل FOMO، Revenge Trading، Overtrading و سایر الگوها فقط با شواهد.
- [ ] گزارش پایان روز با درجه اطمینان و امکان اصلاح.

## PHASE 18 — آمار و گزارش
- [ ] گزارش زندگی و عادت‌ها.
- [ ] گزارش ترید شامل Win Rate، Net Profit، PF، Average R، Expectancy و DD.
- [ ] تعریف دقیق فرمول هر شاخص.
- [ ] گزارش روزانه، هفتگی و ماهانه.
- [ ] تست داده‌های مرزی و تفکیک دمو/ریل در صورت وجود داده.

## PHASE 19 — دستیار هوشمند
- [ ] خلاصه روز و پیشنهاد برنامه فردا.
- [ ] پیشنهاد اصلاح برنامه بر اساس داده واقعی.
- [ ] خلاصه مطالعه و یادداشت‌ها در صورت فعال‌سازی.
- [ ] تحلیل ژورنال با جداسازی داده از پیشنهاد.
- [ ] کنترل رضایت و عدم ارسال اطلاعات خصوصی بدون اجازه.
- [ ] عدم استفاده از AI برای محاسبات مالی دقیق.

## PHASE 20 — اعلان‌ها و اتوماسیون Android
- [ ] یکپارچه‌سازی اعلان فعالیت، خواب، ورزش، مطالعه، رویداد و ترید.
- [ ] زمان‌بندی، تکرار، Snooze و کنترل دسته‌ها.
- [ ] ساعات سکوت، محدودیت تعداد و ادغام اعلان‌های مشابه.
- [ ] مدیریت مجوز Android 13+ و Notification Listener.
- [ ] بازیابی پس از Restart و بررسی محدودیت باتری.
- [ ] اطمینان از اینکه اعلان به‌تنهایی فعالیت را Done نمی‌کند.

## PHASE 21 — ذخیره‌سازی و Backup/Restore
- [ ] ممیزی مدل ذخیره‌سازی موجود.
- [ ] نسخه‌بندی Schema و Migration.
- [ ] Export JSON/CSV.
- [ ] Import با اعتبارسنجی پیش از اعمال.
- [ ] چند نسخه Backup و بررسی صحت فایل.
- [ ] تأیید صریح پیش از جایگزینی داده‌های قبلی.
- [ ] تست بازیابی واقعی و Offline-first.

## PHASE 22 — امنیت و حریم خصوصی
- [ ] محدودسازی JavaScript Bridge و URLهای WebView.
- [ ] اعتبارسنجی ورودی‌های Native و فایل‌های Import.
- [ ] عدم ذخیره رمز بروکر یا Secret.
- [ ] بررسی Logها برای داده حساس.
- [ ] کنترل مجوزها و توضیح علت درخواست.
- [ ] Export و حذف داده توسط کاربر.
- [ ] مستند سیاست حریم خصوصی.

## PHASE 23 — Web و PWA | Deferred / P3 — خارج از مسیر اصلی
- [ ] تعیین منبع canonical کد مشترک بین Android و Web.
- [ ] طراحی Responsive برای Web و عرض‌های کوچک/بزرگ.
- [ ] تکمیل Manifest شامل نام، آیکون، رنگ، display mode و start URL.
- [ ] پیاده‌سازی Service Worker با cache versioning و سیاست به‌روزرسانی امن.
- [ ] تست نصب‌پذیری PWA و مسیر offline.
- [ ] مشخص‌کردن قابلیت‌های اختصاصی Android؛ Notification Listener در Web در دسترس نیست.
- [ ] تست Export/Import و حفظ سازگاری داده بین Web و Android.
- [ ] بررسی امنیت origin، cache و داده‌های حساس در مرورگر.

### تسک P1 — رفع سربرگ‌های تکراری وب (همگام با PR #40)
- [x] زیرصفحه «گزارش» به «آمار» تغییر کرد و عنوان گروه «گزارش» حفظ شد.
- [x] H2 گزارش به «خلاصه عملکرد» و H2 تحلیل به «تحلیل معاملات» تغییر کرد.
- [x] Web/Android index mirror برابر شد.
- [x] Service Worker به lta-web-v4 ارتقا یافت؛ backup.js و workout-store.js در cache باقی ماندند.
- [x] تست‌های static برای parent/subpage، H2 و cache version اضافه شدند.
- [ ] JavaScript Tests، Android Debug و CodeQL روی HEAD به‌روزشده PR #39 اجرا شوند.
- [ ] پس از merge، Deploy Pages و HTTP واقعی بررسی شوند.


## PHASE 24 — تست و کنترل کیفیت | P0
- [ ] ساخت ماتریس تست برای محاسبات ریسک، حجم، P/L، R، DD و منطقه زمانی.
- [ ] تست برنامه روزانه/هفتگی، تکرار، تعویق، خواب، عادت، ورزش، مطالعه، آب، هزینه و رویداد.
- [ ] تست MT5 برای Open، Close، Partial، Duplicate، Incomplete، تغییر SL/TP، Hedging و Netting.
- [ ] تست Android برای Alarm، Notification، Restart، Permission، WebView، JavaScript Bridge و Storage.
- [ ] تست Backup/Restore، Import، Migration، Offline و سازگاری نسخه.
- [ ] تست RTL، دسترس‌پذیری، صفحه کوچک، حالت خالی/خطا و تعاملات.
- [ ] ثبت دستگاه/شبیه‌ساز و نسخه Android برای هر نتیجه؛ Samsung Galaxy A53 در صورت دسترسی.
- [ ] ثبت باگ‌ها، شدت، گام بازتولید، نتیجه مورد انتظار و نتیجه واقعی.
- [ ] اجرای رگرسیون کامل پیش از Release Candidate.

## PHASE 25 — بهینه‌سازی و UX | P1
- [ ] اندازه‌گیری زمان شروع، زمان تعامل و حجم APK پیش/پس از تغییر.
- [ ] اندازه‌گیری RAM، باتری و مصرف CPU در سناریوهای طولانی.
- [ ] بررسی نمودارها، تصاویر، لیست‌های بلند و اسکرول.
- [ ] بررسی Memory Leak و چرخه عمر WebView/Activity.
- [ ] کاهش انیمیشن و کارهای پس‌زمینه غیرضروری؛ رعایت reduced-motion.
- [ ] تست لمس، کیبورد، Safe Area و صفحه‌های کوچک.
- [ ] ثبت Baseline و مقایسه عددی؛ بهینه‌سازی بدون اندازه‌گیری Done نشود.

## PHASE 26 — GitHub Actions و CI/CD | P0 — تکمیل‌شده
- [x] ممیزی Workflowها و تشخیص علت ریشه‌ای Build Failed: Release روی Push عادی اجرا می‌شد و Secret `KEYSTORE_B64` موجود نبود؛ خطا از کامپایل Android نبود.
- [x] جداکردن Release امضاشده از Push و PR؛ Workflow تولیدی فقط دستی اجرا می‌شود و قبل از Gradle وجود `KEYSTORE_B64`، `KEYSTORE_PASS`، صحت Base64 و alias `trader` را بررسی می‌کند.
- [x] اجرای JavaScript Tests و Android Debug APK روی Pull Request؛ Debug مستقل از Secret امضا است.
- [x] اجرای ده مجموعه تست MT5، Dashboard، Planner، Sleep، Habits، Workouts، Workout UI، Workout Store، Backup و Static Assets و بررسی نحوی همه فایل‌های JS با `node --check`.
- [x] افزودن `tests/static-assets.js` برای ساختار HTML، توازن تگ‌ها، شناسه‌های تکراری و توازن CSS؛ تست در JavaScript CI اجرا و موفق شد.
- [x] افزودن `actionlint` برای تمام `.github/workflows/*.yml` در JavaScript workflow؛ run `47575052163` روی PR و run `47575197990` روی main موفق شدند.
- [x] اعتبارسنجی Gradle با ساخت واقعی Android Debug APK و اجرای workflowها؛ Debug Build بدون signing secret موفق است.
- [x] افزودن CodeQL برای Java/Kotlin و JavaScript/TypeScript؛ PR run `47575052177` و main run `47575197979` هر دو موفق شدند. این موفقیت به‌معنای نبود Alert نیست؛ جزئیات Alertها باید در GitHub Security بررسی شوند.
- [x] بررسی Dependency Review؛ GitHub اعلام کرد Dependency Graph این مخزن فعال/پشتیبانی‌شده نیست. Workflow شکست‌خورده حذف شد تا PRها بی‌دلیل قرمز نشوند. در `app/build.gradle` وابستگی runtime ثالثی تعریف نشده؛ با اضافه‌شدن dependency باید Dependency Graph یا اسکن جایگزین فعال شود. این محدودیت صریحاً مستند است.
- [x] افزودن Workflow انتشار Preview نسخه‌بندی‌شده؛ اجرای ده مجموعه تست، Build، SHA-256، Artifact و GitHub Prerelease.
- [x] انتشار `v0.26.0-preview.1`؛ run `47574052781`، source SHA `ac709595a175d955ac0b2a97c547c1a7768d84fa`، Artifact `15955841310`، APK SHA-256 `efccad3c3a1f09213b950e7f4961ab47b8b4d75a27aa7e84633bdc6f8cd627d6`.
- [x] انتشار اصلاحی `v0.26.0-preview.2`؛ run `47575354843`، source SHA `30bd9264f7c5c1eeba5156024761a0eae3844da3`، Artifact `15955922994`، APK SHA-256 `725187d74981ae197fb3a9f5250660ad6d7e169c9a742a2d3477c4ce1d19a169`.
- [x] ادغام PR #18 (`6091cd18d5de70570153073b4687f815282f9192`)، PR #19 (`ac709595a175d955ac0b2a97c547c1a7768d84fa`)، PR #20 و PR #21 (`30bd9264f7c5c1eeba5156024761a0eae3844da3`).
- [x] بررسی CI روی آخرین main: JavaScript run `47575197990` PASS؛ Android Debug run `47575198015` PASS؛ CodeQL run `47575197979` PASS.
- [x] ثبت Secret policy، تست‌ها، release notes، checksumها، run IDها، Artifact IDها و محدودیت Dependency Review در مستندات.

**معیار پایان فاز:** تمام checkهای قابل اجرا سبز هستند؛ دو نسخه Preview ساخته و منتشر شده‌اند؛ محدودیت Dependency Review به‌دلیل تنظیمات مخزن مستند شده و با اضافه‌شدن وابستگی جدید باید بازبینی شود. PHASE 26 تکمیل شد.

## PHASE 27 — مستندات و انتشار | P1
- [ ] تکمیل Product Vision، Roadmap، Architecture، Data Model و User Guide.
- [ ] تکمیل راهنمای MT5، Backup/Restore، Privacy و نصب/ارتقا.
- [x] افزودن سیاست به‌روزرسانی README فارسی/انگلیسی و انتشار مرحله‌ای؛ ایجاد Skill اجرایی در `.github/skills/github-project-phase-delivery/SKILL.md`.
- [x] ایجاد Release Notes نسخه‌ای برای PHASE 26 در `docs/releases/phase-26.md` و ثبت Tag/Artifact/Checksum برای `v0.26.0-preview.1` و `v0.26.0-preview.2`.
- [x] تعریف Version Name و الگوی افزایش Preview: `0.<phase>.0-preview.<sequence>`؛ Gradle از `APP_VERSION_NAME` پشتیبانی می‌کند. Version Code با `GITHUB_RUN_ID` سراسری و در محدوده مجاز Android تولید می‌شود تا بین Workflowهای جداگانه برخورد/عقب‌گرد نداشته باشد.
- [x] تهیه Release Notes از Commitها و تسک‌های تکمیل‌شده؛ `docs/releases/phase-26.md` همراه Releaseهای `v0.26.0-preview.1` و `v0.26.0-preview.2` منتشر شد.
- [ ] ساخت APK امضاشده فقط با Secret امن و ثبت Artifact.
- [ ] تست نصب تازه، ارتقا از نسخه قبلی و حفظ داده.
- [ ] تهیه Release Candidate و بستن تمام باگ‌های P0/P1.
- [ ] انتشار عمومی فقط پس از تکمیل معیارهای نسخه 1.0.

## وضعیت نشست و تحویل به ایجنت بعدی

> handoffهای قدیمی این بخش صرفاً سابقه‌اند و ممکن است وضعیت PR/Branch/CI آن‌ها منقضی شده باشد. فقط آخرین بخش با عنوان «Current authoritative handoff» مرجع بازیابی نشست است.

- Branch مستندات: `docs/phase-07-release-evidence` بر پایه main با SHA `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`.
- آخرین main: `d11871ef8f12ff9371f183b0a95b5f8a0d41be68`؛ PR #39 ادغام شده است.
- PHASE 07.3 و 07.4 ادغام و CI آن‌ها موفق است؛ Backup/Restore ورزش نسخه‌بندی‌شده، Legacy-safe و قابل rollback است.
- PR #39 CI: JS `47593048997`، Android `47593048960`، Web `47593048959`، CodeQL `47593048953` — PASS.
- Main CI: JS `47593215591`، Android `47593215567`، Web `47593215623`، CodeQL `47593215581`، Pages `47593215606` — PASS.
- Preview: [v0.7.0-preview.1](https://github.com/kian-irani/trader-apk-project/releases/tag/v0.7.0-preview.1)، run `47593235668`، artifact `15963113462`، SHA-256 `5029627a96de3f4b61719c602486b07c76fa6419c5b1675cad82557be5ae5d1a`.
- QA دستگاه توسط مالک محصول انجام می‌شود؛ تا ثبت نتیجه واقعی، Device QA انجام‌شده نیست.
- PR #33 Native UX همچنان Draft است؛ head `830c477b132bf3773f32f5c5ff090b30611df56c` و base قدیمی `f0f2f707ca1584320106783df44defd756a54477` است.
- تسک بعدی P0/P1: ممیزی PR #33 در برابر main جدید، شناسایی شکاف‌های Native/WebView، بررسی navigation/back/bridge، به‌روزرسانی branch و تست روی head نهایی؛ ادغام عجولانه ممنوع.
- اسناد بررسی‌شده: Plan، Master Roadmap، Project Status، Features، Architecture، Build/Test، READMEهای دو زبان، Changelog و Release Notes. Data Model/User Guide/Privacy مرور شدند؛ قرارداد داده عمومی و سیاست حریم خصوصی تغییر نکرده‌اند.


## گزارش تاریخی نشست — 2026-12-06 (PR #42)

> وضعیت PR #42 در این گزارش snapshot زمان ثبت است؛ PR اکنون بسته و بدون Merge است. Handoff معتبر فقط آخرین بخش انتهای فایل است.

### تسک جاری: همگام‌سازی وضعیت Native UX و شواهد CI
- [x] در زمان ثبت این گزارش، PR #42 با عنوان «feat(android): add native-first navigation and trading entry» باز و هنوز ادغام‌نشده بود؛ PR بعداً بسته و بدون Merge شد.
- [x] چهار Workflow روی HEAD دقیق PR #42 با SHA `65f7c59c80316f13ac53263f83bf7a3916e55863` بررسی شد: JavaScript Tests run `47597263032`، Android Debug run `47597263009`، Web PWA Validation run `47597263035` و CodeQL run `47597263067` — همگی PASS.
- [x] تغییرات PR #42 شامل پوسته Native اندروید، پنج مقصد Bottom Navigation، صفحات خلاصه بومی، کنترل‌های Planner/Checklist با مسیر ذخیره‌سازی فعلی، ثبت دستی ژورنال و نرمال‌سازی ارقام فارسی/عربی است.
- [x] مرز ایمنی تأیید شد: فرم Native فقط ورودی دستی ژورنال ثبت می‌کند و سفارش/پوزیشن MT5 را ارسال، ویرایش یا می‌بندد.
- [ ] تست نصب/ارتقا و تعامل واقعی روی Samsung Galaxy A53 توسط مالک محصول؛ تا ثبت نتیجه، Device QA باز می‌ماند.
- [ ] بررسی نهایی PR #42 و تصمیم ادغام پس از دریافت نتیجه تست دستگاه؛ تا آن زمان PR باز می‌ماند و Preview جدید از آن منتشر نمی‌شود.

### همگام‌سازی مستندات این نشست
- [x] AGENTS.md و Skill اجرایی در همین نشست خوانده شدند.
- [x] Plan، Master Roadmap، Project Status، Features، Architecture، Build/Test، README و Changelog با وضعیت PR #42 تطبیق داده شدند.
- [x] چهار نتیجه CI برای SHA نهایی PR #42 ثبت شد؛ هیچ ادعای Device QA یا Release جدید اضافه نشد.
- [x] ثبت Commit نهایی مستندات و PR مستقل؛ PR #43 باز است و CI نهایی در حال تکمیل است.

### وضعیت تحویل جاری
- Branch مستندات: `docs/2026-12-06-native-ux-status-sync` (مبنای `main`).
- PR محصول: [#42](https://github.com/kian-irani/trader-apk-project/pull/42) — Open، غیر Draft، هنوز Merge نشده؛ HEAD `65f7c59c80316f13ac53263f83bf7a3916e55863`.
- CI روی HEAD: JS `47597263032` PASS؛ Android `47597263009` PASS؛ Web PWA `47597263035` PASS؛ CodeQL `47597263067` PASS.
- تست فیزیکی گوشی: انجام‌نشده/در انتظار مالک محصول.
- اقدام بعدی دقیق: تکمیل همگام‌سازی همه اسناد مرجع در همین شاخه، Commit، بازکردن PR مستندات؛ سپس دریافت نتیجه Device QA و ادامه تکمیل شکاف‌های Native UX.


## تکمیل همگام‌سازی و بازبینی تسک‌ها — 2026-12-06

### وضعیت Issueها
- [x] Issue #5 (تفکیک Debug/Release CI) به‌روزرسانی و بسته شد؛ شواهد main: JS 47594033434، Android 47594033372، CodeQL 47594033373 — PASS. جداسازی Release امضاشده تأیید شد؛ امضای Production فقط در زمان انتشار واقعی قابل آزمون است.
- [x] Issue #16 (Habit Tracker) به‌روزرسانی و بسته شد؛ پیاده‌سازی و CI تکمیل است؛ QA تحویل اعلان روی دستگاه به PHASE 24 منتقل شد.
- [x] Issue #29 (GitHub Pages) با شواهد Deploy موفق به‌روزرسانی شد؛ باز ماند چون HTTP بیرونی، نصب PWA، offline/cache و RTL هنوز تست نشده‌اند.
- [x] Issue #32 (Android UX) با تفکیک کارهای تحویل‌شده در PR #42 و معیارهای باقیمانده Device QA/مهاجرت مرحله‌ای به‌روزرسانی شد؛ باز می‌ماند.

### PR مستندات #43
- URL: https://github.com/kian-irani/trader-apk-project/pull/43
- Branch: docs/2026-12-06-native-ux-status-sync
- آخرین SHA هنگام ثبت این handoff: baa56b6ebc82ace395d74128f5112fd13caf8897 (ممکن است با Commit این handoff جلو برود).
- تغییرات: ۹ فایل مستنداتی؛ ۱۰۹ خط افزوده و ۱ خط اصلاح‌شده پیش از این handoff.
- CI روی SHA ثبت‌شده: Android run 47626372232 PASS؛ JavaScript run 47626372522 PASS؛ CodeQL run 47626372203 در حال اجرا هنگام آخرین بررسی. Web PWA workflow برای این تغییرات مستنداتی اجرا نشده است؛ آن را PASS فرض نکن.
- اسناد بررسی‌شده ولی بدون تغییر: README-APK، release notes مستقل، Data Model، User Guide و Privacy؛ PR محصول هنوز Merge/Release نشده و Schema/دستور نصب/سیاست حریم خصوصی تغییر نکرده است.

### وضعیت تحویل
- در زمان این snapshot، PR #42 باز و ادغام‌نشده بود؛ وضعیت زنده فعلی آن Closed بدون Merge است. چهار CI تاریخی روی SHA ثبت‌شده PASS بودند؛ Device QA همچنان انجام‌شده محسوب نمی‌شود.
- PR #43 مستندات باز است؛ ادغام پس از سبزشدن بررسی‌های لازم.
- هیچ نسخه Preview جدیدی برای Native UX منتشر نشده است.
- اقدام بعدی در زمان ثبت این snapshot: تکمیل PR مستندات #43 و بررسی CI روی main بود. این اقدام تاریخی انجام شده و PR #42 بسته شد؛ هیچ Merge یا Preview از آن انجام نمی‌شود.

## تحویل نشست — RTEP / 2026-12-06

- Branch: docs/resilient-session-execution-2026-12-06 (مبنای main با SHA زمان ایجاد PR: 29318e9f068b1bf5799a5e889869e4fac542a417).
- PR: [#54](https://github.com/kian-irani/trader-apk-project/pull/54) — باز، ادغام‌نشده؛ HEAD هنگام ایجاد PR: d631bb477144559e9c977c668eb668895ef4812f.
- وضعیت CI هنگام handoff: هنوز Workflow run یا commit status برای HEAD از API برنگشته است؛ PASS فرض نشود. اقدام بعدی: بررسی مجدد PR #54 و اجرای/انتظار برای همه checkهای الزامی؛ فقط پس از سبزشدن ادغام و سپس بررسی CI روی main.
- ۱۰ فایل مستنداتی تغییر کرده‌اند: AGENTS.md، Skill تحویل، docs/PLAN.md، docs/PROJECT_STATUS.md، docs/MASTER_ROADMAP.md، docs/FEATURES.md، docs/ARCHITECTURE.md، docs/BUILD_AND_TEST.md، README.md و CHANGELOG.md.
- Commitهای متوالی شاخه: 020afc7646b7b31eaadb46d73753eefb8533604b (AGENTS)، c33eca5c6865da17083a61873097d248726a4b69 (Skill)، 7cd3b16d3373299f383bf9954eb9748120f277bb (Plan)، 3f1e69f38c8eb7a7e6ff8ab87ab74a7b0620cef4 (Status)، 1e947cdaed17ecd6379965ad7021e07d197316cd (Roadmap)، dc0980d6909108d9c99af6d046e792a2095cc9aa (Features)، a29da5f99b5e34400ee8cb4dbcdd7bb2b6055852 (Architecture)، 5f744c8128166aaedcf0936c98f2ca0ad1947e68 (Build/Test)، a7fd8ec0678ed6bd13093cc82bd93ed0f6fedf49 (Changelog)، d631bb477144559e9c977c668eb668895ef4812f (README و HEAD نهایی).
- Skill inventory: فهرست واقعی .github/skills/ در main بررسی شد؛ فقط github-project-phase-delivery وجود دارد. همان Skill به RTEP و الزام inventory در هر نشست گسترش یافت. هیچ Skill دیگری در مخزن شناسایی نشد.
- تست محصول/بیلد اجرا نشده چون تغییرات صرفاً مستنداتی‌اند؛ CI مربوط به PR در انتظار است. هیچ ادعای تست Runtime یا Device QA وجود ندارد.
- بازیابی پس از قطع: از PR #54، Branch فوق و آخرین handoff همین فایل ادامه بده؛ پس از ادغام، handoff را با SHA واقعی main و CI جایگزین کن.


## بهینه‌سازی عملیاتی قوانین و Skillها — AGENT-OPS-02

- [x] ممیزی اولیه AGENTS، Skill تحویل، Plan، handoff و اسناد Build/Architecture انجام شد؛ تکرار RTEP و پراکندگی دستورها شناسایی شد.
- [x] ایجاد مرجع عملیاتی واحد در docs/AGENT_OPERATIONS.md و ساده‌سازی RTEP در AGENTS/Skill برای جلوگیری از drift.
- [x] بازنویسی Skill تحویل با مراحل اجرایی، معیارهای Done، اعتبار شواهد، اندازه تسک، بازیابی و قواعد batch/commit.
- [x] ایجاد فهرست واقعی Skills در .github/skills/README.md؛ فقط Skillهای موجود و بررسی‌شده ثبت شوند.
- [x] اتصال راهنمای عملیات به README و Build/Test؛ حذف تکرارهای غیرضروری بدون حذف الزامات.
- [x] بازخوانی فایل‌های تغییرکرده و بررسی مسیر لینک‌های نسبی انجام شد؛ CI روی آخرین HEAD هنوز شواهد جدید ارائه نکرده و باید پیش از Merge دوباره بررسی شود.

**معیار پذیرش:** هر الزام مرجع مشخص داشته باشد؛ چرخه شروع/اجرا/اعتبارسنجی/Commit/گزارش/بازیابی بدون ابهام باشد؛ قوانین گزارش‌دهی با آستانه سه تسک تعارض نداشته باشند؛ Skillها جعل یا خودکاربارگذاری‌شده فرض نشوند؛ هیچ تست یا کار محصولی برای کاهش بار چت حذف نشود.
**محدوده:** فقط قوانین، Skillها و مستندات عملیات ایجنت؛ بدون تغییر کد اپ.
**اعتبارسنجی:** بازخوانی فایل‌های جدید/تغییریافته، بررسی مسیر لینک‌های نسبی، JavaScript CI و Android Debug CI روی SHA دقیق PR؛ Runtime تست اپ خارج از دامنه این تغییر مستنداتی است.


### Handoff — AGENT-OPS-02 / 2026-12-06
- Branch: docs/resilient-session-execution-2026-12-06
- PR: https://github.com/kian-irani/trader-apk-project/pull/54 (open; not merged).
- Last validated pre-Plan documentation commit: d791246e8ba9f9e19286bf3cd38b0696aef90892.
- Files changed in this optimization: AGENTS.md; .github/skills/github-project-phase-delivery/SKILL.md; .github/skills/README.md; docs/AGENT_OPERATIONS.md; docs/PLAN.md; docs/BUILD_AND_TEST.md; README.md.
- Verified readback: AGENTS retains CI, product safety and UI sections; Skill contains session bootstrap, task loop, validation, reporting, PR gates and recovery; operations reference and skill index exist; README and Build/Test link to them.
- Verified repository Skill inventory: one Skill, github-project-phase-delivery. No additional repository Skill is claimed. Skill invocation is explicit reading, not an assumed auto-loader.
- CI on preceding documentation head d791246e8ba9f9e19286bf3cd38b0696aef90892: JavaScript run 47642753206, Android Debug run 47642753189, CodeQL run 47642753227 — running when checked; do not mark PASS until completed on the latest PR head.
- Runtime/product tests and physical-device QA were not run; this is a documentation-only change.
- Next action: wait for all required checks on the final PR #54 head, inspect any failed job/log, then update this handoff with exact final SHA and results. Merge only after required checks pass; verify main CI after merge.


### تکمیل مستندات و وضعیت اعتبارسنجی — AGENT-OPS-02
- [x] AGENTS.md از نسخه کامل مرجع بازیابی شد؛ قوانین CI، ایمنی محصول، حریم خصوصی و کیفیت UI حفظ شده‌اند و فقط RTEP به مرجع عملیاتی واحد ارجاع می‌دهد.
- [x] Skill تحویل بازنویسی شد؛ مراحل شروع نشست، حلقه تسک، معیار Done، اعتبار CI روی SHA دقیق، گزارش‌دهی، Commit اتمیک و بازیابی روشن هستند.
- [x] docs/AGENT_OPERATIONS.md ایجاد شد و .github/skills/README.md فهرست واقعی Skill موجود را ثبت می‌کند.
- [x] README.md، docs/BUILD_AND_TEST.md، docs/PROJECT_STATUS.md و CHANGELOG.md به‌روزرسانی شدند.
- [x] فایل‌های تغییرکرده از Branch دوباره خوانده شدند؛ مسیرهای لینک نسبی جدید با ساختار پوشه‌ها تطبیق داده شدند.
- [ ] CI نهایی روی HEAD فعلی PR #54؛ بررسی‌های قبلی روی SHAهای قدیمی‌تر موفق/در حال اجرا بودند و برای HEAD فعلی معتبر نیستند.
- Runtime تست اپ و Device QA اجرا نشدند؛ تغییرات این تسک صرفاً قوانین و مستندات‌اند.
- Branch: docs/resilient-session-execution-2026-12-06; PR #54 باز و ادغام‌نشده.
- آخرین Commit ثبت‌شده پیش از این به‌روزرسانی Plan: 82669565bff441036292bae8f1aa15449a4810f9.
- اقدام بعدی: وضعیت head واقعی PR #54 و Actions را دوباره بررسی کن؛ در صورت نبود run روی HEAD، از مسیر مجاز GitHub Actions آن را اجرا کن یا از مالک مخزن بخواه یک commit عادی روی branch push کند؛ تا سبزشدن checkهای الزامی ادغام نکن.


## AGENT-OPS-03 — Master project charter and risk-based test efficiency
- [x] Add `MASTER_PROJECT_INSTRUCTIONS.md` as the Project ChatGPT-level collaboration charter, without replacing repository policy.
- [x] Add explicit risk-based test selection and anti-over-testing rules to Agent Operations, Build/Test and delivery Skill.
- [x] Clarify that documentation-only changes do not require app builds; targeted checks are preferred for isolated changes; full suites remain for integration, high-risk and release gates.
- [x] Preserve mandatory PR CI, branch protection, exact-SHA evidence, product safety and data-protection requirements.
- [x] Update status, changelog and README references.
- **Validation:** documentation readback and PR checks on preceding exact SHA. No app runtime/device test required for instruction-only changes.
- **Scope:** project instructions and agent process only; no app runtime code changes.

### Handoff — AGENT-OPS-03
- Branch: `docs/resilient-session-execution-2026-12-06`; PR #54 open, not merged.
- Previous validated head: `62b8ecea2586ae9867c7`.
- Previous exact-head checks: JavaScript Tests `47642887443` PASS; Android Debug `47642887396` PASS; CodeQL `47642887415` PASS.
- Current action: read back all changed files and validate required PR checks on the final head SHA.
- Do not merge until required checks on the exact final PR head pass.


## PHASE 29 — ساخت اپلیکیشن جامع Native Android | P0 — فاز فعال

### GIT-01 — سیاست Branch و یکپارچه‌سازی main | P2
- [x] `main` تنها مرجع رسمی محصول، ادغام و Release باشد؛ Branchهای موضوعی فقط کوتاه‌مدت و محدود به یک Task باشند.
- [x] تغییرات فقط از طریق PR و Squash Merge وارد main شوند؛ Commit مستقیم به main ممنوع بماند.
- [x] حذف خودکار Branch فقط پس از Merge موفق PR فعال شود؛ Branchهای unmerged یا دارای کار منحصربه‌فرد حذف نشوند.
- [x] ممیزی ۴۰ Branch غیر از main با مقایسه ancestry و file diff؛ ۷ شاخه ahead=0 و ۳۳ شاخه ancestry-diverged شناسایی شدند.
- [ ] حذف امن فقط ۷ شاخه behind-only، بدون PR باز و بدون Commit منحصربه‌فرد؛ از Workflow دستی کنترل‌شده استفاده شود.
- **وضعیت:** In Progress تا اجرای پاک‌سازی امن و تعیین تکلیف Branch protection.
- **اعتبارسنجی:** Branch inventory در `docs/BRANCH_AUDIT_2026-12-06.md`؛ Workflow حذف فقط در حالت ahead_by=0 مجاز است.

### GIT-02 — ممیزی و طبقه‌بندی Branchهای قدیمی | P1 | Done
- **شرح:** تمام ۴۰ Branch غیر از main با مقایسه `main...branch` بررسی و بر اساس ancestry، تغییر فایل و جهت Native محصول طبقه‌بندی شدند.
- **دلیل:** جلوگیری از حذف ناخواسته منطق منحصربه‌فرد و جلوگیری از Merge کورکورانه شاخه‌های قدیمی.
- **وابستگی‌ها:** GIT-01
- **مؤلفه‌ها:** Git refs، PRها، CI، اسناد و Workflowها.
- **معیار پذیرش:** تعداد Branchها، SHAها، ahead/behind و تصمیم هر گروه در Branch Audit ثبت شده باشد.
- **اعتبارسنجی:** ۴۰ Branch غیر از main؛ صفر PR باز؛ ۷ شاخه ahead=0؛ ۳۳ شاخه ahead>0 یا ancestry-diverged. توجه: squash merge می‌تواند تاریخچه را diverge نشان دهد؛ ahead>0 به‌تنهایی اثبات کد ادغام‌نشده نیست.
- **نتیجه:** گزارش `docs/BRANCH_AUDIT_2026-12-06.md`.

### GIT-03 — بازبینی و انتقال انتخابی کار منحصربه‌فرد Branchها | P1 | Ready
- **شرح:** ۳۳ Branch ancestry-diverged به گروه‌های Native prototype، منطق MT5، مستندات/CI و قابلیت‌های Legacy Web/PWA تقسیم و هر مورد با فایل‌های واقعی بررسی شود.
- **دلیل:** main باید تنها مرجع محصول بماند، اما منطق ارزشمند قبلی نباید با حذف یا Merge کور از دست برود.
- **وابستگی‌ها:** GIT-02؛ ADR-0001؛ تسک‌های NATIVE-06 تا NATIVE-11.
- **مؤلفه‌ها:** Kotlin domain/data/platform، tests، workflows و docs.
- **برنامه اجرا:** مقایسه فایل‌به‌فایل؛ استخراج رفتارهای مستقل؛ افزودن به تسک Native مربوط؛ انتقال فقط با تست Kotlin و PR مجزا؛ UI وب و Hybrid مستقیماً منتقل نشود.
- **معیار پذیرش:** هر Branch دارای تصمیم Keep-for-reference / Port / Superseded / Archive باشد؛ هیچ Commit منحصربه‌فردی بدون تعیین تکلیف حذف نشود.
- **اعتبارسنجی:** compare diff، unit tests مقصد، PR CI دقیق.
- **ریسک:** تاریخچه squash ممکن است تغییرات قبلاً ادغام‌شده را نیز ahead نشان دهد.

### GIT-04 — پاک‌سازی امن Branchهای بدون Commit منحصربه‌فرد | P2 | Ready
- **شرح:** اجرای دستی Workflow پاک‌سازی فقط برای شاخه‌هایی که `ahead_by == 0`، محافظت‌نشده، غیر از main و فاقد PR باز باشند.
- **وابستگی‌ها:** GIT-02 و Workflow پاک‌سازی امن.
- **معیار پذیرش:** فقط Branchهای fully contained in main حذف شوند؛ هر شاخه diverged یا دارای PR باز حفظ شود؛ Log نام و نتیجه هر حذف را ثبت کند.
- **اعتبارسنجی:** خروجی Actions و فهرست Branchهای پس از اجرا.
- **محدودیت:** این پاک‌سازی در این نشست اجرا نشده است.

### GIT-05 — فعال‌سازی Branch protection برای main | P1 | Blocked
- **شرح:** الزام Pull Request، status checkهای JavaScript Tests، Android Debug Build و CodeQL روی آخرین SHA؛ جلوگیری از force push و حذف main.
- **دلیل:** در زمان ممیزی GitHub، `main.protected=false` گزارش شد.
- **وابستگی:** دسترسی Admin مخزن یا ابزار مجاز تنظیم Branch protection.
- **معیار پذیرش:** Ruleset/Branch protection فعال و required checks روی PR آزمایش شوند.
- **مانع:** اتصال فعلی ابزار GitHub امکان تغییر تنظیمات Admin را ارائه نمی‌کند؛ تغییر بدون مجوز انجام نشد.

### اصول
- Kotlin-first و Jetpack Compose انتخاب پیش‌فرض‌اند؛ ADR در NATIVE-01 نسخه‌های سازگار را از روی Gradle/AGP/JDK/SDK واقعی تثبیت می‌کند.
- Navigation بومی؛ معماری سبک Presentation/Domain/Data/Platform؛ Room برای داده ساختاریافته، DataStore برای تنظیمات و Android APIs برای اعلان/آلارم/فایل/مجوز.
- کاربر فعال و داده عملیاتی وجود ندارد؛ مهاجرت storage یا backup آزمایشی WebView لازم نیست. مدل Native تمیز طراحی می‌شود؛ schema versioning و Backup/Restore Native الزامی است.
- Local-first/Offline-first؛ Backend و Cloud Sync جزو MVP نیستند. MT5 فقط‌خواندنی است و هیچ سفارش/پوزیشن تغییر نمی‌کند.

### تسک‌های اولویت‌بندی‌شده
| Task ID | کار | اولویت | وضعیت | معیار پذیرش |
|---|---|---:|---|---|
| NATIVE-01 | ممیزی Android/Gradle/Manifest/PRها و ثبت ADR | P0 | Done | ADR-0001 ثبت شد؛ toolchain و محدودیت SDK مستند؛ پشته Native و لایه‌بندی تصمیم‌گیری؛ فهرست reuse/rewrite/defer؛ PR #42/#23 ارزیابی |
| NATIVE-02 | Native foundation و Design System | P0 | Done | Wrapper 8.14.8 و SHA-256؛ AGP 8.13.0؛ Kotlin/Compose 2.3.0؛ BOM 2026.06.01؛ SDK 36؛ Activity Compose 1.13.0؛ Navigation 2.9.8؛ RTL theme و ۶ route؛ JUnit و CI روی main |
| NATIVE-03 | Onboarding، پروفایل محلی، Settings و Permission Center | P0 | Done | صفحه خوشامدگویی و راه‌اندازی اولیه؛ فرم تنظیمات اولیه؛ صفحه Settings دائمی؛ فعال‌سازی ماژول‌ها؛ timezone/locale/units؛ Permission Center با rationale/status و مدیریت denied/revoked؛ کنترل دسترسی MT5 با opt-in صریح |
| NATIVE-04 | Domain Model، Room، DataStore و Repository | P0 | Done | مدل‌های Domain و روابط؛ Room/DAO/Repository؛ DataStore برای تنظیمات؛ schema versioning؛ constraints، transactions و تست CRUD/migration/backup boundary |
| NATIVE-05 | Dashboard امروز، Planner، Calendar view و Checklist | P0 | Done | امروز/هفته، اولویت و اقدام بعدی، CRUD و persistence واقعی؛ بدون WebView |
| NATIVE-06 | Routine، Sleep، Habits و Reminder Engine | P0 | Done | خواب فقط‌خواندنی از Health Connect با رضایت READ_SLEEP و تاریخچه محلی؛ CRUD عادت و ثبت پیشرفت روزانه؛ یادآور Native با تکرار، Done/Skip/Snooze، اعلان و بازیابی پس از reboot؛ تست timezone/Doze/permission/revocation |
| NATIVE-07 | Fitness، آب/تغذیه و Study/Focus | P1 | Done | Room v2، migration v1→v2، Repository و Wellness Backup codec؛ workout CRUD/session/set؛ hydration/nutrition create/edit/delete؛ focus session/history؛ Compose/Room tests و exact-head CI موفق. Workout-specific reminder و Device QA در backlog جدا باقی‌اند |
| NATIVE-08 | Tasks، Events و Personal Finance | P1 | Done (PR #74 merged) | Room v3 و migration v2→v3؛ رویداد/تقویم و درآمد/هزینه؛ Compose CRUD و تست‌های DAO/UI؛ PR #74 exact-head CI و merge به main موفق؛ post-merge main CI در حال تکمیل هنگام handoff |
| NATIVE-09 | Trading Planner، Risk، Checklist و Journal | P0 | Done / integrated (PR #75) | صفحه Native ترید با CRUD معامله، چک‌لیست پایدار در notes، محاسبه R/R و realized-R؛ ریسک پولی/حجم تا وجود داده معتبر حساب و قرارداد غیرفعال است |
| NATIVE-10 | MT5 Notification Listener و pipeline | P1 | Partial — PRs #127/#130/#136/#139/#163/#173 merged | رضایت دوگانه، parser، dedup، Room inbox، review/edit/discard، import تأییدشده، clear-reviewed-history و coordinator برای بررسی مجوز Android پیش از رضایت داخل برنامه ادغام شده؛ real-device grant/revoke/restart و فرمت اعلان MT5 باز |
| NATIVE-11 | Backup/Restore و Import/Export | P0 | Partial — PRs #131–#137/#146/#147/#150/#154 merged | Room/DataStore backup، encryption، SAF، preview/confirmation، Settings، process-death rollback و automated migration/corruption/large-data tests ادغام شده؛ physical-device recovery QA باز |
| NATIVE-12 | Reports، Analytics و Weekly Review | P1 | Partial — PRs #141/#144/#165 merged | گزارش‌های Trading/Life/Wellness/Finance و جداسازی حساب/ارز ادغام شده؛ final/device QA باز |
| NATIVE-13 | Security، Accessibility، Performance و QA | P0 | PARTIAL — PRs #160/#171 merged | exported-component/privacy/runtime guards، WCAG contrast، large-font Settings و Planner/Today RTL/font-scale reachability؛ manual TalkBack، offline/performance profiling و device QA remain |
| NATIVE-14 | حذف WebView از Runtime | P1 | PARTIAL — integrated in PR #156 | NativeMainActivity تنها entry point؛ حذف Activity/JS bridge و کلاس‌های legacy؛ عدم بسته‌بندی mirror وب در APK؛ static audit passed؛ device smoke QA remains |
| NATIVE-15 | Native Preview و Release Candidate | P1 | Blocked — PR #179 preview-publisher hardening in review | Publisher محدود به tagهای `vX.Y.Z-preview.N`، main SHA دقیق و checkهای سبز در دست بررسی؛ انتشار وابسته به UX/MT5/Backup/Accessibility/Runtime parity و QA فیزیکی است |
- [ ] **NATIVE-15.1 — Preview publisher hardening (P1; PR #179 open):** restrict the Debug publisher to immutable `vX.Y.Z-preview.N` tags; require the tag to equal current `main` and successful Android/Room, JS/workflow-lint, both CodeQL and documentation-link check-runs; rerun Room/Native safety/runtime/quality, shared JS regression, Android unit/Compose tests, lint, Roborazzi verification and Debug APK assembly; publish APK, SHA-256, source commit and run metadata with explicitly unsigned-preview notes. Acceptance: actionlint and workflow validator pass and a future exact-main preview-tag run emits one verified artifact. Do not publish a tag or close NATIVE-15 until all preceding Native acceptance and physical-device gates are passed.

### ترتیب اجرا
NATIVE-01 ممیزی/ADR → NATIVE-02 foundation (Done) → NATIVE-04 Domain/Room/DataStore → NATIVE-03 onboarding/settings/permissions → NATIVE-05/06 هسته زندگی → NATIVE-07 fitness/wellness → NATIVE-08 tasks/events/finance → NATIVE-09 ترید → NATIVE-10/11 MT5 و Backup → NATIVE-12/13 گزارش و QA → NATIVE-14/15 حذف WebView و Preview.

### Definition of Done
همه جریان‌های اصلی Native؛ داده محلی و Backup/Restore نسخه‌دار و تست‌شده؛ مجوزهای شفاف؛ Unit/DB/UI/Instrumentation tests و CI روی SHA نهایی؛ RTL/accessibility/offline/device QA؛ نبود WebView/JS bridge در runtime؛ مستندات و handoff کامل.

### قرارداد اجرایی تسک‌های بعدی Native

#### NATIVE-04 — Domain Model، Room، DataStore و Repository
- **Priority / Status:** P0 / Done
- **Description:** ایجاد زیرساخت داده Native مستقل و قابل‌آزمایش؛ این تسک قابلیت‌های UI محصول را پیاده‌سازی نمی‌کند.
- **Reason:** Onboarding و Settings باید از ابتدا داده محلی پایدار داشته باشند؛ اتصال مستقیم UI به DAO ممنوع است.
- **Dependencies:** NATIVE-02 (Done)
- **Affected components:** `:app`، packageهای `domain`، `data/local`، `data/repository` و DataStore.
- **Implementation plan:** تعریف مدل‌های Domain و value typeها؛ تعریف Entity/DAO و RoomDatabase؛ تعریف Repository contracts و implementation؛ DataStore برای locale/timezone/theme/unit/module preferences؛ versioning و migration policy؛ تست‌های repository/DAO و transaction.
- **Acceptance criteria:** Schema version مشخص؛ Room و DataStore با حداقل dependency؛ Repository قابل تزریق و تست؛ هیچ صفحه UI مستقیماً DAO را فراخوانی نکند؛ CRUD/constraint/transaction تست‌شده؛ migration از نسخه قبلی Native در صورت ایجاد schema بعدی؛ هیچ migration از WebView storage آزمایشی ساخته نشود.
- **Validation:** `./gradlew :app:testDebugUnitTest`؛ تست migration/DAO/repository؛ `./gradlew :app:assembleDebug` در نقطه یکپارچه‌سازی؛ CI دقیق PR.
- **Risks:** طراحی مدل زودهنگام می‌تواند تغییرات بعدی را پرهزینه کند؛ مدل‌ها فقط بر اساس نیازهای تأییدشده و بدون over-abstraction ساخته شوند.
- **Documentation:** ARCHITECTURE، BUILD_AND_TEST، data model و Plan.
- **Related evidence:** NATIVE-02 main SHA `629ce6d88a88f34de746b7aad4b7e522da706492`.

#### NATIVE-03 — Onboarding، Settings و Permission Center
- **Priority / Status:** P0 / Done
- **Description:** صفحه خوشامدگویی، راه‌اندازی اولیه، تنظیمات دائمی و مدیریت مجوزها.
- **Completion:** PR #66 merged; exact-head PR CI and post-merge main CI/CodeQL passed.
- **Reason:** اپ باید در اولین اجرا تنظیمات ضروری را از کاربر بگیرد و بعداً از صفحه Settings قابل تغییر باشد.
- **Dependencies:** NATIVE-04 برای persistence تنظیمات؛ NATIVE-02 برای Compose shell.
- **Affected components:** navigation، feature/onboarding، feature/settings، DataStore، Android permission APIs.
- **Implementation plan:** welcome/first-run flow؛ انتخاب timezone/locale/units و ماژول‌های فعال؛ ذخیره تنظیمات؛ Settings دائمی؛ Permission Center با status/rationale/open-system-settings و حالت denied/revoked؛ درخواست هر مجوز فقط هنگام فعال‌سازی قابلیت مربوط.
- **Acceptance criteria:** onboarding فقط در اولین اجرا؛ قابلیت تغییر همه تنظیمات بعداً؛ Settings همیشه از Navigation قابل دسترسی؛ هیچ مجوزی بدون توضیح و رضایت صریح درخواست نشود؛ وضعیت مجوز پس از بازگشت از System Settings refresh شود؛ loading/empty/error/denied states و RTL.
- **Validation:** Compose UI tests برای first-run/returning user، persistence و permission states؛ تست تغییر timezone/locale؛ PR CI.
- **Risks:** درخواست زودهنگام مجوز باعث رد دسترسی می‌شود؛ Permission Center نباید به یک مسیر بن‌بست تبدیل شود.
- **Documentation:** FEATURES، DESIGN_SYSTEM، BUILD_AND_TEST و راهنمای مجوزها.

#### NATIVE-07.5 — تکمیل چرخه حذف و مدیریت تاریخچه Wellness

- **Priority / Status:** P1 / Done
- **Scope:** تکمیل عملیات حذف برای ست‌های تمرین، جلسات تمرین (فعال و پایان‌یافته) و جلسات تمرکز؛ حفظ رفتار Cascade و جلوگیری از حذف ناخواسته با تأیید UI. PR #71 ادغام شد؛ PR #73 حذف امن برنامه تمرین، آب و تغذیه و ویرایش آب/تغذیه را تکمیل کرد.
- **Reason:** مدل و Repository حذف جلسه را پشتیبانی می‌کنند، اما UI فعلی برای همه رکوردهای تاریخچه عملیات حذف قابل‌دسترسی ندارد و ست تمرین نیز مسیر حذف Repository/DAO ندارد.
- **Acceptance criteria:**
  1. حذف ست از DAO تا Repository و Compose UI به‌صورت end-to-end پیاده‌سازی شود.
  2. حذف جلسه تمرین و جلسه تمرکز از تاریخچه با تأیید صریح انجام شود؛ حذف جلسه تمرین باید ست‌های وابسته را با FK cascade پاک کند.
  3. حذف جلسه فعال فقط پس از تأیید انجام شود و UI پس از حذف به حالت شروع جلسه برگردد.
  4. تست Room/Repository برای حذف ست، حذف جلسه و Cascade؛ Compose tests برای تأیید/لغو و حذف موفق.
  5. Backup codec و migration schema v2 بدون تغییر باقی بمانند؛ هیچ destructive migration اضافه نشود.
- **Affected paths:** `RoomStorage.kt`, `Repositories.kt`, `WellnessRepositories.kt`, `WellnessScreens.kt`, `AppNavigation.kt`, `DataLayerTest.kt`, `WellnessScreensTest.kt`.
- **Validation:** Android unit/Compose tests، Room persistence/cascade tests، lint، Debug APK، Room schema preflight، privacy guardrails، legacy JS/actionlint CI.
- **Branch / checkpoint:** `native/native-07-crud-completion`, PR [#71](https://github.com/kian-irani/trader-apk-project/pull/71), based on merged NATIVE-07 main SHA `c5f5ae89e6ebaf5ea83b05a58b4dc795ead3982e`.
- **Completion evidence:** PR #71 merged; Room/Repository cascade tests and Compose confirm/cancel tests passed in the merged main history. PR #73 adds the remaining plan/hydration/nutrition confirmation and edit paths; exact-head Android/Compose, lint, Debug APK, Room preflight, privacy, legacy JS and workflow checks passed.

#### NATIVE-05 — Dashboard امروز، Planner، Calendar view و Checklist
- **Priority / Status:** P0 / In Progress
- **Description:** جایگزینی placeholderهای Today، Planner و Checklist با جریان‌های Native واقعی متصل به Room Repository؛ نمایش تقویم روزانه/هفتگی و خلاصه اقدام‌های امروز.
- **Dependencies:** NATIVE-02، NATIVE-03 و NATIVE-04 (همه Done).
- **Scope:** داشبورد امروز با تاریخ بر اساس timezone انتخاب‌شده، تعداد کارها/انجام‌شده‌ها و اقدام بعدی؛ CRUD فعالیت‌ها؛ انتخاب روز/هفته؛ وضعیت روزانه هر فعالیت؛ نمایش کارهای تکرارشونده بر اساس weekday mask.
- **Recurrence contract:** بیت‌های repeatDaysMask از دوشنبه تا یکشنبه به‌ترتیب بیت‌های 0 تا 6 هستند. 0 یعنی بدون تکرار؛ 127 یعنی هر هفت روز. اگر تاریخ شروع تعیین شده باشد، تکرار پیش از آن تاریخ نمایش داده نمی‌شود؛ تاریخ شروع صریح مستقل از mask نمایش داده می‌شود.
- **Affected components:** AppNavigation، featureهای Today/Planner/Checklist، PlannerRepository، مدل‌های موجود و تست‌های Domain/Compose. تغییر Schema فقط در صورت نیاز اثبات‌شده و با migration مجاز است.
- **Acceptance criteria:**
  1. Today، Planner و Checklist هیچ placeholder نمایشی یا دکمه بی‌عمل نداشته باشند.
  2. ایجاد، ویرایش و حذف فعالیت از UI به Repository متصل باشد و پس از بازراه‌اندازی باقی بماند.
  3. انتخاب روز و جابه‌جایی هفته، فعالیت‌های یک‌باره و تکرارشونده را مطابق قرارداد recurrence نشان دهد.
  4. وضعیت‌های PLANNED، STARTED، DONE و SKIPPED برای هر task/date ذخیره و بازیابی شوند؛ حذف Task وضعیت‌های وابسته را با FK cascade پاک کند.
  5. داشبورد تعداد و درصد پیشرفت را از داده واقعی محاسبه کند و اقدام بعدی را فقط از فعالیت‌های آینده/فعال انتخاب کند.
  6. timezone از AppSettings استفاده شود؛ تاریخ‌ها بر اساس منطقه زمانی کاربر نمایش داده شوند؛ زمان/نمادهای لاتین LTR باقی بمانند.
  7. همه صفحات RTL، scroll-safe، دارای empty/error/loading state و دسترس‌پذیر با font scaling باشند.
  8. هیچ صفحه‌ای مستقیماً DAO را فراخوانی نکند؛ منطق recurrence و progress با تست واحد پوشش داده شود.
- **Validation:** unit tests برای recurrence/date boundaries/progress/next task؛ Compose UI tests برای CRUD، انتخاب روز، وضعیت Checklist و empty state؛ Room/Repository persistence tests؛ CI دقیق PR با Android unit tests، lint و Debug APK، JS/actionlint.
- **Exclusions:** Alarm/Reminder engine و Sleep/Habit flows در NATIVE-06؛ Trading Planner در NATIVE-09؛ MT5 ingestion در NATIVE-10؛ حذف WebView در NATIVE-14.
- **Risks:** ابهام در قرارداد روزهای هفته و timezone می‌تواند باعث جابه‌جایی کارها شود؛ قرارداد mask در همین تسک ثابت و تست می‌شود. از اضافه‌کردن dependency تقویم یا تغییر Schema غیرضروری خودداری شود.

#### تکمیل جزئیات پذیرش قابلیت‌های وابسته
- **NATIVE-06 Sleep:** فرم ثبت باید ورودی‌های واقعی تاریخ، ساعت خواب و بیداری، محاسبه مدت، اعتبارسنجی عبور از نیمه‌شب، کیفیت/یادداشت اختیاری و عملیات Save/Edit/Delete داشته باشد؛ دکمه نمایشی بدون رفتار پذیرفته نیست.
- **NATIVE-10 MT5 Journal:** یک کنترل واضح فعال‌سازی/غیرفعال‌سازی Journal در Settings، وضعیت دسترسی Notification Listener، توضیح دسترسی و مسیر بازکردن تنظیمات Android لازم است. خاموش‌کردن Listener نباید رویدادهای ذخیره‌شده را حذف کند. پردازش فقط‌خواندنی باقی می‌ماند.



## Handoff — PHASE 29 / NATIVE-01

### وضعیت
- NATIVE-01 — Done؛ ADR در docs/adr/ADR-0001-native-android-architecture.md ثبت شد.
- تصمیم محصول: Native Android مستقل؛ WebView/PWA از مسیر محصول خارج است؛ داده عملیاتی و کاربر فعال وجود ندارد و migration از storage آزمایشی لازم نیست.
- NATIVE-02 — Ready؛ اولین اقدام: افزودن Gradle Wrapper نسخه 8.14.8 با checksum، استفاده از AGP 8.13.0 (سازگار رسمی با KGP 2.3.0)، فعال‌سازی Kotlin 2.3.0 و Compose Compiler Plugin هم‌نسخه، استفاده از Compose BOM 2026.06.01 برای نسخه پایدار Compose 1.11.4، سپس Compose Foundation/Material و Theme/RTL پایه، بدون ایجاد ماژول اضافی.

### شواهد Toolchain
- main: AGP 8.13.0، Gradle 8.13 در CI، JDK 17، compileSdk 35، targetSdk 34، minSdk 26، Java، بدون Kotlin plugin و بدون Gradle Wrapper.
- PR #42: HEAD dedd408e2b0729a8bf6ee27217f6294cafa9334e؛ AGP 8.13.0، Kotlin 2.3.0، Gradle 8.13، JDK 17، compileSdk 36، targetSdk 34، minSdk 26؛ Native Java Views + WebView؛ Compose ندارد.
- PR #42 CI: JS #47655950214 PASS؛ Android/JUnit #47655950183 PASS؛ Web PWA #47655950184 PASS؛ CodeQL #47655950373 PASS. Device QA اجرا نشده است.
- PR #23: فقط workouts.js، تست JS و Plan؛ GitHub mergeable=false؛ کد آن مستقیم وارد Native نمی‌شود.
- PR #55: آخرین HEAD اعتبارسنجی‌شده پیش از این handoff-update برابر 3749054a18bc3c2e72389c84cca6fce4a926d4d8 بود؛ Android Debug run #47662003586 PASS، JavaScript Tests run #47662003646 PASS و CodeQL workflow #47662003577 PASS (Java/Kotlin job #146121419197 و JavaScript job #146121418831). این Commit فقط شواهد نهایی را ثبت می‌کند؛ CI آن باید روی HEAD تازه بررسی شود.

### تصمیم PRها و ریسک‌ها
- PR #42 و #23 تا انتقال انتخابی منطق مستقل به معماری Native ادغام نمی‌شوند.
- targetSdk 34 برای انتشار عمومی جدید کافی نیست؛ targetSdk 36 باید قبل از Release تثبیت و آزموده شود.
- Issue #48 اصلاح کد opt-in و حفظ صف را دارد اما تا QA دستگاه باز است؛ Issueهای #49 تا #52 در تسک‌های Native مرتبط پیگیری شوند.
- Issue #53 مربوط به PWA است و به‌علت Deferred بودن وب، خارج از مسیر محصول باقی می‌ماند.

### اسناد و اعتبارسنجی
- اسناد بررسی/همگام‌شده: PLAN، MASTER_ROADMAP، PROJECT_STATUS، ARCHITECTURE، FEATURES، PRODUCT_SCOPE، DESIGN_SYSTEM، BUILD_AND_TEST، README و README-APK انگلیسی/فارسی و CHANGELOG؛ ADR-0001 اضافه شد.
- اسناد FEATURES و PRODUCT_SCOPE قبلاً با Native Reset هم‌راستا شده‌اند و در این تسک تغییر محتوایی نیاز نداشتند.
- تغییرات این تسک مستنداتی‌اند؛ تست Runtime و Device QA اجرا نشده‌اند. PR CI تازه روی HEAD جدید معیار اعتبارسنجی است.
- Branch: docs/native-android-product-reset؛ آخرین SHA اعتبارسنجی‌شده پیش از این Commit برابر 4fe4a12f43ca11d21b7fffd8bc9579961ec30db7 است. این Commit مستندات FEATURES، PRODUCT_SCOPE، ROADMAP، DESIGN_SYSTEM، PROJECT_STATUS، BUILD_AND_TEST و PLAN را همگام می‌کند؛ CI را روی HEAD جدید بررسی کن، سپس در صورت سبز بودن همه checkها PR #55 را ادغام و CI روی main را بررسی کن.
- نقطه دقیق ادامه: پس از merge شدن PR #55 و تأیید CI روی main، شاخه مستقل NATIVE-02 را از main ایجاد کن؛ ابتدا Gradle Wrapper را اضافه و سپس foundation Compose را بساز.



### Current authoritative handoff — 2026-12-06 (after PR #57/#58/#59 merge)

#### وضعیت مخزن و Git
- Repository: `kian-irani/trader-apk-project`
- Default/canonical branch: `main`
- آخرین main SHA: `999e66e5153d2c03eff5280814b73293725fa243` — `docs: record post-snapshot branch cleanup outcomes`.
- آخرین SHA کد و همگام‌سازی عملیاتی: `5f3acf386899b70026a7c97382febf2996d2d2aa` — `chore: reconcile native status and audit legacy branches`.
- PR #57 با SHA `5f3acf386899b70026a7c97382febf2996d2d2aa`، PR #58 با SHA `733e778164645f028b05ae72cda1c05223e707ed` و PR #59 با SHA `999e66e5153d2c03eff5280814b73293725fa243` با Squash Merge ادغام شدند؛ در snapshot پایان نشست PR بازی وجود ندارد.
- PR #55 نیز ادغام شده؛ PRهای #42 و #23 بسته و بدون Merge هستند و صرفاً مرجع تاریخی/رفتاری محسوب می‌شوند.
- پس از حذف خودکار Branchهای ادغام‌شده PRهای #57، #58 و #59، ۴۱ ref شامل main (۴۰ Branch غیر از main) باقی ماند.
- ممیزی snapshot در SHA `629ce6d88a88f34de746b7aad4b7e522da706492`: هفت Branch با `ahead_by=0` و سی‌وسه Branch ancestry-diverged. فهرست SHAها و تصمیم‌ها در `docs/BRANCH_AUDIT_2026-12-06.md`.
- Workflow حذف خودکار PRهای #57، #58 و #59 در runهای `47667016061`، `47667609021` و `47668855802` PASS شد و Branchهای ادغام‌شده را حذف کرد. پاک‌سازی دستی ۷ شاخه behind-only هنوز اجرا نشده؛ ابزار متصل امکان `workflow_dispatch` ندارد. در صورت نیاز از GitHub Actions روی `main` اجرا شود.
- Branch protection: GitHub مقدار `main.protected=false` برگرداند؛ GIT-05 تا دسترسی Admin مسدود است.
- سیاست قطعی: `main` تنها مرجع رسمی محصول/Release/Recovery؛ Branchهای topic فقط کوتاه‌مدت، PR-only و Squash Merge. هیچ حذف یا Merge انبوهی برای ۳۳ Branch diverged مجاز نیست.

#### تسک‌های تکمیل‌شده
- NATIVE-01 — Done: ممیزی معماری و ADR-0001.
- NATIVE-02 — Done: Gradle Wrapper 8.14.8 با SHA-256 رسمی، Kotlin/Compose 2.3.0، Compose BOM 2026.06.01، Activity Compose 1.13.0، Navigation Compose 2.9.8، SDK 36، NativeMainActivity، RTL theme، شش route و route unit tests.
- GIT-01 — Done: تثبیت سیاست canonical main و Branchهای topic کوتاه‌مدت.
- GIT-02 — Done: ممیزی ۴۰ Branch قدیمی و ثبت inventory.
- PR #55 — Squash Merged؛ Merge SHA `cb712c5d68d7d8b951945dc78cffc2f2f08e028b`.
- PR #57 — Squash Merged؛ Merge SHA `5f3acf386899b70026a7c97382febf2996d2d2aa`.
- PR #58 — Squash Merged؛ Merge SHA `733e778164645f028b05ae72cda1c05223e707ed`.
- PR #59 — Squash Merged؛ Merge SHA `999e66e5153d2c03eff5280814b73293725fa243`.

#### اعتبارسنجی روی SHA دقیق main
- Android Debug + JUnit: run [47668856239](https://github.com/kian-irani/trader-apk-project/actions/runs/47668856239) — PASS.
- JavaScript Tests: run [47668856170](https://github.com/kian-irani/trader-apk-project/actions/runs/47668856170) — PASS.
- CodeQL Java/Kotlin + JavaScript/TypeScript: run [47668856127](https://github.com/kian-irani/trader-apk-project/actions/runs/47668856127) — PASS هر دو Job.
- PR #57 روی head `f15c65592679ae1d32f15c7beb3a2da045091392`: Android run `47666751535` PASS؛ JavaScript run `47666751546` PASS؛ CodeQL run `47666751575` PASS.
- Branch cleanup پس از Merge PRهای #57، #58 و #59: runهای `47667016061`، `47667609021` و `47668855802` PASS.
- تغییرات PR #57 مستنداتی/Workflow بودند؛ Runtime test اضافه یا Device QA انجام نشد. هیچ تست فیزیکی روی Samsung Galaxy A53 یا Emulator ثبت نشده است.

#### تسک‌های باز و ترتیب ادامه
1. NATIVE-04 — In Progress, P0: Domain Model + Room + DataStore + Repository و schema/test foundation؛ تسک بعدی اجرایی.
2. NATIVE-03 — Backlog, P0: Welcome/first-run setup، Settings دائمی، Permission Center و مدیریت دسترسی‌ها؛ وابسته به NATIVE-04.
3. GIT-03 — Ready, P1: بازبینی انتخابی ۳۳ Branch ancestry-diverged و انتقال منطق مستقل به تسک Native؛ بدون Merge کورکورانه Web/PWA/Hybrid.
4. GIT-04 — Ready, P2: اجرای دستی پاک‌سازی فقط برای هفت Branch با ahead=0 و بدون PR باز؛ ابتدا Snapshot تازه از GitHub بگیر.
5. GIT-05 — Blocked, P1: فعال‌سازی Branch protection برای main توسط Admin.
6. NATIVE-05 تا NATIVE-15 طبق جدول Plan و وابستگی‌ها.

#### ریسک‌ها و محدودیت‌ها
- Native Compose shell فعلاً placeholder است؛ Dashboard/Planner/Sleep/Trading و persistence محصول هنوز تکمیل نشده‌اند.
- PR #156 حذف Activity/JavaScript bridge و کلاس‌های legacy را ادغام کرده و asset mirror وب را از APK خارج می‌کند؛ Web/PWA source به‌عنوان مسیر مستقل/legacy در مخزن باقی می‌ماند تا آزمون‌های موجود حفظ شوند. Device smoke QA هنوز باز است.
- یادداشت تاریخی: در زمان نگارش این بخش، Vazirmatn هنوز در Compose bundle نشده بود؛ این مورد بعداً در PR #93 با فونت‌های محلی و مجوز OFL تکمیل شد.
- Native Preview/Release منتشر نشده است؛ Preview فقط پس از تکمیل معیارهای PHASE 29 و از main تأییدشده مجاز است.
- اتصال MT5 در آینده فقط‌خواندنی خواهد بود؛ هیچ عملیات سفارش/پوزیشن مجاز نیست.
- Branch protection و پاک‌سازی دستی قدیمی‌ها هنوز نیازمند اقدام Admin/اجرای دستی‌اند.

#### اسناد بازبینی‌شده و به‌روزشده
- قوانین و فرآیند: `AGENTS.md`، `MASTER_PROJECT_INSTRUCTIONS.md`، `docs/AGENT_OPERATIONS.md`، `.github/skills/README.md`، delivery Skill.
- وضعیت و برنامه: `docs/PLAN.md`، `docs/MASTER_ROADMAP.md`، `docs/PROJECT_STATUS.md`، `docs/FEATURES.md`، `docs/BRANCH_AUDIT_2026-12-06.md`.
- فنی و تحویل: `docs/ARCHITECTURE.md`، `docs/BUILD_AND_TEST.md`، `docs/DESIGN_SYSTEM.md`، READMEهای فارسی/انگلیسی، `CHANGELOG.md` و Workflow پاک‌سازی.
- `PRODUCT_SCOPE.md` و `README-APK.md` بررسی شدند و به‌دلیل عدم تغییر دامنه محصول/روش نصب در این تسک، محتوایشان تغییر نکرد.
- PR #57 تعداد ۱۶ فایل را همگام کرد؛ PR #58 handoff را ثبت کرد؛ PR #59 نتایج پس از Snapshot و پاک‌سازی Branchها را تکمیل کرد.

#### نقطه دقیق ادامه
از آخرین main تأییدشده پس از ادغام این handoff شروع کن؛ یک topic branch کوتاه‌مدت برای NATIVE-04 بساز. ابتدا مدل Domain، value objectها و Repository contracts را بر اساس نیازهای تأییدشده طراحی کن؛ سپس Room Entity/DAO/Database و DataStore را با schema versioning پیاده‌سازی کن. تست‌های CRUD، constraints، transaction و repository را اضافه کن؛ UI و onboarding را وارد این تسک نکن.


## Checkpoint — NATIVE-04 data foundation implementation (2026-12-06)

- **Task:** NATIVE-04 — P0 — In Progress; Domain models, Repository contracts, Room schema/DAO/database, DataStore settings and repository implementations have been added on the topic branch.
- **Branch:** native/native-04-data-layer
- **Base main SHA:** 9440a7642e8a780fc4aa618af88816b88dfb443e
- **Implementation commits:** 8ab18c3e7e34263450ab7bac42359c4d3b316e3e (initial data layer), b1bb6d50062195b12f4c94080c34e0b1d72a9ea5 (Plan checkpoint), 7d18bc28f6ce3c27226ab20160566c0bebf69a50 / a68795a7a3c5034d2f7acdf23d8c18f75bd7bbb6 (technical docs), f29b4234c5fd4d4a647b8355481af614a80156fb (schema artifact CI), d2c54e1a265e370192502f7d61ce0aac29b7c0fb (transactional status), 2b7f925dea30f993ae3a70f086254d36ef98e111 (Room import fix).
- **Changed areas:** root/app Gradle configuration; domain models for app settings, planner/status, sleep, habits/logs and trade records; Room entities/DAOs/database factory; Room repositories; DataStore preferences repository; app data container; Robolectric/Preferences tests.
- **Dependency decisions:** Room 2.8.5 + KSP 2.3.15 + DataStore Preferences 1.3.0. KSP is decoupled from Kotlin version from KSP 2.3.0; selected versions are compatible with the approved Kotlin 2.3.0 / AGP 8.13.0 / Gradle 8.14.8 baseline. See Android Developers Room/KSP and DataStore release notes.
- **Schema:** initial Native schema version 1; Room Gradle Plugin exports JSON under app/schemas. The generated JSON snapshot must be checked in after the first successful CI compilation; no destructive migration or legacy WebView migration is configured.
- **Validation:** first Android build on the initial head failed only on a stale entity-package import in RoomStorage.kt; corrected in commit 2b7f925. On exact head 2b7f925, JavaScript Tests run 47671465639 passed; Android Debug/JUnit run 47671465685 and CodeQL run 47671465733 are still in progress. The previous failed run is not treated as validation. Local container has no network access to clone the repository or resolve Gradle dependencies; CI is the available build environment.
- **PR:** #61 open — https://github.com/kian-irani/trader-apk-project/pull/61; current head 2b7f925dea30f993ae3a70f086254d36ef98e111.
- **Known review points:** verify KSP/Room/DataStore compilation and Robolectric behavior on exact PR SHA; ensure generated schema JSON is committed; inspect any failing task/log before changing code.
- **Next action:** inspect this branch's diff, complete Plan/technical documentation updates, open PR against main, then validate the exact PR head with Android Debug/JUnit, JavaScript and CodeQL.


## Recovery checkpoint — PR #61 validation and compile fix (2026-12-06)

- **Current branch head:** 2b7f925dea30f993ae3a70f086254d36ef98e111.
- **PR:** #61, open against main; do not merge until the exact latest head passes Android Debug/JUnit, JavaScript and CodeQL.
- **First CI finding:** run 47671249072 on older head f29b4234 failed at Kotlin compile because RoomStorage.kt imported a non-existent subpackage ir.trader.journal.data.local.entity while the entities were declared in ir.trader.journal.data.local.
- **Correction:** removed the stale import and committed as 2b7f925dea30f993ae3a70f086254d36ef98e111.
- **Current checks for exact head:** JavaScript run 47671465639 PASS; Android run 47671465685 IN_PROGRESS; CodeQL run 47671465733 IN_PROGRESS. No APK/schema artifact is yet confirmed for this head.
- **Next:** wait for exact-head Android/CodeQL; fix any newly exposed compiler/test issues; download the generated Room schema artifact and commit its JSON snapshot under app/schemas; add repository-level tests if the current suite does not cover mapping; only then mark NATIVE-04 Done and merge PR #61.


## Latest handoff — NATIVE-04 complete / NATIVE-03 ready (2026-12-06)

### Completed task
- **NATIVE-04:** Done and merged through PR #61 (Squash).
- **PR:** https://github.com/kian-irani/trader-apk-project/pull/61
- **PR head:** 3d1b05279396612870b35808765d286d8eeb841c
- **Merge commit / current main:** fb817a050e452a8ff429c9761d0556592be76e08
- **Main CI:** Android Debug + JUnit run 47672351268 PASS; JavaScript Tests run 47672351230 PASS; CodeQL run 47672351232 PASS.
- **PR CI:** Android run 47672007908 PASS; JavaScript run 47672007910 PASS; CodeQL run 47672008134 PASS.
- **Build command:** clean testDebugUnitTest assembleDebug; Gradle 8.14.8; 50 actionable tasks; BUILD SUCCESSFUL.
- **Room schema:** v1 JSON is committed at app/schemas/ir.trader.journal.data.local.TraderDatabase/1.json; generated CI snapshot and checked-in file have identical Git blob SHA d6a158bd3cd8c0a3318d4e0933e9f9ab6aa4ee24.
- **Artifacts:** main APK artifact 15997556913; Room schema artifact 15997023301. Local debug APK SHA-256 99c13cc5615b864fb70d2a4da29dcb0b192fa9873bbc08c31ca86d9aba1aabc5.
- **Implementation:** Room 2.8.5 + KSP 2.3.15 + DataStore Preferences 1.3.0; domain models and repositories for planner/status, sleep, habits/logs and trades; settings persistence; foreign-key cascades; transactional planner status writes; Robolectric/Preferences tests.
- **Limitations:** no device QA has been performed; this is a Debug APK, not a signed release. The Native data layer is ready, but onboarding/settings/permission UI and feature screens remain to be implemented.

### Next actionable task
- **NATIVE-03 — P0 — Ready:** Onboarding, Settings and Permission Center. NATIVE-04 and NATIVE-02 dependencies are satisfied.
- Implement welcome/first-run flow; persistent Settings; timezone/locale/units/module preferences; permission rationale/status/open-system-settings; denied/revoked refresh; opt-in activation of capabilities. Do not request permissions before explaining the reason and receiving explicit consent.
- Keep the existing Navigation/Compose shell; do not reintroduce WebView.
- Start NATIVE-03 on a new short-lived branch from the latest main after this documentation PR is merged. Add UI tests for first-run/returning users, settings persistence and permission states.


---

## SYS-01 — یکپارچه‌سازی CI، رفع ناهماهنگی Release و افزایش پوشش Native (P1)

**وضعیت:** Done — PR #64 merged; exact-head and main CI verified.

### شواهد ریشه‌ای
- PR #63 روی HEAD دقیق خود با موفقیت اعتبارسنجی شد و سپس ادغام شد.
- اجرای main پس از ادغام، Kotlin و KSP را کامپایل کرد اما `testDebugUnitTest` هنگام دریافت `org.robolectric:nativeruntime-dist-compat:1.0.18` از Maven Central با HTTP 429 شکست خورد؛ این خطا ناشی از Rate Limit مخزن بود، نه خطای assertion یا کامپایل.
- Release و Phase Preview از Gradle 8.13 و SDK 35 استفاده می‌کردند، درحالی‌که toolchain مصوب پروژه Wrapper 8.14.8 و SDK 36 است.
- فهرست تست‌ها بین Workflowها کپی شده بود؛ Release شش Suite اجرا می‌کرد و CI/Preview ده Suite.
- CI قبلی Android Lint را اجرا نمی‌کرد.
- پوشش Native روی main دو فایل Kotlin test و ۹ تست داشت؛ Compose UI و androidTest coverage وجود نداشت.

### تغییرات در حال انجام
- [x] افزودن GCS Maven Central mirror قبل از Maven Central با fallback به مخزن اصلی.
- [x] ساخت اسکریپت مشترک `scripts/check-legacy-js-syntax.sh`.
- [x] ساخت اسکریپت مشترک `scripts/test-legacy-js.sh` برای هر ده Suite.
- [x] ساخت `scripts/validate-android-workflows.py` برای enforce کردن Wrapper، SDK، Room preflight و اسکریپت‌های مشترک در همه Android Workflowها.
- [x] همسان‌سازی Release و Preview با Gradle Wrapper 8.14.8 و Android SDK 36.
- [x] افزودن Room schema preflight به Release و Preview.
- [x] غیرفعال‌کردن fail-closed سرویس MtListener در Manifest تا زمان تکمیل opt-in Native و تست ایستای Manifest برای این شرط.
- [x] افزودن `lintDebug` به CI اصلی.
- [x] افزودن تست‌های invariant برای AppSettings، PlannerTask، SleepRecord، Habit، HabitLog و TradeRecord؛ شامل ZoneId معتبر و SL/TP جهت‌دار برای BUY/SELL.
- [x] ثبت ممیزی ریشه‌ای در `docs/QUALITY_AUDIT_2026-12-06.md`.
- [x] پاس‌شدن actionlint، ده Suite JS، Room preflight، Android lint، تست‌های Domain و Debug APK روی HEAD دقیق PR.
- [x] ادغام و تأیید اجرای main پس از ادغام (PR #64; main CI run 47678364596 and CodeQL run 47678364615 succeeded).

### معیار پذیرش
1. همه مسیرهای CI/Release/Preview از اسکریپت تست مشترک و فهرست یکسان Suiteها استفاده کنند.
2. validator ایستا، drift نسخه Gradle/SDK و حذف Room preflight را در PR رد کند.
3. همه Buildهای Android از Wrapper ثبت‌شده و SDK 36 استفاده کنند.
4. CI اصلی Android Lint را همراه Unit Test و APK Build اجرا کند.
5. Room schema قبل از Gradle/KSP اعتبارسنجی شود.
6. تست‌های جدید Domain روی exact head سبز باشند.
7. خطای 429 با مسیر mirror به‌صورت عملی در CI بررسی شود؛ افزودن mirror به‌تنهایی اثبات رفع مشکل نیست.
8. سرویس MT5 تا زمان تکمیل opt-in صریح و کنترل صف، در Manifest غیرفعال بماند و تست Native Safety این شرط را enforce کند.
7. PR و main پس از merge روی SHA دقیق سبز باشند.

### تسک‌های بعدی ممیزی
- **SYS-02 — P1:** افزایش تست Native شامل Repository/Room، Compose UI و permission states؛ معیار Done فقط پس از ایجاد صفحه‌های واقعی است.
- **NATIVE-03 — P0:** Welcome/Onboarding، Settings پایدار و Permission Center؛ اتصال واقعی DataStore/Container به UI و opt-in صریح.
- **MT5-01 — P0:** حفظ صف اعلان، idempotency، بررسی رویداد مبهم و جلوگیری از فعال‌سازی خودکار بدون رضایت.
- **GIT-05 — P1 / Needs-User:** Branch protection برای main؛ اقدام مالک مخزن با Admin.
- **GIT-03/GIT-04 — P2:** ممیزی و پاک‌سازی انتخابی Branchهای قدیمی؛ حذف انبوه ممنوع.

## Latest handoff — SYS-01 systemic quality guardrails

- **Status:** Complete; [PR #64](https://github.com/kian-irani/trader-apk-project/pull/64) is merged.
- **Delivered:** GCS Maven Central mirror with Maven Central fallback; explicit Robolectric runtime mirror configuration; shared legacy JavaScript syntax/regression scripts; Android workflow drift validator; aligned Gradle Wrapper/SDK across CI, Release and Preview; Room schema preflight; Android lint gate; Domain invariant tests; Native privacy/backup guardrails; MT5 listener disabled fail-closed.
- **Exact-head evidence:** PR CI passed the Room and Native safety preflights, Android unit tests, Android lint, Debug APK, legacy JavaScript suites, workflow consistency validation and actionlint.
- **Main evidence:** post-merge main CI passed both Android/Room and legacy JS/workflow-lint jobs. CodeQL validation was also completed successfully.
- **Remaining owner action:** enable main branch protection and require the PR CI check. The connected integration lacks GitHub Administration permission.
- **Next milestone:** NATIVE-03 onboarding/settings/permissions; implementation and exact-head CI are complete on PR #66, with merge/main verification pending.


## Latest handoff — NATIVE-03 onboarding/settings/permissions

- **Status:** Done; [PR #66](https://github.com/kian-irani/trader-apk-project/pull/66) merged to main.
- **Delivered:** first-run onboarding; DataStore-backed settings for timezone, locale preference, units, theme, primary symbol, broker UTC offset and modules; explicit notification permission request/status refresh; theme application; MT5 consent preference kept separate from service activation.
- **Root cause corrected:** initial Compose UI tests used index-based field selection and clicked off-screen save controls. Stable semantics tags and explicit scroll-to-action fixed the tests without weakening assertions.
- **Validation:** exact-head PR CI and post-merge main CI passed Room preflight, Native privacy guardrails, Android unit/Compose tests, Android lint, Debug APK, legacy JS regression, workflow consistency, actionlint and CodeQL.
- **Safety boundary:** NotificationListener remains disabled in the Manifest. Persisting MT5 consent does not activate ingestion; queue review/retention, service-side consent enforcement and pipeline tests remain prerequisites.
- **Limitations:** no physical-device QA; Debug APK is not a signed production release; other Native destinations remain placeholders.
- **Next milestone:** NATIVE-05 — Today dashboard, Planner, Calendar view and Checklist.



## Latest handoff — NATIVE-05 dashboard, planner, calendar and checklist (2026-12-06)

- **Milestone:** NATIVE-05 — P0 — implementation and code-head validation complete; merge/main verification pending.
- **Predecessor:** NATIVE-03 merged through PR #66 at main SHA `44d74191d0a5624d5202380b8b1ee1a933bdd4d0`; post-merge Android/Room CI run 47683957212 and CodeQL run 47683957203 passed.
- **Branch / PR:** `native/native-05-dashboard-planner`, [PR #68](https://github.com/kian-irani/trader-apk-project/pull/68), against main.
- **Code head validated:** `e3c6ef63d70c9219d5c6a52123c8951f2cdac9c8`.
- **Delivered:** Native Compose Today dashboard with daily progress and next-action selection; Planner with create/edit/delete, date/week/month selection, optional time/duration/priority and weekly recurrence; Checklist with per-task/per-day PLANNED/STARTED/DONE/SKIPPED state; shared domain scheduling functions with recurrence-mask and start-date rules.
- **Persistence:** uses existing `PlannerRepository` and Room v1 `PlannerTask`/`DailyTaskStatus`; no schema migration, new runtime dependency, network access or broker functionality.
- **Tests:** Domain tests cover recurrence masks, start-date boundaries, one-off/disabled tasks, day summaries, progress and next-action ordering. Compose tests cover task create/edit/delete, week navigation, checklist status and Today progress.
- **CI evidence:** PR workflow run 47685873245 PASS on the exact code head: Android unit/Compose tests, `lintDebug`, `assembleDebug`, Room schema preflight, Native privacy guardrails, legacy JavaScript regression, workflow consistency validation and actionlint. Artifacts: Android Unit Test Report 16002268785; Android Lint Report 16001839759; Debug APK 16002248893.
- **Root cause/fix:** first PR CI had 1 failing Compose test out of 33 because the expected Checklist semantics tag differed from the UI tag. The tag was corrected; the rerun passed. This was a test-selector mismatch, not a production persistence/scheduling failure.
- **Duplicate branch handling:** PR #67 was closed as superseded by PR #68 without merging. Its branch remains preserved for audit/recovery; no branch deletion was performed.
- **Limitations:** no physical-device QA or signed release is claimed. Trading and Reports remain assigned to NATIVE-09/NATIVE-12; sleep/habits/reminders remain NATIVE-06.
- **Next action:** validate the documentation-inclusive PR #68 head; inspect any failing step/log and fix root cause. Merge only after all required checks pass; then verify main CI and update this handoff with merge SHA and artifact evidence. Physical-device RTL, scrolling, accessibility and persistence QA remains Needs-User.

## Latest handoff — NATIVE-06 merged / next milestone NATIVE-07 (2026-12-07)

- **NATIVE-05:** PR #68 merged; native Today dashboard, Planner, Calendar navigation and Checklist are integrated.
- **NATIVE-06:** PR #69 merged to main after exact-head CI passed. Sleep, Habits and Reminders are implemented as Native functionality.
- **Sleep:** Health Connect client 1.1.0; read-only READ_SLEEP consent; last-30-day import; source record IDs deduplicate local Room records; no manual sleep-entry form; permission state is refreshed on resume and rechecked before reads. A dedicated Health Connect permission rationale/usage activity explains local-only handling.
- **Habits:** Native create/edit, configurable unit/target, per-day progress, archive/reactivation and date-scoped Room query. Existing Room v1 schema is reused.
- **Reminders:** timezone-aware weekly recurrence; DataStore persistence; daily Done/Skipped history; AlarmManager exact delivery only when OS special access exists, otherwise inexact allow-while-idle fallback; Done/Skip/Snooze-10-minutes notification actions; reboot, package-replacement, clock and timezone rescheduling; reconciliation on app startup and CRUD changes.
- **Safety:** no INTERNET permission or cloud sync added; no restricted USE_EXACT_ALARM declaration; legacy SharedPreferences `Alarms.java` is not reused; MT5 NotificationListener remains disabled fail-closed.
- **Tests:** exact-head PR CI passed Android unit/Compose tests, Android lint, Debug APK assembly, Room schema preflight, Native privacy guards, legacy JS regression, workflow consistency and actionlint. Added tests cover Health Connect-only sleep UI, habit progress, reminder creation, date-scoped habit logs, DataStore reminder persistence and recurrence rules.
- **Post-merge verification:** main CI passed after rerun on the latest main documentation commit; both CodeQL analyses passed.
- **Device QA / owner actions:** Health Connect provider/permission flow and revocation, actual notification delivery, Doze timing, reboot recovery, RTL, scrolling, accessibility and persistence must still be verified on the physical Android phone. Configure a public privacy policy URL in Play Console before production Health Connect release. Main branch protection remains owner action.
- **Next milestone:** NATIVE-07 — Fitness, water/nutrition and Study/Focus. Keep legacy WebView as reference only; no new product feature work there.


## Latest handoff — NATIVE-06 complete / NATIVE-07 in progress (2026-12-07)

- **NATIVE-06:** PR #69 merged. Exact-head Android/Compose tests, Android lint, Debug APK, Room schema preflight, Native privacy guards and legacy JS/workflow lint passed. Post-merge main CI and both CodeQL analyses passed. Physical-device QA remains owner action.
- **NATIVE-07 branch:** `native/native-07-fitness-focus`, based on latest verified main.
- **Scope:** Native workout planning/session history; optional daily hydration and nutrition entries; study/focus sessions and history. No coaching, medical claims or inferred nutrition targets.
- **Architecture gate:** existing Room schema is v1. Before adding structured tables, design a reviewed v2 migration and explicit backup/restore format coverage. Never hand-edit Room schema JSON; generate it from Room and verify migration preserves every v1 table/row.
- **Proposed data:** workout plan/session with exercise/duration/notes; hydration amount with unit normalization; optional nutrition entries with nullable calories/macros; focus session with subject, start/end/duration and interruption count. Store timestamps UTC and display in configured timezone.
- **Acceptance:** CRUD and date-range history; metric/imperial conversion only when unit is explicit; optional nutrition fields remain nullable; no invented targets or health recommendations; Persian RTL and accessibility; offline persistence; unit, DAO, migration, backup/restore and Compose tests.
- **Next exact action:** inspect current backup/export architecture and Room migration test harness; design schema v2 plus backup compatibility before writing UI.


## Latest handoff — NATIVE-07 wellness completed / NATIVE-08 next (2026-12-07)

- **NATIVE-07:** implementation complete in PR #73; PR #71 already merged. Scope includes Native workout plan/session/set management, hydration logging/editing, optional nutrition entries, focus sessions/history, Room v2, v1→v2 migration and Wellness Backup codec.
- **Safety/UX:** destructive actions for workout plans, workout sessions/sets, focus sessions, hydration and nutrition require confirmation. Editing hydration/nutrition preserves record identity and original timestamps. Nutrition values remain optional; no target or value is inferred.
- **Validation:** PR #73 exact-head CI passed Android unit/Compose tests, Android lint, Debug APK, Room schema preflight, Native privacy guardrails, legacy JS regression, workflow consistency and actionlint. No physical-device QA is claimed.
- **Remaining PHASE 07/08/09 items:** workout-specific reminders, advanced hydration charts/targets, study library/Pomodoro, and physical-device QA remain open; they are not prerequisites for the NATIVE-07 session/foundation scope.
- **NATIVE-08:** PR #72 is a draft with an exact-head CI pass on its earlier main base. It must be reviewed/rebased or recreated from post-NATIVE-07 main and all required checks rerun before merge.
- **Next exact action:** merge PR #73 after documentation-inclusive checks pass; verify post-merge main CI and CodeQL; publish an explicitly unsigned Native wellness preview with limitations; then rebase NATIVE-08.


---

## Authoritative snapshot — 2026-12-07 (supersedes older handoffs below)

- **Verified main:** `d3e9db5c50589deeba93f6abf904a8c35d70040f`.
- **NATIVE-01 through NATIVE-09:** integrated. NATIVE-09 is PR #75, merged; manual Native trade journal CRUD, trading checklist and R metrics are present.
- **Post-merge validation:** CI run [47815404603](https://github.com/kian-irani/trader-apk-project/actions/runs/47815404603) PASS; CodeQL run [47815404631](https://github.com/kian-irani/trader-apk-project/actions/runs/47815404631) PASS, both on this main commit.
- **Next milestone:** NATIVE-10 — read-only, opt-in MT5 notification pipeline. Do not activate the existing listener until consent enforcement, parser tests, durable/idempotent queue and review UX are complete.
- **Remaining:** NATIVE-10 physical-device consent QA; NATIVE-11 migration/device acceptance; NATIVE-12 account/currency normalization; NATIVE-13 full accessibility/performance/device QA; NATIVE-14 device smoke QA; NATIVE-15 Native RC.
- **Release truth:** no Native public preview, production-signed APK or physical-device QA is currently verified. Existing old Releases are legacy Hybrid previews.
- **Safety:** monetary position sizing remains disabled until valid account balance and instrument contract metadata are explicitly supplied. No broker credentials or order execution.

Older checkpoint/handoff entries in this file are retained as historical audit records. Where they conflict with this snapshot, this snapshot and the latest verified GitHub evidence take precedence.

### REPO-PRESENTATION-01 — bilingual repository presentation and support page

- [x] Rebuild the English and Persian README around the current Native product and clearly separate shipped functionality from future milestones.
- [x] Align the project status, next milestone, release caveats, architecture and safety boundaries with current main and CI evidence.
- [x] Expand the support page with the public TRON TRC20 address and verified social/contact links; explain optionality and irreversible-transfer precautions.
- [x] Synchronize the current status document and changelog with NATIVE-09 merge evidence.
- [ ] Review Markdown, relative links, language parity and rendered appearance in the pull request; merge only after required checks pass.
- **Branch:** `docs/repository-presentation-refresh`.
- **Scope:** README.md, README.fa.md, DONATE.md, docs/STATUS.md, docs/PROJECT_STATUS.md, docs/FEATURES.md, docs/ARCHITECTURE.md, docs/BUILD_AND_TEST.md, docs/PLAN.md, docs/MASTER_ROADMAP.md, CHANGELOG.md, docs/REPOSITORY_PROFILE.md and docs/brand/social-preview.svg.
- **Next after merge:** NATIVE-10 from the latest main.


## Latest handoff — repository launch presence overhaul

- **Branch:** `docs/polish-overhaul`, based on the verified NATIVE-09 main state and the previous repository-presentation draft.
- **Scope:** bilingual README and visible TRON TRC20 donation section; brand identity; original SVG artwork; vector UI previews; documentation index and user/developer guides; static bilingual Pages site; privacy/terms; issue/discussion/store/profile drafts; release-preview and link-check automation.
- **Truth boundary:** Native Android remains the only implemented app target. Desktop client is not implemented. Historical Releases remain Hybrid/WebView previews. MT5 listener remains disabled. No public Native APK, physical-device QA or production signing is claimed.
- **Validation required on final PR head:** run link-check, actionlint/workflow consistency, CI and CodeQL. Inspect the Pages workflow; verify it copies shared SVG assets into the deploy artifact. Browser/device rendering and Lighthouse have not yet been executed in this session.
- **Owner actions:** enable GitHub Pages with GitHub Actions, enable Discussions, apply repository description/topics/homepage after deployment, upload a PNG/JPG export of `assets/social-preview.svg`, and publish the additive profile README snippet in `docs/PROFILE-README-SNIPPET.md`.
- **Next step after merge:** verify main CI and Pages deployment; continue NATIVE-10 from latest verified main.


## UX redesign workstream — owner-approved master brief (2026-12-07)

This workstream is scheduled before NATIVE-10…15 by explicit owner direction. Existing NATIVE milestone definitions and acceptance criteria remain unchanged; their execution is rescheduled behind UX-00…UX-07. Source and exact-head CI remain the evidence for completion.

- [x] **UX-00 — Audit, foundations, fonts, screenshot capture and quality gates (P0), partial delivery merged in PRs #91/#92/#93/#95/#96/#97:** source audit P1–P16; SplashScreen + Material 3 DayNight; localized launcher label; API-26-safe system bars; root/docs cleanup; local licensed Vazirmatn/Inter; in-app font attribution; Roborazzi/Robolectric Compose capture; HardcodedText Lint error; Native architecture boundary validator; protected broadcast action allowlist. Remaining acceptance: commit golden PNG baselines and enable diff verification; final visual QA.
- [ ] **UX-01 — Design system + UI Gallery (P0; partial implementation in PR #169):** Expanded Light/Dark/AMOLED semantic roles, WCAG contrast, full Vazirmatn typography roles, shape/spacing/motion tokens, shared Compose components and internal gallery. PR #169 merged after exact-head Android CI, CodeQL, dependency, docs and artwork checks passed; Roborazzi onboarding baseline was regenerated and post-commit verified. Feature-wide theme migration/visual QA remain.
- [x] **UX-01.3 — Shared spacing token adoption (P2; PRs #174 and #177 merged):** Moved repeated layout gaps and content insets to the shared `TraderSpacing` tokens in Planner, Life, Personal, Wellness, Trading, Dashboard timeline, Onboarding/Settings and Reports while preserving exact dp values. PR #174 and PR #177 exact-head Android/Room, JS/workflow lint, both CodeQL languages, dependency review, documentation links and artwork checks passed. Broader theme/visual review and physical-device/TalkBack QA remain under parent UX-01/UX-07.
- [ ] **UX-02 — Module registry + native Settings (P0; PARTIAL, PRs #170/#175/#176 integrated):** bilingual Persian/English search, ZWNJ/whitespace normalization, filtered groups and no-result state; Registry-backed DataStore defaults/dependency validation; searchable nine-module picker; generated Navigation, Today, Life/Wellness and Reports visibility; hide-not-delete semantics. Remaining acceptance: instant DataStore application and permission-attention state.
- [x] **UX-02.1 — Registry-backed module persistence (P1; PR #175 merged as `edcd0a9a901c43f7c62f4ed0bc8266c2516e32a7`):** `AppModuleRegistry.defaults` is the single source for `AppSettings` and DataStore defaults; prerequisite resolution and unknown-ID rejection happen before preference writes. Repository tests cover default parity, dependency expansion and all-or-nothing rejection. Exact-head Android/Room, JS/workflow lint, CodeQL, Dependency Review, docs and artwork checks passed.
- [x] **UX-02.2 — Registry-driven module picker (P1; PR #176 merged as `2a3c132d2d986552a0a4714ef730de8f3f2897a4`):** Replaced the three fixed Settings switches with a searchable category-grouped picker for all nine registered modules. Enabling resolves prerequisites; disabling hides dependent Navigation routes, Today entry points, Life/Wellness tabs and Reports sections/metrics while retaining records. Today and Settings remain available to re-enable modules. Compose/unit coverage verifies dependencies, route/tab visibility, Reports filtering, search and data-preservation messaging. Exact-head Android/Room, lint/Debug APK, both CodeQL languages, Dependency Review, docs and artwork checks passed. Instant DataStore application and permission-attention UX remain under parent UX-02.
- [ ] **UX-03 — Splash/onboarding/permissions/MT helper (P1):** skippable visual onboarding, auto-detected defaults, consent explanations and fail-closed MT helper.
- [ ] **UX-04 — Dashboard/navigation (P1):** generated navigation and reorderable bento dashboard from enabled modules.
- [ ] **UX-05 — Trade entry/Journal/Analytics UI (P1):** picker/keypad-driven trade entry, journal cards and accessible visual analytics.
- [ ] **UX-06 — Planner and lifestyle modules (P1):** 24-hour ring/timeline and polished routines, habits, health, sport and study flows.
- [ ] **UX-07 — Accessibility/RTL/performance/visual QA (P1; Planner/Today slice merged in PR #171):** automated RTL and large-font reachability checks integrated; full bilingual bidi matrix, TalkBack manual acceptance, reduced motion, performance profiling, representative device renders and README replacement remain.
- [ ] **NATIVE-10…NATIVE-15:** retain existing acceptance criteria; resume after UX work, with P3/P4/P9/P14 and unified backup safety gates before any public Native preview.

### UX-00 checkpoint

- [x] Verify repository facts against main source and current GitHub state.
- [x] Add source-based UX debt audit and record P1…P16 review findings.
- [x] Replace legacy launcher theme with SplashScreen + Material 3 DayNight and edge-to-edge setup.
- [x] Localize launcher app label in English and Persian.
- [x] Bundle Vazirmatn + Inter font binaries and full OFL license texts — PR #93 merged; Compose typography and Settings attribution included.
- [x] Add JVM Compose screenshot capture infrastructure and two rendered PNG review artifacts — PR #95 merged; run 47863309858 passed.
- [ ] Commit reviewed golden PNG baselines and enable deterministic pixel-diff verification in CI.
- [x] Promote Android Lint `HardcodedText` to error; latest pre-change lint report had no findings.
- [x] Add Native package dependency-boundary validator and run it from shared Android workflow validation.
- [x] Exact-head PR #91 CI passed (Android Debug + Room, legacy JS/workflow lint, documentation links, artwork export, Dependency Review, CodeQL Java/Kotlin and JavaScript/TypeScript); PR #91 squash-merged to main as `a4d98aa24d92b9c161899fbe97a605711dfce32f`.
- [x] Verify post-merge Android CI, CodeQL and Documentation Link Check on main after PR #92: runs 47857362835, 47857362839 and 47857362986 all passed. No preview until all safety gates pass.



## Latest checkpoint — UX-00 golden baselines (2026-12-07)

- Last integrated implementation SHA: `eed383536924105e950590601306472203516675` (PR #101).
- Two Roborazzi golden PNGs are committed: Persian onboarding/light and Settings/dark.
- Dedicated workflow [47869379834](https://github.com/kian-irani/trader-apk-project/actions/runs/47869379834) successfully recorded the PNGs, committed them, and ran post-commit verification.
- Android CI, build and preview workflows now pass `-Proborazzi.test.verify=true` to unit tests; the shared workflow validator requires this flag.
- PR #101 exact-head Android CI, CodeQL, docs links, Dependency Review and artwork export all passed.
- Post-merge Android CI [47871246836](https://github.com/kian-irani/trader-apk-project/actions/runs/47871246836) and CodeQL [47871246826](https://github.com/kian-irani/trader-apk-project/actions/runs/47871246826) on main SHA `eed383536924105e950590601306472203516675` both passed.
- Remaining UX-00 work: final visual QA; then start UX-01. Keep PR #90/MT5 listener disabled until consent and review/edit/discard privacy gates pass.


## UX-02 parallel implementation checkpoint — 2026-12-07

### UX02-01 — Typed module registry and dependency semantics | P0
- [x] Add a domain-only registry of supported module IDs, categories, defaults and dependencies; localized labels remain in the UI layer.
- [x] Add deterministic dependency closure when enabling a module.
- [x] Add dependent-module hiding when disabling a prerequisite; persisted feature data is never deleted.
- [x] Add unit tests for defaults, transitive dependency resolution, dependent hiding, independent modules and unknown-ID rejection.
- [x] Integrate the registry into onboarding/Settings and generated navigation; completed by PRs #175 and #176. Instant DataStore apply and permission-attention UX remain separate parent UX-02 acceptance items.
- [ ] Validate exact-head Android CI, lint, Debug APK, architecture, CodeQL, documentation and dependency checks before merge.


## UX-01 consolidated execution checkpoint — 2026-12-07

### UX01-01 — Semantic palettes + persisted AMOLED mode | P0
- [x] Add semantic Material 3 Light, Dark and AMOLED palettes with compatibility aliases for existing Native screens.
- [x] Add true-black AMOLED background/surface tokens and WCAG AA contrast tests for foreground/background role pairs.
- [x] Extend validated AppSettings theme mode and localized Settings selection; preserve DataStore persistence path and system/light/dark behavior.
- [x] Add domain validation and Compose Settings persistence regression coverage.
- [x] Regenerate and verify the Settings/AMOLED Roborazzi baseline on the consolidated implementation head — dedicated workflow 47876450787 passed render, commit and post-commit pixel-diff verification.
- [ ] Exact-head CI, lint, Debug APK, architecture, CodeQL, documentation and dependency checks; merge only after all required checks pass.

**Failure analysis:** the first PR #103 Android CI failed only at `NativeScreenshotsTest.settingsPersianDark` with `AssertionError at RoborazziOptions.kt:331`; 84 tests ran, 1 failed. The failure is a stale screenshot baseline after the Settings theme selection changed the rendered screen. The dedicated record/commit/verify workflow [47876450787](https://github.com/kian-irani/trader-apk-project/actions/runs/47876450787) succeeded on the consolidated implementation head; generated baseline is included in this PR. Exact-head full CI remains required. No tests were disabled or weakened.

**Consolidation decision:** PR #100 contains semantic palette/contrast work; PR #103 contains persisted AMOLED Settings work. Their overlapping `Theme.kt` changes are being combined into one coherent UX01-01 delivery to avoid competing theme implementations.


## UX-03 parallel implementation checkpoint — 2026-12-07

### UX03-01 — Skippable onboarding and optional permission page | P0
- [x] Add an explicit skip action that marks onboarding complete while preserving the existing default settings and enabled modules.
- [x] Add an optional permission page within onboarding; users can return to setup without granting anything.
- [x] Show notification and exact-alarm permission status, refresh status on resume, and request/open system settings only after an explicit user action. No permission dialog or Settings intent is launched during initial composition.
- [x] Keep MT5 notification access visibly fail-closed; no listener is registered or permission requested.
- [x] Add regression tests for skip behavior and the optional permission flow.
- [ ] Validate exact-head Android unit tests, Lint, Debug APK, architecture, CodeQL, documentation and dependency checks.
- [ ] Follow-up: add Health Connect read-only status/consent flow after reviewing current sleep-sync implementation and permissions API.

**Branching:** this UX-03 branch is stacked on the UX-01 consolidated theme branch to avoid parallel edits to `OnboardingSettingsScreens.kt`; merge UX-01 first, then retarget UX-03 to main.

## Consolidated integration checkpoint — 2026-12-07

- [x] UX-05 trade-entry numeric formatting and screen regression coverage imported from reviewed PR #107.
- [x] UX-04/UX-06/UX-07 dashboard progress ring, daily timeline and accessibility semantics imported from reviewed PR #112.
- [x] NATIVE-12 deterministic trade analytics and unit tests imported from reviewed PR #113.
- [x] Preserve AppModuleRegistry and its tests from main; obsolete stacked-branch deletions intentionally excluded.
- [ ] Exact-head Android unit tests, lint, Debug APK, Room schema, architecture, CodeQL, dependency and documentation checks.
- [ ] Review combined UX and analytics behavior before merging to main.

**Integration note:** individually green PRs were transplanted onto current main after module registry recovery. Source/test changes are retained; stale registry deletions and stale plan snapshots are excluded.

## NATIVE-10 / NATIVE-11 integration checkpoint — 2026-12-07

- [x] Import conservative MT5 notification parser and durable inbox repository from reviewed PR #108 / #114.
- [x] Import encrypted backup foundation and encryption tests from reviewed PR #114.
- [x] Preserve Room schema snapshots 3 and 4, migration tests and schema recording workflow.
- [x] Retain the corrected Room schema validator diagnostic; do not hand-edit generated schema JSON.
- [ ] Validate the combined UX + Native implementation on this exact head before merge.
- [ ] Keep MT5 listener disabled/fail-closed until explicit consent, redaction, retention, deduplication and delete controls are complete.



## ENG-01 — به‌روزرسانی دستورالعمل‌های مهندسی و مدیریت خطا | P0

- [x] ثبت پروتکل ریشه‌یابی خطا در AGENTS، Skill، Agent Operations، Master Project Instructions و Build/Test.
- [x] الزام ثبت SHA/Run/Job/Step و نخستین خطای علّی؛ تفکیک خطای اصلی از خطاهای زنجیره‌ای و طبقه‌بندی کد/تست/Schema/Toolchain/زیرساخت.
- [x] تعریف اصلاح ریشه‌ای همراه Regression Test؛ منع خاموش‌کردن تست، تضعیف Assertion، دستکاری دستی Room schema، پاک‌سازی کورکورانه Cache و Retry بی‌دلیل.
- [x] تعریف اجرای موازی بر پایه مالکیت فایل، جلوگیری از ویرایش هم‌زمان فایل مشترک، Integration از آخرین main و بررسی دقیق فایل‌های حذف/اضافه/تغییر.
- [x] تعریف اعتبارسنجی حداقلی مبتنی بر ریسک و الزام اجرای Gateهای PR روی آخرین SHA.
- [x] بازخوانی فایل‌های Commit‌شده و تطبیق وضعیت شاخه/PR؛ بررسی ساختار Markdown در فایل‌های تغییرکرده.
- [ ] تأیید Documentation Link Check و سایر Checkهای لازم روی head نهایی PR #116.
- **محدوده:** مستندات اجرایی؛ بدون تغییر کد برنامه یا ادعای اجرای Android Build.


## Post-merge handoff — 2026-12-07 22:02 Asia/Tehran

### Verified integration
- PR [#116](https://github.com/kian-irani/trader-apk-project/pull/116) merged by squash into main.
- Merge commit / current main at checkpoint: `76d97a16c0035c2b0c9f49699099a7b259f00b87`.
- PR exact head: `314cef6a527b09c6ad4d7563ad7063d5088703ce`; exact-head Android Debug + Room, Legacy JS regression/workflow lint, CodeQL, Dependency Review and docs link checks passed.
- Integrated feature paths include dashboard progress/timeline, planner semantics, trade-entry formatting, deterministic analytics, MT5 parser/inbox foundation, backup encryption foundation, Room schema versions 3/4 and migration tests.
- Main post-merge CI run `47892383965`, CodeQL run `47892384189`, docs link run `47892384014` were still in progress at last observation on the exact merge SHA. These are pending, not PASS.

### Acceptance state — do not overstate
- UX-02 registry core and UX-03 skippable onboarding are integrated.
- UX-04…UX-07 implementation slices and NATIVE-12 deterministic analytics are integrated by #116; reconcile each roadmap acceptance item with source/tests before marking the entire workstream complete.
- UX-00 final visual QA and UX-01 design-system/gallery completion remain open until their full acceptance is verified.
- NATIVE-10 parser/inbox foundation is integrated, but listener opt-in/lifecycle/revocation, privacy, dedupe and review/edit/delete gates remain before enabling notification access.
- NATIVE-11 backup encryption foundation is integrated, but complete versioned unified Room + DataStore backup/restore, validation, dry-run, rollback and migration coverage remain.
- NATIVE-13 security/accessibility/performance/device QA, NATIVE-14 WebView retirement after feature parity, and NATIVE-15 release candidate remain open.
- `v0.7.0-preview.2` is an earlier unsigned Debug test artifact; no production signing, Play Store release or physical-device QA is claimed.

### Next tasks
1. Inspect the final outcome of main CI/CodeQL/docs checks on SHA `76d97a16c0035c2b0c9f49699099a7b259f00b87`. For any failure, capture run/job/step and first causal exception, classify it and add a regression guard before retrying.
2. Resume the first incomplete UX-00/UX-01 acceptance item; avoid duplicating merged UX-02/03/04…07 functionality.
3. Complete NATIVE-10 safety lifecycle and NATIVE-11 unified backup/restore in separate branches with disjoint ownership; schema, manifest, app container, settings and navigation changes must be serialized.
4. Execute NATIVE-13 risk-based quality audits and NATIVE-14 parity/retirement audit independently where paths do not overlap.
5. Keep NATIVE-15 blocked until all preceding acceptance, exact-head gates, post-merge main checks and physical-device QA are complete.

### Integration protocol
- Every topic branch must start from latest verified main. Reuse an existing branch only after reviewing its exact file diff and unique commits.
- Parallelize inspection and isolated feature work, not shared file writes. One integrator reconciles only intended paths on latest main.
- Compare complete added/modified/deleted path lists before merge. Never transplant stale full trees, Room snapshots or Plan/status copies.
- No queued, cancelled, skipped, stale-SHA or still-running check counts as PASS. Any new commit invalidates previous exact-head check evidence.


## Latest execution handoff — 2026-12-07

- Completed: NATIVE-11 Wellness export consistency improvement (PR #119 merged). Full-app Room + DataStore backup/restore is still open.
- Completed: PR #120 localized daily-progress semantics/range accessibility assertions and PR #160 static security/runtime checks plus large-font Settings regression. Remaining: full TalkBack/RTL, broad-screen and performance/device QA.
- Next parallel work: continue NATIVE-10 consent/revocation/review lifecycle and NATIVE-13 accessibility/security audits on separate branches with disjoint paths. Keep Manifest, Room schema, app container, settings and navigation changes serialized.
- Never enable `MtListener` before complete explicit opt-in, permission lifecycle/revocation, structured parsing, deduplication, redaction/retention and review/edit/delete UX.


## Current session handoff — 2026-12-07 23:27 Asia/Tehran

- Main: `454839e6b60556f60fa87f9de412a1465a63c912` (PR #121 merged).
- Main CI / CodeQL / documentation link check: PASS on exact main SHA (runs 47899330790 / 47899330887 / 47899330768).
- PR #120 exact head `c7da1c9908902f3320c9ae0186eb3f44a53dd3f6`: checks queued; no merge until exact-head required checks pass.
- PR #123 exact head `bb2c222ae30ad05c90276eb9c487029d62856bcb`: pending-only MT5 inbox edit/review implementation; latest Actions attempts include startup_failure with no jobs/check-runs. Treat as infrastructure/startup, not Kotlin failure. Confirm current-head CI before merge.
- NATIVE-10: repository-level pending-only transitions are in PR #123; consent/revocation, listener lifecycle, privacy/redaction/retention, dedupe and user-facing review/edit/delete acceptance remain open. Listener stays disabled.
- NATIVE-11: unified Room + DataStore backup/restore remains open beyond encrypted foundation and Wellness export consistency.
- Next: (1) resolve/check Actions startup state for #123 and queued checks for #120; (2) continue disjoint NATIVE-10 lifecycle and NATIVE-11 restore work; (3) continue NATIVE-13 audit; (4) keep shared manifest/schema/app-container/settings/navigation writes serialized.

## NATIVE-10-EDIT-01 — Pending inbox review/edit state transitions

- [ ] **Priority: P1 — implement and validate repository-level correction/review operations.** Only a PENDING inbox row may be edited or transitioned to REVIEWED; repeated actions and edits to non-pending rows must return false without changing data.
- **Acceptance:** (1) DAO updates are conditional on reviewState = 'PENDING'; (2) edited fields are validated for ticket identifiers, symbol, side, finite positive volume/price, timestamp, SL/TP ordering and currency; (3) symbol/currency normalization is locale-stable; (4) invalid edits preserve the original pending row; (5) successful edit atomically persists corrected structured fields and closes review state; (6) mark-reviewed is idempotent; (7) tests cover success, invalid input and repeated transitions; (8) MtListener remains disabled and no raw notification text is persisted.
- **Files:** app/src/main/java/ir/trader/journal/data/local/RoomStorage.kt, app/src/main/java/ir/trader/journal/data/repository/Mt5NotificationInboxRepository.kt, app/src/test/java/ir/trader/journal/data/Mt5NotificationInboxRepositoryTest.kt.
- **Dependencies:** Existing NATIVE-10 parser/inbox schema v4; no schema change intended. Verify all DAO callers after replacing the previous generic review-state API.
- **Validation:** focused Mt5NotificationInboxRepositoryTest, Android testDebugUnitTest, lint and assembleDebug, Room schema check, CodeQL, docs link check, Dependency Review and artwork export on exact PR head. Any failure remains open until root cause is fixed and exact-head checks pass.
- **Safety boundary:** repository support only; this task does not complete consent/revocation/UI/retention lifecycle and does not authorize enabling notification listener access.


## Current execution checkpoint — 2026-12-08 (supersedes stale handoffs above)

### Verified repository state
- Main SHA: `84b106b6fcbc305c9614ca1718a550d01d1f0e99`.
- PR [#127](https://github.com/kian-irani/trader-apk-project/pull/127) merged successfully by squash as `84b106b6fcbc305c9614ca1718a550d01d1f0e99`.
- PR #127 exact-head `cf1be8ca2ed1b25657bd43e5416a1582b7b63a93`: Android CI, CodeQL, Dependency Review, Documentation Link Check and artwork export all PASS.
- Main after merge: Android CI run [47908810095](https://github.com/kian-irani/trader-apk-project/actions/runs/47908810095) and CodeQL [47908810432](https://github.com/kian-irani/trader-apk-project/actions/runs/47908810432) were IN_PROGRESS at last check; documentation link run [47908810126](https://github.com/kian-irani/trader-apk-project/actions/runs/47908810126) PASS. Recheck before any next merge/release claim.

### UX acceptance matrix — current, evidence-based
The UX redesign is **not complete**. Merged implementation slices must not be mistaken for closure of each milestone's full acceptance criteria.

| Workstream | Current state | Remaining closure criteria |
|---|---|---|
| UX-00 foundations | PARTIAL / integrated | Final visual review of all key screens, more than the two existing golden captures, confirm deterministic baselines remain green on current main |
| UX-01 design system | PARTIAL / integrated — PR #177 closes shared spacing-token adoption | Shared components, spacing-token adoption across feature screens and two deterministic golden captures are integrated; remaining work is complete theme coverage, typography/formatting audit, motion review and visual QA across feature screens/devices |
| UX-02 modules + Settings | PARTIAL / integrated — PRs #170/#175/#176 merged | Registry-backed DataStore defaults, searchable nine-module picker, prerequisite resolution, hide-not-delete, generated Navigation/Today/Life/Wellness/Reports visibility and automated route/tab tests integrated; instant DataStore apply and permission-attention UX remain |
| UX-03 onboarding + permissions | PARTIAL / integrated | Complete end-to-end notification access explanation/enable/disable/revocation flow, lifecycle refresh and permission regression coverage; add Health Connect sleep read-only integration only after API/source audit |
| UX-04 dashboard/navigation | PARTIAL / integrated | Complete module-generated navigation, configurable/reorderable bento dashboard, empty/disabled states and navigation restoration |
| UX-05 trade / journal / analytics | PARTIAL / integrated | Complete trade entry, journal list/detail/edit flows, filters, empty/error states, accessible charts and analytics screen integration; numeric formatting alone is not completion |
| UX-06 planner/lifestyle | PARTIAL / integrated | Complete 24-hour planner and end-to-end routines, habits, hydration/nutrition, health, sport, study and reminder flows; verify persistence and scheduling |
| UX-07 accessibility/RTL/performance | PARTIAL / integrated | Full Persian/English RTL/LTR matrix, bidi numbers/currency/date, large font and TalkBack checks, reduced motion, performance profiling and visual QA on representative devices |

**UX exit gate:** each row is closed only when its remaining criteria have implementation, automated regression coverage where practical, visual evidence, exact-head CI and a reviewed acceptance checklist. No milestone may be marked DONE based solely on PR merge.

### NATIVE-10 — MT5 notification integration

**Source audit findings (main SHA `84b106b6fcbc305c9614ca1718a550d01d1f0e99`):**
- The current Settings switch only persists `AppSettings.autoJournalEnabled`; its UI explicitly says it does not activate notification capture. It does not yet query Android's enabled notification-listener packages or launch the notification-listener Settings page.
- The manifest keeps the legacy `MtListener` service `android:enabled="false"`.
- The legacy Java service writes notification title and raw text to a SharedPreferences queue and is not wired to the newer `Mt5NotificationParser` + Room `Mt5NotificationInboxRepository`. Simply flipping the manifest flag would therefore activate the wrong pipeline.
- The replacement must be a Native listener pipeline: explicit enable action → OS access status → exact MT5 package allowlist → parse to structured event → deduplicated bounded Room inbox → user review. Keep raw text in transient memory only; never bridge legacy raw queue data into the Native journal.

- [x] Pending-only repository review/edit transitions merged in PR #127. DAO state guards, validation, locale-stable normalization and regression tests are included.
- [ ] Native notification-listener permission onboarding: explain the Android-level access scope; user explicitly initiates the system Settings flow; show current access state and refresh on resume.
- [ ] Listener lifecycle: register only after the user enables the feature and Android access is granted; stop immediately when disabled/revoked; never request access on app launch.
- [ ] MT5 targeting: identify supported MT5 notification package/source and extract only supported structured trade events; ignore unrelated apps and unsupported notification shapes.
- [ ] Durable inbox UX: pending list, detail, confirm, edit, discard/delete, duplicate handling, parse-failure state and clear feedback; no silent creation of final trades.
- [ ] Data handling: persist only fields needed for trade journaling; do not retain raw notification text by default; bounded retention and user-controlled deletion; ensure logs/crash reports do not leak notification content.
- [ ] End-to-end tests for permission absent/granted/revoked, app process restart, duplicate events, malformed payloads, unrelated app notifications and user corrections.
- [ ] Keep manifest listener disabled until all above gates and user-facing flows are implemented and tested; then enable only through the explicit opt-in lifecycle. This is a release-readiness condition, not a requirement to remove MT5 functionality.

### Parallel work plan and ownership boundaries
1. **NATIVE-11 full backup/restore:** own backup serialization, Room table coverage, DataStore settings/reminders, versioned schema, encryption, validation, dry-run, atomic restore/rollback and migration tests. Do not edit Room entities/schema or app DI files while NATIVE-10 owns those paths; coordinate shared files before implementation.
2. **UX-00/01 visual system:** audit all Compose screens, expand golden coverage and complete UI Gallery/shared components on a dedicated branch. Avoid UX-02 Settings/navigation files.
3. **UX-02 Settings/module wiring:** continue after UX-01 theme ownership is stable; do not modify shared Theme/Settings files concurrently.
4. **UX-04/05/06 screen completion:** split by screen/module ownership and file-disjoint branches; each slice includes UI, state, persistence integration tests and screenshots.
5. **UX-07 + NATIVE-13 QA:** run independent source audits and add tests in disjoint test files; serialize shared build/CI workflow changes.
6. **NATIVE-14 WebView retirement:** PR #156 removes the legacy Android runtime after the Native flows were integrated; exact-head CI and device smoke QA remain.
7. **NATIVE-15 release:** blocked until UX exit gates, NATIVE-10/11 safety and restore gates, NATIVE-13 QA, NATIVE-14 parity, exact-head CI and physical-device verification pass.

### Integration protocol
- Start every branch from the latest main SHA and record branch owner + allowed paths.
- Parallelize independent implementation and audits, not concurrent edits to shared files.
- Before integration, compare complete changed-file lists; reject stale docs snapshots, accidental deletions and overlapping architectural changes.
- Merge only after exact-head Android CI, tests, lint, Room schema/architecture checks, CodeQL, dependency review and documentation checks pass as applicable.
- After merge, recheck main CI/CodeQL/docs; update PLAN, STATUS, MASTER_ROADMAP and BUILD_AND_TEST from actual source and run evidence.
- A task is complete only with implementation + regression coverage + validation evidence + documentation. No stale or in-progress workflow is a PASS.


## NATIVE-11 integrated checkpoint — 2026-12-08

- [x] **PR #131** — DataStore reminder and reminder-log snapshot/export/restore. Both collections are read from one Preferences emission and restored in one DataStore edit after duplicate/orphan validation.
- [x] **PR #132** — Full Room snapshot and transactionally consistent replacement restore for all 15 tables. Includes primary-key/composite-key checks, foreign-key validation, child-first deletion and parent-first insertion.
- [x] **PR #133** — Versioned JSON envelope for all 15 Room tables plus Reminder definitions/history; nullable fields preserved; existing PBKDF2 + AES-256-GCM encryption integrated; round-trip, wrong-password and schema-version tests passed.
- [x] **NATIVE-11-ORCH-01** — Compose Room and DataStore snapshots into one backup payload using the live repositories; expose a validation-only restore preview (PR #137).
- [x] **NATIVE-11-ORCH-02-RUNTIME** — Implement cross-store restore orchestration with compensating rollback for runtime failures (PR #137). [ ] **NATIVE-11-ORCH-02-CRASH** — Add durable process-death recovery journal; Room transaction and DataStore edit are atomic individually, not together.
- [x] **NATIVE-11-IO-01** — Android Storage Access Framework export/import, file type/size checks, passphrase entry/confirmation, progress and actionable errors (PR #146).
- [x] **NATIVE-11-UX-01** — Restore preview with counts, schema compatibility, Replace/Cancel decision and explicit warning before destructive replacement (PR #146).
- [x] **NATIVE-11-QA-01a** — Automated migration, corrupted/truncated file, wrong password, unsupported schema, interrupted/process-death restore and large dataset tests; PRs #150 and #154 exact-head CI passed.
- [ ] **NATIVE-11-QA-01b** — Physical-device validation of SAF, restore interruption/restart, reminder rescheduling and recovery UI.

### NATIVE-10 current integration handoff — 2026-12-08

- PR #127 — pending-only review/edit state transitions and repository validation integrated.
- PR #130 — Native NotificationListenerService, explicit in-app consent gate, Android listener-access status/Settings deep link, exact MetaTrader package allowlist, structured Room ingestion, deduplication and pending Inbox review/edit/discard integrated.
- PR #136 — user-confirmed import flow for open trades and selected existing-trade exits integrated; ambiguous notifications are not auto-paired.
- PR #139 — Robolectric permission/consent regression coverage integrated.
- PR #163 — reviewed-history cleanup and Trading screen reachability integrated. Root cause was a non-scrollable Trading screen placing the history action outside the viewport. The root screen now scrolls and the trade list remains bounded/lazy. The confirmation flow deletes reviewed events only; pending notifications are preserved.
- Exact PR #163 head: `1fcf9dc2441a75c7e0c2020d0601b0c755e0533f`. Android CI run `48015480817` passed (155 tests, 0 failures, 0 errors, 1 skipped; lint and Debug APK passed). CodeQL `48015480571`, Dependency Review `48015480660`, documentation links `48015480763`, render `48015480549` and JS/workflow regression passed.
- Merged main SHA: `7361a5e9c14f24d54315ea0191bf44c58f111a1e`. Post-merge main CI `48016118749` and CodeQL `48016118625` were queued/running at this checkpoint and must be rechecked before they are recorded as PASS.
- [x] **NATIVE-10-IMPORT-01** — Explicit user-confirmed open-trade import and selected-trade close import (PR #136).
- [x] **NATIVE-10-RETENTION-01** — Clear reviewed history without deleting pending events (PR #163).
- [ ] **NATIVE-10-LIFECYCLE-01** — Complete lifecycle coverage for app resume, service disconnect/reconnect, process restart, duplicate active notifications, malformed payloads and unrelated package notifications beyond the existing permission/consent tests.
- [ ] **NATIVE-10-DEVICE-01** — Verify actual MetaTrader 5 notification formats and listener lifecycle on a physical Android device; confirm user can enable and revoke access.
- [ ] Keep NATIVE-10 partial until lifecycle and physical-device gates pass.

### NATIVE-12.3 implementation contract — account and currency normalization

- Trade account identity is a user-defined local alias only; do not persist broker passwords, credentials or inferred account identifiers.
- Profit/loss currency is explicit and nullable for legacy records. Unknown currency remains unknown; do not assume USD, account base currency or symbol-based currency.
- Room migration must be additive, generated schema snapshots must be committed from Room/KSP, and v1→v5 migration tests must preserve every existing trade.
- Full-app backup codec and restore journal must round-trip new fields and preserve null legacy values.
- Reports must aggregate only within a single account alias and currency bucket. No cross-currency sum or conversion without a separately approved, sourced FX-rate model.
- Validation includes domain constraints, editor/import UI, MT5 import currency mapping only where explicit in the parsed event, report calculations and full backup/restore regression.
- **Execution checkpoint — 2026-12-08:** implementation is in progress on `work/native-12-3-account-currency-20261208`. The additive v4→v5 migration, nullable account/currency metadata, backup codec, explicit MT5 currency mapping and per-account/currency report grouping are staged for exact-head CI. Generated schema v5 was exported by Room/KSP and the schema-history workflow passed (`48023561775`). Review also found and fixed an unsafe aggregation edge case: monetary rows with unknown account or currency are isolated per trade; regression coverage is included. Android CI and CodeQL must pass on the final updated head before merge.

