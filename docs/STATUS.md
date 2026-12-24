# وضعیت جاری پروژه
State: Active delivery — Native Android، Persian-first و Offline-first.
Main baseline: VERSION 1.0-dev · Room schema v15 · full-app backup codec v12.
Room artifact: generated snapshots 1..15 are committed by KSP autorecord; Room v15 matches the source schema.
CI: Fast Gate passes on current main: 493 tests / 72 class reports, 0 failures/errors/skips; Debug APK and Room snapshots 1..15.
GitHub Settings: branch-protection and dependency-review access are blocked by HTTP 403; see Needs-User.

## Milestone states
| شناسه | وضعیت نرمال‌شده | خروجی باقی‌مانده |
|---|---|---|
| TRADE-EDIT A/B1 | Implemented | Room v15، migration، revision history و backup v12. |
| TRADE-EDIT B2/C | Implemented | stateless content، host-state/callbacks و closed-edit/manual-mark wiring در TradingScreen تکمیل؛ Dialog-window checks فقط Heavy. |
| M3-M4 | Implemented | تمام معیارهای domain، Room v15، backup v12، repository، profile UI، trade-editor sizing preview و گزارش جداگانهٔ هر profile/currency روی Fast Gate دقیق سبز هستند. |
| NATIVE-10 / MT5 | Partial | Inbox، exact account+source-ticket matching و auto-apply محدود به DEAL خروج کامل با audit/Undo حاضر؛ device lifecycle QA باز است. |
| UI-I18N | Partial | اسکن ۸۴ فایل و ۱۱۵۷ کلید جفت سبز؛ Fast Gate روی main با ۴۹۳ تست/۷۲ suite سبز؛ locale/اعداد/زمان‌ها و LTR مالی حاضر؛ tag گروه‌های Settings اصلاح و compile شده؛ Heavy فعلی ۷۵ failure از ۷۷۲ تست UI دارد و audit صفحه‌ای باز است. |
| O4 | Partial | NavigationBar/NavigationRail و route restore موجود؛ Today و Trading در >=840dp دوپنلی با compact fallback، scroll و History LazyListState hoisted؛ fixture RTL/LTR اصلاح و اقدام ثبت دستی معامله روی main بازگردانده شد؛ Fast Gate سبز است؛ Heavy runtime، hinge/occlusion و device QA باقی است. |
| UI-MOTION / UI-A11Y | Partial | final motion audit سبز؛ shared component semantics و 48dp stepper audit شده؛ fixture Review مطابق قرارداد والد scrollable اصلاح و Fast Gate سبز است؛ 70 failure در Heavy و physical TalkBack/font-scale باز است. |
| NATIVE-15 / RC | Blocked | Heavy gate، device QA، signing و پذیرش انتشار لازم‌اند. |

## Verified baseline
- Runtime بومی Kotlin/Compose؛ داده محلی Room/DataStore؛ بدون WebView در Android.
- Room schema v15، snapshotهای پیوسته 1..15؛ فایل‌ها فقط با KSP تولید می‌شوند.
- Backup codec v12؛ backward decode نسخه‌های v1 تا v11 در Fast Gate دقیق تأیید شد.
- 1157 کلید English/Persian جفت و یکتا با placeholderهای همسان هستند؛ Personal/Finance، Reports، Backup/Restore، Onboarding/Settings، Planner، Trading Editor، MT5 preview, Gallery، metric/stat/stepper accessibility و تاریخ/زمان Wellness از منابع جفت‌شده استفاده می‌کنند؛ Health Connect rationale و reminder native copy نیز جفت‌شده‌اند؛ formatter اعداد گزارش، رقم فارسی/لاتین را بر پایه locale انتخاب می‌کند؛ bottom navigation از Material vector icons استفاده می‌کند.
- CI روی SHA دقیق؛ CI جایگزین تست فیزیکی یا release نیست.

## Open work
- Assumed: C2 branches are re-derived only as PLAN slices on main; no wholesale merge, no handwritten Room snapshot or old migration/version copy. The connector has no workflow_dispatch action; a stale Heavy SHA will not be rerun.
- Heavy validation on trigger SHA ca9052ae completed: Android UI job reported 772 tests, 70 failures, 0 errors and 1 skip across 16 failing classes; JS/TS and Java/Kotlin CodeQL succeeded; workflow lint, legacy regression, docs sync, external links and artwork passed; Repository/Docs failed at Dependency Review HTTP 403 (owner-only). `TradingTradeValidationTest` now has zero failures after restoring `trade_add` (the prior four missing-action failures are resolved); remaining largest classes include TradingScreenTest (23), OnboardingSettingsScreenTest (16), PlannerScreensTest (6), and TradingReportsScreenTest (4). The latest report predates the scroll-container correction in d30d00b7, which passed Fast Gate but is still Heavy-only and not runtime-verified.
- Branch review: 66/66 کامل؛ C1=32، C2=6، C4=28، C0/C3=0. هر شش C2 tip با SHA قابل‌بازیابی‌اند؛ D14/D15 در DECISIONS و D15 handoff در REPO-SETTINGS ثبت‌اند؛ فقط main فعال است.
- M3–M4 تکمیل شد: گزارش profile-linked accountها با شناسهٔ پایدار، fallback برای legacy alias، تفکیک جداگانهٔ هر P/L currency و عدم cross-currency aggregation تست و تأیید شده است.
- REPOSITORY-RESCUE تا 5.4 و Trade Edit Slice C بسته‌اند؛ host-state/callback tests در Fast Gate و host wiring در TradingScreen تأیید شده‌اند. Dialog-window assertions در Fast Gate وجود ندارند و هر بررسی window فقط Heavy است.

## Needs-User
- GitHub Settings: branch-protection API returned HTTP 403 "Resource not accessible by integration"; Dependency Review returned HTTP 403 "Forbidden". Verify ruleset/security-update settings and D15 in owner Settings. The generated Dependabot workflow is listed active; no open PRs are present.
- QA فیزیکی Galaxy A53: MT5 lifecycle، TalkBack/font scale/RTL، Health Connect، SAF و alarms/Doze/reboot.

## Next
1. After this docs commit passes exact-SHA Fast Gate, request fresh Heavy via `.github/heavy-request.txt` for d30d00b7 and inspect its exact JUnit report. Continue one independent UI root cause per commit; keep Dependency Review 403 owner-only. Then review O4 fold/hinge using existing stable APIs.
