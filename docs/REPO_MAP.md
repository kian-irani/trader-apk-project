# Repository file map

Inventory snapshot: 2026-12-09
Baseline main SHA: `d45da8339194c632151c4142b7bac553399f95f6`
Inventory tree SHA: `68dcf7cb222b3eb381e5189503c1bcf63be160b0` (Phase 0 PR #223 working tree; path inventory is unchanged by this map-file content update).
Recursive Git tree: 431 entries, 333 tracked blobs and 98 directories.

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
- `scripts/`: 13 tracked files
- `SECURITY.md/`: 1 tracked files
- `settings.gradle/`: 1 tracked files
- `store/`: 4 tracked files
- `tests/`: 10 tracked files
- `VERSION/`: 1 tracked files
- `web/`: 14 tracked files
- Total tracked blobs: 333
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
- `.github/CODEOWNERS` — GitHub configuration/workflow; 314 bytes
- `.github/dependabot.yml` — GitHub configuration/workflow; 260 bytes
- `.github/ISSUE_TEMPLATE/bug_report.yml` — GitHub configuration/workflow; 1823 bytes
- `.github/ISSUE_TEMPLATE/config.yml` — GitHub configuration/workflow; 300 bytes
- `.github/ISSUE_TEMPLATE/feature_request.yml` — GitHub configuration/workflow; 1452 bytes
- `.github/ISSUE_TEMPLATE/question.yml` — GitHub configuration/workflow; 644 bytes
- `.github/ISSUE_TEMPLATE/ux_feedback.yml` — GitHub configuration/workflow; 901 bytes
- `.github/labeler.yml` — GitHub configuration/workflow; 358 bytes
- `.github/labels.yml` — GitHub configuration/workflow; 725 bytes
- `.github/PULL_REQUEST_TEMPLATE.md` — GitHub configuration/workflow; 1447 bytes
- `.github/skills/github-project-phase-delivery/SKILL.md` — GitHub configuration/workflow; 10049 bytes
- `.github/skills/README.md` — GitHub configuration/workflow; 1280 bytes
- `.github/workflows/artwork-export.yml` — GitHub configuration/workflow; 716 bytes
- `.github/workflows/build.yml` — GitHub configuration/workflow; 3024 bytes
- `.github/workflows/ci.yml` — GitHub configuration/workflow; 4246 bytes
- `.github/workflows/codeql.yml` — GitHub configuration/workflow; 1763 bytes
- `.github/workflows/delete-merged-topic-branch.yml` — GitHub configuration/workflow; 3704 bytes
- `.github/workflows/dependency-review.yml` — GitHub configuration/workflow; 1156 bytes
- `.github/workflows/link-check.yml` — GitHub configuration/workflow; 622 bytes
- `.github/workflows/pages.yml` — GitHub configuration/workflow; 2157 bytes
- `.github/workflows/phase-preview-release.yml` — GitHub configuration/workflow; 4240 bytes
- `.github/workflows/release.yml` — GitHub configuration/workflow; 6390 bytes
- `.github/workflows/room-schema-record.yml` — GitHub configuration/workflow; 2030 bytes
- `.github/workflows/screenshot-baseline-commit.yml` — GitHub configuration/workflow; 2282 bytes
- `.github/workflows/screenshot-record.yml` — GitHub configuration/workflow; 1626 bytes
- `.github/workflows/web-validation.yml` — GitHub configuration/workflow; 1028 bytes
- `.gitignore` — Root/build/legal/community; 330 bytes
- `AGENTS.md` — Root/build/legal/community; 11077 bytes
- `app/build.gradle` — Root/build/legal/community; 3824 bytes
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/1.json` — Generated Room schema snapshot; 15428 bytes
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/2.json` — Generated Room schema snapshot; 28325 bytes
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/3.json` — Generated Room schema snapshot; 33974 bytes
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/4.json` — Generated Room schema snapshot; 38358 bytes
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/5.json` — Generated Room schema snapshot; 38696 bytes
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/6.json` — Generated Room schema snapshot; 39483 bytes
- `app/schemas/ir.trader.journal.data.local.TraderDatabase/7.json` — Generated Room schema snapshot; 39655 bytes
- `app/schemas/README.md` — Generated Room schema snapshot; 862 bytes
- `app/src/debug/AndroidManifest.xml` — Native Android source, tests and resources; 368 bytes
- `app/src/main/AndroidManifest.xml` — Native Android source, tests and resources; 3394 bytes
- `app/src/main/assets/backup.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 8597 bytes
- `app/src/main/assets/dashboard.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 1483 bytes
- `app/src/main/assets/habits.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 6422 bytes
- `app/src/main/assets/icon-192.png` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 2964 bytes
- `app/src/main/assets/icon.svg` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 379 bytes
- `app/src/main/assets/index.html` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 147226 bytes
- `app/src/main/assets/manifest.webmanifest` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 503 bytes
- `app/src/main/assets/mt.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 6836 bytes
- `app/src/main/assets/planner.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 4242 bytes
- `app/src/main/assets/sleep.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 5039 bytes
- `app/src/main/assets/sw.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 843 bytes
- `app/src/main/assets/workout-store.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 6819 bytes
- `app/src/main/assets/workout-ui.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 18641 bytes
- `app/src/main/assets/workouts.js` — Frozen legacy HTML/JS/PWA regression mirror (excluded from APK); 6778 bytes
- `app/src/main/java/ir/trader/journal/data/backup/BackupEncryption.kt` — Native Android source, tests and resources; 3663 bytes
- `app/src/main/java/ir/trader/journal/data/backup/FullAppBackupCodec.kt` — Native Android source, tests and resources; 22002 bytes
- `app/src/main/java/ir/trader/journal/data/backup/FullAppBackupRepository.kt` — Native Android source, tests and resources; 6478 bytes
- `app/src/main/java/ir/trader/journal/data/backup/FullAppRestoreJournal.kt` — Native Android source, tests and resources; 1821 bytes
- `app/src/main/java/ir/trader/journal/data/backup/FullAppRoomBackupRepository.kt` — Native Android source, tests and resources; 8975 bytes
- `app/src/main/java/ir/trader/journal/data/backup/WellnessBackupRepository.kt` — Native Android source, tests and resources; 12545 bytes
- `app/src/main/java/ir/trader/journal/data/health/HealthConnectSleepReader.kt` — Native Android source, tests and resources; 5438 bytes
- `app/src/main/java/ir/trader/journal/data/local/RoomStorage.kt` — Native Android source, tests and resources; 27369 bytes
- `app/src/main/java/ir/trader/journal/data/repository/DataStoreReminderRepository.kt` — Native Android source, tests and resources; 7697 bytes
- `app/src/main/java/ir/trader/journal/data/repository/Mt5NotificationImportRepository.kt` — Native Android source, tests and resources; 6148 bytes
- `app/src/main/java/ir/trader/journal/data/repository/Mt5NotificationInboxRepository.kt` — Native Android source, tests and resources; 5569 bytes
- `app/src/main/java/ir/trader/journal/data/repository/PersonalRepositories.kt` — Native Android source, tests and resources; 2750 bytes
- `app/src/main/java/ir/trader/journal/data/repository/RoomRepositories.kt` — Native Android source, tests and resources; 5832 bytes
- `app/src/main/java/ir/trader/journal/data/repository/WellnessRepositories.kt` — Native Android source, tests and resources; 4904 bytes
- `app/src/main/java/ir/trader/journal/data/settings/AppSettingsRepository.kt` — Native Android source, tests and resources; 2994 bytes
- `app/src/main/java/ir/trader/journal/data/settings/Mt5CaptureStatusRepository.kt` — Native Android source, tests and resources; 1531 bytes
- `app/src/main/java/ir/trader/journal/data/TraderAppContainer.kt` — Native Android source, tests and resources; 2038 bytes
- `app/src/main/java/ir/trader/journal/domain/model/AppModuleRegistry.kt` — Native Android source, tests and resources; 3825 bytes
- `app/src/main/java/ir/trader/journal/domain/model/BackupModels.kt` — Native Android source, tests and resources; 571 bytes
- `app/src/main/java/ir/trader/journal/domain/model/Models.kt` — Native Android source, tests and resources; 7384 bytes
- `app/src/main/java/ir/trader/journal/domain/model/PersonalModels.kt` — Native Android source, tests and resources; 1605 bytes
- `app/src/main/java/ir/trader/journal/domain/model/Reminder.kt` — Native Android source, tests and resources; 1252 bytes
- `app/src/main/java/ir/trader/journal/domain/model/WellnessModels.kt` — Native Android source, tests and resources; 3901 bytes
- `app/src/main/java/ir/trader/journal/domain/repository/Repositories.kt` — Native Android source, tests and resources; 3360 bytes
- `app/src/main/java/ir/trader/journal/domain/scheduling/PlannerSchedule.kt` — Native Android source, tests and resources; 3114 bytes
- `app/src/main/java/ir/trader/journal/domain/scheduling/ReminderSchedule.kt` — Native Android source, tests and resources; 1364 bytes
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5CloseCandidatePolicy.kt` — Native Android source, tests and resources; 1270 bytes
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5NotificationCaptureOutcome.kt` — Native Android source, tests and resources; 390 bytes
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5NotificationCapturePolicy.kt` — Native Android source, tests and resources; 529 bytes
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5NotificationParser.kt` — Native Android source, tests and resources; 5223 bytes
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5NotificationSourceFilter.kt` — Native Android source, tests and resources; 454 bytes
- `app/src/main/java/ir/trader/journal/domain/trading/Mt5PendingNotification.kt` — Native Android source, tests and resources; 608 bytes
- `app/src/main/java/ir/trader/journal/domain/trading/TradeAnalytics.kt` — Native Android source, tests and resources; 6142 bytes
- `app/src/main/java/ir/trader/journal/domain/trading/TradeNotesCodec.kt` — Native Android source, tests and resources; 1386 bytes
- `app/src/main/java/ir/trader/journal/domain/trading/TradeRiskCalculator.kt` — Native Android source, tests and resources; 1645 bytes
- `app/src/main/java/ir/trader/journal/HealthPermissionRationaleActivity.kt` — Native Android source, tests and resources; 2317 bytes
- `app/src/main/java/ir/trader/journal/Mt5NotificationListenerService.kt` — Native Android source, tests and resources; 6378 bytes
- `app/src/main/java/ir/trader/journal/NativeMainActivity.kt` — Native Android source, tests and resources; 3606 bytes
- `app/src/main/java/ir/trader/journal/platform/Mt5NotificationCaptureCoordinator.kt` — Native Android source, tests and resources; 4007 bytes
- `app/src/main/java/ir/trader/journal/platform/NotificationListenerAccess.kt` — Native Android source, tests and resources; 813 bytes
- `app/src/main/java/ir/trader/journal/reminders/NativeReminderReceivers.kt` — Native Android source, tests and resources; 11341 bytes
- `app/src/main/java/ir/trader/journal/ui/components/DesignSystemGalleryScreen.kt` — Native Android source, tests and resources; 4345 bytes
- `app/src/main/java/ir/trader/journal/ui/components/TraderComponents.kt` — Native Android source, tests and resources; 5423 bytes
- `app/src/main/java/ir/trader/journal/ui/dashboard/DailyProgressRing.kt` — Native Android source, tests and resources; 1691 bytes
- `app/src/main/java/ir/trader/journal/ui/dashboard/DailyTimeline.kt` — Native Android source, tests and resources; 7053 bytes
- `app/src/main/java/ir/trader/journal/ui/life/LifeScreens.kt` — Native Android source, tests and resources; 27689 bytes
- `app/src/main/java/ir/trader/journal/ui/navigation/AppDestination.kt` — Native Android source, tests and resources; 1453 bytes
- `app/src/main/java/ir/trader/journal/ui/navigation/AppNavigation.kt` — Native Android source, tests and resources; 28557 bytes
- `app/src/main/java/ir/trader/journal/ui/onboarding/NotificationListenerAccess.kt` — Native Android source, tests and resources; 607 bytes
- `app/src/main/java/ir/trader/journal/ui/onboarding/OnboardingSettingsScreens.kt` — Native Android source, tests and resources; 31526 bytes
- `app/src/main/java/ir/trader/journal/ui/personal/PersonalScreens.kt` — Native Android source, tests and resources; 18984 bytes
- `app/src/main/java/ir/trader/journal/ui/planner/PlannerScreens.kt` — Native Android source, tests and resources; 28970 bytes
- `app/src/main/java/ir/trader/journal/ui/reports/LifeAndFinanceReportsScreen.kt` — Native Android source, tests and resources; 13009 bytes
- `app/src/main/java/ir/trader/journal/ui/reports/TradingReportsScreen.kt` — Native Android source, tests and resources; 12250 bytes
- `app/src/main/java/ir/trader/journal/ui/settings/FullAppBackupScreen.kt` — Native Android source, tests and resources; 17026 bytes
- `app/src/main/java/ir/trader/journal/ui/theme/Color.kt` — Native Android source, tests and resources; 4149 bytes
- `app/src/main/java/ir/trader/journal/ui/theme/DesignTokens.kt` — Native Android source, tests and resources; 1212 bytes
- `app/src/main/java/ir/trader/journal/ui/theme/Theme.kt` — Native Android source, tests and resources; 3556 bytes
- `app/src/main/java/ir/trader/journal/ui/theme/Type.kt` — Native Android source, tests and resources; 2024 bytes
- `app/src/main/java/ir/trader/journal/ui/trading/TradingNumberFormatter.kt` — Native Android source, tests and resources; 1016 bytes
- `app/src/main/java/ir/trader/journal/ui/trading/TradingScreens.kt` — Native Android source, tests and resources; 36804 bytes
- `app/src/main/java/ir/trader/journal/ui/util/DateFormatter.kt` — Native Android source, tests and resources; 743 bytes
- `app/src/main/java/ir/trader/journal/ui/wellness/WellnessScreens.kt` — Native Android source, tests and resources; 36550 bytes
- `app/src/main/res/drawable/icon.png` — Native Android source, tests and resources; 5839 bytes
- `app/src/main/res/font/inter_variable.ttf` — Native Android source, tests and resources; 879708 bytes
- `app/src/main/res/font/vazirmatn_bold.ttf` — Native Android source, tests and resources; 123036 bytes
- `app/src/main/res/font/vazirmatn_medium.ttf` — Native Android source, tests and resources; 122656 bytes
- `app/src/main/res/font/vazirmatn_regular.ttf` — Native Android source, tests and resources; 122752 bytes
- `app/src/main/res/font/vazirmatn_semibold.ttf` — Native Android source, tests and resources; 122920 bytes
- `app/src/main/res/values-fa/strings.xml` — Native Android source, tests and resources; 1915 bytes
- `app/src/main/res/values-night/styles.xml` — Native Android source, tests and resources; 279 bytes
- `app/src/main/res/values/strings.xml` — Native Android source, tests and resources; 1427 bytes
- `app/src/main/res/values/styles.xml` — Native Android source, tests and resources; 787 bytes
- `app/src/main/res/xml/backup_rules.xml` — Native Android source, tests and resources; 293 bytes
- `app/src/main/res/xml/data_extraction_rules.xml` — Native Android source, tests and resources; 757 bytes
- `app/src/screenshots/ir.trader.journal.ui.NativeScreenshotsTest.onboardingPersianLight.png` — Native Android source, tests and resources; 40221 bytes
- `app/src/screenshots/ir.trader.journal.ui.NativeScreenshotsTest.settingsPersianDark.png` — Native Android source, tests and resources; 34269 bytes
- `app/src/test/java/ir/trader/journal/data/backup/BackupEncryptionTest.kt` — Native Android source, tests and resources; 2301 bytes
- `app/src/test/java/ir/trader/journal/data/backup/FullAppBackupCodecTest.kt` — Native Android source, tests and resources; 5954 bytes
- `app/src/test/java/ir/trader/journal/data/backup/FullAppBackupRepositoryTest.kt` — Native Android source, tests and resources; 14997 bytes
- `app/src/test/java/ir/trader/journal/data/backup/FullAppRoomBackupRepositoryTest.kt` — Native Android source, tests and resources; 8235 bytes
- `app/src/test/java/ir/trader/journal/data/backup/WellnessBackupCodecTest.kt` — Native Android source, tests and resources; 2550 bytes
- `app/src/test/java/ir/trader/journal/data/backup/WellnessBackupRepositoryTest.kt` — Native Android source, tests and resources; 2947 bytes
- `app/src/test/java/ir/trader/journal/data/DataLayerTest.kt` — Native Android source, tests and resources; 19993 bytes
- `app/src/test/java/ir/trader/journal/data/health/HealthConnectSleepReaderTest.kt` — Native Android source, tests and resources; 4605 bytes
- `app/src/test/java/ir/trader/journal/data/Mt5NotificationInboxRepositoryTest.kt` — Native Android source, tests and resources; 13105 bytes
- `app/src/test/java/ir/trader/journal/data/repository/Mt5NotificationImportRepositoryTest.kt` — Native Android source, tests and resources; 12102 bytes
- `app/src/test/java/ir/trader/journal/data/RoomMigrationTest.kt` — Native Android source, tests and resources; 7991 bytes
- `app/src/test/java/ir/trader/journal/data/settings/AppSettingsRepositoryTest.kt` — Native Android source, tests and resources; 4082 bytes
- `app/src/test/java/ir/trader/journal/data/settings/Mt5CaptureStatusRepositoryTest.kt` — Native Android source, tests and resources; 2885 bytes
- `app/src/test/java/ir/trader/journal/domain/model/AppModuleRegistryTest.kt` — Native Android source, tests and resources; 1896 bytes
- `app/src/test/java/ir/trader/journal/domain/model/DomainModelValidationTest.kt` — Native Android source, tests and resources; 6569 bytes
- `app/src/test/java/ir/trader/journal/domain/model/WellnessModelsTest.kt` — Native Android source, tests and resources; 1824 bytes
- `app/src/test/java/ir/trader/journal/domain/scheduling/PlannerScheduleTest.kt` — Native Android source, tests and resources; 3996 bytes
- `app/src/test/java/ir/trader/journal/domain/scheduling/ReminderScheduleTest.kt` — Native Android source, tests and resources; 2118 bytes
- `app/src/test/java/ir/trader/journal/domain/trading/Mt5CloseCandidatePolicyTest.kt` — Native Android source, tests and resources; 3303 bytes
- `app/src/test/java/ir/trader/journal/domain/trading/Mt5NotificationCapturePolicyTest.kt` — Native Android source, tests and resources; 1513 bytes
- `app/src/test/java/ir/trader/journal/domain/trading/Mt5NotificationParserTest.kt` — Native Android source, tests and resources; 3903 bytes
- `app/src/test/java/ir/trader/journal/domain/trading/Mt5NotificationSourceFilterTest.kt` — Native Android source, tests and resources; 805 bytes
- `app/src/test/java/ir/trader/journal/domain/trading/TradeAnalyticsTest.kt` — Native Android source, tests and resources; 7416 bytes
- `app/src/test/java/ir/trader/journal/domain/trading/TradeRiskCalculatorTest.kt` — Native Android source, tests and resources; 2809 bytes
- `app/src/test/java/ir/trader/journal/ManifestThemeTest.kt` — Native Android source, tests and resources; 628 bytes
- `app/src/test/java/ir/trader/journal/platform/Mt5NotificationCaptureCoordinatorTest.kt` — Native Android source, tests and resources; 10552 bytes
- `app/src/test/java/ir/trader/journal/ui/components/DesignSystemGalleryTest.kt` — Native Android source, tests and resources; 2381 bytes
- `app/src/test/java/ir/trader/journal/ui/components/TraderComponentsAccessibilityTest.kt` — Native Android source, tests and resources; 2551 bytes
- `app/src/test/java/ir/trader/journal/ui/dashboard/DailyProgressRingTest.kt` — Native Android source, tests and resources; 2050 bytes
- `app/src/test/java/ir/trader/journal/ui/dashboard/DailyTimelineTest.kt` — Native Android source, tests and resources; 4193 bytes
- `app/src/test/java/ir/trader/journal/ui/life/LifeScreensTest.kt` — Native Android source, tests and resources; 6205 bytes
- `app/src/test/java/ir/trader/journal/ui/NativeScreenshotsTest.kt` — Native Android source, tests and resources; 2687 bytes
- `app/src/test/java/ir/trader/journal/ui/navigation/AppDestinationTest.kt` — Native Android source, tests and resources; 2203 bytes
- `app/src/test/java/ir/trader/journal/ui/onboarding/NotificationListenerAccessTest.kt` — Native Android source, tests and resources; 2815 bytes
- `app/src/test/java/ir/trader/journal/ui/onboarding/OnboardingSettingsScreenTest.kt` — Native Android source, tests and resources; 10394 bytes
- `app/src/test/java/ir/trader/journal/ui/onboarding/SettingsSearchTest.kt` — Native Android source, tests and resources; 3826 bytes
- `app/src/test/java/ir/trader/journal/ui/personal/PersonalScreensTest.kt` — Native Android source, tests and resources; 3355 bytes
- `app/src/test/java/ir/trader/journal/ui/planner/PlannerAccessibilityRegressionTest.kt` — Native Android source, tests and resources; 4397 bytes
- `app/src/test/java/ir/trader/journal/ui/planner/PlannerScreensTest.kt` — Native Android source, tests and resources; 7997 bytes
- `app/src/test/java/ir/trader/journal/ui/reports/LifeAndFinanceReportsScreenTest.kt` — Native Android source, tests and resources; 6220 bytes
- `app/src/test/java/ir/trader/journal/ui/reports/TradingReportsScreenTest.kt` — Native Android source, tests and resources; 5704 bytes
- `app/src/test/java/ir/trader/journal/ui/settings/FullAppBackupScreenTest.kt` — Native Android source, tests and resources; 1256 bytes
- `app/src/test/java/ir/trader/journal/ui/theme/TraderColorContrastTest.kt` — Native Android source, tests and resources; 2419 bytes
- `app/src/test/java/ir/trader/journal/ui/theme/TraderLayoutDirectionTest.kt` — Native Android source, tests and resources; 846 bytes
- `app/src/test/java/ir/trader/journal/ui/theme/TraderSpacingTest.kt` — Native Android source, tests and resources; 746 bytes
- `app/src/test/java/ir/trader/journal/ui/trading/TradingAccessibilityRegressionTest.kt` — Native Android source, tests and resources; 2815 bytes
- `app/src/test/java/ir/trader/journal/ui/trading/TradingNumberFormatterTest.kt` — Native Android source, tests and resources; 809 bytes
- `app/src/test/java/ir/trader/journal/ui/trading/TradingScreenTest.kt` — Native Android source, tests and resources; 11546 bytes
- `app/src/test/java/ir/trader/journal/ui/trading/TradingTradeValidationTest.kt` — Native Android source, tests and resources; 3979 bytes
- `app/src/test/java/ir/trader/journal/ui/util/DateFormatterTest.kt` — Native Android source, tests and resources; 462 bytes
- `app/src/test/java/ir/trader/journal/ui/wellness/WellnessScreensTest.kt` — Native Android source, tests and resources; 16039 bytes
- `assets/adaptive-icon-background.svg` — Canonical brand/artwork assets; 162 bytes
- `assets/adaptive-icon-foreground.svg` — Canonical brand/artwork assets; 357 bytes
- `assets/apple-touch-icon.svg` — Canonical brand/artwork assets; 422 bytes
- `assets/banner-light.svg` — Canonical brand/artwork assets; 1700 bytes
- `assets/banner.svg` — Canonical brand/artwork assets; 2819 bytes
- `assets/diagram-architecture.svg` — Canonical brand/artwork assets; 1601 bytes
- `assets/diagram-how-it-works.svg` — Canonical brand/artwork assets; 1339 bytes
- `assets/diagram-routine-planner.svg` — Canonical brand/artwork assets; 1211 bytes
- `assets/divider.svg` — Canonical brand/artwork assets; 350 bytes
- `assets/feature-journal.svg` — Canonical brand/artwork assets; 1124 bytes
- `assets/feature-planner.svg` — Canonical brand/artwork assets; 1118 bytes
- `assets/feature-privacy.svg` — Canonical brand/artwork assets; 863 bytes
- `assets/feature-wellness.svg` — Canonical brand/artwork assets; 1113 bytes
- `assets/logo-mark.svg` — Canonical brand/artwork assets; 621 bytes
- `assets/logo.svg` — Canonical brand/artwork assets; 710 bytes
- `assets/showcase-collage.svg` — Canonical brand/artwork assets; 2815 bytes
- `assets/social-preview.svg` — Canonical brand/artwork assets; 2418 bytes
- `assets/store-feature.svg` — Canonical brand/artwork assets; 1045 bytes
- `build.gradle` — Root/build/legal/community; 394 bytes
- `CHANGELOG.md` — Root/build/legal/community; 18760 bytes
- `CODE_OF_CONDUCT.md` — Root/build/legal/community; 1362 bytes
- `CONTRIBUTING.md` — Root/build/legal/community; 2366 bytes
- `docs-site/.nojekyll` — Static GitHub Pages site/deploy assets
- `docs-site/assets/apple-touch-icon.svg` — Static GitHub Pages site/deploy assets; 422 bytes
- `docs-site/assets/banner.svg` — Static GitHub Pages site/deploy assets; 2819 bytes
- `docs-site/assets/diagram-how-it-works.svg` — Static GitHub Pages site/deploy assets; 1339 bytes
- `docs-site/assets/feature-journal.svg` — Static GitHub Pages site/deploy assets; 1124 bytes
- `docs-site/assets/feature-planner.svg` — Static GitHub Pages site/deploy assets; 1118 bytes
- `docs-site/assets/feature-wellness.svg` — Static GitHub Pages site/deploy assets; 1113 bytes
- `docs-site/favicon.svg` — Static GitHub Pages site/deploy assets; 306 bytes
- `docs-site/index.html` — Static GitHub Pages site/deploy assets; 23006 bytes
- `docs-site/privacy.html` — Static GitHub Pages site/deploy assets; 1437 bytes
- `docs-site/robots.txt` — Static GitHub Pages site/deploy assets; 92 bytes
- `docs-site/screenshots/dashboard-preview.svg` — Static GitHub Pages site/deploy assets; 2755 bytes
- `docs-site/screenshots/settings-preview.svg` — Static GitHub Pages site/deploy assets; 2619 bytes
- `docs-site/screenshots/trading-preview.svg` — Static GitHub Pages site/deploy assets; 2567 bytes
- `docs-site/site.webmanifest` — Static GitHub Pages site/deploy assets; 243 bytes
- `docs-site/sitemap.xml` — Static GitHub Pages site/deploy assets; 339 bytes
- `docs-site/terms.html` — Static GitHub Pages site/deploy assets; 1467 bytes
- `docs/adr/ADR-0001-native-android-architecture.md` — Documentation, audit and design; 19094 bytes
- `docs/AGENT_OPERATIONS.md` — Documentation, audit and design; 11106 bytes
- `docs/ARCHITECTURE.md` — Documentation, audit and design; 6640 bytes
- `docs/AUDIT_UX.md` — Documentation, audit and design; 9242 bytes
- `docs/BRANCH_AUDIT_2026-12-06.md` — Documentation, audit and design; 10575 bytes
- `docs/BRAND.md` — Documentation, audit and design; 3446 bytes
- `docs/brand/hero.svg` — Documentation, audit and design; 2812 bytes
- `docs/brand/social-preview.svg` — Documentation, audit and design; 3084 bytes
- `docs/BUILD_AND_TEST.md` — Documentation, audit and design; 6561 bytes
- `docs/BUILDING.md` — Documentation, audit and design; 2068 bytes
- `docs/CI_FAILURE_ANALYSIS.md` — Documentation, audit and design; 4418 bytes
- `docs/community/DONATE.md` — Documentation, audit and design; 4087 bytes
- `docs/CONTRIBUTING.md` — Documentation, audit and design; 6439 bytes
- `docs/DECISIONS.md` — Documentation, audit and design; 1897 bytes
- `docs/DESIGN_SYSTEM.md` — Documentation, audit and design; 7571 bytes
- `docs/DISCUSSIONS.md` — Documentation, audit and design; 1086 bytes
- `docs/FAQ.md` — Documentation, audit and design; 1916 bytes
- `docs/FEATURES.md` — Documentation, audit and design; 7215 bytes
- `docs/FONTS.md` — Documentation, audit and design; 1198 bytes
- `docs/GETTING_STARTED.md` — Documentation, audit and design; 1179 bytes
- `docs/governance/MASTER_PROJECT_INSTRUCTIONS.md` — Documentation, audit and design; 22525 bytes
- `docs/INSTALL.md` — Documentation, audit and design; 1460 bytes
- `docs/issues-drafts.md` — Documentation, audit and design; 1145 bytes
- `docs/journal.png` — Documentation, audit and design; 156900 bytes
- `docs/licenses/OFL-Inter.txt` — Documentation, audit and design; 4380 bytes
- `docs/licenses/OFL-Vazirmatn.txt` — Documentation, audit and design; 4391 bytes
- `docs/MASTER_ROADMAP.md` — Documentation, audit and design; 17506 bytes
- `docs/METATRADER-LOGGING.md` — Documentation, audit and design; 9333 bytes
- `docs/mt5.png` — Documentation, audit and design; 178408 bytes
- `docs/PLAN.md` — Documentation, audit and design; 40642 bytes
- `docs/PRODUCT_SCOPE.md` — Documentation, audit and design; 6953 bytes
- `docs/PROFILE-README-SNIPPET.md` — Documentation, audit and design; 959 bytes
- `docs/PROJECT_AUDIT_2026-12-08.md` — Documentation, audit and design; 14210 bytes
- `docs/PROJECT_STATUS.md` — Documentation, audit and design; 503 bytes
- `docs/QUALITY_AUDIT_2026-12-06.md` — Documentation, audit and design; 10965 bytes
- `docs/README.md` — Documentation, audit and design; 3187 bytes
- `docs/releases/LEGACY_APK.md` — Documentation, audit and design; 4001 bytes
- `docs/releases/native-preview-template.md` — Documentation, audit and design; 1794 bytes
- `docs/releases/phase-26.md` — Documentation, audit and design; 3226 bytes
- `docs/releases/phase-7-legacy-preview.md` — Documentation, audit and design; 2715 bytes
- `docs/releases/phase-7.md` — Documentation, audit and design; 1997 bytes
- `docs/REPO_MAP.md` — Documentation, audit and design (this generated inventory)
- `docs/REPO-SETTINGS.md` — Documentation, audit and design; 8937 bytes
- `docs/REPOSITORY_PROFILE.md` — Documentation, audit and design; 3717 bytes
- `docs/ROADMAP.md` — Documentation, audit and design; 7702 bytes
- `docs/ROUTINE-PLANNER.md` — Documentation, audit and design; 1524 bytes
- `docs/SCREENSHOTS.md` — Documentation, audit and design; 3429 bytes
- `docs/screenshots/dashboard-preview.svg` — Documentation, audit and design; 2755 bytes
- `docs/screenshots/desktop-preview.svg` — Documentation, audit and design; 1966 bytes
- `docs/screenshots/settings-preview.svg` — Documentation, audit and design; 2619 bytes
- `docs/screenshots/trading-preview.svg` — Documentation, audit and design; 2567 bytes
- `docs/STATUS.md` — Documentation, audit and design; 29398 bytes
- `docs/STORE-LISTING.md` — Documentation, audit and design; 2443 bytes
- `docs/STRUCTURE.md` — Documentation, audit and design; 3108 bytes
- `docs/SYNC_REPORT.md` — Documentation, audit and design; 62076 bytes
- `docs/today.png` — Documentation, audit and design; 156318 bytes
- `docs/TRANSLATIONS.md` — Documentation, audit and design; 844 bytes
- `docs/TROUBLESHOOTING.md` — Documentation, audit and design; 1785 bytes
- `docs/USER-GUIDE.md` — Documentation, audit and design; 2648 bytes
- `docs/WEB_PWA.md` — Documentation, audit and design; 2655 bytes
- `gradle.properties` — Root/build/legal/community; 100 bytes
- `gradle/wrapper/gradle-wrapper.jar` — Gradle wrapper/configuration; 44309 bytes
- `gradle/wrapper/gradle-wrapper.properties` — Gradle wrapper/configuration; 340 bytes
- `gradlew` — Root/build/legal/community; 8733 bytes
- `gradlew.bat` — Root/build/legal/community; 2937 bytes
- `LICENSE` — Root/build/legal/community; 1067 bytes
- `PRIVACY.md` — Root/build/legal/community; 3016 bytes
- `README.fa.md` — Root/build/legal/community; 25712 bytes
- `README.md` — Root/build/legal/community; 19345 bytes
- `scripts/check-docs-sync.py` — Repository validation/automation scripts; 5944 bytes
- `scripts/check-legacy-js-syntax.sh` — Repository validation/automation scripts; 307 bytes
- `scripts/check-repo-links.py` — Repository validation/automation scripts; 2297 bytes
- `scripts/generate-screenshots.py` — Repository validation/automation scripts; 1042 bytes
- `scripts/render-artwork.py` — Repository validation/automation scripts; 7281 bytes
- `scripts/sync_web_to_android.py` — Repository validation/automation scripts; 860 bytes
- `scripts/test-legacy-js.sh` — Repository validation/automation scripts; 438 bytes
- `scripts/validate-android-workflows.py` — Repository validation/automation scripts; 5041 bytes
- `scripts/validate-native-architecture.py` — Repository validation/automation scripts; 1734 bytes
- `scripts/validate-native-quality.py` — Repository validation/automation scripts; 5641 bytes
- `scripts/validate-native-runtime.py` — Repository validation/automation scripts; 2232 bytes
- `scripts/validate-native-safety.py` — Repository validation/automation scripts; 9309 bytes
- `scripts/validate-room-schemas.py` — Repository validation/automation scripts; 4867 bytes
- `SECURITY.md` — Root/build/legal/community; 1622 bytes
- `settings.gradle` — Root/build/legal/community; 630 bytes
- `store/feature-graphic.svg` — Store listing drafts; 967 bytes
- `store/listing-en.md` — Store listing drafts; 636 bytes
- `store/listing-fa.md` — Store listing drafts; 1163 bytes
- `store/README.md` — Store listing drafts; 396 bytes
- `tests/backup.js` — Legacy regression fixtures; 6145 bytes
- `tests/dashboard.js` — Legacy regression fixtures; 1685 bytes
- `tests/habits.js` — Legacy regression fixtures; 4288 bytes
- `tests/mt.js` — Legacy regression fixtures; 3546 bytes
- `tests/planner.js` — Legacy regression fixtures; 4596 bytes
- `tests/sleep.js` — Legacy regression fixtures; 2720 bytes
- `tests/static-assets.js` — Legacy regression fixtures; 8249 bytes
- `tests/workout-store.js` — Legacy regression fixtures; 6589 bytes
- `tests/workout-ui.js` — Legacy regression fixtures; 1514 bytes
- `tests/workouts.js` — Legacy regression fixtures; 3795 bytes
- `VERSION` — Root/build/legal/community; 8 bytes
- `web/backup.js` — Frozen legacy web/PWA (not Android runtime); 8597 bytes
- `web/dashboard.js` — Frozen legacy web/PWA (not Android runtime); 1483 bytes
- `web/habits.js` — Frozen legacy web/PWA (not Android runtime); 6422 bytes
- `web/icon.svg` — Frozen legacy web/PWA (not Android runtime); 379 bytes
- `web/index.html` — Frozen legacy web/PWA (not Android runtime); 147226 bytes
- `web/manifest.webmanifest` — Frozen legacy web/PWA (not Android runtime); 503 bytes
- `web/mt.js` — Frozen legacy web/PWA (not Android runtime); 6836 bytes
- `web/planner.js` — Frozen legacy web/PWA (not Android runtime); 4242 bytes
- `web/README.md` — Frozen legacy web/PWA (not Android runtime); 637 bytes
- `web/sleep.js` — Frozen legacy web/PWA (not Android runtime); 5039 bytes
- `web/sw.js` — Frozen legacy web/PWA (not Android runtime); 843 bytes
- `web/workout-store.js` — Frozen legacy web/PWA (not Android runtime); 6819 bytes
- `web/workout-ui.js` — Frozen legacy web/PWA (not Android runtime); 18641 bytes
- `web/workouts.js` — Frozen legacy web/PWA (not Android runtime); 6778 bytes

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
