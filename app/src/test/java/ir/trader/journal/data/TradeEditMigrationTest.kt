package ir.trader.journal.data

import androidx.room.Room
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TraderDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.runBlocking
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradeEditMigrationTest {
    @Test
    fun migration13To14BackfillsLegacyInitialStopAndCreatesEmptyHistory() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        try {
            val dao = database.tradeRecordDao()
            dao.upsert(
                TradeRecordEntity(
                    id = "legacy-with-stop",
                    symbol = "XAUUSD",
                    direction = "BUY",
                    entryPrice = 2_000.0,
                    stopLoss = 1_990.0,
                    takeProfit = 2_020.0,
                    exitPrice = 2_010.0,
                    volume = 0.1,
                    openedAtEpochMillis = 1_000L,
                    closedAtEpochMillis = 2_000L,
                    profitLoss = 10.0,
                    notes = "legacy",
                    createdAtEpochMillis = 1L,
                    updatedAtEpochMillis = 2L,
                ),
            )
            dao.upsert(
                TradeRecordEntity(
                    id = "legacy-without-stop",
                    symbol = "EURUSD",
                    direction = "SELL",
                    entryPrice = 1.1,
                    stopLoss = null,
                    takeProfit = null,
                    exitPrice = 1.09,
                    volume = 0.1,
                    openedAtEpochMillis = 1_000L,
                    closedAtEpochMillis = 2_000L,
                    profitLoss = null,
                    notes = null,
                    createdAtEpochMillis = 1L,
                    updatedAtEpochMillis = 2L,
                ),
            )

            val sql = database.openHelper.writableDatabase
            // Recreate the v13 trade_records shape, then execute the production migration.
            sql.execSQL("DROP TABLE trade_edit_history")
            sql.execSQL("ALTER TABLE trade_records DROP COLUMN manualMarkAtEpochMillis")
            sql.execSQL("ALTER TABLE trade_records DROP COLUMN manualMarkPrice")
            sql.execSQL("ALTER TABLE trade_records DROP COLUMN initialStopLoss")
            TraderDatabase.MIGRATION_13_14.migrate(sql)

            sql.query("SELECT initialStopLoss FROM trade_records WHERE id='legacy-with-stop'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(1_990.0, cursor.getDouble(0), 0.0)
            }
            sql.query("SELECT initialStopLoss FROM trade_records WHERE id='legacy-without-stop'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
            }
            sql.query("SELECT COUNT(*) FROM trade_edit_history").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
            }
            sql.query("SELECT manualMarkPrice, manualMarkAtEpochMillis FROM trade_records WHERE id='legacy-with-stop'").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertTrue(cursor.isNull(0))
                assertTrue(cursor.isNull(1))
            }
        } finally {
            database.close()
        }
    }
}
