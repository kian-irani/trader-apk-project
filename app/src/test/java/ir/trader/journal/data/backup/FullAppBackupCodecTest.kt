package ir.trader.journal.data.backup

import ir.trader.journal.data.local.*
import ir.trader.journal.data.repository.ReminderBackupSnapshot
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.ReminderLog
import ir.trader.journal.domain.model.ReminderOutcome
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test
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
        assertTrue(encoded.contains("\"schemaVersion\":12"))
        assertTrue(encoded.contains("\"tradeSetups\""))
        assertTrue(encoded.contains("\"emotionBefore\":2"))
        assertTrue(encoded.contains("\"planAdherence\":true"))
        assertTrue(encoded.contains("\"mt5InboxEvents\""))
        assertTrue(encoded.contains("\"mt5TradeIdentities\""))
        assertTrue(encoded.contains("\"tradeEditHistory\""))
        val encodedTrade = JSONObject(encoded).getJSONObject("room").getJSONArray("tradeRecords").getJSONObject(0)
        assertEquals(1_990.0, encodedTrade.getDouble("initialStopLoss"), 0.0)
        assertTrue(encoded.contains("\"eventDetailsJson\""))
        assertTrue(encoded.contains("\"autoAppliedTradeId\""))
        assertTrue(encoded.contains("\"reminderLogs\""))
        assertTrue(encoded.contains("\"generatedContentFingerprint\""))
        assertTrue(encoded.contains("\"snoozedUntilEpochMillis\""))
    }

    @Test
    fun versionTwelveRoundTripsAccountAndInstrumentProfilesWithTradeReferences() {
        val payload = samplePayloadWithProfiles()
        val encoded = FullAppBackupCodec.encode(payload)
        val root = JSONObject(encoded)
        val room = root.getJSONObject("room")
        val trade = room.getJSONArray("tradeRecords").getJSONObject(0)

        assertEquals(12, root.getInt("schemaVersion"))
        assertEquals("account-profile-1", trade.getString("accountProfileId"))
        assertEquals("instrument-profile-1", trade.getString("instrumentProfileId"))
        assertEquals(1, room.getJSONArray("tradingAccountProfiles").length())
        assertEquals(1, room.getJSONArray("tradingInstrumentProfiles").length())
        assertEquals(payload, FullAppBackupCodec.decode(encoded))
    }

    @Test
    fun versionElevenBackupDefaultsProfilesAndTradeReferencesToUnknown() {
        val root = JSONObject(FullAppBackupCodec.encode(samplePayloadWithProfiles()))
            .put("schemaVersion", 11)
        val room = root.getJSONObject("room")
        room.remove("tradingAccountProfiles")
        room.remove("tradingInstrumentProfiles")
        val trade = room.getJSONArray("tradeRecords").getJSONObject(0)
        trade.remove("accountProfileId")
        trade.remove("instrumentProfileId")

        val decoded = FullAppBackupCodec.decode(root.toString())

        assertTrue(decoded.room.tradingAccountProfiles.isEmpty())
        assertTrue(decoded.room.tradingInstrumentProfiles.isEmpty())
        assertNull(decoded.room.tradeRecords.single().accountProfileId)
        assertNull(decoded.room.tradeRecords.single().instrumentProfileId)
        assertEquals("trade-1", decoded.room.tradeRecords.single().id)
    }

    @Test
    fun versionTwelveRequiresBothProfileCollections() {
        val root = JSONObject(FullAppBackupCodec.encode(samplePayload()))
        root.getJSONObject("room").remove("tradingAccountProfiles")

        assertTrue(runCatching { FullAppBackupCodec.decode(root.toString()) }.isFailure)
    }

    @Test
    fun decodesVersionSevenBackupWithoutTradePhotoFields() {
        val payload = samplePayload()
        val legacyV7 = withoutMt5V10Fields(FullAppBackupCodec.encode(payload))
            .replace("\"schemaVersion\":12", "\"schemaVersion\":7")

        assertEquals(withoutMt5V10Fields(payload), FullAppBackupCodec.decode(legacyV7))
        assertTrue(!legacyV7.contains("trade_attachments"))
    }

    @Test
    fun decodesVersionEightBackupWithoutTradingGoals() {
        val payload = samplePayload()
        val legacyV8 = withoutMt5V10Fields(FullAppBackupCodec.encode(payload))
            .replace("\"schemaVersion\":12", "\"schemaVersion\":8")
            .replace(Regex(",\"tradingPeriodGoals\":\\[.*?\\]"), "")

        val expected = withoutMt5V10Fields(payload).copy(
            room = withoutMt5V10Fields(payload).room.copy(tradingPeriodGoals = emptyList()),
        )
        assertEquals(expected, FullAppBackupCodec.decode(legacyV8))
    }

    @Test
    fun decodesVersionNineBackupWithoutMt5IdentityAndAutomaticAuditFields() {
        val payload = samplePayload()
        val legacyV9 = withoutMt5V10Fields(FullAppBackupCodec.encode(payload))
            .replace("\"schemaVersion\":12", "\"schemaVersion\":9")

        val decoded = FullAppBackupCodec.decode(legacyV9)

        assertTrue(decoded.room.mt5TradeIdentities.isEmpty())
        assertTrue(decoded.room.mt5InboxEvents.all { it.eventDetailsJson == null })
        assertTrue(decoded.room.mt5InboxEvents.all { it.autoAppliedTradeId == null })
        assertTrue(decoded.room.mt5InboxEvents.all { it.autoBeforeJson == null && it.autoAfterJson == null })
        assertEquals(payload.room.tradingPeriodGoals, decoded.room.tradingPeriodGoals)
    }

    @Test
    fun decodesFrozenOriginalVersionOneBackupFixtureWithoutLosingLegacyRecords() {
        val fixture = requireNotNull(javaClass.getResource("/backup/legacy-full-app-v1.json"))
            .readText()

        val decoded = FullAppBackupCodec.decode(fixture)

        assertEquals(1, decoded.room.tradeRecords.size)
        val trade = decoded.room.tradeRecords.single()
        assertEquals("legacy-v1-trade", trade.id)
        assertEquals("XAUUSD", trade.symbol)
        assertNull(trade.initialStopLoss)
        assertNull(trade.manualMarkPrice)
        assertNull(trade.manualMarkAtEpochMillis)
        assertTrue(decoded.room.tradeEditHistory.isEmpty())
        assertNull(trade.accountAlias)
        assertNull(trade.profitCurrencyCode)
        assertNull(trade.mt5AccountTicket)
        assertEquals("legacy-v1-inbox", decoded.room.mt5InboxEvents.single().id)
        assertEquals(1, decoded.reminders.reminders.size)
        assertEquals(1, decoded.reminders.logs.size)
        assertNull(decoded.reminders.reminders.single().generatedContentFingerprint)
        assertNull(decoded.reminders.reminders.single().snoozedUntilEpochMillis)
    }

    @Test
    fun legacyV6BackupWithoutPlaybookFieldsRestoresWithEmptyDefaults() {
        val current = withoutMt5V10Fields(FullAppBackupCodec.encode(samplePayload()))
        val legacy = current
            .replace("\"schemaVersion\":12", "\"schemaVersion\":6")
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
        val current = withoutMt5V10Fields(FullAppBackupCodec.encode(samplePayload()))
        val legacy = current
            .replace("\"schemaVersion\":12", "\"schemaVersion\":5")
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
        val current = withoutMt5V10Fields(FullAppBackupCodec.encode(samplePayload()))
        val legacy = current
             .replace("\"schemaVersion\":12", "\"schemaVersion\":4")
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
        val legacy = withoutMt5V10Fields(current)
              .replace("\"schemaVersion\":12", "\"schemaVersion\":1")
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
    fun manualMarkFieldsRoundTripForAnOpenTrade() {
        val payload = samplePayload()
        val openTrade = payload.room.tradeRecords.single().copy(
            exitPrice = null,
            closedAtEpochMillis = null,
            manualMarkPrice = 2_005.0,
            manualMarkAtEpochMillis = 107L,
        )
        val openPayload = payload.copy(room = payload.room.copy(tradeRecords = listOf(openTrade)))
        val encoded = FullAppBackupCodec.encode(openPayload)
        val encodedTrade = JSONObject(encoded).getJSONObject("room").getJSONArray("tradeRecords").getJSONObject(0)
        assertEquals(2_005.0, encodedTrade.getDouble("manualMarkPrice"), 0.0)
        val decoded = FullAppBackupCodec.decode(encoded)
        val restored = decoded.room.tradeRecords.single()
        assertEquals(1_990.0, restored.initialStopLoss!!, 0.0)
        assertEquals(2_005.0, restored.manualMarkPrice!!, 0.0)
        assertEquals(107L, restored.manualMarkAtEpochMillis)
    }

    @Test
    fun decodesVersionTenBackupWithoutInitialStopManualMarkOrTradeEditHistory() {
        val root = JSONObject(FullAppBackupCodec.encode(samplePayload()))
            .put("schemaVersion", 10)
        val room = root.getJSONObject("room")
        val trade = room.getJSONArray("tradeRecords").getJSONObject(0)
        trade.remove("initialStopLoss")
        trade.remove("manualMarkPrice")
        trade.remove("manualMarkAtEpochMillis")
        room.remove("tradeEditHistory")

        val decoded = FullAppBackupCodec.decode(root.toString())
        val restoredTrade = decoded.room.tradeRecords.single()
        assertNull(restoredTrade.initialStopLoss)
        assertNull(restoredTrade.manualMarkPrice)
        assertNull(restoredTrade.manualMarkAtEpochMillis)
        assertTrue(decoded.room.tradeEditHistory.isEmpty())
    }

    @Test
    fun rejectsUnsupportedSchemaAndMalformedPayload() {
        val payload = FullAppBackupCodec.encode(samplePayload())
        val futureVersion = payload.replace("\"schemaVersion\":12", "\"schemaVersion\":99")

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

    private fun withoutMt5V10Fields(json: String): String {
        val root = JSONObject(json)
        val room = root.getJSONObject("room")
        room.remove("mt5TradeIdentities")
        room.remove("tradeEditHistory")
        room.optJSONArray("tradeRecords")?.let { trades ->
            for (index in 0 until trades.length()) {
                val trade = trades.getJSONObject(index)
                trade.remove("initialStopLoss")
                trade.remove("manualMarkPrice")
                trade.remove("manualMarkAtEpochMillis")
            }
        }
        val inboxEvents = room.optJSONArray("mt5InboxEvents") ?: return root.toString()
        val newFields = listOf(
            "eventDetailsJson",
            "autoAppliedTradeId",
            "autoAppliedAction",
            "autoAppliedBy",
            "autoAppliedAtEpochMillis",
            "autoUndoneAtEpochMillis",
            "autoBeforeJson",
            "autoAfterJson",
        )
        for (index in 0 until inboxEvents.length()) {
            val event = inboxEvents.getJSONObject(index)
            newFields.forEach(event::remove)
        }
        return root.toString()
    }

    private fun withoutMt5V10Fields(payload: FullAppBackupPayload): FullAppBackupPayload =
        payload.copy(
            room = payload.room.copy(
                mt5TradeIdentities = emptyList(),
                tradeEditHistory = emptyList(),
                tradeRecords = payload.room.tradeRecords.map { trade ->
                    trade.copy(initialStopLoss = null, manualMarkPrice = null, manualMarkAtEpochMillis = null)
                },
                mt5InboxEvents = payload.room.mt5InboxEvents.map { event ->
                    event.copy(
                        eventDetailsJson = null,
                        autoAppliedTradeId = null,
                        autoAppliedAction = null,
                        autoAppliedBy = null,
                        autoAppliedAtEpochMillis = null,
                        autoUndoneAtEpochMillis = null,
                        autoBeforeJson = null,
                        autoAfterJson = null,
                    )
                },
            ),
        )

    private fun samplePayloadWithProfiles(): FullAppBackupPayload {
        val payload = samplePayload()
        val account = TradingAccountProfileEntity(
            id = "account-profile-1",
            name = "Main account",
            currencyCode = "USD",
            balance = 10_000.0,
            equity = 10_500.0,
            riskBasis = "EQUITY",
            riskPercent = 1.0,
            provenance = "USER_ENTERED",
            confirmedAtEpochMillis = 150L,
            archivedAtEpochMillis = null,
            createdAtEpochMillis = 100L,
            updatedAtEpochMillis = 200L,
        )
        val instrument = TradingInstrumentProfileEntity(
            id = "instrument-profile-1",
            symbol = "XAUUSD",
            contractSize = 100.0,
            tickSize = 0.01,
            tickValuePerLot = 1.0,
            tickValueCurrencyCode = "USD",
            minimumVolume = 0.01,
            maximumVolume = 100.0,
            volumeStep = 0.01,
            provenance = "USER_ENTERED",
            confirmedAtEpochMillis = 150L,
            archivedAtEpochMillis = null,
            createdAtEpochMillis = 100L,
            updatedAtEpochMillis = 200L,
        )
        val trade = payload.room.tradeRecords.single().copy(
            accountProfileId = account.id,
            instrumentProfileId = instrument.id,
        )
        return payload.copy(
            room = payload.room.copy(
                tradeRecords = listOf(trade),
                tradingAccountProfiles = listOf(account),
                tradingInstrumentProfiles = listOf(instrument),
            ),
        )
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
                    "trade-1", "XAUUSD", "BUY", 2_000.0, 1_990.0, 2_020.0, 2_010.0, 0.1, 100L, 200L, 10.0,
                    "plan", 1L, 2L, "Monta Primary", "USD", "123456",
                    setupId = "setup-1",
                    setupRuleTitlesJson = "{\"rule-1\":\"Retest\"}",
                    setupChecklistJson = "{\"rule-1\":true}",
                    emotionBefore = 2,
                    emotionAfter = 4,
                    mistakeTagsJson = "[\"FOMO\"]",
                    planAdherence = true,
                    initialStopLoss = 1_990.0,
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
            tradingPeriodGoals = listOf(TradingPeriodGoalEntity("goal-1", "WEEKLY", "REALIZED_R", null, 5.0, 1L, 2L)),
            mt5TradeIdentities = listOf(
                Mt5TradeIdentityEntity("identity-1", "trade-1", "123456", null, "ORDER_TICKET", "456789", 100L),
            ),
            mt5InboxEvents = listOf(
                Mt5NotificationInboxEntity(
                    id = "inbox-1",
                    deduplicationKey = "digest-1",
                    accountTicket = "123456",
                    eventKind = "DEAL",
                    referenceTicket = "987",
                    side = "BUY",
                    volume = 0.1,
                    symbol = "XAUUSD",
                    price = 2_000.0,
                    stopLoss = 1_990.0,
                    takeProfit = 2_020.0,
                    profit = 1.5,
                    profitCurrency = "USD",
                    postedAtEpochMillis = 100L,
                    capturedAtEpochMillis = 101L,
                    reviewState = "AUTO_APPLIED",
                    eventDetailsJson = "{}",
                    autoAppliedTradeId = "trade-1",
                    autoAppliedAction = "DEAL_CLOSE",
                    autoAppliedBy = "RELATED_ORDER_TICKET",
                    autoAppliedAtEpochMillis = 102L,
                    autoBeforeJson = "{}",
                    autoAfterJson = "{}",
                ),
                Mt5NotificationInboxEntity(
                    "inbox-market", "digest-market", "123456", "ORDER", "988", "BUY", 0.02, "BTCUSD", null,
                    43_877.70, 41_452.12, null, null, 102L, 103L, "PENDING",
                ),
            ),
            tradeEditHistory = listOf(
                TradeEditHistoryEntity(
                    id = "history-1",
                    tradeId = "trade-1",
                    revision = 1,
                    editedAtEpochMillis = 106L,
                    reason = "corrected typo",
                    changesJson = """[{ "f":"EXIT_PRICE", "b":null, "a":"2000", "d":false }]""",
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
