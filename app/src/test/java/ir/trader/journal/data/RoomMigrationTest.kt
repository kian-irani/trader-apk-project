package ir.trader.journal.data

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import ir.trader.journal.data.local.TraderDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RoomMigrationTest {
    private val helper by lazy {
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            TraderDatabase::class.java.canonicalName,
            FrameworkSQLiteOpenHelperFactory(),
        )
    }

    @Test
    fun migrationFromV1PreservesAllExistingRowsAndCreatesWellnessTables() {
        helper.createDatabase(TEST_DATABASE, 1).apply {
            execSQL("INSERT INTO planner_tasks (id,title,description,category,scheduledDateEpochDay,startMinuteOfDay,durationMinutes,priority,repeatDaysMask,isEnabled,createdAtEpochMillis,updatedAtEpochMillis) VALUES ('task-v1','برنامه',NULL,'routine',20000,480,30,3,127,1,1,1)")
            execSQL("INSERT INTO daily_task_status (taskId,dateEpochDay,state,note,updatedAtEpochMillis) VALUES ('task-v1',20000,'DONE',NULL,2)")
            execSQL("INSERT INTO sleep_records (id,bedtimeEpochMillis,wakeTimeEpochMillis,quality,note,createdAtEpochMillis,updatedAtEpochMillis) VALUES ('sleep-v1',100000,900000,4,NULL,1,2)")
            execSQL("INSERT INTO habits (id,title,description,unit,targetValue,frequencyDaysMask,isArchived,createdAtEpochMillis) VALUES ('habit-v1','آب',NULL,'ml',2000.0,127,0,1)")
            execSQL("INSERT INTO habit_logs (habitId,dateEpochDay,value,note,updatedAtEpochMillis) VALUES ('habit-v1',20000,500.0,NULL,2)")
            execSQL("INSERT INTO trade_records (id,symbol,direction,entryPrice,stopLoss,takeProfit,exitPrice,volume,openedAtEpochMillis,closedAtEpochMillis,profitLoss,notes,createdAtEpochMillis,updatedAtEpochMillis) VALUES ('trade-v1','XAUUSD','BUY',2000.0,1990.0,2020.0,NULL,0.1,100000,NULL,NULL,NULL,1,2)")
            close()
        }

        val migrated = helper.runMigrationsAndValidate(
            TEST_DATABASE,
            2,
            true,
            TraderDatabase.MIGRATION_1_2,
        )
        try {
            assertEquals(1, migrated.query("SELECT id FROM planner_tasks WHERE id='task-v1'").use { it.count })
            assertEquals(1, migrated.query("SELECT taskId FROM daily_task_status WHERE taskId='task-v1'").use { it.count })
            assertEquals(1, migrated.query("SELECT id FROM sleep_records WHERE id='sleep-v1'").use { it.count })
            assertEquals(1, migrated.query("SELECT id FROM habits WHERE id='habit-v1'").use { it.count })
            assertEquals(1, migrated.query("SELECT habitId FROM habit_logs WHERE habitId='habit-v1'").use { it.count })
            assertEquals(1, migrated.query("SELECT id FROM trade_records WHERE id='trade-v1'").use { it.count })
            val tables = migrated.query("SELECT name FROM sqlite_master WHERE type='table'").use { cursor ->
                buildSet {
                    while (cursor.moveToNext()) add(cursor.getString(0))
                }
            }
            assertTrue(tables.containsAll(setOf(
                "workout_plans", "workout_sessions", "exercise_sets",
                "hydration_entries", "nutrition_entries", "focus_sessions",
            )))
        } finally {
            migrated.close()
            helper.closeWhenFinished(TEST_DATABASE)
        }
    }

    private companion object {
        const val TEST_DATABASE = "trader-migration-v1-v2"
    }
}
