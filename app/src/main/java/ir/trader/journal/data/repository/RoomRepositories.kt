package ir.trader.journal.data.repository

import ir.trader.journal.data.local.*
import ir.trader.journal.domain.model.*
import ir.trader.journal.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomPlannerRepository(private val dao: PlannerTaskDao) : PlannerRepository {
    override fun observeTasks(): Flow<List<PlannerTask>> = dao.observeAll().map { rows -> rows.map {
        PlannerTask(it.id, it.title, it.description, it.category, it.scheduledDateEpochDay, it.startMinuteOfDay, it.durationMinutes, it.priority, it.repeatDaysMask, it.isEnabled, it.createdAtEpochMillis, it.updatedAtEpochMillis)
    } }
    override fun observeStatuses(dateEpochDay: Long): Flow<List<DailyTaskStatus>> = dao.observeStatuses(dateEpochDay).map { rows -> rows.map {
        DailyTaskStatus(it.taskId, it.dateEpochDay, DailyTaskState.valueOf(it.state), it.note, it.updatedAtEpochMillis)
    } }
    override suspend fun saveTask(task: PlannerTask) {
        dao.upsertTask(PlannerTaskEntity(task.id, task.title, task.description, task.category, task.scheduledDateEpochDay, task.startMinuteOfDay, task.durationMinutes, task.priority, task.repeatDaysMask, task.isEnabled, task.createdAtEpochMillis, task.updatedAtEpochMillis))
    }
    override suspend fun saveStatus(status: DailyTaskStatus) {
        val entity = DailyTaskStatusEntity(status.taskId, status.dateEpochDay, status.state.name, status.note, status.updatedAtEpochMillis)
        check(dao.upsertStatusIfTaskExists(entity)) { "Planner task does not exist" }
    }
    override suspend fun deleteTask(taskId: String) { require(taskId.isNotBlank()); dao.deleteTask(taskId) }
}

class RoomSleepRepository(private val dao: SleepRecordDao) : SleepRepository {
    override fun observeRecords(): Flow<List<SleepRecord>> = dao.observeAll().map { rows -> rows.map {
        SleepRecord(it.id, it.bedtimeEpochMillis, it.wakeTimeEpochMillis, it.quality, it.note, it.createdAtEpochMillis, it.updatedAtEpochMillis, it.sourceRecordId, it.sourceProviderPackageName, it.sourceStartZoneOffsetSeconds, it.sourceEndZoneOffsetSeconds)
    } }
    override suspend fun saveRecord(record: SleepRecord) {
        dao.upsert(SleepRecordEntity(record.id, record.bedtimeEpochMillis, record.wakeTimeEpochMillis, record.quality, record.note, record.createdAtEpochMillis, record.updatedAtEpochMillis, record.sourceRecordId, record.sourceProviderPackageName, record.sourceStartZoneOffsetSeconds, record.sourceEndZoneOffsetSeconds))
    }
    override suspend fun importRecordIfAbsent(record: SleepRecord): Boolean {
        val entity = SleepRecordEntity(record.id, record.bedtimeEpochMillis, record.wakeTimeEpochMillis, record.quality, record.note, record.createdAtEpochMillis, record.updatedAtEpochMillis, record.sourceRecordId, record.sourceProviderPackageName, record.sourceStartZoneOffsetSeconds, record.sourceEndZoneOffsetSeconds)
        return dao.insertIfAbsent(entity) != -1L
    }
    override suspend fun deleteRecord(recordId: String) { require(recordId.isNotBlank()); dao.delete(recordId) }
}

class RoomHabitRepository(private val dao: HabitDao) : HabitRepository {
    override fun observeHabits(includeArchived: Boolean): Flow<List<Habit>> = dao.observeHabits(includeArchived).map { rows -> rows.map {
        Habit(it.id, it.title, it.description, it.unit, it.targetValue, it.frequencyDaysMask, it.isArchived, it.createdAtEpochMillis)
    } }
    override fun observeLogs(habitId: String): Flow<List<HabitLog>> = dao.observeLogs(habitId).map { rows -> rows.map {
        HabitLog(it.habitId, it.dateEpochDay, it.value, it.note, it.updatedAtEpochMillis)
    } }
    override fun observeLogsForDate(dateEpochDay: Long): Flow<List<HabitLog>> = dao.observeLogsForDate(dateEpochDay).map { rows -> rows.map {
        HabitLog(it.habitId, it.dateEpochDay, it.value, it.note, it.updatedAtEpochMillis)
    } }
    override fun observeLogsBetween(startEpochDay: Long, endEpochDay: Long): Flow<List<HabitLog>> {
        require(startEpochDay <= endEpochDay)
        return dao.observeLogsBetween(startEpochDay, endEpochDay).map { rows -> rows.map {
            HabitLog(it.habitId, it.dateEpochDay, it.value, it.note, it.updatedAtEpochMillis)
        } }
    }
    override suspend fun saveHabit(habit: Habit) {
        dao.upsertHabit(HabitEntity(habit.id, habit.title, habit.description, habit.unit, habit.targetValue, habit.frequencyDaysMask, habit.isArchived, habit.createdAtEpochMillis))
    }
    override suspend fun saveLog(log: HabitLog) {
        dao.upsertLog(HabitLogEntity(log.habitId, log.dateEpochDay, log.value, log.note, log.updatedAtEpochMillis))
    }
    override suspend fun deleteHabit(habitId: String) { require(habitId.isNotBlank()); dao.deleteHabit(habitId) }
}

class RoomTradeRepository(private val dao: TradeRecordDao) : TradeRepository {
    override fun observeTrades(): Flow<List<TradeRecord>> = dao.observeAll().map { rows -> rows.map {
        TradeRecord(it.id, it.symbol, TradeDirection.valueOf(it.direction), it.entryPrice, it.stopLoss, it.takeProfit, it.exitPrice, it.volume, it.openedAtEpochMillis, it.closedAtEpochMillis, it.profitLoss, it.notes, it.createdAtEpochMillis, it.updatedAtEpochMillis, it.accountAlias, it.profitCurrencyCode, it.mt5AccountTicket)
    } }
    override suspend fun saveTrade(trade: TradeRecord) {
        dao.upsert(TradeRecordEntity(trade.id, trade.symbol, trade.direction.name, trade.entryPrice, trade.stopLoss, trade.takeProfit, trade.exitPrice, trade.volume, trade.openedAtEpochMillis, trade.closedAtEpochMillis, trade.profitLoss, trade.notes, trade.createdAtEpochMillis, trade.updatedAtEpochMillis, trade.accountAlias, trade.profitCurrencyCode, trade.mt5AccountTicket))
    }
    override suspend fun deleteTrade(tradeId: String) { require(tradeId.isNotBlank()); dao.delete(tradeId) }
}
