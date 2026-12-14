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
import ir.trader.journal.data.local.TradeEditHistoryEntity
import ir.trader.journal.data.repository.TradeAttachmentStorage
import ir.trader.journal.data.local.TradeSetupEntity
import ir.trader.journal.data.local.TradingPeriodGoalEntity
import ir.trader.journal.data.local.TradingAccountProfileEntity
import ir.trader.journal.data.local.TradingInstrumentProfileEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.local.WorkoutPlanEntity
import ir.trader.journal.data.local.WorkoutSessionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Complete in-memory logical snapshot of the 22 portable Room tables.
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
    val tradeEditHistory: List<TradeEditHistoryEntity> = emptyList(),
    val tradingAccountProfiles: List<TradingAccountProfileEntity> = emptyList(),
    val tradingInstrumentProfiles: List<TradingInstrumentProfileEntity> = emptyList(),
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
                tradeEditHistory = database.tradeEditHistoryDao().getAll(),
                tradingAccountProfiles = database.tradingAccountProfileDao().observeAll(includeArchived = true).first(),
                tradingInstrumentProfiles = database.tradingInstrumentProfileDao().observeAll(includeArchived = true).first(),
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
            val tradeEditHistory = database.tradeEditHistoryDao()
            val templates = database.plannerTemplateDao()
            val tradeSetups = database.tradeSetupDao()
            val tradingGoals = database.tradingPeriodGoalDao()
            val accountProfiles = database.tradingAccountProfileDao()
            val instrumentProfiles = database.tradingInstrumentProfileDao()

            // Delete children before parents to preserve foreign-key constraints.
            inbox.clearAll()
            templates.clearAll()
            tradeSetups.clearAll()
            tradingGoals.clearAll()
            mt5Identities.clearAll()
            tradeEditHistory.clearAll()
            database.financeTransactionDao().clearAll()
            database.calendarEventDao().clearAll()
            database.focusSessionDao().clearAll()
            database.nutritionDao().clearAll()
            database.hydrationDao().clearAll()
            workout.clearSets()
            workout.clearSessions()
            workout.clearPlans()
            database.tradeRecordDao().clearAll()
            accountProfiles.clearAll()
            instrumentProfiles.clearAll()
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
            snapshot.tradingAccountProfiles.forEach { accountProfiles.upsert(it) }
            snapshot.tradingInstrumentProfiles.forEach { instrumentProfiles.upsert(it) }
            snapshot.tradeRecords.forEach { database.tradeRecordDao().upsert(it) }
            if (snapshot.tradeEditHistory.isNotEmpty()) tradeEditHistory.insertAll(snapshot.tradeEditHistory)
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
        unique("trading account profiles", snapshot.tradingAccountProfiles.map { it.id })
        unique("trading instrument profiles", snapshot.tradingInstrumentProfiles.map { it.id })
        require(snapshot.tradingAccountProfiles.all { profile ->
            profile.id.length <= 64 &&
                profile.name == profile.name.trim() && profile.name.isNotBlank() && profile.name.length <= 64 &&
                profile.currencyCode == profile.currencyCode.uppercase(java.util.Locale.ROOT) &&
                runCatching { java.util.Currency.getInstance(profile.currencyCode) }.isSuccess &&
                (profile.balance == null || profile.balance.isFinite() && profile.balance > 0.0) &&
                (profile.equity == null || profile.equity.isFinite() && profile.equity > 0.0) &&
                (profile.riskBasis == null || profile.riskBasis in setOf("BALANCE", "EQUITY")) &&
                (profile.riskPercent == null || profile.riskPercent.isFinite() && profile.riskPercent in 0.01..100.0) &&
                profile.provenance == "USER_ENTERED" &&
                profile.createdAtEpochMillis > 0L && profile.updatedAtEpochMillis >= profile.createdAtEpochMillis &&
                (profile.confirmedAtEpochMillis == null ||
                    profile.confirmedAtEpochMillis in profile.createdAtEpochMillis..profile.updatedAtEpochMillis) &&
                (profile.archivedAtEpochMillis == null ||
                    profile.archivedAtEpochMillis in profile.createdAtEpochMillis..profile.updatedAtEpochMillis)
        }) { "Invalid trading account profile in backup" }
        require(snapshot.tradingInstrumentProfiles.all { profile ->
            profile.id.length <= 64 &&
                profile.symbol == profile.symbol.trim() && profile.symbol.matches(Regex("[A-Z0-9._-]{1,16}")) &&
                (profile.contractSize == null || profile.contractSize.isFinite() && profile.contractSize > 0.0) &&
                (profile.tickSize == null || profile.tickSize.isFinite() && profile.tickSize > 0.0) &&
                (profile.tickValuePerLot == null || profile.tickValuePerLot.isFinite() && profile.tickValuePerLot > 0.0) &&
                (profile.tickValueCurrencyCode == null ||
                    (profile.tickValueCurrencyCode == profile.tickValueCurrencyCode.uppercase(java.util.Locale.ROOT) &&
                        runCatching { java.util.Currency.getInstance(profile.tickValueCurrencyCode) }.isSuccess)) &&
                (profile.minimumVolume == null || profile.minimumVolume.isFinite() && profile.minimumVolume > 0.0) &&
                (profile.maximumVolume == null || profile.maximumVolume.isFinite() && profile.maximumVolume > 0.0) &&
                (profile.volumeStep == null || profile.volumeStep.isFinite() && profile.volumeStep > 0.0) &&
                (profile.minimumVolume == null || profile.maximumVolume == null || profile.minimumVolume <= profile.maximumVolume) &&
                profile.provenance == "USER_ENTERED" &&
                profile.createdAtEpochMillis > 0L && profile.updatedAtEpochMillis >= profile.createdAtEpochMillis &&
                (profile.confirmedAtEpochMillis == null ||
                    profile.confirmedAtEpochMillis in profile.createdAtEpochMillis..profile.updatedAtEpochMillis) &&
                (profile.archivedAtEpochMillis == null ||
                    profile.archivedAtEpochMillis in profile.createdAtEpochMillis..profile.updatedAtEpochMillis)
        }) { "Invalid trading instrument profile in backup" }

        unique("trade edit history", snapshot.tradeEditHistory.map { it.id })
        val tradesWithHistory = snapshot.tradeRecords.map { it.id }.toSet()
        require(snapshot.tradeEditHistory.all { it.tradeId in tradesWithHistory }) {
            "Trade edit history references a missing trade"
        }
        require(snapshot.tradeEditHistory.groupBy { it.tradeId }.values.all { rows ->
            val ordered = rows.sortedBy { it.revision }
            ordered.map { it.revision } == (1..ordered.size).toList() &&
                ordered.zipWithNext().all { (before, after) -> after.editedAtEpochMillis >= before.editedAtEpochMillis }
        }) { "Trade edit history must have contiguous revisions and non-decreasing timestamps" }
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
        val accountProfileIds = snapshot.tradingAccountProfiles.map { it.id }.toSet()
        val instrumentProfileIds = snapshot.tradingInstrumentProfiles.map { it.id }.toSet()
        require(snapshot.tradeRecords.all { it.accountProfileId == null || it.accountProfileId in accountProfileIds }) {
            "Trade references a missing trading account profile"
        }
        require(snapshot.tradeRecords.all { it.instrumentProfileId == null || it.instrumentProfileId in instrumentProfileIds }) {
            "Trade references a missing trading instrument profile"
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
