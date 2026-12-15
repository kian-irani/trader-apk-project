package ir.trader.journal.ui.navigation

import androidx.navigation.compose.composable
import ir.trader.journal.domain.scheduling.PlannerPlanGenerator
import ir.trader.journal.domain.model.PlannerRoutineConstraints
import ir.trader.journal.ui.planner.ChecklistScreen
import ir.trader.journal.ui.planner.PlannerScreen
import ir.trader.journal.ui.reports.LifeAndFinanceReportsScreen
import kotlinx.coroutines.flow.first
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import ir.trader.journal.data.TraderAppContainer

internal fun NavGraphBuilder.registerReportsPlannerRoutes(
    navController: NavHostController,
    container: TraderAppContainer,
    state: AppNavigationState,
) {
    run {
    val settings = state.settings
    val sleepRecords = state.sleepRecords
    val habits = state.habits
    val reportHabitLogs = state.reportHabitLogs
    val workoutSessions = state.workoutSessions
    val hydrationEntries = state.hydrationEntries
    val nutritionEntries = state.nutritionEntries
    val focusSessions = state.focusSessions
    val transactions = state.transactions
    val trades = state.trades
    val tradingAccountProfiles = state.tradingAccountProfiles.orEmpty()

                composable(AppDestination.REPORTS.route) {
                    LifeAndFinanceReportsScreen(
                        trades = if ("trading" in settings.enabledModules) trades.orEmpty() else emptyList(),
                        sleepRecords = if ("sleep" in settings.enabledModules) sleepRecords.orEmpty() else emptyList(),
                        habits = if ("habits" in settings.enabledModules) habits.orEmpty() else emptyList(),
                        habitLogs = if ("habits" in settings.enabledModules) reportHabitLogs.orEmpty() else emptyList(),
                        workoutSessions = if ("fitness" in settings.enabledModules) workoutSessions.orEmpty() else emptyList(),
                        hydrationEntries = if ("fitness" in settings.enabledModules) hydrationEntries.orEmpty() else emptyList(),
                        nutritionEntries = if ("fitness" in settings.enabledModules) nutritionEntries.orEmpty() else emptyList(),
                        focusSessions = if ("study" in settings.enabledModules) focusSessions.orEmpty() else emptyList(),
                        financeTransactions = if ("personal" in settings.enabledModules) transactions.orEmpty() else emptyList(),
                        timezoneId = settings.timezoneId,
                        isLoading = ("trading" in settings.enabledModules && trades == null) ||
                            ("sleep" in settings.enabledModules && sleepRecords == null) ||
                            ("habits" in settings.enabledModules && (habits == null || reportHabitLogs == null)) ||
                            ("fitness" in settings.enabledModules &&
                                (workoutSessions == null || hydrationEntries == null || nutritionEntries == null)) ||
                            ("study" in settings.enabledModules && focusSessions == null) ||
                            ("personal" in settings.enabledModules && transactions == null),
                        enabledModules = settings.enabledModules,
                        localeTag = settings.localeTag,
                        accountProfiles = tradingAccountProfiles,
                    )
                }
    }

    run {
    val settings = state.settings
    val missingTemplateMessage = state.missingTemplateMessage
    val today = state.today
    val selectedDate = state.selectedDate
    val tasks = state.tasks
    val plannerTemplates = state.plannerTemplates
    val selectedStatuses = state.selectedStatuses
    val reminders = state.reminders

                composable(AppDestination.PLANNER.route) {
                    PlannerScreen(
                        tasks = tasks.orEmpty(),
                        statuses = selectedStatuses.orEmpty(),
                        selectedDate = selectedDate,
                        localeTag = settings.localeTag,
                        onDateChange = { state.onSelectedDateChange(it) },
                        onSaveTask = { task -> container.plannerRepository.saveTask(task) },
                        onDeleteTask = { id -> container.plannerRepository.deleteTask(id) },
                        templates = plannerTemplates,
                        onPreviewGeneration = { templateId, startDate, dayCount ->
                            val template = plannerTemplates.firstOrNull { it.id == templateId }
                                ?: error(missingTemplateMessage)
                            val existingTasks = container.plannerRepository.observeTasks().first()
                            val endDate = startDate.plusDays((dayCount - 1).toLong())
                            val rangeStatuses = container.plannerRepository.getStatusesBetween(
                                startDate.toEpochDay(),
                                endDate.toEpochDay(),
                            )
                            PlannerPlanGenerator.preview(
                                template = template,
                                existingTasks = existingTasks,
                                statuses = rangeStatuses,
                                startDate = startDate,
                                dayCount = dayCount,
                                today = today,
                                generatedAtEpochMillis = System.currentTimeMillis(),
                                routineConstraints = PlannerRoutineConstraints(
                                    timezoneId = settings.timezoneId,
                                    wakeTimeLocal = settings.wakeTimeLocal,
                                    sleepTimeLocal = settings.sleepTimeLocal,
                                    trainingDaysMask = settings.trainingDaysMask,
                                    tradingWindows = settings.tradingWindows,
                                ),
                                existingReminders = reminders,
                            )
                        },
                        onApplyGeneration = { preview ->
                            container.plannerRepository.applyGeneratedChanges(
                                preview.taskIdsToDelete,
                                preview.tasksToUpsert,
                            )
                        },
                        onSaveTemplate = { template -> container.plannerTemplateRepository.saveTemplate(template) },
                        onDeleteTemplate = { templateId -> container.plannerTemplateRepository.deleteTemplate(templateId) },
                        isLoading = tasks == null || selectedStatuses == null,
                    )
                }
    }

    run {
    val settings = state.settings
    val selectedDate = state.selectedDate
    val tasks = state.tasks
    val selectedStatuses = state.selectedStatuses

                composable(AppDestination.CHECKLIST.route) {
                    ChecklistScreen(
                        tasks = tasks.orEmpty(),
                        statuses = selectedStatuses.orEmpty(),
                        selectedDate = selectedDate,
                        localeTag = settings.localeTag,
                        onDateChange = { state.onSelectedDateChange(it) },
                        onStatusChange = { status -> container.plannerRepository.saveStatus(status) },
                        isLoading = tasks == null || selectedStatuses == null,
                    )
                }
    
    }
}
