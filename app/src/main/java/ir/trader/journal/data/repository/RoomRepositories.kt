package ir.trader.journal.data.repository

import ir.trader.journal.data.local.*
import ir.trader.journal.domain.model.*
import ir.trader.journal.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class RoomPlannerRepository(private val dao: PlannerTaskDao) : PlannerRepository {
    override fun observeTasks(): Flow<List<PlannerTask>> = dao.observeAll().map { rows -> rows.map {
        PlannerTask(
            id = it.id, title = it.title, description = it.description, category = it.category,
            scheduledDateEpochDay = it.scheduledDateEpochDay, startMinuteOfDay = it.startMinuteOfDay,
            durationMinutes = it.durationMinutes, priority = it.priority, repeatDaysMask = it.repeatDaysMask,
            isEnabled = it.isEnabled, createdAtEpochMillis = it.createdAtEpochMillis,
            updatedAtEpochMillis = it.updatedAtEpochMillis, generatedFromTemplateId = it.generatedFromTemplateId,
            generatedFromTemplateVersion = it.generatedFromTemplateVersion, generatedFingerprint = it.generatedFingerprint,
        )
    } }
    override fun observeStatuses(dateEpochDay: Long): Flow<List<DailyTaskStatus>> = dao.observeStatuses(dateEpochDay).map { rows -> rows.map {
        DailyTaskStatus(it.taskId, it.dateEpochDay, DailyTaskState.valueOf(it.state), it.note, it.updatedAtEpochMillis)
    } }
    override suspend fun getStatusesBetween(startEpochDay: Long, endEpochDay: Long): List<DailyTaskStatus> {
        require(startEpochDay <= endEpochDay)
        return dao.getStatusesBetween(startEpochDay, endEpochDay).map {
            DailyTaskStatus(it.taskId, it.dateEpochDay, DailyTaskState.valueOf(it.state), it.note, it.updatedAtEpochMillis)
        }
    }
    override suspend fun applyGeneratedChanges(deleteIds: List<String>, upsert: List<PlannerTask>) {
        require(deleteIds.none(String::isBlank) && deleteIds.size == deleteIds.distinct().size)
        require(upsert.map { it.id }.distinct().size == upsert.size)
        require(upsert.all { it.generatedFromTemplateId != null && it.generatedFingerprint != null })
        dao.applyGeneratedChanges(deleteIds, upsert.map(::PlannerTask.toEntity))
    }
    override suspend fun saveTask(task: PlannerTask) {
        dao.upsertTask(task.toEntity())
    }
    override suspend fun saveStatus(status: DailyTaskStatus) {
        val entity = DailyTaskStatusEntity(status.taskId, status.dateEpochDay, status.state.name, status.note, status.updatedAtEpochMillis)
        check(dao.upsertStatusIfTaskExists(entity)) { "Planner task does not exist" }
    }
    override suspend fun deleteTask(taskId: String) { require(taskId.isNotBlank()); dao.deleteTask(taskId) }
}

private fun PlannerTask.toEntity() = PlannerTaskEntity(
    id = id, title = title, description = description, category = category,
    scheduledDateEpochDay = scheduledDateEpochDay, startMinuteOfDay = startMinuteOfDay,
    durationMinutes = durationMinutes, priority = priority, repeatDaysMask = repeatDaysMask,
    isEnabled = isEnabled, createdAtEpochMillis = createdAtEpochMillis, updatedAtEpochMillis = updatedAtEpochMillis,
    generatedFromTemplateId = generatedFromTemplateId,
    generatedFromTemplateVersion = generatedFromTemplateVersion,
    generatedFingerprint = generatedFingerprint,
)

class RoomPlannerTemplateRepository(
    private val dao: PlannerTemplateDao,
) : PlannerTemplateRepository {
    override fun observeTemplates(): Flow<List<PlannerTemplate>> = dao.observeAll().map { rows ->
        rows.map { row ->
            PlannerTemplate(
                id = row.id,
                name = row.name,
                description = row.description,
                version = row.version,
                activities = row.activitiesJson.toTemplateActivities(),
                isBuiltIn = false,
                createdAtEpochMillis = row.createdAtEpochMillis,
                updatedAtEpochMillis = row.updatedAtEpochMillis,
            )
        }
    }

    override suspend fun saveTemplate(template: PlannerTemplate) {
        require(!template.isBuiltIn && !template.id.startsWith("builtin:")) {
            "Built-in planner templates cannot be overwritten"
        }
        val previous = dao.getById(template.id)
        val now = System.currentTimeMillis()
        val version = if (previous == null) maxOf(1, template.version) else previous.version + 1
        dao.upsert(
            PlannerTemplateEntity(
                id = template.id,
                name = template.name.trim(),
                description = template.description.trim(),
                version = version,
                activitiesJson = template.activities.toActivitiesJson(),
                createdAtEpochMillis = previous?.createdAtEpochMillis ?: template.createdAtEpochMillis,
                updatedAtEpochMillis = maxOf(now, previous?.updatedAtEpochMillis ?: template.updatedAtEpochMillis),
            ),
        )
    }

    override suspend fun deleteTemplate(templateId: String) {
        require(templateId.isNotBlank() && !templateId.startsWith("builtin:"))
        dao.delete(templateId)
    }
}

private fun List<PlannerTemplateActivity>.toActivitiesJson(): String = JSONArray().apply {
    forEach { activity ->
        put(
            JSONObject()
                .put("id", activity.id)
                .put("title", activity.title)
                .put("description", activity.description ?: JSONObject.NULL)
                .put("category", activity.category)
                .put("startMinuteOfDay", activity.startMinuteOfDay ?: JSONObject.NULL)
                .put("durationMinutes", activity.durationMinutes ?: JSONObject.NULL)
                .put("priority", activity.priority)
                .put("daysMask", activity.daysMask),
        )
    }
}.toString()

private fun String.toTemplateActivities(): List<PlannerTemplateActivity> {
    val json = JSONArray(this)
    return buildList {
        for (index in 0 until json.length()) {
            val item = json.getJSONObject(index)
            add(
                PlannerTemplateActivity(
                    id = item.getString("id"),
                    title = item.getString("title"),
                    description = if (item.isNull("description")) null else item.getString("description"),
                    category = item.getString("category"),
                    startMinuteOfDay = if (item.isNull("startMinuteOfDay")) null else item.getInt("startMinuteOfDay"),
                    durationMinutes = if (item.isNull("durationMinutes")) null else item.getInt("durationMinutes"),
                    priority = item.getInt("priority"),
                    daysMask = item.getInt("daysMask"),
                ),
            )
        }
    }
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
