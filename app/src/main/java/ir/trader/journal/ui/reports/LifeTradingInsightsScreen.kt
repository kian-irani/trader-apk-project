package ir.trader.journal.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import ir.trader.journal.R
import ir.trader.journal.domain.model.DisciplineWeights
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.WeeklyReviewDraft
import ir.trader.journal.domain.trading.AccountCorrelationReport
import ir.trader.journal.domain.trading.CorrelationAvailability
import ir.trader.journal.domain.trading.DisciplineComponentResult
import ir.trader.journal.domain.trading.LifeTradingFeature
import ir.trader.journal.domain.trading.LifeTradingInsightsAnalytics
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.util.DateFormatter
import java.math.BigDecimal
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun LifeTradingInsightsScreen(
    trades: List<TradeRecord>,
    sleepRecords: List<SleepRecord>,
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    focusSessions: List<FocusSession>,
    hydrationEntries: List<HydrationEntry>,
    timezoneId: String,
    localeTag: String,
    weights: DisciplineWeights,
    weeklyReviews: List<WeeklyReviewDraft>,
    nowEpochMillis: Long,
    onSaveWeights: suspend (DisciplineWeights) -> Unit,
    onSaveWeeklyReview: suspend (WeeklyReviewDraft) -> Unit,
) {
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val today = remember(nowEpochMillis, zone) { Instant.ofEpochMilli(nowEpochMillis).atZone(zone).toLocalDate() }
    val startDate = remember(today) { today.minusDays(29) }
    val weekStart = remember(today) { today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY)) }
    val currentWeekNotes = weeklyReviews.singleOrNull { it.weekStartEpochDay == weekStart.toEpochDay() }
    val correlations = remember(
        trades, sleepRecords, habits, habitLogs, focusSessions, hydrationEntries, zone, startDate, today,
    ) {
        LifeTradingInsightsAnalytics.correlations(
            trades = trades,
            sleepRecords = sleepRecords,
            habits = habits,
            habitLogs = habitLogs,
            focusSessions = focusSessions,
            hydrationEntries = hydrationEntries,
            zone = zone,
            startDate = startDate,
            endDate = today,
        )
    }
    val score = remember(trades, habits, habitLogs, weights, startDate, today, zone) {
        LifeTradingInsightsAnalytics.disciplineScore(
            trades = trades,
            habits = habits,
            habitLogs = habitLogs,
            weights = weights,
            startDate = startDate,
            endDate = today,
            zone = zone,
        )
    }
    val weeklyTrades = remember(trades, weekStart, today, zone) {
        trades.filter { trade ->
            val closedAt = trade.closedAtEpochMillis ?: return@filter false
            val date = runCatching { Instant.ofEpochMilli(closedAt).atZone(zone).toLocalDate() }.getOrNull()
                ?: return@filter false
            !date.isBefore(weekStart) && !date.isAfter(today)
        }
    }
    val weeklyTradeGroups = remember(weeklyTrades) { TradeAnalytics.groupByAccountAndCurrency(weeklyTrades) }
    val weekSleep = remember(sleepRecords, weekStart, today, zone) {
        sleepRecords.filter { record ->
            val date = runCatching { Instant.ofEpochMilli(record.wakeTimeEpochMillis).atZone(zone).toLocalDate() }.getOrNull()
                ?: return@filter false
            !date.isBefore(weekStart) && !date.isAfter(today)
        }
    }
    val weekHabitValues = remember(habits, habitLogs, weekStart, today) {
        val targets = habits.associate { it.id to it.targetValue }
        habitLogs.asSequence()
            .filter { it.dateEpochDay in weekStart.toEpochDay()..today.toEpochDay() }
            .mapNotNull { log ->
                val target = targets[log.habitId] ?: return@mapNotNull null
                if (!target.isFinite() || target <= 0.0) return@mapNotNull null
                (log.value / target).coerceIn(0.0, 1.0) * 100.0
            }.toList()
    }
    val weekFocusMinutes = remember(focusSessions, weekStart, today, zone) {
        focusSessions.sumOf { session ->
            val ended = session.endedAtEpochMillis ?: return@sumOf 0L
            val date = runCatching { Instant.ofEpochMilli(session.startedAtEpochMillis).atZone(zone).toLocalDate() }.getOrNull()
                ?: return@sumOf 0L
            if (date.isBefore(weekStart) || date.isAfter(today) || ended <= session.startedAtEpochMillis) 0L
            else (ended - session.startedAtEpochMillis) / 60_000L
        }
    }
    val weekHydrationMl = remember(hydrationEntries, weekStart, today, zone) {
        hydrationEntries.sumOf { entry ->
            val date = runCatching { Instant.ofEpochMilli(entry.consumedAtEpochMillis).atZone(zone).toLocalDate() }.getOrNull()
                ?: return@sumOf 0L
            if (date.isBefore(weekStart) || date.isAfter(today)) 0L else entry.amountMl.toLong()
        }
    }

    var habitWeightText by remember { mutableStateOf(weights.habitAdherence.toString()) }
    var planWeightText by remember { mutableStateOf(weights.tradePlanAdherence.toString()) }
    var checklistWeightText by remember { mutableStateOf(weights.setupChecklistCompletion.toString()) }
    var weightError by remember { mutableStateOf(false) }
    var weightsSaved by remember { mutableStateOf(false) }
    var whatWorked by remember { mutableStateOf(currentWeekNotes?.whatWorked.orEmpty()) }
    var whatToImprove by remember { mutableStateOf(currentWeekNotes?.whatToImprove.orEmpty()) }
    var nextWeekPlan by remember { mutableStateOf(currentWeekNotes?.nextWeekPlan.orEmpty()) }
    var reviewError by remember { mutableStateOf(false) }
    var reviewSaved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val genericSaveError = stringResource(R.string.insights_save_error)

    LaunchedEffect(weights) {
        habitWeightText = weights.habitAdherence.toString()
        planWeightText = weights.tradePlanAdherence.toString()
        checklistWeightText = weights.setupChecklistCompletion.toString()
    }
    LaunchedEffect(currentWeekNotes?.weekStartEpochDay, currentWeekNotes?.updatedAtEpochMillis) {
        whatWorked = currentWeekNotes?.whatWorked.orEmpty()
        whatToImprove = currentWeekNotes?.whatToImprove.orEmpty()
        nextWeekPlan = currentWeekNotes?.nextWeekPlan.orEmpty()
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).testTag("life_trading_insights_screen"),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        Card {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Text(stringResource(R.string.insights_correlation_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.insights_period_30_days, DateFormatter.formatDate(startDate, localeTag), DateFormatter.formatDate(today, localeTag)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.insights_correlation_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (correlations.isEmpty()) {
                    Text(
                        stringResource(R.string.insights_no_account_trade_data),
                        modifier = Modifier.testTag("insights_correlation_empty"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    correlations.forEach { report ->
                        Column(
                            Modifier.fillMaxWidth().testTag("insights_account_" + report.accountAlias + "_" + report.currencyCode),
                            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                        ) {
                            Text(
                                stringResource(R.string.insights_account_currency, report.accountAlias, report.currencyCode),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            report.results.forEach { result -> CorrelationMetricRow(result) }
                        }
                    }
                }
            }
        }

        Card {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Text(stringResource(R.string.insights_discipline_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.insights_discipline_formula),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    score.scorePercent?.let { stringResource(R.string.insights_score_value, formatInsightNumber(it)) }
                        ?: stringResource(R.string.insights_score_insufficient),
                    modifier = Modifier.testTag("insights_discipline_score"),
                    style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Ltr),
                )
                score.components.forEach { component -> DisciplineComponentRow(component) }
                Text(stringResource(R.string.insights_weights_title), style = MaterialTheme.typography.labelLarge)
                WeightInput(
                    label = stringResource(R.string.insights_weight_habits),
                    tag = "insights_weight_habits",
                    value = habitWeightText,
                    onValueChange = { habitWeightText = it.take(3); weightError = false; weightsSaved = false },
                )
                WeightInput(
                    label = stringResource(R.string.insights_weight_plan),
                    tag = "insights_weight_plan",
                    value = planWeightText,
                    onValueChange = { planWeightText = it.take(3); weightError = false; weightsSaved = false },
                )
                WeightInput(
                    label = stringResource(R.string.insights_weight_checklist),
                    tag = "insights_weight_checklist",
                    value = checklistWeightText,
                    onValueChange = { checklistWeightText = it.take(3); weightError = false; weightsSaved = false },
                )
                Text(stringResource(R.string.insights_weights_sum_hint), style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = {
                        val h = parseWeight(habitWeightText)
                        val p = parseWeight(planWeightText)
                        val c = parseWeight(checklistWeightText)
                        val newWeights = runCatching {
                            require(h != null && p != null && c != null)
                            DisciplineWeights(h, p, c)
                        }.getOrNull()
                        if (newWeights == null) {
                            weightError = true
                            weightsSaved = false
                        } else {
                            scope.launch {
                                runCatching { onSaveWeights(newWeights) }
                                    .onSuccess { weightError = false; weightsSaved = true }
                                    .onFailure { weightError = true; weightsSaved = false }
                            }
                        }
                    },
                    modifier = Modifier.testTag("insights_weights_save"),
                ) { Text(stringResource(R.string.insights_save_weights)) }
                if (weightError) {
                    Text(
                        stringResource(R.string.insights_weights_invalid),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("insights_weights_error"),
                    )
                }
                if (weightsSaved) {
                    Text(stringResource(R.string.insights_weights_saved), color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Card {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Text(stringResource(R.string.insights_weekly_review_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(
                        R.string.insights_week_range,
                        DateFormatter.formatDate(weekStart, localeTag),
                        DateFormatter.formatDate(today, localeTag),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(stringResource(R.string.insights_weekly_trading_title), style = MaterialTheme.typography.labelLarge)
                if (weeklyTradeGroups.isEmpty()) {
                    Text(stringResource(R.string.insights_weekly_no_closed_trades), modifier = Modifier.testTag("insights_weekly_no_trades"))
                } else {
                    weeklyTradeGroups.forEach { group ->
                        val accountLabel = group.accountAlias
                            ?: stringResource(R.string.insights_unknown_account)
                        val currency = group.profitCurrencyCode
                            ?: stringResource(R.string.insights_unknown_currency)
                        val hasUnscored = group.summary.unscoredClosedTradeCount > 0 ||
                            group.summary.unknownCurrencyTradeCount > 0
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$accountLabel • $currency", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                if (hasUnscored || group.accountAlias.isNullOrBlank() || group.profitCurrencyCode.isNullOrBlank()) {
                                    stringResource(R.string.insights_weekly_pnl_incomplete)
                                } else {
                                    stringResource(R.string.insights_weekly_net_value, formatInsightNumber(group.summary.netProfit))
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                modifier = Modifier.testTag("insights_weekly_group_" + group.accountAlias + "_" + group.profitCurrencyCode),
                            )
                        }
                        Text(
                            stringResource(R.string.insights_weekly_trade_count, group.summary.closedTradeCount, group.summary.scoredTradeCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    stringResource(
                        R.string.insights_weekly_life_summary,
                        weekSleep.size,
                        weekHabitValues.size,
                        weekHabitValues.takeIf { it.isNotEmpty() }?.average()?.let(::formatInsightNumber)
                            ?: stringResource(R.string.insights_not_recorded),
                        weekFocusMinutes,
                        weekHydrationMl,
                    ),
                    modifier = Modifier.testTag("insights_weekly_life_summary"),
                    style = MaterialTheme.typography.bodySmall,
                )

                Text(stringResource(R.string.insights_weekly_prompt_what_worked), style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = whatWorked,
                    onValueChange = { whatWorked = it.take(WeeklyReviewDraft.MAX_NOTE_LENGTH); reviewError = false; reviewSaved = false },
                    modifier = Modifier.fillMaxWidth().testTag("insights_weekly_what_worked"),
                    minLines = 2,
                )
                Text(stringResource(R.string.insights_weekly_prompt_improve), style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = whatToImprove,
                    onValueChange = { whatToImprove = it.take(WeeklyReviewDraft.MAX_NOTE_LENGTH); reviewError = false; reviewSaved = false },
                    modifier = Modifier.fillMaxWidth().testTag("insights_weekly_what_to_improve"),
                    minLines = 2,
                )
                Text(stringResource(R.string.insights_weekly_prompt_next), style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = nextWeekPlan,
                    onValueChange = { nextWeekPlan = it.take(WeeklyReviewDraft.MAX_NOTE_LENGTH); reviewError = false; reviewSaved = false },
                    modifier = Modifier.fillMaxWidth().testTag("insights_weekly_next_plan"),
                    minLines = 2,
                )
                Button(
                    onClick = {
                        val draft = runCatching {
                            WeeklyReviewDraft(
                                weekStartEpochDay = weekStart.toEpochDay(),
                                whatWorked = whatWorked,
                                whatToImprove = whatToImprove,
                                nextWeekPlan = nextWeekPlan,
                                updatedAtEpochMillis = System.currentTimeMillis(),
                            )
                        }.getOrNull()
                        if (draft == null) {
                            reviewError = true
                        } else {
                            scope.launch {
                                runCatching { onSaveWeeklyReview(draft) }
                                    .onSuccess { reviewError = false; reviewSaved = true }
                                    .onFailure { reviewError = true; reviewSaved = false }
                            }
                        }
                    },
                    modifier = Modifier.testTag("insights_weekly_save"),
                ) { Text(stringResource(R.string.insights_weekly_save)) }
                if (reviewError) {
                    Text(genericSaveError, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("insights_weekly_error"))
                }
                if (reviewSaved) {
                    Text(stringResource(R.string.insights_weekly_saved), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Text(
            stringResource(R.string.insights_local_only_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(R.string.insights_backup_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("insights_backup_note"),
        )
    }
}

@Composable
private fun CorrelationMetricRow(result: ir.trader.journal.domain.trading.DailyCorrelationResult) {
    val label = when (result.feature) {
        LifeTradingFeature.SLEEP_MINUTES -> R.string.insights_feature_sleep
        LifeTradingFeature.HABIT_ATTAINMENT_PERCENT -> R.string.insights_feature_habits
        LifeTradingFeature.FOCUS_MINUTES -> R.string.insights_feature_focus
        LifeTradingFeature.HYDRATION_MILLILITRES -> R.string.insights_feature_hydration
    }
    val value = when (result.availability) {
        CorrelationAvailability.AVAILABLE -> stringResource(R.string.insights_correlation_value, formatInsightNumber(result.coefficient!!))
        CorrelationAvailability.INSUFFICIENT_SAMPLE -> stringResource(R.string.insights_correlation_small_sample)
        CorrelationAvailability.NO_VARIATION -> stringResource(R.string.insights_correlation_no_variation)
        CorrelationAvailability.NO_MATCHED_DAYS -> stringResource(R.string.insights_correlation_no_matches)
    }
    Column(
        Modifier.fillMaxWidth().testTag("insights_correlation_" + result.feature.name.lowercase(Locale.ROOT)),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(label), style = MaterialTheme.typography.bodyMedium)
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            stringResource(R.string.insights_correlation_sample, result.matchedDays, result.minimumDays, result.excludedUnscoredDays),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DisciplineComponentRow(component: DisciplineComponentResult) {
    val label = when (component.key) {
        "habit_adherence" -> R.string.insights_component_habits
        "trade_plan_adherence" -> R.string.insights_component_plan
        else -> R.string.insights_component_checklist
    }
    val score = component.scorePercent?.let { formatInsightNumber(it) + "%" }
        ?: stringResource(R.string.insights_component_insufficient)
    Row(
        Modifier.fillMaxWidth().testTag("insights_component_" + component.key),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(label), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.insights_component_sample, component.recordedObservations, component.minimumObservations, component.configuredWeight),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            score,
            modifier = Modifier.weight(0.65f),
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        )
    }
}

@Composable
private fun WeightInput(
    label: String,
    tag: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().testTag(tag),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
}

private fun parseWeight(value: String): Int? =
    PersianDigits.toAscii(value.trim()).toIntOrNull()?.takeIf { it in 0..100 }

private fun formatInsightNumber(value: Double): String =
    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
