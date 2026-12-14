package ir.trader.journal.data.local

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import java.util.Currency

@Entity(tableName = "planner_tasks", indices = [Index(value = ["scheduledDateEpochDay"]), Index(value = ["isEnabled"])])
data class PlannerTaskEntity(
    @PrimaryKey val id: String, val title: String, val description: String?, val category: String,
    val scheduledDateEpochDay: Long?, val startMinuteOfDay: Int?, val durationMinutes: Int?,
    val priority: Int, val repeatDaysMask: Int, val isEnabled: Boolean,
    val createdAtEpochMillis: Long, val updatedAtEpochMillis: Long,
    val generatedFromTemplateId: String? = null,
    val generatedFromTemplateVersion: Int? = null,
    val generatedFingerprint: String? = null,
)

@Entity(tableName = "planner_templates", indices = [Index(value = ["updatedAtEpochMillis"])])
data class PlannerTemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val version: Int,
    val activitiesJson: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

@Entity(
    tableName = "daily_task_status",
    primaryKeys = ["taskId", "dateEpochDay"],
    foreignKeys = [ForeignKey(entity = PlannerTaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["dateEpochDay"])],
)
data class DailyTaskStatusEntity(
    val taskId: String, val dateEpochDay: Long, val state: String, val note: String?, val updatedAtEpochMillis: Long,
)

@Entity(tableName = "sleep_records", indices = [Index(value = ["wakeTimeEpochMillis"])])
data class SleepRecordEntity(
    @PrimaryKey val id: String, val bedtimeEpochMillis: Long, val wakeTimeEpochMillis: Long,
    val quality: Int?, val note: String?, val createdAtEpochMillis: Long, val updatedAtEpochMillis: Long,
    val sourceRecordId: String? = null, val sourceProviderPackageName: String? = null,
    val sourceStartZoneOffsetSeconds: Int? = null, val sourceEndZoneOffsetSeconds: Int? = null,
)

@Entity(tableName = "habits", indices = [Index(value = ["isArchived"])])
data class HabitEntity(
    @PrimaryKey val id: String, val title: String, val description: String?, val unit: String,
    val targetValue: Double, val frequencyDaysMask: Int, val isArchived: Boolean, val createdAtEpochMillis: Long,
)

@Entity(
    tableName = "habit_logs",
    primaryKeys = ["habitId", "dateEpochDay"],
    foreignKeys = [ForeignKey(entity = HabitEntity::class, parentColumns = ["id"], childColumns = ["habitId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["dateEpochDay"])],
)
data class HabitLogEntity(
    val habitId: String, val dateEpochDay: Long, val value: Double, val note: String?, val updatedAtEpochMillis: Long,
)

@Entity(tableName = "trade_records", indices = [
    Index(value = ["openedAtEpochMillis"]),
    Index(value = ["symbol"]),
    Index(value = ["setupId"]),
    Index(value = ["accountProfileId"]),
    Index(value = ["instrumentProfileId"]),
])
data class TradeRecordEntity(
    @PrimaryKey val id: String, val symbol: String, val direction: String, val entryPrice: Double,
    val stopLoss: Double?, val takeProfit: Double?, val exitPrice: Double?, val volume: Double?,
    val openedAtEpochMillis: Long, val closedAtEpochMillis: Long?, val profitLoss: Double?,
    val notes: String?, val createdAtEpochMillis: Long, val updatedAtEpochMillis: Long,
    val accountAlias: String? = null, val profitCurrencyCode: String? = null,
    val mt5AccountTicket: String? = null,
    val setupId: String? = null,
    val setupRuleTitlesJson: String? = null,
    val setupChecklistJson: String? = null,
    val emotionBefore: Int? = null,
    val emotionAfter: Int? = null,
    val mistakeTagsJson: String? = null,
    val planAdherence: Boolean? = null,
    val initialStopLoss: Double? = null,
    val manualMarkPrice: Double? = null,
    val manualMarkAtEpochMillis: Long? = null,
    val accountProfileId: String? = null,
    val instrumentProfileId: String? = null,
) {
    init {
        require(accountAlias == null || (accountAlias == accountAlias.trim() && accountAlias.isNotBlank() && accountAlias.length <= 64))
        require(mt5AccountTicket == null || mt5AccountTicket.matches(Regex("[0-9]{1,32}")))
        require(profitCurrencyCode == null || runCatching { Currency.getInstance(profitCurrencyCode) }.isSuccess)
    }
}

@Entity(
    tableName = "trading_account_profiles",
    indices = [Index(value = ["archivedAtEpochMillis"]), Index(value = ["name"])],
)
data class TradingAccountProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val currencyCode: String,
    val balance: Double?,
    val equity: Double?,
    val riskBasis: String?,
    val riskPercent: Double?,
    val provenance: String,
    val confirmedAtEpochMillis: Long?,
    val archivedAtEpochMillis: Long?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

@Entity(
    tableName = "trading_instrument_profiles",
    indices = [Index(value = ["archivedAtEpochMillis"]), Index(value = ["symbol"])],
)
data class TradingInstrumentProfileEntity(
    @PrimaryKey val id: String,
    val symbol: String,
    val contractSize: Double?,
    val tickSize: Double?,
    val tickValuePerLot: Double?,
    val tickValueCurrencyCode: String?,
    val minimumVolume: Double?,
    val maximumVolume: Double?,
    val volumeStep: Double?,
    val provenance: String,
    val confirmedAtEpochMillis: Long?,
    val archivedAtEpochMillis: Long?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

@Entity(
    tableName = "trade_attachments",
    indices = [Index(value = ["tradeId"]), Index(value = ["tradeId", "createdAtEpochMillis"])],
)
data class TradeAttachmentEntity(
    @PrimaryKey val id: String,
    val tradeId: String,
    val fileName: String,
    val createdAtEpochMillis: Long,
)


@Entity(
    tableName = "trading_period_goals",
    indices = [Index(value = ["periodType"]), Index(value = ["metricType"])],
)
data class TradingPeriodGoalEntity(
    @PrimaryKey val id: String,
    val periodType: String,
    val metricType: String,
    val currencyCode: String?,
    val targetValue: Double,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

@Entity(tableName = "trade_setups", indices = [Index(value = ["isArchived"])])
data class TradeSetupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String?,
    val rulesJson: String,
    val isArchived: Boolean,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
)

@Entity(tableName = "workout_plans", indices = [Index(value = ["isActive"])])
data class WorkoutPlanEntity(
    @PrimaryKey val id: String, val title: String, val description: String?,
    val daysMask: Int, val isActive: Boolean, val createdAtEpochMillis: Long,
)

@Entity(
    tableName = "workout_sessions",
    foreignKeys = [ForeignKey(entity = WorkoutPlanEntity::class, parentColumns = ["id"], childColumns = ["planId"], onDelete = ForeignKey.SET_NULL)],
    indices = [Index(value = ["startedAtEpochMillis"]), Index(value = ["planId"])],
)
data class WorkoutSessionEntity(
    @PrimaryKey val id: String, val planId: String?, val title: String,
    val startedAtEpochMillis: Long, val endedAtEpochMillis: Long?, val notes: String?, val createdAtEpochMillis: Long,
)

@Entity(
    tableName = "exercise_sets",
    foreignKeys = [ForeignKey(entity = WorkoutSessionEntity::class, parentColumns = ["id"], childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["sessionId"])],
)
data class ExerciseSetEntity(
    @PrimaryKey val id: String, val sessionId: String, val exerciseName: String, val setNumber: Int,
    val repetitions: Int?, val weightKg: Double?, val durationSeconds: Int?, val distanceMeters: Double?, val notes: String?,
)

@Entity(tableName = "hydration_entries", indices = [Index(value = ["consumedAtEpochMillis"])])
data class HydrationEntryEntity(
    @PrimaryKey val id: String, val consumedAtEpochMillis: Long, val amountMl: Int, val beverageType: String, val notes: String?,
)

@Entity(tableName = "nutrition_entries", indices = [Index(value = ["consumedAtEpochMillis"])])
data class NutritionEntryEntity(
    @PrimaryKey val id: String, val consumedAtEpochMillis: Long, val mealType: String, val description: String,
    val caloriesKcal: Double?, val proteinGrams: Double?, val carbohydratesGrams: Double?, val fatGrams: Double?, val notes: String?,
)

@Entity(tableName = "focus_sessions", indices = [Index(value = ["startedAtEpochMillis"])])
data class FocusSessionEntity(
    @PrimaryKey val id: String, val subject: String, val goal: String?, val startedAtEpochMillis: Long,
    val endedAtEpochMillis: Long?, val interruptionCount: Int, val notes: String?,
)


@Entity(tableName = "calendar_events", indices = [Index(value = ["startsAtEpochMillis"]), Index(value = ["endsAtEpochMillis"])])
data class CalendarEventEntity(
    @PrimaryKey val id: String, val title: String, val description: String?,
    val startsAtEpochMillis: Long, val endsAtEpochMillis: Long, val location: String?,
    val reminderMinutesBefore: Int?, val createdAtEpochMillis: Long, val updatedAtEpochMillis: Long,
)

@Entity(tableName = "finance_transactions", indices = [Index(value = ["occurredAtEpochMillis"]), Index(value = ["kind", "currencyCode"])])
data class FinanceTransactionEntity(
    @PrimaryKey val id: String, val kind: String, val amountMinor: Long, val currencyCode: String,
    val category: String, val occurredAtEpochMillis: Long, val note: String?,
    val createdAtEpochMillis: Long, val updatedAtEpochMillis: Long,
)

@Dao
interface CalendarEventDao {
    @Query("SELECT * FROM calendar_events WHERE startsAtEpochMillis < :endEpochMillis AND endsAtEpochMillis >= :startEpochMillis ORDER BY startsAtEpochMillis ASC")
    fun observeBetween(startEpochMillis: Long, endEpochMillis: Long): Flow<List<CalendarEventEntity>>
    @Query("SELECT * FROM calendar_events ORDER BY startsAtEpochMillis ASC")
    fun observeAll(): Flow<List<CalendarEventEntity>>
    @Upsert suspend fun upsert(event: CalendarEventEntity)
    @Query("DELETE FROM calendar_events WHERE id = :eventId")
    suspend fun delete(eventId: String)
    @Query("DELETE FROM calendar_events")
    suspend fun clearAll()
}

@Dao
interface FinanceTransactionDao {
    @Query("SELECT * FROM finance_transactions WHERE occurredAtEpochMillis >= :startEpochMillis AND occurredAtEpochMillis < :endEpochMillis ORDER BY occurredAtEpochMillis DESC")
    fun observeBetween(startEpochMillis: Long, endEpochMillis: Long): Flow<List<FinanceTransactionEntity>>
    @Query("SELECT * FROM finance_transactions ORDER BY occurredAtEpochMillis DESC")
    fun observeAll(): Flow<List<FinanceTransactionEntity>>
    @Upsert suspend fun upsert(transaction: FinanceTransactionEntity)
    @Query("DELETE FROM finance_transactions WHERE id = :transactionId")
    suspend fun delete(transactionId: String)
    @Query("DELETE FROM finance_transactions")
    suspend fun clearAll()
}

@Dao
interface PlannerTaskDao {
    @Query("SELECT * FROM planner_tasks ORDER BY priority DESC, title COLLATE NOCASE")
    fun observeAll(): Flow<List<PlannerTaskEntity>>
    @Query("SELECT * FROM daily_task_status WHERE dateEpochDay = :dateEpochDay")
    fun observeStatuses(dateEpochDay: Long): Flow<List<DailyTaskStatusEntity>>
    @Query("SELECT * FROM daily_task_status WHERE dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay")
    suspend fun getStatusesBetween(startEpochDay: Long, endEpochDay: Long): List<DailyTaskStatusEntity>
    @Query("SELECT * FROM daily_task_status ORDER BY dateEpochDay ASC")
    fun observeAllStatuses(): Flow<List<DailyTaskStatusEntity>>
    @Query("SELECT * FROM planner_tasks WHERE id = :taskId LIMIT 1")
    suspend fun getById(taskId: String): PlannerTaskEntity?
    @Upsert suspend fun upsertTask(task: PlannerTaskEntity)
    @Upsert suspend fun upsertTasks(tasks: List<PlannerTaskEntity>)
    @Upsert suspend fun upsertStatus(status: DailyTaskStatusEntity)
    @Query("DELETE FROM planner_tasks WHERE id IN (:taskIds)")
    suspend fun deleteTasks(taskIds: List<String>)
    @Transaction
    suspend fun applyGeneratedChanges(deleteIds: List<String>, upsert: List<PlannerTaskEntity>) {
        if (deleteIds.isNotEmpty()) deleteTasks(deleteIds)
        if (upsert.isNotEmpty()) upsertTasks(upsert)
    }
    @Transaction
    suspend fun upsertStatusIfTaskExists(status: DailyTaskStatusEntity): Boolean {
        if (getById(status.taskId) == null) return false
        upsertStatus(status)
        return true
    }
    @Query("DELETE FROM planner_tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: String)
    @Query("DELETE FROM daily_task_status")
    suspend fun clearAllStatuses()
    @Query("DELETE FROM planner_tasks")
    suspend fun clearAllTasks()
}

@Dao
interface PlannerTemplateDao {
    @Query("SELECT * FROM planner_templates ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<PlannerTemplateEntity>>
    @Query("SELECT * FROM planner_templates WHERE id = :templateId LIMIT 1")
    suspend fun getById(templateId: String): PlannerTemplateEntity?
    @Upsert suspend fun upsert(template: PlannerTemplateEntity)
    @Query("DELETE FROM planner_templates WHERE id = :templateId")
    suspend fun delete(templateId: String)
    @Query("DELETE FROM planner_templates")
    suspend fun clearAll()
}

@Dao
interface SleepRecordDao {
    @Query("SELECT * FROM sleep_records ORDER BY wakeTimeEpochMillis DESC")
    fun observeAll(): Flow<List<SleepRecordEntity>>
    @Upsert suspend fun upsert(record: SleepRecordEntity)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(record: SleepRecordEntity): Long
    @Query("DELETE FROM sleep_records WHERE id = :recordId")
    suspend fun delete(recordId: String)
    @Query("DELETE FROM sleep_records")
    suspend fun clearAll()
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE (:includeArchived = 1 OR isArchived = 0) ORDER BY createdAtEpochMillis DESC")
    fun observeHabits(includeArchived: Boolean): Flow<List<HabitEntity>>
    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY dateEpochDay DESC")
    fun observeLogs(habitId: String): Flow<List<HabitLogEntity>>
    @Query("SELECT * FROM habit_logs WHERE dateEpochDay = :dateEpochDay")
    fun observeLogsForDate(dateEpochDay: Long): Flow<List<HabitLogEntity>>
    @Query("SELECT * FROM habit_logs WHERE dateEpochDay >= :startEpochDay AND dateEpochDay <= :endEpochDay ORDER BY dateEpochDay DESC")
    fun observeLogsBetween(startEpochDay: Long, endEpochDay: Long): Flow<List<HabitLogEntity>>
    @Query("SELECT * FROM habit_logs ORDER BY dateEpochDay ASC")
    fun observeAllLogs(): Flow<List<HabitLogEntity>>
    @Upsert suspend fun upsertHabit(habit: HabitEntity)
    @Upsert suspend fun upsertLog(log: HabitLogEntity)
    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabit(habitId: String)
    @Query("DELETE FROM habit_logs")
    suspend fun clearAllLogs()
    @Query("DELETE FROM habits")
    suspend fun clearAllHabits()
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_plans WHERE (:includeInactive = 1 OR isActive = 1) ORDER BY createdAtEpochMillis DESC")
    fun observePlans(includeInactive: Boolean): Flow<List<WorkoutPlanEntity>>
    @Query("SELECT * FROM workout_sessions WHERE (startedAtEpochMillis >= :startEpochMillis AND startedAtEpochMillis < :endEpochMillis) OR endedAtEpochMillis IS NULL ORDER BY startedAtEpochMillis DESC")
    fun observeSessions(startEpochMillis: Long, endEpochMillis: Long): Flow<List<WorkoutSessionEntity>>
    @Query("SELECT * FROM exercise_sets ORDER BY sessionId, setNumber ASC")
    fun observeAllSets(): Flow<List<ExerciseSetEntity>>
    @Query("SELECT * FROM exercise_sets WHERE sessionId = :sessionId ORDER BY setNumber ASC")
    fun observeSets(sessionId: String): Flow<List<ExerciseSetEntity>>
    @Upsert suspend fun upsertPlan(plan: WorkoutPlanEntity)
    @Upsert suspend fun upsertSession(session: WorkoutSessionEntity)
    @Upsert suspend fun upsertSet(set: ExerciseSetEntity)
    @Query("DELETE FROM workout_plans WHERE id = :planId")
    suspend fun deletePlan(planId: String)
    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)
    @Query("DELETE FROM exercise_sets WHERE id = :setId")
    suspend fun deleteSet(setId: String)
    @Query("DELETE FROM exercise_sets")
    suspend fun clearSets()
    @Query("DELETE FROM workout_sessions")
    suspend fun clearSessions()
    @Query("DELETE FROM workout_plans")
    suspend fun clearPlans()
}

@Dao
interface HydrationDao {
    @Query("SELECT * FROM hydration_entries WHERE consumedAtEpochMillis >= :startEpochMillis AND consumedAtEpochMillis < :endEpochMillis ORDER BY consumedAtEpochMillis DESC")
    fun observeEntries(startEpochMillis: Long, endEpochMillis: Long): Flow<List<HydrationEntryEntity>>
    @Upsert suspend fun upsert(entry: HydrationEntryEntity)
    @Query("DELETE FROM hydration_entries WHERE id = :entryId")
    suspend fun delete(entryId: String)
    @Query("DELETE FROM hydration_entries")
    suspend fun clearAll()
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM nutrition_entries WHERE consumedAtEpochMillis >= :startEpochMillis AND consumedAtEpochMillis < :endEpochMillis ORDER BY consumedAtEpochMillis DESC")
    fun observeEntries(startEpochMillis: Long, endEpochMillis: Long): Flow<List<NutritionEntryEntity>>
    @Upsert suspend fun upsert(entry: NutritionEntryEntity)
    @Query("DELETE FROM nutrition_entries WHERE id = :entryId")
    suspend fun delete(entryId: String)
    @Query("DELETE FROM nutrition_entries")
    suspend fun clearAll()
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions WHERE (startedAtEpochMillis >= :startEpochMillis AND startedAtEpochMillis < :endEpochMillis) OR endedAtEpochMillis IS NULL ORDER BY startedAtEpochMillis DESC")
    fun observeSessions(startEpochMillis: Long, endEpochMillis: Long): Flow<List<FocusSessionEntity>>
    @Upsert suspend fun upsert(session: FocusSessionEntity)
    @Query("DELETE FROM focus_sessions WHERE id = :sessionId")
    suspend fun delete(sessionId: String)
    @Query("DELETE FROM focus_sessions")
    suspend fun clearAll()
}

@Dao
interface TradingPeriodGoalDao {
    @Query("SELECT * FROM trading_period_goals ORDER BY periodType ASC, metricType ASC, currencyCode ASC")
    fun observeAll(): Flow<List<TradingPeriodGoalEntity>>
    @Query("SELECT * FROM trading_period_goals WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TradingPeriodGoalEntity?
    @Upsert suspend fun upsert(goal: TradingPeriodGoalEntity)
    @Query("DELETE FROM trading_period_goals WHERE id = :id")
    suspend fun delete(id: String)
    @Query("DELETE FROM trading_period_goals")
    suspend fun clearAll()
}

@Dao
interface TradingAccountProfileDao {
    @Query("SELECT * FROM trading_account_profiles WHERE (:includeArchived = 1 OR archivedAtEpochMillis IS NULL) ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(includeArchived: Boolean): Flow<List<TradingAccountProfileEntity>>

    @Query("SELECT * FROM trading_account_profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TradingAccountProfileEntity?

    @Upsert suspend fun upsert(profile: TradingAccountProfileEntity)

    @Query("UPDATE trading_account_profiles SET archivedAtEpochMillis = :archivedAtEpochMillis, updatedAtEpochMillis = :updatedAtEpochMillis WHERE id = :id AND archivedAtEpochMillis IS NULL")
    suspend fun archive(id: String, archivedAtEpochMillis: Long, updatedAtEpochMillis: Long): Int

    @Query("DELETE FROM trading_account_profiles")
    suspend fun clearAll()
}

@Dao
interface TradingInstrumentProfileDao {
    @Query("SELECT * FROM trading_instrument_profiles WHERE (:includeArchived = 1 OR archivedAtEpochMillis IS NULL) ORDER BY symbol COLLATE NOCASE ASC")
    fun observeAll(includeArchived: Boolean): Flow<List<TradingInstrumentProfileEntity>>

    @Query("SELECT * FROM trading_instrument_profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TradingInstrumentProfileEntity?

    @Upsert suspend fun upsert(profile: TradingInstrumentProfileEntity)

    @Query("UPDATE trading_instrument_profiles SET archivedAtEpochMillis = :archivedAtEpochMillis, updatedAtEpochMillis = :updatedAtEpochMillis WHERE id = :id AND archivedAtEpochMillis IS NULL")
    suspend fun archive(id: String, archivedAtEpochMillis: Long, updatedAtEpochMillis: Long): Int

    @Query("DELETE FROM trading_instrument_profiles")
    suspend fun clearAll()
}

@Dao
interface TradeSetupDao {
    @Query("SELECT * FROM trade_setups ORDER BY isArchived ASC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<TradeSetupEntity>>
    @Query("SELECT * FROM trade_setups WHERE id = :setupId LIMIT 1")
    suspend fun getById(setupId: String): TradeSetupEntity?
    @Upsert suspend fun upsert(setup: TradeSetupEntity)
    @Query("UPDATE trade_setups SET isArchived = 1, updatedAtEpochMillis = :updatedAtEpochMillis WHERE id = :setupId")
    suspend fun archive(setupId: String, updatedAtEpochMillis: Long): Int
    @Query("DELETE FROM trade_setups")
    suspend fun clearAll()
}

@Dao
interface TradeRecordDao {
    @Query("SELECT * FROM trade_records ORDER BY openedAtEpochMillis DESC")
    fun observeAll(): Flow<List<TradeRecordEntity>>
    @Query("SELECT * FROM trade_records WHERE id = :tradeId LIMIT 1")
    suspend fun getById(tradeId: String): TradeRecordEntity?
    @Upsert suspend fun upsert(trade: TradeRecordEntity)
    @Query("DELETE FROM trade_records WHERE id = :tradeId")
    suspend fun delete(tradeId: String)
    @Query("DELETE FROM trade_records")
    suspend fun clearAll()
}

@Dao
interface TradeEditHistoryDao {
    @Query("SELECT * FROM trade_edit_history WHERE tradeId = :tradeId ORDER BY revision ASC")
    fun observeForTrade(tradeId: String): Flow<List<TradeEditHistoryEntity>>

    @Query("SELECT * FROM trade_edit_history WHERE tradeId = :tradeId ORDER BY revision ASC")
    suspend fun getForTrade(tradeId: String): List<TradeEditHistoryEntity>

    @Query("SELECT * FROM trade_edit_history ORDER BY tradeId ASC, revision ASC")
    suspend fun getAll(): List<TradeEditHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(row: TradeEditHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(rows: List<TradeEditHistoryEntity>)

    @Query("DELETE FROM trade_edit_history")
    suspend fun clearAll()
}

@Dao
interface TradeAttachmentDao {
    @Query("SELECT * FROM trade_attachments WHERE tradeId = :tradeId ORDER BY createdAtEpochMillis ASC")
    fun observeForTrade(tradeId: String): Flow<List<TradeAttachmentEntity>>

    @Query("SELECT * FROM trade_attachments WHERE tradeId = :tradeId ORDER BY createdAtEpochMillis ASC")
    suspend fun getForTrade(tradeId: String): List<TradeAttachmentEntity>

    @Query("SELECT * FROM trade_attachments WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TradeAttachmentEntity?

    @Query("DELETE FROM trade_attachments WHERE tradeId = :tradeId")
    suspend fun deleteForTrade(tradeId: String)

    @Query("DELETE FROM trade_attachments WHERE tradeId NOT IN (SELECT id FROM trade_records)")
    suspend fun deleteForMissingTrades()

    @Query("SELECT COUNT(*) FROM trade_attachments WHERE tradeId = :tradeId")
    suspend fun countForTrade(tradeId: String): Int

    @Query("SELECT fileName FROM trade_attachments")
    suspend fun getAllFileNames(): List<String>

    @Insert
    suspend fun insertAll(attachments: List<TradeAttachmentEntity>)

    @Query("DELETE FROM trade_attachments WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM trade_attachments")
    suspend fun clearAll()
}

@Entity(
    tableName = "mt5_trade_identities",
    foreignKeys = [
        ForeignKey(
            entity = TradeRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["tradeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["tradeId"]),
        Index(value = ["accountTicket", "ticketKind", "ticketValue"]),
    ],
)
data class Mt5TradeIdentityEntity(
    @PrimaryKey val id: String,
    val tradeId: String,
    val accountTicket: String,
    val server: String?,
    val ticketKind: String,
    val ticketValue: String,
    val createdAtEpochMillis: Long,
) {
    init {
        require(id.isNotBlank() && tradeId.isNotBlank())
        require(accountTicket.matches(Regex("[0-9]{1,32}")))
        require(server == null || (server == server.trim() && server.isNotBlank() && server.length <= 128))
        require(ticketKind in setOf("POSITION_TICKET", "ORDER_TICKET", "DEAL_TICKET"))
        require(ticketValue.matches(Regex("[0-9]{1,32}")))
        require(createdAtEpochMillis > 0L)
    }
}

@Entity(
    tableName = "mt5_notification_inbox",
    indices = [
        Index(value = ["deduplicationKey"], unique = true),
        Index(value = ["postedAtEpochMillis"]),
        Index(value = ["reviewState"]),
    ],
)
data class Mt5NotificationInboxEntity(
    @PrimaryKey val id: String,
    val deduplicationKey: String,
    val accountTicket: String,
    val eventKind: String,
    val referenceTicket: String,
    val side: String,
    val volume: Double,
    val symbol: String,
    val price: Double?,
    val stopLoss: Double?,
    val takeProfit: Double?,
    val profit: Double?,
    val profitCurrency: String?,
    val postedAtEpochMillis: Long,
    val capturedAtEpochMillis: Long,
    val reviewState: String,
    val eventDetailsJson: String? = null,
    val autoAppliedTradeId: String? = null,
    val autoAppliedAction: String? = null,
    val autoAppliedBy: String? = null,
    val autoAppliedAtEpochMillis: Long? = null,
    val autoUndoneAtEpochMillis: Long? = null,
    val autoBeforeJson: String? = null,
    val autoAfterJson: String? = null,
)

@Dao
interface Mt5TradeIdentityDao {
    @Query("SELECT * FROM mt5_trade_identities WHERE accountTicket = :accountTicket")
    suspend fun getForAccount(accountTicket: String): List<Mt5TradeIdentityEntity>

    @Query("SELECT * FROM mt5_trade_identities WHERE tradeId = :tradeId")
    suspend fun getForTrade(tradeId: String): List<Mt5TradeIdentityEntity>

    @Query("SELECT * FROM mt5_trade_identities")
    suspend fun getAll(): List<Mt5TradeIdentityEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(identity: Mt5TradeIdentityEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(identities: List<Mt5TradeIdentityEntity>)

    @Query("DELETE FROM mt5_trade_identities WHERE tradeId = :tradeId")
    suspend fun deleteForTrade(tradeId: String)

    @Query("DELETE FROM mt5_trade_identities")
    suspend fun clearAll()
}

@Dao
interface Mt5NotificationInboxDao {
    @Query("SELECT * FROM mt5_notification_inbox WHERE reviewState = 'PENDING' ORDER BY postedAtEpochMillis DESC")
    fun observePending(): Flow<List<Mt5NotificationInboxEntity>>
    @Query("SELECT * FROM mt5_notification_inbox WHERE id = :id AND reviewState = 'PENDING' LIMIT 1")
    suspend fun getPendingById(id: String): Mt5NotificationInboxEntity?

    @Query("SELECT * FROM mt5_notification_inbox WHERE deduplicationKey = :key LIMIT 1")
    suspend fun getByDeduplicationKey(key: String): Mt5NotificationInboxEntity?

    @Query("SELECT * FROM mt5_notification_inbox WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): Mt5NotificationInboxEntity?

    @Query("SELECT * FROM mt5_notification_inbox ORDER BY postedAtEpochMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<Mt5NotificationInboxEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM mt5_notification_inbox WHERE deduplicationKey = :key)")
    suspend fun hasDeduplicationKey(key: String): Boolean

    @Query("SELECT COUNT(*) FROM mt5_notification_inbox WHERE reviewState = 'PENDING'")
    suspend fun countPendingEvents(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfNew(event: Mt5NotificationInboxEntity): Long

    /** Retain only the newest reviewed rows; pending events are never part of this pruning query. */
    @Query(
        """
        DELETE FROM mt5_notification_inbox
        WHERE reviewState = 'REVIEWED'
          AND id NOT IN (
              SELECT id FROM mt5_notification_inbox
              WHERE reviewState = 'REVIEWED'
              ORDER BY capturedAtEpochMillis DESC
              LIMIT 500
          )
        """,
    )
    suspend fun pruneReviewedHistory()

    /**
     * Adds an event atomically. Duplicate detection precedes the capacity check so replayed
     * notifications remain idempotent even when the pending queue is full.
     */
    @Transaction
    suspend fun insertIfNewBounded(event: Mt5NotificationInboxEntity): Long {
        if (hasDeduplicationKey(event.deduplicationKey)) return DUPLICATE_ROW_ID
        if (countPendingEvents() >= MAX_PENDING_EVENTS) return QUEUE_FULL_ROW_ID

        val inserted = insertIfNew(event)
        if (inserted > 0L) pruneReviewedHistory()
        return inserted
    }

    companion object {
        const val MAX_PENDING_EVENTS = 500
        const val DUPLICATE_ROW_ID = -1L
        const val QUEUE_FULL_ROW_ID = -2L
    }

    @Query("UPDATE mt5_notification_inbox SET reviewState = 'REVIEWED' WHERE id = :id AND reviewState = 'PENDING'")
    suspend fun markPendingReviewed(id: String): Int

    @Query(
        """
        UPDATE mt5_notification_inbox SET
            reviewState = 'AUTO_APPLIED',
            autoAppliedTradeId = :tradeId,
            autoAppliedAction = :action,
            autoAppliedBy = :matchedBy,
            autoAppliedAtEpochMillis = :appliedAtEpochMillis,
            autoBeforeJson = :beforeJson,
            autoAfterJson = :afterJson
        WHERE id = :id AND reviewState = 'PENDING'
        """,
    )
    suspend fun markAutoApplied(
        id: String,
        tradeId: String,
        action: String,
        matchedBy: String,
        appliedAtEpochMillis: Long,
        beforeJson: String,
        afterJson: String,
    ): Int

    @Query(
        """
        UPDATE mt5_notification_inbox SET
            reviewState = 'AUTO_UNDONE',
            autoUndoneAtEpochMillis = :undoneAtEpochMillis
        WHERE id = :id AND reviewState = 'AUTO_APPLIED'
        """,
    )
    suspend fun markAutoUndone(id: String, undoneAtEpochMillis: Long): Int

    @Query(
        """
        UPDATE mt5_notification_inbox SET
            accountTicket = :accountTicket,
            eventKind = :eventKind,
            referenceTicket = :referenceTicket,
            side = :side,
            volume = :volume,
            symbol = :symbol,
            price = :price,
            stopLoss = :stopLoss,
            takeProfit = :takeProfit,
            profit = :profit,
            profitCurrency = :profitCurrency,
            postedAtEpochMillis = :postedAtEpochMillis,
            eventDetailsJson = :eventDetailsJson,
            reviewState = 'REVIEWED'
        WHERE id = :id AND reviewState = 'PENDING'
        """,
    )
    suspend fun editPendingEvent(
        id: String,
        accountTicket: String,
        eventKind: String,
        referenceTicket: String,
        side: String,
        volume: Double,
        symbol: String,
        price: Double?,
        stopLoss: Double?,
        takeProfit: Double?,
        profit: Double?,
        profitCurrency: String?,
        postedAtEpochMillis: Long,
        eventDetailsJson: String?,
    ): Int

    @Query("DELETE FROM mt5_notification_inbox WHERE id = :id AND reviewState = 'PENDING'")
    suspend fun deletePending(id: String): Int
    @Query("DELETE FROM mt5_notification_inbox WHERE reviewState IN ('REVIEWED', 'AUTO_UNDONE')")
    suspend fun clearReviewed()
    @Query("DELETE FROM mt5_notification_inbox")
    suspend fun clearAll()

}

@Database(
    entities = [
        PlannerTaskEntity::class, PlannerTemplateEntity::class, DailyTaskStatusEntity::class, SleepRecordEntity::class, HabitEntity::class,
        HabitLogEntity::class, TradeRecordEntity::class, TradeEditHistoryEntity::class, TradeAttachmentEntity::class, TradeSetupEntity::class, TradingPeriodGoalEntity::class, TradingAccountProfileEntity::class, TradingInstrumentProfileEntity::class, WorkoutPlanEntity::class, WorkoutSessionEntity::class,
        ExerciseSetEntity::class, HydrationEntryEntity::class, NutritionEntryEntity::class, FocusSessionEntity::class,
        CalendarEventEntity::class, FinanceTransactionEntity::class, Mt5TradeIdentityEntity::class, Mt5NotificationInboxEntity::class,
    ],
    version = TraderDatabase.SCHEMA_VERSION,
    exportSchema = true,
)
abstract class TraderDatabase : RoomDatabase() {
    abstract fun plannerTaskDao(): PlannerTaskDao
    abstract fun plannerTemplateDao(): PlannerTemplateDao
    abstract fun sleepRecordDao(): SleepRecordDao
    abstract fun habitDao(): HabitDao
    abstract fun tradeRecordDao(): TradeRecordDao
    abstract fun tradeEditHistoryDao(): TradeEditHistoryDao
    abstract fun tradeAttachmentDao(): TradeAttachmentDao
    abstract fun tradeSetupDao(): TradeSetupDao
    abstract fun tradingPeriodGoalDao(): TradingPeriodGoalDao
    abstract fun tradingAccountProfileDao(): TradingAccountProfileDao
    abstract fun tradingInstrumentProfileDao(): TradingInstrumentProfileDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun hydrationDao(): HydrationDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun calendarEventDao(): CalendarEventDao
    abstract fun financeTransactionDao(): FinanceTransactionDao
    abstract fun mt5TradeIdentityDao(): Mt5TradeIdentityDao
    abstract fun mt5NotificationInboxDao(): Mt5NotificationInboxDao
    companion object {
        const val SCHEMA_VERSION = 15
        const val DATABASE_NAME = "trader-journal.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS workout_plans (id TEXT NOT NULL, title TEXT NOT NULL, description TEXT, daysMask INTEGER NOT NULL, isActive INTEGER NOT NULL, createdAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_workout_plans_isActive ON workout_plans(isActive)")
                database.execSQL("CREATE TABLE IF NOT EXISTS workout_sessions (id TEXT NOT NULL, planId TEXT, title TEXT NOT NULL, startedAtEpochMillis INTEGER NOT NULL, endedAtEpochMillis INTEGER, notes TEXT, createdAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id), FOREIGN KEY(planId) REFERENCES workout_plans(id) ON UPDATE NO ACTION ON DELETE SET NULL)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_workout_sessions_startedAtEpochMillis ON workout_sessions(startedAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_workout_sessions_planId ON workout_sessions(planId)")
                database.execSQL("CREATE TABLE IF NOT EXISTS exercise_sets (id TEXT NOT NULL, sessionId TEXT NOT NULL, exerciseName TEXT NOT NULL, setNumber INTEGER NOT NULL, repetitions INTEGER, weightKg REAL, durationSeconds INTEGER, distanceMeters REAL, notes TEXT, PRIMARY KEY(id), FOREIGN KEY(sessionId) REFERENCES workout_sessions(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_exercise_sets_sessionId ON exercise_sets(sessionId)")
                database.execSQL("CREATE TABLE IF NOT EXISTS hydration_entries (id TEXT NOT NULL, consumedAtEpochMillis INTEGER NOT NULL, amountMl INTEGER NOT NULL, beverageType TEXT NOT NULL, notes TEXT, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_hydration_entries_consumedAtEpochMillis ON hydration_entries(consumedAtEpochMillis)")
                database.execSQL("CREATE TABLE IF NOT EXISTS nutrition_entries (id TEXT NOT NULL, consumedAtEpochMillis INTEGER NOT NULL, mealType TEXT NOT NULL, description TEXT NOT NULL, caloriesKcal REAL, proteinGrams REAL, carbohydratesGrams REAL, fatGrams REAL, notes TEXT, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_nutrition_entries_consumedAtEpochMillis ON nutrition_entries(consumedAtEpochMillis)")
                database.execSQL("CREATE TABLE IF NOT EXISTS focus_sessions (id TEXT NOT NULL, subject TEXT NOT NULL, goal TEXT, startedAtEpochMillis INTEGER NOT NULL, endedAtEpochMillis INTEGER, interruptionCount INTEGER NOT NULL, notes TEXT, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_focus_sessions_startedAtEpochMillis ON focus_sessions(startedAtEpochMillis)")
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS calendar_events (id TEXT NOT NULL, title TEXT NOT NULL, description TEXT, startsAtEpochMillis INTEGER NOT NULL, endsAtEpochMillis INTEGER NOT NULL, location TEXT, reminderMinutesBefore INTEGER, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_calendar_events_startsAtEpochMillis ON calendar_events(startsAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_calendar_events_endsAtEpochMillis ON calendar_events(endsAtEpochMillis)")
                database.execSQL("CREATE TABLE IF NOT EXISTS finance_transactions (id TEXT NOT NULL, kind TEXT NOT NULL, amountMinor INTEGER NOT NULL, currencyCode TEXT NOT NULL, category TEXT NOT NULL, occurredAtEpochMillis INTEGER NOT NULL, note TEXT, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_finance_transactions_occurredAtEpochMillis ON finance_transactions(occurredAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_finance_transactions_kind_currencyCode ON finance_transactions(kind, currencyCode)")
            }
        }
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS mt5_notification_inbox (id TEXT NOT NULL, deduplicationKey TEXT NOT NULL, accountTicket TEXT NOT NULL, eventKind TEXT NOT NULL, referenceTicket TEXT NOT NULL, side TEXT NOT NULL, volume REAL NOT NULL, symbol TEXT NOT NULL, price REAL NOT NULL, stopLoss REAL, takeProfit REAL, profit REAL, profitCurrency TEXT, postedAtEpochMillis INTEGER NOT NULL, capturedAtEpochMillis INTEGER NOT NULL, reviewState TEXT NOT NULL, PRIMARY KEY(id))")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_mt5_notification_inbox_deduplicationKey ON mt5_notification_inbox(deduplicationKey)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_mt5_notification_inbox_postedAtEpochMillis ON mt5_notification_inbox(postedAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_mt5_notification_inbox_reviewState ON mt5_notification_inbox(reviewState)")
            }
        }
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE trade_records ADD COLUMN accountAlias TEXT")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN profitCurrencyCode TEXT")
            }
        }
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE sleep_records ADD COLUMN sourceRecordId TEXT")
                database.execSQL("ALTER TABLE sleep_records ADD COLUMN sourceProviderPackageName TEXT")
                database.execSQL("ALTER TABLE sleep_records ADD COLUMN sourceStartZoneOffsetSeconds INTEGER")
                database.execSQL("ALTER TABLE sleep_records ADD COLUMN sourceEndZoneOffsetSeconds INTEGER")
            }
        }
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE trade_records ADD COLUMN mt5AccountTicket TEXT")
            }
        }
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE mt5_notification_inbox_new (id TEXT NOT NULL, deduplicationKey TEXT NOT NULL, accountTicket TEXT NOT NULL, eventKind TEXT NOT NULL, referenceTicket TEXT NOT NULL, side TEXT NOT NULL, volume REAL NOT NULL, symbol TEXT NOT NULL, price REAL, stopLoss REAL, takeProfit REAL, profit REAL, profitCurrency TEXT, postedAtEpochMillis INTEGER NOT NULL, capturedAtEpochMillis INTEGER NOT NULL, reviewState TEXT NOT NULL, PRIMARY KEY(id))")
                database.execSQL("INSERT INTO mt5_notification_inbox_new (id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState) SELECT id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState FROM mt5_notification_inbox")
                database.execSQL("DROP TABLE mt5_notification_inbox")
                database.execSQL("ALTER TABLE mt5_notification_inbox_new RENAME TO mt5_notification_inbox")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_mt5_notification_inbox_deduplicationKey ON mt5_notification_inbox(deduplicationKey)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_mt5_notification_inbox_postedAtEpochMillis ON mt5_notification_inbox(postedAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_mt5_notification_inbox_reviewState ON mt5_notification_inbox(reviewState)")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE trade_records ADD COLUMN setupId TEXT")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN setupRuleTitlesJson TEXT")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN setupChecklistJson TEXT")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN emotionBefore INTEGER")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN emotionAfter INTEGER")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN mistakeTagsJson TEXT")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN planAdherence INTEGER")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_trade_records_setupId ON trade_records(setupId)")
                database.execSQL(
                    "CREATE TABLE trade_setups (id TEXT NOT NULL, name TEXT NOT NULL, description TEXT, rulesJson TEXT NOT NULL, isArchived INTEGER NOT NULL, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))",
                )
                database.execSQL("CREATE INDEX index_trade_setups_isArchived ON trade_setups(isArchived)")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS trade_attachments (id TEXT NOT NULL, tradeId TEXT NOT NULL, fileName TEXT NOT NULL, createdAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))",
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS index_trade_attachments_tradeId ON trade_attachments(tradeId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_trade_attachments_tradeId_createdAtEpochMillis ON trade_attachments(tradeId, createdAtEpochMillis)")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS trading_period_goals (id TEXT NOT NULL, periodType TEXT NOT NULL, metricType TEXT NOT NULL, currencyCode TEXT, targetValue REAL NOT NULL, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_trading_period_goals_periodType ON trading_period_goals(periodType)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_trading_period_goals_metricType ON trading_period_goals(metricType)")
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS mt5_trade_identities (id TEXT NOT NULL, tradeId TEXT NOT NULL, accountTicket TEXT NOT NULL, server TEXT, ticketKind TEXT NOT NULL, ticketValue TEXT NOT NULL, createdAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id), FOREIGN KEY(tradeId) REFERENCES trade_records(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_mt5_trade_identities_tradeId ON mt5_trade_identities(tradeId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_mt5_trade_identities_accountTicket_ticketKind_ticketValue ON mt5_trade_identities(accountTicket, ticketKind, ticketValue)")
                database.execSQL("ALTER TABLE mt5_notification_inbox ADD COLUMN eventDetailsJson TEXT")
                database.execSQL("ALTER TABLE mt5_notification_inbox ADD COLUMN autoAppliedTradeId TEXT")
                database.execSQL("ALTER TABLE mt5_notification_inbox ADD COLUMN autoAppliedAction TEXT")
                database.execSQL("ALTER TABLE mt5_notification_inbox ADD COLUMN autoAppliedBy TEXT")
                database.execSQL("ALTER TABLE mt5_notification_inbox ADD COLUMN autoAppliedAtEpochMillis INTEGER")
                database.execSQL("ALTER TABLE mt5_notification_inbox ADD COLUMN autoUndoneAtEpochMillis INTEGER")
                database.execSQL("ALTER TABLE mt5_notification_inbox ADD COLUMN autoBeforeJson TEXT")
                database.execSQL("ALTER TABLE mt5_notification_inbox ADD COLUMN autoAfterJson TEXT")
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE trade_records ADD COLUMN initialStopLoss REAL")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN manualMarkPrice REAL")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN manualMarkAtEpochMillis INTEGER")
                database.execSQL("UPDATE trade_records SET initialStopLoss = stopLoss WHERE stopLoss IS NOT NULL")
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS trade_edit_history (id TEXT NOT NULL, tradeId TEXT NOT NULL, revision INTEGER NOT NULL, editedAtEpochMillis INTEGER NOT NULL, reason TEXT, changesJson TEXT NOT NULL, PRIMARY KEY(id), FOREIGN KEY(tradeId) REFERENCES trade_records(id) ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS index_trade_edit_history_tradeId ON trade_edit_history(tradeId)")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_trade_edit_history_tradeId_revision ON trade_edit_history(tradeId, revision)")
            }
        }

        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE trade_records ADD COLUMN accountProfileId TEXT")
                database.execSQL("ALTER TABLE trade_records ADD COLUMN instrumentProfileId TEXT")
                database.execSQL("CREATE INDEX index_trade_records_accountProfileId ON trade_records(accountProfileId)")
                database.execSQL("CREATE INDEX index_trade_records_instrumentProfileId ON trade_records(instrumentProfileId)")
                database.execSQL("CREATE TABLE trading_account_profiles (id TEXT NOT NULL, name TEXT NOT NULL, currencyCode TEXT NOT NULL, balance REAL, equity REAL, riskBasis TEXT, riskPercent REAL, provenance TEXT NOT NULL, confirmedAtEpochMillis INTEGER, archivedAtEpochMillis INTEGER, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX index_trading_account_profiles_archivedAtEpochMillis ON trading_account_profiles(archivedAtEpochMillis)")
                database.execSQL("CREATE INDEX index_trading_account_profiles_name ON trading_account_profiles(name)")
                database.execSQL("CREATE TABLE trading_instrument_profiles (id TEXT NOT NULL, symbol TEXT NOT NULL, contractSize REAL, tickSize REAL, tickValuePerLot REAL, tickValueCurrencyCode TEXT, minimumVolume REAL, maximumVolume REAL, volumeStep REAL, provenance TEXT NOT NULL, confirmedAtEpochMillis INTEGER, archivedAtEpochMillis INTEGER, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX index_trading_instrument_profiles_archivedAtEpochMillis ON trading_instrument_profiles(archivedAtEpochMillis)")
                database.execSQL("CREATE INDEX index_trading_instrument_profiles_symbol ON trading_instrument_profiles(symbol)")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE planner_tasks ADD COLUMN generatedFromTemplateId TEXT")
                database.execSQL("ALTER TABLE planner_tasks ADD COLUMN generatedFromTemplateVersion INTEGER")
                database.execSQL("ALTER TABLE planner_tasks ADD COLUMN generatedFingerprint TEXT")
                database.execSQL("CREATE TABLE planner_templates (id TEXT NOT NULL, name TEXT NOT NULL, description TEXT NOT NULL, version INTEGER NOT NULL, activitiesJson TEXT NOT NULL, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
                database.execSQL("CREATE INDEX index_planner_templates_updatedAtEpochMillis ON planner_templates(updatedAtEpochMillis)")
            }
        }
    }
}

object DatabaseFactory {
    @Volatile private var instance: TraderDatabase? = null
    fun get(context: Context): TraderDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(context.applicationContext, TraderDatabase::class.java, TraderDatabase.DATABASE_NAME)
            .addMigrations(TraderDatabase.MIGRATION_1_2, TraderDatabase.MIGRATION_2_3, TraderDatabase.MIGRATION_3_4, TraderDatabase.MIGRATION_4_5, TraderDatabase.MIGRATION_5_6, TraderDatabase.MIGRATION_6_7, TraderDatabase.MIGRATION_7_8, TraderDatabase.MIGRATION_8_9, TraderDatabase.MIGRATION_9_10, TraderDatabase.MIGRATION_10_11, TraderDatabase.MIGRATION_11_12, TraderDatabase.MIGRATION_12_13, TraderDatabase.MIGRATION_13_14, TraderDatabase.MIGRATION_14_15).build().also { instance = it }
    }
}
