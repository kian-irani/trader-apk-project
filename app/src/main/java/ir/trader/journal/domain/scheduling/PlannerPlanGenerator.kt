package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerGenerationConflict
import ir.trader.journal.domain.model.PlannerGenerationPreview
import ir.trader.journal.domain.model.PlannerGenerationConflictReason
import ir.trader.journal.domain.model.PlannerRoutineConstraints
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.PlannerTaskFingerprint
import ir.trader.journal.domain.model.PlannerTemplate
import java.time.LocalDate
import java.util.UUID

/**
 * Builds a deterministic, side-effect-free preview. The current day and past dates are never
 * regenerated; only untouched future tasks created by this same template may be replaced.
 */
object PlannerPlanGenerator {
    private val protectedStates = setOf(
        DailyTaskState.STARTED,
        DailyTaskState.DONE,
        DailyTaskState.SKIPPED,
        DailyTaskState.CANCELLED,
        DailyTaskState.RESCHEDULED,
    )

    fun preview(
        template: PlannerTemplate,
        existingTasks: List<PlannerTask>,
        statuses: List<DailyTaskStatus>,
        startDate: LocalDate,
        dayCount: Int,
        today: LocalDate,
        generatedAtEpochMillis: Long,
        routineConstraints: PlannerRoutineConstraints? = null,
        existingReminders: List<Reminder>? = null,
    ): PlannerGenerationPreview {
        require(dayCount in 1..31)
        require(generatedAtEpochMillis > 0L)
        val endDate = startDate.plusDays((dayCount - 1).toLong())
        val startEpoch = startDate.toEpochDay()
        val endEpoch = endDate.toEpochDay()
        val statusByTaskDate = statuses.associateBy { it.taskId to it.dateEpochDay }
        val dateRange = (0 until dayCount).map { startDate.plusDays(it.toLong()) }
        val eligibleDates = dateRange.filter { it.isAfter(today) }
        val existingInRange = existingTasks.filter { task ->
            val date = task.scheduledDateEpochDay
            date != null && date in startEpoch..endEpoch
        }
        val protectedIds = linkedSetOf<String>()
        val deletions = linkedSetOf<String>()
        val replacements = linkedSetOf<String>()
        val upserts = linkedMapOf<String, PlannerTask>()
        val conflicts = mutableListOf<PlannerGenerationConflict>()

        fun taskIsProtected(task: PlannerTask): Boolean {
            val dateEpoch = task.scheduledDateEpochDay ?: return true
            if (dateEpoch <= today.toEpochDay()) return true
            if (!PlannerTaskFingerprint.isUntouchedGenerated(task)) return true
            val status = statusByTaskDate[task.id to dateEpoch]
            return status != null && (status.state in protectedStates || status.note?.isNotBlank() == true)
        }

        val existingById = existingInRange.associateBy { it.id }
        val replacementCandidates = existingInRange.filter {
            it.generatedFromTemplateId == template.id && it.scheduledDateEpochDay?.let { day -> day > today.toEpochDay() } == true
        }
        replacementCandidates.forEach { task ->
            if (taskIsProtected(task)) protectedIds += task.id
            else deletions += task.id
        }

        eligibleDates.forEach { date ->
            val dayBit = 1 shl (date.dayOfWeek.value - 1)
            template.activities.filter { it.daysMask and dayBit != 0 }.forEach { activity ->
                val id = UUID.nameUUIDFromBytes(
                    "${template.id}|${date.toEpochDay()}|${activity.id}".toByteArray(Charsets.UTF_8),
                ).toString()
                val draft = PlannerTask(
                    id = id,
                    title = activity.title,
                    description = activity.description,
                    category = activity.category,
                    scheduledDateEpochDay = date.toEpochDay(),
                    startMinuteOfDay = activity.startMinuteOfDay,
                    durationMinutes = activity.durationMinutes,
                    priority = activity.priority,
                    repeatDaysMask = 0,
                    isEnabled = true,
                    createdAtEpochMillis = generatedAtEpochMillis,
                    updatedAtEpochMillis = generatedAtEpochMillis,
                )
                val fingerprint = PlannerTaskFingerprint.compute(draft)
                val candidate = draft.copy(
                    generatedFromTemplateId = template.id,
                    generatedFromTemplateVersion = template.version,
                    generatedFingerprint = fingerprint,
                )
                val sameId = existingById[id]
                if (sameId != null) {
                    val replaceable = sameId.id in deletions
                    if (!replaceable) {
                        protectedIds += sameId.id
                        return@forEach
                    }
                }
                val routineConflict = routineConstraints?.let { routineConflict(candidate, date, it) }
                if (routineConflict != null) {
                    val (reason, label) = routineConflict
                    val constraintTask = PlannerTask(
                        id = "constraint:${reason.name.lowercase()}:${date.toEpochDay()}",
                        title = label,
                        category = "routine_constraint",
                        scheduledDateEpochDay = date.toEpochDay(),
                        startMinuteOfDay = candidate.startMinuteOfDay,
                        durationMinutes = candidate.durationMinutes,
                        priority = 5,
                        createdAtEpochMillis = generatedAtEpochMillis,
                        updatedAtEpochMillis = generatedAtEpochMillis,
                    )
                    conflicts += PlannerGenerationConflict(candidate, constraintTask, reason)
                    if (sameId != null) {
                        deletions.remove(sameId.id)
                        protectedIds += sameId.id
                    }
                    return@forEach
                }
                val overlap = existingInRange.firstOrNull { existing ->
                    existing.id != id &&
                        existing.id !in deletions &&
                        existing.scheduledDateEpochDay == date.toEpochDay() &&
                        overlaps(candidate, existing)
                }
                if (overlap != null) {
                    conflicts += PlannerGenerationConflict(candidate, overlap)
                    if (sameId != null) {
                        // Do not remove an existing generated task when its replacement conflicts.
                        deletions.remove(sameId.id)
                        protectedIds += sameId.id
                    }
                    return@forEach
                }
                upserts[id] = candidate
                if (sameId != null) {
                    deletions.remove(id)
                    replacements += id
                }
            }
        }

        // Untouched generated items whose slot disappeared from a newer template are safely removed.
        replacementCandidates.filter { it.id !in upserts }.forEach { task ->
            if (task.id !in protectedIds) deletions += task.id
        }

        val reminderChanges = if (existingReminders == null) null else routineConstraints?.let { routine ->
            val finalTasks = existingTasks.filterNot { it.id in deletions } + upserts.values
            PlannerReminderReconciler.reconcile(
                existing = existingReminders,
                tasks = finalTasks,
                statuses = statuses,
                zoneId = java.time.ZoneId.of(routine.timezoneId),
                nowEpochMillis = generatedAtEpochMillis,
            )
        }
        return PlannerGenerationPreview(
            templateId = template.id,
            templateName = template.name,
            startDate = startDate,
            endDate = endDate,
            tasksToUpsert = upserts.values.toList(),
            taskIdsToDelete = deletions.toList(),
            replacedTaskIds = replacements.toList(),
            protectedTaskIds = protectedIds.toList(),
            conflicts = conflicts,
            remindersToCreateCount = reminderChanges?.createdCount ?: 0,
            remindersToUpdateCount = reminderChanges?.updatedCount ?: 0,
            remindersToCancelCount = reminderChanges?.removedCount ?: 0,
            reminderImpactAvailable = reminderChanges != null,
        )
    }

    private fun routineConflict(
        task: PlannerTask,
        date: LocalDate,
        routine: PlannerRoutineConstraints,
    ): Pair<PlannerGenerationConflictReason, String>? {
        val start = task.startMinuteOfDay ?: return null
        val duration = task.durationMinutes ?: return null
        val end = start + duration
        val wake = java.time.LocalTime.parse(routine.wakeTimeLocal).toSecondOfDay() / 60
        val sleep = java.time.LocalTime.parse(routine.sleepTimeLocal).toSecondOfDay() / 60
        val insideAwakeWindow = if (wake < sleep) {
            start >= wake && end <= sleep
        } else {
            start >= wake || end <= sleep
        }
        if (!insideAwakeWindow) {
            return PlannerGenerationConflictReason.OUTSIDE_AWAKE_WINDOW to "بیرون از بازه بیداری"
        }

        if (task.category.lowercase() in setOf("training", "workout", "fitness", "exercise")) {
            val dayBit = 1 shl (date.dayOfWeek.value - 1)
            if (routine.trainingDaysMask and dayBit == 0) {
                return PlannerGenerationConflictReason.NON_TRAINING_DAY to "روز انتخاب‌شده برای تمرین نیست"
            }
        }

        if (task.category.equals("trading", ignoreCase = true) && routine.tradingWindows.isNotEmpty()) {
            val fitsWindow = routine.tradingWindows.any { window ->
                val windowEnd = window.startMinuteOfDay + window.durationMinutes
                val todayBit = 1 shl (date.dayOfWeek.value - 1)
                val todaySegmentEnd = minOf(windowEnd, 1440)
                val fitsToday = window.daysMask and todayBit != 0 &&
                    start >= window.startMinuteOfDay && end <= todaySegmentEnd
                val previousDate = date.minusDays(1)
                val previousBit = 1 shl (previousDate.dayOfWeek.value - 1)
                val afterMidnightEnd = windowEnd - 1440
                val fitsAfterMidnight = windowEnd > 1440 &&
                    window.daysMask and previousBit != 0 &&
                    start >= 0 && end <= afterMidnightEnd
                fitsToday || fitsAfterMidnight
            }
            if (!fitsWindow) {
                return PlannerGenerationConflictReason.OUTSIDE_TRADING_WINDOW to "خارج از پنجره معاملاتی تنظیم‌شده"
            }
        }
        return null
    }

    private fun overlaps(first: PlannerTask, second: PlannerTask): Boolean {
        val firstStart = first.startMinuteOfDay ?: return false
        val secondStart = second.startMinuteOfDay ?: return false
        val firstDuration = first.durationMinutes ?: return false
        val secondDuration = second.durationMinutes ?: return false
        return firstStart < secondStart + secondDuration &&
            secondStart < firstStart + firstDuration
    }
}
