package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.DisciplineWeights
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.domain.model.TradeRecord
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.sqrt

const val MINIMUM_CORRELATION_DAYS = 14
const val MINIMUM_SCORE_OBSERVATIONS = 5

enum class LifeTradingFeature {
    SLEEP_MINUTES,
    HABIT_ATTAINMENT_PERCENT,
    FOCUS_MINUTES,
    HYDRATION_MILLILITRES,
}

enum class CorrelationAvailability {
    AVAILABLE,
    INSUFFICIENT_SAMPLE,
    NO_VARIATION,
    NO_MATCHED_DAYS,
}

data class DailyCorrelationResult(
    val accountAlias: String,
    val currencyCode: String,
    val feature: LifeTradingFeature,
    val matchedDays: Int,
    val minimumDays: Int,
    val coefficient: Double?,
    val availability: CorrelationAvailability,
    val excludedUnscoredDays: Int,
)

data class AccountCorrelationReport(
    val accountAlias: String,
    val currencyCode: String,
    val results: List<DailyCorrelationResult>,
)

data class DisciplineComponentResult(
    val key: String,
    val recordedObservations: Int,
    val minimumObservations: Int,
    val scorePercent: Double?,
    val configuredWeight: Int,
    val includedInScore: Boolean,
)

data class DisciplineScoreResult(
    val scorePercent: Double?,
    val components: List<DisciplineComponentResult>,
    val configuredWeightUsed: Int,
    val minimumObservations: Int,
)

object LifeTradingInsightsAnalytics {
    /**
     * Pearson correlation of a daily, locally recorded life metric with daily net recorded P/L.
     * Each result is isolated to one explicit journal account label and one explicit P/L currency.
     * A day is excluded if any closed trade in that group lacks a recorded P/L or close timestamp.
     */
    fun correlations(
        trades: List<TradeRecord>,
        sleepRecords: List<SleepRecord>,
        habits: List<Habit>,
        habitLogs: List<HabitLog>,
        focusSessions: List<FocusSession>,
        hydrationEntries: List<HydrationEntry>,
        zone: ZoneId,
        startDate: LocalDate,
        endDate: LocalDate,
        minimumDays: Int = MINIMUM_CORRELATION_DAYS,
    ): List<AccountCorrelationReport> {
        require(!endDate.isBefore(startDate))
        require(minimumDays >= 2)

        val dailyFeatures = dailyFeatureValues(
            sleepRecords = sleepRecords,
            habits = habits,
            habitLogs = habitLogs,
            focusSessions = focusSessions,
            hydrationEntries = hydrationEntries,
            zone = zone,
            startDate = startDate,
            endDate = endDate,
        )

        val groups = TradeAnalytics.groupByAccountAndCurrency(trades)
            .filter { group ->
                !group.accountAlias.isNullOrBlank() &&
                    !group.profitCurrencyCode.isNullOrBlank()
            }
        return groups.mapNotNull { group ->
            val closedRows = group.trades.filter { it.closedAtEpochMillis != null || it.exitPrice != null || it.profitLoss != null }
            if (closedRows.isEmpty()) return@mapNotNull null

            val rowsByDate = closedRows.groupBy { trade ->
                trade.closedAtEpochMillis?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
            }
            val validDailyOutcomes = linkedMapOf<LocalDate, Double>()
            var excludedUnscoredDays = 0
            val hasUntimedClosedTrade = rowsByDate.containsKey(null)
            rowsByDate.forEach { (date, rows) ->
                if (date == null) {
                    excludedUnscoredDays++
                } else if (date.isBefore(startDate) || date.isAfter(endDate)) {
                    Unit
                } else if (rows.any { it.profitLoss?.isFinite() != true }) {
                    excludedUnscoredDays++
                } else {
                    val net = rows.sumOf { it.profitLoss!! }
                    if (net.isFinite()) validDailyOutcomes[date] = net else excludedUnscoredDays++
                }
            }
            // A closed trade with no close timestamp cannot be assigned to any day; do not
            // correlate a potentially partial daily P/L history for this account/currency group.
            if (hasUntimedClosedTrade) validDailyOutcomes.clear()

            val results = LifeTradingFeature.entries.map { feature ->
                val pairs = validDailyOutcomes.mapNotNull { (date, pnl) ->
                    dailyFeatures[feature]?.get(date)?.let { featureValue -> featureValue to pnl }
                }
                val coefficient = pearson(pairs)
                val availability = when {
                    pairs.isEmpty() -> CorrelationAvailability.NO_MATCHED_DAYS
                    pairs.size < minimumDays -> CorrelationAvailability.INSUFFICIENT_SAMPLE
                    coefficient == null -> CorrelationAvailability.NO_VARIATION
                    else -> CorrelationAvailability.AVAILABLE
                }
                DailyCorrelationResult(
                    accountAlias = group.accountAlias!!,
                    currencyCode = group.profitCurrencyCode!!,
                    feature = feature,
                    matchedDays = pairs.size,
                    minimumDays = minimumDays,
                    coefficient = coefficient.takeIf { availability == CorrelationAvailability.AVAILABLE },
                    availability = availability,
                    excludedUnscoredDays = excludedUnscoredDays,
                )
            }
            AccountCorrelationReport(group.accountAlias!!, group.profitCurrencyCode!!, results)
        }
    }

    /**
     * Formula: weighted mean of only components with at least five explicit observations.
     * Missing components are omitted and the remaining user-entered weights are renormalized.
     * No sleep target, medical threshold, trade result or absent log is inferred.
     */
    fun disciplineScore(
        trades: List<TradeRecord>,
        habits: List<Habit>,
        habitLogs: List<HabitLog>,
        weights: DisciplineWeights,
        startDate: LocalDate,
        endDate: LocalDate,
        zone: ZoneId,
        minimumObservations: Int = MINIMUM_SCORE_OBSERVATIONS,
    ): DisciplineScoreResult {
        require(!endDate.isBefore(startDate))
        require(minimumObservations >= 1)
        val habitsById = habits.associateBy { it.id }

        val habitScores = habitLogs.asSequence()
            .filter { it.dateEpochDay in startDate.toEpochDay()..endDate.toEpochDay() }
            .mapNotNull { log ->
                val target = habitsById[log.habitId]?.targetValue ?: return@mapNotNull null
                if (!target.isFinite() || target <= 0.0) return@mapNotNull null
                (log.value / target).coerceIn(0.0, 1.0) * 100.0
            }
            .toList()

        val closedTrades = trades.filter { trade ->
            val closeTime = trade.closedAtEpochMillis ?: return@filter false
            val date = runCatching { Instant.ofEpochMilli(closeTime).atZone(zone).toLocalDate() }.getOrNull()
                ?: return@filter false
            !date.isBefore(startDate) && !date.isAfter(endDate)
        }
        val planAdherenceValues = closedTrades.mapNotNull { it.planAdherence?.let { value -> if (value) 100.0 else 0.0 } }
        val checklistValues = closedTrades.flatMap { trade ->
            trade.setupChecklist.values.map { checked -> if (checked) 100.0 else 0.0 }
        }

        val candidates = listOf(
            ComponentCandidate("habit_adherence", habitScores, weights.habitAdherence),
            ComponentCandidate("trade_plan_adherence", planAdherenceValues, weights.tradePlanAdherence),
            ComponentCandidate("setup_checklist_completion", checklistValues, weights.setupChecklistCompletion),
        )
        val components = candidates.map { candidate ->
            val value = candidate.values.takeIf { it.isNotEmpty() }?.average()
            DisciplineComponentResult(
                key = candidate.key,
                recordedObservations = candidate.values.size,
                minimumObservations = minimumObservations,
                scorePercent = value?.takeIf { it.isFinite() },
                configuredWeight = candidate.weight,
                includedInScore = candidate.weight > 0 &&
                    candidate.values.size >= minimumObservations &&
                    value?.isFinite() == true,
            )
        }
        val included = components.filter { it.includedInScore }
        val weightUsed = included.sumOf { it.configuredWeight }
        val score = if (weightUsed == 0) null else included.sumOf { component ->
            component.scorePercent!! * component.configuredWeight
        } / weightUsed

        return DisciplineScoreResult(
            scorePercent = score?.takeIf { it.isFinite() }?.coerceIn(0.0, 100.0),
            components = components,
            configuredWeightUsed = weightUsed,
            minimumObservations = minimumObservations,
        )
    }

    private data class ComponentCandidate(
        val key: String,
        val values: List<Double>,
        val weight: Int,
    )

    private fun dailyFeatureValues(
        sleepRecords: List<SleepRecord>,
        habits: List<Habit>,
        habitLogs: List<HabitLog>,
        focusSessions: List<FocusSession>,
        hydrationEntries: List<HydrationEntry>,
        zone: ZoneId,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Map<LifeTradingFeature, Map<LocalDate, Double>> {
        fun inRange(date: LocalDate) = !date.isBefore(startDate) && !date.isAfter(endDate)

        val sleep = sleepRecords.asSequence()
            .map { it.wakeTimeEpochMillis to it.durationMinutes.toDouble() }
            .map { Instant.ofEpochMilli(it.first).atZone(zone).toLocalDate() to it.second }
            .filter { inRange(it.first) }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, values) -> values.average() }

        val habitsById = habits.associateBy { it.id }
        val habit = habitLogs.asSequence()
            .mapNotNull { log ->
                val date = runCatching { LocalDate.ofEpochDay(log.dateEpochDay) }.getOrNull()
                    ?: return@mapNotNull null
                if (!inRange(date)) return@mapNotNull null
                val target = habitsById[log.habitId]?.targetValue ?: return@mapNotNull null
                if (!target.isFinite() || target <= 0.0) return@mapNotNull null
                date to (log.value / target).coerceIn(0.0, 1.0) * 100.0
            }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, values) -> values.average() }

        val focus = focusSessions.asSequence()
            .mapNotNull { session ->
                val endedAt = session.endedAtEpochMillis ?: return@mapNotNull null
                if (endedAt <= session.startedAtEpochMillis) return@mapNotNull null
                val date = Instant.ofEpochMilli(session.startedAtEpochMillis).atZone(zone).toLocalDate()
                if (!inRange(date)) return@mapNotNull null
                date to ((endedAt - session.startedAtEpochMillis) / 60_000.0)
            }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, values) -> values.sum() }

        val hydration = hydrationEntries.asSequence()
            .map { Instant.ofEpochMilli(it.consumedAtEpochMillis).atZone(zone).toLocalDate() to it.amountMl.toDouble() }
            .filter { inRange(it.first) }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, values) -> values.sum() }

        return mapOf(
            LifeTradingFeature.SLEEP_MINUTES to sleep,
            LifeTradingFeature.HABIT_ATTAINMENT_PERCENT to habit,
            LifeTradingFeature.FOCUS_MINUTES to focus,
            LifeTradingFeature.HYDRATION_MILLILITRES to hydration,
        )
    }

    private fun pearson(pairs: List<Pair<Double, Double>>): Double? {
        if (pairs.size < 2 || pairs.any { !it.first.isFinite() || !it.second.isFinite() }) return null
        val meanX = pairs.sumOf { it.first } / pairs.size
        val meanY = pairs.sumOf { it.second } / pairs.size
        val sumXX = pairs.sumOf { (x, _) -> (x - meanX) * (x - meanX) }
        val sumYY = pairs.sumOf { (_, y) -> (y - meanY) * (y - meanY) }
        if (!sumXX.isFinite() || !sumYY.isFinite() || sumXX <= 0.0 || sumYY <= 0.0) return null
        val sumXY = pairs.sumOf { (x, y) -> (x - meanX) * (y - meanY) }
        val result = sumXY / sqrt(sumXX * sumYY)
        return result.takeIf { it.isFinite() }?.coerceIn(-1.0, 1.0)
    }
}
