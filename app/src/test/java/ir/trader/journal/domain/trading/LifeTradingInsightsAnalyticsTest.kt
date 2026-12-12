package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.DisciplineWeights
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LifeTradingInsightsAnalyticsTest {
    private val zone = ZoneId.of("UTC")
    private val start = LocalDate.of(2026, 1, 1)
    private val end = start.plusDays(20)

    @Test
    fun correlationsRemainSeparatedByAccountAndCurrencyAndUseOnlyMatchedLocalDays() {
        val sleeps = (0..15).map { day ->
            val date = start.plusDays(day.toLong())
            val wake = date.atTime(23, 0).atZone(zone).toInstant().toEpochMilli()
            SleepRecord(
                id = "sleep-$day",
                bedtimeEpochMillis = wake - (360L + day * 10L) * 60_000L,
                wakeTimeEpochMillis = wake,
            )
        }
        val trades = buildList {
            (0..15).forEach { day ->
                val close = start.plusDays(day.toLong()).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
                add(trade("a-$day", close, day * 2.0, "Account A", "USD"))
                add(trade("b-$day", close, day * -3.0, "Account B", "EUR"))
            }
        }

        val reports = LifeTradingInsightsAnalytics.correlations(
            trades = trades,
            sleepRecords = sleeps,
            habits = emptyList(),
            habitLogs = emptyList(),
            focusSessions = emptyList(),
            hydrationEntries = emptyList(),
            zone = zone,
            startDate = start,
            endDate = end,
        )

        assertEquals(2, reports.size)
        val accountA = reports.single { it.accountAlias == "Account A" && it.currencyCode == "USD" }
        val accountB = reports.single { it.accountAlias == "Account B" && it.currencyCode == "EUR" }
        val sleepA = accountA.results.single { it.feature == LifeTradingFeature.SLEEP_MINUTES }
        val sleepB = accountB.results.single { it.feature == LifeTradingFeature.SLEEP_MINUTES }

        assertEquals(16, sleepA.matchedDays)
        assertEquals(CorrelationAvailability.AVAILABLE, sleepA.availability)
        assertEquals(1.0, sleepA.coefficient!!, 0.000001)
        assertEquals(-1.0, sleepB.coefficient!!, 0.000001)
        assertTrue(reports.all { it.currencyCode != "MIXED" })
    }

    @Test
    fun correlationRequiresFourteenMatchedDaysAndDoesNotInventMissingFeatureValues() {
        val sleeps = (0..12).map { day ->
            val wake = start.plusDays(day.toLong()).atTime(23, 0).atZone(zone).toInstant().toEpochMilli()
            SleepRecord(
                id = "sleep-$day",
                bedtimeEpochMillis = wake - 7L * 60L * 60L * 1000L,
                wakeTimeEpochMillis = wake,
            )
        }
        val trades = (0..15).map { day ->
            val close = start.plusDays(day.toLong()).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
            trade("trade-$day", close, day.toDouble(), "Account A", "USD")
        }

        val result = LifeTradingInsightsAnalytics.correlations(
            trades, sleeps, emptyList(), emptyList(), emptyList(), emptyList(),
            zone, start, end,
        ).single().results.single { it.feature == LifeTradingFeature.SLEEP_MINUTES }

        assertEquals(13, result.matchedDays)
        assertEquals(CorrelationAvailability.INSUFFICIENT_SAMPLE, result.availability)
        assertNull(result.coefficient)
    }

    @Test
    fun closedTradeWithoutCloseTimestampInvalidatesThatAccountCurrencySeries() {
        val timed = trade(
            "timed",
            start.atTime(12, 0).atZone(zone).toInstant().toEpochMilli(),
            25.0,
            "Account A",
            "USD",
        )
        val untimed = TradeRecord(
            id = "untimed",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            exitPrice = 1_990.0,
            openedAtEpochMillis = timed.openedAtEpochMillis + 1_000L,
            accountAlias = "Account A",
            profitCurrencyCode = "USD",
            profitLoss = -10.0,
        )
        val featureDate = start.atStartOfDay(zone).plusHours(8).toInstant().toEpochMilli()
        val sleep = SleepRecord("sleep", featureDate - 7L * 60L * 60L * 1000L, featureDate)

        val result = LifeTradingInsightsAnalytics.correlations(
            listOf(timed, untimed),
            listOf(sleep),
            emptyList(),
            emptyList(),
            emptyList(),
            emptyList(),
            zone,
            start,
            end,
            minimumDays = 2,
        ).single().results.single { it.feature == LifeTradingFeature.SLEEP_MINUTES }

        assertEquals(0, result.matchedDays)
        assertEquals(1, result.excludedUnscoredDays)
        assertEquals(CorrelationAvailability.NO_MATCHED_DAYS, result.availability)
    }

    @Test
    fun untimedRealizedPnlWithoutAnExitPriceAlsoInvalidatesCorrelationHistory() {
        val timed = trade(
            "timed",
            start.atTime(12, 0).atZone(zone).toInstant().toEpochMilli(),
            25.0,
            "Account A",
            "USD",
        )
        val untimedPnl = timed.copy(
            id = "untimed-pnl",
            closedAtEpochMillis = null,
            exitPrice = null,
            profitLoss = -10.0,
        )
        val featureDate = start.atTime(20, 0).atZone(zone).toInstant().toEpochMilli()
        val sleep = SleepRecord("sleep", featureDate - 7L * 60L * 60L * 1000L, featureDate)

        val result = LifeTradingInsightsAnalytics.correlations(
            listOf(timed, untimedPnl),
            listOf(sleep),
            emptyList(),
            emptyList(),
            emptyList(),
            emptyList(),
            zone,
            start,
            end,
            minimumDays = 2,
        ).single().results.single { it.feature == LifeTradingFeature.SLEEP_MINUTES }

        assertEquals(0, result.matchedDays)
        assertEquals(1, result.excludedUnscoredDays)
        assertEquals(CorrelationAvailability.NO_MATCHED_DAYS, result.availability)
    }

    @Test
    fun correlationsCoverHabitFocusAndHydrationUsingOnlyRecordedCompletedEntries() {
        val habits = listOf(Habit(id = "walk", title = "Walk", targetValue = 2.0))
        val logs = (0..15).map { day ->
            HabitLog("walk", start.plusDays(day.toLong()).toEpochDay(), day.toDouble() / 2.0)
        }
        val focus = (0..15).map { day ->
            val begin = start.plusDays(day.toLong()).atTime(8, 0).atZone(zone).toInstant().toEpochMilli()
            FocusSession(id = "focus-$day", subject = "Study", startedAtEpochMillis = begin, endedAtEpochMillis = begin + (day + 1L) * 60_000L)
        } + FocusSession(subject = "Still running", startedAtEpochMillis = start.atTime(10, 0).atZone(zone).toInstant().toEpochMilli())
        val hydration = (0..15).map { day ->
            val timestamp = start.plusDays(day.toLong()).atTime(9, 0).atZone(zone).toInstant().toEpochMilli()
            HydrationEntry(id = "water-$day", consumedAtEpochMillis = timestamp, amountMl = (day + 1) * 100)
        }
        val trades = (0..15).map { day ->
            val close = start.plusDays(day.toLong()).atTime(16, 0).atZone(zone).toInstant().toEpochMilli()
            trade("trade-$day", close, (day + 1).toDouble(), "Account A", "USD")
        }

        val results = LifeTradingInsightsAnalytics.correlations(
            trades, emptyList(), habits, logs, focus, hydration, zone, start, end,
        ).single().results

        assertEquals(CorrelationAvailability.AVAILABLE, results.single { it.feature == LifeTradingFeature.HABIT_ATTAINMENT_PERCENT }.availability)
        assertEquals(CorrelationAvailability.AVAILABLE, results.single { it.feature == LifeTradingFeature.FOCUS_MINUTES }.availability)
        assertEquals(CorrelationAvailability.AVAILABLE, results.single { it.feature == LifeTradingFeature.HYDRATION_MILLILITRES }.availability)
        assertTrue(results.all { it.matchedDays == 16 })
    }

    @Test
    fun disciplineScoreUsesDocumentedWeightsAndOnlyExplicitObservations() {
        val habit = Habit(id = "study", title = "Study", targetValue = 2.0)
        val logs = listOf(
            HabitLog("study", start.toEpochDay(), 1.0),
            HabitLog("study", start.plusDays(1).toEpochDay(), 2.0),
        )
        val trades = listOf(
            trade("plan-yes", start.atTime(12, 0).atZone(zone).toInstant().toEpochMilli(), 1.0, "Account A", "USD")
                .copy(planAdherence = true, setupChecklist = mapOf("a" to true, "b" to false)),
            trade("plan-no", start.plusDays(1).atTime(12, 0).atZone(zone).toInstant().toEpochMilli(), -1.0, "Account A", "USD")
                .copy(planAdherence = false, setupChecklist = mapOf("a" to true, "b" to false)),
        )
        val weights = DisciplineWeights(50, 30, 20)

        val score = LifeTradingInsightsAnalytics.disciplineScore(
            trades, listOf(habit), logs, weights, start, end, zone, minimumObservations = 1,
        )

        assertEquals(62.5, score.scorePercent!!, 0.000001)
        assertEquals(100, score.configuredWeightUsed)
        assertEquals(2, score.components.single { it.key == "habit_adherence" }.recordedObservations)
        assertEquals(2, score.components.single { it.key == "trade_plan_adherence" }.recordedObservations)
        assertEquals(4, score.components.single { it.key == "setup_checklist_completion" }.recordedObservations)
    }

    @Test
    fun scoreRenormalizesAvailableWeightsAndWithholdsSmallSamples() {
        val date = start.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        val trades = (0..4).map { index ->
            trade("trade-$index", date + index * 60_000L, 10.0, "Account A", "USD")
                .copy(planAdherence = true)
        }

        val sufficient = LifeTradingInsightsAnalytics.disciplineScore(
            trades, emptyList(), emptyList(), DisciplineWeights(40, 35, 25),
            start, end, zone, minimumObservations = 5,
        )
        assertEquals(100.0, sufficient.scorePercent!!, 0.0)
        assertEquals(35, sufficient.configuredWeightUsed)

        val insufficient = LifeTradingInsightsAnalytics.disciplineScore(
            trades.take(4), emptyList(), emptyList(), DisciplineWeights(40, 35, 25),
            start, end, zone, minimumObservations = 5,
        )
        assertNull(insufficient.scorePercent)
        assertFalse(insufficient.components.any { it.includedInScore })
    }

    @Test
    fun weightsMustSumToOneHundredAndStayWithinBounds() {
        assertTrue(runCatching { DisciplineWeights(40, 35, 25) }.isSuccess)
        assertTrue(runCatching { DisciplineWeights(40, 40, 25) }.isFailure)
        assertTrue(runCatching { DisciplineWeights(-1, 50, 51) }.isFailure)
    }

    private fun trade(
        id: String,
        closedAt: Long,
        profitLoss: Double,
        account: String,
        currency: String,
    ) = TradeRecord(
        id = id,
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 2_000.0,
        exitPrice = 2_001.0,
        openedAtEpochMillis = closedAt - 60_000L,
        closedAtEpochMillis = closedAt,
        profitLoss = profitLoss,
        accountAlias = account,
        profitCurrencyCode = currency,
    )
}
