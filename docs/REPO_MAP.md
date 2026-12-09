# Repository file map

Inventory snapshot: 2026-12-09
Current main SHA: `d569e45e8084277903785a03f3f88a9f4a0c1dcf`
Inventory snapshot: main after PR #237 merge. PR #239 added the branch cleanup policy module and Node regression suite; PR #237 added MT5 grouped/malformed notification and explicit-close regression coverage. Safe cleanup run `48267979150` preserved all 82 branch refs; 11 exact merged-PR tip SHAs and seven sampled diverged-branch triage records are in SYNC_REPORT. The remaining diverged refs still require per-branch review.
Recursive Git tree: 433 entries, 335 tracked blobs and 98 directories.

## Inventory summary
- `.github/`: 26 tracked files
- `.gitignore/`: 1 tracked files
- `AGENTS.md/`: 1 tracked files
- `app/`: 153 tracked files
- `assets/`: 18 tracked files
- `build.gradle/`: 1 tracked files
- `CHANGELOG.md/`: 1 tracked files
- `CODE_OF_CONDUCT.md/`: 1 tracked files
- `CONTRIBUTING.md/`: 1 tracked files
- `docs/`: 60 tracked files
- `docs-site/`: 17 tracked files
- `gradle/`: 2 tracked files
- `gradle.properties/`: 1 tracked files
- `gradlew/`: 1 tracked files
- `gradlew.bat/`: 1 tracked files
- `LICENSE/`: 1 tracked files
- `PRIVACY.md/`: 1 tracked files
- `README.fa.md/`: 1 tracked files
- `README.md/`: 1 tracked files
- `scripts/`: 15 tracked files
- `SECURITY.md/`: 1 tracked files
- `settings.gradle/`: 1 tracked files
- `store/`: 4 tracked files
- `tests/`: 10 tracked files
- `VERSION/`: 1 tracked files
- `web/`: 14 tracked files
- Total tracked blobs: 335
- Directories: 98
- Largest tracked file: app/src/main/res/font/inter_variable.ttf (879708 bytes)
- Files larger than 1 MiB: 0
- Git does not track empty directories; no claim about untracked local empty folders is made.

## Classification rules
- Native Android implementation/tests/resources: `app/src/main/java`, `app/src/test`, `app/src/main/res`, `app/src/androidTest`.
- Room generated snapshots: `app/schemas/`; generated output only, never hand-edit.
- `app/src/main/assets/` is a frozen legacy HTML/JS/PWA regression mirror. `app/build.gradle` sets `assets.srcDirs = []`, so these files are excluded from the Android APK and are not Native runtime code.
- Static site: `docs-site/`; self-contained deployment copies of canonical brand art and Compose preview SVGs are kept under `docs-site/assets/` and `docs-site/screenshots/`.
- Legacy PWA: `web/`; frozen and excluded from Android runtime. Keep for regression until NATIVE-14.
- GitHub governance/workflows: `.github/`.
- Documentation: `docs/`; root README/community/build files remain canonical entry points.
- Canonical brand artwork: `assets/`; store listing drafts: `store/`; automation: `scripts/`; regression fixtures: `tests/`.

## Duplicate basename audit
| Basename | Paths | Content relationship |
|---|---|---|
| `README.md` | `.github/skills/README.md`<br>`README.md`<br>`app/schemas/README.md`<br>`docs/README.md`<br>`store/README.md`<br>`web/README.md` | Different content |
| `CONTRIBUTING.md` | `CONTRIBUTING.md`<br>`docs/CONTRIBUTING.md` | Different content |
| `build.gradle` | `app/build.gradle`<br>`build.gradle` | Different content |
| `AndroidManifest.xml` | `app/src/debug/AndroidManifest.xml`<br>`app/src/main/AndroidManifest.xml` | Different content |
| `backup.js` | `app/src/main/assets/backup.js`<br>`tests/backup.js`<br>`web/backup.js` | Different content |
| `dashboard.js` | `app/src/main/assets/dashboard.js`<br>`tests/dashboard.js`<br>`web/dashboard.js` | Different content |
| `habits.js` | `app/src/main/assets/habits.js`<br>`tests/habits.js`<br>`web/habits.js` | Different content |
| `icon.svg` | `app/src/main/assets/icon.svg`<br>`web/icon.svg` | Byte-identical |
| `index.html` | `app/src/main/assets/index.html`<br>`docs-site/index.html`<br>`web/index.html` | Different content |
| `manifest.webmanifest` | `app/src/main/assets/manifest.webmanifest`<br>`web/manifest.webmanifest` | Byte-identical |
| `mt.js` | `app/src/main/assets/mt.js`<br>`tests/mt.js`<br>`web/mt.js` | Different content |
| `planner.js` | `app/src/main/assets/planner.js`<br>`tests/planner.js`<br>`web/planner.js` | Different content |
| `sleep.js` | `app/src/main/assets/sleep.js`<br>`tests/sleep.js`<br>`web/sleep.js` | Different content |
| `sw.js` | `app/src/main/assets/sw.js`<br>`web/sw.js` | Byte-identical |
| `workout-store.js` | `app/src/main/assets/workout-store.js`<br>`tests/workout-store.js`<br>`web/workout-store.js` | Different content |
| `workout-ui.js` | `app/src/main/assets/workout-ui.js`<br>`tests/workout-ui.js`<br>`web/workout-ui.js` | Different content |
| `workouts.js` | `app/src/main/assets/workouts.js`<br>`tests/workouts.js`<br>`web/workouts.js` | Different content |
| `NotificationListenerAccess.kt` | `app/src/main/java/ir/trader/journal/platform/NotificationListenerAccess.kt`<br>`app/src/main/java/ir/trader/journal/ui/onboarding/NotificationListenerAccess.kt` | Different content |
| `strings.xml` | `app/src/main/res/values-fa/strings.xml`<br>`app/src/main/res/values/strings.xml` | Different content |
| `styles.xml` | `app/src/main/res/values-night/styles.xml`<br>`app/src/main/res/values/styles.xml` | Different content |
| `apple-touch-icon.svg` | `assets/apple-touch-icon.svg`<br>`docs-site/assets/apple-touch-icon.svg` | Byte-identical |
| `banner.svg` | `assets/banner.svg`<br>`docs-site/assets/banner.svg` | Byte-identical |
| `diagram-how-it-works.svg` | `assets/diagram-how-it-works.svg`<br>`docs-site/assets/diagram-how-it-works.svg` | Byte-identical |
| `feature-journal.svg` | `assets/feature-journal.svg`<br>`docs-site/assets/feature-journal.svg` | Byte-identical |
| `feature-planner.svg` | `assets/feature-planner.svg`<br>`docs-site/assets/feature-planner.svg` | Byte-identical |
| `feature-wellness.svg` | `assets/feature-wellness.svg`<br>`docs-site/assets/feature-wellness.svg` | Byte-identical |
| `social-preview.svg` | `assets/social-preview.svg`<br>`docs/brand/social-preview.svg` | Different content |
| `dashboard-preview.svg` | `docs-site/screenshots/dashboard-preview.svg`<br>`docs/screenshots/dashboard-preview.svg` | Byte-identical |
| `settings-preview.svg` | `docs-site/screenshots/settings-preview.svg`<br>`docs/screenshots/settings-preview.svg` | Byte-identical |
| `trading-preview.svg` | `docs-site/screenshots/trading-preview.svg`<br>`docs/screenshots/trading-preview.svg` | Byte-identical |

## Tracked file inventory
- `.github/CODEOWNERS` — GitHub configuration/workflow
- `.github/dependabot.yml` — GitHub configuration/workflow
- `.github/ISSUE_TEMPLATE/bug_report.yml` — GitHub configuration/workflow
- `.github/ISSUE_TEMPLATE/config.yml` — GitHub configuration/workflow
- `.github/ISSUE_TEMPLATE/feature_request.yml` — GitHub configuration/workflow
- `.github/ISSUE_TEMPLATE/question.yml` — GitHub configuration/workflow
- `.github/ISSUE_TEMPLATE/ux_feedback.yml` — GitHub configuration/workflow
- `.github/labeler.yml` — GitHub configuration/workflow
- `.github/labels.yml` — GitHub configuration/workflow
- `.github/PULL_REQUEST_TEMPLATE.md` — GitHub configuration/workflow
- `.github/skills/github-project-phase-delivery/SKILL.md` — GitHub configuration/workflow
- `.github/skills/README.md` — GitHub configuration/workflow
- `.github/workflows/artwork-export.yml` — GitHub configuration/workflow
- `.github/workflows/build.yml` — GitHub configuration/workflow
- `.github/workflows/ci.yml` — GitHub configuration/workflow
- `.github/workflows/codeql.yml` — GitHub configuration/workflow
- `.github/workflows/delete-merged-topic-branch.yml` — GitHub configuration/workflow
- `.github/workflows/dependency-review.yml` — GitHub configuration/workflow
- `.github/workflows/link-check.yml` — GitHub configuration/workflow
- `.github/workflows/pages.yml` — GitHub configuration/workflow
- `.github/workflows/phase-preview-release.yml` — GitHub configuration/workflow
- `.github/workflows/release.yml` — GitHub configuration/workflow
- `.github/workflows/room-schema-record.yml` — GitHub configuration/workflow
- `.github/workflows/screenshot-baseline-commit.yml` — GitHub configuration/workflow
- `.github/workflows/screenshot-record.yml` — GitHub configuration/workflow
- `.github/workflows/web-validation.yml` — GitHub configuration/workflow
- `.gitignore` — Root/build/legal/community
- `AGENTS.md` — Root/build/legal/community
- `app/build.gradle` — Root/build/legal/community
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/1.json` — Generated Room schema snapshot
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/2.json` — Generated Room schema snapshot
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/3.json` — Generated Room schema snapshot
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/4.json` — Generated Room schema snapshot
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/5.json` — Generated Room schema snapshot
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/6.json` — Generated Room schema snapshot
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/7.json` — Generated Room schema snapshot
- `app/schemas/README.md` — Generated Room schema snapshot
- `app/src/debug/AndroidManifest.xml` — Native Android source, tests and resources
- `app/src/main/AndroidManifest.xml` — Native Android source, tests and resources
- `app/src/main/assets/backup.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/dashboard.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/habits.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/icon-192.png` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/icon.svg` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/index.html` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/manifest.webmanifest` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/mt.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/planner.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/sleep.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/sw.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/workout-store.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/workout-ui.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/assets/workouts.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK)
- `app/src/main/java/ir/trader/journal/data/backup/BackupEncryption.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/backup/FullAppBackupCodec.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/backup/FullAppBackupRepository.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/backup/FullAppRestoreJournal.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/backup/FullAppRoomBackupRepository.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/backup/WellnessBackupRepository.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/health/HealthConnectSleepReader.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/local/RoomStorage.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/repository/DataStoreReminderRepository.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/repository/Mt5NotificationImportRepository.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/repository/Mt5NotificationInboxRepository.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/repository/PersonalRepositories.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/repository/RoomRepositories.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/repository/WellnessRepositories.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/settings/AppSettingsRepository.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/settings/Mt5CaptureStatusRepository.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/data/TraderAppContainer.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/model/AppModuleRegistry.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/model/BackupModels.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/model/Models.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/model/PersonalModels.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/model/Reminder.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/model/WellnessModels.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/repository/Repositories.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/scheduling/PlannerSchedule.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/scheduling/ReminderSchedule.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5CloseCandidatePolicy.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5NotificationCaptureOutcome.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5NotificationCapturePolicy.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5NotificationParser.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5NotificationSourceFilter.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5PendingNotification.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/trading/TradeAnalytics.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/trading/TradeNotesCodec.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/domain/trading/TradeRiskCalculator.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/HealthPermissionRationaleActivity.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/Mt5NotificationListenerService.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/NativeMainActivity.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/platform/Mt5NotificationCaptureCoordinator.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/platform/NotificationListenerAccess.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/reminders/NativeReminderReceivers.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/components/DesignSystemGalleryScreen.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/components/TraderComponents.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/dashboard/DailyProgressRing.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/dashboard/DailyTimeline.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/life/LifeScreens.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/navigation/AppDestination.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/navigation/AppNavigation.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/onboarding/NotificationListenerAccess.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/onboarding/OnboardingSettingsScreens.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/personal/PersonalScreens.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/planner/PlannerScreens.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/reports/LifeAndFinanceReportsScreen.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/reports/TradingReportsScreen.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/settings/FullAppBackupScreen.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/theme/Color.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/theme/DesignTokens.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/theme/Theme.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/theme/Type.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/trading/TradingNumberFormatter.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/trading/TradingScreens.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/util/DateFormatter.kt` — Native Android source, tests and resources
- `app/src/main/java/ir/trader/journal/ui/wellness/WellnessScreens.kt` — Native Android source, tests and resources
- `app/src/main/res/drawable/icon.png` — Native Android source, tests and resources
- `app/src/main/res/font/inter_variable.ttf` — Native Android source, tests and resources
- `app/src/main/res/font/vazirmatn_bold.ttf` — Native Android source, tests and resources
- `app/src/main/res/font/vazirmatn_medium.ttf` — Native Android source, tests and resources
- `app/src/main/res/font/vazirmatn_regular.ttf` — Native Android source, tests and resources
- `app/src/main/res/font/vazirmatn_semibold.ttf` — Native Android source, tests and resources
- `app/src/main/res/values-fa/strings.xml` — Native Android source, tests and resources
- `app/src/main/res/values-night/styles.xml` — Native Android source, tests and resources
- `app/src/main/res/values/strings.xml` — Native Android source, tests and resources
- `app/src/main/res/values/styles.xml` — Native Android source, tests and resources
- `app/src/main/res/xml/backup_rules.xml` — Native Android source, tests and resources
- `app/src/main/res/xml/data_extraction_rules.xml` — Native Android source, tests and resources
- `app/src/screenshots/ir.trader.journal.ui.NativeScreenshotsTest.onboardingPersianLight.png` — Native Android source, tests and resources
- `app/src/screenshots/ir.trader.journal.ui.NativeScreenshotsTest.settingsPersianDark.png` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/backup/BackupEncryptionTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/backup/FullAppBackupCodecTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/backup/FullAppBackupRepositoryTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/backup/FullAppRoomBackupRepositoryTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/backup/WellnessBackupCodecTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/backup/WellnessBackupRepositoryTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/DataLayerTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/health/HealthConnectSleepReaderTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/Mt5NotificationInboxRepositoryTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/repository/Mt5NotificationImportRepositoryTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/RoomMigrationTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/settings/AppSettingsRepositoryTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/data/settings/Mt5CaptureStatusRepositoryTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/model/AppModuleRegistryTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/model/DomainModelValidationTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/model/WellnessModelsTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/scheduling/PlannerScheduleTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/scheduling/ReminderScheduleTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/trading/Mt5CloseCandidatePolicyTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/trading/Mt5NotificationCapturePolicyTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/trading/Mt5NotificationParserTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/trading/Mt5NotificationSourceFilterTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/trading/TradeAnalyticsTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/domain/trading/TradeRiskCalculatorTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ManifestThemeTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/platform/Mt5NotificationCaptureCoordinatorTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/components/DesignSystemGalleryTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/components/TraderComponentsAccessibilityTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/dashboard/DailyProgressRingTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/dashboard/DailyTimelineTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/life/LifeScreensTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/NativeScreenshotsTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/navigation/AppDestinationTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/onboarding/NotificationListenerAccessTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/onboarding/OnboardingSettingsScreenTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/onboarding/SettingsSearchTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/personal/PersonalScreensTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/planner/PlannerAccessibilityRegressionTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/planner/PlannerScreensTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/reports/LifeAndFinanceReportsScreenTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/reports/TradingReportsScreenTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/settings/FullAppBackupScreenTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/theme/TraderColorContrastTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/theme/TraderLayoutDirectionTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/theme/TraderSpacingTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/trading/TradingAccessibilityRegressionTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/trading/TradingNumberFormatterTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/trading/TradingScreenTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/trading/TradingTradeValidationTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/util/DateFormatterTest.kt` — Native Android source, tests and resources
- `app/src/test/java/ir/trader/journal/ui/wellness/WellnessScreensTest.kt` — Native Android source, tests and resources
- `assets/adaptive-icon-background.svg` — Canonical brand/artwork assets
- `assets/adaptive-icon-foreground.svg` — Canonical brand/artwork assets
- `assets/apple-touch-icon.svg` — Canonical brand/artwork assets
- `assets/banner-light.svg` — Canonical brand/artwork assets
- `assets/banner.svg` — Canonical brand/artwork assets
- `assets/diagram-architecture.svg` — Canonical brand/artwork assets
- `assets/diagram-how-it-works.svg` — Canonical brand/artwork assets
- `assets/diagram-routine-planner.svg` — Canonical brand/artwork assets
- `assets/divider.svg` — Canonical brand/artwork assets
- `assets/feature-journal.svg` — Canonical brand/artwork assets
- `assets/feature-planner.svg` — Canonical brand/artwork assets
- `assets/feature-privacy.svg` — Canonical brand/artwork assets
- `assets/feature-wellness.svg` — Canonical brand/artwork assets
- `assets/logo-mark.svg` — Canonical brand/artwork assets
- `assets/logo.svg` — Canonical brand/artwork assets
- `assets/showcase-collage.svg` — Canonical brand/artwork assets
- `assets/social-preview.svg` — Canonical brand/artwork assets
- `assets/store-feature.svg` — Canonical brand/artwork assets
- `build.gradle` — Root/build/legal/community
- `CHANGELOG.md` — Root/build/legal/community
- `CODE_OF_CONDUCT.md` — Root/build/legal/community
- `CONTRIBUTING.md` — Root/build/legal/community
- `docs-site/.nojekyll` — Static GitHub Pages site/deploy assets
- `docs-site/assets/apple-touch-icon.svg` — Static GitHub Pages site/deploy assets
- `docs-site/assets/banner.svg` — Static GitHub Pages site/deploy assets
- `docs-site/assets/diagram-how-it-works.svg` — Static GitHub Pages site/deploy assets
- `docs-site/assets/feature-journal.svg` — Static GitHub Pages site/deploy assets
- `docs-site/assets/feature-planner.svg` — Static GitHub Pages site/deploy assets
- `docs-site/assets/feature-wellness.svg` — Static GitHub Pages site/deploy assets
- `docs-site/favicon.svg` — Static GitHub Pages site/deploy assets
- `docs-site/index.html` — Static GitHub Pages site/deploy assets
- `docs-site/privacy.html` — Static GitHub Pages site/deploy assets
- `docs-site/robots.txt` — Static GitHub Pages site/deploy assets
- `docs-site/screenshots/dashboard-preview.svg` — Static GitHub Pages site/deploy assets
- `docs-site/screenshots/settings-preview.svg` — Static GitHub Pages site/deploy assets
- `docs-site/screenshots/trading-preview.svg` — Static GitHub Pages site/deploy assets
- `docs-site/site.webmanifest` — Static GitHub Pages site/deploy assets
- `docs-site/sitemap.xml` — Static GitHub Pages site/deploy assets
- `docs-site/terms.html` — Static GitHub Pages site/deploy assets
- `docs/adr/ADR-0001-native-android-architecture.md` — Documentation, audit and design
- `docs/AGENT_OPERATIONS.md` — Documentation, audit and design
- `docs/ARCHITECTURE.md` — Documentation, audit and design
- `docs/AUDIT_UX.md` — Documentation, audit and design
- `docs/BRANCH_AUDIT_2026-12-06.md` — Documentation, audit and design
- `docs/BRAND.md` — Documentation, audit and design
- `docs/brand/hero.svg` — Documentation, audit and design
- `docs/brand/social-preview.svg` — Documentation, audit and design
- `docs/BUILD_AND_TEST.md` — Documentation, audit and design
- `docs/BUILDING.md` — Documentation, audit and design
- `docs/CI_FAILURE_ANALYSIS.md` — Documentation, audit and design
- `docs/community/DONATE.md` — Documentation, audit and design
- `docs/CONTRIBUTING.md` — Documentation, audit and design
- `docs/DECISIONS.md` — Documentation, audit and design
- `docs/DESIGN_SYSTEM.md` — Documentation, audit and design
- `docs/DISCUSSIONS.md` — Documentation, audit and design
- `docs/FAQ.md` — Documentation, audit and design
- `docs/FEATURES.md` — Documentation, audit and design
- `docs/FONTS.md` — Documentation, audit and design
- `docs/GETTING_STARTED.md` — Documentation, audit and design
- `docs/governance/MASTER_PROJECT_INSTRUCTIONS.md` — Documentation, audit and design
- `docs/INSTALL.md` — Documentation, audit and design
- `docs/issues-drafts.md` — Documentation, audit and design
- `docs/journal.png` — Documentation, audit and design
- `docs/licenses/OFL-Inter.txt` — Documentation, audit and design
- `docs/licenses/OFL-Vazirmatn.txt` — Documentation, audit and design
- `docs/MASTER_ROADMAP.md` — Documentation, audit and design
- `docs/METATRADER-LOGGING.md` — Documentation, audit and design
- `docs/mt5.png` — Documentation, audit and design
- `docs/PLAN.md` — Documentation, audit and design
- `docs/PRODUCT_SCOPE.md` — Documentation, audit and design
- `docs/PROFILE-README-SNIPPET.md` — Documentation, audit and design
- `docs/PROJECT_AUDIT_2026-12-08.md` — Documentation, audit and design
- `docs/PROJECT_STATUS.md` — Documentation, audit and design
- `docs/QUALITY_AUDIT_2026-12-06.md` — Documentation, audit and design
- `docs/README.md` — Documentation, audit and design
- `docs/releases/LEGACY_APK.md` — Documentation, audit and design
- `docs/releases/native-preview-template.md` — Documentation, audit and design
- `docs/releases/phase-26.md` — Documentation, audit and design
- `docs/releases/phase-7-legacy-preview.md` — Documentation, audit and design
- `docs/releases/phase-7.md` — Documentation, audit and design
- `docs/REPO_MAP.md` — Documentation, audit and design (this generated inventory)
- `docs/REPO-SETTINGS.md` — Documentation, audit and design
- `docs/REPOSITORY_PROFILE.md` — Documentation, audit and design
- `docs/ROADMAP.md` — Documentation, audit and design
- `docs/ROUTINE-PLANNER.md` — Documentation, audit and design
- `docs/SCREENSHOTS.md` — Documentation, audit and design
- `docs/screenshots/dashboard-preview.svg` — Documentation, audit and design
- `docs/screenshots/desktop-preview.svg` — Documentation, audit and design
- `docs/screenshots/settings-preview.svg` — Documentation, audit and design
- `docs/screenshots/trading-preview.svg` — Documentation, audit and design
- `docs/STATUS.md` — Documentation, audit and design
- `docs/STORE-LISTING.md` — Documentation, audit and design
- `docs/STRUCTURE.md` — Documentation, audit and design
- `docs/SYNC_REPORT.md` — Documentation, audit and design
- `docs/today.png` — Documentation, audit and design
- `docs/TRANSLATIONS.md` — Documentation, audit and design
- `docs/TROUBLESHOOTING.md` — Documentation, audit and design
- `docs/USER-GUIDE.md` — Documentation, audit and design
- `docs/WEB_PWA.md` — Documentation, audit and design
- `gradle.properties` — Root/build/legal/community
- `gradle/wrapper/gradle-wrapper.jar` — Gradle wrapper/configuration
- `gradle/wrapper/gradle-wrapper.properties` — Gradle wrapper/configuration
- `gradlew` — Root/build/legal/community
- `gradlew.bat` — Root/build/legal/community
- `LICENSE` — Root/build/legal/community
- `PRIVACY.md` — Root/build/legal/community
- `README.fa.md` — Root/build/legal/community
- `README.md` — Root/build/legal/community
- `scripts/check-docs-sync.py` — Repository validation/automation scripts
- `scripts/check-legacy-js-syntax.sh` — Repository validation/automation scripts
- `scripts/check-repo-links.py` — Repository validation/automation scripts
- `scripts/generate-screenshots.py` — Repository validation/automation scripts
- `scripts/render-artwork.py` — Repository validation/automation scripts
- `scripts/sync_web_to_android.py` — Repository validation/automation scripts
- `scripts/test-legacy-js.sh` — Repository validation/automation scripts
- `scripts/validate-android-workflows.py` — Repository validation/automation scripts
- `scripts/validate-native-architecture.py` — Repository validation/automation scripts
- `scripts/validate-native-quality.py` — Repository validation/automation scripts
- `scripts/validate-native-runtime.py` — Repository validation/automation scripts
- `scripts/validate-native-safety.py` — Repository validation/automation scripts
- `scripts/validate-room-schemas.py` — Repository validation/automation scripts
- `SECURITY.md` — Root/build/legal/community
- `settings.gradle` — Root/build/legal/community
- `store/feature-graphic.svg` — Store listing drafts
- `store/listing-en.md` — Store listing drafts
- `store/listing-fa.md` — Store listing drafts
- `store/README.md` — Store listing drafts
- `tests/backup.js` — Legacy regression fixtures
- `tests/dashboard.js` — Legacy regression fixtures
- `tests/habits.js` — Legacy regression fixtures
- `tests/mt.js` — Legacy regression fixtures
- `tests/planner.js` — Legacy regression fixtures
- `tests/sleep.js` — Legacy regression fixtures
- `tests/static-assets.js` — Legacy regression fixtures
- `tests/workout-store.js` — Legacy regression fixtures
- `tests/workout-ui.js` — Legacy regression fixtures
- `tests/workouts.js` — Legacy regression fixtures
- `VERSION` — Root/build/legal/community
- `web/backup.js` — Frozen legacy web/PWA (not Android runtime)
- `web/dashboard.js` — Frozen legacy web/PWA (not Android runtime)
- `web/habits.js` — Frozen legacy web/PWA (not Android runtime)
- `web/icon.svg` — Frozen legacy web/PWA (not Android runtime)
- `web/index.html` — Frozen legacy web/PWA (not Android runtime)
- `web/manifest.webmanifest` — Frozen legacy web/PWA (not Android runtime)
- `web/mt.js` — Frozen legacy web/PWA (not Android runtime)
- `web/planner.js` — Frozen legacy web/PWA (not Android runtime)
- `web/README.md` — Frozen legacy web/PWA (not Android runtime)
- `web/sleep.js` — Frozen legacy web/PWA (not Android runtime)
- `web/sw.js` — Frozen legacy web/PWA (not Android runtime)
- `web/workout-store.js` — Frozen legacy web/PWA (not Android runtime)
- `web/workout-ui.js` — Frozen legacy web/PWA (not Android runtime)
- `web/workouts.js` — Frozen legacy web/PWA (not Android runtime)

## Structural and orphan audit
- Root suspects `Plan.md`, `Reading.md`, `README-APK.md`, `MASTER_PROJECT_INSTRUCTIONS.md` and `workflow-copy.txt` are absent from the live root listing; no root pointer conversion is required for those names.
- Root `CONTRIBUTING.md` and `docs/CONTRIBUTING.md` are complementary (English quick entry vs Persian Native contributor workflow); reciprocal pointer added.
- `docs/BUILDING.md` and `docs/BUILD_AND_TEST.md` are complementary (short build quickstart vs full CI/device/release guide); reciprocal pointer added.
- `README.md` and `README.fa.md` use the same heading structure and milestone IDs; duplicated intro paragraphs were removed.
- `VERSION` and the default `app/build.gradle` versionName are both `1.0-dev`; CHANGELOG keeps an Unreleased section. The docs-sync job verifies this.
- No tracked file exceeds 1 MiB. Font binaries are bundled (Vazirmatn/Inter) with OFL texts under `docs/licenses/`.
- `docs-site` now carries its required asset and screenshot copies; local link validation covers every tracked Markdown/HTML/XML document.
- Legacy duplicate JS copies under `app/src/main/assets/`, `tests/` and `web/` are intentionally preserved until NATIVE-14 regression/reference audit.
- Full semantic orphan/reference graph review remains open; a passing relative-link check proves local link targets resolve, not that every tracked source file is referenced.
