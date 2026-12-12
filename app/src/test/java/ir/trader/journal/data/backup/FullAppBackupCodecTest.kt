package ir.trader.journal.data.backup

import ir.trader.journal.data.local.*
import ir.trader.journal.data.repository.ReminderBackupSnapshot
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.ReminderLog
import ir.trader.journal.domain.model.ReminderOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test
import org.json.JSONObject
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FullAppBackupCodecTest {
    @Test
    fun versionedJsonRoundTripsAllRoomTablesAndDataStoreReminders() {
        val payload = samplePayload()

        val encoded = FullAppBackupCodec.encode(payload)
        val decoded = FullAppBackupCodec.decode(encoded)

        assertEquals(payload, decoded)
        assertNull(decoded.room.mt5InboxEvents.last().price)
        assertTrue(encoded.contains("\"schemaVersion\":8"))
        assertTrue(encoded.contains("\"tradingAccounts\""))
        assertTrue(encoded.contains("\"instrumentMetadata\""))
        assertTrue(encoded.contains("\"tradeSetups\""))
        assertTrue(encoded.contains("\"emotionBefore\":2"))
        assertTrue(encoded.contains("\"planAdherence\":true"))
        assertTrue(encoded.contains("\"mt5InboxEvents\""))
        assertTrue(encoded.contains("\"reminderLogs\""))
        assertTrue(encoded.contains("\"generatedContentFingerprint\""))
        assertTrue(encoded.contains("\"snoozedUntilEpochMillis\""))
    }

    @Test
    fun legacyV7BackupWithoutM3MetadataRestoresWithEmptyMetadataLists() {
        val root = JSONObject(FullAppBackupCodec.encode(samplePayload()))
        root.put("schemaVersion", 7)
        val room = root.getJSONObject("room")
        room.remove("tradingAccounts")
        room.remove("instrumentMetadata")

        val decoded = FullAppBackupCodec.decode(root.toString())

        assertTrue(decoded.room.tradingAccounts.isEmpty())
        assertTrue(decoded.room.instrumentMetadata.isEmpty())
        assertEquals(1, decoded.room.tradeRecords.size)
    }

    @Test
    fun legacyV6BackupWithoutPlaybookFieldsRestoresWithEmptyDefaults() {
        val current = FullAppBackupCodec.encode(samplePayload())
        val legacy = current
            .replace("\"schemaVersion\":7", "\"schemaVersion\":6")
            .replace(",\"tradeSetups\":[{\"id\":\"setup-1\",\"name\":\"Breakout\",\"description\":null,\"rulesJson\":\"[]\",\"isArchived\":false,\"createdAtEpochMillis\":1,\"updatedAtEpochMillis\":2}]", "")
            .replace(",\"setupId\":\"setup-1\"", "")
            .replace(",\"setupRuleTitlesJson\":\"{\\\"rule-1\\\":\\\"Retest\\\"}\"", "")
            .replace(",\"setupChecklistJson\":\"{\\\"rule-1\\\":true}\"", "")
            .replace(",\"emotionBefore\":2", "")
            .replace(",\"emotionAfter\":4", "")
            .replace(",\"mistakeTagsJson\":\"[\\\"FOMO\\\"]\"", "")
            .replace(",\"planAdherence\":true", "")

        val decoded = FullAppBackupCodec.decode(legacy)
        assertTrue(decoded.room.tradeSetups.isEmpty())
        val legacyTrade = decoded.room.tradeRecords.single()
        assertNull(legacyTrade.setupId)
        assertNull(legacyTrade.setupRuleTitlesJson)
        assertNull(legacyTrade.setupChecklistJson)
        assertNull(legacyTrade.emotionBefore)
        assertNull(legacyTrade.emotionAfter)
        assertNull(legacyTrade.mistakeTagsJson)
        assertNull(legacyTrade.planAdherence)
    }

    @Test
    fun legacyV5ReminderWithoutGeneratedMetadataRestoresWithNullDefaults() {
        val current = FullAppBackupCodec.encode(samplePayload())
        val legacy = current
            .replace("\"schemaVersion\":7", "\"schemaVersion\":5")
            .replace(",\"tradeSetups\":[{\"id\":\"setup-1\",\"name\":\"Breakout\",\"description\":null,\"rulesJson\":\"[]\",\"isArchived\":false,\"createdAtEpochMillis\":1,\"updatedAtEpochMillis\":2}]", "")
            .replace(",\"setupId\":\"setup-1\"", "")
            .replace(",\"setupRuleTitlesJson\":\"{\\\"rule-1\\\":\\\"Retest\\\"}\"", "")
            .replace(",\"setupChecklistJson\":\"{\\\"rule-1\\\":true}\"", "")
            .replace(",\"emotionBefore\":2", "")
            .replace(",\"emotionAfter\":4", "")
            .replace(",\"mistakeTagsJson\":\"[\\\"FOMO\\\"]\"", "")
            .replace(",\"planAdherence\":true", "")
            .replace(",\"generatedContentFingerprint\":\"fingerprint-1\"", "")
            .replace(",\"snoozedUntilEpochMillis\":1893456000000", "")

        val decoded = FullAppBackupCodec.decode(legacy)
        assertNull(decoded.reminders.reminders.single().generatedContentFingerprint)
        assertNull(decoded.reminders.reminders.single().snoozedUntilEpochMillis)
    }

    @Test
    fun legacyBackupWithoutSleepProvenanceDecodesWithNullMetadata() {
        val current = FullAppBackupCodec.encode(samplePayload())
        val legacy = current
            .replace(",\"sourceRecordId\":\"source-1\"", "")
            .replace(",\"sourceProviderPackageName\":\"com.example.health\"", "")
            .replace(",\"sourceStartZoneOffsetSeconds\":12600", "")
            .replace(",\"sourceEndZoneOffsetSeconds\":12600", "")
        val decoded = FullAppBackupCodec.decode(legacy)
        val sleep = decoded.room.sleepRecords.single()
        assertNull(sleep.sourceRecordId)
        assertNull(sleep.sourceProviderPackageName)
        assertNull(sleep.sourceStartZoneOffsetSeconds)
        assertNull(sleep.sourceEndZoneOffsetSeconds)
    }

    @Test
    fun legacyV4WithoutPlannerTemplatesOrGeneratedTaskMetadataRestoresAsManualTasks() {
        val current = FullAppBackupCodec.encode(samplePayload())
        val legacy = current
             .replace("\"schemaVersion\":7", "\"schemaVersion\":4")
            .replace(",\"tradeSetups\":[{\"id\":\"setup-1\",\"name\":\"Breakout\",\"description\":null,\"rulesJson\":\"[]\",\"isArchived\":false,\"createdAtEpochMillis\":1,\"updatedAtEpochMillis\":2}]", "")
            .replace(",\"setupId\":\"setup-1\"", "")
            .replace(",\"setupRuleTitlesJson\":\"{\\\"rule-1\\\":\\\"Retest\\\"}\"", "")
            .replace(",\"setupChecklistJson\":\"{\\\"rule-1\\\":true}\"", "")
            .replace(",\"emotionBefore\":2", "")
            .replace(",\"emotionAfter\":4", "")
            .replace(",\"mistakeTagsJson\":\"[\\\"FOMO\\\"]\"", "")
            .replace(",\"planAdherence\":true", "")
            .replace(",\"plannerTemplates\":[{\"id\":\"template-1\",\"name\":\"Trading\",\"description\":\"Daily\",\"version\":2,\"activitiesJson\":\"[]\",\"createdAtEpochMillis\":1,\"updatedAtEpochMillis\":2}]", "")
            .replace(",\"generatedFromTemplateId\":\"template-1\"", "")
            .replace(",\"generatedFromTemplateVersion\":2", "")
            .replace(",\"generatedFingerprint\":\"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\"", "")

        val decoded = FullAppBackupCodec.decode(legacy)
        assertTrue(decoded.room.plannerTemplates.isEmpty())
        assertNull(decoded.room.plannerTasks.single().generatedFromTemplateId)
        assertNull(decoded.room.plannerTasks.single().generatedFromTemplateVersion)
        assertNull(decoded.room.plannerTasks.single().generatedFingerprint)
    }

    @Test
    fun encryptedBackupRoundTripsAndRejectsWrongPassphrase() {
        val payload = samplePayload()
        val encrypted = FullAppBackupCodec.encodeEncrypted(payload, "correct horse battery".toCharArray())

        assertEquals(payload, FullAppBackupCodec.decodeEncrypted(encrypted, "correct horse battery".toCharArray()))
        assertTrue(runCatching {
            FullAppBackupCodec.decodeEncrypted(encrypted, "incorrect password".toCharArray())
        }.isFailure)
    }

    @Test
    fun decodesLegacyV1TradeRecordsWithUnknownAccountAndCurrencyAsNull() {
        val current = FullAppBackupCodec.encode(samplePayload())
        val legacy = current
              .replace("\"schemaVersion\":7", "\"schemaVersion\":1")
            .replace(",\"tradeSetups\":[{\"id\":\"setup-1\",\"name\":\"Breakout\",\"description\":null,\"rulesJson\":\"[]\",\"isArchived\":false,\"createdAtEpochMillis\":1,\"updatedAtEpochMillis\":2}]", "")
            .replace(",\"setupId\":\"setup-1\"", "")
            .replace(",\"setupRuleTitlesJson\":\"{\\\"rule-1\\\":\\\"Retest\\\"}\"", "")
            .replace(",\"setupChecklistJson\":\"{\\\"rule-1\\\":true}\"", "")
            .replace(",\"emotionBefore\":2", "")
            .replace(",\"emotionAfter\":4", "")
            .replace(",\"mistakeTagsJson\":\"[\\\"FOMO\\\"]\"", "")
            .replace(",\"planAdherence\":true", "")
            .replace(",\"accountAlias\":\"Monta Primary\"", "")
            .replace(",\"profitCurrencyCode\":\"USD\"", "")
            .replace(",\"mt5AccountTicket\":\"123456\"", "")

        val decoded = FullAppBackupCodec.decode(legacy)
        assertNull(decoded.room.tradeRecords.single().accountAlias)
        assertNull(decoded.room.tradeRecords.single().profitCurrencyCode)
        assertNull(decoded.room.tradeRecords.single().mt5AccountTicket)
    }

    @Test
    fun rejectsUnsupportedSchemaAndMalformedPayload() {
        val payload = FullAppBackupCodec.encode(samplePayload())
        val futureVersion = payload.replace("\"schemaVersion\":7", "\"schemaVersion\":99")

        assertTrue(runCatching { FullAppBackupCodec.decode(futureVersion) }.isFailure)
        assertTrue(runCatching { FullAppBackupCodec.decode("{broken") }.isFailure)
    }


    @Test
    fun encodeRejectsSnapshotsLargerThanTheDecoderCanSafelyRead() {
        val base = samplePayload()
        val template = base.room.tradeRecords.single()
        val oversizedTrades = (0..1_010).map { index ->
            template.copy(
                id = "oversized-trade-$index",
                notes = "x".repeat(10_000),
            )
        }
        val oversized = base.copy(room = base.room.copy(tradeRecords = oversizedTrades))

        assertTrue(runCatching { FullAppBackupCodec.encode(oversized) }.isFailure)
    }

    private fun samplePayload(): FullAppBackupPayload {
        val room = FullAppRoomSnapshot(
            exportedAtEpochMillis = 2_000L,
            plannerTasks = listOf(PlannerTaskEntity(
                "task-1", "Planner", "note", "general", 20_000L, 480, 30, 2, 127, true, 1L, 2L,
                "template-1", 2, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            )),
            dailyTaskStatuses = listOf(DailyTaskStatusEntity("task-1", 20_000L, "DONE", "done", 2L)),
            sleepRecords = listOf(SleepRecordEntity("sleep-1", 100L, 900L, 4, "rested", 1L, 2L, "source-1", "com.example.health", 12_600, 12_600)),
            habits = listOf(HabitEntity("habit-1", "Water", null, "ml", 500.0, 127, false, 1L)),
            habitLogs = listOf(HabitLogEntity("habit-1", 20_000L, 250.0, "glass", 2L)),
            tradeRecords = listOf(
                TradeRecordEntity(
                    "trade-1", "XAUUSD", "BUY", 2_000.0, 1_990.0, 2_020.0, null, 0.1, 100L, null, null,
                    "plan", 1L, 2L, "Monta Primary", "USD", "123456",
                    setupId = "setup-1",
                    setupRuleTitlesJson = "{\"rule-1\":\"Retest\"}",
                    setupChecklistJson = "{\"rule-1\":true}",
                    emotionBefore = 2,
                    emotionAfter = 4,
                    mistakeTagsJson = "[\"FOMO\"]",
                    planAdherence = true,
                ),
            ),
            workoutPlans = listOf(WorkoutPlanEntity("plan-1", "Strength", null, 127, true, 1L)),
            workoutSessions = listOf(WorkoutSessionEntity("session-1", "plan-1", "Workout", 100L, 200L, null, 1L)),
            exerciseSets = listOf(ExerciseSetEntity("set-1", "session-1", "Squat", 1, 8, 40.0, null, null, null)),
            hydrationEntries = listOf(HydrationEntryEntity("water-1", 100L, 250, "water", null)),
            nutritionEntries = listOf(NutritionEntryEntity("meal-1", 110L, "lunch", "rice", 400.0, 10.0, 70.0, 5.0, null)),
            focusSessions = listOf(FocusSessionEntity("focus-1", "Study", null, 120L, 180L, 0, null)),
            calendarEvents = listOf(CalendarEventEntity("event-1", "Meeting", null, 100L, 200L, "Home", 10, 1L, 2L)),
            financeTransactions = listOf(FinanceTransactionEntity("finance-1", "EXPENSE", 1_000L, "IRR", "food", 100L, null, 1L, 2L)),
            plannerTemplates = listOf(
                PlannerTemplateEntity("template-1", "Trading", "Daily", 2, "[]", 1L, 2L),
            ),
            tradeSetups = listOf(TradeSetupEntity("setup-1", "Breakout", null, "[]", false, 1L, 2L)),
            tradingAccounts = listOf(
                TradingAccountMetadataEntity(
                    id = "account-meta-1",
                    accountAlias = "Monta Primary",
                    normalizedAccountAlias = "monta primary",
                    currencyCode = "USD",
                    balance = 10_000.0,
                    equity = 9_500.0,
                    sizingCapitalBasis = "BALANCE",
                    riskPercent = 1.0,
                    sourceLabel = "Synthetic account fixture",
                    confirmedAtEpochMillis = 1_500L,
                    updatedAtEpochMillis = 1_600L,
                ),
            ),
            instrumentMetadata = listOf(
                InstrumentMetadataEntity(
                    symbol = "XAUUSD",
                    contractSize = 100.0,
                    tickSize = 0.5,
                    tickValuePerLot = 0.5,
                    tickValueCurrencyCode = "USD",
                    lotStep = 0.01,
                    minimumLot = 0.01,
                    maximumLot = 100.0,
                    sourceLabel = "Synthetic instrument fixture",
                    confirmedAtEpochMillis = 1_500L,
                    updatedAtEpochMillis = 1_600L,
                ),
            ),
            mt5InboxEvents = listOf(
                Mt5NotificationInboxEntity(
                    "inbox-1", "digest-1", "123456", "DEAL", "987", "BUY", 0.1, "XAUUSD", 2_000.0,
                    1_990.0, 2_020.0, 1.5, "USD", 100L, 101L, "PENDING",
                ),
                Mt5NotificationInboxEntity(
                    "inbox-market", "digest-market", "123456", "ORDER", "988", "BUY", 0.02, "BTCUSD", null,
                    43_877.70, 41_452.12, null, null, 102L, 103L, "PENDING",
                ),
            ),
        )
        val reminders = ReminderBackupSnapshot(
            reminders = listOf(Reminder(
                id = "planner-task:task-1", title = "Water", note = "drink", hour = 8, minute = 30,
                daysMask = 0, oneTimeAtEpochMillis = 1_900_000_000_000L,
                generatedContentFingerprint = "fingerprint-1",
                snoozedUntilEpochMillis = 1_893_456_000_000L,
                createdAtEpochMillis = 1L, updatedAtEpochMillis = 2L,
            )),
            logs = listOf(ReminderLog("planner-task:task-1", 20_000L, ReminderOutcome.DONE, 2L)),
        )
        return FullAppBackupPayload(room, reminders)
    }
}
