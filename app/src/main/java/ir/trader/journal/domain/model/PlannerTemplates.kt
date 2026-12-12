package ir.trader.journal.domain.model

import java.time.LocalDate
import java.util.UUID

/** Monday is bit 0 and Sunday is bit 6, matching PlannerTask.repeatDaysMask. */
data class PlannerTemplateActivity(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val category: String = "general",
    val startMinuteOfDay: Int? = null,
    val durationMinutes: Int? = null,
    val priority: Int = 2,
    val daysMask: Int = 127,
) {
    init {
        require(id.isNotBlank() && title.isNotBlank() && category.isNotBlank())
        require(startMinuteOfDay == null || startMinuteOfDay in 0..1439)
        require(durationMinutes == null || durationMinutes in 1..1440)
        require(
            startMinuteOfDay == null || durationMinutes == null ||
                startMinuteOfDay + durationMinutes <= 1440,
        ) { "Planner template activities cannot cross midnight" }
        require(priority in 0..5 && daysMask in 1..127)
    }
}

data class PlannerTemplate(
    val id: String,
    val name: String,
    val description: String,
    val version: Int,
    val activities: List<PlannerTemplateActivity>,
    val isBuiltIn: Boolean = false,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    init {
        require(id.isNotBlank() && name.isNotBlank() && description.isNotBlank())
        require(version > 0 && activities.isNotEmpty() && activities.size <= 80)
        require(activities.map { it.id }.distinct().size == activities.size)
        require(updatedAtEpochMillis >= createdAtEpochMillis)
        activities.forEachIndexed { index, first ->
            val firstStart = first.startMinuteOfDay ?: return@forEachIndexed
            val firstEnd = firstStart + (first.durationMinutes ?: return@forEachIndexed)
            activities.drop(index + 1).forEach { second ->
                val secondStart = second.startMinuteOfDay ?: return@forEach
                val secondEnd = secondStart + (second.durationMinutes ?: return@forEach)
                val sameDay = first.daysMask and second.daysMask != 0
                require(!sameDay || firstStart >= secondEnd || secondStart >= firstEnd) {
                    "Planner template activities cannot overlap on the same weekday"
                }
            }
        }
    }
}

/** A local-time window; duration may cross midnight and daysMask uses Monday=bit 0. */
data class PlannerTimeWindow(
    val id: String,
    val label: String,
    val daysMask: Int,
    val startMinuteOfDay: Int,
    val durationMinutes: Int,
) {
    init {
        require(id.isNotBlank() && label.isNotBlank())
        require(daysMask in 1..127)
        require(startMinuteOfDay in 0..1439 && durationMinutes in 1..1440)
    }
}

/** Typed local routine constraints used only for preview; they never mutate existing activities. */
data class PlannerRoutineConstraints(
    val timezoneId: String,
    val wakeTimeLocal: String,
    val sleepTimeLocal: String,
    val trainingDaysMask: Int,
    val tradingWindows: List<PlannerTimeWindow> = emptyList(),
) {
    init {
        require(runCatching { java.time.ZoneId.of(timezoneId) }.isSuccess)
        require(wakeTimeLocal.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")))
        require(sleepTimeLocal.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")))
        require(trainingDaysMask in 0..127)
        require(tradingWindows.map { it.id }.distinct().size == tradingWindows.size)
        require(tradingWindows.size <= 8)
    }
}

enum class PlannerGenerationConflictReason {
    EXISTING_ACTIVITY,
    OUTSIDE_AWAKE_WINDOW,
    NON_TRAINING_DAY,
    OUTSIDE_TRADING_WINDOW,
}

data class PlannerGenerationConflict(
    val proposed: PlannerTask,
    val existing: PlannerTask,
    val reason: PlannerGenerationConflictReason = PlannerGenerationConflictReason.EXISTING_ACTIVITY,
)

data class PlannerGenerationPreview(
    val templateId: String,
    val templateName: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val tasksToUpsert: List<PlannerTask>,
    val taskIdsToDelete: List<String>,
    val replacedTaskIds: List<String>,
    val protectedTaskIds: List<String>,
    val conflicts: List<PlannerGenerationConflict>,
    val remindersToCreateCount: Int = 0,
    val remindersToUpdateCount: Int = 0,
    val remindersToCancelCount: Int = 0,
    val reminderImpactAvailable: Boolean = false,
) {
    val canApply: Boolean get() = tasksToUpsert.isNotEmpty() || taskIdsToDelete.isNotEmpty()
    val createCount: Int get() = tasksToUpsert.size - replacedTaskIds.size
    val replaceCount: Int get() = replacedTaskIds.size
}

object PlannerTaskFingerprint {
    fun compute(task: PlannerTask): String {
        val canonical = listOf(
            task.id,
            task.title,
            task.description.orEmpty(),
            task.category,
            task.scheduledDateEpochDay?.toString().orEmpty(),
            task.startMinuteOfDay?.toString().orEmpty(),
            task.durationMinutes?.toString().orEmpty(),
            task.priority.toString(),
            task.repeatDaysMask.toString(),
            task.isEnabled.toString(),
        ).joinToString("\u001f")
        val bytes = java.security.MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun isUntouchedGenerated(task: PlannerTask): Boolean {
        val sourceId = task.generatedFromTemplateId ?: return false
        val sourceVersion = task.generatedFromTemplateVersion ?: return false
        val savedFingerprint = task.generatedFingerprint ?: return false
        return sourceId.isNotBlank() && sourceVersion > 0 &&
            savedFingerprint == compute(task)
    }
}

/** Stable built-ins; user-created templates are stored separately and never overwrite these. */
fun defaultPlannerTemplates(): List<PlannerTemplate> {
    val now = 1L
    fun activity(
        id: String,
        title: String,
        category: String,
        start: Int?,
        duration: Int?,
        days: Int = 127,
        priority: Int = 3,
    ) = PlannerTemplateActivity(
        id = id,
        title = title,
        category = category,
        startMinuteOfDay = start,
        durationMinutes = duration,
        daysMask = days,
        priority = priority,
    )
    val weekdays = 0b0011111
    val weekend = 0b1100000
    return listOf(
        PlannerTemplate(
            id = "builtin:trading-day",
            name = "روز معاملاتی",
            description = "آماده‌سازی، تمرین، بررسی بازار و ثبت ژورنال",
            version = 1,
            isBuiltIn = true,
            createdAtEpochMillis = now,
            activities = listOf(
                activity("prepare", "آماده‌سازی روز", "planning", 8 * 60, 30, weekdays, 4),
                activity("practice", "تمرین و مرور سناریو", "trading", 9 * 60, 45, weekdays, 3),
                activity("market-review", "بررسی بازار", "trading", 11 * 60 + 30, 45, weekdays, 4),
                activity("journal", "ثبت ژورنال و جمع‌بندی", "trading", 20 * 60, 20, weekdays, 3),
            ),
        ),
        PlannerTemplate(
            id = "builtin:pre-market",
            name = "آمادگی پیش از بازار",
            description = "آماده‌سازی، تقویم خبر و سناریوهای روز",
            version = 1,
            isBuiltIn = true,
            createdAtEpochMillis = now,
            activities = listOf(
                activity("pre-check", "بررسی تقویم و شرایط بازار", "trading", 10 * 60, 25, weekdays, 4),
                activity("pre-scenarios", "آماده‌سازی سناریوها", "planning", 10 * 60 + 30, 30, weekdays, 4),
            ),
        ),
        PlannerTemplate(
            id = "builtin:post-market",
            name = "جمع‌بندی پس از بازار",
            description = "ثبت معاملات، مرور اجرای برنامه و بستن روز",
            version = 1,
            isBuiltIn = true,
            createdAtEpochMillis = now,
            activities = listOf(
                activity("post-journal", "ثبت معاملات و ژورنال", "trading", 19 * 60 + 30, 25, weekdays, 4),
                activity("post-review", "مرور خطاها و نتیجه روز", "planning", 20 * 60, 25, weekdays, 3),
            ),
        ),
        PlannerTemplate(
            id = "builtin:no-trade",
            name = "روز بدون معامله",
            description = "تمرکز روی یادگیری، بازبینی و فعالیت‌های شخصی",
            version = 1,
            isBuiltIn = true,
            createdAtEpochMillis = now,
            activities = listOf(
                activity("review", "بازبینی معاملات گذشته", "trading", 9 * 60, 40, 127),
                activity("backtest", "بک‌تست و تمرین", "trading", 10 * 60, 60, 127),
                activity("learning", "یادگیری و مطالعه", "study", 16 * 60, 45, 127),
            ),
        ),
        PlannerTemplate(
            id = "builtin:practice",
            name = "تمرین و بک‌تست",
            description = "برنامه سبک برای توسعه مهارت و بررسی داده‌های ثبت‌شده",
            version = 1,
            isBuiltIn = true,
            createdAtEpochMillis = now,
            activities = listOf(
                activity("warmup", "مرور قوانین و آماده‌سازی", "trading", 9 * 60, 20, weekdays, 4),
                activity("backtest", "بک‌تست هدفمند", "trading", 9 * 60 + 30, 60, weekdays, 4),
                activity("notes", "ثبت نتیجه و خطاها", "trading", 11 * 60, 20, weekdays, 3),
            ),
        ),
        PlannerTemplate(
            id = "builtin:rest",
            name = "روز استراحت",
            description = "بدون پنجره معاملاتی؛ مناسب بازیابی و امور شخصی",
            version = 1,
            isBuiltIn = true,
            createdAtEpochMillis = now,
            activities = listOf(
                activity("walk", "پیاده‌روی یا تحرک سبک", "wellness", 10 * 60, 30, weekend),
                activity("family", "زمان آزاد و خانواده", "personal", 12 * 60, 90, weekend),
            ),
        ),
        PlannerTemplate(
            id = "builtin:personal",
            name = "روز شخصی",
            description = "برای کارهای ثابت و برنامه شخصی",
            version = 1,
            isBuiltIn = true,
            createdAtEpochMillis = now,
            activities = listOf(
                activity("priority", "مهم‌ترین کار روز", "personal", 9 * 60, 60, 127, 5),
                activity("admin", "پیگیری کارهای عقب‌مانده", "personal", 11 * 60, 30, 127, 3),
                activity("review", "جمع‌بندی روز", "planning", 19 * 60, 15, 127, 2),
            ),
        ),
    )
}
