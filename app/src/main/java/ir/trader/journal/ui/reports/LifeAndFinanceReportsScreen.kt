package ir.trader.journal.ui.reports

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderMetricCard
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.FinanceKind
import ir.trader.journal.domain.model.FinanceTransaction
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.WorkoutSession
import ir.trader.journal.domain.presentation.formatReportNumber
import java.time.ZoneId

private enum class ReportSection(val titleRes: Int) {
    TRADING(R.string.report_section_trading),
    LIFE(R.string.report_section_life),
    WELLNESS(R.string.report_section_wellness),
    FINANCE(R.string.report_section_finance),
}

@Composable
fun LifeAndFinanceReportsScreen(
    trades: List<TradeRecord>,
    sleepRecords: List<SleepRecord>,
    habits: List<Habit>,
    habitLogs: List<HabitLog>,
    workoutSessions: List<WorkoutSession>,
    hydrationEntries: List<HydrationEntry>,
    nutritionEntries: List<NutritionEntry>,
    focusSessions: List<FocusSession>,
    financeTransactions: List<FinanceTransaction>,
    timezoneId: String,
    isLoading: Boolean,
    enabledModules: Set<String> = AppModuleRegistry.ids,
    localeTag: String = "fa-IR",
    accountProfiles: List<TradingAccountProfile> = emptyList(),
) {
    val visibleSections = ReportSection.entries.filter { option ->
        when (option) {
            ReportSection.TRADING -> "trading" in enabledModules
            ReportSection.LIFE -> "sleep" in enabledModules || "habits" in enabledModules
            ReportSection.WELLNESS -> "fitness" in enabledModules || "study" in enabledModules
            ReportSection.FINANCE -> "personal" in enabledModules
        }
    }
    var section by remember(enabledModules) {
        mutableStateOf(visibleSections.firstOrNull() ?: ReportSection.TRADING)
    }
    val now = System.currentTimeMillis()
    val cutoff = now - 30L * 24L * 60L * 60L * 1000L
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val recentSleep = sleepRecords.filter { it.wakeTimeEpochMillis >= cutoff }
    val recentHabits = habitLogs.filter { log ->
        log.dateEpochDay >= java.time.Instant.ofEpochMilli(cutoff).atZone(zone).toLocalDate().toEpochDay()
    }
    val recentWorkouts = workoutSessions.filter { it.startedAtEpochMillis >= cutoff }
    val recentHydration = hydrationEntries.filter { it.consumedAtEpochMillis >= cutoff }
    val recentNutrition = nutritionEntries.filter { it.consumedAtEpochMillis >= cutoff }
    val recentFocus = focusSessions.filter { it.startedAtEpochMillis >= cutoff }
    val recentFinance = financeTransactions.filter { it.occurredAtEpochMillis >= cutoff }
    val activeHabits = habits.count { !it.isArchived }
    val completedHabitLogs = recentHabits.count { it.value > 0.0 }
    val averageSleepMinutes = recentSleep.takeIf { it.isNotEmpty() }?.map { it.durationMinutes }?.average()
    val completedWorkouts = recentWorkouts.count { it.endedAtEpochMillis != null }
    val workoutMinutes = recentWorkouts.sumOf { it.durationMinutes ?: 0L }
    val focusMinutes = recentFocus.sumOf { it.durationMinutes ?: 0L }
    val hydrationTotal = recentHydration.sumOf { it.amountMl.toLong() }
    val caloriesTotal = recentNutrition.mapNotNull { it.caloriesKcal }.takeIf { it.isNotEmpty() }?.sum()
    val financeByCurrency = recentFinance.groupBy { it.currencyCode }.toSortedMap()

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = TraderSpacing.lg, vertical = TraderSpacing.md),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        TraderSectionHeader(
            title = stringResource(R.string.report_screen_title),
            subtitle = stringResource(R.string.report_screen_subtitle),
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            visibleSections.forEach { item ->
                FilterChip(
                    selected = section == item,
                    onClick = { section = item },
                    modifier = Modifier.testTag("reports_section_" + item.name.lowercase()),
                    label = { Text(stringResource(item.titleRes)) },
                )
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            TraderStateHost(
                state = when {
                    visibleSections.isEmpty() -> TraderScreenState.Disabled(
                        stringResource(R.string.report_disabled_title),
                        stringResource(R.string.report_disabled_description),
                        "reports_disabled_empty",
                    )
                    isLoading -> TraderScreenState.Loading(stringResource(R.string.report_loading), "reports_loading")
                    section == ReportSection.LIFE &&
                        recentSleep.isEmpty() && activeHabits == 0 && recentHabits.isEmpty() ->
                        TraderScreenState.NoData(
                            stringResource(R.string.report_life_empty_title),
                            stringResource(R.string.report_life_empty_description),
                            "life_report_empty",
                        )
                    section == ReportSection.WELLNESS &&
                        recentWorkouts.isEmpty() && recentHydration.isEmpty() &&
                        recentNutrition.isEmpty() && recentFocus.isEmpty() ->
                        TraderScreenState.NoData(
                            stringResource(R.string.report_wellness_empty_title),
                            stringResource(R.string.report_wellness_empty_description),
                            "wellness_report_empty",
                        )
                    else -> TraderScreenState.Success
                },
            ) {
                if (section == ReportSection.TRADING) {
                    TradingReportsScreen(
                        trades = trades,
                        timezoneId = timezoneId,
                        isLoading = false,
                        localeTag = localeTag,
                        accountProfiles = accountProfiles,
                    )
                } else {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
                    ) {
                        when (section) {
                            ReportSection.TRADING -> Unit
                            ReportSection.LIFE -> LifeReportContent(
                                averageSleepMinutes = averageSleepMinutes,
                                activeHabits = activeHabits,
                                completedHabitLogs = completedHabitLogs,
                                sleepCount = recentSleep.size,
                                showSleep = "sleep" in enabledModules,
                                showHabits = "habits" in enabledModules,
                                localeTag = localeTag,
                            )
                            ReportSection.WELLNESS -> WellnessReportContent(
                                completedWorkouts = completedWorkouts,
                                workoutCount = recentWorkouts.size,
                                workoutMinutes = workoutMinutes,
                                hydrationMl = hydrationTotal,
                                nutritionCount = recentNutrition.size,
                                calories = caloriesTotal,
                                focusCount = recentFocus.size,
                                focusMinutes = focusMinutes,
                                showFitness = "fitness" in enabledModules,
                                showStudy = "study" in enabledModules,
                                localeTag = localeTag,
                            )
                            ReportSection.FINANCE -> FinanceReportContent(financeByCurrency, localeTag)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LifeReportContent(
    averageSleepMinutes: Double?,
    activeHabits: Int,
    completedHabitLogs: Int,
    sleepCount: Int,
    showSleep: Boolean,
    showHabits: Boolean,
    localeTag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
        if (showSleep) {
            MetricCard(stringResource(R.string.report_average_sleep), averageSleepMinutes?.let { formatDuration(it.toLong(), localeTag) } ?: stringResource(R.string.report_no_recorded_data))
            MetricCard(stringResource(R.string.report_recorded_nights), formatReportNumber(sleepCount, localeTag))
        }
        if (showHabits) {
            MetricCard(stringResource(R.string.report_active_habits), formatReportNumber(activeHabits, localeTag))
            MetricCard(stringResource(R.string.report_positive_habit_logs), formatReportNumber(completedHabitLogs, localeTag))
            Text(
                stringResource(R.string.report_habit_record_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WellnessReportContent(
    completedWorkouts: Int,
    workoutCount: Int,
    workoutMinutes: Long,
    hydrationMl: Long,
    nutritionCount: Int,
    calories: Double?,
    focusCount: Int,
    focusMinutes: Long,
    showFitness: Boolean,
    showStudy: Boolean,
    localeTag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
        if (showFitness) {
            MetricCard(stringResource(R.string.report_completed_workouts), stringResource(R.string.report_completed_count_of_total, formatReportNumber(completedWorkouts, localeTag), formatReportNumber(workoutCount, localeTag)))
            MetricCard(stringResource(R.string.report_recorded_workout_time), formatDuration(workoutMinutes, localeTag))
            MetricCard(stringResource(R.string.report_hydration_recorded), stringResource(R.string.report_hydration_milliliters, formatReportNumber(hydrationMl, localeTag)))
            MetricCard(stringResource(R.string.report_recorded_meals), formatReportNumber(nutritionCount, localeTag))
            MetricCard(stringResource(R.string.report_recorded_calories), calories?.let { stringResource(R.string.report_calories_kcal, formatReportNumber(it, localeTag)) } ?: stringResource(R.string.report_no_recorded_data))
        }
        if (showStudy) {
            MetricCard(stringResource(R.string.report_focus_sessions), formatReportNumber(focusCount, localeTag))
            MetricCard(stringResource(R.string.report_recorded_focus_time), formatDuration(focusMinutes, localeTag))
        }
    }
}

@Composable
private fun FinanceReportContent(byCurrency: Map<String, List<FinanceTransaction>>, localeTag: String) {
    if (byCurrency.isEmpty()) {
        TraderEmptyState(stringResource(R.string.report_finance_empty_title), stringResource(R.string.report_finance_empty_description), Modifier.testTag("finance_report_empty"))
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
        Text(
            stringResource(R.string.report_finance_currency_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        byCurrency.forEach { (currency, rows) ->
            val income = rows.filter { it.kind == FinanceKind.INCOME }.sumOf { it.amountMinor }
            val expense = rows.filter { it.kind == FinanceKind.EXPENSE }.sumOf { it.amountMinor }
            Card {
                Column(
                    Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    Text(currency, style = MaterialTheme.typography.titleMedium)
                    FinanceValue(stringResource(R.string.report_finance_income), income, localeTag)
                    FinanceValue(stringResource(R.string.report_finance_expense), expense, localeTag)
                    FinanceValue(stringResource(R.string.report_finance_net), income - expense, localeTag)
                    Text(stringResource(R.string.report_finance_transaction_count, formatReportNumber(rows.size, localeTag)), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun FinanceValue(label: String, amountMinor: Long, localeTag: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            formatReportNumber(amountMinor, localeTag),
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        )
    }
}

@Composable
private fun MetricCard(label: String, value: String) {
    TraderMetricCard(label = label, value = value)
}

@Composable
private fun formatDuration(minutes: Long, localeTag: String): String {
    val safeMinutes = minutes.coerceAtLeast(0L)
    val hours = safeMinutes / 60L
    val remainder = safeMinutes % 60L
    return if (hours == 0L) {
        stringResource(R.string.report_duration_minutes, formatReportNumber(remainder, localeTag))
    } else {
        stringResource(
            R.string.report_duration_hours_minutes,
            formatReportNumber(hours, localeTag),
            formatReportNumber(remainder, localeTag),
        )
    }
}

