package ir.trader.journal.domain.model

import java.util.UUID
import java.util.Currency
import java.time.ZoneId

data class AppSettings(
    val hasCompletedOnboarding: Boolean = false,
    val displayName: String = "",
    val timezoneId: String = "Asia/Tehran",
    val localeTag: String = "fa-IR",
    val unitsSystem: String = "metric",
    val themeMode: String = "system",
    val primarySymbol: String = "XAUUSD",
    val brokerUtcOffsetHours: Int = 2,
    val wakeTimeLocal: String = "07:30",
    val sleepTimeLocal: String = "00:00",
    val trainingDaysMask: Int = 31,
    val enabledModules: Set<String> = AppModuleRegistry.defaults,
    val autoJournalEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val tradingWindows: List<PlannerTimeWindow> = emptyList(),
    val selectedPlannerTemplateId: String = "builtin:trading-day",
) {
    init {
        require(displayName.length <= 60)
        require(timezoneId.isNotBlank() && localeTag.isNotBlank())
        require(runCatching { ZoneId.of(timezoneId) }.isSuccess) { "timezoneId must be a valid IANA/Java time-zone ID" }
        require(unitsSystem in setOf("metric", "imperial"))
        require(themeMode in setOf("system", "light", "dark", "amoled"))
        require(primarySymbol.matches(Regex("[A-Z0-9._-]{1,16}")))
        require(brokerUtcOffsetHours in -12..14)
        require(wakeTimeLocal.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")))
        require(sleepTimeLocal.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")))
        require(trainingDaysMask in 0..127)
        require(tradingWindows.size <= 8 && tradingWindows.map { it.id }.distinct().size == tradingWindows.size)
        require(selectedPlannerTemplateId.isNotBlank())
        require(enabledModules.none(String::isBlank))
    }
}

enum class DailyTaskState { PLANNED, STARTED, DONE, SKIPPED, CANCELLED, RESCHEDULED }

data class PlannerTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val category: String = "general",
    val scheduledDateEpochDay: Long? = null,
    val startMinuteOfDay: Int? = null,
    val durationMinutes: Int? = null,
    val priority: Int = 2,
    val repeatDaysMask: Int = 0,
    val isEnabled: Boolean = true,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
    val generatedFromTemplateId: String? = null,
    val generatedFromTemplateVersion: Int? = null,
    val generatedFingerprint: String? = null,
) {
    init {
        require(id.isNotBlank() && title.isNotBlank() && category.isNotBlank())
        require(startMinuteOfDay == null || startMinuteOfDay in 0..1439)
        require(durationMinutes == null || durationMinutes in 1..1440)
        require(priority in 0..5 && repeatDaysMask in 0..127)
        require(updatedAtEpochMillis >= createdAtEpochMillis)
        require((generatedFromTemplateId == null) == (generatedFromTemplateVersion == null))
        require((generatedFromTemplateId == null) == (generatedFingerprint == null))
        require(generatedFromTemplateId == null || generatedFromTemplateId.isNotBlank())
        require(generatedFromTemplateVersion == null || generatedFromTemplateVersion > 0)
        require(generatedFingerprint == null || generatedFingerprint.matches(Regex("[0-9a-f]{64}")))
    }
}

data class DailyTaskStatus(
    val taskId: String,
    val dateEpochDay: Long,
    val state: DailyTaskState = DailyTaskState.PLANNED,
    val note: String? = null,
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
) {
    init { require(taskId.isNotBlank() && updatedAtEpochMillis >= 0) }
}

data class SleepRecord(
    val id: String = UUID.randomUUID().toString(),
    val bedtimeEpochMillis: Long,
    val wakeTimeEpochMillis: Long,
    val quality: Int? = null,
    val note: String? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
    val sourceRecordId: String? = null,
    val sourceProviderPackageName: String? = null,
    val sourceStartZoneOffsetSeconds: Int? = null,
    val sourceEndZoneOffsetSeconds: Int? = null,
) {
    val durationMinutes: Long get() = (wakeTimeEpochMillis - bedtimeEpochMillis) / 60_000L
    init {
        require(id.isNotBlank() && bedtimeEpochMillis > 0 && wakeTimeEpochMillis > bedtimeEpochMillis)
        require(wakeTimeEpochMillis - bedtimeEpochMillis <= 36L * 60L * 60L * 1000L)
        require(quality == null || quality in 1..5)
        require(updatedAtEpochMillis >= createdAtEpochMillis)
        require((sourceRecordId == null) == (sourceProviderPackageName == null))
        require(sourceRecordId == null || sourceRecordId.isNotBlank())
        require(sourceProviderPackageName == null || sourceProviderPackageName.isNotBlank())
        require(sourceStartZoneOffsetSeconds == null || sourceStartZoneOffsetSeconds in -64_800..64_800)
        require(sourceEndZoneOffsetSeconds == null || sourceEndZoneOffsetSeconds in -64_800..64_800)
    }
}

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val unit: String = "boolean",
    val targetValue: Double = 1.0,
    val frequencyDaysMask: Int = 127,
    val isArchived: Boolean = false,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
) {
    init {
        require(id.isNotBlank() && title.isNotBlank() && unit.isNotBlank())
        require(targetValue.isFinite() && targetValue > 0.0)
        require(frequencyDaysMask in 1..127)
    }
}

data class HabitLog(
    val habitId: String,
    val dateEpochDay: Long,
    val value: Double,
    val note: String? = null,
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
) {
    init {
        require(habitId.isNotBlank() && value.isFinite() && value >= 0.0)
        require(updatedAtEpochMillis >= 0)
    }
}

enum class TradeDirection { BUY, SELL }

enum class TradeMistakeTag {
    FOMO, REVENGE, EARLY_ENTRY, LATE_ENTRY, EARLY_EXIT,
    MOVED_STOP, OVERRISK, IGNORED_SETUP, OVERTRADING, NO_PLAN,
}

data class TradeSetupRule(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
) {
    init {
        require(id.isNotBlank() && id.length <= 64)
        require(title == title.trim() && title.isNotBlank() && title.length <= 100)
    }
}

data class TradeSetup(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String? = null,
    val rules: List<TradeSetupRule> = emptyList(),
    val isArchived: Boolean = false,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    init {
        require(id.isNotBlank() && name == name.trim() && name.isNotBlank() && name.length <= 64)
        require(description == null || description.length <= 500)
        require(rules.size <= 12 && rules.map { it.id }.distinct().size == rules.size)
        require(updatedAtEpochMillis >= createdAtEpochMillis)
    }
}

data class TradeRecord(
    val id: String = UUID.randomUUID().toString(),
    val symbol: String,
    val direction: TradeDirection,
    val entryPrice: Double,
    val stopLoss: Double? = null,
    val takeProfit: Double? = null,
    val exitPrice: Double? = null,
    val volume: Double? = null,
    val openedAtEpochMillis: Long,
    val closedAtEpochMillis: Long? = null,
    val profitLoss: Double? = null,
    val notes: String? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
    /** User-defined local label only; never inferred from broker credentials or account numbers. */
    val accountAlias: String? = null,
    /** Explicit ISO-4217 currency for profitLoss; null means unknown and must not be aggregated with another currency. */
    val profitCurrencyCode: String? = null,
    /** Exact source MT5 account number for imported records; null for manually entered or legacy trades. */
    val mt5AccountTicket: String? = null,
    val setupId: String? = null,
    val setupRuleTitles: Map<String, String> = emptyMap(),
    val setupChecklist: Map<String, Boolean> = emptyMap(),
    val emotionBefore: Int? = null,
    val emotionAfter: Int? = null,
    val mistakeTags: List<String> = emptyList(),
    val planAdherence: Boolean? = null,
    /** Immutable baseline captured when the trade is first recorded; edits never rewrite it. */
    val initialEntryPrice: Double = entryPrice,
    val initialDirection: TradeDirection = direction,
    val initialStopLoss: Double? = stopLoss,
    /** Optional user-entered mark for offline floating-R display; never sourced from a market feed. */
    val manualCurrentPrice: Double? = null,
    val manualCurrentPriceUpdatedAtEpochMillis: Long? = null,
) {
    init {
        require(id.isNotBlank() && symbol.matches(Regex("[A-Z0-9._-]{1,16}")))
        require(entryPrice.isFinite() && entryPrice > 0.0)
        require(stopLoss == null || (stopLoss.isFinite() && stopLoss > 0.0))
        require(takeProfit == null || (takeProfit.isFinite() && takeProfit > 0.0))
        require(exitPrice == null || (exitPrice.isFinite() && exitPrice > 0.0))
        require(volume == null || (volume.isFinite() && volume > 0.0))
        require(profitLoss == null || profitLoss.isFinite())
        require(initialEntryPrice.isFinite() && initialEntryPrice > 0.0)
        require(initialStopLoss == null || (initialStopLoss.isFinite() && initialStopLoss > 0.0))
        when (initialDirection) {
            TradeDirection.BUY -> require(initialStopLoss == null || initialStopLoss < initialEntryPrice)
            TradeDirection.SELL -> require(initialStopLoss == null || initialStopLoss > initialEntryPrice)
        }
        require(manualCurrentPrice == null || (manualCurrentPrice.isFinite() && manualCurrentPrice > 0.0))
        require((manualCurrentPrice == null) == (manualCurrentPriceUpdatedAtEpochMillis == null))
        require(manualCurrentPriceUpdatedAtEpochMillis == null || manualCurrentPriceUpdatedAtEpochMillis > 0L)
        require(manualCurrentPrice == null || (closedAtEpochMillis == null && exitPrice == null)) {
            "Manual current price is only valid for an open trade"
        }
        require(accountAlias == null || (accountAlias == accountAlias.trim() && accountAlias.isNotBlank() && accountAlias.length <= 64))
        require(profitCurrencyCode == null || runCatching { Currency.getInstance(profitCurrencyCode) }.isSuccess)
        require(mt5AccountTicket == null || mt5AccountTicket.matches(Regex("[0-9]{1,32}")))
        require(setupId == null || (setupId.isNotBlank() && setupId.length <= 64))
        require(setupRuleTitles.size <= 12 && setupRuleTitles.all { (id, title) ->
            id.isNotBlank() && id.length <= 64 && title.isNotBlank() && title.length <= 100
        })
        require(setupChecklist.size <= 12 && setupChecklist.keys.all { it.isNotBlank() && it.length <= 64 })
        require(emotionBefore == null || emotionBefore in 1..5)
        require(emotionAfter == null || emotionAfter in 1..5)
        require(mistakeTags.size <= TradeMistakeTag.entries.size)
        require(mistakeTags.size == mistakeTags.distinct().size && mistakeTags.all { tag ->
            TradeMistakeTag.entries.any { it.name == tag }
        })
        require(openedAtEpochMillis > 0)
        require(closedAtEpochMillis == null || closedAtEpochMillis >= openedAtEpochMillis)
        when (direction) {
            TradeDirection.BUY -> {
                require(stopLoss == null || stopLoss < entryPrice) { "Buy stop loss must be below entry price" }
                require(takeProfit == null || takeProfit > entryPrice) { "Buy take profit must be above entry price" }
            }
            TradeDirection.SELL -> {
                require(stopLoss == null || stopLoss > entryPrice) { "Sell stop loss must be above entry price" }
                require(takeProfit == null || takeProfit < entryPrice) { "Sell take profit must be below entry price" }
            }
        }
        require(updatedAtEpochMillis >= createdAtEpochMillis)
    }
}

/** Immutable audit entry created only when a closed trade edit commits successfully. */
data class TradeEditHistory(
    val id: String = UUID.randomUUID().toString(),
    val tradeId: String,
    val revision: Long,
    val editedAtEpochMillis: Long,
    val before: TradeRecord,
    val after: TradeRecord,
) {
    init {
        require(id.isNotBlank() && tradeId.isNotBlank())
        require(revision > 0L && editedAtEpochMillis > 0L)
        require(before.id == tradeId && after.id == tradeId)
        require((before.closedAtEpochMillis != null || before.exitPrice != null) && (after.closedAtEpochMillis != null || after.exitPrice != null))
        require(after.updatedAtEpochMillis >= editedAtEpochMillis)
        require(after.updatedAtEpochMillis > before.updatedAtEpochMillis)
    }
}
