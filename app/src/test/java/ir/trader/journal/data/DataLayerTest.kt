package ir.trader.journal.data

import android.database.sqlite.SQLiteConstraintException
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.local.*
import ir.trader.journal.data.settings.AppSettingsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DataLayerTest {
    private lateinit var database: TraderDatabase

    @Before fun setUp() {
        database = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), TraderDatabase::class.java)
            .allowMainThreadQueries().build()
    }
    @After fun tearDown() { database.close() }

    @Test fun plannerStatusIsObservedAndCascadesOnDelete() = runBlocking {
        database.plannerTaskDao().upsertTask(PlannerTaskEntity("t1", "تمرین", null, "fitness", null, 480, 40, 3, 127, true, 1, 1))
        database.plannerTaskDao().upsertStatus(DailyTaskStatusEntity("t1", 20000, "PLANNED", null, 2))
        assertEquals(1, database.plannerTaskDao().observeAll().first().size)
        assertEquals(1, database.plannerTaskDao().observeStatuses(20000).first().size)
        database.plannerTaskDao().deleteTask("t1")
        assertTrue(database.plannerTaskDao().observeStatuses(20000).first().isEmpty())
    }

    @Test fun orphanTaskStatusIsRejected() = runBlocking {
        try {
            database.plannerTaskDao().upsertStatus(DailyTaskStatusEntity("missing", 20000, "DONE", null, 2))
            fail("Expected foreign key constraint")
        } catch (_: SQLiteConstraintException) {
            // Expected: SQLite rejects orphan status rows.
        }
    }

    @Test fun habitLogsCascadeOnDelete() = runBlocking {
        database.habitDao().upsertHabit(HabitEntity("h1", "آب", null, "glass", 8.0, 127, false, 1))
        database.habitDao().upsertLog(HabitLogEntity("h1", 20000, 3.0, null, 2))
        assertEquals(1, database.habitDao().observeLogs("h1").first().size)
        database.habitDao().deleteHabit("h1")
        assertTrue(database.habitDao().observeLogs("h1").first().isEmpty())
    }

    @Test fun sleepAndTradeRecordsPersist() = runBlocking {
        database.sleepRecordDao().upsert(SleepRecordEntity("s1", 100000, 900000, 4, "rested", 1, 2))
        database.tradeRecordDao().upsert(TradeRecordEntity("tr1", "XAUUSD", "BUY", 2000.0, 1990.0, 2020.0, null, 0.1, 100000, null, null, null, 1, 2))
        assertEquals(1, database.sleepRecordDao().observeAll().first().size)
        assertEquals("XAUUSD", database.tradeRecordDao().observeAll().first().single().symbol)
    }

    @Test fun preferencesUpdatePersistsSettings() = runBlocking {
        val directory = Files.createTempDirectory("trader-settings-test").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val file = File(directory, "settings.preferences_pb")
            val store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
            val repository = AppSettingsRepository(store)
            repository.update { it.copy(hasCompletedOnboarding = true, primarySymbol = "US30", brokerUtcOffsetHours = 3, autoJournalEnabled = true) }
            val saved = repository.settings.first()
            assertTrue(saved.hasCompletedOnboarding)
            assertEquals("US30", saved.primarySymbol)
            assertEquals(3, saved.brokerUtcOffsetHours)
            assertTrue(saved.autoJournalEnabled)
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }
}
