package ir.trader.journal.data

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import org.json.JSONObject
import java.io.File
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
            .addMigrations(TraderDatabase.MIGRATION_1_2, TraderDatabase.MIGRATION_2_3, TraderDatabase.MIGRATION_3_4, TraderDatabase.MIGRATION_4_5, TraderDatabase.MIGRATION_5_6, TraderDatabase.MIGRATION_6_7, TraderDatabase.MIGRATION_7_8, TraderDatabase.MIGRATION_8_9, TraderDatabase.MIGRATION_9_10)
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
            assertEquals(10, migrated.query("PRAGMA user_version").use { cursor -> cursor.moveToFirst(); cursor.getInt(0) })
            migrated.query("SELECT generatedFromTemplateId, generatedFromTemplateVersion, generatedFingerprint FROM planner_tasks WHERE id='task-v1'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
                assertTrue(cursor.isNull(1))
                assertTrue(cursor.isNull(2))
            }
            val tables = migrated.query("SELECT name FROM sqlite_master WHERE type='table'").use { cursor ->
                buildSet {
                    while (cursor.moveToNext()) add(cursor.getString(0))
                }
            }
            assertTrue(tables.containsAll(setOf(
                "workout_plans", "workout_sessions", "exercise_sets",
                "hydration_entries", "nutrition_entries", "focus_sessions",
                "calendar_events", "finance_transactions", "mt5_notification_inbox", "planner_templates", "trade_setups",
            )))
        } finally {
            room.close()
            context.deleteDatabase(TEST_DATABASE)
        }
    }


    @Test
    fun migrationV8ToV10PreservesPlannerTasksAndCreatesTemplateCatalog() {
        val context = RuntimeEnvironment.getApplication()
        val databaseFile = context.getDatabasePath(TEST_DATABASE_V8)
        databaseFile.parentFile?.mkdirs()
        context.deleteDatabase(TEST_DATABASE_V8)

        val legacy = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE_V8)
            .allowMainThreadQueries()
            .build()
        legacy.openHelper.writableDatabase.execSQL("DROP TABLE IF EXISTS planner_templates")
        legacy.openHelper.writableDatabase.execSQL("DROP INDEX IF EXISTS index_planner_templates_updatedAtEpochMillis")
        rewindTradeJournalToV9(legacy.openHelper.writableDatabase)
        legacy.openHelper.writableDatabase.execSQL("CREATE TABLE planner_tasks_v8 (id TEXT NOT NULL, title TEXT NOT NULL, description TEXT, category TEXT NOT NULL, scheduledDateEpochDay INTEGER, startMinuteOfDay INTEGER, durationMinutes INTEGER, priority INTEGER NOT NULL, repeatDaysMask INTEGER NOT NULL, isEnabled INTEGER NOT NULL, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
        legacy.openHelper.writableDatabase.execSQL("INSERT INTO planner_tasks_v8 VALUES ('kept-v8','Existing planner item','note','routine',21000,480,30,3,127,1,10,11)")
        legacy.openHelper.writableDatabase.execSQL("DROP TABLE planner_tasks")
        legacy.openHelper.writableDatabase.execSQL("ALTER TABLE planner_tasks_v8 RENAME TO planner_tasks")
        legacy.openHelper.writableDatabase.execSQL("CREATE INDEX index_planner_tasks_scheduledDateEpochDay ON planner_tasks(scheduledDateEpochDay)")
        legacy.openHelper.writableDatabase.execSQL("CREATE INDEX index_planner_tasks_isEnabled ON planner_tasks(isEnabled)")
        legacy.openHelper.writableDatabase.execSQL("PRAGMA user_version = 8")
        legacy.close()

        val migrated = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE_V8)
            .addMigrations(TraderDatabase.MIGRATION_8_9, TraderDatabase.MIGRATION_9_10)
            .allowMainThreadQueries()
            .build()
        try {
            val database = migrated.openHelper.writableDatabase
            database.query("SELECT title, description, scheduledDateEpochDay, generatedFromTemplateId, generatedFromTemplateVersion, generatedFingerprint FROM planner_tasks WHERE id='kept-v8'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Existing planner item", cursor.getString(0))
                assertEquals("note", cursor.getString(1))
                assertEquals(21000L, cursor.getLong(2))
                assertTrue(cursor.isNull(3))
                assertTrue(cursor.isNull(4))
                assertTrue(cursor.isNull(5))
            }
            database.query("SELECT COUNT(*) FROM planner_templates").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
            }
            assertEquals(10, database.query("PRAGMA user_version").use { cursor -> cursor.moveToFirst(); cursor.getInt(0) })
        } finally {
            migrated.close()
            context.deleteDatabase(TEST_DATABASE_V8)
        }
    }

    @Test
    fun migrationV7ToV8PreservesExistingInboxPriceAndAllowsNullMarketPrice() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(TEST_DATABASE_V7)
        val legacy = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE_V7)
            .allowMainThreadQueries()
            .build()
        val legacyDatabase = legacy.openHelper.writableDatabase
        // The helper database is created at the current schema version. Rewind only the P2-A
        // schema additions so this fixture accurately represents the v7 planner/inbox shape.
        legacyDatabase.execSQL("DROP TABLE IF EXISTS planner_templates")
        legacyDatabase.execSQL("DROP INDEX IF EXISTS index_planner_templates_updatedAtEpochMillis")
        rewindTradeJournalToV9(legacyDatabase)
        legacyDatabase.execSQL("CREATE TABLE planner_tasks_v8 (id TEXT NOT NULL, title TEXT NOT NULL, description TEXT, category TEXT NOT NULL, scheduledDateEpochDay INTEGER, startMinuteOfDay INTEGER, durationMinutes INTEGER, priority INTEGER NOT NULL, repeatDaysMask INTEGER NOT NULL, isEnabled INTEGER NOT NULL, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(id))")
        legacyDatabase.execSQL("INSERT INTO planner_tasks_v8 (id, title, description, category, scheduledDateEpochDay, startMinuteOfDay, durationMinutes, priority, repeatDaysMask, isEnabled, createdAtEpochMillis, updatedAtEpochMillis) SELECT id, title, description, category, scheduledDateEpochDay, startMinuteOfDay, durationMinutes, priority, repeatDaysMask, isEnabled, createdAtEpochMillis, updatedAtEpochMillis FROM planner_tasks")
        legacyDatabase.execSQL("DROP TABLE planner_tasks")
        legacyDatabase.execSQL("ALTER TABLE planner_tasks_v8 RENAME TO planner_tasks")
        legacyDatabase.execSQL("CREATE INDEX index_planner_tasks_scheduledDateEpochDay ON planner_tasks(scheduledDateEpochDay)")
        legacyDatabase.execSQL("CREATE INDEX index_planner_tasks_isEnabled ON planner_tasks(isEnabled)")
        legacyDatabase.execSQL("DROP TABLE IF EXISTS mt5_notification_inbox")
        legacyDatabase.execSQL("CREATE TABLE mt5_notification_inbox (id TEXT NOT NULL, deduplicationKey TEXT NOT NULL, accountTicket TEXT NOT NULL, eventKind TEXT NOT NULL, referenceTicket TEXT NOT NULL, side TEXT NOT NULL, volume REAL NOT NULL, symbol TEXT NOT NULL, price REAL NOT NULL, stopLoss REAL, takeProfit REAL, profit REAL, profitCurrency TEXT, postedAtEpochMillis INTEGER NOT NULL, capturedAtEpochMillis INTEGER NOT NULL, reviewState TEXT NOT NULL, PRIMARY KEY(id))")
        legacyDatabase.execSQL("CREATE UNIQUE INDEX index_mt5_notification_inbox_deduplicationKey ON mt5_notification_inbox(deduplicationKey)")
        legacyDatabase.execSQL("CREATE INDEX index_mt5_notification_inbox_postedAtEpochMillis ON mt5_notification_inbox(postedAtEpochMillis)")
        legacyDatabase.execSQL("CREATE INDEX index_mt5_notification_inbox_reviewState ON mt5_notification_inbox(reviewState)")
        legacyDatabase.execSQL("INSERT INTO mt5_notification_inbox (id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState) VALUES ('legacy-order', 'legacy-digest', '111111', 'ORDER', '900001', 'BUY', 0.02, 'BTCUSD', 43042.03, 43877.70, 41452.12, NULL, NULL, 100, 110, 'PENDING')")
        legacyDatabase.execSQL("PRAGMA user_version = 7")
        legacy.close()

        val migrated = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE_V7)
            .addMigrations(TraderDatabase.MIGRATION_7_8, TraderDatabase.MIGRATION_8_9, TraderDatabase.MIGRATION_9_10)
            .allowMainThreadQueries()
            .build()
        try {
            val database = migrated.openHelper.writableDatabase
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
            assertEquals(10, database.query("PRAGMA user_version").use { cursor -> cursor.moveToFirst(); cursor.getInt(0) })
            database.execSQL(
                "INSERT INTO mt5_notification_inbox (id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState) VALUES ('market-order', 'market-digest', '111111', 'ORDER', '900002', 'SELL', 0.02, 'BTCUSD', NULL, NULL, NULL, NULL, NULL, 120, 130, 'PENDING')",
            )
            database.query("SELECT price FROM mt5_notification_inbox WHERE id='market-order'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
            }
        } finally {
            migrated.close()
            context.deleteDatabase(TEST_DATABASE_V7)
        }
    }


    @Test
    fun migrationV9ToV10PreservesTradeRowsAndAddsNullablePlaybookFields() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(TEST_DATABASE_V9)
        val legacy = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE_V9)
            .allowMainThreadQueries()
            .build()
        val database = legacy.openHelper.writableDatabase
        rewindTradeJournalToV9(database)
        database.execSQL(
            "INSERT INTO trade_records (id, symbol, direction, entryPrice, stopLoss, takeProfit, exitPrice, volume, openedAtEpochMillis, closedAtEpochMillis, profitLoss, notes, createdAtEpochMillis, updatedAtEpochMillis, accountAlias, profitCurrencyCode, mt5AccountTicket) VALUES ('kept-v9', 'XAUUSD', 'BUY', 2000.0, 1990.0, 2020.0, 2010.0, 0.1, 100000, 110000, 10.0, 'legacy notes', 1, 2, 'Manual', 'USD', '123456')",
        )
        database.execSQL("PRAGMA user_version = 9")
        legacy.close()

        val migrated = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE_V9)
            .addMigrations(TraderDatabase.MIGRATION_9_10)
            .allowMainThreadQueries()
            .build()
        try {
            val current = migrated.openHelper.writableDatabase
            current.query(
                "SELECT symbol, direction, entryPrice, stopLoss, takeProfit, exitPrice, profitLoss, notes, accountAlias, profitCurrencyCode, mt5AccountTicket, setupId, setupRuleTitlesJson, setupChecklistJson, emotionBefore, emotionAfter, mistakeTagsJson, planAdherence FROM trade_records WHERE id='kept-v9'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("XAUUSD", cursor.getString(0))
                assertEquals("BUY", cursor.getString(1))
                assertEquals(2000.0, cursor.getDouble(2), 0.000001)
                assertEquals(1990.0, cursor.getDouble(3), 0.000001)
                assertEquals(2020.0, cursor.getDouble(4), 0.000001)
                assertEquals(2010.0, cursor.getDouble(5), 0.000001)
                assertEquals(10.0, cursor.getDouble(6), 0.000001)
                assertEquals("legacy notes", cursor.getString(7))
                assertEquals("Manual", cursor.getString(8))
                assertEquals("USD", cursor.getString(9))
                assertEquals("123456", cursor.getString(10))
                for (column in 11..17) assertTrue(cursor.isNull(column))
            }
            current.query("SELECT COUNT(*) FROM trade_setups").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
            }
            assertEquals(10, current.query("PRAGMA user_version").use { cursor -> cursor.moveToFirst(); cursor.getInt(0) })
        } finally {
            migrated.close()
            context.deleteDatabase(TEST_DATABASE_V9)
        }
    }

    @Test
    fun migrationFromExportedV7SchemaPreservesEveryInboxFieldAndMakesPriceNullable() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(TEST_DATABASE_V7_SCHEMA_FIXTURE)
        val databaseFile = context.getDatabasePath(TEST_DATABASE_V7_SCHEMA_FIXTURE)
        databaseFile.parentFile?.mkdirs()

        val legacy = SQLiteDatabase.openOrCreateDatabase(databaseFile, null)
        createDatabaseFromSchemaFixture(legacy, 7)
        legacy.execSQL(
            "INSERT INTO mt5_notification_inbox (id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            arrayOf<Any?>(
                "legacy-v7-event",
                "legacy-v7-digest",
                "7654321",
                "DEAL",
                "900001",
                "BUY",
                0.25,
                "XAUUSD",
                43042.03,
                43000.0,
                43100.0,
                10.75,
                "USD",
                1_700_000_000_000L,
                1_700_000_000_500L,
                "PENDING",
            ),
        )
        legacy.close()

        val migrated = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE_V7_SCHEMA_FIXTURE)
            .addMigrations(
                TraderDatabase.MIGRATION_1_2,
                TraderDatabase.MIGRATION_2_3,
                TraderDatabase.MIGRATION_3_4,
                TraderDatabase.MIGRATION_4_5,
                TraderDatabase.MIGRATION_5_6,
                TraderDatabase.MIGRATION_6_7,
                TraderDatabase.MIGRATION_7_8,
                TraderDatabase.MIGRATION_8_9,
                TraderDatabase.MIGRATION_9_10,
            )
            .allowMainThreadQueries()
            .build()
        try {
            val database = migrated.openHelper.writableDatabase
            database.query(
                "SELECT id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState FROM mt5_notification_inbox WHERE id='legacy-v7-event'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("legacy-v7-event", cursor.getString(0))
                assertEquals("legacy-v7-digest", cursor.getString(1))
                assertEquals("7654321", cursor.getString(2))
                assertEquals("DEAL", cursor.getString(3))
                assertEquals("900001", cursor.getString(4))
                assertEquals("BUY", cursor.getString(5))
                assertEquals(0.25, cursor.getDouble(6), 0.000001)
                assertEquals("XAUUSD", cursor.getString(7))
                assertEquals(43042.03, cursor.getDouble(8), 0.000001)
                assertEquals(43000.0, cursor.getDouble(9), 0.000001)
                assertEquals(43100.0, cursor.getDouble(10), 0.000001)
                assertEquals(10.75, cursor.getDouble(11), 0.000001)
                assertEquals("USD", cursor.getString(12))
                assertEquals(1_700_000_000_000L, cursor.getLong(13))
                assertEquals(1_700_000_000_500L, cursor.getLong(14))
                assertEquals("PENDING", cursor.getString(15))
            }

            var priceIsNullable = false
            database.query("PRAGMA table_info(mt5_notification_inbox)").use { cursor ->
                while (cursor.moveToNext()) {
                    if (cursor.getString(1) == "price") priceIsNullable = cursor.getInt(3) == 0
                }
            }
            assertTrue(priceIsNullable)

            database.execSQL(
                "INSERT INTO mt5_notification_inbox (id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState) VALUES ('legacy-market-order', 'legacy-market-digest', '7654321', 'ORDER', '900002', 'SELL', 0.02, 'BTCUSD', NULL, NULL, NULL, NULL, NULL, 1_700_000_001_000, 1_700_000_001_500, 'PENDING')",
            )
            database.query("SELECT price FROM mt5_notification_inbox WHERE id='legacy-market-order'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
            }
            assertEquals(10, database.query("PRAGMA user_version").use { cursor -> cursor.moveToFirst(); cursor.getInt(0) })
        } finally {
            migrated.close()
            context.deleteDatabase(TEST_DATABASE_V7_SCHEMA_FIXTURE)
        }
    }

    private fun createDatabaseFromSchemaFixture(database: SQLiteDatabase, version: Int) {
        val schemaRelativePath = "ir.trader.journal.data.local.TraderDatabase/$version.json"
        val fixture = sequenceOf(
            File("schemas/$schemaRelativePath"),
            File("app/schemas/$schemaRelativePath"),
        ).firstOrNull { it.isFile } ?: error("Missing exported Room schema fixture: $schemaRelativePath")
        val schema = JSONObject(fixture.readText()).getJSONObject("database")
        val entities = schema.getJSONArray("entities")
        val tableToken = 96.toChar() + "\${'
        database.execSQL("DROP INDEX IF EXISTS index_trade_records_setupId")
        database.execSQL(
            "CREATE TABLE trade_records_v9 (id TEXT NOT NULL, symbol TEXT NOT NULL, direction TEXT NOT NULL, entryPrice REAL NOT NULL, stopLoss REAL, takeProfit REAL, exitPrice REAL, volume REAL, openedAtEpochMillis INTEGER NOT NULL, closedAtEpochMillis INTEGER, profitLoss REAL, notes TEXT, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, accountAlias TEXT, profitCurrencyCode TEXT, mt5AccountTicket TEXT, PRIMARY KEY(id))",
        )
        database.execSQL(
            "INSERT INTO trade_records_v9 (id, symbol, direction, entryPrice, stopLoss, takeProfit, exitPrice, volume, openedAtEpochMillis, closedAtEpochMillis, profitLoss, notes, createdAtEpochMillis, updatedAtEpochMillis, accountAlias, profitCurrencyCode, mt5AccountTicket) SELECT id, symbol, direction, entryPrice, stopLoss, takeProfit, exitPrice, volume, openedAtEpochMillis, closedAtEpochMillis, profitLoss, notes, createdAtEpochMillis, updatedAtEpochMillis, accountAlias, profitCurrencyCode, mt5AccountTicket FROM trade_records",
        )
        database.execSQL("DROP TABLE trade_records")
        database.execSQL("ALTER TABLE trade_records_v9 RENAME TO trade_records")
        database.execSQL("CREATE INDEX index_trade_records_openedAtEpochMillis ON trade_records(openedAtEpochMillis)")
        database.execSQL("CREATE INDEX index_trade_records_symbol ON trade_records(symbol)")
        database.execSQL("DROP INDEX IF EXISTS index_trade_setups_isArchived")
        database.execSQL("DROP TABLE IF EXISTS trade_setups")
    }

    private companion object {
        const val TEST_DATABASE = "trader-migration-v1-v8"
        const val TEST_DATABASE_V7 = "trader-migration-v7-v8"
        const val TEST_DATABASE_V7_SCHEMA_FIXTURE = "trader-migration-v7-schema-fixture"
        const val TEST_DATABASE_V8 = "trader-migration-v8-v9"
        const val TEST_DATABASE_V9 = "trader-migration-v9-v10"
    }
}

}{TABLE_NAME}" + 96.toChar()

        for (index in 0 until entities.length()) {
            val entity = entities.getJSONObject(index)
            val tableName = entity.getString("tableName")
            val escapedTableName = 96.toChar() + tableName + 96.toChar()
            database.execSQL(entity.getString("createSql").replace(tableToken, escapedTableName))
        }
        for (index in 0 until entities.length()) {
            val entity = entities.getJSONObject(index)
            val tableName = entity.getString("tableName")
            val indices = entity.optJSONArray("indices") ?: continue
            val escapedTableName = 96.toChar() + tableName + 96.toChar()
            for (indexInTable in 0 until indices.length()) {
                val createIndexSql = indices.getJSONObject(indexInTable).getString("createSql")
                database.execSQL(createIndexSql.replace(tableToken, escapedTableName))
            }
        }
        val setupQueries = schema.optJSONArray("setupQueries")
        if (setupQueries != null) {
            for (index in 0 until setupQueries.length()) {
                database.execSQL(setupQueries.getString(index))
            }
        }
        database.execSQL("PRAGMA user_version = $version")
    }

    private fun rewindTradeJournalToV9(database: SupportSQLiteDatabase) {
        database.execSQL("DROP INDEX IF EXISTS index_trade_records_setupId")
        database.execSQL(
            "CREATE TABLE trade_records_v9 (id TEXT NOT NULL, symbol TEXT NOT NULL, direction TEXT NOT NULL, entryPrice REAL NOT NULL, stopLoss REAL, takeProfit REAL, exitPrice REAL, volume REAL, openedAtEpochMillis INTEGER NOT NULL, closedAtEpochMillis INTEGER, profitLoss REAL, notes TEXT, createdAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, accountAlias TEXT, profitCurrencyCode TEXT, mt5AccountTicket TEXT, PRIMARY KEY(id))",
        )
        database.execSQL(
            "INSERT INTO trade_records_v9 (id, symbol, direction, entryPrice, stopLoss, takeProfit, exitPrice, volume, openedAtEpochMillis, closedAtEpochMillis, profitLoss, notes, createdAtEpochMillis, updatedAtEpochMillis, accountAlias, profitCurrencyCode, mt5AccountTicket) SELECT id, symbol, direction, entryPrice, stopLoss, takeProfit, exitPrice, volume, openedAtEpochMillis, closedAtEpochMillis, profitLoss, notes, createdAtEpochMillis, updatedAtEpochMillis, accountAlias, profitCurrencyCode, mt5AccountTicket FROM trade_records",
        )
        database.execSQL("DROP TABLE trade_records")
        database.execSQL("ALTER TABLE trade_records_v9 RENAME TO trade_records")
        database.execSQL("CREATE INDEX index_trade_records_openedAtEpochMillis ON trade_records(openedAtEpochMillis)")
        database.execSQL("CREATE INDEX index_trade_records_symbol ON trade_records(symbol)")
        database.execSQL("DROP INDEX IF EXISTS index_trade_setups_isArchived")
        database.execSQL("DROP TABLE IF EXISTS trade_setups")
    }

    private companion object {
        const val TEST_DATABASE = "trader-migration-v1-v8"
        const val TEST_DATABASE_V7 = "trader-migration-v7-v8"
        const val TEST_DATABASE_V8 = "trader-migration-v8-v9"
        const val TEST_DATABASE_V9 = "trader-migration-v9-v10"
    }
}

