# وضعیت پروژه — مرجع واحد جاری

> آخرین بازبینی: 2026-12-09؛ main جاری \`765a14ef2ab53b0ee68e6479c8fc6224c055d4bc\` است. PR #234 پس از تأیید Checkهای exact-head ادغام شده است.
> بررسی پس از ادغام روی main: CI \`48260111185\` PASS، CodeQL \`48260111148\` PASS، Documentation Link Check \`48260111630\` PASS و Safe topic branch cleanup \`48260111092\` PASS (صفر حذف / ۱۳۱ شاخهٔ غیر-main حفظ‌شده).
> PRهای وابستگی سازگار #228، #229، #231، #232 و #233 ادغام شده‌اند؛ #230 و #227 بستهٔ بدون ادغام و جایگزین‌شده‌اند. Issueهای #224 و #225 بسته شده‌اند.
> مخزن: \`kian-irani/trader-apk-project\` · شاخهٔ اصلی: \`main\` · مرجع برنامه: [PLAN.md](PLAN.md) · دامنه: [MASTER_ROADMAP.md](MASTER_ROADMAP.md)

## Current real state
- Main: \`765a14ef2ab53b0ee68e6479c8fc6224c055d4bc\`؛ آخرین تغییر PR #234 تست Compose برای انتساب فونت‌های Vazirmatn/Inter در Settings و اصلاح توصیف UX-01 است.
- وضعیت مخزن در snapshot جاری: **۰ PR باز، ۱۱ Issue باز، ۱۳۲ branch ref، ۴ tag، ۴ release و ۱۴ workflow**؛ درخت Git شامل ۴۳۱ entry / ۳۳۳ blob است.
- Main checks روی SHA جاری: Android Debug + Room schema / Legacy JS regression + workflow lint / Documentation sync guard همگی در CI \`48260111185\` موفق؛ CodeQL دو زبان در \`48260111148\` موفق؛ لینک‌های مستندات در \`48260111630\` موفق؛ پاک‌سازی امن در \`48260111092\` موفق و **۰ حذف / ۱۳۱ شاخه حفظ‌شده**.
- PR #234: head \`3a2d51013b3080459d63b9f28ca67df9f96a284b\`، merge SHA برابر با main جاری. Exact-head checks: CI \`48259490022\`، CodeQL \`48259490053\`، Docs \`48259490086\`، Dependency Review \`48259490004\` و Artwork \`48259490008\` همگی PASS.
- PR #232: \`actions/github-script@v9\`؛ merge SHA \`e78a93963db4f48bbd67ab9bf96a2a66b825c3a0\`. Diff نهایی یک خط در یک workflow بود؛ exact-head CI/CodeQL/docs/dependency/artwork و post-merge CI/CodeQL/cleanup همگی PASS شدند.
- PR #233: \`actions/setup-java@v6\` در ۸ workflow؛ merge SHA \`07d7846775a28ac54f2530c4e3ea794b664e27b9\` و exact-head checks موفق.
- Dependency refreshهای سازگار #228، #229، #231، #232 و #233 تمام شده‌اند. PR #230 (setup-java قدیمی) و #227 (github-script قدیمی) بسته و بدون ادغام ماندند؛ به‌روزرسانی‌های ناسازگار Toolchain از #79، #85، #87 و #88 نیز بسته و شاخه‌هایشان حفظ شده‌اند.
- Issue #224 (وابستگی‌ها) در 2026-12-09 با reason=completed بسته شد؛ بدنهٔ آن برای ثبت درست وضعیت #230/#233 اصلاح شده است. Issue #225 (رفع race در cleanup) نیز پس از PASS شدن پاک‌سازی main بسته شد.
- آخرین Native Preview منتشرشده همچنان \`v0.7.0-preview.2\` است: unsigned Debug، محدود به Wellness، source SHA \`ab14049c2a4ee6d3876e4695b99a947a8aeb5fe9\`، workflow \`47782662244\` و APK SHA-256 \`52e33ab771509de463b76cadb2e3ed4695cd0aa33d9c0410a29cdd23ea042185\`. این نسخه Production، Play Store یا تأیید Device QA نیست.
- \`v0.7.0-preview.1\` و \`v0.26.0-preview.1/.2\` پیش‌نمایش‌های تاریخی Hybrid/WebView/PWA هستند و به برچسب Legacy در GitHub Releases نیاز دارند.
- محصول همچنان Native Kotlin/Jetpack Compose/Room/DataStore و offline-first است؛ WebView/HTML/JS فقط Legacy تاریخی و خارج از Android runtime است.
- ۱۱ Issue باز فعلی مربوط به پذیرش Native/UX/Device QA هستند؛ هیچ PR بازی در snapshot مبنا وجود ندارد.

## Prioritized micro-task backlog
- [x] P0.1 — شمارش زنده branch refs و اجرای cleanup امن انجام شد؛ snapshot تاریخ‌دار تفصیلی branch SHA/date/diff در \`docs/SYNC_REPORT.md\` هنوز باید از ۱۲۵ به ۱۳۲ ref به‌روز شود، بنابراین ممیزی کامل branch-level همچنان باز است.
- [x] P0.2 — Dependency refreshهای سازگار بررسی و ادغام شدند؛ Issue #224 بسته است. #228، #229، #231، #232 و #233 merged؛ #230 و #227 closed-unmerged/superseded؛ #79/#85/#87/#88 closed-incompatible و branch tipها حفظ شده‌اند.
- [x] P0.3a — وضعیت Issueهای فعال بازبینی شد؛ ۱۱ Issue باز باقی مانده‌اند و dependency/cleanup issueها (#224/#225) بسته شده‌اند. هر Issue Native باز باید milestone و label مناسب داشته باشد؛ انتساب milestone همچنان owner-only است.
- [ ] P0.3b — ایجاد NATIVE-10..15، UX و DOCS/PHASE 0 milestone و انتساب Issueها؛ این قابلیت از اتصال فعلی قابل انجام نیست و نیازمند مالک است.
- [ ] P0.4 — بررسی ۱۰ اجرای آخر هر workflow، CodeQL/Dependabot/secret-scanning alerts، Branch Ruleset و دسترسی عمومی Pages؛ تنظیمات امنیتی و Admin نیازمند بررسی مالک است.
- [ ] P0.5 — ممیزی semantic orphan/reference graph کامل نشده است. تعداد مستندات tracked در آخرین فهرست ۴۹ است؛ hub فعلی ۳۲ سند مرجع را مستقیم فهرست می‌کند. مسیرهای legacy، draft، snapshot و template باید از اسناد عملیاتی تفکیک و همهٔ ارجاع‌های داخلی cross-check شوند.
- [x] P0.6 — docs-sync script/CI، PR checklist، bilingual milestone guard، relative-link validation و donation-address guard در main فعال‌اند؛ Documentation sync در CI جاری PASS است.
- [x] P0.7a — guard حذف branch فقط وقتی SHA دقیق tip در \`docs/SYNC_REPORT.md\` ثبت شده باشد.
- [x] P0.7b — race/404 branch cleanup در PR #226 اصلاح شد؛ run \`48260111092\` روی main جاری PASS شد و صفر branch حذف کرد؛ ۱۳۱ شاخه غیر-main حفظ شدند.
- [ ] NATIVE-10 — QA فیزیکی Notification Access/consent/reconnect/real-format و partial-close safety.
- [ ] NATIVE-11 — QA فیزیکی Backup/Restore/Recovery.
- [ ] NATIVE-12 — صحت گزارش، حساب/ارز و edge caseها.
- [ ] NATIVE-13 — Security، TalkBack، RTL، font scale، contrast، performance و Device QA.
- [ ] NATIVE-14 — ممیزی legacy و smoke test نصب/upgrade روی دستگاه.
- [ ] NATIVE-15 — Release Candidate فقط پس از عبور از تمام Gateهای کیفیت و Device QA.

## Findings
- آخرین main \`765a14ef2ab53b0ee68e6479c8fc6224c055d4bc\` از PR #234 حاصل شد؛ تغییر کد آن فقط یک Compose regression test برای نمایش انتساب فونت‌های bundled در Settings بود. توضیح UX-01 در PLAN نیز اصلاح شد.
- Main exact-sha validation: CI \`48260111185\` PASS؛ CodeQL \`48260111148\` PASS؛ Documentation Link Check \`48260111630\` PASS؛ Safe cleanup \`48260111092\` PASS با ۰ حذف / ۱۳۱ حفظ.
- Dependency refresh کامل است: #228 dependency-review v5، #229 setup-go v7، #231 Robolectric 4.18.1، #233 setup-java v6 و #232 github-script v9 روی current-main baseline ادغام شدند. #230 و #227 closed-unmerged و superseded هستند؛ PR #230 نباید به‌عنوان merged گزارش شود.
- Issue #224 و #225 با reason=completed بسته شده‌اند. بدنهٔ #224 تصحیح شد تا وضعیت واقعی PR #230 (closed-unmerged) و #233 (merged) را نشان دهد.
- شمارش زنده: ۱۳۲ branch ref؛ آخرین cleanup run تعداد ۱۳۱ شاخهٔ غیر-main را بررسی/حفظ کرد و هیچ refی را حذف نکرد. ۰ PR باز و ۱۱ Issue باز در snapshot جاری.
- درخت repo شامل ۴۳۱ entry / ۳۳۳ blob و ۱۴ workflow است. آخرین تعداد مستندات داخل \`docs/\` در ممیزی ساختار ۴۹ است؛ بررسی معنایی همهٔ ارجاع‌ها هنوز کامل نیست.
- P0.5 audit finding: \`docs/WEB_PWA.md\` متن تاریخی WebView/PWA را به‌عنوان راهنمای فعال عرضه می‌کرد؛ در این PR به‌صراحت آرشیوی می‌شود. \`docs/PROFILE-README-SNIPPET.md\` لینک Donate را به مسیر ناموجود root اشاره می‌داد؛ مسیر واقعی \`docs/community/DONATE.md\` است. اسناد \`PROJECT_STATUS.md\` (compatibility pointer) و \`issues-drafts.md\` (پیشنهادهای تأییدنشده) عمداً به‌عنوان منابع جاری معرفی نمی‌شوند.
- \`docs/README.md\` به‌عنوان Documentation hub کامل‌تر می‌شود تا معماری/تصمیم‌ها/فونت‌ها، نقشه و snapshotها، snippet پروفایل، template و release notes تاریخی را تفکیک‌شده فهرست کند.
- شاخهٔ \`chore/disable-dependabot-automation\` همچنان به‌دلیل یک تغییر سیاستی منحصربه‌فرد حفظ می‌شود؛ زمان‌بندی هفتگی Dependabot بدون تصمیم مالک تغییر نکرده است.
- Native scope/QA همچنان باز است: اجرای CI جایگزین تست فیزیکی MT5، Health Connect، Backup/Restore، reminder، RTL/TalkBack و عملکرد روی دستگاه نیست.

## Decisions & Assumptions
- Keep `main` immutable except through reviewed PRs; no force-push or history rewrite.
- Preserve every branch until SHA/date/diff/PR association are recorded and its content is proven merged or superseded.
- No branch will be deleted based only on age, name, or a stale cleanup report.
- Keep the weekly Dependabot configuration unchanged until the owner decides whether scheduled updates should be disabled; preserve the unique policy branch and do not infer owner intent.
- `docs/STATUS.md` is the mutable status source; SYNC_REPORT and REPO_MAP are dated audit snapshots with explicit snapshot SHAs.
- The app remains offline-first and Native-only; no broker credentials, order execution, network sync or health-data transmission.

## Owner-only actions
- تست فیزیکی روی Samsung Galaxy A53 یا دستگاه‌های نماینده: MT5 permission/consent/revoke، اعلان واقعی، restart/force-stop، Backup SAF/restore، Health Connect، alarms/Doze/reboot، RTL/font scale/TalkBack و performance.
- GitHub Administration: بررسی و فعال‌سازی قواعد branch protection/Ruleset برای \`main\` و required checks. آخرین مشاهدهٔ Ruleset \`Allow\` با شناسه \`28878097\` نشان می‌داد \`enforcement=disabled\` و \`rules=[]\`؛ تنظیمات Admin از این اتصال قابل تغییر نیست.
- GitHub Issues: ایجاد NATIVE-10..15، UX و DOCS/PHASE 0 milestones و انتساب ۱۱ Issue باز.
- Repository profile: تنظیم Description، Homepage و Topics طبق \`docs/REPOSITORY_PROFILE.md\` در Settings → General؛ API اتصال current metadata admin را ویرایش نمی‌کند.
- GitHub Pages: استقرار تاریخی موفق بوده؛ مالک باید URL عمومی را در مرورگر مستقل بررسی و در صورت صحت Homepage را تنظیم کند.
- GitHub Releases: \`v0.7.0-preview.1\` و \`v0.26.0-preview.1/.2\` را Legacy Hybrid/WebView/PWA برچسب بزند و typo نسخهٔ \`.2\` را اصلاح کند؛ \`v0.7.0-preview.2\` را به‌عنوان unsigned Wellness-only Native Debug preview نگه دارد.
- GitHub Security: Dependency Graph، Dependabot alerts/security updates، CodeQL alerts، secret scanning و push protection را در Settings بررسی کند؛ alert endpointها برای این اتصال در دسترس نبودند.
- GitHub Actions: history ده اجرای آخر هر یک از ۱۴ workflow در UI بررسی شود؛ این اتصال فقط repository-wide latest runها را ارائه می‌دهد.
- Branch inventory: آخرین cleanup، ۱۳۱ شاخهٔ غیر-main را بدون حذف حفظ کرده است. هیچ branchی صرفاً بر اساس سن/نام حذف نشود؛ ابزار اتصال delete-ref ندارد و هر حذف احتمالی نیازمند بازبینی مالک است.
- Production signing secrets در اختیار مالک باقی می‌مانند؛ هیچ secretی وارد repo یا Issue نشود.

## Known issues
- Device QA برای MT5 listener lifecycle، Health Connect/DST، Backup/Restore recovery، alarms/Doze، RTL/TalkBack/font scale و performance همچنان باز است.
- UX acceptance شامل Design System/token migration، Settings/Registry، Onboarding/Permission Center، Dashboard، Trading/Reports و Planner flows کامل نشده است.
- P0.5 semantic orphan/reference-graph audit ناقص است؛ درخت و link validation انجام شده، اما همهٔ فایل‌های مرجع/آرشیوی/قالب از نظر inbound references بررسی نهایی نشده‌اند.
- Main Ruleset در آخرین بررسی فعال نبود؛ branch protection و security alert/secret-scanning settings به تأیید مالک نیاز دارند.
- Pages deployment موفق بوده، ولی public reachability مستقل و Homepage هنوز باید توسط مالک بررسی شوند.
- Legacy releaseهای Hybrid/WebView/PWA هنوز به برچسب آرشیوی نیاز دارند.
- Dependabot schedule هفتگی فعال می‌ماند تا مالک دربارهٔ branch سیاستی \`chore/disable-dependabot-automation\` تصمیم بگیرد؛ فایل \`.github/dependabot.yml\` تغییر داده نشده است.

## Session log
- 2026-12-09 — PR #233، به‌روزرسانی \`actions/setup-java@v6\` در هشت workflow، با merge SHA \`07d7846775a28ac54f2530c4e3ea794b664e27b9\` وارد main شد؛ exact-head checks موفق بودند.
- 2026-12-09 — PR #232، ارتقای cleanup workflow به \`actions/github-script@v9\`، با merge SHA \`e78a93963db4f48bbd67ab9bf96a2a66b825c3a0\` وارد main شد. Exact-head CI \`48258633110\`، CodeQL \`48258633189\`، Docs \`48258633065\`، Dependency Review \`48258633194\` و Artwork \`48258633134\` همگی PASS؛ post-merge CI \`48259314748\`، CodeQL \`48259314811\` و cleanup \`48259314817\` نیز PASS شدند.
- 2026-12-09 — Issue #224 با reason=completed بسته شد؛ متن آن اصلاح شد تا #230 را closed-unmerged و #233 را merged ثبت کند. Issue #225 نیز پس از PASS پاک‌سازی امن بسته شد.
- 2026-12-09 — PR #234 تست Compose نمایش attribution فونت Vazirmatn/Inter را افزود و UX-01 در PLAN را اصلاح کرد؛ merge SHA/main \`765a14ef2ab53b0ee68e6479c8fc6224c055d4bc\`. پنج exact-head check موفق شدند؛ post-merge CI \`48260111185\`، CodeQL \`48260111148\`، Docs \`48260111630\` و cleanup \`48260111092\` نیز PASS شدند. Cleanup: ۰ حذف / ۱۳۱ حفظ.
- 2026-12-09 — بازبینی سندها: ۴۹ سند در docs، ۳۲ سند مستقیم در Documentation hub؛ WEB_PWA به آرشیو تاریخی مشخص شد، لینک Donate snippet اصلاح و دسته‌بندی docs index گسترش یافت. ممیزی معنایی کامل همچنان باز است.

## خلاصه اجرایی

پروژه یک اپلیکیشن جامع **Native Android** با Kotlin و Jetpack Compose است. WebView و JavaScript Bridge جزو Runtime نیستند و هیچ قابلیت جدیدی روی WebView/HTML/JS/PWA ساخته نمی‌شود. Life Planner هسته محصول است؛ Trading و MT5 ماژول‌های مکمل هستند.

- NATIVE-01 تا NATIVE-09 در main ادغام شده‌اند.
- NATIVE-10 تا NATIVE-12 پیاده‌سازی شده‌اند؛ QA واقعی دستگاه و پذیرش‌های نهایی باز هستند.
- NATIVE-13 و UX-00…UX-07 هنوز در وضعیت Partial هستند.
- NATIVE-14: Native entry point، نبود WebView/JS bridge در سورس اجرایی و خارج‌کردن assetهای Legacy از APK با Gradle و CI guard تأیید شده؛ smoke/device QA و ممیزی باقیمانده‌های Legacy هنوز باز است.
- NATIVE-15: مسیر Publisher سخت‌سازی شده؛ آخرین Preview منتشرشده `v0.7.0-preview.2` فقط Wellness و unsigned Debug است. Preview جدید، RC کامل و Production Release تا عبور از Gateها مجاز نیست.

## وضعیت Native و UX

| شناسه | وضعیت جاری | شواهد / مانده |
|---|---|---|
| NATIVE-01 | Done | ADR-0001 و تصمیم معماری Native |
| NATIVE-02 | Done | Kotlin/Compose shell و Design foundation |
| NATIVE-03 | Integrated; UX/device QA open | Onboarding، Settings و Permission Center |
| NATIVE-04 | Done | Domain، Room، DataStore و Repository؛ Schema v7؛ migration 5→6 در PR #201 و 6→7 در PR #214 |
| NATIVE-05 | Integrated; UX/device QA open | Today، Planner، Calendar و Checklist |
| NATIVE-06 | Pagination + structured provenance integrated; device QA open | PR #196 صفحه‌بندی و PR #201 ذخیره source record ID، provider package و start/end zone offsets را با migration 5→6 و backup schema v3 اضافه کردند؛ تست دستگاه واقعی و بررسی DST/overlap باز است |
| NATIVE-07 | Integrated; UX/device QA open | Workout، hydration، optional nutrition و focus |
| NATIVE-08 | Integrated; UX/device QA open | Tasks، Events و Finance |
| NATIVE-09 | Integrated; UX acceptance open | Manual trade journal، CRUD، checklist و R metrics |
| NATIVE-09.5 | Done | تست Compose برای BUY/SELL invalid geometry، عدم ذخیره، optional stops و P/L بدون Exit؛ PR #183 |
| NATIVE-10 | Implemented; physical lifecycle QA open | NotificationListener، dual consent، MT5 inbox، review/edit/discard و confirmed import |
| NATIVE-10.6 | Queue reliability + automated replay regression integrated; physical lifecycle QA open | PR #186: سقف ۵۰۰ Pending، dedupe پیش از ظرفیت، عدم حذف خودکار Pending و هشدار queue-full/storage failure؛ PR #204 بازپخش پس از ۲۴ ساعت را در تست coordinator پوشش می‌دهد؛ اتصال مجدد واقعی Listener و Device QA باز است |
| NATIVE-10.7 | Implemented; physical account-matching QA open | PR #212: فقط DEAL برای واردسازی معامله باز؛ PR #214: ذخیره شناسه حساب MT5 روی معامله واردشده، رد Close از حساب متفاوت، مهاجرت Room 6→7 و حفظ فیلد در backup؛ partial close همچنان Pending می‌ماند |
| NATIVE-10.8 | Implemented; physical UI/lifecycle QA open | PR #216: دکمه‌های «ثبت معامله باز» و «ثبت خروج» فقط برای DEAL نمایش داده می‌شوند؛ ORDER فقط قابل اصلاح/بررسی/حذف است؛ تست Compose مثبت DEAL و منفی ORDER؛ تمام exact-head و post-merge checks موفق |
| NATIVE-10.9 | Implemented; physical MT5 correctness QA open | PR #219: close-candidate eligibility به policy دامنه خالص منتقل شد؛ فقط DEAL، حساب/نماد/حجم کامل و زمان معتبر؛ regression matrix و جلوگیری از close تکراری؛ partial close همچنان Pending |
| NATIVE-11 | Implemented; physical recovery QA open | Room + DataStore backup/restore، encryption، SAF و recovery journal؛ تست خودکار ادغام شده |
| NATIVE-12 | Implemented; correctness/UX QA open | گزارش‌های Trading/Life/Wellness/Finance و جداسازی حساب/ارز |
| NATIVE-13 | Partial | security guardrails موجود؛ TalkBack، RTL/font-scale، performance و Device QA باز |
| NATIVE-13.1 | Automated semantics/font-scale regression integrated; physical QA open | PR #220: TalkBack semantics و فونت ۲٫۰ برای اجزای مشترک تست شده؛ QA واقعی دستگاه باقی است |
| NATIVE-14 | Runtime boundary verified; final audit open | Manifest/NativeMainActivity، حذف APIهای WebView/Bridge و `assets.srcDirs = []`؛ Legacy source خارج از APK، smoke و audit نهایی باز |
| NATIVE-15 | Blocked by quality/device gates | publisher برای نسخه‌های Debug Preview سخت‌سازی شده؛ RC کامل هنوز مجاز نیست |

UX-00 تا UX-07 همگی Partial هستند؛ PR #191 فقط جهت ریشه Layout را از locale انتخابی مشتق می‌کند و ترجمه کامل متن‌ها را انجام نمی‌دهد؛ ادغام PRهای Design System، Settings و Planner به‌تنهایی معیار پذیرش کامل هر جریان را پوشش نمی‌دهد.

## CI — آخرین شواهد واقعی main

**آخرین main تأییدشده:** SHA `02ddb492b5944fd80471fd7322352ee1fd568543` پس از ادغام PR #80. CI `48206784958`، CodeQL `48206785099`، Docs Sync `147972578168`، Web `48206784954` و Pages `48206784899` PASS شدند؛ آخرین Link Check `48205475114` روی main قبلی PASS است؛ cleanup `48206784999` با 404 شکست خورد ولی هیچ شاخه‌ای حذف نکرد:

| Workflow | Run | نتیجه |
|---|---:|---|
| CI — Android Debug + Room schema و Legacy regression | [48198920946](https://github.com/kian-irani/trader-apk-project/actions/runs/48198920946) | PASS |
| CodeQL Security Analysis | [48198920956](https://github.com/kian-irani/trader-apk-project/actions/runs/48198920956) | PASS |
| Documentation link check | [48198920902](https://github.com/kian-irani/trader-apk-project/actions/runs/48198920902) | PASS |
| Safe topic branch cleanup | [48198920973](https://github.com/kian-irani/trader-apk-project/actions/runs/48198920973) | PASS؛ ۰ شاخه حذف شد |

**شواهد تاریخی پس از PR #216:** روی main SHA `4b8487aa3e08906819da7e6ffd117f5f82cb1da4` تمام workflowهای زیر PASS شدند؛ شامل Android Debug + Room schema، هر دو CodeQL، Legacy JS/workflow lint و Safe topic branch cleanup.

| Workflow | Run | نتیجه |
|---|---:|---|
| Android Debug + Room schema / CI | [48168793615](https://github.com/kian-irani/trader-apk-project/actions/runs/48168793615) | PASS |
| CodeQL Security Analysis (Java/Kotlin + JavaScript/TypeScript) | [48168793612](https://github.com/kian-irani/trader-apk-project/actions/runs/48168793612) | PASS |
| Legacy JS regression + workflow lint | [48168793615](https://github.com/kian-irani/trader-apk-project/actions/runs/48168793615) | PASS |
| Safe topic branch cleanup | [48168793769](https://github.com/kian-irani/trader-apk-project/actions/runs/48168793769) | PASS |

**Exact-head validation پیش از Merge:** PR #216 روی SHA `93d6cf6db98b7da5f0b7e6a06261146a8a5fe38a` تمام ۸ Check خود را PASS کرد؛ از جمله Android unit tests، lint، assembleDebug، Room schema validation، CodeQL هر دو زبان، Dependency Review، artwork و local links. Merge SHA اصلی اکنون `4b8487aa3e08906819da7e6ffd117f5f82cb1da4` است.

**سوابق تاریخی:** روی main SHA `dce79e37c9f2681e793580722099586b428ac935`، تمام workflowهای زیر PASS شدند:

| Workflow | Run | نتیجه |
|---|---:|---|
| Android CI | [48128452310](https://github.com/kian-irani/trader-apk-project/actions/runs/48128452310) | PASS |
| CodeQL Security Analysis | [48128452390](https://github.com/kian-irani/trader-apk-project/actions/runs/48128452390) | PASS |
| Documentation link check | [48128452440](https://github.com/kian-irani/trader-apk-project/actions/runs/48128452440) | PASS |
| Safe topic branch cleanup | [48128452407](https://github.com/kian-irani/trader-apk-project/actions/runs/48128452407) | PASS؛ Deleted 0 / preserved 111 |

تمام ۸ check روی exact head PR #207 (`4ac6cc791917f55db7ddab3c858a85d9a02c4b52`) نیز PASS شدند: Android Debug + Room schema، Legacy JS regression/workflow lint، CodeQL، Dependency Review، Documentation link check و Artwork export. این شواهد به همان SHAها محدودند؛ PR #208 و هر تغییر بعدی باید روی head خودش اعتبارسنجی شود.

**Baseline Native قبلی:** Android CI کامل شامل Room schema validation، Native privacy/runtime/security guards، unit tests، Android lint و assembleDebug روی SHA `b8f77b911e853a5285872aca42483b8421298509` موفق بوده است. Device QA فیزیکی همچنان جداگانه لازم است.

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
| [#207](https://github.com/kian-irani/trader-apk-project/pull/207) | Reconcile Native status and branch audit | Merged؛ exact-head checks و post-merge CI موفق |
| [#208](https://github.com/kian-irani/trader-apk-project/pull/208) | Reconcile docs after PR #207 | Merged؛ سه سند Plan/Status/Roadmap همگام شدند |
| [#209](https://github.com/kian-irani/trader-apk-project/pull/209) | Validate MT5 close event kind and volume | Merged؛ ORDER و partial-volume به‌عنوان Close رد می‌شوند؛ exact-head Android CI و CodeQL PASS |
| [#211](https://github.com/kian-irani/trader-apk-project/pull/211) | Reconcile docs after PR #209 | Merged؛ STATUS/PLAN/ROADMAP و راهنمای MT5 با main پس از #209 همگام شدند |
| [#212](https://github.com/kian-irani/trader-apk-project/pull/212) | Require DEAL before importing open trade | Merged؛ ORDER دیگر به‌عنوان معامله باز وارد ژورنال نمی‌شود |
| [#214](https://github.com/kian-irani/trader-apk-project/pull/214) | Bind imported journal trades to source MT5 account | Merged؛ Room schema v7، migration 6→7، رد Close بین حساب‌ها و حفظ شناسه در backup؛ تمام exact-head checks موفق |
| [#215](https://github.com/kian-irani/trader-apk-project/pull/215) | Reconcile docs after MT5 account matching | Merged؛ STATUS/PLAN/ROADMAP و راهنمای MT5 با main پس از #214 همگام شدند |
| [#216](https://github.com/kian-irani/trader-apk-project/pull/216) | Hide journal import actions for ORDER notifications | Merged؛ Compose UI فقط برای DEAL گزینه‌های واردسازی باز/خروج را نشان می‌دهد؛ تمام ۸ exact-head checks موفق |
| [#219](https://github.com/kian-irani/trader-apk-project/pull/219) | MT5 Close candidate eligibility | Merged؛ domain policy و regression matrix برای DEAL/account/symbol/full volume/chronology |
| [#220](https://github.com/kian-irani/trader-apk-project/pull/220) | Shared accessibility regression | Merged؛ TalkBack semantics و 2.0 font-scale tests |
| [#221](https://github.com/kian-irani/trader-apk-project/pull/221) | Native roadmap and docs reconciliation | Merged؛ baseline Phase 0 status and plan sync |

### PRهای باز

- PR #223 merged at `8342b57e`; PR #80 merged at `02ddb492b5944fd80471fd7322352ee1fd568543`. PR #226 is open and tracks Issue #225; six remaining open Dependabot PRs (#78, #81, #82, #83, #84 and #86) all link to Issue #224.
- ۶ PR باز Dependabot (#78، #81–#84 و #86) همگی به Issue #224 متصل‌اند؛ باید روی main فعلی refresh و exact-head CI شوند.
- PR #80 پس از سبزشدن همه checkها ادغام شد و شاخه‌اش به‌صورت خودکار حذف شد.
- PRهای #79، #85، #87 و #88 بسته شدند: #79 به‌دلیل نیاز Navigation 2.10.2/Lifecycle 2.11 به AGP 9.1 و SDK 37؛ #85/#87/#88 به‌دلیل ارتقای Toolchain ناسازگار به‌صورت مستقل. SHA شاخه‌ها در SYNC_REPORT حفظ شده است.
- PR #202 برای غیرفعال‌کردن Dependabot بسته شد؛ شاخه `chore/disable-dependabot-automation` با SHA `0a62809a0d67155c60f7ba17eebd6de961c38c07` یک Commit جلوتر/۱۷ عقب‌تر و دارای diff حذف `.github/dependabot.yml` است؛ تا تصمیم مالک حفظ می‌شود.
- PR #65 بسته و تغییرات cleanup آن با PR #184/current main superseded شده؛ SHA شاخه `maintenance/branch-hygiene-automation` ثبت شده و حذف آن owner-only است. PR #77 ادغام شده و شاخه `docs/polish-overhaul` دیگر وجود ندارد.
- PRهای #201، #203، #204، #205، #206، #207، #208، #209، #211، #212، #214، #215، #216، #219، #220 و #221 ادغام شده‌اند؛ #197 و #198 superseded/بسته‌اند و #199 نیز ادغام شده است. PR #192 پس از merge شدن #191 بسته شد و تست آن در #193 منتقل شد.

**تاریخچه Dependabot:** Snapshot قدیمی روی main SHA `dce79e37c9f2681e793580722099586b428ac935` هر ۱۱ PR اولیه را یک Commit جلوتر و ۲۸ تا ۹۲ Commit عقب‌تر نشان می‌داد؛ نتایج آن فقط تاریخی‌اند. مقایسه کامل baseline جدید و تصمیم هر PR در `docs/SYNC_REPORT.md` ثبت شده است.

**Branch cleanup audit:** Main run [48205475168](https://github.com/kian-irani/trader-apk-project/actions/runs/48205475168) on `8342b57e` reported `Deleted 0; preserved 125`. After PR #80, run [48206784999](https://github.com/kian-irani/trader-apk-project/actions/runs/48206784999) failed on a 404 for an already-removed Dependabot branch; no branch deletion occurred. The follow-up branch adds a guarded skip.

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
- MT5 فقط‌خواندنی، opt-in و دوگیت است؛ اپ هیچ فرمانی به بروکر نمی‌فرستد و هیچ پوزیشن واقعی را تغییر نمی‌دهد. ثبت/بستن معامله در ژورنال فقط با تأیید کاربر انجام می‌شود.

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
5. بررسی Branch protection و required checks توسط مالک: Ruleset موجود با نام `Allow` و شناسه `28878097` در GitHub API با `enforcement=disabled` و بدون Rule فعال دیده می‌شود؛ endpoint خواندن Branch protection برای اتصال فعلی 403 می‌دهد، بنابراین وضعیت نهایی محافظت main هنوز تأیید نشده است. مالک باید تنظیمات را در GitHub Settings بررسی و Ruleset معتبر با required checks را فعال کند.
6. اجرای Branch inventory نهایی؛ Workflow #184 فقط شاخه‌های کاملاً contained در main را حذف می‌کند و شاخه‌های دارای diff منحصربه‌فرد را حفظ می‌کند.

## نقطه ادامه
1. Main جاری \`765a14ef2ab53b0ee68e6479c8fc6224c055d4bc\`؛ CI \`48260111185\`، CodeQL \`48260111148\`، Docs link \`48260111630\` و cleanup \`48260111092\` همگی PASS هستند.
2. Dependency refresh و cleanup reliability بسته شده‌اند؛ Issueهای #224 و #225 completed هستند و snapshot PR باز صفر است.
3. P0.5 را با تکمیل semantic link/reference graph، تفکیک archive/template/draft از مستندات فعال و refresh کردن branch inventory ادامه بده.
4. Workstreamهای بعدی محصول: UX acceptance و Device QA برای MT5، Health Connect، Backup/Restore، reminders و accessibility؛ تا وقتی گیت‌های NATIVE-10..15/UX کامل نشده‌اند ادعای Production/RC نکن.
5. Owner-only: فعال‌سازی Ruleset، ایجاد milestones، بررسی security alerts، Homepage/Pages reachability و QA فیزیکی.


1. Main جاری `02ddb492b5944fd80471fd7322352ee1fd568543`؛ CI `48206784958`، CodeQL `48206785099`، Docs Sync `147972578168`، Web `48206784954` و Pages `48206784899` PASS هستند؛ cleanup 404 fix در PR #226 pending است.
2. PR #226 را پس از سبزشدن exact-head checks ادغام کن؛ سپس main cleanup را بررسی و در صورت موفقیت Issue #225 را ببند.
3. Issue #224 را با شش Dependabot PR باقی‌مانده ادامه بده.
3. شش Dependabot PR را روی main `02ddb492` refresh کن؛ فقط PRهای سازگار و exact-head green را ادغام کن.
4. تکمیل Phase 0.3–0.7 و owner-only steps؛ تا تکمیل Phase 0 کار Feature جدید شروع نشود.
