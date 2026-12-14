package ir.trader.journal.ui.navigation

import androidx.navigation.compose.composable
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.ui.onboarding.OnboardingScreen
import ir.trader.journal.ui.onboarding.SettingsScreen
import ir.trader.journal.ui.onboarding.WelcomeTourScreen
import ir.trader.journal.ui.settings.FullAppBackupScreen
import ir.trader.journal.reminders.ReminderAlarmScheduler
import kotlinx.coroutines.launch
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import ir.trader.journal.data.TraderAppContainer

internal fun NavGraphBuilder.registerOnboardingRoutes(
    navController: NavHostController,
    container: TraderAppContainer,
    state: AppNavigationState,
) {
    run {
    val settings = state.settings
    val scope = state.scope
    val today = state.today
    val tasks = state.tasks
    val plannerTemplates = state.plannerTemplates
    val onboardingStatuses = state.onboardingStatuses
    val reminders = state.reminders

                composable(AppDestination.ONBOARDING.route) {
                    OnboardingScreen(
                        initial = settings,
                        templates = plannerTemplates,
                        existingTasks = tasks.orEmpty(),
                        existingStatuses = onboardingStatuses.orEmpty(),
                        existingReminders = reminders.orEmpty(),
                        existingDataLoaded = tasks != null && onboardingStatuses != null && reminders != null,
                        today = today,
                        showWelcomeTour = true,
                        showTemplateSelection = true,
                        onApplyTemplate = { preview ->
                            container.plannerRepository.applyGeneratedChanges(
                                preview.taskIdsToDelete,
                                preview.tasksToUpsert,
                            )
                        },
                        onComplete = { completed ->
                            scope.launch { container.settings.update { completed } }
                        },
                    )
                }
    }

    run {
                composable(AppDestination.WELCOME_TOUR.route) {
                    WelcomeTourScreen(
                        onStart = { navController.popBackStack() },
                        onSkip = { navController.popBackStack() },
                    )
                }
    }

    run {
    val settings = state.settings
    val scope = state.scope
    val riskSettings = state.riskSettings

                composable(AppDestination.SETTINGS.route) {
                    SettingsScreen(
                        settings = settings,
                        riskSettings = riskSettings,
                        onSaveRiskSettings = { container.tradeRiskRulesRepository.save(it) },
                        onSave = { updated ->
                            scope.launch { container.settings.update { updated } }
                        },
                        onResetPreferences = {
                            scope.launch { container.settings.update { AppSettings(hasCompletedOnboarding = true) } }
                        },
                        onOpenBackup = { navController.navigate(AppDestination.BACKUP.route) },
                        onOpenWelcomeTour = { navController.navigate(AppDestination.WELCOME_TOUR.route) },
                    )
                }
    }

    run {
    val appContext = state.appContext

                composable(AppDestination.BACKUP.route) {
                    FullAppBackupScreen(
                        onCreateBackup = { passphrase -> container.fullAppBackupRepository.createEncryptedBackup(passphrase) },
                        onPreviewBackup = { encrypted, passphrase -> container.fullAppBackupRepository.previewEncryptedBackup(encrypted, passphrase) },
                        onRestoreBackup = { encrypted, passphrase ->
                            container.fullAppBackupRepository.restoreEncryptedBackup(encrypted, passphrase).also {
                                ReminderAlarmScheduler.scheduleNext(appContext)
                            }
                        },
                    )
                }
    }
}
