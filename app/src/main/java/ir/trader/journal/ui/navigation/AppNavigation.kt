package ir.trader.journal.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.data.TraderAppContainer
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.defaultPlannerTemplates
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.WorkoutPlan
import ir.trader.journal.domain.model.WorkoutSession
import ir.trader.journal.domain.model.ExerciseSet
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.CalendarEvent
import ir.trader.journal.domain.model.FinanceTransaction
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.trading.TradeRiskRuleEvaluator
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.reminders.ReminderAlarmScheduler
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.delay

internal fun useAdaptiveNavigationRail(screenWidthDp: Int): Boolean = screenWidthDp >= 600

@Composable
fun AppNavigation(container: TraderAppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = AppDestination.fromRoute(backStackEntry?.destination?.route)
    val settings by container.settings.settings.collectAsState(initial = AppSettings())
    val visiblePrimaryDestinations = AppDestination.primary.filter { it.isAvailable(settings.enabledModules) }
    val scope = rememberCoroutineScope()
    val appContext = LocalContext.current.applicationContext
    val missingTemplateMessage = stringResource(R.string.nav_planner_template_missing)
    val zoneId = remember(settings.timezoneId) { ZoneId.of(settings.timezoneId) }
    val today = LocalDate.now(zoneId)
    var selectedDate by remember(settings.timezoneId) { mutableStateOf(today) }
    val tasksFlow = remember(container) { container.plannerRepository.observeTasks() }
    val tasks by tasksFlow.collectAsState(initial = null as List<PlannerTask>?)
    val userPlannerTemplatesFlow = remember(container) { container.plannerTemplateRepository.observeTemplates() }
    val userPlannerTemplates by userPlannerTemplatesFlow.collectAsState(initial = emptyList())
    val plannerTemplates = remember(userPlannerTemplates) { defaultPlannerTemplates() + userPlannerTemplates }
    val selectedStatusesFlow = remember(container, selectedDate) {
        container.plannerRepository.observeStatuses(selectedDate.toEpochDay())
    }
    val selectedStatuses by selectedStatusesFlow.collectAsState(initial = null as List<DailyTaskStatus>?)
    val todayStatusesFlow = remember(container, today) {
        container.plannerRepository.observeStatuses(today.toEpochDay())
    }
    val todayStatuses by todayStatusesFlow.collectAsState(initial = null as List<DailyTaskStatus>?)
    var onboardingStatuses by remember(container, today) { mutableStateOf<List<DailyTaskStatus>?>(null) }
    LaunchedEffect(container, today) {
        onboardingStatuses = runCatching {
            container.plannerRepository.getStatusesBetween(
                today.toEpochDay(),
                today.plusDays(6).toEpochDay(),
            )
        }.getOrNull()
    }
    val sleepFlow = remember(container) { container.sleepRepository.observeRecords() }
    val sleepRecords by sleepFlow.collectAsState(initial = null as List<SleepRecord>?)
    val habitsFlow = remember(container) { container.habitRepository.observeHabits(includeArchived = true) }
    val habits by habitsFlow.collectAsState(initial = null as List<Habit>?)
    val todayLogsFlow = remember(container, today) {
        container.habitRepository.observeLogsForDate(today.toEpochDay())
    }
    val todayLogs by todayLogsFlow.collectAsState(initial = null as List<HabitLog>?)
    val reportHabitLogsFlow = remember(container, today) {
        container.habitRepository.observeLogsBetween(today.minusDays(29).toEpochDay(), today.toEpochDay())
    }
    val reportHabitLogs by reportHabitLogsFlow.collectAsState(initial = null as List<HabitLog>?)
    val remindersFlow = remember(container) { container.reminderRepository.observeReminders() }
    val reminders by remindersFlow.collectAsState(initial = null as List<Reminder>?)
    LaunchedEffect(reminders, settings.timezoneId) {
        if (reminders != null) {
            runCatching { ReminderAlarmScheduler.scheduleNext(appContext) }
        }
    }

    LaunchedEffect(
        tasks,
        selectedStatuses,
        selectedDate,
        today,
        settings.timezoneId,
        settings.wakeTimeLocal,
        settings.sleepTimeLocal,
        settings.trainingDaysMask,
        settings.tradingWindows,
    ) {
        val currentTasks = tasks ?: return@LaunchedEffect
        val startEpochDay = today.toEpochDay()
        val endEpochDay = today.plusDays(31).toEpochDay()
        val futureStatuses = container.plannerRepository.getStatusesBetween(startEpochDay, endEpochDay)
        container.reminderRepository.reconcilePlannerReminders(
            tasks = currentTasks,
            statuses = futureStatuses,
            zoneId = zoneId,
        )
    }
    val wellnessStart = remember(today, zoneId) { today.minusDays(30).atStartOfDay(zoneId).toInstant().toEpochMilli() }
    val wellnessEnd = remember(today, zoneId) { today.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() }
    val workoutPlansFlow = remember(container) { container.workoutRepository.observePlans(includeInactive = true) }
    val workoutPlans by workoutPlansFlow.collectAsState(initial = null as List<WorkoutPlan>?)
    val workoutSessionsFlow = remember(container, wellnessStart, wellnessEnd) {
        container.workoutRepository.observeSessions(wellnessStart, wellnessEnd)
    }
    val workoutSessions by workoutSessionsFlow.collectAsState(initial = null as List<WorkoutSession>?)
    val exerciseSetsFlow = remember(container) { container.workoutRepository.observeAllSets() }
    val exerciseSets by exerciseSetsFlow.collectAsState(initial = null as List<ExerciseSet>?)
    val hydrationFlow = remember(container, wellnessStart, wellnessEnd) {
        container.hydrationRepository.observeEntries(wellnessStart, wellnessEnd)
    }
    val hydrationEntries by hydrationFlow.collectAsState(initial = null as List<HydrationEntry>?)
    val nutritionFlow = remember(container, wellnessStart, wellnessEnd) {
        container.nutritionRepository.observeEntries(wellnessStart, wellnessEnd)
    }
    val nutritionEntries by nutritionFlow.collectAsState(initial = null as List<NutritionEntry>?)
    val focusFlow = remember(container, wellnessStart, wellnessEnd) {
        container.focusRepository.observeSessions(wellnessStart, wellnessEnd)
    }
    val focusSessions by focusFlow.collectAsState(initial = null as List<FocusSession>?)
    val personalStart = remember(today, zoneId) { today.minusDays(365).atStartOfDay(zoneId).toInstant().toEpochMilli() }
    val personalEnd = remember(today, zoneId) { today.plusDays(60).atStartOfDay(zoneId).toInstant().toEpochMilli() }
    val eventsFlow = remember(container, personalStart, personalEnd) {
        container.calendarEventRepository.observeBetween(personalStart, personalEnd)
    }
    val events by eventsFlow.collectAsState(initial = null as List<CalendarEvent>?)
    val financeFlow = remember(container, personalStart, personalEnd) {
        container.financeRepository.observeBetween(personalStart, personalEnd)
    }
    val transactions by financeFlow.collectAsState(initial = null as List<FinanceTransaction>?)
    val tradingAccountProfilesFlow = remember(container) { container.tradingProfilesRepository.observeAccounts(includeArchived = true) }
    val tradingAccountProfiles by tradingAccountProfilesFlow.collectAsState(initial = null as List<TradingAccountProfile>?)
    val tradingInstrumentProfilesFlow = remember(container) { container.tradingProfilesRepository.observeInstruments(includeArchived = true) }
    val tradingInstrumentProfiles by tradingInstrumentProfilesFlow.collectAsState(initial = null as List<TradingInstrumentProfile>?)
    val tradesFlow = remember(container) { container.tradeRepository.observeTrades() }
    val trades by tradesFlow.collectAsState(initial = null as List<TradeRecord>?)
    val savedTradeFiltersFlow = remember(container) { container.savedTradeFiltersRepository.filters }
    val savedTradeFilters by savedTradeFiltersFlow.collectAsState(initial = emptyList<SavedTradeFilter>())
    val riskSettingsFlow = remember(container) { container.tradeRiskRulesRepository.settings }
    val riskSettings by riskSettingsFlow.collectAsState(initial = ir.trader.journal.data.settings.TradeRiskSettings())
    val riskNow by produceState(initialValue = java.time.Instant.now()) {
        while (true) {
            delay(60_000L)
            value = java.time.Instant.now()
        }
    }
    val riskEvaluations = remember(riskSettings, trades, settings.timezoneId, riskNow) {
        runCatching {
            TradeRiskRuleEvaluator.evaluate(riskSettings.rules(), trades.orEmpty(), riskNow, zoneId)
        }.getOrDefault(emptyList())
    }
    val tradeSetupsFlow = remember(container) { container.tradeSetupRepository.observeSetups(includeArchived = true) }
    val tradeSetups by tradeSetupsFlow.collectAsState(initial = emptyList<TradeSetup>())
    val mt5PendingFlow = remember(container) { container.mt5NotificationInboxRepository.observePending() }
    val mt5Pending by mt5PendingFlow.collectAsState(initial = emptyList())
    val mt5RecentFlow = remember(container) { container.mt5NotificationInboxRepository.observeRecent(100) }
    val mt5Recent by mt5RecentFlow.collectAsState(initial = emptyList())
    val mt5CaptureWarningFlow = remember(container) { container.mt5CaptureStatusRepository.warning }
    val mt5CaptureWarning by mt5CaptureWarningFlow.collectAsState(initial = null as Mt5CaptureWarning?)
    val currentMinuteOfDay = LocalTime.now(zoneId).toSecondOfDay() / 60
    val useNavigationRail = useAdaptiveNavigationRail(LocalConfiguration.current.screenWidthDp)
    val showPrimaryNavigation = current != AppDestination.SETTINGS &&
        current != AppDestination.BACKUP &&
        current != AppDestination.ONBOARDING &&
        current != AppDestination.WELCOME_TOUR

    val navigationState = AppNavigationState(
        settings = settings,
        scope = scope,
        appContext = appContext,
        missingTemplateMessage = missingTemplateMessage,
        today = today,
        selectedDate = selectedDate,
        onSelectedDateChange = { selectedDate = it },
        tasks = tasks,
        plannerTemplates = plannerTemplates,
        onboardingStatuses = onboardingStatuses,
        selectedStatuses = selectedStatuses,
        todayStatuses = todayStatuses,
        sleepRecords = sleepRecords,
        habits = habits,
        todayLogs = todayLogs,
        reportHabitLogs = reportHabitLogs,
        reminders = reminders,
        workoutPlans = workoutPlans,
        workoutSessions = workoutSessions,
        exerciseSets = exerciseSets,
        hydrationEntries = hydrationEntries,
        nutritionEntries = nutritionEntries,
        focusSessions = focusSessions,
        events = events,
        transactions = transactions,
        trades = trades,
        savedTradeFilters = savedTradeFilters,
        tradingAccountProfiles = tradingAccountProfiles,
        tradingInstrumentProfiles = tradingInstrumentProfiles,
        riskSettings = riskSettings,
        riskEvaluations = riskEvaluations,
        tradeSetups = tradeSetups,
        mt5Pending = mt5Pending,
        mt5Recent = mt5Recent,
        mt5CaptureWarning = mt5CaptureWarning,
        currentMinuteOfDay = currentMinuteOfDay
    )

    LaunchedEffect(settings.hasCompletedOnboarding, settings.enabledModules, current) {
        when {
            settings.hasCompletedOnboarding && current == AppDestination.ONBOARDING -> {
                navController.navigate(AppDestination.TODAY.route) {
                    popUpTo(AppDestination.ONBOARDING.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
            settings.hasCompletedOnboarding && !current.isAvailable(settings.enabledModules) -> {
                navController.navigate(AppDestination.TODAY.route) {
                    popUpTo(AppDestination.TODAY.route) { inclusive = false }
                    launchSingleTop = true
                }
            }
        }
    }


    Scaffold(
        topBar = {
            if (current != AppDestination.ONBOARDING && current != AppDestination.WELCOME_TOUR) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = TraderSpacing.xl, vertical = TraderSpacing.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.nav_app_header_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (current == AppDestination.SETTINGS || current == AppDestination.BACKUP || current == AppDestination.WELCOME_TOUR) {
                        TextButton(onClick = { navController.popBackStack() }) { Text(stringResource(R.string.nav_back)) }
                    } else {
                        TextButton(onClick = { navController.navigate(AppDestination.SETTINGS.route) }) {
                            Text(stringResource(R.string.nav_settings))
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (showPrimaryNavigation && !useNavigationRail) {
                NavigationBar {
                    visiblePrimaryDestinations.forEach { destination ->
                        NavigationBarItem(
                            selected = current == destination,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(stringResource(destination.labelRes), maxLines = 1) },
                        )
                    }
                }
            }
        },
    ) { contentPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
            if (showPrimaryNavigation && useNavigationRail) {
                NavigationRail {
                    visiblePrimaryDestinations.forEach { destination ->
                        NavigationRailItem(
                            selected = current == destination,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(stringResource(destination.labelRes), maxLines = 1) },
                        )
                    }
                }
            }
            AppNavigationGraph(
                navController = navController,
                container = container,
                state = navigationState,
                modifier = Modifier.weight(1f).fillMaxSize().widthIn(max = 1200.dp),
            )
        }
    }
}
