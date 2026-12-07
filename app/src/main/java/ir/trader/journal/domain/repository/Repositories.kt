package ir.trader.journal.domain.repository

import ir.trader.journal.domain.model.*
import kotlinx.coroutines.flow.Flow

interface PlannerRepository {
    fun observeTasks(): Flow<List<PlannerTask>>
    fun observeStatuses(dateEpochDay: Long): Flow<List<DailyTaskStatus>>
    suspend fun saveTask(task: PlannerTask)
    suspend fun saveStatus(status: DailyTaskStatus)
    suspend fun deleteTask(taskId: String)
}
interface SleepRepository {
    fun observeRecords(): Flow<List<SleepRecord>>
    suspend fun saveRecord(record: SleepRecord)
    suspend fun deleteRecord(recordId: String)
}
interface HabitRepository {
    fun observeHabits(includeArchived: Boolean = false): Flow<List<Habit>>
    fun observeLogs(habitId: String): Flow<List<HabitLog>>
    fun observeLogsForDate(dateEpochDay: Long): Flow<List<HabitLog>>
    suspend fun saveHabit(habit: Habit)
    suspend fun saveLog(log: HabitLog)
    suspend fun deleteHabit(habitId: String)
}
interface TradeRepository {
    fun observeTrades(): Flow<List<TradeRecord>>
    suspend fun saveTrade(trade: TradeRecord)
    suspend fun deleteTrade(tradeId: String)
}
interface ReminderRepository {
    fun observeReminders(): Flow<List<Reminder>>
    fun observeLogs(): Flow<List<ReminderLog>>
    suspend fun saveReminder(reminder: Reminder)
    suspend fun deleteReminder(reminderId: String)
    suspend fun saveLog(log: ReminderLog)
}
