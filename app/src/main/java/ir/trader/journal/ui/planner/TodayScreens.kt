package ir.trader.journal.ui.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.dashboard.DailyProgressRing
import ir.trader.journal.ui.dashboard.DailyTimeline
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.scheduling.nextPlannerTask
import ir.trader.journal.domain.scheduling.scheduledTasksForDate
import ir.trader.journal.domain.scheduling.summarizePlannerDay
import java.time.LocalDate

@Composable
fun TodayScreen(
    tasks: List<PlannerTask>,
    statuses: List<DailyTaskStatus>,
    date: LocalDate,
    localeTag: String,
    currentMinuteOfDay: Int,
    isLoading: Boolean = false,
    onOpenPlanner: () -> Unit,
    onOpenLife: () -> Unit = {},
    onOpenWellness: () -> Unit = {},
    onOpenPersonal: () -> Unit = {},
    plannerEnabled: Boolean = true,
    showLifeEntry: Boolean = true,
    lifeEntryLabel: String = "خواب و عادت‌ها",
    showWellnessEntry: Boolean = true,
    wellnessEntryLabel: String = "ورزش، آب، تغذیه و تمرکز",
    showPersonalEntry: Boolean = true,
    riskEvaluations: List<ir.trader.journal.domain.trading.RuleEvaluation> = emptyList(),
) {
    val dayTasks = scheduledTasksForDate(tasks, date)
    val summary = summarizePlannerDay(tasks, statuses, date)
    val nextTask = nextPlannerTask(tasks, statuses, date, currentMinuteOfDay)
    val dateLabel = remember(date, localeTag) { DateFormatter.longDate(date, localeTag) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        TraderSectionHeader(
            title = "امروز",
            subtitle = "نمای کلی برنامه و فعالیت‌های روزانه",
            modifier = Modifier.testTag("today_screen_header"),
        )
        Text(dateLabel, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ir.trader.journal.ui.trading.TradeRiskBanner(riskEvaluations)
        if (plannerEnabled) {
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxWidth().testTag("today_loading").semantics(mergeDescendants = true) {
                        contentDescription = "در حال بارگذاری اطلاعات روز"
                    },
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    Text("در حال بارگذاری اطلاعات روز…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TraderSkeletonBlock(modifier = Modifier.testTag("today_loading_hero"), height = 28.dp)
                    TraderSkeletonBlock(height = 72.dp)
                    TraderSkeletonBlock(height = 52.dp)
                }
            } else if (dayTasks.isEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TraderEmptyState(
                        title = "هنوز فعالیتی برای امروز برنامه‌ریزی نشده است.",
                        message = "برای ساختن برنامه روزانه، یک فعالیت اضافه کنید.",
                        modifier = Modifier.testTag("today_empty_state"),
                    )
                    Button(
                        onClick = onOpenPlanner,
                        modifier = Modifier.fillMaxWidth().testTag("today_open_planner"),
                    ) {
                        Text("افزودن فعالیت")
                    }
                }
            } else {
                Card {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DailyProgressRing(progressPercent = summary.progressPercent)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                        ) {
                            Text("پیشرفت امروز", style = MaterialTheme.typography.titleMedium)
                            Text("${summary.completed} از ${summary.total} فعالیت انجام شده")
                            Text("شروع‌شده: ${summary.started}  •  ردشده: ${summary.skipped}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Card {
                    Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        Text("اقدام بعدی", style = MaterialTheme.typography.titleMedium)
                        if (nextTask == null) {
                            Text("برای ادامه روز فعالیت باقی نمانده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Text(nextTask.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                nextTask.startMinuteOfDay?.let(::formatMinute) ?: "بدون ساعت مشخص",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Text("برنامه زمانی امروز", style = MaterialTheme.typography.titleMedium)
                DailyTimeline(
                    tasks = dayTasks,
                    statuses = statuses,
                    date = date,
                    currentMinuteOfDay = currentMinuteOfDay,
                )
                Button(onClick = onOpenPlanner, modifier = Modifier.fillMaxWidth().testTag("today_open_planner")) {
                    Text("رفتن به برنامه‌ریز")
                }
            }
        } else {
            Text(
                "ماژول برنامه‌ریزی غیرفعال است؛ برای فعال‌سازی دوباره به تنظیمات بروید.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showLifeEntry || showWellnessEntry || showPersonalEntry) {
            Text("بخش‌های زندگی", style = MaterialTheme.typography.titleMedium)
            if (showLifeEntry) {
                TodayEntryCard(
                    title = lifeEntryLabel,
                    description = "خواب، عادت‌ها و برنامه‌های شخصی",
                    testTag = "today_open_life",
                    onClick = onOpenLife,
                )
            }
            if (showWellnessEntry) {
                TodayEntryCard(
                    title = wellnessEntryLabel,
                    description = "تمرین، آب، تغذیه و تمرکز روزانه",
                    testTag = "today_open_wellness",
                    onClick = onOpenWellness,
                )
            }
            if (showPersonalEntry) {
                TodayEntryCard(
                    title = "رویدادها، درآمد و هزینه",
                    description = "مدیریت اتفاق‌ها و جریان مالی زندگی",
                    testTag = "today_open_personal",
                    onClick = onOpenPersonal,
                )
            }
        }
    }
}


@Composable
private fun TodayEntryCard(
    title: String,
    description: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp).testTag(testTag),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = TraderSpacing.lg, vertical = TraderSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text("←", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}
