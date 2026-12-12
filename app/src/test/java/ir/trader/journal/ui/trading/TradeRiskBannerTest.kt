package ir.trader.journal.ui.trading

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import ir.trader.journal.domain.model.PropFirmRiskProfile
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.ui.theme.TraderJournalTheme
import java.time.Instant
import org.junit.Rule
import org.junit.Test

class TradeRiskBannerTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun rendersAnExplicitUnconfiguredStateInsteadOfAssumingDefaultLimits() {
        compose.setContent {
            TraderJournalTheme {
                TradeRiskBanner(
                    trades = emptyList(),
                    profiles = emptyList(),
                    timezoneId = "Asia/Tehran",
                    nowEpochMillis = Instant.parse("2026-01-05T12:00:00Z").toEpochMilli(),
                )
            }
        }

        compose.onNodeWithTag("trade_risk_banner").assertIsDisplayed()
        compose.onNodeWithTag("trade_risk_unconfigured").assertIsDisplayed()
    }

    @Test
    fun rendersRecordedDailyLossNearTheManuallyEnteredLimit() {
        val now = Instant.parse("2026-01-05T12:00:00Z").toEpochMilli()
        val trade = closedTrade(
            id = "daily-loss",
            profitLoss = -85.0,
            currency = "USD",
            closedAt = now,
        )
        val profile = PropFirmRiskProfile(
            id = "profile-1",
            name = "Manual challenge",
            sourceLabel = "Challenge rulebook",
            currencyCode = "USD",
            dailyDrawdownLimit = 100.0,
        )

        compose.setContent {
            TraderJournalTheme {
                TradeRiskBanner(
                    trades = listOf(trade),
                    profiles = listOf(profile),
                    timezoneId = "UTC",
                    nowEpochMillis = now,
                )
            }
        }

        compose.onNodeWithTag("trade_risk_profile_profile-1").assertIsDisplayed()
        compose.onNodeWithTag("trade_risk_source_profile-1").assertIsDisplayed()
        compose.onNodeWithTag("trade_risk_rule_profile-1_0").assertIsDisplayed()
        compose.onNodeWithTag("trade_risk_status_profile-1_0").assertIsDisplayed()
        compose.onNodeWithTag("trade_risk_measurement_profile-1_0").assertIsDisplayed()
    }

    @Test
    fun mixedCurrencyLossDataIsShownAsUnknownRatherThanSummed() {
        val now = Instant.parse("2026-01-05T12:00:00Z").toEpochMilli()
        val usdProfile = PropFirmRiskProfile(
            id = "usd-profile",
            name = "USD challenge",
            sourceLabel = "Personal risk plan",
            currencyCode = "USD",
            overallDrawdownLimit = 500.0,
        )
        val trades = listOf(
            closedTrade("usd", -80.0, "USD", now),
            closedTrade("eur", -70.0, "EUR", now),
        )

        compose.setContent {
            TraderJournalTheme {
                TradeRiskBanner(
                    trades = trades,
                    profiles = listOf(usdProfile),
                    timezoneId = "UTC",
                    nowEpochMillis = now,
                )
            }
        }

        compose.onNodeWithTag("trade_risk_status_usd-profile_0").assertIsDisplayed()
    }

    private fun closedTrade(
        id: String,
        profitLoss: Double,
        currency: String,
        closedAt: Long,
    ) = TradeRecord(
        id = id,
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 2_000.0,
        exitPrice = 1_990.0,
        openedAtEpochMillis = closedAt - 60_000L,
        closedAtEpochMillis = closedAt,
        profitLoss = profitLoss,
        profitCurrencyCode = currency,
    )
}
