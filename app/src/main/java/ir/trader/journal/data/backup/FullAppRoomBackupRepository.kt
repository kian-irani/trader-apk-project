package ir.trader.journal.data.backup

import androidx.room.withTransaction
import ir.trader.journal.data.local.CalendarEventEntity
import ir.trader.journal.data.local.DailyTaskStatusEntity
import ir.trader.journal.data.local.ExerciseSetEntity
import ir.trader.journal.data.local.FinanceTransactionEntity
import ir.trader.journal.data.local.FocusSessionEntity
import ir.trader.journal.data.local.HabitEntity
import ir.trader.journal.data.local.HabitLogEntity
import ir.trader.journal.data.local.HydrationEntryEntity
import ir.trader.journal.data.local.Mt5NotificationInboxEntity
import ir.trader.journal.data.local.Mt5TradeIdentityEntity
import ir.trader.journal.data.local.NutritionEntryEntity
import ir.trader.journal.data.local.PlannerTaskEntity
import ir.trader.journal.data.local.PlannerTemplateEntity
import ir.trader.journal.data.local.SleepRecordEntity
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.repository.TradeAttachmentStorage
import ir.trader.journal.data.local.TradeSetupEntity
import ir.trader.journal.data.local.TradingPeriodGoalEntity
import ir.trader.journal.data.local.TradingAccountEntity
import ir.trader.journal.data.local.TradingInstrumentEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.local.WorkoutPlanEntity
import ir.trader.journal.data.local.WorkoutSessionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Complete in-memory logical snapshot of the 21 portable Room tables.
 * Trade photo metadata and files are device-local and deliberately excluded from this snapshot.
 */
data class FullAppRoomSnapshot(
    val exportedAtEpochMillis: Long,
    val plannerTasks: List<PlannerTaskEntity>,
    val dailyTaskStatuses: List<DailyTaskStatusEntity>,
    val sleepRecords: List<SleepRecordEntity>,
    val habits: List<HabitEntity>,
    val habitLogs: List<HabitLogEntity>,
    val tradeRecords: List<TradeRecordEntity>,
    val workoutPlans: List<WorkoutPlanEntity>,
    val workoutSessions: List<WorkoutSessionEntity>,
    val exerciseSets: List<ExerciseSetEntity>,
    val hydrationEntries: List<HydrationEntryEntity>,
    val nutritionEntries: List<NutritionEntryEntity>,
    val focusSessions: List<FocusSessionEntity>,
    val calendarEvents: List<CalendarEventEntity>,
    val financeTransactions: List<FinanceTransactionEntity>,
    val mt5InboxEvents: List<Mt5NotificationInboxEntity>,
    val plannerTemplates: List<PlannerTemplateEntity> = emptyList(),
    val tradeSetups: List<TradeSetupEntity> = emptyList(),
    val tradingPeriodGoals: List<TradingPeriodGoalEntity> = emptyList(),
    val mt5TradeIdentities: List<Mt5TradeIdentityEntity> = emptyList(),
    val tradingAccounts: List<TradingAccountEntity> = emptyList(),
    val tradingInstruments: List<TradingInstrumentEntity> = emptyList(),
)

class FullAppRoomBackupRepository(
    private val database: TraderDatabase,
    private val tradeAttachmentStorage: TradeAttachmentStorage? = null,
) {
    suspend fun exportSnapshot(exportedAtEpochMillis: Long = System.currentTimeMillis()): FullAppRoomSnapshot =
        database.withTransaction {
            val planner = database.plannerTaskDao()
            val habits = database.habitDao()
            val workout = database.workoutDao()
            FullAppRoomSnapshot(
                exportedAtEpochMillis = exportedAtEpochMillis,
                plannerTasks = planner.observeAll().first(),
                dailyTaskStatuses = planner.observeAllStatuses().first(),
                sleepRecords = database.sleepRecordDao().observeAll().first(),
                habits = habits.observeHabits(includeArchived = true).first(),
                habitLogs = habits.observeAllLogs().first(),
                tradeRecords = database.tradeRecordDao().observeAll().first(),
                workoutPlans = workout.observePlans(includeInactive = true).first(),
                workoutSessions = workout.observeSessions(Long.MIN_VALUE, Long.MAX_VALUE).first(),
                exerciseSets = workout.observeAllSets().first(),
                hydrationEntries = database.hydrationDao().observeEntries(Long.MIN_VALUE, Long.MAX_VALUE).first(),
                nutritionEntries = database.nutritionDao().observeEntries(Long.MIN_VALUE, Long.MAX_VALUE).first(),
                focusSessions = database.focusSessionDao().observeSessions(Long.MIN_VALUE, Long.MAX_VALUE).first(),
                calendarEvents = database.calendarEventDao().observeAll().first(),
                financeTransactions = database.financeTransactionDao().observeAll().first(),
                mt5InboxEvents = database.mt5NotificationInboxDao().observeRecent(500).first(),
                plannerTemplates = database.plannerTemplateDao().observeAll().first(),
                tradeSetups = database.tradeSetupDao().observeAll().first(),
                tradingPeriodGoals = database.tradingPeriodGoalDao().observeAll().first(),
                mt5TradeIdentities = database.mt5TradeIdentityDao().getAll(),
                tradingAccounts = database.tradingMetadataDao().observeAccounts(includeArchived = true).first(),
                tradingInstruments = database.tradingMetadataDao().observeAllInstruments().first(),
            ).also(::validateSnapshot)
        }

    /**
     * Validates all primary keys and foreign-key relationships before opening the write
     * transaction. The transaction replaces every Room table as one unit.
     */
    suspend fun restoreSnapshot(snapshot: FullAppRoomSnapshot) {
        validateSnapshot(snapshot)
        database.withTransaction {
            val planner = database.plannerTaskDao()
            val habits = database.habitDao()
            val workout = database.workoutDao()
            val inbox = database.mt5NotificationInboxDao()
            val mt5Identities = database.mt5TradeIdentityDao()
            val templates = database.plannerTemplateDao()
            val tradeSetups = database.tradeSetupDao()
            val tradingGoals = database.tradingPeriodGoalDao()
            val tradingMetadata = database.tradingMetadataDao()

            // Delete children before parents to preserve foreign-key constraints.
            inbox.clearAll()
            templates.clearAll()
            tradeSetups.clearAll()
            tradingGoals.clearAll()
            tradingMetadata.clearInstruments()
            tradingMetadata.clearAccounts()
            mt5Identities.clearAll()
            database.financeTransactionDao().clearAll()
            database.calendarEventDao().clearAll()
            database.focusSessionDao().clearAll()
            database.nutritionDao().clearAll()
            database.hydrationDao().clearAll()
            workout.clearSets()
            workout.clearSessions()
            workout.clearPlans()
            database.tradeRecordDao().clearAll()
            habits.clearAllLogs()
            habits.clearAllHabits()
            database.sleepRecordDao().clearAll()
            planner.clearAllStatuses()
            planner.clearAllTasks()

            // Insert parents before dependent rows.
            snapshot.plannerTasks.forEach { planner.upsertTask(it) }
            snapshot.dailyTaskStatuses.forEach { planner.upsertStatus(it) }
            snapshot.sleepRecords.forEach { database.sleepRecordDao().upsert(it) }
            snapshot.habits.forEach { habits.upsertHabit(it) }
            snapshot.habitLogs.forEach { habits.upsertLog(it) }
            snapshot.tradingAccounts.forEach { tradingMetadata.upsertAccount(it) }
            snapshot.tradeRecords.forEach { database.tradeRecordDao().upsert(it) }
            snapshot.tradingInstruments.forEach { tradingMetadata.upsertInstrument(it) }
            mt5Identities.insertAll(snapshot.mt5TradeIdentities)
            snapshot.workoutPlans.forEach { workout.upsertPlan(it) }
            snapshot.workoutSessions.forEach { workout.upsertSession(it) }
            snapshot.exerciseSets.forEach { workout.upsertSet(it) }
            snapshot.hydrationEntries.forEach { database.hydrationDao().upsert(it) }
            snapshot.nutritionEntries.forEach { database.nutritionDao().upsert(it) }
            snapshot.focusSessions.forEach { database.focusSessionDao().upsert(it) }
            snapshot.calendarEvents.forEach { database.calendarEventDao().upsert(it) }
            snapshot.financeTransactions.forEach { database.financeTransactionDao().upsert(it) }
            snapshot.mt5InboxEvents.forEach { event ->
                check(inbox.insertIfNew(event) != -1L) { "Duplicate MT5 inbox event in backup" }
            }
            snapshot.plannerTemplates.forEach { templates.upsert(it) }
            snapshot.tradeSetups.forEach { tradeSetups.upsert(it) }
            snapshot.tradingPeriodGoals.forEach { tradingGoals.upsert(it) }
        }
    }

    suspend fun removeAttachmentsWithoutTrades() {
        val attachments = database.tradeAttachmentDao()
        attachments.deleteForMissingTrades()
        val retainedFileNames = attachments.getAllFileNames().toSet()
        withContext(Dispatchers.IO) {
            runCatching { tradeAttachmentStorage?.pruneOrphanFiles(retainedFileNames) }
        }
    }

    fun validateSnapshot(snapshot: FullAppRoomSnapshot) {
        require(snapshot.exportedAtEpochMillis > 0L) { "Backup timestamp is invalid" }
        fun unique(label: String, ids: List<String>) {
            require(ids.none(String::isBlank) && ids.size == ids.distinct().size) {
                "Duplicate or blank IDs in $label"
            }
        }
        unique("planner tasks", snapshot.plannerTasks.map { it.id })
        unique("planner templates", snapshot.plannerTemplates.map { it.id })
        unique("sleep records", snapshot.sleepRecords.map { it.id })
        unique("habits", snapshot.habits.map { it.id })
        unique("trade records", snapshot.tradeRecords.map { it.id })
        unique("trade setups", snapshot.tradeSetups.map { it.id })
        unique("trading period goals", snapshot.tradingPeriodGoals.map { it.id })
        require(snapshot.tradingPeriodGoals.all { goal ->
            goal.periodType in setOf("WEEKLY", "MONTHLY") &&
                goal.metricType in setOf("REALIZED_R", "PROFIT_LOSS", "TRADE_COUNT", "DISCIPLINE") &&
                goal.targetValue.isFinite() && goal.targetValue > 0.0 &&
                goal.createdAtEpochMillis > 0L && goal.updatedAtEpochMillis >= goal.createdAtEpochMillis &&
                when (goal.metricType) {
                    "PROFIT_LOSS" -> goal.currencyCode != null &&
                        goal.currencyCode == goal.currencyCode.uppercase(java.util.Locale.ROOT) &&
                        runCatching { java.util.Currency.getInstance(goal.currencyCode) }.isSuccess
                    else -> goal.currencyCode == null
                } &&
                (goal.metricType != "TRADE_COUNT" || goal.targetValue % 1.0 == 0.0) &&
                (goal.metricType != "DISCIPLINE" || goal.targetValue in 1.0..100.0)
        }) { "Invalid trading period goal in backup" }
        unique("workout plans", snapshot.workoutPlans.map { it.id })
        unique("workout sessions", snapshot.workoutSessions.map { it.id })
        unique("exercise sets", snapshot.exerciseSets.map { it.id })
        unique("hydration entries", snapshot.hydrationEntries.map { it.id })
        unique("nutrition entries", snapshot.nutritionEntries.map { it.id })
        unique("focus sessions", snapshot.focusSessions.map { it.id })
        unique("calendar events", snapshot.calendarEvents.map { it.id })
        unique("finance transactions", snapshot.financeTransactions.map { it.id })
        unique("MT5 inbox events", snapshot.mt5InboxEvents.map { it.id })
        unique("MT5 trade identities", snapshot.mt5TradeIdentities.map { it.id })
        unique("trading accounts", snapshot.tradingAccounts.map { it.id })
        unique("trading instruments", snapshot.tradingInstruments.map { it.id })
        require(snapshot.tradingAccounts.map { it.alias.lowercase(java.util.Locale.ROOT) }.distinct().size == snapshot.tradingAccounts.size) {
            "Duplicate trading account labels"
        }
        require(snapshot.tradingInstruments.map { it.accountId to it.symbol }.distinct().size == snapshot.tradingInstruments.size) {
            "Duplicate account-scoped instrument metadata"
        }

        require(snapshot.dailyTaskStatuses.map { it.taskId to it.dateEpochDay }.distinct().size == snapshot.dailyTaskStatuses.size) {
            "Duplicate daily task status keys"
        }
        require(snapshot.habitLogs.map { it.habitId to it.dateEpochDay }.distinct().size == snapshot.habitLogs.size) {
            "Duplicate habit log keys"
        }
        require(snapshot.mt5InboxEvents.map { it.deduplicationKey }.distinct().size == snapshot.mt5InboxEvents.size) {
            "Duplicate MT5 notification deduplication keys"
        }

        require(snapshot.mt5TradeIdentities.all { identity ->
            identity.tradeId.isNotBlank() &&
                identity.accountTicket.matches(Regex("[0-9]{1,32}")) &&
                (identity.server == null ||
                    (identity.server == identity.server.trim() && identity.server.isNotBlank() && identity.server.length <= 128)) &&
                identity.ticketKind in setOf("POSITION_TICKET", "ORDER_TICKET", "DEAL_TICKET") &&
                identity.ticketValue.matches(Regex("[0-9]{1,32}")) &&
                identity.createdAtEpochMillis > 0L
        }) { "Invalid MT5 trade identity in backup" }
        val tradingAccountIds = snapshot.tradingAccounts.map { it.id }.toSet()
        require(snapshot.tradingInstruments.all { it.accountId in tradingAccountIds }) {
            "Trading instrument metadata references a missing account"
        }
        require(snapshot.tradeRecords.all { it.accountId == null || it.accountId in tradingAccountIds }) {
            "Trade record references a missing account profile"
        }
        val tradeIds = snapshot.tradeRecords.map { it.id }.toSet()
        require(snapshot.mt5TradeIdentities.all { it.tradeId in tradeIds }) {
            "MT5 trade identity references a missing trade"
        }

        val taskIds = snapshot.plannerTasks.map { it.id }.toSet()
        val habitIds = snapshot.habits.map { it.id }.toSet()
        val planIds = snapshot.workoutPlans.map { it.id }.toSet()
        val sessionIds = snapshot.workoutSessions.map { it.id }.toSet()
        require(snapshot.dailyTaskStatuses.all { it.taskId in taskIds }) { "Daily status references a missing task" }
        require(snapshot.habitLogs.all { it.habitId in habitIds }) { "Habit log references a missing habit" }
        require(snapshot.workoutSessions.all { it.planId == null || it.planId in planIds }) {
            "Workout session references a missing plan"
        }
        require(snapshot.exerciseSets.all { it.sessionId in sessionIds }) {
            "Exercise set references a missing session"
        }
    }
}
