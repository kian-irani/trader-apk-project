package ir.trader.journal.data.backup

import ir.trader.journal.data.local.CalendarEventEntity
import ir.trader.journal.data.local.DailyTaskStatusEntity
import ir.trader.journal.data.local.ExerciseSetEntity
import ir.trader.journal.data.local.FinanceTransactionEntity
import ir.trader.journal.data.local.FocusSessionEntity
import ir.trader.journal.data.local.HabitEntity
import ir.trader.journal.data.local.HabitLogEntity
import ir.trader.journal.data.local.HydrationEntryEntity
import ir.trader.journal.data.local.Mt5NotificationInboxEntity
import ir.trader.journal.data.local.Mt5TradeIdentityEntity
import ir.trader.journal.data.local.NutritionEntryEntity
import ir.trader.journal.data.local.PlannerTaskEntity
import ir.trader.journal.data.local.PlannerTemplateEntity
import ir.trader.journal.data.local.SleepRecordEntity
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TradeEditHistoryEntity
import ir.trader.journal.data.local.TradeSetupEntity
import ir.trader.journal.data.local.TradingPeriodGoalEntity
import ir.trader.journal.data.local.TradingAccountProfileEntity
import ir.trader.journal.data.local.TradingInstrumentProfileEntity
import ir.trader.journal.data.local.WorkoutPlanEntity
import ir.trader.journal.data.local.WorkoutSessionEntity
import ir.trader.journal.data.repository.ReminderBackupSnapshot
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.ReminderLog
import ir.trader.journal.domain.model.ReminderOutcome
import org.json.JSONArray
import org.json.JSONObject

data class FullAppBackupPayload(
    val room: FullAppRoomSnapshot,
    val reminders: ReminderBackupSnapshot,
)

/**
 * Portable, versioned JSON envelope for all Native app user data.
 * Password encryption is applied by the companion encrypted helpers.
 */
object FullAppBackupCodec {
    private const val FORMAT = "life-trading-assistant-full-backup"
    const val SCHEMA_VERSION = 12
    private const val MAX_JSON_CHARS = 10_000_000

    fun encode(payload: FullAppBackupPayload): String {
        val room = payload.room
        val reminders = payload.reminders
        val encoded = JSONObject()
            .put("format", FORMAT)
            .put("schemaVersion", SCHEMA_VERSION)
            .put("exportedAtEpochMillis", room.exportedAtEpochMillis)
            .put("room", JSONObject()
                .put("plannerTasks", JSONArray().apply { room.plannerTasks.forEach { put(it.toJson()) } })
                .put("dailyTaskStatuses", JSONArray().apply { room.dailyTaskStatuses.forEach { put(it.toJson()) } })
                .put("sleepRecords", JSONArray().apply { room.sleepRecords.forEach { put(it.toJson()) } })
                .put("habits", JSONArray().apply { room.habits.forEach { put(it.toJson()) } })
                .put("habitLogs", JSONArray().apply { room.habitLogs.forEach { put(it.toJson()) } })
                .put("tradeRecords", JSONArray().apply { room.tradeRecords.forEach { put(it.toJson()) } })
                .put("tradingAccountProfiles", JSONArray().apply { room.tradingAccountProfiles.forEach { put(it.toJson()) } })
                .put("tradingInstrumentProfiles", JSONArray().apply { room.tradingInstrumentProfiles.forEach { put(it.toJson()) } })
                .put("tradeEditHistory", JSONArray().apply { room.tradeEditHistory.forEach { put(it.toJson()) } })
                .put("tradeSetups", JSONArray().apply { room.tradeSetups.forEach { put(it.toJson()) } })
                .put("tradingPeriodGoals", JSONArray().apply { room.tradingPeriodGoals.forEach { put(it.toJson()) } })
                .put("workoutPlans", JSONArray().apply { room.workoutPlans.forEach { put(it.toJson()) } })
                .put("workoutSessions", JSONArray().apply { room.workoutSessions.forEach { put(it.toJson()) } })
                .put("exerciseSets", JSONArray().apply { room.exerciseSets.forEach { put(it.toJson()) } })
                .put("hydrationEntries", JSONArray().apply { room.hydrationEntries.forEach { put(it.toJson()) } })
                .put("nutritionEntries", JSONArray().apply { room.nutritionEntries.forEach { put(it.toJson()) } })
                .put("focusSessions", JSONArray().apply { room.focusSessions.forEach { put(it.toJson()) } })
                .put("calendarEvents", JSONArray().apply { room.calendarEvents.forEach { put(it.toJson()) } })
                .put("financeTransactions", JSONArray().apply { room.financeTransactions.forEach { put(it.toJson()) } })
                .put("mt5InboxEvents", JSONArray().apply { room.mt5InboxEvents.forEach { put(it.toJson()) } })
                .put("mt5TradeIdentities", JSONArray().apply { room.mt5TradeIdentities.forEach { put(it.toJson()) } })
                .put("plannerTemplates", JSONArray().apply { room.plannerTemplates.forEach { put(it.toJson()) } }),
            )
            .put("reminders", JSONArray().apply { reminders.reminders.forEach { put(it.toJson()) } })
            .put("reminderLogs", JSONArray().apply { reminders.logs.forEach { put(it.toJson()) } })
            .toString()
        require(encoded.length <= MAX_JSON_CHARS) { "Backup JSON exceeds the supported size limit" }
        return encoded
    }

    fun decode(json: String): FullAppBackupPayload {
        require(json.isNotBlank() && json.length <= MAX_JSON_CHARS) { "Backup JSON is empty or too large" }
        val root = try {
            JSONObject(json)
        } catch (error: Exception) {
            throw IllegalArgumentException("Backup JSON is malformed", error)
        }
        require(root.getString("format") == FORMAT) { "Unsupported backup format" }
        val schemaVersion = root.getInt("schemaVersion")
        require(schemaVersion in 1..SCHEMA_VERSION) { "Unsupported backup schema version" }
        val exportedAt = root.getLong("exportedAtEpochMillis")
        val room = root.getJSONObject("room")
        val snapshot = FullAppRoomSnapshot(
            exportedAtEpochMillis = exportedAt,
            plannerTasks = room.getJSONArray("plannerTasks").decodeItems { toPlannerTask() },
            dailyTaskStatuses = room.getJSONArray("dailyTaskStatuses").decodeItems { toDailyTaskStatus() },
            sleepRecords = room.getJSONArray("sleepRecords").decodeItems { toSleepRecord() },
            habits = room.getJSONArray("habits").decodeItems { toHabit() },
            habitLogs = room.getJSONArray("habitLogs").decodeItems { toHabitLog() },
            tradeRecords = room.getJSONArray("tradeRecords").decodeItems { toTradeRecord() }.map { trade ->
                if (schemaVersion >= 12) trade else trade.copy(accountProfileId = null, instrumentProfileId = null)
            },
            tradingAccountProfiles = if (schemaVersion >= 12) {
                room.getJSONArray("tradingAccountProfiles").decodeItems { toTradingAccountProfile() }
            } else emptyList(),
            tradingInstrumentProfiles = if (schemaVersion >= 12) {
                room.getJSONArray("tradingInstrumentProfiles").decodeItems { toTradingInstrumentProfile() }
            } else emptyList(),
            workoutPlans = room.getJSONArray("workoutPlans").decodeItems { toWorkoutPlan() },
            workoutSessions = room.getJSONArray("workoutSessions").decodeItems { toWorkoutSession() },
            exerciseSets = room.getJSONArray("exerciseSets").decodeItems { toExerciseSet() },
            hydrationEntries = room.getJSONArray("hydrationEntries").decodeItems { toHydrationEntry() },
            nutritionEntries = room.getJSONArray("nutritionEntries").decodeItems { toNutritionEntry() },
            focusSessions = room.getJSONArray("focusSessions").decodeItems { toFocusSession() },
            calendarEvents = room.getJSONArray("calendarEvents").decodeItems { toCalendarEvent() },
            financeTransactions = room.getJSONArray("financeTransactions").decodeItems { toFinanceTransaction() },
            mt5InboxEvents = room.getJSONArray("mt5InboxEvents").decodeItems { toMt5InboxEvent() },
            mt5TradeIdentities = (room.optJSONArray("mt5TradeIdentities") ?: JSONArray()).decodeItems { toMt5TradeIdentity() },
            plannerTemplates = (room.optJSONArray("plannerTemplates") ?: JSONArray()).decodeItems { toPlannerTemplate() },
            tradeSetups = (room.optJSONArray("tradeSetups") ?: JSONArray()).decodeItems { toTradeSetup() },
            tradingPeriodGoals = (room.optJSONArray("tradingPeriodGoals") ?: JSONArray()).decodeItems { toTradingPeriodGoal() },
            tradeEditHistory = (room.optJSONArray("tradeEditHistory") ?: JSONArray()).decodeItems { toTradeEditHistory() },
        )
        val reminderSnapshot = ReminderBackupSnapshot(
            reminders = root.getJSONArray("reminders").decodeItems { toReminder() },
            logs = root.getJSONArray("reminderLogs").decodeItems { toReminderLog() },
        )
        return FullAppBackupPayload(snapshot, reminderSnapshot)
    }

    fun encodeEncrypted(payload: FullAppBackupPayload, passphrase: CharArray): String =
        BackupEncryption.encrypt(encode(payload), passphrase)

    fun decodeEncrypted(encrypted: String, passphrase: CharArray): FullAppBackupPayload =
        decode(BackupEncryption.decrypt(encrypted, passphrase))

    private fun PlannerTaskEntity.toJson() = JSONObject()
        .put("id", id).put("title", title).putNullable("description", description)
        .put("category", category).putNullable("scheduledDateEpochDay", scheduledDateEpochDay)
        .putNullable("startMinuteOfDay", startMinuteOfDay).putNullable("durationMinutes", durationMinutes)
        .put("priority", priority).put("repeatDaysMask", repeatDaysMask).put("isEnabled", isEnabled)
        .put("createdAtEpochMillis", createdAtEpochMillis).put("updatedAtEpochMillis", updatedAtEpochMillis)
        .putNullable("generatedFromTemplateId", generatedFromTemplateId)
        .putNullable("generatedFromTemplateVersion", generatedFromTemplateVersion)
        .putNullable("generatedFingerprint", generatedFingerprint)

    private fun JSONObject.toPlannerTask() = PlannerTaskEntity(
        id = getString("id"), title = getString("title"), description = stringOrNull("description"),
        category = getString("category"), scheduledDateEpochDay = longOrNull("scheduledDateEpochDay"),
        startMinuteOfDay = intOrNull("startMinuteOfDay"), durationMinutes = intOrNull("durationMinutes"),
        priority = getInt("priority"), repeatDaysMask = getInt("repeatDaysMask"), isEnabled = getBoolean("isEnabled"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
        generatedFromTemplateId = stringOrNull("generatedFromTemplateId"),
        generatedFromTemplateVersion = intOrNull("generatedFromTemplateVersion"),
        generatedFingerprint = stringOrNull("generatedFingerprint"),
    )

    private fun PlannerTemplateEntity.toJson() = JSONObject()
        .put("id", id).put("name", name).put("description", description)
        .put("version", version).put("activitiesJson", activitiesJson)
        .put("createdAtEpochMillis", createdAtEpochMillis).put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toPlannerTemplate() = PlannerTemplateEntity(
        id = getString("id"), name = getString("name"), description = getString("description"),
        version = getInt("version"), activitiesJson = getString("activitiesJson"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun DailyTaskStatusEntity.toJson() = JSONObject()
        .put("taskId", taskId).put("dateEpochDay", dateEpochDay).put("state", state)
        .putNullable("note", note).put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toDailyTaskStatus() = DailyTaskStatusEntity(
        taskId = getString("taskId"), dateEpochDay = getLong("dateEpochDay"), state = getString("state"),
        note = stringOrNull("note"), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun SleepRecordEntity.toJson() = JSONObject()
        .put("id", id).put("bedtimeEpochMillis", bedtimeEpochMillis).put("wakeTimeEpochMillis", wakeTimeEpochMillis)
        .putNullable("quality", quality).putNullable("note", note)
        .put("createdAtEpochMillis", createdAtEpochMillis).put("updatedAtEpochMillis", updatedAtEpochMillis)
        .putNullable("sourceRecordId", sourceRecordId).putNullable("sourceProviderPackageName", sourceProviderPackageName)
        .putNullable("sourceStartZoneOffsetSeconds", sourceStartZoneOffsetSeconds)
        .putNullable("sourceEndZoneOffsetSeconds", sourceEndZoneOffsetSeconds)

    private fun JSONObject.toSleepRecord() = SleepRecordEntity(
        id = getString("id"), bedtimeEpochMillis = getLong("bedtimeEpochMillis"), wakeTimeEpochMillis = getLong("wakeTimeEpochMillis"),
        quality = intOrNull("quality"), note = stringOrNull("note"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
        sourceRecordId = stringOrNull("sourceRecordId"), sourceProviderPackageName = stringOrNull("sourceProviderPackageName"),
        sourceStartZoneOffsetSeconds = intOrNull("sourceStartZoneOffsetSeconds"),
        sourceEndZoneOffsetSeconds = intOrNull("sourceEndZoneOffsetSeconds"),
    )

    private fun HabitEntity.toJson() = JSONObject()
        .put("id", id).put("title", title).putNullable("description", description).put("unit", unit)
        .put("targetValue", targetValue).put("frequencyDaysMask", frequencyDaysMask)
        .put("isArchived", isArchived).put("createdAtEpochMillis", createdAtEpochMillis)

    private fun JSONObject.toHabit() = HabitEntity(
        id = getString("id"), title = getString("title"), description = stringOrNull("description"),
        unit = getString("unit"), targetValue = getDouble("targetValue"), frequencyDaysMask = getInt("frequencyDaysMask"),
        isArchived = getBoolean("isArchived"), createdAtEpochMillis = getLong("createdAtEpochMillis"),
    )

    private fun HabitLogEntity.toJson() = JSONObject()
        .put("habitId", habitId).put("dateEpochDay", dateEpochDay).put("value", value)
        .putNullable("note", note).put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toHabitLog() = HabitLogEntity(
        habitId = getString("habitId"), dateEpochDay = getLong("dateEpochDay"), value = getDouble("value"),
        note = stringOrNull("note"), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun TradeRecordEntity.toJson() = JSONObject()
        .put("id", id).put("symbol", symbol).put("direction", direction).put("entryPrice", entryPrice)
        .putNullable("stopLoss", stopLoss).putNullable("takeProfit", takeProfit).putNullable("exitPrice", exitPrice)
        .putNullable("volume", volume).put("openedAtEpochMillis", openedAtEpochMillis)
        .putNullable("closedAtEpochMillis", closedAtEpochMillis).putNullable("profitLoss", profitLoss)
        .putNullable("notes", notes).put("createdAtEpochMillis", createdAtEpochMillis).put("updatedAtEpochMillis", updatedAtEpochMillis)
        .putNullable("accountAlias", accountAlias).putNullable("profitCurrencyCode", profitCurrencyCode)
        .putNullable("mt5AccountTicket", mt5AccountTicket)
        .putNullable("accountProfileId", accountProfileId)
        .putNullable("instrumentProfileId", instrumentProfileId)
        .putNullable("initialStopLoss", initialStopLoss)
        .putNullable("manualMarkPrice", manualMarkPrice)
        .putNullable("manualMarkAtEpochMillis", manualMarkAtEpochMillis)
        .putNullable("setupId", setupId).putNullable("setupRuleTitlesJson", setupRuleTitlesJson)
        .putNullable("setupChecklistJson", setupChecklistJson)
        .putNullable("emotionBefore", emotionBefore).putNullable("emotionAfter", emotionAfter)
        .putNullable("mistakeTagsJson", mistakeTagsJson).putNullable("planAdherence", planAdherence)

    private fun JSONObject.toTradeRecord() = TradeRecordEntity(
        id = getString("id"), symbol = getString("symbol"), direction = getString("direction"),
        entryPrice = getDouble("entryPrice"), stopLoss = doubleOrNull("stopLoss"), takeProfit = doubleOrNull("takeProfit"),
        exitPrice = doubleOrNull("exitPrice"), volume = doubleOrNull("volume"), openedAtEpochMillis = getLong("openedAtEpochMillis"),
        closedAtEpochMillis = longOrNull("closedAtEpochMillis"), profitLoss = doubleOrNull("profitLoss"),
        notes = stringOrNull("notes"), createdAtEpochMillis = getLong("createdAtEpochMillis"), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
        accountAlias = stringOrNull("accountAlias"), profitCurrencyCode = stringOrNull("profitCurrencyCode"),
        mt5AccountTicket = stringOrNull("mt5AccountTicket"),
        accountProfileId = stringOrNull("accountProfileId"),
        instrumentProfileId = stringOrNull("instrumentProfileId"),
        initialStopLoss = doubleOrNull("initialStopLoss"),
        manualMarkPrice = doubleOrNull("manualMarkPrice"),
        manualMarkAtEpochMillis = longOrNull("manualMarkAtEpochMillis"),
        setupId = stringOrNull("setupId"),
        setupRuleTitlesJson = stringOrNull("setupRuleTitlesJson"),
        setupChecklistJson = stringOrNull("setupChecklistJson"),
        emotionBefore = intOrNull("emotionBefore"),
        emotionAfter = intOrNull("emotionAfter"),
        mistakeTagsJson = stringOrNull("mistakeTagsJson"),
        planAdherence = if (isNull("planAdherence")) null else getBoolean("planAdherence"),
    )

    private fun TradeEditHistoryEntity.toJson() = JSONObject()
        .put("id", id)
        .put("tradeId", tradeId)
        .put("revision", revision)
        .put("editedAtEpochMillis", editedAtEpochMillis)
        .putNullable("reason", reason)
        .put("changesJson", changesJson)

    private fun JSONObject.toTradeEditHistory() = TradeEditHistoryEntity(
        id = getString("id"),
        tradeId = getString("tradeId"),
        revision = getInt("revision"),
        editedAtEpochMillis = getLong("editedAtEpochMillis"),
        reason = stringOrNull("reason"),
        changesJson = getString("changesJson"),
    )

    private fun TradingPeriodGoalEntity.toJson() = JSONObject()
        .put("id", id)
        .put("periodType", periodType)
        .put("metricType", metricType)
        .putNullable("currencyCode", currencyCode)
        .put("targetValue", targetValue)
        .put("createdAtEpochMillis", createdAtEpochMillis)
        .put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toTradingPeriodGoal() = TradingPeriodGoalEntity(
        id = getString("id"),
        periodType = getString("periodType"),
        metricType = getString("metricType"),
        currencyCode = stringOrNull("currencyCode"),
        targetValue = getDouble("targetValue"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"),
        updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun TradeSetupEntity.toJson() = JSONObject()
        .put("id", id).put("name", name).putNullable("description", description)
        .put("rulesJson", rulesJson).put("isArchived", isArchived)
        .put("createdAtEpochMillis", createdAtEpochMillis).put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toTradeSetup() = TradeSetupEntity(
        id = getString("id"),
        name = getString("name"),
        description = stringOrNull("description"),
        rulesJson = getString("rulesJson"),
        isArchived = getBoolean("isArchived"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"),
        updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun WorkoutPlanEntity.toJson() = JSONObject()
        .put("id", id).put("title", title).putNullable("description", description)
        .put("daysMask", daysMask).put("isActive", isActive).put("createdAtEpochMillis", createdAtEpochMillis)

    private fun JSONObject.toWorkoutPlan() = WorkoutPlanEntity(
        id = getString("id"), title = getString("title"), description = stringOrNull("description"),
        daysMask = getInt("daysMask"), isActive = getBoolean("isActive"), createdAtEpochMillis = getLong("createdAtEpochMillis"),
    )

    private fun WorkoutSessionEntity.toJson() = JSONObject()
        .put("id", id).putNullable("planId", planId).put("title", title)
        .put("startedAtEpochMillis", startedAtEpochMillis).putNullable("endedAtEpochMillis", endedAtEpochMillis)
        .putNullable("notes", notes).put("createdAtEpochMillis", createdAtEpochMillis)

    private fun JSONObject.toWorkoutSession() = WorkoutSessionEntity(
        id = getString("id"), planId = stringOrNull("planId"), title = getString("title"),
        startedAtEpochMillis = getLong("startedAtEpochMillis"), endedAtEpochMillis = longOrNull("endedAtEpochMillis"),
        notes = stringOrNull("notes"), createdAtEpochMillis = getLong("createdAtEpochMillis"),
    )

    private fun ExerciseSetEntity.toJson() = JSONObject()
        .put("id", id).put("sessionId", sessionId).put("exerciseName", exerciseName).put("setNumber", setNumber)
        .putNullable("repetitions", repetitions).putNullable("weightKg", weightKg)
        .putNullable("durationSeconds", durationSeconds).putNullable("distanceMeters", distanceMeters).putNullable("notes", notes)

    private fun JSONObject.toExerciseSet() = ExerciseSetEntity(
        id = getString("id"), sessionId = getString("sessionId"), exerciseName = getString("exerciseName"),
        setNumber = getInt("setNumber"), repetitions = intOrNull("repetitions"), weightKg = doubleOrNull("weightKg"),
        durationSeconds = intOrNull("durationSeconds"), distanceMeters = doubleOrNull("distanceMeters"), notes = stringOrNull("notes"),
    )

    private fun HydrationEntryEntity.toJson() = JSONObject()
        .put("id", id).put("consumedAtEpochMillis", consumedAtEpochMillis).put("amountMl", amountMl)
        .put("beverageType", beverageType).putNullable("notes", notes)

    private fun JSONObject.toHydrationEntry() = HydrationEntryEntity(
        id = getString("id"), consumedAtEpochMillis = getLong("consumedAtEpochMillis"),
        amountMl = getInt("amountMl"), beverageType = getString("beverageType"), notes = stringOrNull("notes"),
    )

    private fun NutritionEntryEntity.toJson() = JSONObject()
        .put("id", id).put("consumedAtEpochMillis", consumedAtEpochMillis).put("mealType", mealType)
        .put("description", description).putNullable("caloriesKcal", caloriesKcal).putNullable("proteinGrams", proteinGrams)
        .putNullable("carbohydratesGrams", carbohydratesGrams).putNullable("fatGrams", fatGrams).putNullable("notes", notes)

    private fun JSONObject.toNutritionEntry() = NutritionEntryEntity(
        id = getString("id"), consumedAtEpochMillis = getLong("consumedAtEpochMillis"),
        mealType = getString("mealType"), description = getString("description"),
        caloriesKcal = doubleOrNull("caloriesKcal"), proteinGrams = doubleOrNull("proteinGrams"),
        carbohydratesGrams = doubleOrNull("carbohydratesGrams"), fatGrams = doubleOrNull("fatGrams"), notes = stringOrNull("notes"),
    )

    private fun FocusSessionEntity.toJson() = JSONObject()
        .put("id", id).put("subject", subject).putNullable("goal", goal)
        .put("startedAtEpochMillis", startedAtEpochMillis).putNullable("endedAtEpochMillis", endedAtEpochMillis)
        .put("interruptionCount", interruptionCount).putNullable("notes", notes)

    private fun JSONObject.toFocusSession() = FocusSessionEntity(
        id = getString("id"), subject = getString("subject"), goal = stringOrNull("goal"),
        startedAtEpochMillis = getLong("startedAtEpochMillis"), endedAtEpochMillis = longOrNull("endedAtEpochMillis"),
        interruptionCount = getInt("interruptionCount"), notes = stringOrNull("notes"),
    )

    private fun CalendarEventEntity.toJson() = JSONObject()
        .put("id", id).put("title", title).putNullable("description", description)
        .put("startsAtEpochMillis", startsAtEpochMillis).put("endsAtEpochMillis", endsAtEpochMillis)
        .putNullable("location", location).putNullable("reminderMinutesBefore", reminderMinutesBefore)
        .put("createdAtEpochMillis", createdAtEpochMillis).put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toCalendarEvent() = CalendarEventEntity(
        id = getString("id"), title = getString("title"), description = stringOrNull("description"),
        startsAtEpochMillis = getLong("startsAtEpochMillis"), endsAtEpochMillis = getLong("endsAtEpochMillis"),
        location = stringOrNull("location"), reminderMinutesBefore = intOrNull("reminderMinutesBefore"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun FinanceTransactionEntity.toJson() = JSONObject()
        .put("id", id).put("kind", kind).put("amountMinor", amountMinor).put("currencyCode", currencyCode)
        .put("category", category).put("occurredAtEpochMillis", occurredAtEpochMillis).putNullable("note", note)
        .put("createdAtEpochMillis", createdAtEpochMillis).put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toFinanceTransaction() = FinanceTransactionEntity(
        id = getString("id"), kind = getString("kind"), amountMinor = getLong("amountMinor"),
        currencyCode = getString("currencyCode"), category = getString("category"),
        occurredAtEpochMillis = getLong("occurredAtEpochMillis"), note = stringOrNull("note"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun Mt5NotificationInboxEntity.toJson() = JSONObject()
        .put("id", id).put("deduplicationKey", deduplicationKey).put("accountTicket", accountTicket)
        .put("eventKind", eventKind).put("referenceTicket", referenceTicket).put("side", side)
        .put("volume", volume).put("symbol", symbol).putNullable("price", price).putNullable("stopLoss", stopLoss)
        .putNullable("takeProfit", takeProfit).putNullable("profit", profit).putNullable("profitCurrency", profitCurrency)
        .put("postedAtEpochMillis", postedAtEpochMillis).put("capturedAtEpochMillis", capturedAtEpochMillis)
        .put("reviewState", reviewState)
        .putNullable("eventDetailsJson", eventDetailsJson)
        .putNullable("autoAppliedTradeId", autoAppliedTradeId)
        .putNullable("autoAppliedAction", autoAppliedAction)
        .putNullable("autoAppliedBy", autoAppliedBy)
        .putNullable("autoAppliedAtEpochMillis", autoAppliedAtEpochMillis)
        .putNullable("autoUndoneAtEpochMillis", autoUndoneAtEpochMillis)
        .putNullable("autoBeforeJson", autoBeforeJson)
        .putNullable("autoAfterJson", autoAfterJson)

    private fun JSONObject.toMt5InboxEvent() = Mt5NotificationInboxEntity(
        id = getString("id"), deduplicationKey = getString("deduplicationKey"), accountTicket = getString("accountTicket"),
        eventKind = getString("eventKind"), referenceTicket = getString("referenceTicket"), side = getString("side"),
        volume = getDouble("volume"), symbol = getString("symbol"), price = doubleOrNull("price"),
        stopLoss = doubleOrNull("stopLoss"), takeProfit = doubleOrNull("takeProfit"), profit = doubleOrNull("profit"),
        profitCurrency = stringOrNull("profitCurrency"), postedAtEpochMillis = getLong("postedAtEpochMillis"),
        capturedAtEpochMillis = getLong("capturedAtEpochMillis"), reviewState = getString("reviewState"),
        eventDetailsJson = stringOrNull("eventDetailsJson"),
        autoAppliedTradeId = stringOrNull("autoAppliedTradeId"),
        autoAppliedAction = stringOrNull("autoAppliedAction"),
        autoAppliedBy = stringOrNull("autoAppliedBy"),
        autoAppliedAtEpochMillis = longOrNull("autoAppliedAtEpochMillis"),
        autoUndoneAtEpochMillis = longOrNull("autoUndoneAtEpochMillis"),
        autoBeforeJson = stringOrNull("autoBeforeJson"),
        autoAfterJson = stringOrNull("autoAfterJson"),
    )

    private fun Mt5TradeIdentityEntity.toJson() = JSONObject()
        .put("id", id)
        .put("tradeId", tradeId)
        .put("accountTicket", accountTicket)
        .putNullable("server", server)
        .put("ticketKind", ticketKind)
        .put("ticketValue", ticketValue)
        .put("createdAtEpochMillis", createdAtEpochMillis)

    private fun JSONObject.toMt5TradeIdentity() = Mt5TradeIdentityEntity(
        id = getString("id"),
        tradeId = getString("tradeId"),
        accountTicket = getString("accountTicket"),
        server = stringOrNull("server"),
        ticketKind = getString("ticketKind"),
        ticketValue = getString("ticketValue"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"),
    )

    private fun TradingAccountProfileEntity.toJson() = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("currencyCode", currencyCode)
        .putNullable("balance", balance)
        .putNullable("equity", equity)
        .putNullable("riskBasis", riskBasis)
        .putNullable("riskPercent", riskPercent)
        .put("provenance", provenance)
        .putNullable("confirmedAtEpochMillis", confirmedAtEpochMillis)
        .putNullable("archivedAtEpochMillis", archivedAtEpochMillis)
        .put("createdAtEpochMillis", createdAtEpochMillis)
        .put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toTradingAccountProfile() = TradingAccountProfileEntity(
        id = getString("id"),
        name = getString("name"),
        currencyCode = getString("currencyCode"),
        balance = doubleOrNull("balance"),
        equity = doubleOrNull("equity"),
        riskBasis = stringOrNull("riskBasis"),
        riskPercent = doubleOrNull("riskPercent"),
        provenance = getString("provenance"),
        confirmedAtEpochMillis = longOrNull("confirmedAtEpochMillis"),
        archivedAtEpochMillis = longOrNull("archivedAtEpochMillis"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"),
        updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun TradingInstrumentProfileEntity.toJson() = JSONObject()
        .put("id", id)
        .put("symbol", symbol)
        .putNullable("contractSize", contractSize)
        .putNullable("tickSize", tickSize)
        .putNullable("tickValuePerLot", tickValuePerLot)
        .putNullable("tickValueCurrencyCode", tickValueCurrencyCode)
        .putNullable("minimumVolume", minimumVolume)
        .putNullable("maximumVolume", maximumVolume)
        .putNullable("volumeStep", volumeStep)
        .put("provenance", provenance)
        .putNullable("confirmedAtEpochMillis", confirmedAtEpochMillis)
        .putNullable("archivedAtEpochMillis", archivedAtEpochMillis)
        .put("createdAtEpochMillis", createdAtEpochMillis)
        .put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toTradingInstrumentProfile() = TradingInstrumentProfileEntity(
        id = getString("id"),
        symbol = getString("symbol"),
        contractSize = doubleOrNull("contractSize"),
        tickSize = doubleOrNull("tickSize"),
        tickValuePerLot = doubleOrNull("tickValuePerLot"),
        tickValueCurrencyCode = stringOrNull("tickValueCurrencyCode"),
        minimumVolume = doubleOrNull("minimumVolume"),
        maximumVolume = doubleOrNull("maximumVolume"),
        volumeStep = doubleOrNull("volumeStep"),
        provenance = getString("provenance"),
        confirmedAtEpochMillis = longOrNull("confirmedAtEpochMillis"),
        archivedAtEpochMillis = longOrNull("archivedAtEpochMillis"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"),
        updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun Reminder.toJson() = JSONObject()
        .put("id", id).put("title", title).putNullable("note", note).put("hour", hour).put("minute", minute)
        .put("daysMask", daysMask).putNullable("oneTimeAtEpochMillis", oneTimeAtEpochMillis).put("isEnabled", isEnabled)
        .putNullable("generatedContentFingerprint", generatedContentFingerprint)
        .putNullable("snoozedUntilEpochMillis", snoozedUntilEpochMillis)
        .put("createdAtEpochMillis", createdAtEpochMillis).put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toReminder() = Reminder(
        id = getString("id"), title = getString("title"), note = stringOrNull("note"),
        hour = getInt("hour"), minute = getInt("minute"), daysMask = getInt("daysMask"),
        oneTimeAtEpochMillis = longOrNull("oneTimeAtEpochMillis"), isEnabled = getBoolean("isEnabled"),
        generatedContentFingerprint = stringOrNull("generatedContentFingerprint"),
        snoozedUntilEpochMillis = longOrNull("snoozedUntilEpochMillis"),
        createdAtEpochMillis = getLong("createdAtEpochMillis"), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun ReminderLog.toJson() = JSONObject()
        .put("reminderId", reminderId).put("dateEpochDay", dateEpochDay)
        .put("outcome", outcome.name).put("updatedAtEpochMillis", updatedAtEpochMillis)

    private fun JSONObject.toReminderLog() = ReminderLog(
        reminderId = getString("reminderId"), dateEpochDay = getLong("dateEpochDay"),
        outcome = ReminderOutcome.valueOf(getString("outcome")), updatedAtEpochMillis = getLong("updatedAtEpochMillis"),
    )

    private fun JSONObject.putNullable(key: String, value: Any?): JSONObject = put(key, value ?: JSONObject.NULL)
    private fun JSONObject.stringOrNull(key: String): String? = if (isNull(key)) null else getString(key)
    private fun JSONObject.longOrNull(key: String): Long? = if (isNull(key)) null else getLong(key)
    private fun JSONObject.intOrNull(key: String): Int? = if (isNull(key)) null else getInt(key)
    private fun JSONObject.doubleOrNull(key: String): Double? = if (isNull(key)) null else getDouble(key)

    private inline fun <T> JSONArray.decodeItems(crossinline decode: JSONObject.() -> T): List<T> =
        buildList { for (index in 0 until length()) add(decode(getJSONObject(index))) }
}
