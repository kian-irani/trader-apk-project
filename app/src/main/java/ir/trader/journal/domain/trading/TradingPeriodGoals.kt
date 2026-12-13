package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Currency
import java.util.Locale
import java.util.UUID

enum class TradingGoalPeriod { WEEKLY, MONTHLY }
enum class TradingGoalMetric { REALIZED_R, PROFIT_LOSS, TRADE_COUNT, DISCIPLINE }

data class TradingPeriodGoal(
    val id: String = UUID.randomUUID().toString(),
    val period: TradingGoalPeriod,
    val metric: TradingGoalMetric,
    val targetValue: Double,
    val currencyCode: String? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    init {
        require(id.isNotBlank() && id.length <= 64)
        require(targetValue.isFinite() && targetValue > 0.0)
        require(createdAtEpochMillis > 0L && updatedAtEpochMillis >= createdAtEpochMillis)
        when (metric) {
            TradingGoalMetric.PROFIT_LOSS -> {
                require(currencyCode != null && currencyCode == currencyCode.uppercase(Locale.ROOT))
                require(runCatching { Currency.getInstance(currencyCode) }.isSuccess)
            }
            else -> require(currencyCode == null)
        }
        if (metric == TradingGoalMetric.TRADE_COUNT) require(targetValue % 1.0 == 0.0)
        if (metric == TradingGoalMetric.DISCIPLINE) require(targetValue in 1.0..100.0)
    }
}

data class TradingGoalWindow(
    val startDate: LocalDate,
    val endDateExclusive: LocalDate,
    val startEpochMillis: Long,
    val endEpochMillisExclusive: Long,
)

data class TradingGoalProgress(
    val goal: TradingPeriodGoal,
    val window: TradingGoalWindow,
    val currentValue: Double?,
) {
    val progressFraction: Float?
        get() = currentValue?.let { (it / goal.targetValue).coerceIn(0.0, 1.0).toFloat() }
    val isReached: Boolean
        get() = currentValue != null && currentValue >= goal.targetValue
}

object TradingGoalCalendar {
    fun window(date: LocalDate, period: TradingGoalPeriod, timezoneId: String, localeTag: String): TradingGoalWindow {
        val start = when (period) {
            TradingGoalPeriod.WEEKLY -> date.with(
                TemporalAdjusters.previousOrSame(WeekFields.of(Locale.forLanguageTag(localeTag)).firstDayOfWeek),
            )
            TradingGoalPeriod.MONTHLY -> date.withDayOfMonth(1)
        }
        val end = when (period) {
            TradingGoalPeriod.WEEKLY -> start.plusWeeks(1)
            TradingGoalPeriod.MONTHLY -> start.plusMonths(1)
        }
        val zone = ZoneId.of(timezoneId)
        return TradingGoalWindow(
            startDate = start,
            endDateExclusive = end,
            startEpochMillis = start.atStartOfDay(zone).toInstant().toEpochMilli(),
            endEpochMillisExclusive = end.atStartOfDay(zone).toInstant().toEpochMilli(),
        )
    }
}

object TradingGoalCalculator {
    fun calculate(
        goals: List<TradingPeriodGoal>,
        trades: List<TradeRecord>,
        date: LocalDate,
        timezoneId: String,
        localeTag: String,
    ): List<TradingGoalProgress> = goals.map { goal ->
        val window = TradingGoalCalendar.window(date, goal.period, timezoneId, localeTag)
        val opened = trades.filter {
            it.openedAtEpochMillis >= window.startEpochMillis && it.openedAtEpochMillis < window.endEpochMillisExclusive
        }
        val closed = trades.filter {
            it.closedAtEpochMillis?.let { value ->
                value >= window.startEpochMillis && value < window.endEpochMillisExclusive
            } == true
        }
        val current = when (goal.metric) {
            TradingGoalMetric.TRADE_COUNT -> opened.size.toDouble()
            TradingGoalMetric.REALIZED_R -> closed.mapNotNull { TradeRiskCalculator.calculate(it).realizedR }
                .takeIf { it.isNotEmpty() }?.sum()
            TradingGoalMetric.PROFIT_LOSS -> closed.asSequence()
                .filter { it.profitCurrencyCode == goal.currencyCode }
                .mapNotNull { it.profitLoss }.toList().takeIf { it.isNotEmpty() }?.sum()
            TradingGoalMetric.DISCIPLINE -> closed.mapNotNull { it.planAdherence }
                .takeIf { it.isNotEmpty() }?.let { values -> values.count { it } * 100.0 / values.size }
        }
        TradingGoalProgress(goal = goal, window = window, currentValue = current)
    }
}
