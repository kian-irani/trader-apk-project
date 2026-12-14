package ir.trader.journal.domain.repository

import ir.trader.journal.domain.model.*
import ir.trader.journal.domain.trading.ManualMarkResult
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeEditResult
import kotlinx.coroutines.flow.Flow

interface PlannerRepository {
    fun observeTasks(): Flow<List<PlannerTask>>
    fun observeStatuses(dateEpochDay: Long): Flow<List<DailyTaskStatus>>
    suspend fun getStatusesBetween(startEpochDay: Long, endEpochDay: Long): List<DailyTaskStatus>
    suspend fun applyGeneratedChanges(deleteIds: List<String>, upsert: List<PlannerTask>)
    suspend fun saveTask(task: PlannerTask)
    suspend fun saveStatus(status: DailyTaskStatus)
    suspend fun deleteTask(taskId: String)
}
interface PlannerTemplateRepository {
    fun observeTemplates(): Flow<List<PlannerTemplate>>
    suspend fun saveTemplate(template: PlannerTemplate)
    suspend fun deleteTemplate(templateId: String)
}
interface SleepRepository {
    fun observeRecords(): Flow<List<SleepRecord>>
    suspend fun saveRecord(record: SleepRecord)
    /** Inserts imported records only when their stable source ID is not already present. */
    suspend fun importRecordIfAbsent(record: SleepRecord): Boolean
    suspend fun deleteRecord(recordId: String)
}
interface HabitRepository {
    fun observeHabits(includeArchived: Boolean = false): Flow<List<Habit>>
    fun observeLogs(habitId: String): Flow<List<HabitLog>>
    fun observeLogsForDate(dateEpochDay: Long): Flow<List<HabitLog>>
    fun observeLogsBetween(startEpochDay: Long, endEpochDay: Long): Flow<List<HabitLog>>
    suspend fun saveHabit(habit: Habit)
    suspend fun saveLog(log: HabitLog)
    suspend fun deleteHabit(habitId: String)
}
interface TradingProfilesRepository {
    fun observeAccounts(includeArchived: Boolean = false): Flow<List<TradingAccountProfile>>
    fun observeInstruments(includeArchived: Boolean = false): Flow<List<TradingInstrumentProfile>>
    suspend fun saveAccount(profile: TradingAccountProfile)
    suspend fun archiveAccount(profileId: String, archivedAtEpochMillis: Long): Boolean
    suspend fun saveInstrument(profile: TradingInstrumentProfile)
    suspend fun archiveInstrument(profileId: String, archivedAtEpochMillis: Long): Boolean
}

interface TradeRepository {
    fun observeTrades(): Flow<List<TradeRecord>>
    fun observeEditHistory(tradeId: String): Flow<List<TradeEditRecord>>
    suspend fun saveTrade(trade: TradeRecord)
    suspend fun editTrade(tradeId: String, edit: TradeEdit, nowMillis: Long = System.currentTimeMillis()): TradeEditResult
    suspend fun setManualMark(tradeId: String, price: Double?, nowMillis: Long = System.currentTimeMillis()): ManualMarkResult
    suspend fun deleteTrade(tradeId: String)
}

interface TradeSetupRepository {
    fun observeSetups(includeArchived: Boolean = true): Flow<List<TradeSetup>>
    suspend fun saveSetup(setup: TradeSetup)
    suspend fun archiveSetup(setupId: String)
}
interface ReminderRepository {
    fun observeReminders(): Flow<List<Reminder>>
    fun observeLogs(): Flow<List<ReminderLog>>
    suspend fun saveReminder(reminder: Reminder)
    suspend fun deleteReminder(reminderId: String)
    suspend fun saveLog(log: ReminderLog)
}
interface WorkoutRepository {
    fun observePlans(includeInactive: Boolean = false): Flow<List<WorkoutPlan>>
    fun observeSessions(startEpochMillis: Long, endEpochMillis: Long): Flow<List<WorkoutSession>>
    fun observeSets(sessionId: String): Flow<List<ExerciseSet>>
    fun observeAllSets(): Flow<List<ExerciseSet>>
    suspend fun savePlan(plan: WorkoutPlan)
    suspend fun saveSession(session: WorkoutSession)
    suspend fun saveSet(set: ExerciseSet)
    suspend fun deletePlan(planId: String)
    suspend fun deleteSession(sessionId: String)
    suspend fun deleteSet(setId: String)
}
interface HydrationRepository {
    fun observeEntries(startEpochMillis: Long, endEpochMillis: Long): Flow<List<HydrationEntry>>
    suspend fun saveEntry(entry: HydrationEntry)
    suspend fun deleteEntry(entryId: String)
}
interface NutritionRepository {
    fun observeEntries(startEpochMillis: Long, endEpochMillis: Long): Flow<List<NutritionEntry>>
    suspend fun saveEntry(entry: NutritionEntry)
    suspend fun deleteEntry(entryId: String)
}
interface FocusRepository {
    fun observeSessions(startEpochMillis: Long, endEpochMillis: Long): Flow<List<FocusSession>>
    suspend fun saveSession(session: FocusSession)
    suspend fun deleteSession(sessionId: String)
}

interface CalendarEventRepository {
    fun observeBetween(startEpochMillis: Long, endEpochMillis: Long): Flow<List<CalendarEvent>>
    suspend fun save(event: CalendarEvent)
    suspend fun delete(eventId: String)
}

interface FinanceRepository {
    fun observeBetween(startEpochMillis: Long, endEpochMillis: Long): Flow<List<FinanceTransaction>>
    suspend fun save(transaction: FinanceTransaction)
    suspend fun delete(transactionId: String)
}
