package ir.trader.journal.domain.model

import ir.trader.journal.domain.trading.TradeRiskRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PropFirmRiskProfileTest {
    @Test
    fun profileBuildsOnlyTheExplicitM1AndM2Rules() {
        val profile = PropFirmRiskProfile(
            id = "manual-profile",
            name = "My challenge",
            sourceLabel = "Challenge rulebook",
            currencyCode = "USD",
            accountAlias = "Demo",
            dailyLossLimit = 100.0,
            weeklyLossLimit = 250.0,
            maxTradesPerDay = 3,
            cooldownMinutes = 90,
            dailyDrawdownLimit = 150.0,
            totalDrawdownLimit = 500.0,
        )

        assertEquals(
            listOf(
                TradeRiskRule.DailyLossLimit(100.0, "USD", "Demo"),
                TradeRiskRule.WeeklyLossLimit(250.0, "USD", "Demo"),
                TradeRiskRule.MaxTradesPerDay(3, "Demo"),
                TradeRiskRule.CooldownAfterLoss(90, "Demo"),
                TradeRiskRule.DailyDrawdownLimit(150.0, "USD", "Demo"),
                TradeRiskRule.OverallDrawdownLimit(500.0, "USD", "Demo"),
            ),
            profile.toRules(),
        )
    }

    @Test
    fun monetaryThresholdsRequireAnExplicitSupportedCurrency() {
        assertFalse(
            runCatching {
                PropFirmRiskProfile(
                    name = "No currency",
                    sourceLabel = "Personal plan",
                    dailyLossLimit = 100.0,
                )
            }.isSuccess,
        )
        assertFalse(
            runCatching {
                PropFirmRiskProfile(
                    name = "Zero",
                    sourceLabel = "Rulebook",
                    currencyCode = "USD",
                    dailyLossLimit = 0.0,
                )
            }.isSuccess,
        )
        assertFalse(
            runCatching {
                PropFirmRiskProfile(
                    name = "Fake currency",
                    sourceLabel = "Rulebook",
                    currencyCode = "XXX",
                    totalDrawdownLimit = 100.0,
                )
            }.isSuccess,
        )
        assertFalse(
            runCatching {
                PropFirmRiskProfile(name = "No limits", sourceLabel = "Personal plan")
            }.isSuccess,
        )
    }

    @Test
    fun thresholdSourceIsRequiredAndBounded() {
        assertFalse(
            runCatching {
                PropFirmRiskProfile(name = "No source", sourceLabel = " ", maxTradesPerDay = 2)
            }.isSuccess,
        )
        assertFalse(
            runCatching {
                PropFirmRiskProfile(name = "Long source", sourceLabel = "x".repeat(81), maxTradesPerDay = 2)
            }.isSuccess,
        )
    }

    @Test
    fun allMonetaryThresholdsMustBeFiniteAndWithinTheDeclaredBound() {
        assertFalse(
            runCatching {
                PropFirmRiskProfile(
                    name = "NaN",
                    sourceLabel = "Rulebook",
                    currencyCode = "USD",
                    weeklyLossLimit = Double.NaN,
                )
            }.isSuccess,
        )
        assertFalse(
            runCatching {
                PropFirmRiskProfile(
                    name = "Too high",
                    sourceLabel = "Rulebook",
                    currencyCode = "USD",
                    totalDrawdownLimit = PropFirmRiskProfile.MAX_MONETARY_THRESHOLD + 1.0,
                )
            }.isSuccess,
        )
    }

    @Test
    fun normalizesSupportedCurrencyCodesWithoutAcceptingUnknownCurrencies() {
        assertEquals("USD", PropFirmRiskProfile.normalizeCurrency(" usd "))
        assertEquals("EUR", PropFirmRiskProfile.normalizeCurrency("eur"))
        assertEquals(null, PropFirmRiskProfile.normalizeCurrency("XXX"))
        assertEquals(null, PropFirmRiskProfile.normalizeCurrency("USDT"))
    }
}
