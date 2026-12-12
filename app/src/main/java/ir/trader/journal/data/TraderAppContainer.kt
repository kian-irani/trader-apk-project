package ir.trader.journal.data

import ir.trader.journal.data.settings.Mt5CaptureStatusRepository

import android.content.Context
import ir.trader.journal.data.local.DatabaseFactory
import ir.trader.journal.data.backup.WellnessBackupRepository
import ir.trader.journal.data.backup.FullAppBackupRepository
import ir.trader.journal.data.backup.FullAppRestoreJournal
import ir.trader.journal.data.backup.FullAppRoomBackupRepository
import ir.trader.journal.data.repository.*
import ir.trader.journal.data.settings.AppSettingsRepository
import ir.trader.journal.data.settings.SavedTradeFiltersRepository
import ir.trader.journal.data.settings.TradeRiskRulesRepository
import ir.trader.journal.data.settings.LifeTradingInsightsRepository

class TraderAppContainer(context: Context) {
    private val database = DatabaseFactory.get(context)
    val settings = AppSettingsRepository(context)
    val savedTradeFiltersRepository = SavedTradeFiltersRepository(context)
    val tradeRiskRulesRepository = TradeRiskRulesRepository(context)
    val lifeTradingInsightsRepository = LifeTradingInsightsRepository(context)
    val plannerRepository = RoomPlannerRepository(database.plannerTaskDao())
    val plannerTemplateRepository = RoomPlannerTemplateRepository(database.plannerTemplateDao())
    val sleepRepository = RoomSleepRepository(database.sleepRecordDao())
    val habitRepository = RoomHabitRepository(database.habitDao())
    val tradeRepository = RoomTradeRepository(database.tradeRecordDao())
    val tradeSetupRepository = RoomTradeSetupRepository(database.tradeSetupDao())
    val reminderRepository = DataStoreReminderRepository(context)
    val workoutRepository = RoomWorkoutRepository(database.workoutDao())
    val hydrationRepository = RoomHydrationRepository(database.hydrationDao())
    val nutritionRepository = RoomNutritionRepository(database.nutritionDao())
    val focusRepository = RoomFocusRepository(database.focusSessionDao())
    val wellnessBackupRepository = WellnessBackupRepository(database)
    val fullAppBackupRepository = FullAppBackupRepository(
        FullAppRoomBackupRepository(database),
        reminderRepository,
        FullAppRestoreJournal(context),
    )
    val calendarEventRepository = RoomCalendarEventRepository(database.calendarEventDao())
    val financeRepository = RoomFinanceRepository(database.financeTransactionDao())
    val mt5NotificationInboxRepository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
    val mt5CaptureStatusRepository = Mt5CaptureStatusRepository(context)
    val mt5NotificationImportRepository = Mt5NotificationImportRepository(database)
}
