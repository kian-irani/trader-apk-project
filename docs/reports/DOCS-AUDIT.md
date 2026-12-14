# Documentation and repository truth audit
Date: 2026-12-14
Baseline: `main` at `e27c1207ca35ebd9b4bc42c5e5200ce3a1979020`.
Scope: governance, process, planning, status, project documentation and repository metadata. No product code, tests or Room schema changed.

## 1. Findings: file | problem | planned fix | evidence

| file | problem | planned fix | evidence |
|---|---|---|---|
| `AGENTS.md` | Main-only loop, neutral agent identity, clean local-main sync and unchanged Hard Rules are verified. | Keep the concise contract under 80 lines; no further rewrite is needed. | `AGENTS.md` — 53 lines; section 4 unchanged |
| `docs/governance/OPERATING_MANUAL.md` | Revision 4 and all 14 required sections are retained; local clone sync, clean tree, local validators and optional Gradle execution are documented; D13 is present. | Preserve the structure; update only if a concrete contradiction is found. | Manual source; 14 numbered sections |
| `docs/PLAN.md` | Reconciled checked rescue items, normalized status lines, added one concrete Next action, retained all groups and recorded an evidence-backed RESCUE-2.4 for the tag-producing workflow conflict. | Keep every acceptance item; tick only verified work and preserve group order/scope. | PLAN table and audit rows below |
| `docs/STATUS.md` | Main Fast Gate is green; CI/concurrency and open candidate wording are accurate, while the verified HEAD and cleanup count should remain synchronized after each task. | Keep <=40 lines and the canonical table; update only when a task changes verified state. | STATUS table below; schema source/tree and exact-SHA CI |
| `docs/FEATURES.md` | Inventory contains dozens of individual implementation/QA claims not all proven by a single gate. | Reconcile current-state lines; distinguish integrated, partial and planned; keep limitations explicit. | Feature table below |
| `README.md` | Project workflow still prescribes short-lived topic branches and Pull Requests. | Main-only workflow; keep showcase-required phrases/assets/headings. | README; showcase validator |
| `README.fa.md` | روند توسعه explicitly prescribes branch + Pull Request. | Rewrite symmetrically with English README. | README.fa; showcase validator |
| `docs/MASTER_ROADMAP.md` | Delivery rules use PR merge as milestone completion. | Update review date and main-only delivery rules; preserve scope/phase exit criteria. | Roadmap |
| `docs/REPO-SETTINGS.md` | Ruleset requires PR; one-time branch archive/delete instructions are stale; contains old run/sha evidence. | Ruleset blocks force-push/deletion, requires Fast Gate, no PR requirement; label admin settings owner-only; document current cleanup workflow. | REPO-SETTINGS; workflows |
| `docs/REPOSITORY_PROFILE.md` | Advises requiring PRs in main ruleset; live repo metadata is unset. | Remove PR requirement; label metadata/social preview/Pages as owner-only and unapplied. | Repository metadata API; profile |
| `.github/skills/README.md` | Delivery scope now says exact-SHA CI and main-only task/phase delivery; skill file remains a non-contradictory pointer. | No further change required. | Skills README and pointer |
| `app/schemas/README.md` | Generated snapshots are documented as reviewed, generated files committed directly to main with the migration/tests; JSON is never hand-edited. | Keep aligned with the actual KSP snapshot validator. | Schema README and validator |
| `docs/ARCHITECTURE.md` | Historical PR number remains in live architecture text. | Remove numeric PR citation; retain architecture fact. | Architecture |
| `docs/DESIGN_SYSTEM.md` | Contains PR #169/#170/#171. | Remove PR numbers; retain implementation/test facts. | Design System |
| `docs/METATRADER-LOGGING.md` | Requires explicit PR-number scan. | Remove numeric PR references if any; preserve event semantics. | MT5 guide |
| `docs/BUILD_AND_TEST.md` | Must remove Every PR/exact PR head/open PR wording while preserving Fast/Heavy gate. | Use push-to-main and exact-main-SHA language. | BUILD_AND_TEST; workflow sources |
| `CONTRIBUTING.md`, `docs/CONTRIBUTING.md` | Main-only model, local-clone/connector sync, clean tree and local validation commands are present; final whole-repository scan remains. | Preserve safety and quality checks; remove any residual outdated process instruction found in Step 8. | Both contribution guides |
| `docs/README.md`, `docs/STRUCTURE.md` | Both now link the Revision 4 manual, task progress and current audit; phase template does not exist yet. | Add the phase-template and phase-report links when Step 7 creates them. | Docs hub/structure; report paths |
| `docs/DECISIONS.md` | D13 has a dated decision record; earlier decisions are unchanged. | No further change required. | `docs/DECISIONS.md` — DEC-2026-12-14-07 |
| `CHANGELOG.md` | Multiple Unreleased headings; old headings contain Post-PR #252/#251/#249. | Merge under one `## Unreleased`, preserve every entry, neutralize PR-number headings, add one workflow/reporting line. | Changelog |
| `.github/workflows/workflow-lint.yml` | Main-push lint no longer cancels earlier runs; pull_request events alone may cancel their superseded lint runs. | Keep this policy and its validator assertion. | Workflow source; exact-SHA run result in progress log |
| `.github/workflows/pages.yml` | Latest-state Pages deployment cancels an older deployment when a newer main update arrives; this is deployment coalescing, not a required validation gate. | Keep the latest-deployment-wins policy; do not treat it as the Fast Gate cancellation defect. | Workflow source and Pages trigger |
| `.github/workflows/ci.yml` | Already has `cancel-in-progress: ${{ github.event_name == 'pull_request' }}`. | No edit needed. | Workflow source; latest Fast Gate |
| `.github/workflows/archive-legacy-branches.yml` | Main-push automation creates archive tags, conflicting with the no-new-tags delivery model; the workflow policy test currently requires this behavior. | Resolve the conflict by changing the policy test and workflow together so main pushes do not create tags; preserve branch cleanup safety and retry tests. | Workflow; `scripts/validate-android-workflows.py`; `scripts/branch-cleanup-policy.test.cjs` |
| `docs/archive/branch-cleanup-candidates.txt` | 117 unique names, only 9 live; 108 stale; header still describes the old archive/delete process. | Retain only live owner-decides exclusions, revise the header to describe safe cleanup exclusions, and never delete refs manually. | Manifest; current branch inventory; cleanup workflow |
| GitHub repository metadata | description=null, homepage=null, topics=[]; ruleset/admin cannot be changed through available connector actions. | Document suggested metadata/settings as owner-only and unapplied. | Repository metadata endpoint |
| `docs/reports/PROGRESS.md` | Audit, concurrency and governance/local-clone work have progress entries with their exact-SHA CI outcomes. | Append one verified entry after each task close-out. | Progress log |
| `docs/reports/phases/` | No template/completed phase reports for this reporting system yet. | Add template; create reports only for all-true, CI-verified groups. | PLAN and exact-SHA CI |
| `docs-site/`, `store/` | No false current-state claim established in this audit. | Touch only when a concrete contradiction is found. | Current tree not yet exhaustively audited |

## 2. Verified repository baseline

| Item | Observed value | Evidence |
|---|---|---|
| Default branch | main | Repository metadata |
| Main HEAD | `e27c1207ca35ebd9b4bc42c5e5200ce3a1979020` | Repository commit |
| Latest Fast Gate | `Android Debug + Room schema` successful on this exact main SHA | run `49269353186`, job `151583289013` |
| Latest other main workflows | Safe topic branch cleanup: success; Archive legacy branch tips: success | runs `49269353243`, `49269353239` |
| Workflow lint / legacy regression | Last observed success on earlier main commits, not current HEAD | runs `49259438738`, `49258895946` |
| Room source version | v14 | `RoomStorage.kt`, `TraderDatabase.SCHEMA_VERSION` |
| Highest committed Room snapshot | v13; `14.json` is missing from the committed tree | `app/schemas/ir.trader.journal.data.local.TraderDatabase/` |
| Full-app backup codec | v11; decoder accepts v1..v11; oldest accepted v1 | `FullAppBackupCodec.kt`, decode version guard |
| App version | `VERSION=1.0-dev`; default `versionName=1.0-dev`; versionCode environment-derived | `VERSION`; `app/build.gradle` |
| SDK | minSdk 26; compileSdk 36; targetSdk 36 | `app/build.gradle` |
| Toolchain | AGP 8.13.0; Kotlin Android/Compose 2.3.0; KSP 2.3.15; Room 2.8.5; Compose BOM 2026.06.01; Gradle wrapper 8.14.8 | root/app Gradle files and wrapper |
| Gradle modules | One module: `:app` | `settings.gradle` |
| UI feature folders | components, dashboard, life, navigation, onboarding, personal, planner, reports, security, settings, theme, trading, util, wellness | `app/src/main/java/ir/trader/journal/ui/` |
| String-key parity | 613 unique keys in English and 613 in Persian; identical key sets | `values/strings.xml`; `values-fa/strings.xml` |
| Product baseline | Native Kotlin/Compose, local Room/DataStore, offline-first | app source; native validators |
| Repository metadata | description=null, homepage=null, topics=[]; default branch main; PR creation allowed in settings | GitHub repo metadata |
| Merge settings | squash, merge commit and rebase all enabled; no repo-settings mutation action available | GitHub repo metadata |
| Owner-only settings | ruleset/security, description/topics, signing/release admin, GitHub Release edits and device QA | Connector action inventory; REPO-SETTINGS |

**Room snapshot caveat:** the latest main Fast Gate is green, but the open feature candidate's Fast Gate failed with `missing checked-in schema snapshots for versions: [14]`. The committed main tree also contains only snapshots 1–13. The CI runs Gradle/KSP before schema validation and can validate generated output; the checked-in snapshot itself must be verified/committed in a separate authorized task. No snapshot, validator or test was changed here.

## 3. Open work, PR and branch inventory

### Open request
- One open draft: `feat/trading-profiles-risk-sizing-20261214`, ahead 53 / behind 10, proposed Room v15 / backup v12. No other open requests were found.
- Its exact CI run failed only at `Validate generated Room schema snapshots`: `ERROR: app/schemas: missing checked-in schema snapshots for versions: [14]`. Native safety/runtime/quality, docs validation and Gradle unit tests/Debug build had passed before that step.
- Decision for this documentation-only task: do not port any product code. Close the stale candidate; M3-M4 must be re-derived against Room v14 / backup v11 and delivered as small commits on main.

### Branches (current main comparison)
All 66 non-main branch names and tip hashes match the prior rescue inventory. Ahead/behind below are fresh current-main comparisons; last-commit UTC dates are copied only where the prior inventory's short tip hash matches the current branch tip.

| Branch | Tip | Ahead / behind | Last commit UTC | Prior tip check |
|---|---|---:|---|---|
| `chore/archive-remaining-branches-20261211` | `70b6d979` | 6 / 97 | 2026-12-11 16:34 | tip hash matches prior audit |
| `chore/branch-archive-only-mode` | `72a0c8b4` | 4 / 99 | 2026-12-11 13:31 | tip hash matches prior audit |
| `chore/room-v12-schema-artifact` | `8bc4ddbf` | 23 / 38 | 2026-12-13 11:19 | tip hash matches prior audit |
| `docs/repo-01-canonical-docs` | `e8ce2b8c` | 1 / 114 | 2026-12-10 14:56 | tip hash matches prior audit |
| `docs/repo-01-manual-consolidation` | `c1091ea9` | 1 / 114 | 2026-12-10 14:57 | tip hash matches prior audit |
| `docs/repo-01-manual-consolidation-v2` | `6a7b8c33` | 1 / 112 | 2026-12-10 15:05 | tip hash matches prior audit |
| `docs/status-checkpoint-20261214` | `e8d72bc0` | 1 / 26 | 2026-12-13 22:59 | tip hash matches prior audit |
| `feat/account-instrument-metadata-sizing-20261213` | `c76b3ab6` | 63 / 34 | 2026-12-13 19:39 | tip hash matches prior audit |
| `feat/docs-sync-schema-and-wallet-regressions` | `4746fd75` | 9 / 81 | 2026-12-12 11:55 | tip hash matches prior audit |
| `feat/i18n-navigation-resources-20261214` | `1cc4eb16` | 32 / 23 | 2026-12-13 23:17 | tip hash matches prior audit |
| `feat/l3-trading-statistics-v2-20261212` | `c5ec17b9` | 1 / 73 | 2026-12-12 14:51 | tip hash matches prior audit |
| `feat/life-localization-20261214` | `b599008c` | 28 / 22 | 2026-12-13 23:36 | tip hash matches prior audit |
| `feat/local-account-instrument-metadata` | `49782a22` | 10 / 66 | 2026-12-12 19:19 | tip hash matches prior audit |
| `feat/local-app-lock-20261214` | `07df31ea` | 17 / 32 | 2026-12-13 22:15 | tip hash matches prior audit |
| `feat/local-app-lock-delivery-20261214` | `4851fc6d` | 18 / 30 | 2026-12-13 22:18 | tip hash matches prior audit |
| `feat/m1-m2-risk-guardrails` | `6e3f2250` | 6 / 69 | 2026-12-12 15:49 | tip hash matches prior audit |
| `feat/m1-m2-risk-guardrails-v2` | `c93a21dd` | 97 / 68 | 2026-12-12 18:13 | tip hash matches prior audit |
| `feat/m3-m4-account-instrument-metadata` | `4f01dd29` | 31 / 68 | 2026-12-12 19:24 | tip hash matches prior audit |
| `feat/m3-m4-account-instrument-metadata-rebuilt` | `a28cc349` | 44 / 63 | 2026-12-12 19:49 | tip hash matches prior audit |
| `feat/m3-m4-account-instrument-metadata-v2` | `7c52f063` | 33 / 62 | 2026-12-12 19:51 | tip hash matches prior audit |
| `feat/mt5-market-null-price` | `e849d7d9` | 1 / 114 | 2026-12-10 09:38 | tip hash matches prior audit |
| `feat/mt5-semantic-inbox-persistence` | `5ba5eff4` | 10 / 95 | 2026-12-11 22:40 | tip hash matches prior audit |
| `feat/n1-n3-life-trading-insights` | `348623bb` | 36 / 68 | 2026-12-12 18:49 | tip hash matches prior audit |
| `feat/n1-n3-life-trading-insights-core` | `c0eb7e4f` | 11 / 63 | 2026-12-12 19:39 | tip hash matches prior audit |
| `feat/n1-n3-life-trading-insights-v2` | `dbaeed8e` | 16 / 67 | 2026-12-12 19:43 | tip hash matches prior audit |
| `feat/n1-n3-life-trading-insights-v3` | `24faa629` | 10 / 62 | 2026-12-12 19:47 | tip hash matches prior audit |
| `feat/native-remaining-screen-states` | `a7c41146` | 10 / 83 | 2026-12-12 07:52 | tip hash matches prior audit |
| `feat/native-screen-state-closure` | `231d4eb1` | 9 / 82 | 2026-12-12 10:59 | tip hash matches prior audit |
| `feat/native-screen-state-ux-closure` | `505825bb` | 10 / 86 | 2026-12-12 07:23 | tip hash matches prior audit |
| `feat/o4-adaptive-navigation-20261214` | `3f2199d8` | 15 / 20 | 2026-12-14 01:43 | tip hash matches prior audit |
| `feat/onboarding-settings-unified` | `8a98623f` | 28 / 87 | 2026-12-12 01:12 | tip hash matches prior audit |
| `feat/p1-b-backup-legacy-fixtures` | `0c9feead` | 8 / 60 | 2026-12-12 20:21 | tip hash matches prior audit |
| `feat/p1-b-backup-legacy-fixtures-v2` | `344e93b5` | 1 / 58 | 2026-12-12 20:22 | tip hash matches prior audit |
| `feat/routine-aware-planner-reminder-sync` | `1356afda` | 43 / 84 | 2026-12-12 07:37 | tip hash matches prior audit |
| `feat/trade-edit-compose-slice-c-20261214` | `33a0649e` | 29 / 11 | 2026-12-14 08:52 | tip hash matches prior audit |
| `feat/trade-edit-history` | `234e57f7` | 53 / 41 | 2026-12-13 08:04 | tip hash matches prior audit |
| `feat/trade-edit-slice-b-20261214` | `e6f2b46b` | 31 / 28 | 2026-12-13 22:33 | tip hash matches prior audit |
| `feat/trading-profiles-risk-sizing-20261214` | `2e3a5e84` | 53 / 10 | 2026-12-14 09:28 | tip hash matches prior audit |
| `feat/trading-report-metrics-correctness` | `44023f96` | 8 / 80 | 2026-12-12 12:07 | tip hash matches prior audit |
| `feat/trading-report-metrics-k3` | `04d83017` | 28 / 79 | 2026-12-12 12:13 | tip hash matches prior audit |
| `feat/ui-v2-2-today-final` | `0c6b2bdf` | 15 / 48 | 2026-12-12 21:12 | tip hash matches prior audit |
| `feat/ui-v2-2-today-hero-20261212` | `0c6b2bdf` | 15 / 48 | 2026-12-12 21:12 | tip hash matches prior audit |
| `feat/ui-v2-2-today-hero-ci` | `0c6b2bdf` | 15 / 48 | 2026-12-12 21:12 | tip hash matches prior audit |
| `feat/ui-v2-design-system` | `4ce4beff` | 17 / 52 | 2026-12-12 20:54 | tip hash matches prior audit |
| `feat/ui-v2-kit-foundation` | `3b4d73ed` | 15 / 57 | 2026-12-12 20:32 | tip hash matches prior audit |
| `feat/ui-v2-kit-foundation-20261212` | `8c540b53` | 3 / 50 | 2026-12-12 20:56 | tip hash matches prior audit |
| `feat/ui-v2-native-redesign` | `e352fecb` | 6 / 58 | 2026-12-12 20:19 | tip hash matches prior audit |
| `feat/ui-v2-native-screen-system` | `83c31773` | 7 / 62 | 2026-12-12 19:56 | tip hash matches prior audit |
| `feat/ui-v2-screen-integration` | `6b1dd18f` | 26 / 49 | 2026-12-12 21:05 | tip hash matches prior audit |
| `feat/ui-v2-screen-rebuild` | `91116d24` | 13 / 57 | 2026-12-12 20:27 | tip hash matches prior audit |
| `feat/ui-v2-screen-rebuild-v2` | `a57645b5` | 30 / 53 | 2026-12-12 20:40 | tip hash matches prior audit |
| `feat/ui-v2-screens` | `9836c1f3` | 7 / 49 | 2026-12-12 21:11 | tip hash matches prior audit |
| `fix/app-lock-ci-20261214` | `516d82f3` | 7 / 28 | 2026-12-13 22:27 | tip hash matches prior audit |
| `fix/archive-network-retry-20261212` | `8cb39f03` | 10 / 53 | 2026-12-12 20:41 | tip hash matches prior audit |
| `fix/archive-network-retry-current-main` | `42b31a51` | 1 / 52 | 2026-12-12 20:46 | tip hash matches prior audit |
| `fix/governance-agents-attachment-parity` | `6dd6b703` | 9 / 61 | 2026-12-12 20:06 | tip hash matches prior audit |
| `fix/governance-archive-reference-v2` | `2d3a43e4` | 2 / 59 | 2026-12-12 20:14 | tip hash matches prior audit |
| `fix/legacy-backup-v1-fixture` | `95418c1b` | 2 / 59 | 2026-12-12 20:15 | tip hash matches prior audit |
| `fix/mt5-profit-numeric-compat-v1` | `d6cdd01b` | 7 / 104 | 2026-12-11 09:56 | tip hash matches prior audit |
| `fix/room-schema-snapshot-gate` | `cdd474eb` | 3 / 33 | 2026-12-13 21:55 | tip hash matches prior audit |
| `fix/trade-review-resource-visibility` | `ca897298` | 4 / 47 | 2026-12-12 21:13 | tip hash matches prior audit |
| `refactor/life-screens-split-20261214` | `fa9524a7` | 8 / 18 | 2026-12-14 02:39 | tip hash matches prior audit |
| `refactor/onboarding-settings-focused-20261212` | `2440a1da` | 19 / 53 | 2026-12-12 20:44 | tip hash matches prior audit |
| `refactor/wellness-screen-slices-20261214` | `d0f4a66f` | 1 / 18 | 2026-12-14 02:08 | tip hash matches prior audit |
| `test/backup-resilience-k4` | `90f7f75b` | 1 / 77 | 2026-12-12 13:13 | tip hash matches prior audit |
| `work/native-mt5-market-null-price` | `675815d7` | 7 / 114 | 2026-12-10 20:11 | tip hash matches prior audit |

### Cleanup manifest / actual cleanup
- 66 non-main branches; all 66 compare as diverged, not fully contained in main.
- 116 refs under `archive/`.
- Candidate manifest: 117 unique entries; 9 overlap live branch names; 108 stale/nonexistent entries.
- Live Dependabot branches: 0; three stale Dependabot candidate names are in the manifest.
- Safe topic branch cleanup last run succeeded and logged: `Deleted 0; preserved 67`.
- No branch ref was manually deleted. Diverged branch work requires per-diff review; no blind port or merge.

## 4. PLAN checkbox audit

TRUE = checked claim supported at the documented level; FALSE = unfinished or contradicted by source; UNVERIFIABLE = needs device/release or artifact evidence. Every checkbox present in the current PLAN is listed (107 total). TRUE does not mean its whole group is complete.

| Group / item | Result | Checkbox text (excerpt) | Evidence |
|---|---|---|---|
| REPOSITORY-RESCUE #1 | TRUE | RESCUE-0: current main, Fast Gate, open candidate and CI, Room/backup/toolchain/SDK/resources, all 66 divergent branches and 116 archive tags are recorded in the refreshed audit. | docs/reports/DOCS-AUDIT.md; current main source and GitHub run history |
| REPOSITORY-RESCUE #2 | TRUE | RESCUE-1: main-push Fast Gate, Legacy archive validation and Workflow lint no longer cancel earlier main runs; Pages retains latest-deployment coalescing; screenshot baseline is manual-only. | .github/workflows/ci.yml; legacy-archive-validation.yml; workflow-lint.yml; pages.yml; screenshot-baseline-commit.yml |
| REPOSITORY-RESCUE #3 | TRUE | RESCUE-2.1: agent-neutral AGENTS under 80 lines and Revision 4 Manual with 14 sections, unchanged Product Hard Rules and local-clone validation instructions are committed and Fast Gate-verified. | AGENTS.md; docs/governance/OPERATING_MANUAL.md; exact-SHA CI |
| REPOSITORY-RESCUE #4 | FALSE | RESCUE-2.2: اصلاح `CONTRIBUTING.md`، `docs/CONTRIBUTING.md`، `docs/README.md`، `docs/STRUCTURE.md`، `docs/REPO-SETTINGS.md` و `docs/DECISIONS.md` | docs/REPO-SETTINGS.md and .github/skills/README.md retain old instructions. |
| REPOSITORY-RESCUE #5 | FALSE | RESCUE-2.3: اصلاح READMEهای دوزبانه، `docs/BUILD_AND_TEST.md` و `docs/REPOSITORY_PROFILE.md`؛ جست‌وجوی مجدد اسناد زنده برای دستورالعمل متناقض؛ اج | README.fa.md and docs/MASTER_ROADMAP.md retain old process instructions. |
| REPOSITORY-RESCUE #6 | FALSE | RESCUE-3: تعیین تکلیف تغییر باز موجود از قدیمی‌ترین مورد؛ Dependabot دست‌نخورده می‌ماند؛ هیچ تغییر Room/Backup قدیمی بدون بازاستخراج از baseline  | one open draft remains; see open draft / failing CI facts above. |
| REPOSITORY-RESCUE #7 | FALSE | RESCUE-4.1: مقایسه تک‌تک شاخه‌ها با main؛ طبقه‌بندی A (ادغام‌شده/contained)، B (کار منحصربه‌فرد؛ port یا owner decides) و C (Dependabot)؛ هیچ ref | branch comparison recorded here; useful diff port/owner decisions remain open. |
| REPOSITORY-RESCUE #8 | FALSE | RESCUE-4.2: به‌روزرسانی header و فهرست `branch-cleanup-candidates.txt` فقط برای شاخه‌های تأییدشده؛ بررسی لاگ cleanup خودکار پس از push و ثبت شمار | candidate manifest has 117 names, only 9 live; 108 stale. |
| REPOSITORY-RESCUE #9 | FALSE | RESCUE-5.1: استخراج محتوای stateless برای دیالوگ‌های تاریخچه و ثبت قیمت دستی؛ state و callback از میزبان تزریق شوند. | app/src/main/java/ir/trader/journal/ui/trading and app/src/test: implementation explicitly outside this docs-only task. |
| REPOSITORY-RESCUE #10 | FALSE | RESCUE-5.2: Compose tests هر محتوای Dialog با `composeTestRule.setContent` مستقل از TradingScreen؛ هر سه شناسه history/price/clear بررسی شوند. | app/src/main/java/ir/trader/journal/ui/trading and app/src/test: implementation explicitly outside this docs-only task. |
| REPOSITORY-RESCUE #11 | FALSE | RESCUE-5.3: unit tests منطق state/host و فهرست callbackها؛ هیچ assertion از Fast Gate ضعیف یا حذف نشود. | app/src/main/java/ir/trader/journal/ui/trading and app/src/test: implementation explicitly outside this docs-only task. |
| REPOSITORY-RESCUE #12 | FALSE | RESCUE-5.4: اتصال Dialogهای آزموده‌شده به TradingScreen؛ سپس Fast Gate روی exact main commit. | app/src/main/java/ir/trader/journal/ui/trading and app/src/test: implementation explicitly outside this docs-only task. |
| REPOSITORY-RESCUE #13 | FALSE | RESCUE-6: پس از rescue، ادامه ترتیب PLAN: M3-M4 با Room v14/backup v11، سپس UI-I18N، UI-MOTION، UI-A11Y، MT5 بدون QA فیزیکی و O4 با APIهای Materi | app/src/main/java/ir/trader/journal/ui/trading and app/src/test: implementation explicitly outside this docs-only task. |
| REPOSITORY-RESCUE #14 | TRUE | RESCUE-2.4: legacy archive workflow is manual/read-only; old one-time script fails closed without ref writes; Python retry and Node policy tests preserve cleanup safeguards; Workflow lint runs this suite on main pushes. | `.github/workflows/archive-legacy-branches.yml`; `scripts/branch-cleanup-once.py`; validators/tests; exact-SHA CI |
| UI-I18N #14 | TRUE | جایگزینی labelهای مقصدها با @StringRes و stringResource؛ آیکون‌ها مستقل از متن باشند. | app/src/main/res/values/strings.xml and values-fa/strings.xml; 613 paired keys |
| UI-I18N #15 | TRUE | انتقال عنوان بالای اپ، Back/Settings، labelهای ورودی Today و خطای قالب گم‌شده به منابع جفت‌شده values/strings.xml و values-fa/strings.xml. | app/src/main/res/values/strings.xml and values-fa/strings.xml; 613 paired keys |
| UI-I18N #16 | TRUE | مهاجرت کامل متن‌های نمایشی Wellness (Workout، Hydration، Nutrition و Focus)، پیام‌های خطا/خالی/بارگذاری، فرم‌ها و دیالوگ‌های حذف/ویرایش به ۱۰۴ کل | app/src/main/res/values/strings.xml and values-fa/strings.xml; 613 paired keys |
| UI-I18N #17 | TRUE | مهاجرت Sleep، Habits و Reminders در LifeScreens شامل Health Connect permission/status/errors، فرم عادت/یادآور و روزهای هفته به ۶۷ کلید جفت‌شده؛ ت | app/src/main/res/values/strings.xml and values-fa/strings.xml; 613 paired keys |
| UI-I18N #18 | TRUE | حذف متن Placeholder قدیمی و بلااستفادهٔ مقصدها که با وضعیت Native فعلی تعارض داشت. | app/src/main/res/values/strings.xml and values-fa/strings.xml; 613 paired keys |
| UI-I18N #19 | TRUE | اعمال settings.localeTag روی Android Configuration/LocalContext و هم‌زمانی زبان متن با RTL/LTR؛ تست resolve واقعی رشتهٔ Today در en و fa و حفظ fo | app/src/main/res/values/strings.xml and values-fa/strings.xml; 613 paired keys |
| UI-I18N #20 | TRUE | افزودن کنترل برابری کلیدهای English/Persian و اسکنر Kotlin برای string literal فارسی/عربی، از جمله raw string و Unicode escape؛ تست کامنت، char l | app/src/main/res/values/strings.xml and values-fa/strings.xml; 613 paired keys |
| UI-I18N #21 | TRUE | اتصال اسکنر و تست policy به validate-native-quality.py؛ scope اکنون Navigation، Wellness و Life است؛ هر feature پس از مهاجرت و تست به scope اضافه | app/src/main/res/values/strings.xml and values-fa/strings.xml; 613 paired keys |
| UI-I18N #22 | FALSE | گسترش اسکنر به تمام app/src/main/java/ir/trader/journal/ui/**/*.kt و رسیدن به صفر literal فارسی/عربی؛ حذف --paths از gate نهایی. | app/src/main/java and app/src/test; Fast Gate |
| UI-I18N #23 | FALSE | مهاجرت صفحه‌ها به ترتیب: Today/Dashboard، Personal/Finance، Reports، Backup/Restore، Onboarding/Settings، Planner/Checklist و سپس Trading/MT5 dia | app/src/main/java and app/src/test; Fast Gate |
| UI-I18N #24 | FALSE | برای هر صفحه: متن عادی، placeholder، validation/error، empty/loading/permission state، accessibility description و محتوای dialog را استخراج کن؛ i | app/src/main/java and app/src/test; Fast Gate |
| UI-I18N #25 | FALSE | تاریخ/عدد/ارز/جهت متن از locale و LTR/RTL پیروی کند؛ نام نماد، ticket و شناسهٔ فنی ترجمه نشود. | app/src/main/java and app/src/test; Fast Gate |
| O4 #26 | TRUE | نسخهٔ alpha و dependency ناسازگار به main وارد نشد؛ compileSdk 36 و AGP 8.13 حفظ می‌شوند. | app/build.gradle; build.gradle; docs/DECISIONS.md |
| O4 #27 | FALSE | پیاده‌سازی NavigationBar در Compact و NavigationRail در Medium/Expanded با APIهای موجود و سازگار با Material3 BOM فعلی؛ بدون ارتقای toolchain صرف | app/src/main/java and app/src/test; Fast Gate |
| O4 #28 | FALSE | حفظ route selection، module gating، back-stack save/restore و state حین resize. | app/src/main/java and app/src/test; Fast Gate |
| O4 #29 | FALSE | محدودیت عرض صفحهٔ تبلت و فاصله‌گذاری خوانا بدون کش‌آمدن کارت‌ها. | app/src/main/java and app/src/test; Fast Gate |
| O4 #30 | FALSE | Today و Trading دوپنلی در فضای Expanded با حفظ state؛ compact همان جریان تک‌ستونه. | app/src/main/java and app/src/test; Fast Gate |
| O4 #31 | FALSE | fold/unfold، hinge/occlusion، tabletop، multi-window و resize حین اجرا؛ محتوا زیر hinge قرار نگیرد. | app/src/main/java and app/src/test; Fast Gate |
| O4 #32 | FALSE | Compose tests برای Compact/Medium/Expanded، RTL/LTR و restore state؛ smoke و screenshot روی tablet/foldable. | app/src/main/java and app/src/test; Fast Gate |
| UI-MOTION #33 | TRUE | inventory کد Native: انیمیشن‌های اجرایی فعلی در TraderHeroCard (progress) و TraderMotionV2 (list entrance/skeleton) هستند؛ AnimatedVisibility/Ani | app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui |
| UI-MOTION #34 | TRUE | افزودن ترجیح محلی reduceMotion با پیش‌فرض خاموش در AppSettings/DataStore و کنترل Settings > Appearance؛ هیچ Room/schema یا backup تغییر نکرد. | app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui |
| UI-MOTION #35 | TRUE | ترکیب ترجیح محلی با Settings.Global.ANIMATOR_DURATION_SCALE؛ تنظیم سیستم با مقدار صفر همیشه کاهش حرکت را فعال می‌کند، حتی اگر preference محلی خام | app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui |
| UI-MOTION #36 | TRUE | مشاهدهٔ تغییر Animator duration scale در زمان اجرا با ContentObserver و آزادسازی observer در onDispose. | app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui |
| UI-MOTION #37 | TRUE | list entrance هنگام تغییر preference دوباره‌سازی می‌شود؛ skeleton در reduced-motion ثابت می‌ماند و اصلاً InfiniteTransition ایجاد نمی‌کند؛ hero p | app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui |
| UI-MOTION #38 | TRUE | تست‌های DataStore default/persistence/revoke، policy combination، Settings save و system setting observer در Compose/Robolectric اضافه شدند. | app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui |
| UI-MOTION #39 | FALSE | audit نهایی بعد از ورود transitionهای جدید: هر animate*AsState/AnimatedVisibility/AnimatedContent باید از همین policy پیروی کند؛ انیمیشن تزئینی د | app/src/main/java and app/src/test; Fast Gate |
| UI-MOTION #40 | FALSE | Heavy UI suite و regression صفحه‌های Today/Trading/Reports، fa/en، font scale و accessibility پس از تکمیل سایر گروه‌های UI. | app/src/main/java and app/src/test; Fast Gate |
| UI-A11Y #41 | TRUE | Settings `SettingSwitch` متن برچسب را به control واحد متصل می‌کند؛ وضعیت On/Off و action از semantics خود Switch باقی می‌ماند. | app/src/main/java/ir/trader/journal/ui/components; matching Compose tests |
| UI-A11Y #42 | TRUE | TraderEmptyState descendants را گروه‌بندی می‌کند؛ TraderErrorState به‌صورت polite live region اعلام می‌شود تا خطاهای جدید از دید TalkBack پنهان ن | app/src/main/java/ir/trader/journal/ui/components; matching Compose tests |
| UI-A11Y #43 | TRUE | Compose regression برای label/state/action کلیدهای toggle و announcement خطا اضافه شد. | app/src/main/java/ir/trader/journal/ui/components; matching Compose tests |
| UI-A11Y #44 | FALSE | audit مقصدبه‌مقصد: نام کنترل، role، selected/checked/disabled، stateDescription، error و ارزش عددی قابل شنیدن باشد. | app/src/main/java and app/src/test; Fast Gate |
| UI-A11Y #45 | FALSE | آیکون تزئینی contentDescription نداشته باشد؛ آیکون کنش‌دار label روشن و مستقل داشته باشد؛ مسیر focus با ترتیب خواندن/دیداری یکسان شود. | app/src/main/java and app/src/test; Fast Gate |
| UI-A11Y #46 | FALSE | گروه‌بندی semantics کارت‌های آماری، نمودارها، sparkline، heatmap، فرم‌ها و آیتم‌های expandable؛ مقادیر مالی با locale درست و بدون عدد جعلی. | app/src/main/java and app/src/test; Fast Gate |
| UI-A11Y #47 | FALSE | هدف لمس حداقل 48dp، کنتراست معنایی AA، font scale از 1.0 تا 1.8، بدون clipping متن فارسی/انگلیسی. | app/src/main/java and app/src/test; Fast Gate |
| UI-A11Y #48 | FALSE | Compose semantics regression برای هر صفحه و control مهم؛ RTL/LTR، keyboard/switch access و حالت‌های loading/error/permission. | app/src/main/java and app/src/test; Fast Gate |
| UI-TODAY-TRADING #49 | TRUE | Today: progress فقط از PlannerDaySummary (completed/total/progressPercent) نمایش داده شود و در no-data/loading/error مخفی بماند؛ next action و Se | app/src/main/java/ir/trader/journal/ui/dashboard and trading; Compose tests |
| UI-TODAY-TRADING #50 | TRUE | Today: title/subtitle، empty/disabled، schedule، action و module entryها به منابع جفت‌شدهٔ en/fa منتقل شدند؛ DailyTimeline stateها و TalkBack ann | app/src/main/java/ir/trader/journal/ui/dashboard and trading; Compose tests |
| UI-TODAY-TRADING #51 | TRUE | Today: entry cardها از Material vector icons و semantic surface tokens استفاده می‌کنند؛ text glyph و label فارسی hardcode حذف شد. | app/src/main/java/ir/trader/journal/ui/dashboard and trading; Compose tests |
| UI-TODAY-TRADING #52 | FALSE | Today: responsive compact/expanded، dark/light، TalkBack و font scale؛ مسیرهای فعال/غیرفعال ماژول و empty/error/retry روی صفحهٔ کوچک/بزرگ تکمیل ش | app/src/main/java and app/src/test; Fast Gate |
| UI-TODAY-TRADING #53 | TRUE | Trading: تاریخچه به open positions و closed trades با section/count/status مستقل تقسیم شد؛ تعریف closed همان closedAt یا exitPrice موجود است و فی | app/src/main/java/ir/trader/journal/ui/dashboard and trading; Compose tests |
| UI-TODAY-TRADING #54 | TRUE | Trading: open/closed count و realized R / max drawdown R فقط از دادهٔ واقعی journal؛ R snapshot در هر account/currency group و هیچ جمع P/L بین ار | app/src/main/java/ir/trader/journal/ui/dashboard and trading; Compose tests |
| UI-TODAY-TRADING #55 | TRUE | Trading: header، تاریخچه، جهت/قیمت/ریسک/خروج، MT5 event/status/CTA به منابع جفت‌شدهٔ en/fa منتقل شد؛ MT5 همچنان review/import/undo/discard صریح و | app/src/main/java/ir/trader/journal/ui/dashboard and trading; Compose tests |
| UI-TODAY-TRADING #56 | TRUE | Trading: native localization guard به فایل‌های Trading گسترش یافت؛ regression برای open/closed separation، account/currency isolation، English +  | app/src/main/java/ir/trader/journal/ui/dashboard and trading; Compose tests |
| UI-TODAY-TRADING #57 | FALSE | Trading: responsive compact/expanded، dark/light، TalkBack و font scale؛ حالت‌های loading/error/empty/no results و فیلترها در اندازه‌های مختلف کا | app/src/main/java and app/src/test; Fast Gate |
| UI-TODAY-TRADING #58 | FALSE | برای هر صفحه: تست fa/en، light/dark، font scale و Compact/Expanded؛ هیچ تست یا golden پیش از بررسی شاهد ضعیف/حذف نشود. | app/src/main/java and app/src/test; Fast Gate |
| UI-SCREENSHOTS #59 | TRUE | تمام ارجاعات تصویری README انگلیسی/فارسی، showcase validator، screenshot-record و artwork-export workflow بررسی شدند؛ READMEها فقط به چهار SVG pr | docs/SCREENSHOTS.md; docs/screenshots; scripts/test-repo-showcase.py |
| UI-SCREENSHOTS #60 | TRUE | چهار SVG در `docs/screenshots/` به‌عنوان illustrative vector mockup مستند شدند؛ متن/اعداد آن‌ها synthetic است و به حساب، بازار، Health Connect یا | docs/SCREENSHOTS.md; docs/screenshots; scripts/test-repo-showcase.py |
| UI-SCREENSHOTS #61 | TRUE | سه PNG قدیمی Today/Journal/MT5 از مسیر فعلی حذف شدند؛ آن‌ها Legacy WebView و دارای account-identifying content بودند و هیچ provenance از Native/C | docs/SCREENSHOTS.md; docs/screenshots; scripts/test-repo-showcase.py |
| UI-SCREENSHOTS #62 | UNVERIFIABLE | provenance baselineهای قدیمی ثبت شد: Roborazzi/Robolectric، SDK 35، `w411dp-h891dp-mdpi`، source SHA و run ID؛ تست onboarding فعال است و settings | docs/SCREENSHOTS.md and Roborazzi artifacts require current provenance verification. |
| UI-SCREENSHOTS #63 | FALSE | پس از تکمیل responsive، font scale و accessibility بخش 6، captureهای تازه با fixture مصنوعی برای Today، Trading، MT5 Review، Planner، Reports و S | app/src/main/java and app/src/test; Fast Gate |
| UI-SCREENSHOTS #64 | UNVERIFIABLE | برای هر capture، source SHA، workflow run/artifact ID، test name، API/device profile، locale، theme، font scale و روش capture را ثبت و reproducib | docs/SCREENSHOTS.md and Roborazzi artifacts require current provenance verification. |
| TRADE-EDIT-B2 #65 | TRUE | Repository edit در یک Room transaction: revision پیوسته، append-only history، timestamp معتبر و rollback اتمیک. | current source/test tree; current Fast Gate |
| TRADE-EDIT-B2 #66 | TRUE | NoChange/Rejected و شناسهٔ ناموجود بدون write؛ فیلدهای هویتی/immutable در مدل edit قابل patch نیستند؛ حذف trade تاریخچه را با FK cascade پاک می‌ک | current source/test tree; current Fast Gate |
| TRADE-EDIT-B2 #67 | TRUE | manual mark فقط برای پوزیشن باز و ورودی دستی؛ قیمت مثبت/متناهی و زمان ثبت؛ پاک‌کردن mark بدون تغییر SL اولیه. | current source/test tree; current Fast Gate |
| TRADE-EDIT-B2 #68 | TRUE | MT5 import در اولین ثبت، initialStopLoss را از SL اولیهٔ رویداد ثبت می‌کند؛ close/Undo، initialStopLoss و trade_edit_history را بدون تغییر نگه می | current source/test tree; current Fast Gate |
| TRADE-EDIT-B2 #69 | FALSE | Slice C Compose fa/en: edit معامله بسته، reason اختیاری/قابل‌فهم، تاریخچهٔ تغییرات، R بر پایه initial SL؛ صفحه باز: set/replace/clear manual mark | app/src/main/java and app/src/test; Fast Gate |
| TRADE-EDIT-B2 #70 | FALSE | رویکرد بازگشایی: تست Dialog/Host را به‌صورت مستقل از `TradingScreen` و تست callback/list را جدا طراحی کن؛ هیچ regression از Fast Gate خارج نشود. | app/src/main/java and app/src/test; Fast Gate |
| TRADE-EDIT-B2 #71 | TRUE | تست هم‌زمانی revision، rollback، delete cascade، close/Undo، backup/restore، bad history و mapping قدیمی/جدید. | current source/test tree; current Fast Gate |
| MT5-LIFECYCLE #72 | FALSE | regression برای broker formats، locale numbers، account+ticket exact match، partial/full close، duplicate، ambiguity و unsupported payload. | app/src/main/java and app/src/test; Fast Gate |
| MT5-LIFECYCLE #73 | FALSE | permission دوگانهٔ Android Notification Access و consent درون‌برنامه؛ هر دو باید فعال باشند. | app/src/main/java and app/src/test; Fast Gate |
| MT5-LIFECYCLE #74 | FALSE | رفتار grant/revoke، kill/restart، reboot، package update، notification grouping و permission loss در کد تست‌پذیر باشد. | app/src/main/java and app/src/test; Fast Gate |
| MT5-LIFECYCLE #75 | FALSE | متن خام notification، credentials و account secrets در Room/log/backup ذخیره نشود؛ فقط digest و structured parsed fields. | app/src/main/java and app/src/test; Fast Gate |
| MT5-LIFECYCLE #76 | FALSE | auto-apply تنها full-volume DEAL close با account+ticket یکتا؛ ORDER، modified، partial، ambiguous و unsupported در Review. | app/src/main/java and app/src/test; Fast Gate |
| MT5-LIFECYCLE #77 | UNVERIFIABLE | روی Galaxy A53: grant/revoke/regrant، restart/force-stop، reboot، MetaTrader source packages، format اعلان واقعی و battery/background restriction | owner-only physical device/release evidence is not available in CI. |
| M3-M4 #78 | FALSE | account/instrument metadata فقط user-entered و nullable؛ provenance و زمان تأیید ثبت شود؛ هیچ broker API/credential. | app/src/main/java and app/src/test; Fast Gate |
| M3-M4 #79 | FALSE | position sizing تا تکمیل balance/equity، tick/contract size، tick value، lot step/min/max و currency معتبر disabled. | app/src/main/java and app/src/test; Fast Gate |
| M3-M4 #80 | FALSE | محاسبه فقط با metadata کامل و synthetic fixtures؛ rounding، currency unavailable و invalid contract tests. | app/src/main/java and app/src/test; Fast Gate |
| M3-M4 #81 | FALSE | چندحسابی/currency isolation در repository، reporting و backup؛ بدون cross-currency conversion. | app/src/main/java and app/src/test; Fast Gate |
| M3-M4 #82 | FALSE | تغییرات پذیرفته‌شده روی main جاری از نو و به‌صورت sliceهای مستقل پیاده شوند؛ برای تغییر Room، migration از v14، snapshot تولیدشده، data-preservat | app/src/main/java and app/src/test; Fast Gate |
| N1-N3 #83 | FALSE | correlation فقط توصیفی بین sleep/habit/focus/hydration و trade outcomes؛ minimum sample و missing-data policy. | app/src/main/java and app/src/test; Fast Gate |
| N1-N3 #84 | FALSE | هشدار صریح correlation is not causation؛ هیچ ادعای پزشکی، تشخیص یا علیت. | app/src/main/java and app/src/test; Fast Gate |
| N1-N3 #85 | FALSE | readiness/discipline score با formula versioned، وزن‌های قابل تنظیم و محدودهٔ محدود؛ منبع هر feature قابل مشاهده. | app/src/main/java and app/src/test; Fast Gate |
| N1-N3 #86 | FALSE | weekly review محلی و editable؛ timezone، بازه، دادهٔ ناقص و sample size روشن؛ نتیجهٔ خالی به صفر جعلی تبدیل نشود. | app/src/main/java and app/src/test; Fast Gate |
| N1-N3 #87 | FALSE | unit/aggregation/locale/DST tests و backup compatibility در صورت نیاز. | app/src/main/java and app/src/test; Fast Gate |
| O1 #88 | FALSE | PIN فقط به‌صورت digest امن Keystore-peppered ذخیره؛ PIN خام و biometric data هرگز persist نشوند. | app/src/main/java and app/src/test; Fast Gate |
| O1 #89 | FALSE | اتصال BiometricPrompt و device credential؛ lock lifecycle هنگام background/resume و پوشاندن محتوای خصوصی. | app/src/main/java and app/src/test; Fast Gate |
| O1 #90 | FALSE | timeout، backoff/lockout، clock rollback، biometric unavailable/enrollment changed و recovery tests. | app/src/main/java and app/src/test; Fast Gate |
| O1 #91 | FALSE | Permission Center/rationale و راه بازیابی بدون حذف داده و بدون قفل دائمی. | app/src/main/java and app/src/test; Fast Gate |
| O6 #92 | FALSE | WorkManager محلی؛ بدون foreground service یا network permission. | app/src/main/java and app/src/test; Fast Gate |
| O6 #93 | FALSE | SAF URI انتخابی کاربر با grant قابل revoke، atomic temp/replace و recovery. | app/src/main/java and app/src/test; Fast Gate |
| O6 #94 | FALSE | آخرین backup status و اخطار سن پشتیبان صادقانه؛ هرگز ادعای backup موفق بدون فایل معتبر. | app/src/main/java and app/src/test; Fast Gate |
| O6 #95 | FALSE | retry، process death، reboot، storage full، SAF revoke و restore tests؛ فیزیکی روی دستگاه. | app/src/main/java and app/src/test; Fast Gate |
| O2 #96 | FALSE | Today/Next task snapshot با empty/stale state و update پس از تغییر داده. | app/src/main/java and app/src/test; Fast Gate |
| O2 #97 | FALSE | quick capture فقط task یا trade note؛ هیچ order action و هیچ متن حساس روی lock screen. | app/src/main/java and app/src/test; Fast Gate |
| O2 #98 | FALSE | Quick Settings Tile فقط navigation یا capture امن؛ disabled-module behavior. | app/src/main/java and app/src/test; Fast Gate |
| O2 #99 | FALSE | process death، update، privacy و lifecycle tests. | app/src/main/java and app/src/test; Fast Gate |
| O7 #100 | FALSE | ruleهای opt-in فقط با دادهٔ محلی و rate limit؛ quiet hours، dedupe، timezone، channel و snooze. | app/src/main/java and app/src/test; Fast Gate |
| O7 #101 | FALSE | revoke/disable و timezone-change tests؛ reminder هرگز completion را ثبت نکند. | app/src/main/java and app/src/test; Fast Gate |
| RC #102 | FALSE | همه گروه‌های UI-I18N، O4، UI-MOTION، UI-A11Y، UI-TODAY-TRADING و UI-SCREENSHOTS تکمیل و ادغام شوند. | app/src/main/java and app/src/test; Fast Gate |
| RC #103 | FALSE | TRADE-EDIT B2/C و MT5-LIFECYCLE code tests سبز؛ Fast Gate exact-head، Heavy/release gate و docs-sync سبز. | app/src/main/java and app/src/test; Fast Gate |
| RC #104 | FALSE | هیچ literal فارسی UI باقی نماند؛ screenshot و changelog دقیق باشند؛ app version/release notes با قابلیت‌های واقعی برابر. | app/src/main/java and app/src/test; Fast Gate |
| RC #105 | UNVERIFIABLE | مالک: نصب/upgrade و smoke روی Galaxy A53، TalkBack/font scale/RTL، MT5 lifecycle، Health Connect، SAF، alarms/Doze/reboot را انجام دهد. | owner-only physical device/release evidence is not available in CI. |
| RC #106 | UNVERIFIABLE | مالک: release settings، production keystore/signing، secret permissions و انتشار در store را فراهم کند. | owner-only physical device/release evidence is not available in CI. |
| RC #107 | UNVERIFIABLE | تا قبل از تکمیل آزمون فیزیکی و signing هیچ APK به‌عنوان Release/QA-approved معرفی نشود. | owner-only physical device/release evidence is not available in CI. |

## 5. STATUS milestone rows

Every current milestone row is listed. TRUE refers to the normalized status and remaining-output description, not a claim that the milestone is finished.

| Milestone | Result | Evidence |
|---|---|---|
| TRADE-EDIT A/B1 | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| TRADE-EDIT B2/C | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| NATIVE-10 / MT5 | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| UI-I18N | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| O4 | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| UI-MOTION | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| UI-A11Y | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| UI-REFACTOR | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| UI-TODAY-TRADING | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| UI-SCREENSHOTS | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |
| NATIVE-15 / RC | TRUE | `docs/STATUS.md`; matching source/test areas described in the row; current main Fast Gate. |

## 6. FEATURES table rows

Every Markdown table row in `docs/FEATURES.md` is listed. TRUE means the Integrated/Partial status has matching implementation in the listed source area; UNVERIFIABLE means the planned/not-released/out-of-scope claim or full acceptance requires a broader absence/artifact audit.

| Feature row | Result | Stated condition and source evidence |
|---|---|---|
| 1. Android app runtime | TRUE | Integrated — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 2. WebView / JavaScript Bridge | TRUE | Removed from Android runtime — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 3. Room / DataStore | TRUE | Integrated — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/data; app/schemas; schema/backup validators`. |
| 4. Offline/local-first | TRUE | Architecture baseline — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 5. Onboarding / Settings | TRUE | Complete — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 6. Module registry | TRUE | Complete — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 7. Design system | TRUE | Partial; P4 in progress — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 8. Navigation iconography | TRUE | Integrated — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 9. UI localization | TRUE | Partial; UI-I18N in progress — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 10. Adaptive layouts | TRUE | Blocked; O4 blocked — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 11. Motion / reduced motion | TRUE | Partial; UI-MOTION in progress — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 12. Accessibility | TRUE | Partial; UI-A11Y in progress — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 13. Screenshot evidence | TRUE | Partial — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 14. Today dashboard | TRUE | Integrated; UX/device QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 15. Planner / weekly schedule | TRUE | Complete — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 16. Calendar / events | TRUE | Integrated; QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 17. Checklist / daily status | TRUE | Integrated; QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 18. Routines / reminders | TRUE | Integrated; device QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 19. Built-in planner templates | TRUE | Integrated; UX/device QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 20. Automatic planner regeneration | TRUE | Complete — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 21. Sleep | TRUE | Integrated; device QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 22. Habits | TRUE | Integrated; UX/device QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 23. Fitness | TRUE | Integrated; QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 24. Hydration | TRUE | Integrated; QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 25. Nutrition | TRUE | Integrated; QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 26. Study / Focus | TRUE | Integrated; scope extension open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/ui; app/src/test/java/ir/trader/journal/ui`. |
| 27. Personal tasks / Finance | TRUE | Integrated; QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 28. Manual trade journal | TRUE | Integrated; UX QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 29. Trade photo attachments | TRUE | Integrated; device QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 30. Trade checklist | TRUE | Integrated; QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 31. Risk / R metrics | TRUE | Integrated; correctness QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 32. Advisory trade rules | TRUE | Domain core integrated; settings/banner wirin — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 33. Account / P&L currency | TRUE | Integrated — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 34. Trading reports | TRUE | Integrated; K3 + L3 statistics v2 — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 35. Market session clocks | TRUE | Integrated; local-only — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 36. Native MT5 NotificationListener | TRUE | Implemented; physical lifecycle QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 37. MT5 package filter | TRUE | Implemented; real-device format QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 38. MT5 parser | TRUE | Partial; normalized semantic parser and struc — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 39. MT5 inbox | TRUE | Partial; structured event + audit fields, ded — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 40. MT5 trade import | TRUE | Partial; manual import and exact-match full-c — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 41. MT5 automatic matching and audit lifecycle | TRUE | Partial; exact account/ticket matching, eligi — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 42. Clear reviewed history | TRUE | Integrated — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 43. Automatic order execution | UNVERIFIABLE | Out of scope — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 44. Full app backup | TRUE | Integrated; K4 resilience tests merged; physi — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/data; app/schemas; schema/backup validators`. |
| 45. SAF import/export | TRUE | Integrated; physical QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 46. Restore preview/confirmation | TRUE | Integrated; physical QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 47. Crash recovery | TRUE | Integrated; physical QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 48. Life / Wellness / Finance reports | TRUE | Integrated; final QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 49. Local app-lock policy | TRUE | Domain core integrated; secure storage/UI wir — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 50. Persian search normalization | TRUE | Domain core integrated; screen adoption open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 51. Security guardrails | TRUE | Partial — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 52. RTL / large-font tests | TRUE | Partial — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 53. TalkBack / device performance | UNVERIFIABLE | Planned / QA open — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 54. Native Preview publisher | TRUE | Integrated — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 55. Production-signed release | UNVERIFIABLE | Not released — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 56. WORKFLOW-02 / REPO-01 / BRANCH-01 / DOC-03 | TRUE | Partial — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 57. K — Quality closure | TRUE | Partial — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 58. L — Professional journal | TRUE | Partial — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 59. M — Risk / Prop-firm | TRUE | Partial — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 60. N — Life-trading insights | UNVERIFIABLE | Planned — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/domain/trading; app/src/main/java/ir/trader/journal/ui/trading`. |
| 61. O — Daily UX/security | TRUE | Partial — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 62. Q — Connected foundation | TRUE | Post-release; owner approval required — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 63. R — OpenRouter AI | TRUE | Post-release; owner approval required — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 64. S — Sync/data services | TRUE | Post-release; owner approval required — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 65. T — Other platforms | TRUE | Post-release; owner approval required — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 66. U — Deferred ideas | TRUE | Deferred; individual ADR required — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 67. شناسه | TRUE | قابلیت — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 68. SCOPE-02.1–02.5، 02.7–02.8 | TRUE | استخراج ZIP، تحلیل مستقیم سورس، ماتریس، basel — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 69. MT5-01.1–01.10 | TRUE | Grammar، operation/type، ticket، identity، po — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 70. MT5-02.1–02.3 | TRUE | Typed event model و parse diagnostics — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 71. MT5-03.1–03.6 | TRUE | Lifecycle، identity guard، exact ticket match — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 72. MT5-04.1–04.6 | TRUE | Initial/Current SL/TP، append-only history، r — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 73. MT5-05.1–05.5 | TRUE | Schema/backup impact، inbox UI، device/privac — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal/platform; app/src/main/java/ir/trader/journal/data; app/src/test`. |
| 74. PLAN-01.1–01.4 | TRUE | ورودی‌ها، timezone/session، fixed commitments — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 75. PLAN-02.1–02.4 | TRUE | کاتالوگ قالب‌ها و بلوک‌های قابل ویرایش — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 76. PLAN-03.1–03.5 | TRUE | Generator، constraints، conflict، preview و a — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 77. PLAN-04.1–04.4 | TRUE | Safe regeneration، حفظ تاریخچه و diff preview — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 78. PLAN-05.1–05.3 | TRUE | DST، reminder identity و data preservation — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 79. ONB-01.1–ONB-03.2 | TRUE | Welcome، tour، setup، resume/skip، preview و  — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 80. SET-01.1–SET-03.2 | TRUE | taxonomy، typed settings، single source، rese — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 81. UX-15.1–UX-16.1 | TRUE | route inventory، design coverage، navigation  — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |
| 82. QA-15.1–QA-17.2 | TRUE | تست‌های دامنه/DB/Compose/accessibility/CI و G — high-level status only; not a complete acceptance claim. Evidence: `app/src/main/java/ir/trader/journal; docs/PLAN.md`. |

## 7. Old process and living-document identifiers found

| Location | Finding | Correction |
|---|---|---|
| `README.md` | short-lived topic branches and Pull Requests in Project workflow | Main-only commits |
| `README.fa.md` | شاخه‌های کوتاه‌مدت و Pull Request in روند توسعه | Main-only commits |
| `docs/MASTER_ROADMAP.md` | PR merge as UX milestone completion; exact PR head wording | Main-only task/phase acceptance |
| `docs/REPOSITORY_PROFILE.md` | ruleset requiring Pull Requests | No-PR main ruleset recommendation |
| `docs/REPO-SETTINGS.md` | old one-time archive/delete instructions; PR-required ruleset; run IDs/SHA | Safe cleanup workflow; owner-only settings |
| `app/schemas/README.md` | reviewed PR for generated snapshots | commit generated snapshot directly to main |
| `.github/skills/README.md` | skill table mentions PR delivery | commit slices + exact-SHA CI |
| `docs/ARCHITECTURE.md` | PR #156 | remove numeric PR citation |
| `docs/DESIGN_SYSTEM.md` | PR #169/#170/#171 | remove numeric PR citations |
| `docs/adr/ADR-0001-native-android-architecture.md` | historical PR-number references | describe feature decisions without PR numbers |
| `docs/LEGACY-WEBVIEW-ANALYSIS.md` | PR #430 | remove numeric PR citation |
| `CHANGELOG.md` | multiple Unreleased headings; Post-PR #252/#251/#249 headings | one Unreleased heading, preserve all entry lines, neutralize PR labels |
| `docs/DECISIONS.md` | D13 undated; old governance reset says STATUS is a checkpoint | add dated D13; clarify active ownership only as needed |
| `.github/workflows/workflow-lint.yml` | push main cancellation true | cancel only PR event |
| `.github/workflows/pages.yml` | push main cancellation true | cancel only PR event |
| `.github/workflows/archive-legacy-branches.yml` | creates archive tags on main pushes, despite no-new-tags model | retain/record conflict because workflow policy validator requires it; do not weaken validation |

Searches for `squash merge`, `draft PR`, `short-lived topic branches`, `exact PR head`, `max 2 fix cycles`, `no progress messages`, `STATUS is only updated at checkpoint`, `finished groups leave PLAN` and `exact head SHA` were made. The current active non-archive findings are listed above. Archive/release records are historical and excluded from process rewrites. Pull-request event triggers/permissions are technical workflow behavior, not instructions to create PRs.



### Current working-session constraints
- No local clone or shell working tree was available in this session; local Python and Gradle commands were therefore not run. The exact-main Fast Gate ran the same Native safety/runtime/quality checks, docs policy tests, local docs consistency and Gradle Fast Gate successfully on the baseline SHA above.
- The connector exposed the latest repository-wide runs, but not a per-workflow history endpoint for all workflows; the most recent run for every workflow is therefore not asserted here.
- Main Fast Gate concurrency is already correct: main pushes do not cancel earlier runs. Legacy archive validation also cancels only PR runs. `workflow-lint.yml` still needs the matching main-safe rule; Pages intentionally coalesces deployment jobs.

## 8. Boundaries and unresolved conflicts
- No product code, tests or Room schema were changed.
- No branch/tag/PR was created and no branch ref was manually deleted.
- Repository description/topics/homepage, ruleset/security, milestones, signing, Play Store and physical-device QA are owner-only.
- The no-new-tags rule conflicts with the active archive-only tag workflow that `scripts/validate-android-workflows.py` explicitly requires. This must remain visible until an authorized governance/validator decision resolves it.


### Evidence-backed PLAN addition
- Added `RESCUE-2.4` within the existing repository-rescue group, without creating a new group or changing product priorities. The active `archive-legacy-branches.yml` workflow runs on every push to `main`, has `contents: write`, and invokes `branch-cleanup-once.py --archive-only --apply`, which creates annotated archive tags. This conflicts with Part B1's no-new-tags rule. The existing validator and Node policy test require this behavior, so both must be replaced with assertions that archive tag creation is disabled while all safe cleanup and bounded-retry protections remain tested.
- The first three rescue audit results are TRUE after the corresponding exact-SHA green commits; the remaining rescue tasks remain FALSE until their acceptance criteria are verified.


### RESCUE-2.4 — no-new-tags implementation and CI history
- The former `.github/workflows/archive-legacy-branches.yml` main-push tag-writing workflow is now manual-only, has read-only contents permission and performs no ref operation. It only states that the legacy archive path is disabled.
- `scripts/branch-cleanup-once.py` is retired as an archive/delete entry point. Running it exits non-zero and makes no Git/API call. The bounded retry helper is limited to read-only `git fetch` and `git ls-remote`; its Python regression tests remain and include an assertion that the old command is disabled.
- `scripts/validate-android-workflows.py` now rejects push/PR triggers, write permissions and ref-writing operations in the legacy workflow/script. `scripts/branch-cleanup-policy.test.cjs` asserts those constraints and retains safe-cleanup merge/protection/candidate/retry guards. `workflow-lint.yml` now runs this test suite when its related scripts change on main pushes.
- CI attempts: SHA `147264b0e57d5575bed3f90fdbb9965fec883a7b` had Fast Gate success but Workflow lint failed at the Node YAML-whitespace assertion; SHA `394084cf1ebe524efbe92f27a9f6e3cc3010f285` had Fast Gate success but Workflow lint again failed because the test split on a literal backslash-n; SHA `8cf34dc26bce2eb738ae8a46e56135efd01597bf` had Fast Gate and cleanup success but lint was not triggered by the old path filter; final SHA `c0959361bfe7db90f9b745e92cd9d24508d19df1` passed Fast Gate, Workflow lint and safe cleanup.
- Exact main-push run references: Fast Gate runs `49292707603`, `49293246359`, `49293946335`, `49294615844`; lint failures `49292707555`, `49293246336`; final lint success `49294615700`; cleanup success on final SHA `49294615841`.
- After the final push, 66 non-main branches remained, 116 `archive/` tags remained (unchanged), and the cleanup workflow reported 0 deleted / 67 preserved. This was expected: the owner-decision manifest still protects eligible branch names until RESCUE-4.2.
