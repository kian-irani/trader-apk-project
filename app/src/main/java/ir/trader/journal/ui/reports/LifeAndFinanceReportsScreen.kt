package ir.trader.journal.ui.reports

import ir.trader.journal.R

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderMetricCard
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderLoadingState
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
import ir.trader.journal.domain.model.WorkoutSession
import ir.trader.journal.domain.model.DisciplineWeights
import ir.trader.journal.domain.model.WeeklyReviewDraft
import java.text.NumberFormat
import java.time.ZoneId
import java.util.Locale

private enum class ReportSection(val title: String) {
    TRADING("ترید"),
    LIFE("زندگی"),
    WELLNESS("سلامت و ورزش"),
    FINANCE("مالی"),
    INSIGHTS(""),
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
    insightWeights: DisciplineWeights = DisciplineWeights(),
    weeklyReviewDrafts: List<WeeklyReviewDraft> = emptyList(),
    onSaveInsightWeights: suspend (DisciplineWeights) -> Unit = {},
    onSaveWeeklyReview: suspend (WeeklyReviewDraft) -> Unit = {},
) {
    val visibleSections = ReportSection.entries.filter { option ->
        when (option) {
            ReportSection.TRADING -> "trading" in enabledModules
            ReportSection.LIFE -> "sleep" in enabledModules || "habits" in enabledModules
            ReportSection.WELLNESS -> "fitness" in enabledModules || "study" in enabledModules
            ReportSection.FINANCE -> "personal" in enabledModules
            ReportSection.INSIGHTS -> "trading" in enabledModules &&
                ("sleep" in enabledModules || "habits" in enabledModules || "fitness" in enabledModules || "study" in enabledModules)
        }
    }
    var section by remember(enabledModules) {
        mutableStateOf(visibleSections.firstOrNull() ?: ReportSection.TRADING)
    }
    val now = System.currentTimeMillis()
    val cutoff = now - 30L * 24L * 60L * 60L * 1000L
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val recentSleep = sleepRecords.filter { it.wakeTimeEpochMillis in cutoff..now }
    val recentHabitStartEpochDay = java.time.Instant.ofEpochMilli(cutoff).atZone(zone).toLocalDate().toEpochDay()
    val todayEpochDay = java.time.Instant.ofEpochMilli(now).atZone(zone).toLocalDate().toEpochDay()
    val recentHabits = habitLogs.filter { log ->
        log.dateEpochDay in recentHabitStartEpochDay..todayEpochDay
    }
    val recentWorkouts = workoutSessions.filter { it.startedAtEpochMillis in cutoff..now }
    val recentHydration = hydrationEntries.filter { it.consumedAtEpochMillis in cutoff..now }
    val recentNutrition = nutritionEntries.filter { it.consumedAtEpochMillis in cutoff..now }
    val recentFocus = focusSessions.filter { session ->
        session.startedAtEpochMillis in cutoff..now &&
            session.endedAtEpochMillis?.let { it in session.startedAtEpochMillis..now } == true
    }
    val recentFinance = financeTransactions.filter { it.occurredAtEpochMillis in cutoff..now }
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
            title = "گزارش‌ها",
            subtitle = "شاخص‌ها فقط از داده‌های ثبت‌شده محاسبه می‌شوند؛ داده ناموجود تخمین زده نمی‌شود. بازه گزارش‌های زندگی، سلامت و مالی ۳۰ روز اخیر است.",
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
                    label = { Text(if (item == ReportSection.INSIGHTS) stringResource(R.string.insights_section_title) else item.title) },
                )
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (visibleSections.isEmpty()) {
                TraderEmptyState("گزارشی برای نمایش فعال نیست.", "برای مشاهده گزارش‌ها، یکی از ماژول‌های زندگی، سلامت یا معاملات را در تنظیمات فعال کنید.", Modifier.testTag("reports_disabled_empty"))
            } else if (isLoading) {
                TraderLoadingState("در حال بارگذاری داده‌ها…", testTag = "reports_loading")
            } else if (section == ReportSection.TRADING) {
                TradingReportsScreen(trades, timezoneId, false, localeTag = localeTag)
            } else if (section == ReportSection.INSIGHTS) {
                LifeTradingInsightsScreen(
                    trades = trades,
                    sleepRecords = recentSleep,
                    habits = habits,
                    habitLogs = recentHabits,
                    focusSessions = recentFocus,
                    hydrationEntries = recentHydration,
                    timezoneId = timezoneId,
                    localeTag = localeTag,
                    weights = insightWeights,
                    weeklyReviews = weeklyReviewDrafts,
                    nowEpochMillis = System.currentTimeMillis(),
                    onSaveWeights = onSaveInsightWeights,
                    onSaveWeeklyReview = onSaveWeeklyReview,
                )
            } else if (
                section == ReportSection.LIFE &&
                recentSleep.isEmpty() &&
                activeHabits == 0 &&
                recentHabits.isEmpty()
            ) {
                TraderEmptyState(
                    "هنوز داده‌ای برای گزارش زندگی ثبت نشده است.",
                    "با ثبت خواب یا تعریف عادت، گزارش این بخش به‌روز می‌شود.",
                    Modifier.testTag("life_report_empty"),
                )
            } else if (
                section == ReportSection.WELLNESS &&
                recentWorkouts.isEmpty() &&
                recentHydration.isEmpty() &&
                recentNutrition.isEmpty() &&
                recentFocus.isEmpty()
            ) {
                TraderEmptyState(
                    "هنوز داده‌ای برای گزارش سلامت و ورزش ثبت نشده است.",
                    "جلسه تمرین، آب، تغذیه یا تمرکز را ثبت کنید تا گزارش ساخته شود.",
                    Modifier.testTag("wellness_report_empty"),
                )
            } else {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
                ) {
                    when (section) {
                        ReportSection.TRADING -> Unit
                        ReportSection.INSIGHTS -> Unit
                        ReportSection.LIFE -> LifeReportContent(
                            averageSleepMinutes = averageSleepMinutes,
                            activeHabits = activeHabits,
                            completedHabitLogs = completedHabitLogs,
                            sleepCount = recentSleep.size,
                            showSleep = "sleep" in enabledModules,
                            showHabits = "habits" in enabledModules,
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
                        )
                        ReportSection.FINANCE -> FinanceReportContent(financeByCurrency)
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
) {
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
        if (showSleep) {
            MetricCard("میانگین خواب", averageSleepMinutes?.let { formatDuration(it.toLong()) } ?: "داده‌ای ثبت نشده")
            MetricCard("شب‌های ثبت‌شده", sleepCount.toString())
        }
        if (showHabits) {
            MetricCard("عادت‌های فعال", activeHabits.toString())
            MetricCard("ثبت‌های مثبت عادت در ۳۰ روز", completedHabitLogs.toString())
            Text(
                "ثبت مثبت عادت الزاماً به معنی رسیدن به هدف روزانه نیست؛ فقط تعداد رکوردهای دارای مقدار بیشتر از صفر نمایش داده می‌شود.",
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
) {
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
        if (showFitness) {
            MetricCard("جلسه‌های تمرین تکمیل‌شده", "$completedWorkouts از $workoutCount")
            MetricCard("زمان تمرین ثبت‌شده", formatDuration(workoutMinutes))
            MetricCard("آب و نوشیدنی ثبت‌شده", "$hydrationMl میلی‌لیتر")
            MetricCard("وعده‌های ثبت‌شده", nutritionCount.toString())
            MetricCard("کالری ثبت‌شده", calories?.let { number(it) + " کیلوکالری" } ?: "داده‌ای ثبت نشده")
        }
        if (showStudy) {
            MetricCard("جلسه‌های تمرکز", "$focusCount")
            MetricCard("زمان تمرکز ثبت‌شده", formatDuration(focusMinutes))
        }
    }
}

@Composable
private fun FinanceReportContent(byCurrency: Map<String, List<FinanceTransaction>>) {
    if (byCurrency.isEmpty()) {
        TraderEmptyState("تراکنش مالی در ۳۰ روز اخیر ثبت نشده است.", "پس از ثبت درآمد یا هزینه، جمع‌بندی هر ارز به‌صورت جداگانه نمایش داده می‌شود.", Modifier.testTag("finance_report_empty"))
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
        Text(
            "هر ارز جداگانه محاسبه می‌شود؛ مقادیر ارزهای متفاوت با یکدیگر جمع یا تبدیل نمی‌شوند. مبالغ به واحد خرد ذخیره‌شده نمایش داده می‌شوند.",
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
                    FinanceValue("درآمد", income)
                    FinanceValue("هزینه", expense)
                    FinanceValue("خالص", income - expense)
                    Text("تعداد تراکنش: ${rows.size}", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun FinanceValue(label: String, amountMinor: Long) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            number(amountMinor) ,
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        )
    }
}

@Composable
private fun MetricCard(label: String, value: String) {
    TraderMetricCard(label = label, value = value)
}

private fun formatDuration(minutes: Long): String {
    val safeMinutes = minutes.coerceAtLeast(0L)
    val hours = safeMinutes / 60L
    val remainder = safeMinutes % 60L
    return if (hours == 0L) "${remainder} دقیقه" else "${hours} ساعت و ${remainder} دقیقه"
}

private fun number(value: Number): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)
