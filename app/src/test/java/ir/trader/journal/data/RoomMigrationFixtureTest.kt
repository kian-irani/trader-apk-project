package ir.trader.journal.data

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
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
        val tableToken = 96.toChar() + 36.toChar() + "{TABLE_NAME}" + 96.toChar()

        for (index in 0 until entities.length())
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


    private companion object {
        const val TEST_DATABASE_V7_SCHEMA_FIXTURE = "trader-migration-v7-schema-fixture"
    }
}
