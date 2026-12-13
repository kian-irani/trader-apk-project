package ir.trader.journal.data.repository

import ir.trader.journal.data.local.TradingPeriodGoalEntity
import ir.trader.journal.data.local.TradingPeriodGoalDao
import ir.trader.journal.data.local.*
import androidx.room.withTransaction
import kotlinx.coroutines.flow.flowOf
import java.util.UUID
import ir.trader.journal.domain.trading.FieldPatch
import ir.trader.journal.domain.trading.ManualMarkResult
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditError
import ir.trader.journal.domain.trading.TradeEditHistoryRules
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeEditResult
import ir.trader.journal.domain.trading.TradeEditor
import ir.trader.journal.domain.trading.TradeManualMark
import ir.trader.journal.domain.trading.TradeRiskCalculator
import ir.trader.journal.domain.model.*
import ir.trader.journal.domain.repository.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
        dao.applyGeneratedChanges(deleteIds, upsert.map { it.toEntity() })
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

class RoomTradeRepository(
    private val dao: TradeRecordDao,
    private val attachmentDao: TradeAttachmentDao? = null,
    private val attachmentStorage: TradeAttachmentStorage? = null,
    private val database: TraderDatabase? = null,
    private val editHistoryDao: TradeEditHistoryDao? = null,
    private val editHistoryIdFactory: () -> String = { UUID.randomUUID().toString() },
) : TradeRepository {
    override fun observeTrades(): Flow<List<TradeRecord>> = dao.observeAll().map { rows ->
        rows.map(TradeRecordEntity::toDomain)
    }

    override fun observeEditHistory(tradeId: String): Flow<List<TradeEditRecord>> =
        editHistoryDao?.observeForTrade(tradeId)?.map { rows ->
            rows.mapNotNull(TradeEditHistoryCodec::decode)
        } ?: flowOf(emptyList())

    override suspend fun saveTrade(trade: TradeRecord) {
        dao.upsert(trade.toEntity())
    }

    override suspend fun editTrade(
        tradeId: String,
        edit: TradeEdit,
        nowMillis: Long,
    ): TradeEditResult {
        require(tradeId.isNotBlank())
        val db = checkNotNull(database) { "Room database is required for transactional trade edits" }
        val historyDao = checkNotNull(editHistoryDao) { "Trade edit history DAO is required" }
        return db.withTransaction {
            val stored = dao.getById(tradeId)
                ?: return@withTransaction TradeEditResult.Rejected(
                    listOf(TradeEditError.InvalidRecord("Trade not found")),
                )
            val rows = historyDao.getForTrade(tradeId)
            val expectedRevisions = (1..rows.size).toList()
            val revisions = rows.map { it.revision }
            val timestampsAreOrdered = rows.zipWithNext().all { (before, after) ->
                after.editedAtEpochMillis >= before.editedAtEpochMillis
            }
            if (rows.any { it.tradeId != tradeId } || revisions != expectedRevisions || !timestampsAreOrdered) {
                return@withTransaction TradeEditResult.Rejected(
                    listOf(TradeEditError.InvalidRecord("Stored trade edit history is not a contiguous append-only chain")),
                )
            }

            val existingHistory = rows.mapNotNull(TradeEditHistoryCodec::decode)
            val nextRevision = (rows.lastOrNull()?.revision ?: 0) + 1
            val outcome = TradeEditor.apply(
                trade = stored.toDomain(),
                edit = edit,
                nextRevision = nextRevision,
                nowMillis = nowMillis,
                idFactory = editHistoryIdFactory,
            )
            if (outcome is TradeEditResult.Applied) {
                val decodedHistoryIsComplete = existingHistory.size == rows.size
                val canAppend = if (decodedHistoryIsComplete) {
                    TradeEditHistoryRules.canAppend(existingHistory, outcome.record)
                } else {
                    outcome.record.revision == nextRevision &&
                        (rows.lastOrNull()?.editedAtEpochMillis?.let { outcome.record.editedAtEpochMillis >= it } ?: true)
                }
                if (!canAppend) {
                    return@withTransaction TradeEditResult.Rejected(
                        listOf(TradeEditError.InvalidRecord("Trade edit history cannot be extended safely")),
                    )
                }
                dao.upsert(outcome.trade.toEntity())
                historyDao.insert(TradeEditHistoryCodec.encode(outcome.record))
            }
            outcome
        }
    }

    override suspend fun setManualMark(
        tradeId: String,
        price: Double?,
        nowMillis: Long,
    ): ManualMarkResult? {
        require(tradeId.isNotBlank())
        val db = checkNotNull(database) { "Room database is required for manual trade marks" }
        return db.withTransaction {
            val stored = dao.getById(tradeId) ?: return@withTransaction null
            val trade = stored.toDomain()
            val outcome = if (price == null) {
                if (trade.manualMarkPrice == null) {
                    ManualMarkResult.Applied(trade)
                } else {
                    ManualMarkResult.Applied(
                        TradeManualMark.clear(trade).copy(
                            updatedAtEpochMillis = maxOf(nowMillis, trade.updatedAtEpochMillis),
                        ),
                    )
                }
            } else {
                TradeManualMark.set(trade, price, nowMillis)
            }
            if (outcome is ManualMarkResult.Applied && outcome.trade != trade) dao.upsert(outcome.trade.toEntity())
            outcome
        }
    }

    override suspend fun deleteTrade(tradeId: String) {
        require(tradeId.isNotBlank())
        val attachmentNames = attachmentDao?.getForTrade(tradeId).orEmpty().map { it.fileName }
        dao.delete(tradeId)
        // trade_edit_history rows are deleted by the Room FK cascade with the parent trade.
        attachmentDao?.deleteForTrade(tradeId)
        withContext(Dispatchers.IO) {
            attachmentNames.forEach { fileName ->
                runCatching { attachmentStorage?.deleteFile(fileName) }
            }
        }
    }
}

private fun TradeRecordEntity.toDomain() = TradeRecord(
    id = id,
    symbol = symbol,
    direction = TradeDirection.valueOf(direction),
    entryPrice = entryPrice,
    stopLoss = stopLoss,
    takeProfit = takeProfit,
    exitPrice = exitPrice,
    volume = volume,
    openedAtEpochMillis = openedAtEpochMillis,
    closedAtEpochMillis = closedAtEpochMillis,
    profitLoss = profitLoss,
    notes = notes,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
    accountAlias = accountAlias,
    profitCurrencyCode = profitCurrencyCode,
    mt5AccountTicket = mt5AccountTicket,
    setupId = setupId,
    setupRuleTitles = setupRuleTitlesJson.toSetupRuleTitles(),
    setupChecklist = setupChecklistJson.toSetupChecklist(),
    emotionBefore = emotionBefore,
    emotionAfter = emotionAfter,
    mistakeTags = mistakeTagsJson.toMistakeTags(),
    planAdherence = planAdherence,
    initialStopLoss = initialStopLoss,
    manualMarkPrice = manualMarkPrice,
    manualMarkAtEpochMillis = manualMarkAtEpochMillis,
)

private fun TradeRecord.toEntity() = TradeRecordEntity(
    id = id,
    symbol = symbol,
    direction = direction.name,
    entryPrice = entryPrice,
    stopLoss = stopLoss,
    takeProfit = takeProfit,
    exitPrice = exitPrice,
    volume = volume,
    openedAtEpochMillis = openedAtEpochMillis,
    closedAtEpochMillis = closedAtEpochMillis,
    profitLoss = profitLoss,
    notes = notes,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
    accountAlias = accountAlias,
    profitCurrencyCode = profitCurrencyCode,
    mt5AccountTicket = mt5AccountTicket,
    setupId = setupId,
    setupRuleTitlesJson = setupRuleTitles.takeIf { it.isNotEmpty() }?.toSetupRuleTitlesJson(),
    setupChecklistJson = setupChecklist.takeIf { it.isNotEmpty() }?.toSetupChecklistJson(),
    emotionBefore = emotionBefore,
    emotionAfter = emotionAfter,
    mistakeTagsJson = mistakeTags.takeIf { it.isNotEmpty() }?.toMistakeTagsJson(),
    planAdherence = planAdherence,
    initialStopLoss = initialStopLoss,
    manualMarkPrice = manualMarkPrice,
    manualMarkAtEpochMillis = manualMarkAtEpochMillis,
)

class RoomTradeSetupRepository(
    private val dao: TradeSetupDao,
) : TradeSetupRepository {
    override fun observeSetups(includeArchived: Boolean): Flow<List<TradeSetup>> =
        dao.observeAll().map { rows ->
            rows.filter { includeArchived || !it.isArchived }.map { row ->
                TradeSetup(
                    id = row.id,
                    name = row.name,
                    description = row.description,
                    rules = row.rulesJson.toTradeSetupRules(),
                    isArchived = row.isArchived,
                    createdAtEpochMillis = row.createdAtEpochMillis,
                    updatedAtEpochMillis = row.updatedAtEpochMillis,
                )
            }
        }

    override suspend fun saveSetup(setup: TradeSetup) {
        dao.upsert(
            TradeSetupEntity(
                id = setup.id,
                name = setup.name,
                description = setup.description,
                rulesJson = setup.rules.toTradeSetupRulesJson(),
                isArchived = setup.isArchived,
                createdAtEpochMillis = setup.createdAtEpochMillis,
                updatedAtEpochMillis = setup.updatedAtEpochMillis,
            ),
        )
    }

    override suspend fun archiveSetup(setupId: String) {
        require(setupId.isNotBlank())
        dao.archive(setupId, System.currentTimeMillis())
    }
}

private fun List<TradeSetupRule>.toTradeSetupRulesJson(): String = JSONArray().apply {
    forEach { rule ->
        put(JSONObject().put("id", rule.id).put("title", rule.title))
    }
}.toString()

private fun String.toTradeSetupRules(): List<TradeSetupRule> {
    val json = JSONArray(this)
    return buildList {
        for (index in 0 until json.length()) {
            val item = json.getJSONObject(index)
            add(TradeSetupRule(id = item.getString("id"), title = item.getString("title")))
        }
    }
}

private fun Map<String, String>.toSetupRuleTitlesJson(): String = JSONObject().apply {
    toSortedMap().forEach { (id, title) -> put(id, title) }
}.toString()

private fun String?.toSetupRuleTitles(): Map<String, String> {
    if (this.isNullOrBlank()) return emptyMap()
    val json = JSONObject(this)
    return buildMap {
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            put(key, json.getString(key))
        }
    }
}

private fun Map<String, Boolean>.toSetupChecklistJson(): String = JSONObject().apply {
    toSortedMap().forEach { (id, checked) -> put(id, checked) }
}.toString()

private fun String?.toSetupChecklist(): Map<String, Boolean> {
    if (this.isNullOrBlank()) return emptyMap()
    val json = JSONObject(this)
    return buildMap {
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            put(key, json.getBoolean(key))
        }
    }
}

private fun List<String>.toMistakeTagsJson(): String = JSONArray(this).toString()

private fun String?.toMistakeTags(): List<String> {
    if (this.isNullOrBlank()) return emptyList()
    val json = JSONArray(this)
    return buildList { for (index in 0 until json.length()) add(json.getString(index)) }
}


class RoomTradingGoalRepository(
    private val dao: TradingPeriodGoalDao,
) {
    fun observeGoals(): Flow<List<ir.trader.journal.domain.trading.TradingPeriodGoal>> =
        dao.observeAll().map { rows ->
            rows.map { row ->
                ir.trader.journal.domain.trading.TradingPeriodGoal(
                    id = row.id,
                    period = ir.trader.journal.domain.trading.TradingGoalPeriod.valueOf(row.periodType),
                    metric = ir.trader.journal.domain.trading.TradingGoalMetric.valueOf(row.metricType),
                    currencyCode = row.currencyCode,
                    targetValue = row.targetValue,
                    createdAtEpochMillis = row.createdAtEpochMillis,
                    updatedAtEpochMillis = row.updatedAtEpochMillis,
                )
            }
        }

    suspend fun saveGoal(goal: ir.trader.journal.domain.trading.TradingPeriodGoal) {
        dao.upsert(
            TradingPeriodGoalEntity(
                id = goal.id,
                periodType = goal.period.name,
                metricType = goal.metric.name,
                currencyCode = goal.currencyCode,
                targetValue = goal.targetValue,
                createdAtEpochMillis = goal.createdAtEpochMillis,
                updatedAtEpochMillis = goal.updatedAtEpochMillis,
            ),
        )
    }

    suspend fun deleteGoal(goalId: String) {
        require(goalId.isNotBlank())
        dao.delete(goalId)
    }
}
