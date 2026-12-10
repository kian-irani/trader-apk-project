package ir.trader.journal.data

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import ir.trader.journal.data.local.TraderDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RoomMigrationTest {
    @Test
    fun migrationFromV1PreservesExistingRowsAndCreatesWellnessAndPersonalTables() {
        val context = RuntimeEnvironment.getApplication()
        val databaseFile = context.getDatabasePath(TEST_DATABASE)
        databaseFile.parentFile?.mkdirs()
        databaseFile.delete()

        val legacy = SQLiteDatabase.openOrCreateDatabase(databaseFile, null)
        legacy.execSQL("CREATE TABLE room_master_table (id INTEGER PRIMARY KEY, identity_hash TEXT)")
        legacy.execSQL("INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES (42, '60ecb257f4c786c5c30be115f9886da6')")
        legacy.execSQL("CREATE TABLE planner_tasks (id TEXT NOT NULL, title TEXT NOT NULL, description TEXT, category TEXT NOT NULL, scheduledDateEpochDay INTEGER, startMinuteOfDay INTEGER, durationMinutes INTEGER, priority INTEGER NOT NULL, repeatDaysMask INTEGER NOT NULL, isEnabled INTEGER NOT NULL, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
        legacy.execSQL("CREATE INDEX index_planner_tasks_scheduledDateEpochDay ON planner_tasks(scheduledDateEpochDay)")
        legacy.execSQL("CREATE INDEX index_planner_tasks_isEnabled ON planner_tasks(isEnabled)")
        legacy.execSQL("CREATE TABLE daily_task_status (taskId TEXT NOT NULL, dateEpochDay INTEGER NOT NULL, state TEXT NOT NULL, note TEXT, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(taskId, dateEpochDay), FOREIGN KEY(taskId) REFERENCES planner_tasks(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
        legacy.execSQL("CREATE INDEX index_daily_task_status_dateEpochDay ON daily_task_status(dateEpochDay)")
        legacy.execSQL("CREATE TABLE sleep_records (id TEXT NOT NULL, bedtimeEpochMillis INTEGER NOT NULL, wakeTimeEpochMillis INTEGER NOT NULL, quality INTEGER, note TEXT, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
        legacy.execSQL("CREATE INDEX index_sleep_records_wakeTimeEpochMillis ON sleep_records(wakeTimeEpochMillis)")
        legacy.execSQL("CREATE TABLE habits (id TEXT NOT NULL, title TEXT NOT NULL, description TEXT, unit TEXT NOT NULL, targetValue REAL NOT NULL, frequencyDaysMask INTEGER NOT NULL, isArchived INTEGER NOT NULL, createdAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
        legacy.execSQL("CREATE INDEX index_habits_isArchived ON habits(isArchived)")
        legacy.execSQL("CREATE TABLE habit_logs (habitId TEXT NOT NULL, dateEpochDay INTEGER NOT NULL, value REAL NOT NULL, note TEXT, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(habitId, dateEpochDay), FOREIGN KEY(habitId) REFERENCES habits(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
        legacy.execSQL("CREATE INDEX index_habit_logs_dateEpochDay ON habit_logs(dateEpochDay)")
        legacy.execSQL("CREATE TABLE trade_records (id TEXT NOT NULL, symbol TEXT NOT NULL, direction TEXT NOT NULL, entryPrice REAL NOT NULL, stopLoss REAL, takeProfit REAL, exitPrice REAL, volume REAL, openedAtEpochMillis INTEGER NOT NULL, closedAtEpochMillis INTEGER, profitLoss REAL, notes TEXT, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
        legacy.execSQL("CREATE INDEX index_trade_records_openedAtEpochMillis ON trade_records(openedAtEpochMillis)")
        legacy.execSQL("CREATE INDEX index_trade_records_symbol ON trade_records(symbol)")
        legacy.execSQL("INSERT INTO planner_tasks (id,title,description,category,scheduledDateEpochDay,startMinuteOfDay,durationMinutes,priority,repeatDaysMask,isEnabled,createdAtEpochMillis,updatedAtEpochMillis) VALUES ('task-v1','برنامه',NULL,'routine',20000,480,30,3,127,1,1,1)")
        legacy.execSQL("INSERT INTO daily_task_status (taskId,dateEpochDay,state,note,updatedAtEpochMillis) VALUES ('task-v1',20000,'DONE',NULL,2)")
        legacy.execSQL("INSERT INTO sleep_records (id,bedtimeEpochMillis,wakeTimeEpochMillis,quality,note,createdAtEpochMillis,updatedAtEpochMillis) VALUES ('sleep-v1',100000,900000,4,NULL,1,2)")
        legacy.execSQL("INSERT INTO habits (id,title,description,unit,targetValue,frequencyDaysMask,isArchived,createdAtEpochMillis) VALUES ('habit-v1','آب',NULL,'ml',2000.0,127,0,1)")
        legacy.execSQL("INSERT INTO habit_logs (habitId,dateEpochDay,value,note,updatedAtEpochMillis) VALUES ('habit-v1',20000,500.0,NULL,2)")
        legacy.execSQL("INSERT INTO trade_records (id,symbol,direction,entryPrice,stopLoss,takeProfit,exitPrice,volume,openedAtEpochMillis,closedAtEpochMillis,profitLoss,notes,createdAtEpochMillis,updatedAtEpochMillis) VALUES ('trade-v1','XAUUSD','BUY',2000.0,1990.0,2020.0,NULL,0.1,100000,NULL,NULL,NULL,1,2)")
        legacy.execSQL("PRAGMA user_version = 1")
        legacy.close()

        val room = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE)
            .addMigrations(TraderDatabase.MIGRATION_1_2, TraderDatabase.MIGRATION_2_3, TraderDatabase.MIGRATION_3_4, TraderDatabase.MIGRATION_4_5, TraderDatabase.MIGRATION_5_6, TraderDatabase.MIGRATION_6_7, TraderDatabase.MIGRATION_7_8)
            .allowMainThreadQueries()
            .build()
        try {
            val migrated = room.openHelper.writableDatabase
            assertEquals(1, migrated.query("SELECT id FROM planner_tasks WHERE id='task-v1'").use { it.count })
            assertEquals(1, migrated.query("SELECT taskId FROM daily_task_status WHERE taskId='task-v1'").use { it.count })
            assertEquals(1, migrated.query("SELECT id FROM sleep_records WHERE id='sleep-v1'").use { it.count })
            migrated.query("SELECT sourceRecordId, sourceProviderPackageName, sourceStartZoneOffsetSeconds, sourceEndZoneOffsetSeconds FROM sleep_records WHERE id='sleep-v1'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
                assertTrue(cursor.isNull(1))
                assertTrue(cursor.isNull(2))
                assertTrue(cursor.isNull(3))
            }
            assertEquals(1, migrated.query("SELECT id FROM habits WHERE id='habit-v1'").use { it.count })
            assertEquals(1, migrated.query("SELECT habitId FROM habit_logs WHERE habitId='habit-v1'").use { it.count })
            assertEquals(1, migrated.query("SELECT id FROM trade_records WHERE id='trade-v1'").use { it.count })
            migrated.query("SELECT accountAlias, profitCurrencyCode, mt5AccountTicket FROM trade_records WHERE id='trade-v1'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
                assertTrue(cursor.isNull(1))
                assertTrue(cursor.isNull(2))
            }
            assertEquals(8, migrated.query("PRAGMA user_version").use { cursor -> cursor.moveToFirst(); cursor.getInt(0) })
            val tables = migrated.query("SELECT name FROM sqlite_master WHERE type='table'").use { cursor ->
                buildSet {
                    while (cursor.moveToNext()) add(cursor.getString(0))
                }
            }
            assertTrue(tables.containsAll(setOf(
                "workout_plans", "workout_sessions", "exercise_sets",
                "hydration_entries", "nutrition_entries", "focus_sessions",
                "calendar_events", "finance_transactions", "mt5_notification_inbox",
            )))
        } finally {
            room.close()
            context.deleteDatabase(TEST_DATABASE)
        }
    }


    @Test
    fun migrationV7ToV8PreservesExistingInboxPriceAndAllowsNullMarketPrice() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(TEST_DATABASE_V7)
        val legacy = Room.databaseBuilder(context, Mt5V7MigrationTestDatabase::class.java, TEST_DATABASE_V7)
            .allowMainThreadQueries()
            .build()
        try {
            legacy.inboxDao().insert(
                Mt5V7InboxEntity(
                    id = "legacy-order",
                    deduplicationKey = "legacy-digest",
                    accountTicket = "111111",
                    eventKind = "ORDER",
                    referenceTicket = "900001",
                    side = "BUY",
                    volume = 0.02,
                    symbol = "BTCUSD",
                    price = 43042.03,
                    stopLoss = 43877.70,
                    takeProfit = 41452.12,
                    profit = null,
                    profitCurrency = null,
                    postedAtEpochMillis = 100L,
                    capturedAtEpochMillis = 110L,
                    reviewState = "PENDING",
                ),
            )

            val database = legacy.openHelper.writableDatabase
            TraderDatabase.MIGRATION_7_8.migrate(database)
            database.query("SELECT price FROM mt5_notification_inbox WHERE id='legacy-order'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(43042.03, cursor.getDouble(0), 0.000001)
            }
            var priceIsNullable = false
            database.query("PRAGMA table_info(mt5_notification_inbox)").use { cursor ->
                while (cursor.moveToNext()) {
                    if (cursor.getString(1) == "price") priceIsNullable = cursor.getInt(3) == 0
                }
            }
            assertTrue(priceIsNullable)
            database.execSQL(
                "INSERT INTO mt5_notification_inbox (id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState) VALUES ('market-order', 'market-digest', '111111', 'ORDER', '900002', 'SELL', 0.02, 'BTCUSD', NULL, NULL, NULL, NULL, NULL, 120, 130, 'PENDING')",
            )
            database.query("SELECT price FROM mt5_notification_inbox WHERE id='market-order'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
            }
        } finally {
            legacy.close()
            context.deleteDatabase(TEST_DATABASE_V7)
        }
    }

    private companion object {
        const val TEST_DATABASE = "trader-migration-v1-v8"
        const val TEST_DATABASE_V7 = "trader-migration-v7-v8"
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
data class Mt5V7InboxEntity(
    @PrimaryKey val id: String,
    val deduplicationKey: String,
    val accountTicket: String,
    val eventKind: String,
    val referenceTicket: String,
    val side: String,
    val volume: Double,
    val symbol: String,
    val price: Double,
    val stopLoss: Double?,
    val takeProfit: Double?,
    val profit: Double?,
    val profitCurrency: String?,
    val postedAtEpochMillis: Long,
    val capturedAtEpochMillis: Long,
    val reviewState: String,
)

@Dao
interface Mt5V7InboxDao {
    @Insert
    fun insert(event: Mt5V7InboxEntity)
}

@Database(entities = [Mt5V7InboxEntity::class], version = 7, exportSchema = false)
abstract class Mt5V7MigrationTestDatabase : androidx.room.RoomDatabase() {
    abstract fun inboxDao(): Mt5V7InboxDao
}
