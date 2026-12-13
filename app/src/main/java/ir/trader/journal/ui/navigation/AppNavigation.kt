package ir.trader.journal.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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
import ir.trader.journal.domain.scheduling.PlannerPlanGenerator
import ir.trader.journal.domain.model.PlannerRoutineConstraints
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
import ir.trader.journal.domain.trading.TradeRiskRuleEvaluator
import ir.trader.journal.ui.trading.TradeRiskBanner
import ir.trader.journal.ui.trading.TradeRiskSettingsEditor
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.ui.onboarding.OnboardingScreen
import ir.trader.journal.ui.onboarding.SettingsScreen
import ir.trader.journal.ui.onboarding.WelcomeTourScreen
import ir.trader.journal.ui.life.LifeScreen
import ir.trader.journal.ui.planner.ChecklistScreen
import ir.trader.journal.ui.planner.PlannerScreen
import ir.trader.journal.ui.planner.TodayScreen
import ir.trader.journal.ui.wellness.WellnessScreen
import ir.trader.journal.ui.personal.PersonalScreen
import ir.trader.journal.ui.trading.TradingScreen
import ir.trader.journal.ui.reports.LifeAndFinanceReportsScreen
import ir.trader.journal.ui.settings.FullAppBackupScreen
import ir.trader.journal.reminders.ReminderAlarmScheduler
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay

@Composable
fun AppNavigation(container: TraderAppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = AppDestination.fromRoute(backStackEntry?.destination?.route)
    val settings by container.settings.settings.collectAsState(initial = AppSettings())
    val visiblePrimaryDestinations = AppDestination.primary.filter { it.isAvailable(settings.enabledModules) }
    val scope = rememberCoroutineScope()
    val appContext = LocalContext.current.applicationContext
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
    val tradingAccountsFlow = remember(container) { container.tradingMetadataRepository.observeAccounts(includeArchived = false) }
    val tradingAccounts by tradingAccountsFlow.collectAsState(initial = emptyList())
    val tradingInstrumentsFlow = remember(container) { container.tradingMetadataRepository.observeAllInstruments() }
    val tradingInstruments by tradingInstrumentsFlow.collectAsState(initial = emptyList())
    val mt5PendingFlow = remember(container) { container.mt5NotificationInboxRepository.observePending() }
    val mt5Pending by mt5PendingFlow.collectAsState(initial = emptyList())
    val mt5RecentFlow = remember(container) { container.mt5NotificationInboxRepository.observeRecent(100) }
    val mt5Recent by mt5RecentFlow.collectAsState(initial = emptyList())
    val mt5CaptureWarningFlow = remember(container) { container.mt5CaptureStatusRepository.warning }
    val mt5CaptureWarning by mt5CaptureWarningFlow.collectAsState(initial = null as Mt5CaptureWarning?)
    val currentMinuteOfDay = LocalTime.now(zoneId).toSecondOfDay() / 60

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
                        text = "دستیار زندگی و ترید",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (current == AppDestination.SETTINGS || current == AppDestination.BACKUP || current == AppDestination.WELCOME_TOUR) {
                        TextButton(onClick = { navController.popBackStack() }) { Text("بازگشت") }
                    } else {
                        TextButton(onClick = { navController.navigate(AppDestination.SETTINGS.route) }) {
                            Text("تنظیمات")
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (current != AppDestination.SETTINGS && current != AppDestination.BACKUP && current != AppDestination.ONBOARDING && current != AppDestination.WELCOME_TOUR) {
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
                            icon = { Text(destination.glyph, style = MaterialTheme.typography.titleMedium) },
                            label = { Text(destination.label, maxLines = 1) },
                        )
                    }
                }
            }
        },
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.ONBOARDING.route,
            modifier = Modifier.padding(contentPadding).fillMaxSize(),
        ) {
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
            composable(AppDestination.WELCOME_TOUR.route) {
                WelcomeTourScreen(
                    onStart = { navController.popBackStack() },
                    onSkip = { navController.popBackStack() },
                )
            }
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
                        "خواب و عادت‌ها"
                    } else {
                        "یادآورها"
                    },
                    showWellnessEntry = "fitness" in settings.enabledModules || "study" in settings.enabledModules,
                    wellnessEntryLabel = when {
                        "fitness" in settings.enabledModules && "study" in settings.enabledModules -> "ورزش، آب، تغذیه و تمرکز"
                        "fitness" in settings.enabledModules -> "ورزش، آب و تغذیه"
                        else -> "مطالعه و تمرکز"
                    },
                    showPersonalEntry = "personal" in settings.enabledModules,
                )
            }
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
            composable(AppDestination.PERSONAL.route) {
                PersonalScreen(
                    events = events.orEmpty(),
                    transactions = transactions.orEmpty(),
                    timezoneId = settings.timezoneId,
                    localeTag = settings.localeTag,
                    isLoading = events == null || transactions == null,
                    onSaveEvent = { event -> container.calendarEventRepository.save(event) },
                    onDeleteEvent = { id -> container.calendarEventRepository.delete(id) },
                    onSaveTransaction = { transaction -> container.financeRepository.save(transaction) },
                    onDeleteTransaction = { id -> container.financeRepository.delete(id) },
                )
            }
            composable(AppDestination.TRADING.route) {
                TradingScreen(
                    trades = trades.orEmpty(),
                    riskEvaluations = riskEvaluations,
                    setups = tradeSetups,
                    accounts = tradingAccounts,
                    instruments = tradingInstruments,
                    localeTag = settings.localeTag,
                    timezoneId = settings.timezoneId,
                    savedFilters = savedTradeFilters,
                    onSaveFilter = { filter -> container.savedTradeFiltersRepository.save(filter) },
                    onDeleteFilter = { filterId -> container.savedTradeFiltersRepository.delete(filterId) },
                    onSaveSetup = { setup -> scope.launch { container.tradeSetupRepository.saveSetup(setup) } },
                    onArchiveSetup = { setupId -> scope.launch { container.tradeSetupRepository.archiveSetup(setupId) } },
                    onSaveAccount = { account -> scope.launch { container.tradingMetadataRepository.saveAccount(account) } },
                    onSaveInstrument = { instrument -> scope.launch { container.tradingMetadataRepository.saveInstrument(instrument) } },
                    pendingNotifications = mt5Pending,
                    recentReviewedNotifications = mt5Recent.filter { it.reviewed },
                    mt5CaptureWarning = mt5CaptureWarning,
                    primarySymbol = settings.primarySymbol,
                    isLoading = trades == null,
                    onSaveTrade = { trade -> scope.launch { container.tradeRepository.saveTrade(trade) } },
                    onSaveReview = { trade -> container.tradeRepository.saveTrade(trade) },
                    observeTradeAttachments = container.tradeAttachmentRepository::observeForTrade,
                    resolveTradeAttachmentFile = container.tradeAttachmentRepository::fileFor,
                    onAddTradeAttachments = { tradeId, uris ->
                        container.tradeAttachmentRepository.addFromUris(tradeId, uris)
                    },
                    onDeleteTradeAttachment = { attachmentId ->
                        container.tradeAttachmentRepository.delete(attachmentId)
                    },
                    onDeleteTrade = { id -> scope.launch { container.tradeRepository.deleteTrade(id) } },
                    onReviewNotification = { id -> scope.launch {
                        if (container.mt5NotificationInboxRepository.markReviewed(id)) {
                            container.mt5CaptureStatusRepository.clearWarning()
                        }
                    } },
                    onDiscardNotification = { id -> scope.launch {
                        if (container.mt5NotificationInboxRepository.discard(id)) {
                            container.mt5CaptureStatusRepository.clearWarning()
                        }
                    } },
                    onEditNotification = { id, event -> scope.launch { container.mt5NotificationInboxRepository.editPending(id, event) } },
                    onImportAsOpenTrade = { id -> scope.launch {
                        if (container.mt5NotificationImportRepository.importAsNewOpenTrade(id) != null) {
                            container.mt5CaptureStatusRepository.clearWarning()
                        }
                    } },
                    onImportAsCloseTrade = { id, tradeId -> scope.launch {
                        if (container.mt5NotificationImportRepository.applyAsCloseToExistingTrade(id, tradeId)) {
                            container.mt5CaptureStatusRepository.clearWarning()
                        }
                    } },
                    onUndoAutoApply = { id -> scope.launch {
                        container.mt5NotificationImportRepository.undoAutoApply(id)
                    } },
                    onClearReviewedHistory = { scope.launch { container.mt5NotificationInboxRepository.clearReviewedHistory() } },
                    onDismissMt5CaptureWarning = { scope.launch { container.mt5CaptureStatusRepository.clearWarning() } },
                    showSessionClock = true,
                    brokerUtcOffsetHours = settings.brokerUtcOffsetHours,
                )
            }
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
                )
            }
            composable(AppDestination.PLANNER.route) {
                PlannerScreen(
                    tasks = tasks.orEmpty(),
                    statuses = selectedStatuses.orEmpty(),
                    selectedDate = selectedDate,
                    localeTag = settings.localeTag,
                    onDateChange = { selectedDate = it },
                    onSaveTask = { task -> container.plannerRepository.saveTask(task) },
                    onDeleteTask = { id -> container.plannerRepository.deleteTask(id) },
                    templates = plannerTemplates,
                    onPreviewGeneration = { templateId, startDate, dayCount ->
                        val template = plannerTemplates.firstOrNull { it.id == templateId }
                            ?: error("قالب برنامه پیدا نشد")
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
            composable(AppDestination.CHECKLIST.route) {
                ChecklistScreen(
                    tasks = tasks.orEmpty(),
                    statuses = selectedStatuses.orEmpty(),
                    selectedDate = selectedDate,
                    localeTag = settings.localeTag,
                    onDateChange = { selectedDate = it },
                    onStatusChange = { status -> container.plannerRepository.saveStatus(status) },
                    isLoading = tasks == null || selectedStatuses == null,
                )
            }
            (AppDestination.entries - AppDestination.ONBOARDING - AppDestination.WELCOME_TOUR - AppDestination.SETTINGS - AppDestination.TODAY - AppDestination.PLANNER - AppDestination.CHECKLIST - AppDestination.LIFE - AppDestination.FITNESS - AppDestination.PERSONAL - AppDestination.TRADING - AppDestination.REPORTS - AppDestination.BACKUP).forEach { destination ->
                composable(destination.route) {
                    DestinationPlaceholder(
                        destination = destination,
                        onOpenSettings = { navController.navigate(AppDestination.SETTINGS.route) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DestinationPlaceholder(
    destination: AppDestination,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = TraderSpacing.xxl, vertical = TraderSpacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = destination.label,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(TraderSpacing.lg))
        Text(
            text = when (destination) {
                AppDestination.ONBOARDING -> "راه‌اندازی اولیه"
                AppDestination.WELCOME_TOUR -> "راهنمای شروع"
                AppDestination.TODAY -> "پایه بومی آماده است؛ داشبورد در NATIVE-05 ساخته می‌شود."
                AppDestination.PLANNER -> "برنامه‌ریز بومی در NATIVE-05 پیاده‌سازی می‌شود."
                AppDestination.CHECKLIST -> "چک‌لیست و ذخیره‌سازی در NATIVE-05 پیاده‌سازی می‌شوند."
                AppDestination.LIFE -> "ثبت خواب و پیگیری عادت‌ها"
                AppDestination.FITNESS -> "ورزش، آب، تغذیه و تمرکز"
                AppDestination.PERSONAL -> "رویدادها، قرارها و مدیریت درآمد و هزینه"
                AppDestination.TRADING -> "برنامه‌ریز و ژورنال ترید در NATIVE-09 پیاده‌سازی می‌شوند."
                AppDestination.REPORTS -> "گزارش‌ها و تحلیل‌ها در NATIVE-12 پیاده‌سازی می‌شوند."
                AppDestination.SETTINGS -> "تنظیمات برنامه"
                AppDestination.BACKUP -> "پشتیبان‌گیری و بازیابی اطلاعات"
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (destination != AppDestination.SETTINGS && destination != AppDestination.ONBOARDING) {
            Spacer(modifier = Modifier.height(TraderSpacing.md))
            TextButton(onClick = onOpenSettings) { Text("رفتن به تنظیمات") }
        }
    }
}
