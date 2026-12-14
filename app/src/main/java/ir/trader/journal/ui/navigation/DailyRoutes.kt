package ir.trader.journal.ui.navigation

import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.navigation.compose.composable
import ir.trader.journal.ui.life.LifeScreen
import ir.trader.journal.ui.planner.TodayScreen
import ir.trader.journal.ui.wellness.WellnessScreen
import ir.trader.journal.reminders.ReminderAlarmScheduler
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import ir.trader.journal.data.TraderAppContainer

internal fun NavGraphBuilder.registerDailyRoutes(
    navController: NavHostController,
    container: TraderAppContainer,
    state: AppNavigationState,
) {
    run {
    val settings = state.settings
    val today = state.today
    val tasks = state.tasks
    val todayStatuses = state.todayStatuses
    val habits = state.habits
    val riskEvaluations = state.riskEvaluations
    val currentMinuteOfDay = state.currentMinuteOfDay

                composable(AppDestination.TODAY.route) {
                    TodayScreen(
                        tasks = tasks.orEmpty(),
                        statuses = todayStatuses.orEmpty(),
                        date = today,
                        localeTag = settings.localeTag,
                        currentMinuteOfDay = currentMinuteOfDay,
                        isLoading = tasks == null || todayStatuses == null,
                        riskEvaluations = riskEvaluations,
                        onOpenPlanner = { navController.navigate(AppDestination.PLANNER.route) },
                        onOpenLife = { navController.navigate(AppDestination.LIFE.route) },
                        onOpenWellness = { navController.navigate(AppDestination.FITNESS.route) },
                        onOpenPersonal = { navController.navigate(AppDestination.PERSONAL.route) },
                        plannerEnabled = "planner" in settings.enabledModules,
                        showLifeEntry = "planner" in settings.enabledModules ||
                            "sleep" in settings.enabledModules || "habits" in settings.enabledModules,
                        lifeEntryLabel = if ("sleep" in settings.enabledModules || "habits" in settings.enabledModules) {
                            stringResource(R.string.nav_life_entry_sleep_habits)
                        } else {
                            stringResource(R.string.nav_life_entry_reminders)
                        },
                        showWellnessEntry = "fitness" in settings.enabledModules || "study" in settings.enabledModules,
                        wellnessEntryLabel = stringResource(when {
                            "fitness" in settings.enabledModules && "study" in settings.enabledModules -> R.string.nav_fitness_entry_both
                            "fitness" in settings.enabledModules -> R.string.nav_fitness_entry_fitness
                            else -> R.string.nav_fitness_entry_study
                        }),
                        showPersonalEntry = "personal" in settings.enabledModules,
                    )
                }
    }

    run {
    val settings = state.settings
    val appContext = state.appContext
    val sleepRecords = state.sleepRecords
    val habits = state.habits
    val todayLogs = state.todayLogs
    val reminders = state.reminders

                composable(AppDestination.LIFE.route) {
                    LifeScreen(
                        sleepRecords = sleepRecords.orEmpty(),
                        habits = habits.orEmpty(),
                        todayLogs = todayLogs.orEmpty(),
                        reminders = reminders.orEmpty(),
                        timezoneId = settings.timezoneId,
                        onSaveSleep = { record -> container.sleepRepository.saveRecord(record) },
                        onImportSleep = { record -> container.sleepRepository.importRecordIfAbsent(record) },
                        onDeleteSleep = { id -> container.sleepRepository.deleteRecord(id) },
                        onSaveHabit = { habit -> container.habitRepository.saveHabit(habit) },
                        onSaveHabitLog = { log -> container.habitRepository.saveLog(log) },
                        onSaveReminder = { reminder ->
                            container.reminderRepository.saveReminder(reminder)
                            if (!reminder.isEnabled) ReminderAlarmScheduler.cancel(appContext, reminder.id)
                            ReminderAlarmScheduler.scheduleNext(appContext)
                        },
                        onDeleteReminder = { id ->
                            container.reminderRepository.deleteReminder(id)
                            ReminderAlarmScheduler.cancel(appContext, id)
                            ReminderAlarmScheduler.scheduleNext(appContext)
                        },
                        isLoading = sleepRecords == null || habits == null || todayLogs == null || reminders == null,
                        enabledModules = settings.enabledModules,
                    )
                }
    }

    run {
    val settings = state.settings
    val workoutPlans = state.workoutPlans
    val workoutSessions = state.workoutSessions
    val exerciseSets = state.exerciseSets
    val hydrationEntries = state.hydrationEntries
    val nutritionEntries = state.nutritionEntries
    val focusSessions = state.focusSessions

                composable(AppDestination.FITNESS.route) {
                    WellnessScreen(
                        workoutPlans = workoutPlans.orEmpty(),
                        workoutSessions = workoutSessions.orEmpty(),
                        exerciseSets = exerciseSets.orEmpty(),
                        hydrationEntries = hydrationEntries.orEmpty(),
                        nutritionEntries = nutritionEntries.orEmpty(),
                        focusSessions = focusSessions.orEmpty(),
                        timezoneId = settings.timezoneId,
                        isLoading = workoutPlans == null || workoutSessions == null || exerciseSets == null ||
                            hydrationEntries == null || nutritionEntries == null || focusSessions == null,
                        onSaveWorkoutPlan = { plan -> container.workoutRepository.savePlan(plan) },
                        onDeleteWorkoutPlan = { id -> container.workoutRepository.deletePlan(id) },
                        onSaveWorkoutSession = { session -> container.workoutRepository.saveSession(session) },
                        onDeleteWorkoutSession = { id -> container.workoutRepository.deleteSession(id) },
                        onSaveExerciseSet = { set -> container.workoutRepository.saveSet(set) },
                        onDeleteExerciseSet = { id -> container.workoutRepository.deleteSet(id) },
                        onSaveHydration = { entry -> container.hydrationRepository.saveEntry(entry) },
                        onDeleteHydration = { id -> container.hydrationRepository.deleteEntry(id) },
                        onSaveNutrition = { entry -> container.nutritionRepository.saveEntry(entry) },
                        onDeleteNutrition = { id -> container.nutritionRepository.deleteEntry(id) },
                        onSaveFocusSession = { session -> container.focusRepository.saveSession(session) },
                        onDeleteFocusSession = { id -> container.focusRepository.deleteSession(id) },
                        enabledModules = settings.enabledModules,
                    )
                }
    }
}
