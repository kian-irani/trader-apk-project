# Phase report — REPOSITORY-RESCUE: Repository recovery and main-only delivery

## Period
- **Start date:** 2026-12-14
- **End date:** 2026-12-15

## Shipped commits
| Commit | SHA | Scope |
|---|---|---|
| `feat(trading): add stateful trade edit dialog hosts` | `8b1cdcd42c72314a3649dfaacf366072079252d6` | Added one-target closed-edit/manual-mark host state and dialog routing. |
| `test(trading): add dialog host state and callback coverage` | `f8e22e6c9dfddef1bba5c46bcf47d46870f66148` | Added immutable state, eligibility, replacement/dismiss and callback regressions. |
| `feat(trading): wire trade edit hosts into history screen` | `89322cf5154a6381aa1e9b7b8a53bf29d5fa3a1e` | Connected the closed-edit and manual-mark host to TradingScreen history actions. |
| `fix(trading): pass manual mark handler to closed history cards` | `732e3291bef63eac193e9466fdc384e8615b9a3d` | Completed the manual-mark callback path through history cards. |
| `revert(test): restore verified Trade Edit host seams` | `db361a124a644f8342455568b37eff0534e71a79` | Restored the verified independent host/state/callback test seams and synchronized governance. |

## Tests and CI proof
| Test / check | Exact SHA | Result | Evidence |
|---|---|---|---|
| `Android Debug + Room schema` | `db361a124a644f8342455568b37eff0534e71a79` | success | Run 49614710795, job 152793325257; [workflow](https://github.com/kian-irani/trader-apk-project/actions/runs/49614710795). Gradle completed successfully and Room snapshots 1..15 validated. |
| `Safe topic branch cleanup` | `db361a124a644f8342455568b37eff0534e71a79` | success | Run 49614710633 on main. |
| `TradeEditDialogContentTest` | `db361a124a644f8342455568b37eff0534e71a79` | success | Gradle test task completed successfully; 11 host/content/callback test methods remain in Fast Gate. |

## Acceptance criteria

| PLAN criterion (verbatim) | Met / Not met | Evidence |
|---|---|---|
| RESCUE-0: ممیزی وضعیت main و CI، درخواست باز، وضعیت Room/backup/toolchain/SDK/resources، ۶۶ شاخه با مقایسهٔ تازه و ۱۱۶ تگ archive/ در `docs/reports/DOCS-AUDIT.md` ثبت شد؛ گزارش قبلی فقط snapshot تاریخی است. | Met | docs/reports/DOCS-AUDIT.md and the RESCUE-0 records in docs/reports/PROGRESS.md. |
| RESCUE-1: Fast Gate، Legacy archive validation و Workflow lint در pushهای main اجرای قبلی را لغو نمی‌کنند؛ لغو فقط برای pull_request است. Pages عمداً latest-deployment-wins دارد و screenshot-baseline-commit فقط دستی اجرا می‌شود؛ validator و Workflow lint سبز هستند. | Met | Fast Gate, Legacy regression and Workflow lint records in docs/reports/PROGRESS.md. |
| RESCUE-2.1: بازنویسی `AGENTS.md` (کمتر از ۸۰ خط) و Operating Manual Revision 4 با مدل main-only و ۱۴ بخش؛ حفظ Hard Rules، D1–D13، Fast/Heavy gates، Room/Backup/MT5، UX و owner-only. | Met | AGENTS.md and docs/governance/OPERATING_MANUAL.md; exact-SHA validation in progress history. |
| RESCUE-2.2: هم‌راستاسازی AGENTS/Operating Manual، دو contribution guide، docs hub/structure/decisions، REPO-SETTINGS و REPOSITORY_PROFILE با main-only؛ تنظیمات GitHub به‌عنوان unverified/owner-only و قواعد Fast Gate، منع force-push/deletion و bypass محدود bot مستند شد. | Met | Bilingual READMEs, BUILD_AND_TEST, docs hub, REPO-SETTINGS and REPOSITORY_PROFILE were reconciled. |
| RESCUE-2.3: READMEهای دوزبانه، BUILD_AND_TEST، MASTER_ROADMAP، FEATURES و ARCHITECTURE با direct-main/exact-SHA هماهنگ شدند؛ ارجاعات عددی PR از DESIGN_SYSTEM و METATRADER-LOGGING حذف شد؛ Changelog به یک Unreleased تبدیل، phase-report template به docs hub لینک و DOCS-AUDIT تازه شد. | Met | Bilingual README, roadmap, feature inventory, architecture, design system and MT5 logging documentation. |
| RESCUE-2.4: workflow قدیمیِ تگ‌ساز فقط manual/read-only است؛ script یک‌بارهٔ قدیمی هیچ refی را ایجاد یا حذف نمی‌کند؛ validator، Node policy test و Python retry tests سیاست no-new-tags را enforce می‌کنند و guardهای safe reference cleanup حفظ شده‌اند. | Met | No-tag workflow/script review, bounded-retry policy tests and Safe topic branch cleanup evidence. |
| RESCUE-2.5: بازبینی PLAN بر پایهٔ ممیزی شواهد؛ حفظ ترتیب و محدودهٔ گروه‌ها، افزودن یک Next action روشن، نرمال‌سازی وضعیت‌ها و ثبت تعارض workflow تگ‌ساز به‌عنوان task جدا. | Met | docs/PLAN.md normalized with one explicit next action; workflow conflict documented. |
| RESCUE-3 review: the reserved draft is closed unmerged; its head commit remains retrievable by SHA. Its unique M3–M4 value is accepted for main-only re-derivation; no old schema/migration artifacts were copied. | Met | Reserved draft remained unmerged; recoverable SHA and C2 evidence in branch-review and PROGRESS. |
| RESCUE-4.1: بازبینی همهٔ ۶۶ شاخهٔ non-main و ثبت شواهد C0–C4 در `docs/reports/BRANCH-REVIEW.md`؛ نتیجه C1=32، C2=6، C4=28، C0/C3=0. هیچ شاخه‌ای کورکورانه port نشد. | Met | docs/reports/BRANCH-REVIEW.md classifies all 66 non-main branches. |
| RESCUE-4.2: وضعیت پس از حذف بررسی شد: فقط `main` باقی است، manifest کاملاً comment-only است، `.github/dependabot.yml` وجود ندارد، هیچ PR بازی باقی نمانده و safe reference-cleanup workflow روی SHA دقیق با `0 deleted / 1 preserved (main)` موفق شد؛ هیچ ref/tag دستی ساخته یا حذف نشد. وضعیت کامل و شواهد در `docs/reports/REPO-STATE-2026-12-15.md` است. | Met | docs/reports/REPO-STATE-2026-12-15.md; cleanup verified 0 deleted / 1 preserved (main). |
| RESCUE-4.3: factual documentation was reconciled with current Room/backup source and MT5 code; D14/D15 were restored in DECISIONS and the completed D15 handoff was reflected in REPO-SETTINGS. Room v15, backup codec v12 with backward decode v1–v11, exact account+source-ticket matching, full-volume DEAL auto-apply, before/after audit/Undo and explicit profile confirmation before sizing are documented. | Met | Factual docs, Room v15/backup v12 and MT5 safety policy were reconciled and validated. |
| RESCUE-5.1: محتوای stateless و مستقل از persistence برای فرم و تاریخچهٔ ویرایش معاملهٔ بسته، ثبت قیمت دستی و action پاک‌سازی استخراج شد؛ state و callbackها از طریق immutable state/callback objects تزریق می‌شوند؛ JVM regression نگاشت فیلدهای تاریخچه و timezone formatter در Fast Gate سبز است. | Met | TradeEditDialogContent.kt, paired resources and corrected exact-SHA run 49496036872. |
| RESCUE-5.2: محتوای history، فرم معاملهٔ بسته، manual-price و actionهای clear با `composeTestRule.setContent` مستقل از TradingScreen تست شدند؛ ۶/۶ تست در Fast Gate اجرا و PASS شدند (۰ failure، ۰ skipped). | Met | TradeEditDialogContentTest.kt; exact run 49560020668, six isolated Compose content tests passed. |
| RESCUE-5.3: immutable host-state transitions برای closed-trade/manual-mark eligibility، انحصار یک dialog فعال و dismiss idempotent؛ تمام ۱۲ callback و ۴ callback قیمت دستی به‌صورت مستقل تست شدند؛ ۱۱/۱۱ تست در Fast Gate PASS، بدون حذف/تضعیف assertion. | Met | TradeEditDialogState.kt and TradeEditDialogContentTest.kt; exact run 49563359461, 11 tests passed. |
| RESCUE-5.4: اتصال Dialogهای آزموده‌شده به TradingScreen؛ سپس Fast Gate روی exact main commit. | Met | TradingScreens.kt wires TradeEditDialogHost to history actions; state/callback tests and Fast Gate passed on db361a124a644f8342455568b37eff0534e71a79. |
| RESCUE-6: ترتیب محصول پس از audit: M3–M4 کامل است؛ بعد اتصال و پذیرش Trade Edit Slice C، O4 با NavigationBar/NavigationRail موجود، MT5 lifecycle regressionهای بدون دستگاه، UI-I18N، UI-MOTION، UI-A11Y، UI-TODAY-TRADING و گروه‌های بعدی PLAN. Toolchain ارتقا نکند. | Met | Verified in current main and docs/reports/PROGRESS.md. |

## Blocked
- None. Earlier Dialog-node variants were unstable under Robolectric; Fast Gate now retains isolated host/state/callback coverage without skipping or weakening tests.

## Needs-User
- GitHub Settings/ruleset: HTTP 403 `Resource not accessible by integration`; configuration cannot be verified through the connector.
- Galaxy A53 physical-device QA remains owner-only.

## Assumed decisions
- TradingScreen owns one immutable Trade Edit host target. Closed trades route to revision-aware editing; open trades route to manual marks. Fast Gate tests state and callbacks independently; Dialog-window checks are Heavy-only.

## Next
- UI-I18N: migrate Personal/Finance, Reports, Backup/Restore, Onboarding/Settings, Planner/Checklist and Trading/MT5 dialogs; then widen the scanner to the complete UI tree.
