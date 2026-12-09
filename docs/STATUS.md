> آخرین بازبینی: 2026-12-10؛ main بررسی‌شده `cc294881ceadeced97cde830d91bda64c059f00d` است. چهار workflow اخیر main (CI، CodeQL، Documentation link check و Safe topic branch cleanup) موفق‌اند.
> PR #293 باز و ادغام‌نشده است؛ head آن `349c47743dfdbe5da4670c9bfd1dac0aeb3cd92c` است. نتایج قبلی به این head تعمیم داده نمی‌شوند و exact-head checks نهایی باید دوباره تأیید شوند.
> اولویت اجرایی: تکمیل موتور MT5، سپس قالب‌های خودکار برنامه‌ریز، سپس Welcome/Onboarding و Settings، و در پایان یکپارچگی UI/UX و تست.
> قابلیت‌های جدید در این محدوده هنوز Planned هستند؛ وجود آن‌ها در Roadmap به معنی پیاده‌سازی یا آماده‌بودن برای انتشار نیست.
> انتشار RC/عمومی همچنان به پذیرش واقعی روی Galaxy A53، چرخه‌عمر مجوزها، MT5، Health Connect، Backup/Restore، RTL/TalkBack و Doze وابسته است.


## Owner-approved detailed execution backlog — 2026-12-10

- تغییرات برنامه تکمیلی در شاخه PR مستندات قرار دارند و تا ادغام، بخشی از main محسوب نمی‌شوند.
- The plan contains granular IDs MT5-01.1…MT5-05.5, PLAN-01.1…PLAN-05.3, ONB-01.1…ONB-03.2, SET-01.1…SET-03.2 and UX/QA acceptance tasks. See PLAN section 4A.
- docs/LEGACY-WEBVIEW-ANALYSIS.md records the independently readable index.html feature audit: Today, checklist, journal, rules, positions, reports, advanced analytics, routine builder, ICS, localStorage, browser notifications, backup/restore and the external XAUUSD quote path (excluded from Native).
- `my-project.zip` مستقیماً استخراج شد: ۳۵ ورودی، 618,739 بایت، SHA-256 `dceeca8aaccd46834964e57c7a9d18869a959ec5708e2c92dd808b8b308ae166`. MtListener.java، mt.js، tests/mt.js، MainActivity.java، Alarms.java، Manifest و index.html بررسی شدند؛ SCOPE-02.1، .3، .4 و .7 تکمیل‌اند.
- گپ‌های جدید در PLAN ثبت شده‌اند: DEAL خروج بدون profit، null در برابر صفر، ticket در close، replay نامرتب تک‌به‌تک، collision، ترتیب locale، history تغییر SL/TP و privacy. ریزتسک‌های Planner نیز defaultهای Legacy، قالب‌ها، DST و چرخه عمر Alarm را پوشش می‌دهند.
- نتیجه بررسی دقیق CI فقط به SHA همان PR معتبر است؛ پس از هر تغییر مستندات باید Checkها روی آخرین head دوباره اجرا شوند.

## Current state — 2026-12-10

- ممیزی مستقیم ZIP تکمیل شد؛ SCOPE-02.1، SCOPE-02.2، SCOPE-02.3، SCOPE-02.4 و SCOPE-02.5 در PLAN علامت Done شده‌اند. ساخت fixtureهای Kotlin و regression parity هنوز باز است.
- Native parser در حال حاضر grammar عمومی ORDER/DEAL را می‌پذیرد؛ Operationهای Legacy، Market/Limit/Stop/Stop Limit، based-on-order ticket و Position Modified old→new را پشتیبانی نمی‌کند.
- Legacy matching با چهار رقم آخر حساب و انتخاب candidate اول ابهام‌پذیر است؛ این رفتار نباید به Native منتقل شود. Native باید تطبیق قطعی و Review برای ambiguity داشته باشد.

- آخرین تغییرات Native شامل هسته Planner، Settings/Onboarding، MT5 NotificationListener و inbox، Health Connect، Backup/Restore و صفحات اصلی است؛ پذیرش فیزیکی و پوشش کامل UX هنوز باز است.
- MT5 فعلی دریافت اعلان با رضایت دوگانه، parsing محدود، dedupe و صف Review را دارد؛ تشخیص کامل نوع سفارش، operationها، Position Modified، تغییرات SL/TP و تطبیق خودکار ticket محور هنوز انجام نشده است.
- Planner فعلی task، recurring item و checklist را پشتیبانی می‌کند؛ کاتالوگ قالب‌های داخلی و تولید/بازتنظیم خودکار برنامه هنوز انجام نشده است.
- Onboarding و Settings پایه وجود دارند؛ Welcome معرفی‌محور، راه‌اندازی هدایت‌شده کامل و تنظیمات جامع در محدوده مصوب Planned هستند.
- بسته اولیه WebView فقط مرجع استخراج رفتار و fixture است؛ WebView/HTML/JavaScript به Runtime Native بازنمی‌گردد.
- Room schema در سورس فعلی v7 است؛ هر تغییر بعدی Room باید migration، snapshot تولیدشده، تست حفظ داده و ارتقای سازگاری Backup/Restore داشته باشد.
- CI روی main باید پس از تکمیل اجرای جاری دوباره بررسی شود؛ هیچ وضعیت سبزی از اجرای هنوز در حال انجام نتیجه‌گیری نمی‌شود.
- Release blockers: grant/revoke مجوزها، restart/reconnect Listener، payload واقعی MT5 و privacy، Health Connect provider، SAF restore، alarms/Doze/reboot/timezone، RTL/TalkBack/font scale/performance و install/upgrade روی Galaxy A53.

## Historical snapshot (superseded by the current state above)

- PR #264 کارت‌های خلاصه گزارش‌های معاملاتی را اضافه کرد؛ CI و CodeQL روی exact head `7e47620de485804ac0ba4780f423f6d0851ecc43` PASS؛ merge SHA `5afeb776c95e33775fd20b84109626fc3295f7c4`.
- PR #267 اجزای Design System را در صفحات Personal اعمال کرد؛ merge SHA `cf9a91b3c49ed45d83d6fae6043c26e7ae900a51`.
- PR #268 هدرها و پیام‌های وضعیت Life و Wellness را با اجزای مشترک همسان کرد؛ merge SHA `72eacb6b8e4f325d8ac76a5bfae29189be0d5e1b`.
- PR #269 داشبورد Today را به SectionHeader و EmptyState مشترک منتقل کرد؛ ادغام‌شده.
- PR #270 گزارش‌های زندگی و مالی را با MetricCard و SectionHeader مشترک همسان کرد؛ exact-head checks PASS؛ merge SHA `a2a393844fcd2a03ccc7a7b31bdd819e5762347d`.
- PR #272 پاک‌سازی شاخه‌ها را در برابر خطاهای گذرای API مقاوم کرد؛ تمام exact-head checks PASS؛ merge SHA `f9fe6a95be546990ba5e3a8cadb5228f2aead31f`.
- PR #271 هدرهای بخش Trading و Reports را همسان می‌کند؛ Android Debug + Room schema هنوز در حال اجراست.
- PR #273 هدرهای Onboarding و Settings را همسان می‌کند؛ Android Debug + Room schema و تحلیل Kotlin هنوز در حال اجراست؛ CodeQL نتیجه neutral دارد و نیازمند بررسی نهایی است.
- Main: آخرین merge ثبت‌شده `df1db0c9bb595ac0e68ef9ec4db25e67d273ea3c`; PRهای #246 تا #259 از جمله #258 (RTL صریح در آزمون‌های font scale 1.3x برای Today و Trading) و #259 (رگرسیون دو مرحله رضایت MT5) و #255 (نمایش حساب ژورنال در MT5 close import)، #256 (توکن‌های معنایی فاصله‌گذاری) و #257 (آزمون font scale 1.3x برای Today و Trading) ادغام شده‌اند.
- #251: آزمون Compose برای Sleep/Habits بدون Planner، Study-only و Fitness-only Wellness، و empty state برای Wellness بدون ماژول فعال؛ تمام exact-head checks PASS.
- #246: Compose regression برای Today تضمین می‌کند ورودی‌های Life، Wellness و Personal در زمان غیرفعال‌بودن Planner همچنان نمایش داده و callback متناظر را اجرا کنند.
- #248: Registry اصلاح شد؛ Sleep، Habits، Fitness، Study و Personal مستقل از Planner هستند؛ Journal→Trading و Reports→Planner+Trading حفظ شده‌اند.
- #249: مستندات A–J، وضعیت زنده و inventory دقیق SHA شاخه‌ها همگام شدند.
- #251: screen-level regressions استقلال Life و Wellness از Planner اضافه شد؛ هیچ کد production، schema، dependency، permission یا MT5 behavior تغییر نکرد.
- #255: در انتخاب Close Import، alias حساب ژورنال کنار هویت masked حساب MT5 برای هر candidate نمایش داده می‌شود؛ تست Compose برای دو حساب هم‌نماد افزوده شد.
- #256: فاصله‌گذاری `AppNavigation` و `FullAppBackupScreen` به `TraderSpacing` منتقل شد؛ توکن‌های `formGap` و `sectionGap` و تست مقیاس توکن‌ها افزوده شدند.
- #257: تست‌های Compose/Robolectric برای دسترسی‌پذیری Today و Trading در font scale برابر 1.3x اضافه شدند؛ PR با merge SHA `a180805f0c787c87494eff6e4d01ba4e550835b1` ادغام شد.
- #258: جهت RTL در دو regression مربوط به font scale 1.3x برای Today و Trading صریحاً در CompositionLocal تنظیم و assert شد؛ merge SHA `cf62a74de8f76a95efa1aa1b00ffeedcdb6fa23e`.
- #259: تست Settings تأیید می‌کند لینک تنظیمات Notification Access تا فعال‌شدن رضایت داخل برنامه غیرفعال است و مقدار رضایت هنگام Save ذخیره می‌شود؛ بدون اعطای خودکار مجوز یا تغییر capture؛ merge SHA `df1db0c9bb595ac0e68ef9ec4db25e67d273ea3c`.
- Exact-head #248: Android CI، CodeQL هر دو زبان، Dependency Review، Documentation Link Check و Artwork PASS؛ post-merge CI `48300532780` و CodeQL `48300532697` PASS.
- Exact-head #249: Android CI، CodeQL هر دو زبان، Dependency Review، Documentation Link Check و Artwork PASS؛ post-merge CI `48301797829`، CodeQL `48301797881`، Documentation Link Check `48301798080` و cleanup `48301797768` PASS.
- Safe cleanup: `48308431941` حذف ۲ / حفظ ۷۳؛ فقط شاخه‌های دقیق PR #250 و #251 حذف شدند؛ شاخه‌های واگرا/منحصربه‌فرد حفظ شدند.
- ۱۱ Issue باز Native UX/Device acceptance: #4، #31، #32، #44، #45، #46، #47، #48، #49، #50، #52؛ موارد فیزیکی به‌عنوان Done ثبت نشده‌اند.
- MT5 close import automated regressions: ambiguity/safe selection (#237)، breakeven و out-of-order (#242)، hedged explicit position selection (#244) پوشش داده شده‌اند؛ grant/revoke/reconnect/restart و raw-payload privacy QA واقعی باز است.
- Health Connect، Backup/Restore، permission lifecycle، RTL/font-scale/TalkBack، reminders/Doze و performance به پذیرش روی دستگاه واقعی نیاز دارند؛ CI جایگزین Device QA نیست.
- Runtime همچنان Kotlin/Compose/Room/DataStore است؛ WebView/HTML/JS از Android runtime حذف شده و خارج از Scope اپ است.

## Phase-by-phase acceptance audit — 2026-12-09 (post PR #259)
پیاده‌سازی ادغام‌شده معادل پذیرش نهایی فاز نیست. وضعیت زیر از سورس، تست‌ها، PRهای ادغام‌شده و Issueهای باز استخراج شده است.

| فاز | وضعیت پیاده‌سازی | مانده واقعی برای خروج |
|---|---|---|
| A — Product & Architecture | پایه Native تکمیل؛ Kotlin/Compose، Room، DataStore، Repository و Toolchain در main | فقط کنترل پیوسته کیفیت و سازگاری؛ تغییر Toolchain نیازمند compatibility matrix است |
| B — Onboarding, Settings & Permissions | یکپارچه؛ ناسازگاری dependency ماژول‌ها در #248 رفع و تست شده | denied/revoked، بازگشت از تنظیمات Android، resume/skip، timezone، Permission Center و TalkBack روی دستگاه؛ regression خودکار dual-consent برای MT5 در #259 افزوده شد؛ #44/#47 |
| C — Life Core | ورودی‌های مستقل Life/Wellness/Personal در #246 و registry مستقل از Planner در #248 پوشش داده شدند | چرخه end-to-end برنامه/یادآور/ثبت، حالت خطا، timezone/DST، restart و Health Connect واقعی؛ #4/#46/#50 |
| D — Trading Journal & Risk | هسته پیاده‌سازی‌شده؛ پذیرش UX/محاسبات باز | محاسبات گزارش، حساب/ارز، edge case عددی، فیلتر/جزئیات/فرمت و UX نهایی؛ #31/#52 |
| E — MT5 Read-only | pipeline و محافظت‌های واردسازی ادغام‌شده؛ #237/#242/#244 | grant/revoke مستقل، force-stop/restart، reconnect، قالب واقعی اعلان و اثبات عدم ذخیره/Log متن خام؛ تست consent gate در #259 اضافه شد اما QA فیزیکی lifecycle همچنان باز است؛ #45/#48/#49 |
| F — Backup & Restore | پیاده‌سازی و تست خودکار ادغام‌شده؛ encryption، SAF و crash recovery در کد | قطع فرایند، رمز/فایل خراب، داده بزرگ، Reminder و restore واقعی روی گوشی؛ #32 |
| G — Reports & Behavioral Review | گزارش‌های پایه ادغام‌شده | صحت محاسبات، مرز بازه/زمان، ارز و حساب، داده خالی/نامعتبر و UX نهایی |
| H — Security, Accessibility & Performance | جزئی؛ CodeQL و تست‌های semantic/contrast/font-scale بخشی از پوشش خودکارند | ممیزی جامع امنیت/حریم خصوصی، RTL/LTR کامل، TalkBack، focus، touch target، scale 1.0/1.3/1.8 (Today و Trading دارای regression خودکار 1.3x با assert صریح RTL در #257/#258 و پوشش‌های قبلی 1.8/2.0x هستند؛ سایر مقصدها هنوز نیازمند پوشش‌اند) و performance روی دستگاه؛ #31/#52 |
| I — Native Parity & Legacy Retirement | مرز Runtime بومی تکمیل؛ WebView Activity/JS bridge از APK حذف شده‌اند | ممیزی dependency/artifact، نصب/ارتقا، restart، reminders، backup و smoke روی گوشی؛ #32 |
| J — Release Candidate & Preview | مسدود | عبور از تمام Gateهای A–I، پذیرش دستگاه، artifact provenance و تأیید انتشار؛ Preview موجود فقط Wellness-only و unsigned Debug است |

## Prioritized micro-task backlog
- [x] P0.1 — Snapshot فعلی ۷۳ ref (main + ۷۲ شاخه، به‌جز شاخهٔ جاری مستندات) با tip SHA دقیق در docs/SYNC_REPORT.md ثبت شد.
- [x] P0.2 — پس از merge PR #248 فهرست زنده PRهای باز خالی بود؛ شاخه‌های مستقل و policy branches فقط با diff/PR association حفظ می‌شوند و شاخه‌های ادغام‌شده صرفاً از طریق exact-SHA cleanup حذف خواهند شد.
- [x] P0.3a — Triage all 13 open issues, ensure each has a label and link every open PR to its tracking issue; close only proven duplicates/obsolete records.
- [ ] P0.3b — Create NATIVE-10..15, UX and DOCS/PHASE 0 milestones and attach all open issues; milestone creation/assignment is owner-only.
- [ ] P0.4 — Verify the last ten runs per workflow, CodeQL/Dependabot/secret-scanning alerts and branch rulesets. Pages deployment succeeded on main; owner should confirm public reachability and set repository homepage.
- [ ] P0.5 — Finish semantic orphan/reference-graph audit. Completed and recorded: 333-file/431-entry tree map, duplicate-basename review, no files over 1 MiB, README parity, BUILDING/BUILD_AND_TEST and CONTRIBUTING pointers, and tracked Markdown/HTML/XML relative-link validation.
- [x] P0.6 — Add docs-sync script and CI job, PR template checklist, bilingual milestone-state guard, relative-link validation and donation-address guard; main docs-sync passed.
- [x] P0.7a — Require exact branch tip SHA to be present in docs/SYNC_REPORT.md before deletion; guard is on main.
- [x] P0.7b — guard مربوط به 404 و regression validator روی main ادغام شده‌اند؛ run `48299182537` با حذف ۱۶ و حفظ ۷۳ موفق شد؛ run `48300532638` نیز با ۰ حذف / ۷۴ حفظ موفق بود، چون snapshot به‌روزرسانی نشده بود.
- [ ] NATIVE-10 — تست‌های خودکار close edge cases در #237/#242/#244 ادغام شده‌اند؛ QA فیزیکی access/consent/reconnect/قالب واقعی و payload-redaction باقی است.
- [ ] NATIVE-11 — پیاده‌سازی و تست خودکار ادغام شده؛ QA واقعی SAF، رمز، خرابی فایل و recovery باقی است.
- [ ] NATIVE-12 — گزارش‌ها ادغام شده‌اند؛ صحت محاسبات، جداسازی حساب/ارز و edge caseها باید بازبینی شود.
- [ ] NATIVE-13 — Security, TalkBack, RTL, font scale, contrast, performance and device QA.
- [ ] NATIVE-14 — حذف WebView از Runtime تأیید شده؛ dependency/artifact audit و install/upgrade/device smoke باقی است.
- [ ] NATIVE-15 — Release-candidate gates only after all quality/device acceptance.

## Findings
- PR #223 merged at `8342b57e420c55077088b0f1cccffacd81d55b`; README files link mutable status to this document, docs-sync guard, CODEOWNERS, PR checklist, SHA-gated cleanup and repository map are on main. PR #80 then merged the `setup-python@v7` refresh.
- Baseline inventory and compare/date metrics are complete for all 125 branch refs; see `docs/SYNC_REPORT.md`. Current map has 431 tree entries / 333 blobs; semantic orphan/reference audit remains open.
- Main cleanup run `48205475168` passed with `Deleted 0; preserved 125`. After PR #80, run `48206784999` failed because the Dependabot branch disappeared between inventory and comparison; log confirms zero deletions. The 404 skip and validator guard are in the follow-up branch.
- Root `CONTRIBUTING.md` and `docs/CONTRIBUTING.md`, and `docs/BUILDING.md` and `docs/BUILD_AND_TEST.md`, are complementary and now cross-link.
- `.github/dependabot.yml` still schedules weekly Gradle and GitHub Actions updates. PR #202 is closed unmerged; branch `chore/disable-dependabot-automation` remains one commit ahead/17 behind and deletes only the config. Preserve it until the owner decides whether scheduled updates should be disabled.
- Repository description/topics are empty; Pages deployment run `48206784899` succeeded at `https://kian-irani.github.io/trader-apk-project/`; browser-level reachability and GitHub security alert settings remain owner-verification items.
- All 14 workflow files now have explicit permissions and concurrency groups.

## Decisions & Assumptions
- Keep `main` immutable except through reviewed PRs; no force-push or history rewrite.
- Preserve every branch until SHA/date/diff/PR association are recorded and its content is proven merged or superseded.
- No branch will be deleted based only on age, name, or a stale cleanup report.
- Keep Dependabot configuration unchanged until all open bot PRs and the unmerged disable branch are reconciled; do not re-enable or disable automation by guess.
- `docs/STATUS.md` is the mutable status source; SYNC_REPORT and REPO_MAP are dated audit snapshots with explicit snapshot SHAs.
- The app remains offline-first and Native-only; no broker credentials, order execution, network sync or health-data transmission.

## Owner-only actions
- Physical Samsung Galaxy A53 QA: MT5 notification permissions/consent/revoke, real notifications, backup SAF restore, Health Connect, alarms/Doze/reboot, RTL/font scale/TalkBack and performance.
- GitHub Administration: verify/enable main ruleset and required checks; connector cannot safely alter branch protection settings.
- Repository profile: set description, homepage and topics from `docs/REPOSITORY_PROFILE.md` in Settings → General; connector cannot update repository metadata.
- GitHub Pages: deployment run `48206784899` succeeded for main SHA `02ddb492b5944fd80471fd7322352ee1fd568543` and reported the URL above. Open it in a browser to confirm public reachability; the web lookup in this session could not fetch it.
- GitHub Releases: mark `v0.7.0-preview.1` and `v0.26.0-preview.1/.2` as Legacy Hybrid/WebView/PWA, correct the `.2` release-note version typo, and preserve `v0.7.0-preview.2` as Wellness-only unsigned Native Debug preview; release editing is unavailable to this integration.
- Branch deletion: the connector has no delete-ref action. In **Code → Branches**, verify SHA and absence of an open PR, then delete `maintenance/branch-hygiene-automation` (`e0e4cbfa131b218d9de8ee07ea253e64d81c3cc6`) because PR #184/current main supersedes its unique changes, and `chore/phase0-repository-sync` (`395613ca72262a626d9d5619fe30a369885559de`) because PR #223 is merged. Do not delete `chore/disable-dependabot-automation` or the preserved incompatible dependency branches.
- Social preview: upload the 1280×640 rendered image from `assets/social-preview.svg` through Settings → General → Social preview; the integration cannot upload it.
- GitHub Security: verify Dependency Graph, Dependabot alerts/security updates, CodeQL alert state, secret scanning and push protection in Settings → Code security and analysis; alert endpoints are unavailable to this integration.
- GitHub Issues: create NATIVE-10..15, UX and DOCS/PHASE 0 milestones and attach all active issues; milestone creation is unavailable to this integration.
- GitHub Actions: inspect the last 10 runs for each of the 14 workflows in the Actions UI; the integration only exposes the latest 100 repository-wide runs, not a reliable per-workflow history.
- Production signing secrets remain owner-controlled; no signing secret is to be committed.

## Known issues
- Baseline branch comparisons and dates are complete for all 125 branches; PR #223's SHA-recording cleanup guard is active. Main cleanup run `48205475168` preserved all 125 branches and deleted zero.
- Six remaining Dependabot PRs are stale (42–101 commits behind) and tracked by Issue #224; they must be refreshed and tested on exact current-main heads before merge.
- Cleanup run `48206784999` failed on HTTP 404 for an already-removed Dependabot branch; no deletion occurred. PR #226 contains a 404 skip plus a validator regression guard; Issue #225 remains open until the next main cleanup run passes.
- Public Pages reachability and GitHub security alert/secret-scanning settings remain owner-verification items; deployment itself succeeded.
- Native physical-device QA remains open; CI is not device QA.

## Session log
- 2026-12-09 — PR #80 merged as `02ddb492b5944fd80471fd7322352ee1fd568543` after six exact-head checks passed; its Dependabot branch auto-deleted. Main CI `48206784958`, CodeQL `48206785099`, Docs `147972578168`, Web `48206784954` and Pages `48206784899` passed. Cleanup `48206784999` failed safely on an HTTP 404 race (zero deletions); PR #226 adds skip + validator regression guard. Next: verify PR #226 exact-head CI/CodeQL and rerun main cleanup after merge.
- 2026-12-09 — Merged PR #221, PR #223 (`8342b57e`) and PR #80 (`02ddb492`); issue #222 closed; open state now 7 PRs / 13 issues / 125 branches. Main CI `48206784958`, CodeQL `48206785099`, Docs Sync `147972578168`, Web `48206784954` and Pages `48206784899` passed. Cleanup run `48206784999` failed safely on an already-removed Dependabot branch (zero deletions); 404 guard is in PR #226. Next: merge cleanup fix, refresh six Dependabot PRs and finish orphan audit.

## خلاصه اجرایی

پروژه یک اپلیکیشن جامع **Native Android** با Kotlin و Jetpack Compose است. WebView و JavaScript Bridge جزو Runtime نیستند و هیچ قابلیت جدیدی روی WebView/HTML/JS/PWA ساخته نمی‌شود. Life Planner هسته محصول است؛ Trading و MT5 ماژول‌های مکمل هستند.

- NATIVE-01 تا NATIVE-09 در main ادغام شده‌اند.
- NATIVE-10 هسته Capture/Review را دارد اما parser و تطبیق خودکار کامل نیست؛ NATIVE-11/12 هسته Backup و Reports را دارند و QA/پذیرش نهایی باز است.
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
| NATIVE-10 | Partial; parser/matching parity and physical lifecycle QA open | NotificationListener، dual consent، MT5 inbox، review/edit/discard و confirmed import؛ order type/operation، SL/TP change tracking و ticket-based matching هنوز Planned هستند |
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

## نقطه ادامه — بازبینی 2026-12-09

1. PRهای #273، #275، #276، #277، #278، #279، #280 و #282 با بررسی‌های exact-head موفق ادغام شدند. merge SHAها: #273 `61e0ea3e7e2502324110e6c948b943c786be3da7`؛ #275 `49c210552b36251084bbca4eaa952b74662a10b7`؛ #276 `25abe241ea5289d06eb7c0193d8fcdba7bea42df`؛ #277 `a6df89495f4b6cd4577abdd17eeb02dd184eba58`؛ #278 `ff0528ff6e6fd7272b4330ce33c0954f79ed0892`؛ #279 `5d1fd1e5f095dd857c0c1cb827495a3bb210d10`.
2. PR #280 با موفقیت ادغام شد (merge SHA: `a92c5b72eab2e1ce7ba26779d53b84d7d23de65f`). PR #282 نیز مستندات STATUS/PLAN/ROADMAP را به‌روزرسانی و با موفقیت ادغام کرد (merge SHA: `e52015b1f5ebb4f705443d5a19736750873ab074`).
3. پس از ادغام PR #285، main روی SHA `905f8d82515d60044a2c76f58075f6b25686a152` قرار گرفت. CI، Android Debug + Room schema و CodeQL روی این SHA در حال اجرا هستند؛ نتیجه نهایی باید روی همین SHA بررسی شود.
4. PR #285 با موفقیت ادغام شد (merge SHA: `905f8d82515d60044a2c76f58075f6b25686a152`). تست Compose تأیید می‌کند فیلتر ۷روزه معاملات قدیمی‌تر را حذف می‌کند و گزینه «همه» کل سابقه را نمایش می‌دهد. PRهای #283 و #284 بسته و بدون ادغام باقی ماندند.
5. گام بعدی: تکمیل تست‌های مرزی گزارش معاملات و مالی، سپس Security/Accessibility و Native parity.
6. Gateهای فیزیکی همچنان مالک‌محورند: Galaxy A53 برای MT5 permission/consent/reconnect و redaction، Health Connect، SAF backup/restore، reminders/Doze/reboot، RTL/TalkBack و performance.
7. هیچ نسخه Release Candidate یا Production تا عبور از Gateهای A–I و ثبت provenance، source SHA و SHA-256 قابل اعلام نیست.

## Repository continuation — 2026-12-09
- PR #273 (Onboarding/Settings shared headers), #275 (Backup shared components) and #276 (RTL/font-scale feature inventory correction) are merged; their merge SHAs are recorded above. This historical handoff is superseded by the current status section.
- `docs/FEATURES.md` reflects merged RTL/font-scale regressions #257/#258; full destination coverage, TalkBack and physical-device acceptance remain open.
- Physical acceptance remains owner/device dependent: Samsung permission lifecycle, MT5 notification capture/redaction, Health Connect, SAF backup/restore, alarms/Doze/reboot, accessibility and performance.

- PR #273 (Onboarding/Settings shared headers) squash-merged: `61e0ea3e7e2502324110e6c948b943c786be3da7`.
- PR #275 (Backup shared components) squash-merged: `49c210552b36251084bbca4eaa952b74662a10b7`.

- PR #280 squash-merged: `a92c5b72eab2e1ce7ba26779d53b84d7d23de65f`; Today dashboard header now has a stable Compose regression assertion.
- PR #283/#284 were superseded and closed without merging. PR #285 merged at `905f8d82515d60044a2c76f58075f6b25686a152` with a Compose regression for 7-day and all-history report filters.

- PR #282 merged at `e52015b1f5ebb4f705443d5a19736750873ab074`; STATUS/PLAN/ROADMAP were refreshed.
- PR #285 merged after all nine exact-head checks passed, including Android Debug + Room schema, CodeQL, Dependency Review, documentation checks and workflow validation. Production report calculations were unchanged.
- PR #283/#284 are closed and unmerged; PR #285 is merged.
