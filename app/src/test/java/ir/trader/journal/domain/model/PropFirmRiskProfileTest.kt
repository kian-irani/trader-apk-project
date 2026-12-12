package ir.trader.journal.domain.model

import ir.trader.journal.domain.trading.TradeRiskRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PropFirmRiskProfileTest {
    @Test
    fun profileBuildsOnlyTheExplicitUserEnteredRules() {
        val profile = PropFirmRiskProfile(
            id = "manual-profile",
            name = "My challenge",
            sourceLabel = "Challenge rulebook",
            currencyCode = "USD",
            accountAlias = "Demo",
            dailyLossLimit = 100.0,
            overallDrawdownLimit = 500.0,
            maxTradesPerDay = 3,
        )

        val rules = profile.toRules()

        assertEquals(3, rules.size)
        assertTrue(rules[0] is TradeRiskRule.DailyLossLimit)
        assertTrue(rules[1] is TradeRiskRule.OverallDrawdownLimit)
        assertTrue(rules[2] is TradeRiskRule.MaxTradesPerDay)
        assertTrue(rules.all { it !is TradeRiskRule.WeeklyLossLimit && it !is TradeRiskRule.CooldownAfterLoss })
    }

    @Test
    fun weeklyAndCooldownRulesAreIncludedOnlyWhenTheOwnerEnteredThem() {
        val profile = PropFirmRiskProfile(
            name = "Weekly profile",
            sourceLabel = "Personal trading plan",
            currencyCode = "EUR",
            weeklyLossLimit = 250.0,
            cooldownMinutes = 90,
        )

        assertEquals(
            listOf(
                TradeRiskRule.WeeklyLossLimit(250.0, "EUR", null),
                TradeRiskRule.CooldownAfterLoss(90, null),
            ),
            profile.toRules(),
        )
    }

    @Test
    fun rejectsMissingCurrencyForMoneyRulesAndInvalidLimits() {
        assertFalse(
            runCatching {
                PropFirmRiskProfile(name = "No currency", sourceLabel = "Personal plan", dailyLossLimit = 100.0)
            }.isSuccess,
        )
        assertFalse(
            runCatching {
                PropFirmRiskProfile(name = "Zero", sourceLabel = "Rulebook", currencyCode = "USD", dailyLossLimit = 0.0)
            }.isSuccess,
        )
        assertFalse(
            runCatching {
                PropFirmRiskProfile(name = "Fake currency", sourceLabel = "Rulebook", currencyCode = "XXX", overallDrawdownLimit = 100.0)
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
    fun normalizesSupportedCurrencyCodesWithoutAcceptingUnknownCurrencies() {
        assertEquals("USD", PropFirmRiskProfile.normalizeCurrency(" usd "))
        assertEquals("EUR", PropFirmRiskProfile.normalizeCurrency("eur"))
        assertEquals(null, PropFirmRiskProfile.normalizeCurrency("XXX"))
        assertEquals(null, PropFirmRiskProfile.normalizeCurrency("USDT"))
    }
}
