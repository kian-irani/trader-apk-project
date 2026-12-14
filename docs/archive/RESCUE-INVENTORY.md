# Rescue inventory — 2026-12-14

Read-only inventory captured from the repository before rescue changes.

## Main and CI

- Default branch: `main`.
- Main HEAD: `4d6e40b812862c6ef0814fa5c2209ef59abc5ffc` (2026-12-14 09:03:15 UTC), message: `docs: reconcile Native project documentation with current main (#433)`.
- Exact-HEAD push workflows: **CI success**, **Safe topic branch cleanup success**, **Archive legacy branch tips success**. The required job `Android Debug + Room schema` completed successfully on this SHA.
- The combined commit-status endpoint returned no legacy status entries; the Actions push run above is the authoritative observed result.
- Main CI is green. The status document's statement that main is green agrees with the observed run; the Trade Edit Slice C failure is an unmerged branch/PR issue, not a failing main run.

## Pull requests

Only **one open PR** was found: [#434](https://github.com/kian-irani/trader-apk-project/pull/434), draft, titled **feat(trading): add confirmed local profiles and offline position sizing**. Base is `main` at the recorded main HEAD; head is `feat/trading-profiles-risk-sizing-20261214`. It adds account/instrument profile domain/data layers, Room v15 migration, backup codec v12, nullable trade links, offline sizing, profile UI work, bilingual resources and associated tests/docs. The PR description explicitly says profile-management/selection UI and final acceptance remain incomplete. Changed paths are:

- `CHANGELOG.md`, `README.md`, `README.fa.md`
- `app/src/main/java/ir/trader/journal/data/TraderAppContainer.kt`
- `app/src/main/java/ir/trader/journal/data/backup/FullAppBackupCodec.kt`
- `app/src/main/java/ir/trader/journal/data/backup/FullAppRoomBackupRepository.kt`
- `app/src/main/java/ir/trader/journal/data/local/RoomStorage.kt`
- `app/src/main/java/ir/trader/journal/data/repository/Mt5NotificationImportRepository.kt`
- `app/src/main/java/ir/trader/journal/data/repository/RoomRepositories.kt`
- `app/src/main/java/ir/trader/journal/data/repository/RoomTradingProfilesRepository.kt`
- `app/src/main/java/ir/trader/journal/domain/model/Models.kt`, `TradingProfiles.kt`
- `app/src/main/java/ir/trader/journal/domain/repository/Repositories.kt`
- `app/src/main/java/ir/trader/journal/domain/trading/OfflinePositionSizer.kt`, `TradeAnalytics.kt`
- `app/src/main/java/ir/trader/journal/ui/navigation/PersonalTradingRoutes.kt`
- `app/src/main/java/ir/trader/journal/ui/trading/TradeEditorDialogs.kt`, `TradeManagementDialogHost.kt`, `TradingProfilesSection.kt`, `TradingScreens.kt`
- `app/src/main/res/values/strings.xml`, `app/src/main/res/values-fa/strings.xml`
- `app/src/test/java/ir/trader/journal/data/RoomMigrationFixtureTest.kt`, `RoomMigrationTest.kt`
- `app/src/test/java/ir/trader/journal/data/backup/FullAppBackupCodecTest.kt`, `FullAppBackupRepositoryTest.kt`, `FullAppRoomBackupRepositoryTest.kt`
- `app/src/test/java/ir/trader/journal/data/repository/RoomTradingProfilesRepositoryTest.kt`
- `app/src/test/java/ir/trader/journal/domain/trading/OfflinePositionSizerTest.kt`
- `docs/ARCHITECTURE.md`, `BUILD_AND_TEST.md`, `DECISIONS.md`, `FAQ.md`, `FEATURES.md`, `MASTER_ROADMAP.md`, `METATRADER-LOGGING.md`, `PLAN.md`, `STATUS.md`, `USER-GUIDE.md`, `scripts/test-repo-showcase.py`.

PR #434 CI: `Android Debug + Room schema` **failed** on head SHA `2e3a5e84be14204bc6246bdb5343ca93812e08de`. Safety/runtime/quality/docs validators, Gradle unit tests and Debug APK build all succeeded; the first failing step was `Validate generated Room schema snapshots`. Heavy artwork export succeeded. This inventory records the gate and first failing step; the candidate has not been ported or merged.

No other open PRs were returned by the repository search. Closed PRs related to currently listed branches are annotated in the branch table. “No exact PR found” means no matching head branch/head SHA was found in the fetched recent PR history; it does not assert that no historical PR ever existed.

## Branch inventory

Comparison is `main...branch`; ahead/behind counts are commit counts relative to the recorded main HEAD. Commit dates are UTC. Short SHA is for inventory identification.

| Branch | Head | Relation | Ahead | Behind | Last commit UTC | PR state |
|---|---|---:|---:|---:|---|---|
| `chore/archive-remaining-branches-20261211` | `70b6d979` | diverged | 6 | 87 | 2026-12-11 16:34 | — |
| `chore/branch-archive-only-mode` | `72a0c8b4` | diverged | 4 | 89 | 2026-12-11 13:31 | — |
| `chore/room-v12-schema-artifact` | `8bc4ddbf` | diverged | 23 | 28 | 2026-12-13 11:19 | #400 merged (matching head SHA) |
| `docs/repo-01-canonical-docs` | `e8ce2b8c` | diverged | 1 | 104 | 2026-12-10 14:56 | — |
| `docs/repo-01-manual-consolidation` | `c1091ea9` | diverged | 1 | 104 | 2026-12-10 14:57 | — |
| `docs/repo-01-manual-consolidation-v2` | `6a7b8c33` | diverged | 1 | 102 | 2026-12-10 15:05 | — |
| `docs/status-checkpoint-20261214` | `e8d72bc0` | diverged | 1 | 16 | 2026-12-13 22:59 | #414 closed, not merged |
| `feat/account-instrument-metadata-sizing-20261213` | `c76b3ab6` | diverged | 63 | 24 | 2026-12-13 19:39 | #404 closed, not merged |
| `feat/docs-sync-schema-and-wallet-regressions` | `4746fd75` | diverged | 9 | 71 | 2026-12-12 11:55 | — |
| `feat/i18n-navigation-resources-20261214` | `1cc4eb16` | diverged | 32 | 13 | 2026-12-13 23:17 | #416 closed, not merged |
| `feat/l3-trading-statistics-v2-20261212` | `c5ec17b9` | diverged | 1 | 63 | 2026-12-12 14:51 | — |
| `feat/life-localization-20261214` | `b599008c` | diverged | 28 | 12 | 2026-12-13 23:36 | #419 closed, not merged |
| `feat/local-account-instrument-metadata` | `49782a22` | diverged | 10 | 56 | 2026-12-12 19:19 | — |
| `feat/local-app-lock-20261214` | `07df31ea` | diverged | 17 | 22 | 2026-12-13 22:15 | — |
| `feat/local-app-lock-delivery-20261214` | `4851fc6d` | diverged | 18 | 20 | 2026-12-13 22:18 | — |
| `feat/m1-m2-risk-guardrails` | `6e3f2250` | diverged | 6 | 59 | 2026-12-12 15:49 | — |
| `feat/m1-m2-risk-guardrails-v2` | `c93a21dd` | diverged | 97 | 58 | 2026-12-12 18:13 | #354 closed, not merged |
| `feat/m3-m4-account-instrument-metadata` | `4f01dd29` | diverged | 31 | 58 | 2026-12-12 19:24 | #357 closed, not merged |
| `feat/m3-m4-account-instrument-metadata-rebuilt` | `a28cc349` | diverged | 44 | 53 | 2026-12-12 19:49 | #361 closed, not merged |
| `feat/m3-m4-account-instrument-metadata-v2` | `7c52f063` | diverged | 33 | 52 | 2026-12-12 19:51 | #363 closed, not merged |
| `feat/mt5-market-null-price` | `e849d7d9` | diverged | 1 | 104 | 2026-12-10 09:38 | — |
| `feat/mt5-semantic-inbox-persistence` | `5ba5eff4` | diverged | 10 | 85 | 2026-12-11 22:40 | — |
| `feat/n1-n3-life-trading-insights` | `348623bb` | diverged | 36 | 58 | 2026-12-12 18:49 | #358 closed, not merged |
| `feat/n1-n3-life-trading-insights-core` | `c0eb7e4f` | diverged | 11 | 53 | 2026-12-12 19:39 | — |
| `feat/n1-n3-life-trading-insights-v2` | `dbaeed8e` | diverged | 16 | 57 | 2026-12-12 19:43 | #359 closed, not merged |
| `feat/n1-n3-life-trading-insights-v3` | `24faa629` | diverged | 10 | 52 | 2026-12-12 19:47 | — |
| `feat/native-remaining-screen-states` | `a7c41146` | diverged | 10 | 73 | 2026-12-12 07:52 | — |
| `feat/native-screen-state-closure` | `231d4eb1` | diverged | 9 | 72 | 2026-12-12 10:59 | — |
| `feat/native-screen-state-ux-closure` | `505825bb` | diverged | 10 | 76 | 2026-12-12 07:23 | — |
| `feat/o4-adaptive-navigation-20261214` | `3f2199d8` | diverged | 15 | 10 | 2026-12-14 01:43 | #421 closed, not merged |
| `feat/onboarding-settings-unified` | `8a98623f` | diverged | 28 | 77 | 2026-12-12 01:12 | — |
| `feat/p1-b-backup-legacy-fixtures` | `0c9feead` | diverged | 8 | 50 | 2026-12-12 20:21 | #369 closed, not merged |
| `feat/p1-b-backup-legacy-fixtures-v2` | `344e93b5` | diverged | 1 | 48 | 2026-12-12 20:22 | #374 closed, not merged |
| `feat/routine-aware-planner-reminder-sync` | `1356afda` | diverged | 43 | 74 | 2026-12-12 07:37 | — |
| `feat/trade-edit-compose-slice-c-20261214` | `33a0649e` | diverged | 29 | 1 | 2026-12-14 08:52 | #432 closed, not merged |
| `feat/trade-edit-history` | `234e57f7` | diverged | 53 | 31 | 2026-12-13 08:04 | #397 closed, not merged |
| `feat/trade-edit-slice-b-20261214` | `e6f2b46b` | diverged | 31 | 18 | 2026-12-13 22:33 | #410 closed, not merged |
| `feat/trading-profiles-risk-sizing-20261214` | `2e3a5e84` | ahead | 53 | 0 | 2026-12-14 09:28 | #434 open, draft; CI failed at Room schema snapshot validation |
| `feat/trading-report-metrics-correctness` | `44023f96` | diverged | 8 | 70 | 2026-12-12 12:07 | — |
| `feat/trading-report-metrics-k3` | `04d83017` | diverged | 28 | 69 | 2026-12-12 12:13 | #342 closed, not merged |
| `feat/ui-v2-2-today-final` | `0c6b2bdf` | diverged | 15 | 38 | 2026-12-12 21:12 | #391 closed, not merged |
| `feat/ui-v2-2-today-hero-20261212` | `0c6b2bdf` | diverged | 15 | 38 | 2026-12-12 21:12 | #387 closed, not merged |
| `feat/ui-v2-2-today-hero-ci` | `0c6b2bdf` | diverged | 15 | 38 | 2026-12-12 21:12 | #390 closed, not merged |
| `feat/ui-v2-design-system` | `4ce4beff` | diverged | 17 | 42 | 2026-12-12 20:54 | #382 closed, not merged |
| `feat/ui-v2-kit-foundation` | `3b4d73ed` | diverged | 15 | 47 | 2026-12-12 20:32 | — |
| `feat/ui-v2-kit-foundation-20261212` | `8c540b53` | diverged | 3 | 40 | 2026-12-12 20:56 | — |
| `feat/ui-v2-native-redesign` | `e352fecb` | diverged | 6 | 48 | 2026-12-12 20:19 | — |
| `feat/ui-v2-native-screen-system` | `83c31773` | diverged | 7 | 52 | 2026-12-12 19:56 | #365 closed, not merged |
| `feat/ui-v2-screen-integration` | `6b1dd18f` | diverged | 26 | 39 | 2026-12-12 21:05 | — |
| `feat/ui-v2-screen-rebuild` | `91116d24` | diverged | 13 | 47 | 2026-12-12 20:27 | #375 closed, not merged |
| `feat/ui-v2-screen-rebuild-v2` | `a57645b5` | diverged | 30 | 43 | 2026-12-12 20:40 | #376 closed, not merged |
| `feat/ui-v2-screens` | `9836c1f3` | diverged | 7 | 39 | 2026-12-12 21:11 | #386 closed, not merged |
| `fix/app-lock-ci-20261214` | `516d82f3` | diverged | 7 | 18 | 2026-12-13 22:27 | #409 closed, not merged |
| `fix/archive-network-retry-20261212` | `8cb39f03` | diverged | 10 | 43 | 2026-12-12 20:41 | #377 closed, not merged |
| `fix/archive-network-retry-current-main` | `42b31a51` | diverged | 1 | 42 | 2026-12-12 20:46 | #380 closed, not merged |
| `fix/governance-agents-attachment-parity` | `6dd6b703` | diverged | 9 | 51 | 2026-12-12 20:06 | #368 closed, not merged |
| `fix/governance-archive-reference-v2` | `2d3a43e4` | diverged | 2 | 49 | 2026-12-12 20:14 | #370 closed, not merged |
| `fix/legacy-backup-v1-fixture` | `95418c1b` | diverged | 2 | 49 | 2026-12-12 20:15 | #372 closed, not merged |
| `fix/mt5-profit-numeric-compat-v1` | `d6cdd01b` | diverged | 7 | 94 | 2026-12-11 09:56 | — |
| `fix/room-schema-snapshot-gate` | `cdd474eb` | diverged | 3 | 23 | 2026-12-13 21:55 | #406 merged |
| `fix/trade-review-resource-visibility` | `ca897298` | diverged | 4 | 37 | 2026-12-12 21:13 | #389 closed, not merged |
| `refactor/life-screens-split-20261214` | `fa9524a7` | diverged | 8 | 8 | 2026-12-14 02:39 | #425 closed, not merged |
| `refactor/onboarding-settings-focused-20261212` | `2440a1da` | diverged | 19 | 43 | 2026-12-12 20:44 | #379 closed, not merged |
| `refactor/wellness-screen-slices-20261214` | `d0f4a66f` | diverged | 1 | 8 | 2026-12-14 02:08 | — |
| `test/backup-resilience-k4` | `90f7f75b` | diverged | 1 | 67 | 2026-12-12 13:13 | — (nearby #347 used different head branch) |
| `work/native-mt5-market-null-price` | `675815d7` | diverged | 7 | 104 | 2026-12-10 20:11 | — |
| `main` | `4d6e40b8` | current | 0 | 0 | 2026-12-14 09:03 | — |

**Counts:** 66 non-main branches (67 including main); 65 diverged from main and 1 ahead-only branch (`feat/trading-profiles-risk-sizing-20261214`). No non-main branch compared as fully contained/behind-only. No current branch name starts with `dependabot/`. Merged squash PRs may leave non-ancestor branch tips; the PR state column records matches only when head branch or exact head SHA was identifiable.

## Archive tags

Found **116** tags whose names start with `archive/`:

- `archive/chore/archive-remaining-branches-20261211`
- `archive/chore/branch-archive-only-mode`
- `archive/chore/deps-github-script-v9-final`
- `archive/chore/deps-github-script-v9-refresh`
- `archive/chore/deps-setup-java-v6-refresh`
- `archive/chore/disable-dependabot-automation`
- `archive/chore/phase0-repository-sync`
- `archive/dependabot/github_actions/actions/setup-go-7`
- `archive/dependabot/gradle/gradle-wrapper-9.9.3`
- `archive/dependabot/gradle/org.jetbrains.kotlin.android-2.5.0`
- `archive/docs-native14-qa-current`
- `archive/docs-native14-qa-v2`
- `archive/docs/2026-12-08-integrate-ux-pr170-171`
- `archive/docs/approved-product-scope-plan-20261210`
- `archive/docs/current-main-handoff-2026-12-09`
- `archive/docs/detailed-product-execution-plan-20261210`
- `archive/docs/fix-documentation-hub-links-2026-12-10`
- `archive/docs/handoff-after-reports-filter-tests-2026-12-09`
- `archive/docs/handoff-after-reports-filter-tests-refresh-2026-12-09`
- `archive/docs/live-status-reconciliation-2026-12-07`
- `archive/docs/native-11-backup-navigation-status`
- `archive/docs/native-11-recovery-status-main`
- `archive/docs/native-plan-roadmap-reconciliation-2026-12-08`
- `archive/docs/native14-runtime-and-qa-status`
- `archive/docs/phase-26-finalize-handoff`
- `archive/docs/phase-8-preview-notes-2026-12-09`
- `archive/docs/post-pr289-release-handoff-2026-12-09`
- `archive/docs/reconcile-after-health-connect-merge`
- `archive/docs/reconcile-main-after-pr209`
- `archive/docs/reconcile-main-and-orphan-audit-20261209`
- `archive/docs/reconcile-pr191-pr193-ci`
- `archive/docs/reconcile-pr195-main-a392d6a`
- `archive/docs/record-ui-merges-2026-12-09`
- `archive/docs/repo-01-canonical-docs`
- `archive/docs/repo-01-manual-consolidation`
- `archive/docs/repo-01-manual-consolidation-v2`
- `archive/docs/repository-presentation-refresh`
- `archive/docs/sync-features-rtl-qa-2026-12-09`
- `archive/docs/sync-pr-258-259-20261209`
- `archive/docs/sync-ui-and-cleanup-status-20261209`
- `archive/docs/update-handoff-after-ui-merges-2026-12-09`
- `archive/feat/android-native-ux-redesign`
- `archive/feat/life-wellness-design-system-20261209`
- `archive/feat/mt5-market-null-price`
- `archive/feat/native-05-dashboard-planner-checklist`
- `archive/feat/native-10-clear-reviewed-history`
- `archive/feat/native-10-mt5-inbox`
- `archive/feat/native-10-mt5-inbox-foundation`
- `archive/feat/native-11-backup-crypto`
- `archive/feat/native-11-crash-recovery`
- `archive/feat/native-11-crash-recovery-journal`
- `archive/feat/native-12-3-trade-account-currency`
- `archive/feat/native-12-trade-analytics`
- `archive/feat/native-14-retire-webview-runtime`
- `archive/feat/native-ux-finalization`
- `archive/feat/personal-design-system-cards-20261209`
- `archive/feat/phase07-backup-restore`
- `archive/feat/phase07-workout-storage`
- `archive/feat/phase07-workouts-ui-integration`
- `archive/feat/reports-dashboard-summary-cards-20261209`
- `archive/feat/settings-module-section-cards-20261209`
- `archive/feat/today-dashboard-design-system-20261209`
- `archive/feat/today-dashboard-life-entry-cards-20261209`
- `archive/feat/today-dashboard-module-cards-20261209`
- `archive/feat/trading-summary-metric-cards-20261209`
- `archive/feat/ux-01-semantic-amoled-consolidated`
- `archive/feat/ux-01-semantic-theme-foundation`
- `archive/feat/ux-04-dashboard-bento`
- `archive/feat/ux-05-trade-entry-polish`
- `archive/feat/ux-06-daily-timeline`
- `archive/feat/ux-07-accessibility-semantics`
- `archive/fix/backup-sensitive-state-cleanup-2026-12-09`
- `archive/fix/branch-cleanup-transient-api-errors-20261209`
- `archive/fix/cleanup-merged-pr-sha-guard-20261209`
- `archive/fix/mt5-close-candidate-filter`
- `archive/fix/mt5-close-confirmation-account-context-20261209`
- `archive/fix/mt5-close-confirmation-context`
- `archive/fix/mt5-order-actions-ui`
- `archive/fix/mt5-persistent-dedupe-2026-12-06`
- `archive/fix/mt5-profit-numeric-compat-v1`
- `archive/fix/pages-first-time-setup`
- `archive/fix/room-schema-snapshot-gate`
- `archive/fix/ux01-amoled-baseline`
- `archive/maintenance/branch-hygiene-automation`
- `archive/native-10/review-edit-inbox-events`
- `archive/native-10/review-edit-inbox-events-main`
- `archive/native-10/review-edit-inbox-events-main-v3`
- `archive/native-10/review-edit-inbox-events-v2`
- `archive/native/native-08-tasks-events-finance`
- `archive/release/phase-26-v0.26.0-preview.1`
- `archive/release/phase-7-v0.7.0-preview.1`
- `archive/release/phase-8-v1.0.0-preview.1`
- `archive/test/mt5-legacy-fixtures-20261210`
- `archive/test/mt5-zero-profit-out-of-order-20261209`
- `archive/test/native-10-mt5-review-validation`
- `archive/test/native-trade-validation-ui-20261208`
- `archive/test/reports-exclude-stale-finance-rows-2026-12-09`
- `archive/test/reports-exclude-stale-finance-rows-refresh-2026-12-09`
- `archive/test/settings-13x-rtl-accessibility-20261209`
- `archive/test/today-shared-header-regression-2026-12-09`
- `archive/test/trading-report-period-filter-regression-2026-12-09`
- `archive/ui/backup-screen-shared-components-20261209`
- `archive/ui/life-finance-reports-design-system-20261209`
- `archive/ui/life-screen-shared-header-regression-2026-12-09`
- `archive/ui/onboarding-settings-shared-headers-20261209`
- `archive/ui/trading-and-reports-section-headers-20261209`
- `archive/ui/trading-reports-shared-header-2026-12-09`
- `archive/ux/ux-00-font-assets`
- `archive/ux/ux-00-golden-baselines`
- `archive/ux/ux-00-screenshot-baselines`
- `archive/ux/ux-00-screenshot-baselines-main`
- `archive/ux/ux-01-semantic-design-system`
- `archive/ux/ux-01-semantic-design-system-current`
- `archive/work/native-health-connect-schema-v6`
- `archive/work/native-mt5-market-null-price`
- `archive/work/native15-preview-release-hardening-20261208`

## Rescue notes

- Step 0 inventory only. No branch, tag, PR, or source file was mutated by inventory collection.
- Safe topic branch cleanup and legacy branch-tip archive workflows both reported success on the captured main push, but the cleanup's actual deletion list has not yet been audited.
- The current candidate PR #434 is not evidence of a completed M3-M4 feature: current main remains Room v14 / backup codec v11; draft branch claims Room v15 / codec v12 but does not pass the schema snapshot gate.
