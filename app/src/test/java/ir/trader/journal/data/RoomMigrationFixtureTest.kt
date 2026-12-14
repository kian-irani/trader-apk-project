package ir.trader.journal.data

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import ir.trader.journal.data.local.Mt5TradeIdentityEntity
import ir.trader.journal.data.local.TradingAccountProfileEntity
import ir.trader.journal.data.local.TradingInstrumentProfileEntity
import ir.trader.journal.data.local.TraderDatabase
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RoomMigrationFixtureTest {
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
                TraderDatabase.MIGRATION_10_11,
                TraderDatabase.MIGRATION_11_12,
                TraderDatabase.MIGRATION_12_13,
                TraderDatabase.MIGRATION_13_14,
                TraderDatabase.MIGRATION_14_15,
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
                "INSERT INTO mt5_notification_inbox (id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState) VALUES ('legacy-market-order', 'legacy-market-digest', '7654321', 'ORDER', '900002', 'SELL', 0.02, 'BTCUSD', NULL, NULL, NULL, NULL, NULL, 1700000001000, 1700000001500, 'PENDING')",
            )
            database.query("SELECT price FROM mt5_notification_inbox WHERE id='legacy-market-order'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
            }
            assertEquals(15, database.query("PRAGMA user_version").use { cursor -> cursor.moveToFirst(); cursor.getInt(0) })
        } finally {
            migrated.close()
            context.deleteDatabase(TEST_DATABASE_V7_SCHEMA_FIXTURE)
        }
    }

    @Test
    fun migrationFromExportedV8SchemaPreservesPlannerAndMt5RowsAndAddsTemplateCatalog() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(TEST_DATABASE_V8_SCHEMA_FIXTURE)
        val databaseFile = context.getDatabasePath(TEST_DATABASE_V8_SCHEMA_FIXTURE)
        databaseFile.parentFile?.mkdirs()

        val legacy = SQLiteDatabase.openOrCreateDatabase(databaseFile, null)
        createDatabaseFromSchemaFixture(legacy, 8)
        legacy.execSQL(
            "INSERT INTO planner_tasks (id, title, description, category, scheduledDateEpochDay, startMinuteOfDay, durationMinutes, priority, repeatDaysMask, isEnabled, createdAtEpochMillis, updatedAtEpochMillis) VALUES ('legacy-v8-task', 'جلسه برنامه‌ریزی', NULL, 'routine', 21000, 540, 45, 3, 127, 1, 100, 200)",
        )
        legacy.execSQL(
            "INSERT INTO mt5_notification_inbox (id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState) VALUES ('legacy-v8-event', 'legacy-v8-digest', '8765432', 'DEAL', '900008', 'SELL', 0.15, 'EURUSD', NULL, 1.095, 1.08, 12.5, 'USD', 1700000100000, 1700000100500, 'PENDING')",
        )
        legacy.close()

        val migrated = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE_V8_SCHEMA_FIXTURE)
            .addMigrations(TraderDatabase.MIGRATION_8_9, TraderDatabase.MIGRATION_9_10, TraderDatabase.MIGRATION_10_11, TraderDatabase.MIGRATION_11_12, TraderDatabase.MIGRATION_12_13,
                TraderDatabase.MIGRATION_13_14, TraderDatabase.MIGRATION_14_15)
            .allowMainThreadQueries()
            .build()
        try {
            val database = migrated.openHelper.writableDatabase
            database.query(
                "SELECT title, description, category, scheduledDateEpochDay, startMinuteOfDay, durationMinutes, priority, repeatDaysMask, isEnabled, createdAtEpochMillis, updatedAtEpochMillis, generatedFromTemplateId, generatedFromTemplateVersion, generatedFingerprint FROM planner_tasks WHERE id='legacy-v8-task'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("جلسه برنامه‌ریزی", cursor.getString(0))
                assertTrue(cursor.isNull(1))
                assertEquals("routine", cursor.getString(2))
                assertEquals(21000L, cursor.getLong(3))
                assertEquals(540, cursor.getInt(4))
                assertEquals(45, cursor.getInt(5))
                assertEquals(3, cursor.getInt(6))
                assertEquals(127, cursor.getInt(7))
                assertEquals(1, cursor.getInt(8))
                assertEquals(100L, cursor.getLong(9))
                assertEquals(200L, cursor.getLong(10))
                assertTrue(cursor.isNull(11))
                assertTrue(cursor.isNull(12))
                assertTrue(cursor.isNull(13))
            }
            database.query(
                "SELECT deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState FROM mt5_notification_inbox WHERE id='legacy-v8-event'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("legacy-v8-digest", cursor.getString(0))
                assertEquals("8765432", cursor.getString(1))
                assertEquals("DEAL", cursor.getString(2))
                assertEquals("900008", cursor.getString(3))
                assertEquals("SELL", cursor.getString(4))
                assertEquals(0.15, cursor.getDouble(5), 0.000001)
                assertEquals("EURUSD", cursor.getString(6))
                assertTrue(cursor.isNull(7))
                assertEquals(1.095, cursor.getDouble(8), 0.000001)
                assertEquals(1.08, cursor.getDouble(9), 0.000001)
                assertEquals(12.5, cursor.getDouble(10), 0.000001)
                assertEquals("USD", cursor.getString(11))
                assertEquals(1_700_000_100_000L, cursor.getLong(12))
                assertEquals(1_700_000_100_500L, cursor.getLong(13))
                assertEquals("PENDING", cursor.getString(14))
            }
            database.query("SELECT COUNT(*) FROM planner_templates").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
            }
            assertEquals(15, database.query("PRAGMA user_version").use { cursor -> cursor.moveToFirst(); cursor.getInt(0) })
        } finally {
            migrated.close()
            context.deleteDatabase(TEST_DATABASE_V8_SCHEMA_FIXTURE)
        }
    }

    @Test
    fun migrationFromExportedV10SchemaPreservesTradesAndCreatesGoalsAndPhotoTables() {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(TEST_DATABASE_V10_SCHEMA_FIXTURE)
        val databaseFile = context.getDatabasePath(TEST_DATABASE_V10_SCHEMA_FIXTURE)
        databaseFile.parentFile?.mkdirs()

        val legacy = SQLiteDatabase.openOrCreateDatabase(databaseFile, null)
        createDatabaseFromSchemaFixture(legacy, 10)
        legacy.execSQL(
            "INSERT INTO trade_records (id, symbol, direction, entryPrice, openedAtEpochMillis, createdAtEpochMillis, updatedAtEpochMillis) VALUES ('trade-v10', 'XAUUSD', 'BUY', 2000.0, 1000, 1000, 1000)",
        )
        legacy.close()

        val migratedRoom = Room.databaseBuilder(context, TraderDatabase::class.java, TEST_DATABASE_V10_SCHEMA_FIXTURE)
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
                TraderDatabase.MIGRATION_10_11,
                TraderDatabase.MIGRATION_11_12,
                TraderDatabase.MIGRATION_12_13,
                TraderDatabase.MIGRATION_13_14,
                TraderDatabase.MIGRATION_14_15,
            )
            .allowMainThreadQueries()
            .build()
        try {
            val migrated = migratedRoom.openHelper.writableDatabase
            migrated.query("SELECT id, symbol FROM trade_records WHERE id = 'trade-v10'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("trade-v10", cursor.getString(0))
                assertEquals("XAUUSD", cursor.getString(1))
            }
            assertEquals(1, migrated.query(
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'trade_attachments'",
            ).use { it.count })
            assertEquals(1, migrated.query(
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'trading_period_goals'",
            ).use { it.count })
            migrated.query("PRAGMA index_list(trade_attachments)").use { cursor ->
                val names = buildSet {
                    while (cursor.moveToNext()) add(cursor.getString(1))
                }
                assertTrue(names.contains("index_trade_attachments_tradeId"))
                assertTrue(names.contains("index_trade_attachments_tradeId_createdAtEpochMillis"))
            }
            assertEquals(15, migrated.query("PRAGMA user_version").use { cursor ->
                cursor.moveToFirst()
                cursor.getInt(0)
            })
        } finally {
            migratedRoom.close()
            context.deleteDatabase(TEST_DATABASE_V10_SCHEMA_FIXTURE)
        }
    }

    @Test
    fun migrationFromExportedV12SchemaPreservesInboxAndAddsMt5IdentityAndAuditColumns() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(TEST_DATABASE_V12_SCHEMA_FIXTURE)
        val databaseFile = context.getDatabasePath(TEST_DATABASE_V12_SCHEMA_FIXTURE)
        databaseFile.parentFile?.mkdirs()

        val legacy = SQLiteDatabase.openOrCreateDatabase(databaseFile, null)
        createDatabaseFromSchemaFixture(legacy, 12)
        legacy.execSQL(
            "INSERT INTO trade_records (id, symbol, direction, entryPrice, volume, openedAtEpochMillis, createdAtEpochMillis, updatedAtEpochMillis) VALUES ('trade-v12', 'XAUUSD', 'BUY', 2000.0, 0.1, 1000, 1000, 1000)",
        )
        legacy.execSQL(
            "INSERT INTO mt5_notification_inbox (id, deduplicationKey, accountTicket, eventKind, referenceTicket, side, volume, symbol, price, stopLoss, takeProfit, profit, profitCurrency, postedAtEpochMillis, capturedAtEpochMillis, reviewState) VALUES ('inbox-v12', 'digest-v12', '123456', 'DEAL', '987654', 'SELL', 0.1, 'XAUUSD', 2010.0, NULL, NULL, 10.0, 'USD', 2000, 2010, 'PENDING')",
        )
        legacy.close()

        val migrated = Room.databaseBuilder(
            context,
            TraderDatabase::class.java,
            TEST_DATABASE_V12_SCHEMA_FIXTURE,
        ).addMigrations(TraderDatabase.MIGRATION_12_13,
                TraderDatabase.MIGRATION_13_14, TraderDatabase.MIGRATION_14_15)
            .allowMainThreadQueries()
            .build()
        try {
            val database = migrated.openHelper.writableDatabase
            database.query(
                "SELECT id, deduplicationKey, accountTicket, eventKind, referenceTicket, reviewState FROM mt5_notification_inbox WHERE id = 'inbox-v12'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("inbox-v12", cursor.getString(0))
                assertEquals("digest-v12", cursor.getString(1))
                assertEquals("123456", cursor.getString(2))
                assertEquals("DEAL", cursor.getString(3))
                assertEquals("987654", cursor.getString(4))
                assertEquals("PENDING", cursor.getString(5))
            }
            val migratedColumns = buildSet {
                database.query("PRAGMA table_info(mt5_notification_inbox)").use { cursor ->
                    while (cursor.moveToNext()) add(cursor.getString(1))
                }
            }
            assertTrue(
                migratedColumns.containsAll(
                    setOf(
                        "eventDetailsJson",
                        "autoAppliedTradeId",
                        "autoAppliedAction",
                        "autoAppliedBy",
                        "autoAppliedAtEpochMillis",
                        "autoUndoneAtEpochMillis",
                        "autoBeforeJson",
                        "autoAfterJson",
                    ),
                ),
            )
            assertEquals(
                1,
                database.query(
                    "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'mt5_trade_identities'",
                ).use { it.count },
            )
            migrated.mt5TradeIdentityDao().insert(
                Mt5TradeIdentityEntity(
                    id = "v12-identity",
                    tradeId = "trade-v12",
                    accountTicket = "123456",
                    server = null,
                    ticketKind = "DEAL_TICKET",
                    ticketValue = "987654",
                    createdAtEpochMillis = 2_000L,
                ),
            )
            assertEquals("trade-v12", migrated.mt5TradeIdentityDao().getForTrade("trade-v12").single().tradeId)
            assertEquals(
                14,
                database.query("PRAGMA user_version").use { cursor ->
                    cursor.moveToFirst()
                    cursor.getInt(0)
                },
            )
        } finally {
            migrated.close()
            context.deleteDatabase(TEST_DATABASE_V12_SCHEMA_FIXTURE)
        }
    }


    @Test
    fun migrationFromExportedV14SchemaPreservesTradesAndSupportsProfileDaos() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase(TEST_DATABASE_V14_SCHEMA_FIXTURE)
        val databaseFile = context.getDatabasePath(TEST_DATABASE_V14_SCHEMA_FIXTURE)
        databaseFile.parentFile?.mkdirs()

        val legacy = SQLiteDatabase.openOrCreateDatabase(databaseFile, null)
        createDatabaseFromSchemaFixture(legacy, 14)
        legacy.execSQL(
            "INSERT INTO trade_records (id, symbol, direction, entryPrice, openedAtEpochMillis, createdAtEpochMillis, updatedAtEpochMillis) VALUES ('trade-v14', 'XAUUSD', 'BUY', 2000.0, 1000, 1000, 1000)",
        )
        legacy.close()

        val migrated = Room.databaseBuilder(
            context,
            TraderDatabase::class.java,
            TEST_DATABASE_V14_SCHEMA_FIXTURE,
        ).addMigrations(TraderDatabase.MIGRATION_14_15)
            .allowMainThreadQueries()
            .build()
        try {
            val database = migrated.openHelper.writableDatabase
            database.query(
                "SELECT id, symbol, direction, entryPrice, openedAtEpochMillis, accountProfileId, instrumentProfileId FROM trade_records WHERE id = 'trade-v14'",
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("trade-v14", cursor.getString(0))
                assertEquals("XAUUSD", cursor.getString(1))
                assertEquals("BUY", cursor.getString(2))
                assertEquals(2_000.0, cursor.getDouble(3), 0.0)
                assertEquals(1_000L, cursor.getLong(4))
                assertTrue(cursor.isNull(5))
                assertTrue(cursor.isNull(6))
            }

            val tables = buildSet {
                database.query("SELECT name FROM sqlite_master WHERE type = 'table'").use { cursor ->
                    while (cursor.moveToNext()) add(cursor.getString(0))
                }
            }
            assertTrue(tables.containsAll(setOf("trading_account_profiles", "trading_instrument_profiles")))
            val tradeIndices = buildSet {
                database.query("PRAGMA index_list(trade_records)").use { cursor ->
                    while (cursor.moveToNext()) add(cursor.getString(1))
                }
            }
            assertTrue(tradeIndices.contains("index_trade_records_accountProfileId"))
            assertTrue(tradeIndices.contains("index_trade_records_instrumentProfileId"))
            assertEquals(15, database.query("PRAGMA user_version").use { cursor ->
                cursor.moveToFirst()
                cursor.getInt(0)
            })

            val accountDao = migrated.tradingAccountProfileDao()
            val account = TradingAccountProfileEntity(
                id = "account-v15",
                name = "Main account",
                currencyCode = "USD",
                balance = 9_500.0,
                equity = 10_000.0,
                riskBasis = "EQUITY",
                riskPercent = 1.0,
                provenance = "USER_ENTERED",
                confirmedAtEpochMillis = 150L,
                archivedAtEpochMillis = null,
                createdAtEpochMillis = 100L,
                updatedAtEpochMillis = 150L,
            )
            accountDao.upsert(account)
            assertEquals(account, accountDao.getById("account-v15"))
            assertEquals(listOf(account), accountDao.observeAll(includeArchived = false).first())
            assertEquals(1, accountDao.archive("account-v15", 200L, 200L))
            assertEquals(0, accountDao.archive("account-v15", 300L, 300L))
            val archivedAccount = account.copy(
                archivedAtEpochMillis = 200L,
                updatedAtEpochMillis = 200L,
            )
            assertEquals(archivedAccount, accountDao.getById("account-v15"))
            assertTrue(accountDao.observeAll(includeArchived = false).first().isEmpty())
            assertEquals(listOf(archivedAccount), accountDao.observeAll(includeArchived = true).first())

            val instrumentDao = migrated.tradingInstrumentProfileDao()
            val instrument = TradingInstrumentProfileEntity(
                id = "instrument-v15",
                symbol = "XAUUSD",
                contractSize = 100.0,
                tickSize = 0.1,
                tickValuePerLot = 1.0,
                tickValueCurrencyCode = "USD",
                minimumVolume = 0.01,
                maximumVolume = 100.0,
                volumeStep = 0.01,
                provenance = "USER_ENTERED",
                confirmedAtEpochMillis = 150L,
                archivedAtEpochMillis = null,
                createdAtEpochMillis = 100L,
                updatedAtEpochMillis = 150L,
            )
            instrumentDao.upsert(instrument)
            assertEquals(instrument, instrumentDao.getById("instrument-v15"))
            assertEquals(listOf(instrument), instrumentDao.observeAll(includeArchived = false).first())
            assertEquals(1, instrumentDao.archive("instrument-v15", 200L, 200L))
            val archivedInstrument = instrument.copy(
                archivedAtEpochMillis = 200L,
                updatedAtEpochMillis = 200L,
            )
            assertEquals(archivedInstrument, instrumentDao.getById("instrument-v15"))
            assertTrue(instrumentDao.observeAll(includeArchived = false).first().isEmpty())
            assertEquals(listOf(archivedInstrument), instrumentDao.observeAll(includeArchived = true).first())

            accountDao.clearAll()
            instrumentDao.clearAll()
            assertEquals(null, accountDao.getById("account-v15"))
            assertEquals(null, instrumentDao.getById("instrument-v15"))
        } finally {
            migrated.close()
            context.deleteDatabase(TEST_DATABASE_V14_SCHEMA_FIXTURE)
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
        val tableToken = 96.toChar().toString() + 36.toChar() + "{TABLE_NAME}" + 96.toChar()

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


    private companion object {
        const val TEST_DATABASE_V7_SCHEMA_FIXTURE = "trader-migration-v7-schema-fixture"
        const val TEST_DATABASE_V8_SCHEMA_FIXTURE = "trader-migration-v8-schema-fixture"
        const val TEST_DATABASE_V10_SCHEMA_FIXTURE = "trader-migration-v10-schema-fixture"
        const val TEST_DATABASE_V12_SCHEMA_FIXTURE = "trader-migration-v12-v13-schema-fixture"
        const val TEST_DATABASE_V14_SCHEMA_FIXTURE = "trader-migration-v14-v15-schema-fixture"
    }
}
