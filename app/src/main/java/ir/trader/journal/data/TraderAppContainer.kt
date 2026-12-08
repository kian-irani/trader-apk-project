package ir.trader.journal.data

import android.content.Context
import ir.trader.journal.data.local.DatabaseFactory
import ir.trader.journal.data.backup.WellnessBackupRepository
import ir.trader.journal.data.backup.FullAppBackupRepository
import ir.trader.journal.data.backup.FullAppRoomBackupRepository
import ir.trader.journal.data.backup.EncryptedFileFullAppRestoreJournalStore
import ir.trader.journal.data.repository.*
import ir.trader.journal.data.settings.AppSettingsRepository

class TraderAppContainer(context: Context) {
    private val database = DatabaseFactory.get(context)
    val settings = AppSettingsRepository(context)
    val plannerRepository = RoomPlannerRepository(database.plannerTaskDao())
    val sleepRepository = RoomSleepRepository(database.sleepRecordDao())
    val habitRepository = RoomHabitRepository(database.habitDao())
    val tradeRepository = RoomTradeRepository(database.tradeRecordDao())
    val reminderRepository = DataStoreReminderRepository(context)
    val workoutRepository = RoomWorkoutRepository(database.workoutDao())
    val hydrationRepository = RoomHydrationRepository(database.hydrationDao())
    val nutritionRepository = RoomNutritionRepository(database.nutritionDao())
    val focusRepository = RoomFocusRepository(database.focusSessionDao())
    val wellnessBackupRepository = WellnessBackupRepository(database)
    val fullAppBackupRepository = FullAppBackupRepository(
        FullAppRoomBackupRepository(database),
        reminderRepository,
        EncryptedFileFullAppRestoreJournalStore(context),
    )
    val calendarEventRepository = RoomCalendarEventRepository(database.calendarEventDao())
    val financeRepository = RoomFinanceRepository(database.financeTransactionDao())
    val mt5NotificationInboxRepository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
    val mt5NotificationImportRepository = Mt5NotificationImportRepository(database)
}
