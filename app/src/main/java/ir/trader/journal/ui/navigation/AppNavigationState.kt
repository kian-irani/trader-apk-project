package ir.trader.journal.ui.navigation

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import java.time.LocalDate
import ir.trader.journal.data.settings.TradeRiskSettings
import ir.trader.journal.domain.trading.RuleEvaluation
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.PlannerTemplate
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.WorkoutPlan
import ir.trader.journal.domain.model.WorkoutSession
import ir.trader.journal.domain.model.ExerciseSet
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.CalendarEvent
import ir.trader.journal.domain.model.FinanceTransaction
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile

internal data class AppNavigationState(
    val settings: AppSettings,
    val scope: CoroutineScope,
    val appContext: Context,
    val missingTemplateMessage: String,
    val today: LocalDate,
    val selectedDate: LocalDate,
    val onSelectedDateChange: (LocalDate) -> Unit,
    val tasks: List<PlannerTask>?,
    val plannerTemplates: List<PlannerTemplate>,
    val onboardingStatuses: List<DailyTaskStatus>?,
    val selectedStatuses: List<DailyTaskStatus>?,
    val todayStatuses: List<DailyTaskStatus>?,
    val sleepRecords: List<SleepRecord>?,
    val habits: List<Habit>?,
    val todayLogs: List<HabitLog>?,
    val reportHabitLogs: List<HabitLog>?,
    val reminders: List<Reminder>?,
    val workoutPlans: List<WorkoutPlan>?,
    val workoutSessions: List<WorkoutSession>?,
    val exerciseSets: List<ExerciseSet>?,
    val hydrationEntries: List<HydrationEntry>?,
    val nutritionEntries: List<NutritionEntry>?,
    val focusSessions: List<FocusSession>?,
    val events: List<CalendarEvent>?,
    val transactions: List<FinanceTransaction>?,
    val trades: List<TradeRecord>?,
    val savedTradeFilters: List<SavedTradeFilter>,
    val tradingAccountProfiles: List<TradingAccountProfile>?,
    val tradingInstrumentProfiles: List<TradingInstrumentProfile>?,
    val riskSettings: TradeRiskSettings,
    val riskEvaluations: List<RuleEvaluation>,
    val tradeSetups: List<TradeSetup>,
    val mt5Pending: List<Mt5PendingNotification>,
    val mt5Recent: List<Mt5PendingNotification>,
    val mt5CaptureWarning: Mt5CaptureWarning?,
    val currentMinuteOfDay: Int
)
