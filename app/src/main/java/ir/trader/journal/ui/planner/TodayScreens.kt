package ir.trader.journal.ui.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.domain.sessions.MarketSessionClock
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.v2.TraderHeroCard
import ir.trader.journal.ui.components.v2.TraderSkeletonBlock
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.rememberDateFormatterResources
import ir.trader.journal.ui.dashboard.DailyTimeline
import ir.trader.journal.ui.trading.SessionClockCard
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.presentation.formatReportNumber
import ir.trader.journal.domain.scheduling.nextPlannerTask
import ir.trader.journal.domain.scheduling.scheduledTasksForDate
import ir.trader.journal.domain.scheduling.summarizePlannerDay
import java.time.Instant
import java.time.LocalDate

internal fun useTodayExpandedEntryGrid(screenWidthDp: Int): Boolean = screenWidthDp >= 600

internal fun useTodayExpandedTwoPane(screenWidthDp: Int): Boolean = screenWidthDp >= 840

@Composable
fun TodayScreen(
    tasks: List<PlannerTask>,
    statuses: List<DailyTaskStatus>,
    date: LocalDate,
    localeTag: String,
    currentMinuteOfDay: Int,
    sessionNow: Instant = Instant.now(),
    isLoading: Boolean = false,
    loadError: String? = null,
    onRetry: (() -> Unit)? = null,
    onOpenPlanner: () -> Unit,
    onOpenLife: () -> Unit = {},
    onOpenWellness: () -> Unit = {},
    onOpenPersonal: () -> Unit = {},
    plannerEnabled: Boolean = true,
    showLifeEntry: Boolean = true,
    lifeEntryLabel: String = "",
    showWellnessEntry: Boolean = true,
    wellnessEntryLabel: String = "",
    showPersonalEntry: Boolean = true,
    riskEvaluations: List<ir.trader.journal.domain.trading.RuleEvaluation> = emptyList(),
) {
    val dayTasks = scheduledTasksForDate(tasks, date)
    val summary = summarizePlannerDay(tasks, statuses, date)
    val nextTask = nextPlannerTask(tasks, statuses, date, currentMinuteOfDay)
    val dateFormatterResources = rememberDateFormatterResources()
    val dateLabel = remember(date, localeTag, dateFormatterResources) {
        DateFormatter.longDate(date, localeTag, dateFormatterResources)
    }
    val resolvedLifeEntryLabel = lifeEntryLabel.ifBlank { stringResource(R.string.today_life_entry_title) }
    val resolvedWellnessEntryLabel = wellnessEntryLabel.ifBlank { stringResource(R.string.today_wellness_entry_title) }
    val activeSession = MarketSessionClock.statuses(sessionNow).firstOrNull { it.isOpen }
    val activeSessionName = when (activeSession?.session?.id) {
        "london" -> stringResource(R.string.session_london)
        "new_york" -> stringResource(R.string.session_new_york)
        "tokyo" -> stringResource(R.string.session_tokyo)
        else -> null
    }
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val useExpandedEntryGrid = useTodayExpandedEntryGrid(screenWidthDp)
    val useExpandedTwoPane = useTodayExpandedTwoPane(screenWidthDp)
    val hasQuickEntries = showLifeEntry || showWellnessEntry || showPersonalEntry
    // Keep the single scroll position above the responsive branch so resizing does not reset Today.
    val screenScrollState = rememberScrollState()
    val heroTitle = if (activeSessionName != null) {
        stringResource(R.string.v2_today_active_session, activeSessionName)
    } else {
        stringResource(R.string.v2_today_next_step)
    }
    val heroHeadline = nextTask?.title ?: stringResource(R.string.v2_today_no_more_tasks)
    val heroSupporting = nextTask?.startMinuteOfDay?.let {
        stringResource(R.string.v2_today_task_time, formatMinute(it, localeTag))
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(screenScrollState).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        TraderSectionHeader(
            title = stringResource(R.string.today_title),
            subtitle = stringResource(R.string.today_subtitle),
            modifier = Modifier.testTag("today_screen_header"),
        )
        Text(
            dateLabel,
            modifier = Modifier.testTag("today_selected_date"),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ir.trader.journal.ui.trading.TradeRiskBanner(riskEvaluations)
        if (useExpandedTwoPane && hasQuickEntries) {
            Row(
                modifier = Modifier.fillMaxWidth().testTag("today_expanded_two_pane"),
                horizontalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("today_expanded_primary_pane"),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
                ) {
                    TodayPlannerContent(
                        dayTasks = dayTasks,
                        statuses = statuses,
                        date = date,
                        currentMinuteOfDay = currentMinuteOfDay,
                        localeTag = localeTag,
                        sessionNow = sessionNow,
                        isLoading = isLoading,
                        loadError = loadError,
                        onRetry = onRetry,
                        onOpenPlanner = onOpenPlanner,
                        plannerEnabled = plannerEnabled,
                        progressCompleted = summary.completed,
                        progressTotal = summary.total,
                        progressPercent = summary.progressPercent,
                        heroTitle = heroTitle,
                        heroHeadline = heroHeadline,
                        heroSupporting = heroSupporting,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("today_expanded_entries_pane"),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
                ) {
                    TodayQuickEntries(
                        lifeEntryLabel = resolvedLifeEntryLabel,
                        wellnessEntryLabel = resolvedWellnessEntryLabel,
                        showLifeEntry = showLifeEntry,
                        showWellnessEntry = showWellnessEntry,
                        showPersonalEntry = showPersonalEntry,
                        onOpenLife = onOpenLife,
                        onOpenWellness = onOpenWellness,
                        onOpenPersonal = onOpenPersonal,
                        useExpandedGrid = false,
                    )
                }
            }
        } else {
            TodayPlannerContent(
                dayTasks = dayTasks,
                statuses = statuses,
                date = date,
                currentMinuteOfDay = currentMinuteOfDay,
                localeTag = localeTag,
                sessionNow = sessionNow,
                isLoading = isLoading,
                loadError = loadError,
                onRetry = onRetry,
                onOpenPlanner = onOpenPlanner,
                plannerEnabled = plannerEnabled,
                progressCompleted = summary.completed,
                progressTotal = summary.total,
                progressPercent = summary.progressPercent,
                heroTitle = heroTitle,
                heroHeadline = heroHeadline,
                heroSupporting = heroSupporting,
            )
            TodayQuickEntries(
                lifeEntryLabel = resolvedLifeEntryLabel,
                wellnessEntryLabel = resolvedWellnessEntryLabel,
                showLifeEntry = showLifeEntry,
                showWellnessEntry = showWellnessEntry,
                showPersonalEntry = showPersonalEntry,
                onOpenLife = onOpenLife,
                onOpenWellness = onOpenWellness,
                onOpenPersonal = onOpenPersonal,
                useExpandedGrid = useExpandedEntryGrid,
            )
        }
    }
}


@Composable
private fun TodayPlannerContent(
    dayTasks: List<PlannerTask>,
    statuses: List<DailyTaskStatus>,
    date: LocalDate,
    currentMinuteOfDay: Int,
    localeTag: String,
    sessionNow: Instant,
    isLoading: Boolean,
    loadError: String?,
    onRetry: (() -> Unit)?,
    onOpenPlanner: () -> Unit,
    plannerEnabled: Boolean,
    progressCompleted: Int,
    progressTotal: Int,
    progressPercent: Int,
    heroTitle: String,
    heroHeadline: String,
    heroSupporting: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        if (plannerEnabled) {
            if (isLoading) {
                Column(
                    modifier = Modifier.fillMaxWidth().testTag("today_loading"),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    Text(stringResource(R.string.state_loading), style = MaterialTheme.typography.bodySmall)
                    TraderSkeletonBlock(
                        modifier = Modifier.testTag("today_loading_skeleton_header"),
                        height = 28.dp,
                    )
                    TraderSkeletonBlock(
                        modifier = Modifier.testTag("today_loading_skeleton_hero"),
                        height = 112.dp,
                    )
                    TraderSkeletonBlock(
                        modifier = Modifier.testTag("today_loading_skeleton_list"),
                        height = 72.dp,
                    )
                }
            } else if (loadError != null) {
                TraderStateHost(
                    state = TraderScreenState.Error(
                        message = loadError,
                        onRetry = onRetry,
                        testTag = "today_error",
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {}
            } else {
                TraderHeroCard(
                    title = heroTitle,
                    headline = heroHeadline,
                    progressPercent = progressPercent,
                    modifier = Modifier.testTag("today_hero"),
                    supporting = heroSupporting,
                ) {
                    SessionClockCard(
                        now = sessionNow,
                        modifier = Modifier.testTag("today_session_hours"),
                    )
                }
                if (progressTotal > 0) {
                    TodayProgressSummary(
                        completed = progressCompleted,
                        total = progressTotal,
                        progressPercent = progressPercent,
                        localeTag = localeTag,
                        modifier = Modifier.testTag("today_progress"),
                    )
                }
                if (dayTasks.isEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        TraderEmptyState(
                            title = stringResource(R.string.today_empty_title),
                            message = stringResource(R.string.today_empty_description),
                            modifier = Modifier.testTag("today_empty_state"),
                        )
                        Button(
                            onClick = onOpenPlanner,
                            modifier = Modifier.fillMaxWidth().testTag("today_open_planner"),
                        ) {
                            Text(stringResource(R.string.today_add_activity))
                        }
                    }
                } else {
                    Text(stringResource(R.string.today_schedule_title), style = MaterialTheme.typography.titleMedium)
                    DailyTimeline(
                        tasks = dayTasks,
                        statuses = statuses,
                        date = date,
                        currentMinuteOfDay = currentMinuteOfDay,
                    )
                    Button(onClick = onOpenPlanner, modifier = Modifier.fillMaxWidth().testTag("today_open_planner")) {
                        Text(stringResource(R.string.today_open_planner))
                    }
                }
            }
        } else {
            Text(
                stringResource(R.string.today_planner_disabled),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TodayQuickEntries(
    lifeEntryLabel: String,
    wellnessEntryLabel: String,
    showLifeEntry: Boolean,
    showWellnessEntry: Boolean,
    showPersonalEntry: Boolean,
    onOpenLife: () -> Unit,
    onOpenWellness: () -> Unit,
    onOpenPersonal: () -> Unit,
    useExpandedGrid: Boolean,
) {
    if (!showLifeEntry && !showWellnessEntry && !showPersonalEntry) return
    Text(stringResource(R.string.today_life_section_title), style = MaterialTheme.typography.titleMedium)
    if (useExpandedGrid) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TraderSpacing.md),
        ) {
            if (showLifeEntry) {
                TodayEntryCard(
                    title = lifeEntryLabel,
                    description = stringResource(R.string.today_life_entry_description),
                    icon = Icons.Rounded.Favorite,
                    testTag = "today_open_life",
                    onClick = onOpenLife,
                    modifier = Modifier.weight(1f),
                )
            }
            if (showWellnessEntry) {
                TodayEntryCard(
                    title = wellnessEntryLabel,
                    description = stringResource(R.string.today_wellness_entry_description),
                    icon = Icons.Rounded.FitnessCenter,
                    testTag = "today_open_wellness",
                    onClick = onOpenWellness,
                    modifier = Modifier.weight(1f),
                )
            }
            if (showPersonalEntry) {
                TodayEntryCard(
                    title = stringResource(R.string.today_personal_entry_title),
                    description = stringResource(R.string.today_personal_entry_description),
                    icon = Icons.Rounded.Person,
                    testTag = "today_open_personal",
                    onClick = onOpenPersonal,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    } else {
        if (showLifeEntry) {
            TodayEntryCard(
                title = lifeEntryLabel,
                description = stringResource(R.string.today_life_entry_description),
                icon = Icons.Rounded.Favorite,
                testTag = "today_open_life",
                onClick = onOpenLife,
            )
        }
        if (showWellnessEntry) {
            TodayEntryCard(
                title = wellnessEntryLabel,
                description = stringResource(R.string.today_wellness_entry_description),
                icon = Icons.Rounded.FitnessCenter,
                testTag = "today_open_wellness",
                onClick = onOpenWellness,
            )
        }
        if (showPersonalEntry) {
            TodayEntryCard(
                title = stringResource(R.string.today_personal_entry_title),
                description = stringResource(R.string.today_personal_entry_description),
                icon = Icons.Rounded.Person,
                testTag = "today_open_personal",
                onClick = onOpenPersonal,
            )
        }
    }
}

@Composable
private fun TodayProgressSummary(
    completed: Int,
    total: Int,
    progressPercent: Int,
    localeTag: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(stringResource(R.string.today_progress_title), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.today_progress_count, formatReportNumber(completed, localeTag), formatReportNumber(total, localeTag)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                stringResource(R.string.today_progress_percent, formatReportNumber(progressPercent, localeTag)),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun TodayEntryCard(
    title: String,
    description: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 76.dp).testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = TraderSpacing.lg, vertical = TraderSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(TraderSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.size(44.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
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
        }
    }
}
