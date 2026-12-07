package ir.trader.journal.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "planner_tasks", indices = [Index(value = ["scheduledDateEpochDay"]), Index(value = ["isEnabled"])])
data class PlannerTaskEntity(
    @PrimaryKey val id: String, val title: String, val description: String?, val category: String,
    val scheduledDateEpochDay: Long?, val startMinuteOfDay: Int?, val durationMinutes: Int?,
    val priority: Int, val repeatDaysMask: Int, val isEnabled: Boolean,
    val createdAtEpochMillis: Long, val updatedAtEpochMillis: Long,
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

@Entity(tableName = "trade_records", indices = [Index(value = ["openedAtEpochMillis"]), Index(value = ["symbol"])])
data class TradeRecordEntity(
    @PrimaryKey val id: String, val symbol: String, val direction: String, val entryPrice: Double,
    val stopLoss: Double?, val takeProfit: Double?, val exitPrice: Double?, val volume: Double?,
    val openedAtEpochMillis: Long, val closedAtEpochMillis: Long?, val profitLoss: Double?,
    val notes: String?, val createdAtEpochMillis: Long, val updatedAtEpochMillis: Long,
)

@Dao
interface PlannerTaskDao {
    @Query("SELECT * FROM planner_tasks ORDER BY priority DESC, title COLLATE NOCASE")
    fun observeAll(): Flow<List<PlannerTaskEntity>>
    @Query("SELECT * FROM daily_task_status WHERE dateEpochDay = :dateEpochDay")
    fun observeStatuses(dateEpochDay: Long): Flow<List<DailyTaskStatusEntity>>
    @Query("SELECT * FROM planner_tasks WHERE id = :taskId LIMIT 1")
    suspend fun getById(taskId: String): PlannerTaskEntity?
    @Upsert suspend fun upsertTask(task: PlannerTaskEntity)
    @Upsert suspend fun upsertStatus(status: DailyTaskStatusEntity)
    @Transaction
    suspend fun upsertStatusIfTaskExists(status: DailyTaskStatusEntity): Boolean {
        if (getById(status.taskId) == null) return false
        upsertStatus(status)
        return true
    }
    @Query("DELETE FROM planner_tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: String)
}

@Dao
interface SleepRecordDao {
    @Query("SELECT * FROM sleep_records ORDER BY wakeTimeEpochMillis DESC")
    fun observeAll(): Flow<List<SleepRecordEntity>>
    @Upsert suspend fun upsert(record: SleepRecordEntity)
    @Query("DELETE FROM sleep_records WHERE id = :recordId")
    suspend fun delete(recordId: String)
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE (:includeArchived = 1 OR isArchived = 0) ORDER BY createdAtEpochMillis DESC")
    fun observeHabits(includeArchived: Boolean): Flow<List<HabitEntity>>
    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY dateEpochDay DESC")
    fun observeLogs(habitId: String): Flow<List<HabitLogEntity>>
    @Query("SELECT * FROM habit_logs WHERE dateEpochDay = :dateEpochDay")
    fun observeLogsForDate(dateEpochDay: Long): Flow<List<HabitLogEntity>>
    @Upsert suspend fun upsertHabit(habit: HabitEntity)
    @Upsert suspend fun upsertLog(log: HabitLogEntity)
    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabit(habitId: String)
}

@Dao
interface TradeRecordDao {
    @Query("SELECT * FROM trade_records ORDER BY openedAtEpochMillis DESC")
    fun observeAll(): Flow<List<TradeRecordEntity>>
    @Upsert suspend fun upsert(trade: TradeRecordEntity)
    @Query("DELETE FROM trade_records WHERE id = :tradeId")
    suspend fun delete(tradeId: String)
}

@Database(
    entities = [PlannerTaskEntity::class, DailyTaskStatusEntity::class, SleepRecordEntity::class, HabitEntity::class, HabitLogEntity::class, TradeRecordEntity::class],
    version = TraderDatabase.SCHEMA_VERSION,
    exportSchema = true,
)
abstract class TraderDatabase : RoomDatabase() {
    abstract fun plannerTaskDao(): PlannerTaskDao
    abstract fun sleepRecordDao(): SleepRecordDao
    abstract fun habitDao(): HabitDao
    abstract fun tradeRecordDao(): TradeRecordDao
    companion object {
        const val SCHEMA_VERSION = 1
        const val DATABASE_NAME = "trader-journal.db"
    }
}

object DatabaseFactory {
    @Volatile private var instance: TraderDatabase? = null
    fun get(context: Context): TraderDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(context.applicationContext, TraderDatabase::class.java, TraderDatabase.DATABASE_NAME)
            .build().also { instance = it }
    }
}
