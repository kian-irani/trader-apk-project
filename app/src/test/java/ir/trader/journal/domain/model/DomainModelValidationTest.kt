package ir.trader.journal.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DomainModelValidationTest {
    @Test
    fun appSettingsAcceptConfiguredValues() {
        val settings = AppSettings(
            timezoneId = "Asia/Tehran",
            localeTag = "fa-IR",
            themeMode = "dark",
            primarySymbol = "XAUUSD",
            brokerUtcOffsetHours = 2,
            enabledModules = setOf("planner", "trading"),
        )
        assertEquals("XAUUSD", settings.primarySymbol)
        assertEquals("metric", settings.unitsSystem)
        assertEquals(setOf("planner", "trading"), settings.enabledModules)
    }

    @Test
    fun appSettingsAcceptAmoledTheme() {
        assertEquals("amoled", AppSettings(themeMode = "amoled").themeMode)
    }

    @Test
    fun appSettingsRejectInvalidConfiguration() {
        assertThrows(IllegalArgumentException::class.java) { AppSettings(timezoneId = " ") }
        assertThrows(IllegalArgumentException::class.java) { AppSettings(timezoneId = "Not/AZone") }
        assertThrows(IllegalArgumentException::class.java) { AppSettings(themeMode = "sepia") }
        assertThrows(IllegalArgumentException::class.java) { AppSettings(unitsSystem = "unknown") }
        assertThrows(IllegalArgumentException::class.java) { AppSettings(primarySymbol = "XAU/USD") }
        assertThrows(IllegalArgumentException::class.java) { AppSettings(brokerUtcOffsetHours = 15) }
        assertThrows(IllegalArgumentException::class.java) { AppSettings(enabledModules = setOf(" ")) }
    }

    @Test
    fun plannerTaskRejectsInvalidSchedulingAndPriority() {
        assertThrows(IllegalArgumentException::class.java) { PlannerTask(title = " ") }
        assertThrows(IllegalArgumentException::class.java) { PlannerTask(title = "Task", startMinuteOfDay = 1440) }
        assertThrows(IllegalArgumentException::class.java) { PlannerTask(title = "Task", durationMinutes = 0) }
        assertThrows(IllegalArgumentException::class.java) { PlannerTask(title = "Task", priority = 6) }
        assertThrows(IllegalArgumentException::class.java) { PlannerTask(title = "Task", repeatDaysMask = 128) }
    }

    @Test
    fun plannerTaskRejectsUpdatedTimeBeforeCreation() {
        assertThrows(IllegalArgumentException::class.java) {
            PlannerTask(title = "Task", createdAtEpochMillis = 10, updatedAtEpochMillis = 9)
        }
    }

    @Test
    fun sleepRecordRejectsInvalidDurationAndQuality() {
        assertThrows(IllegalArgumentException::class.java) {
            SleepRecord(bedtimeEpochMillis = 2_000, wakeTimeEpochMillis = 1_000)
        }
        assertThrows(IllegalArgumentException::class.java) {
            SleepRecord(bedtimeEpochMillis = 1_000, wakeTimeEpochMillis = 1_000 + 37L * 60L * 60L * 1000L)
        }
        assertThrows(IllegalArgumentException::class.java) {
            SleepRecord(bedtimeEpochMillis = 1_000, wakeTimeEpochMillis = 2_000, quality = 6)
        }
    }

    @Test
    fun habitRejectsNonFiniteTargetsAndEmptyFrequency() {
        assertThrows(IllegalArgumentException::class.java) { Habit(title = "Water", targetValue = Double.NaN) }
        assertThrows(IllegalArgumentException::class.java) { Habit(title = "Water", targetValue = Double.POSITIVE_INFINITY) }
        assertThrows(IllegalArgumentException::class.java) { Habit(title = "Water", frequencyDaysMask = 0) }
    }

    @Test
    fun habitLogRejectsNegativeOrNonFiniteValues() {
        assertThrows(IllegalArgumentException::class.java) { HabitLog("habit", 20_000, -1.0) }
        assertThrows(IllegalArgumentException::class.java) { HabitLog("habit", 20_000, Double.NaN) }
    }

    @Test
    fun tradeRecordRejectsInvalidPricesAndChronology() {
        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAU/USD", direction = TradeDirection.BUY, entryPrice = 2_000.0, openedAtEpochMillis = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 0.0, openedAtEpochMillis = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2_000.0, stopLoss = -1.0, openedAtEpochMillis = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2_000.0, openedAtEpochMillis = 2, closedAtEpochMillis = 1)
        }
    }

    @Test
    fun tradeRecordValidatesStopAndTargetAgainstDirection() {
        val buy = TradeRecord(
            symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2_000.0,
            stopLoss = 1_990.0, takeProfit = 2_010.0, openedAtEpochMillis = 1,
        )
        val sell = TradeRecord(
            symbol = "XAUUSD", direction = TradeDirection.SELL, entryPrice = 2_000.0,
            stopLoss = 2_010.0, takeProfit = 1_990.0, openedAtEpochMillis = 1,
        )
        assertEquals(1_990.0, buy.stopLoss!!, 0.0)
        assertEquals(1_990.0, sell.takeProfit!!, 0.0)

        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2_000.0, stopLoss = 2_010.0, openedAtEpochMillis = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2_000.0, takeProfit = 1_990.0, openedAtEpochMillis = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.SELL, entryPrice = 2_000.0, stopLoss = 1_990.0, openedAtEpochMillis = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.SELL, entryPrice = 2_000.0, takeProfit = 2_010.0, openedAtEpochMillis = 1)
        }
    }

    @Test
    fun tradeRecordRejectsNonFiniteVolumeAndProfitLoss() {
        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.SELL, entryPrice = 2_000.0, volume = Double.NaN, openedAtEpochMillis = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.SELL, entryPrice = 2_000.0, profitLoss = Double.POSITIVE_INFINITY, openedAtEpochMillis = 1)
        }
    }
}
