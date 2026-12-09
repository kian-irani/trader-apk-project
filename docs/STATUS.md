# وضعیت پروژه — مرجع واحد جاری

> آخرین بازبینی: 2026-12-09؛ main جاری `d569e45e8084277903785a03f3f88a9f4a0c1dcf` پس از ادغام PR #237 است؛ PR #237 تست‌های محافظه‌کارانه MT5 را با exact-head CI/CodeQL/Docs/Dependency/Artwork همگی PASS وارد main کرد؛ cleanup run `48267979150` موفق شد اما ۰ حذف / ۸۲ حفظ داشت؛ ۱۱ شاخهٔ دقیقاً ادغام‌شده اکنون در `SYNC_REPORT.md` با SHA کامل و اثبات reachability ثبت شده‌اند تا اجرای cleanup بعد از ادغام این مستندات بتواند آن‌ها را با گارد مجدد بررسی کند. Post-merge CI `48267978956` و CodeQL `48267979105` روی SHA جاری `d569e45e8084277903785a03f3f88a9f4a0c1dcf` هر دو PASS شدند؛ cleanup `48267979150` نیز PASS با ۰ حذف / ۸۲ حفظ.

> PRهای وابستگی سازگار #228، #229، #231، #232 و #233 ادغام شده‌اند؛ #230 و #227 بستهٔ بدون ادغام و جایگزین‌شده‌اند. Issueهای #224 و #225 بسته شده‌اند.
> مخزن: `kian-irani/trader-apk-project` · شاخهٔ اصلی: `main` · مرجع برنامه: [PLAN.md](PLAN.md) · دامنه: [MASTER_ROADMAP.md](MASTER_ROADMAP.md)

## Current real state
- PR #236 remains open for documentation/reference reconciliation. Its checks are rerun on every latest documentation commit; do not merge until CI, CodeQL, Documentation Link Check, Dependency Review and Artwork all pass on the final head.
- Main: `d569e45e8084277903785a03f3f88a9f4a0c1dcf`؛ PR #235 حالت Loading و روز بدون فعالیت را در Native Today اصلاح کرد، PR #239 پاک‌سازی امن شاخه‌های Squash-merged را اضافه کرد و PR #237 محافظت‌های Parser/انتخاب صریح Close را ادغام کرد.
- وضعیت زندهٔ مخزن پیش از ادغام PR مستندات: **۱ PR باز (#236)، ۱۱ Issue باز، ۸۲ branch ref، ۴ tag، ۴ release و ۱۴ workflow**؛ PRهای #237 و #239 ادغام شده‌اند و #238 closed-unmerged/superseded باقی مانده است.
- سابقهٔ main قبلی `97a654cecc08009ca2d74b2af69d7f99824b27a5`: CI `48262090413`، CodeQL `48262090507` و cleanup `48262090587` PASS شدند (۰ حذف / ۱۳۲ حفظ). این Runها به SHA جاری `41531f82` نسبت داده نمی‌شوند؛ شواهد main جاری در سربرگ و ردیف Post-merge پایین ثبت شده‌اند.
- PR #234: head `3a2d51013b3080459d63b9f28ca67df9f96a284b`، merge SHA `765a14ef2ab53b0ee68e6479c8fc6224c055d4bc`. Exact-head checks: CI `48259490022`، CodeQL `48259490053`، Docs `48259490086`، Dependency Review `48259490004` و Artwork `48259490008` همگی PASS.
- PR #232: `actions/github-script@v9`؛ merge SHA `e78a93963db4f48bbd67ab9bf96a2a66b825c3a0`. Diff نهایی یک خط در یک workflow بود؛ exact-head CI/CodeQL/docs/dependency/artwork و post-merge CI/CodeQL/cleanup همگی PASS شدند.
- PR #233: `actions/setup-java@v6` در ۸ workflow؛ merge SHA `07d7846775a28ac54f2530c4e3ea794b664e27b9` و exact-head checks موفق.
- PR #235: head `ae1cc7bd6c20d9c8c05e43840344505dad78ea6e`، squash merge و main SHA `97a654cecc08009ca2d74b2af69d7f99824b27a5`. Exact-head CI `48261318890`، CodeQL `48261318521`، Docs `48261318686`، Dependency Review `48261318557` و Artwork `48261318977` همگی PASS؛ Android tests، Lint، Room schema و APK artifact upload کامل شدند. Loading/empty state اکنون تفکیک شده‌اند.
- Dependency refreshهای سازگار #228، #229، #231، #232 و #233 تمام شده‌اند. PR #230 (setup-java قدیمی) و #227 (github-script قدیمی) بسته و بدون ادغام ماندند؛ به‌روزرسانی‌های ناسازگار Toolchain از #79، #85، #87 و #88 نیز بسته و شاخه‌هایشان حفظ شده‌اند.
- Issue #224 (وابستگی‌ها) در 2026-12-09 با reason=completed بسته شد؛ بدنهٔ آن برای ثبت درست وضعیت #230/#233 اصلاح شده است. Issue #225 (رفع race در cleanup) نیز پس از PASS شدن پاک‌سازی main بسته شد.
- آخرین Native Preview منتشرشده همچنان `v0.7.0-preview.2` است: unsigned Debug، محدود به Wellness، source SHA `ab14049c2a4ee6d3876e4695b99a947a8aeb5fe9`، workflow `47782662244` و APK SHA-256 `52e33ab771509de463b76cadb2e3ed4695cd0aa33d9c0410a29cdd23ea042185`. این نسخه Production، Play Store یا تأیید Device QA نیست.
- `v0.7.0-preview.1` و `v0.26.0-preview.1/.2` پیش‌نمایش‌های تاریخی Hybrid/WebView/PWA هستند و به برچسب Legacy در GitHub Releases نیاز دارند.
- محصول همچنان Native Kotlin/Jetpack Compose/Room/DataStore و offline-first است؛ WebView/HTML/JS فقط Legacy تاریخی و خارج از Android runtime است.
- ۱۱ Issue باز فعلی مربوط به پذیرش Native/UX/Device QA هستند؛ تنها PR باز #236 همگام‌سازی مستندات است؛ PRهای #237 و #239 ادغام و PR #238 به‌عنوان نسخه تکراری و ضعیف‌تر بسته شد.

## Prioritized micro-task backlog
- [ ] P0.1 — inventory زنده اکنون ۸۲ branch ref است. Cleanup run `48267979150` روی main `d569e45e` با ۰ حذف / ۸۲ حفظ موفق شد؛ ۱۱ شاخهٔ exact-head مربوط به PRهای ادغام‌شده با SHA کامل و merge-reachability در `SYNC_REPORT.md` ثبت شدند و منتظر اجرای guarded cleanup پس از merge مستندات‌اند. سایر شاخه‌های diverged/unique باید per-branch review شوند؛ ممیزی branch-level هنوز کامل نیست.
- [x] P0.2 — Dependency refreshهای سازگار بررسی و ادغام شدند؛ Issue #224 بسته است. #228، #229، #231، #232 و #233 merged؛ #230 و #227 closed-unmerged/superseded؛ #79/#85/#87/#88 closed-incompatible و branch tipها حفظ شده‌اند.
- [x] P0.3a — وضعیت Issueهای فعال بازبینی شد؛ ۱۱ Issue باز باقی مانده‌اند و dependency/cleanup issueها (#224/#225) بسته شده‌اند. هر Issue Native باز باید milestone و label مناسب داشته باشد؛ انتساب milestone همچنان owner-only است.
- [ ] P0.3b — ایجاد NATIVE-10..15، UX و DOCS/PHASE 0 milestone و انتساب Issueها؛ این قابلیت از اتصال فعلی قابل انجام نیست و نیازمند مالک است.
- [ ] P0.4 — بررسی ۱۰ اجرای آخر هر workflow، CodeQL/Dependabot/secret-scanning alerts، Branch Ruleset و دسترسی عمومی Pages؛ تنظیمات امنیتی و Admin نیازمند بررسی مالک است.
- [ ] P0.5 — ممیزی semantic orphan/reference graph کامل نشده است. تعداد مستندات tracked برابر ۴۹ است؛ در نسخهٔ قبلی hub، ۳۲ سند مستقیم فهرست شده بود و این reconciliation تعداد لینک‌های مستقیم به ۴۶ سند را رساند؛ دو مورد PROJECT_STATUS و issues-drafts عمداً فقط در توضیح آرشیو/پیش‌نویس ذکر شده‌اند. مسیرهای legacy، draft، snapshot و template باید از اسناد عملیاتی تفکیک و همهٔ ارجاع‌های داخلی cross-check شوند.
- [x] P0.6 — docs-sync script/CI، PR checklist، bilingual milestone guard، relative-link validation و donation-address guard در main فعال‌اند؛ Documentation sync در CI جاری PASS است.
- [x] P0.7a — guard حذف branch فقط وقتی SHA دقیق tip در `docs/SYNC_REPORT.md` ثبت شده باشد.
- [x] P0.7b — race/404 branch cleanup در PR #226 اصلاح شد؛ run `48262090587` PASS بود.
- [x] P0.7c — پاک‌سازی Squash-merged branches در PR #239 با ثبت exact tip SHA، PR ادغام‌شده به همان main، اثبات reachability و re-fetch پیش از حذف تکمیل شد؛ run `48265932429` تعداد ۵۳ حذف / ۸۲ حفظ را گزارش کرد.
- [ ] NATIVE-10 — QA فیزیکی Notification Access/consent/reconnect/real-format و partial-close safety.
- [ ] NATIVE-11 — QA فیزیکی Backup/Restore/Recovery.
- [ ] NATIVE-12 — صحت گزارش، حساب/ارز و edge caseها.
- [ ] NATIVE-13 — Security، TalkBack، RTL، font scale، contrast، performance و Device QA.
- [ ] NATIVE-14 — ممیزی legacy و smoke test نصب/upgrade روی دستگاه.
- [ ] NATIVE-15 — Release Candidate فقط پس از عبور از تمام Gateهای کیفیت و Device QA.

## Findings
- آخرین main در این snapshot `d569e45e8084277903785a03f3f88a9f4a0c1dcf` پس از PR #237 است؛ PR #235 وضعیت Loading/Empty Today، PR #239 cleanup evidence guard و PR #237 محافظت Parser/انتخاب Close MT5 را وارد main کردند.
- PR #235 exact-head validation: CI `48261318890`، CodeQL `48261318521`، Documentation Link Check `48261318686`، Dependency Review `48261318557` و Artwork `48261318977` همگی PASS؛ تست/لینت/ساخت APK/Room schema و upload artifactها موفق بودند.
- Post-merge روی `41531f82b5e9e0d850c722bfb1c42b564686cdc4`: CI `48265932347`، CodeQL `48265932368` و cleanup `48265932429` هر سه PASS شدند؛ این SHA قبل از ادغام PR #237 است.
- PR #237 head `2247a0665c5db163b7040ff5a2c71bec9ba9c13f` merged as `d569e45e8084277903785a03f3f88a9f4a0c1dcf`; Android CI `48266826595`, CodeQL `48266826760`, Docs `48266826524`, Dependency Review `48266826627` and Artwork `48266826472` all PASS. New regressions reject grouped/malformed numeric notifications and require explicit close-position selection.
- Main post-merge runs on `d569e45e8084277903785a03f3f88a9f4a0c1dcf`: CI `48267978956` PASS, CodeQL `48267979105` PASS, cleanup `48267979150` PASS (0 deleted / 82 preserved). Eleven merged branch tips are now recorded for the next guarded cleanup.
- Dependency refresh کامل است: #228 dependency-review v5، #229 setup-go v7، #231 Robolectric 4.18.1، #233 setup-java v6 و #232 github-script v9 روی current-main baseline ادغام شدند. #230 و #227 closed-unmerged و superseded هستند؛ PR #230 نباید به‌عنوان merged گزارش شود.
- Issue #224 و #225 با reason=completed بسته شده‌اند. بدنهٔ #224 تصحیح شد تا وضعیت واقعی PR #230 (closed-unmerged) و #233 (merged) را نشان دهد.
- شمارش زندهٔ فعلی در main `d569e45e`: ۸۲ branch ref؛ یک PR باز (#236) و ۱۱ Issue باز؛ #237 و #239 ادغام و #238 closed-unmerged/superseded است. Cleanup run `48267979150` با ۰ حذف / ۸۲ حفظ موفق شد؛ ۱۱ exact merged-PR tip اکنون در `SYNC_REPORT.md` ثبت شده‌اند و اجرای بعدی آن‌ها را با گارد مجدد بررسی می‌کند.
- درخت repo شامل ۴۳۱ entry / ۳۳۳ blob و ۱۴ workflow است. آخرین تعداد مستندات داخل `docs/` در ممیزی ساختار ۴۹ است؛ بررسی معنایی همهٔ ارجاع‌ها هنوز کامل نیست.
- P0.5 audit finding: `docs/WEB_PWA.md` متن تاریخی WebView/PWA را به‌عنوان راهنمای فعال عرضه می‌کرد؛ در این PR به‌صراحت آرشیوی می‌شود. `docs/PROFILE-README-SNIPPET.md` لینک Donate را به مسیر ناموجود root اشاره می‌داد؛ مسیر واقعی `docs/community/DONATE.md` است. اسناد `PROJECT_STATUS.md` (compatibility pointer) و `issues-drafts.md` (پیشنهادهای تأییدنشده) عمداً به‌عنوان منابع جاری معرفی نمی‌شوند.
- `docs/README.md` به‌عنوان Documentation hub کامل‌تر می‌شود تا معماری/تصمیم‌ها/فونت‌ها، نقشه و snapshotها، snippet پروفایل، template و release notes تاریخی را تفکیک‌شده فهرست کند.
- شاخهٔ `chore/disable-dependabot-automation` همچنان به‌دلیل یک تغییر سیاستی منحصربه‌فرد حفظ می‌شود؛ زمان‌بندی هفتگی Dependabot بدون تصمیم مالک تغییر نکرده است.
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
- GitHub Administration: بررسی و فعال‌سازی قواعد branch protection/Ruleset برای `main` و required checks. آخرین مشاهدهٔ Ruleset `Allow` با شناسه `28878097` نشان می‌داد `enforcement=disabled` و `rules=[]`؛ تنظیمات Admin از این اتصال قابل تغییر نیست.
- GitHub Issues: ایجاد NATIVE-10..15، UX و DOCS/PHASE 0 milestones و انتساب ۱۱ Issue باز.
- Repository profile: تنظیم Description، Homepage و Topics طبق `docs/REPOSITORY_PROFILE.md` در Settings → General؛ API اتصال current metadata admin را ویرایش نمی‌کند.
- GitHub Pages: استقرار تاریخی موفق بوده؛ مالک باید URL عمومی را در مرورگر مستقل بررسی و در صورت صحت Homepage را تنظیم کند.
- GitHub Releases: `v0.7.0-preview.1` و `v0.26.0-preview.1/.2` را Legacy Hybrid/WebView/PWA برچسب بزند و typo نسخهٔ `.2` را اصلاح کند؛ `v0.7.0-preview.2` را به‌عنوان unsigned Wellness-only Native Debug preview نگه دارد.
- GitHub Security: Dependency Graph، Dependabot alerts/security updates، CodeQL alerts، secret scanning و push protection را در Settings بررسی کند؛ alert endpointها برای این اتصال در دسترس نبودند.
- GitHub Actions: history ده اجرای آخر هر یک از ۱۴ workflow در UI بررسی شود؛ این اتصال فقط repository-wide latest runها را ارائه می‌دهد.
- Branch inventory: آخرین cleanup روی ۸۲ ref، ۰ حذف / ۸۲ حفظ داشت. ۱۱ شاخهٔ دقیقاً مرتبط با PR ادغام‌شده و merge-reachable با SHA کامل ثبت شده‌اند؛ حذف فقط توسط workflow guarded و پس از re-fetch مجاز است. شاخه‌های diverged/unique تا بررسی محتوایی حفظ می‌شوند.
- Production signing secrets در اختیار مالک باقی می‌مانند؛ هیچ secretی وارد repo یا Issue نشود.

## Known issues
- Squash-merged branch cleanup guard در PR #239 پیاده‌سازی شده است: exact head SHA ثبت‌شده، PR هم‌مخزن ادغام‌شده به main، merge commit قابل دسترس و re-fetch قبل از حذف الزامی است. آخرین run `48267979150` پیش از ثبت tipهای جدید ۰ حذف / ۸۲ حفظ داشت؛ ۱۱ tip در `SYNC_REPORT.md` ثبت شده‌اند و منتظر اجرای بعدی workflow هستند.
- Device QA برای MT5 listener lifecycle، Health Connect/DST، Backup/Restore recovery، alarms/Doze، RTL/TalkBack/font scale و performance همچنان باز است.
- UX acceptance شامل Design System/token migration، Settings/Registry، Onboarding/Permission Center، Dashboard، Trading/Reports و Planner flows کامل نشده است.
- P0.5 semantic orphan/reference-graph audit ناقص است؛ درخت و link validation انجام شده، اما همهٔ فایل‌های مرجع/آرشیوی/قالب از نظر inbound references بررسی نهایی نشده‌اند.
- Main Ruleset در آخرین بررسی فعال نبود؛ branch protection و security alert/secret-scanning settings به تأیید مالک نیاز دارند.
- Pages deployment موفق بوده، ولی public reachability مستقل و Homepage هنوز باید توسط مالک بررسی شوند.
- Legacy releaseهای Hybrid/WebView/PWA هنوز به برچسب آرشیوی نیاز دارند.
- Dependabot schedule هفتگی فعال می‌ماند تا مالک دربارهٔ branch سیاستی `chore/disable-dependabot-automation` تصمیم بگیرد؛ فایل `.github/dependabot.yml` تغییر داده نشده است.

## Session log
- 2026-12-09 — PR #237 ادغام شد؛ issue #49 و `METATRADER-LOGGING.md` با تفکیک تست خودکار از Device QA به‌روزرسانی شدند. Main `d569e45e` روی CI `48267978956` و CodeQL `48267979105` هر دو PASS شد؛ cleanup `48267979150` نیز PASS با ۰ حذف / ۸۲ حفظ. ۱۱ merged tip با exact SHA و merge reachability در SYNC_REPORT ثبت شدند.

- 2026-12-09 — inventory زنده به ۱۳۵ branch ref و سه PR باز تغییر کرد. PR #237 (سه تست MT5 برای اعلان‌های گروهی، جداکننده‌های عددی مبهم و انتخاب صریح پوزیشن خروج) و PR #238 (cleanup exact-merged-head با گارد same-repo و inventory SHA) بررسی شدند؛ هر دو ارزش نگهداری دارند و هنگام snapshot Checkهای CI/CodeQL آن‌ها در حال اجرا بودند. STATUS، PLAN و MASTER_ROADMAP به ۳ PR/۱۳۵ branch همگام شدند. Next: تکمیل آمار مقایسه همهٔ ۱۳۵ شاخه، صبر نکردن برای CI بلکه ادامهٔ ممیزی و بازبینی exact-head پیش از ادغام.
- 2026-12-09 — فهرست زندهٔ branch API پس از snapshot قبلی از ۱۳۲ به ۱۳۳ ref رسید. ۱۳ ref جاافتاده (از جمله شاخهٔ جدید همسان با main)، دو tip غیر-main تغییرکرده و tip جاری main ثبت شدند؛ ۶ Dependabot ref قدیمی به‌عنوان absent و چهار نسخهٔ انتشار به‌عنوان tag بازطبقه‌بندی شدند. chore/phase0-repository-sync به‌دلیل diff منحصربه‌فرد (۱۲۶ ahead، ۳۷ فایل) حفظ شد. هیچ refی در این مرحله حذف نشد. Next: refresh metrics همهٔ ۱۳۳ branch و اصلاح cleanup برای squash-merged PRها.
- 2026-12-09 — سه اصلاح مستنداتی بعدی ثبت شد: CHANGELOG برای PRهای #228/#229/#231/#232/#233/#234/#235 به‌روز شد؛ REPO_MAP snapshot را به main `97a654cecc08009ca2d74b2af69d7f99824b27a5` منتقل کرد (بدون تغییر تعداد مسیرهای ثبت‌شده)؛ DESIGN_SYSTEM انتساب فونت موجود در Settings و تست PR #234 را منعکس می‌کند. Next: بازبینی نهایی PR #236 و افزودن مسیر حذف امن برای squash-merged heads.
- 2026-12-09 — نشست جاری: STATUS به main `97a654ce` و PR باز #236 همگام شد؛ ۱۲ branch ref جاافتاده با SHA/date/ahead-behind/file stats در SYNC_REPORT ثبت شدند؛ DESIGN_SYSTEM ادعای قدیمی دربارهٔ نبود font attribution را با شواهد PR #234 اصلاح کرد. Validation نهایی PR #236 پس از این تغییرات لازم است. Next: تکمیل CHANGELOG/REPO_MAP و اصلاح دقیق تشخیص squash-merged PRها در cleanup workflow.
- 2026-12-09 — PR #235 با merge SHA `97a654cecc08009ca2d74b2af69d7f99824b27a5` ادغام شد؛ پنج exact-head Check (CI `48261318890`، CodeQL `48261318521`، Docs `48261318686`، Dependency Review `48261318557`، Artwork `48261318977`) همگی PASS. پس از ادغام، cleanup `48262090587` PASS شد ولی ۰ حذف / ۱۳۲ حفظ ثبت کرد؛ CI `48262090413` و CodeQL `48262090507` در آخرین مشاهده هنوز در حال اجرا بودند. Next: تکمیل snapshot PR #236 برای main جدید و اصلاح cleanup شاخه‌های PR ادغام‌شده.
- 2026-12-09 — PR #233، به‌روزرسانی `actions/setup-java@v6` در هشت workflow، با merge SHA `07d7846775a28ac54f2530c4e3ea794b664e27b9` وارد main شد؛ exact-head checks موفق بودند.
- 2026-12-09 — PR #232، ارتقای cleanup workflow به `actions/github-script@v9`، با merge SHA `e78a93963db4f48bbd67ab9bf96a2a66b825c3a0` وارد main شد. Exact-head CI `48258633110`، CodeQL `48258633189`، Docs `48258633065`، Dependency Review `48258633194` و Artwork `48258633134` همگی PASS؛ post-merge CI `48259314748`، CodeQL `48259314811` و cleanup `48259314817` نیز PASS شدند.
- 2026-12-09 — Issue #224 با reason=completed بسته شد؛ متن آن اصلاح شد تا #230 را closed-unmerged و #233 را merged ثبت کند. Issue #225 نیز پس از PASS پاک‌سازی امن بسته شد.
- 2026-12-09 — PR #234 تست Compose نمایش attribution فونت Vazirmatn/Inter را افزود و UX-01 در PLAN را اصلاح کرد؛ merge SHA/main `765a14ef2ab53b0ee68e6479c8fc6224c055d4bc`. پنج exact-head check موفق شدند؛ post-merge CI `48260111185`، CodeQL `48260111148`، Docs `48260111630` و cleanup `48260111092` نیز PASS شدند. Cleanup: ۰ حذف / ۱۳۱ حفظ.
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

**آخرین main:** `d569e45e8084277903785a03f3f88a9f4a0c1dcf` پس از PR #237؛ CI `48267978956` و CodeQL `48267979105` هر دو PASS؛ Safe cleanup `48267979150` PASS با ۰ حذف / ۸۲ حفظ. یازده exact merged-PR branch tip در SYNC_REPORT برای اجرای guarded بعدی ثبت شده‌اند.

| Workflow | Run | نتیجه |
|---|---:|---|
| Android Debug + Room schema / CI | [48267978956](https://github.com/kian-irani/trader-apk-project/actions/runs/48267978956) | PASS روی main `d569e45e` |
| Legacy JS regression + workflow lint | [48267978956](https://github.com/kian-irani/trader-apk-project/actions/runs/48267978956) | PASS (subjob) |
| Documentation sync guard | [48267978956](https://github.com/kian-irani/trader-apk-project/actions/runs/48267978956) | PASS (subjob) |
| CodeQL Java/Kotlin + JavaScript/TypeScript | [48267979105](https://github.com/kian-irani/trader-apk-project/actions/runs/48267979105) | PASS |
| Safe topic branch cleanup | [48267979150](https://github.com/kian-irani/trader-apk-project/actions/runs/48267979150) | PASS؛ ۰ حذف / ۸۲ حفظ؛ ۱۱ tip اکنون با SHA کامل ثبت شده‌اند |

**Exact-head PR #235:** head `ae1cc7bd6c20d9c8c05e43840344505dad78ea6e`؛ CI `48261318890`، CodeQL `48261318521`، Docs `48261318686`، Dependency Review `48261318557` و Artwork `48261318977` همگی PASS. تست‌ها حالت Loading را از روز خالی تفکیک می‌کنند و برای حالت خالی CTA به Planner وجود دارد.

**Exact-head PR #234:** head `3a2d51013b3080459d63b9f28ca67df9f96a284b`؛ CI `48259490022`، CodeQL `48259490053`، Docs `48259490086`، Dependency Review `48259490004` و Artwork `48259490008` همگی PASS. تغییر Compose test نمایش فونت‌های Vazirmatn/Inter و مجوز SIL OFL 1.1 را در Settings اثبات می‌کند.

**Post-merge dependency evidence:** پس از #232 روی main SHA `e78a93963db4f48bbd67ab9bf96a2a66b825c3a0`، CI `48259314748`، CodeQL `48259314811` و cleanup `48259314817` همگی PASS شدند؛ cleanup تعداد ۰ حذف / ۱۲۹ حفظ ثبت کرد. جزئیات زنجیره در `docs/SYNC_REPORT.md` آمده است.

## Pull Requests

### ادغام‌شده در زنجیرهٔ جاری
| PR | تغییر | نتیجه |
|---:|---|---|
| #226 | 404-safe branch cleanup race fix | Merged؛ cleanupهای بعدی PASS |
| #228 | `actions/dependency-review-action@v5` | Merged |
| #229 | `actions/setup-go@v7` | Merged |
| #231 | Robolectric `4.18.1` | Merged |
| #232 | `actions/github-script@v9` | Merged؛ SHA `e78a93963db4f48bbd67ab9bf96a2a66b825c3a0` |
| #233 | `actions/setup-java@v6` در ۸ workflow | Merged؛ SHA `07d7846775a28ac54f2530c4e3ea794b664e27b9` |
| #234 | Settings font attribution Compose regression | Merged؛ merge SHA `765a14ef2ab53b0ee68e6479c8fc6224c055d4bc` |
| #235 | Today loading + explicit empty-state regression | Merged؛ main SHA `97a654cecc08009ca2d74b2af69d7f99824b27a5` |
| #239 | Evidence-based squash-merged branch cleanup | Merged؛ main SHA `41531f82b5e9e0d850c722bfb1c42b564686cdc4`; cleanup run `48265932429` deleted 53 / preserved 82 |

### وضعیت PRهای باز
تنها PR باز فعلی #236 مستندسازی/ممیزی ارجاع‌هاست. PR #237 تست‌های grouped notification و انتخاب صریح Close با merge SHA `d569e45e` ادغام شد؛ PR #239 نیز ادغام و PR #238 بستهٔ بدون ادغام/superseded باقی می‌ماند. PRهای #227 و #230 نیز بستهٔ بدون ادغام هستند؛ #79، #85، #87 و #88 به‌دلیل ناسازگاری مستقل Toolchain بسته شدند و branch tipهایشان حفظ شده است.

## GitHub Issues

**۱۱ Issue باز** در snapshot main فعلی وجود دارد؛ همگی مربوط به Native feature acceptance، UX و Device QA هستند:
#52 (Design System/accessibility)، #50 (Health Connect pagination/time mapping)، #49 (MT5 queue reliability)، #48 (MT5 pending-event preservation)، #47 (Settings QA)، #46 (Health Connect device QA)، #45 (MT5 lifecycle QA)، #44 (onboarding/settings QA)، #32 (device QA/runtime parity)، #31 (UX umbrella) و #4 (Today acceptance).

Issue #224 (dependency refresh) و #225 (cleanup 404 race) در 2026-12-09 با reason=completed بسته شدند. Issue #51 پس از تست‌های Native trade form در PR #183 بسته شد؛ #53، #29، #2 و #30 نیز not planned/Legacy هستند. شرح و معیار پذیرش هر Issue باید از همان Issue جاری خوانده شود.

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
4. تصمیم مالک دربارهٔ ادامهٔ schedule هفتگی Dependabot و شاخهٔ سیاستی disable؛ Toolchain ارتقا داده نشود مگر با compatibility matrix.
5. بررسی Branch protection و required checks توسط مالک: Ruleset موجود با نام `Allow` و شناسه `28878097` در GitHub API با `enforcement=disabled` و بدون Rule فعال دیده می‌شود؛ endpoint خواندن Branch protection برای اتصال فعلی 403 می‌دهد، بنابراین وضعیت نهایی محافظت main هنوز تأیید نشده است. مالک باید تنظیمات را در GitHub Settings بررسی و Ruleset معتبر با required checks را فعال کند.
6. اجرای Branch inventory نهایی؛ Workflow #184 فقط شاخه‌های کاملاً contained در main را حذف می‌کند و شاخه‌های دارای diff منحصربه‌فرد را حفظ می‌کند.

## نقطه ادامه
1. Main جاری `41531f82b5e9e0d850c722bfb1c42b564686cdc4` پس از PR #239 است؛ CI `48265932347` و CodeQL `48265932368` در حال اجرا در آخرین مشاهده؛ cleanup `48265932429` PASS (۵۳ حذف / ۸۲ حفظ).
2. Dependency refresh و cleanup reliability بسته شده‌اند؛ Issueهای #224 و #225 completed هستند؛ PR #236 فقط مستندات/ممیزی ارجاع‌ها را همگام می‌کند.
3. P0.5 را با تکمیل semantic link/reference graph، تفکیک archive/template/draft از مستندات فعال و refresh کردن branch inventory ادامه بده.
4. Workstreamهای بعدی محصول: UX acceptance و Device QA برای MT5، Health Connect، Backup/Restore، reminders و accessibility؛ تا وقتی گیت‌های NATIVE-10..15/UX کامل نشده‌اند ادعای Production/RC نکن.
5. Owner-only: فعال‌سازی Ruleset، ایجاد milestones، بررسی security alerts، Homepage/Pages reachability و QA فیزیکی.
