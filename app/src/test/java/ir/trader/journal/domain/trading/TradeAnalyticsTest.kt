package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeAnalyticsTest {
    @Test fun summarizesWinsLossesBreakevenAndAbsoluteDrawdown() {
        val trades = listOf(
            trade("win", 100.0, closedAt = 10L),
            trade("loss", -50.0, closedAt = 20L),
            trade("flat", 0.0, closedAt = 30L),
            openTrade("open", currency = "USD"),
        )
        val summary = TradeAnalytics.summarize(trades)

        assertEquals(1, summary.openTradeCount)
        assertEquals(3, summary.closedTradeCount)
        assertEquals(3, summary.scoredTradeCount)
        assertEquals(1, summary.wins)
        assertEquals(1, summary.losses)
        assertEquals(1, summary.breakeven)
        assertEquals(100.0 / 3.0, summary.winRatePercent!!, 0.000001)
        assertEquals(100.0, summary.grossProfit, 0.000001)
        assertEquals(50.0, summary.grossLoss, 0.000001)
        assertEquals(50.0, summary.netProfit, 0.000001)
        assertEquals(2.0, summary.profitFactor!!, 0.000001)
        assertEquals(50.0 / 3.0, summary.expectancyPerTrade!!, 0.000001)
        assertEquals(100.0, summary.averageWin!!, 0.000001)
        assertEquals(-50.0, summary.averageLoss!!, 0.000001)
        assertEquals(50.0, summary.maximumDrawdown, 0.000001)
        assertEquals(null, summary.maximumDrawdownR)
        assertEquals(0, summary.riskScoredTradeCount)
        assertEquals(1, summary.maximumConsecutiveLosses)
        assertTrue(summary.shouldWarnSmallSample)
        assertEquals(100.0, summary.bestTradeProfitLoss!!, 0.000001)
        assertEquals(-50.0, summary.worstTradeProfitLoss!!, 0.000001)
    }

    @Test fun separatesUnscoredClosedTradesAndDoesNotInventProfitFactor() {
        val summary = TradeAnalytics.summarize(
            listOf(
                TradeRecord(
                    id = "unscored", symbol = "XAUUSD", direction = TradeDirection.BUY,
                    entryPrice = 2000.0, exitPrice = 2010.0, openedAtEpochMillis = 1L,
                    closedAtEpochMillis = 2L, profitLoss = null, accountAlias = "Test Account",
                ),
                openTrade("open"),
            ),
        )
        assertEquals(1, summary.openTradeCount)
        assertEquals(1, summary.closedTradeCount)
        assertEquals(0, summary.scoredTradeCount)
        assertEquals(1, summary.unscoredClosedTradeCount)
        assertNull(summary.winRatePercent)
        assertNull(summary.profitFactor)
        assertNull(summary.expectancyPerTrade)
        assertEquals(0.0, summary.maximumDrawdown, 0.0)
        assertNull(summary.maximumDrawdownR)
        assertNull(summary.maximumConsecutiveLosses)
        assertEquals(false, summary.shouldWarnSmallSample)
    }

    @Test fun monetaryMetricsStaySeparatedByAccountAliasAndCurrency() {
        val trades = listOf(
            trade("usd-win", 100.0, closedAt = 10L, accountAlias = "Monta Primary", currency = "USD"),
            trade("usd-loss", -20.0, closedAt = 20L, accountAlias = "monta primary", currency = "USD"),
            trade("eur-win", 50.0, closedAt = 30L, accountAlias = "Monta Primary", currency = "EUR"),
            trade("unknown-currency", 900.0, closedAt = 40L, accountAlias = "Monta Primary", currency = null),
            trade("other-account", 7.0, closedAt = 50L, accountAlias = "Other Account", currency = "USD"),
        )

        val groups = TradeAnalytics.groupByAccountAndCurrency(trades)

        assertEquals(4, groups.size)
        assertEquals(80.0, groups.single { it.accountAlias == "Monta Primary" && it.profitCurrencyCode == "USD" }.summary.netProfit, 0.000001)
        assertEquals(50.0, groups.single { it.profitCurrencyCode == "EUR" }.summary.netProfit, 0.000001)
        assertEquals(0.0, groups.single { it.profitCurrencyCode == null }.summary.netProfit, 0.000001)
        assertEquals(1, groups.single { it.profitCurrencyCode == null }.summary.unknownCurrencyTradeCount)
        assertEquals(7.0, groups.single { it.accountAlias == "Other Account" }.summary.netProfit, 0.000001)
        assertTrue(runCatching { TradeAnalytics.summarize(trades) }.isFailure)
    }

    @Test
    fun distinctProfileIdsNeverMergeEvenWhenLegacyAliasAndCurrencyMatch() {
        val trades = listOf(
            trade("profile-a", 100.0, 10L, accountAlias = "Shared Alias", currency = "USD")
                .copy(accountProfileId = "account-a"),
            trade("profile-b", 25.0, 20L, accountAlias = "shared alias", currency = "USD")
                .copy(accountProfileId = "account-b"),
        )

        val groups = TradeAnalytics.groupByAccountAndCurrency(trades)

        assertEquals(2, groups.size)
        assertEquals(setOf("account-a", "account-b"), groups.mapNotNull { it.accountProfileId }.toSet())
        assertEquals(100.0, groups.single { it.accountProfileId == "account-a" }.summary.netProfit, 0.000001)
        assertEquals(25.0, groups.single { it.accountProfileId == "account-b" }.summary.netProfit, 0.000001)
        assertTrue(runCatching { TradeAnalytics.summarize(trades) }.isFailure)
    }

    @Test
    fun sameProfileIdCombinesAliasChangesButKeepsCurrenciesSeparate() {
        val trades = listOf(
            trade("profile-usd-a", 100.0, 10L, accountAlias = "Old Alias", currency = "USD")
                .copy(accountProfileId = "account-a"),
            trade("profile-usd-b", -20.0, 20L, accountAlias = "Renamed Alias", currency = "USD")
                .copy(accountProfileId = "account-a"),
            trade("profile-eur", 30.0, 30L, accountAlias = "Another Alias", currency = "EUR")
                .copy(accountProfileId = "account-a"),
        )

        val groups = TradeAnalytics.groupByAccountAndCurrency(trades)

        assertEquals(2, groups.size)
        assertEquals(1, groups.mapNotNull { it.accountProfileId }.distinct().size)
        assertEquals(80.0, groups.single { it.profitCurrencyCode == "USD" }.summary.netProfit, 0.000001)
        assertEquals(30.0, groups.single { it.profitCurrencyCode == "EUR" }.summary.netProfit, 0.000001)
        assertEquals(80.0, TradeAnalytics.summarize(trades.take(2)).netProfit, 0.000001)
        assertTrue(runCatching { TradeAnalytics.summarize(trades) }.isFailure)
    }

    @Test
    fun profileLinkedAndLegacyAliasAccountsRemainSeparate() {
        val trades = listOf(
            trade("profile-linked", 70.0, 10L, accountAlias = "Shared Alias", currency = "USD")
                .copy(accountProfileId = "account-a"),
            trade("legacy-alias", 15.0, 20L, accountAlias = "shared alias", currency = "USD"),
        )

        val groups = TradeAnalytics.groupByAccountAndCurrency(trades)

        assertEquals(2, groups.size)
        assertEquals(1, groups.count { it.accountProfileId == "account-a" })
        assertEquals(1, groups.count { it.accountProfileId == null })
        assertEquals(70.0, groups.single { it.accountProfileId == "account-a" }.summary.netProfit, 0.000001)
        assertEquals(15.0, groups.single { it.accountProfileId == null }.summary.netProfit, 0.000001)
    }

    @Test fun monetaryTradesWithUnknownAccountOrCurrencyRemainIndividuallyScoped() {
        val unknownAccountTrades = listOf(
            trade("unknown-account-a", 100.0, 10L, accountAlias = null, currency = "USD"),
            trade("unknown-account-b", 200.0, 20L, accountAlias = null, currency = "USD"),
        )
        val unknownCurrencyTrades = listOf(
            trade("unknown-currency-a", 300.0, 30L, accountAlias = "Monta Primary", currency = null),
            trade("unknown-currency-b", 400.0, 40L, accountAlias = "Monta Primary", currency = null),
        )

        val groups = TradeAnalytics.groupByAccountAndCurrency(unknownAccountTrades + unknownCurrencyTrades)

        assertEquals(4, groups.size)
        assertEquals(listOf(100.0, 200.0), groups.take(2).map { it.summary.netProfit }.sorted())
        assertEquals(listOf(0.0, 0.0), groups.drop(2).map { it.summary.netProfit }.sorted())
        assertEquals(listOf(300.0, 400.0), groups.drop(2).map { it.trades.single().profitLoss!! }.sorted())
        assertEquals(listOf(1, 1), groups.drop(2).map { it.summary.unknownCurrencyTradeCount })
        assertTrue(runCatching { TradeAnalytics.summarize(unknownAccountTrades) }.isFailure)
        assertTrue(runCatching { TradeAnalytics.summarize(unknownCurrencyTrades) }.isFailure)
    }

    @Test fun averageRealizedRUsesOnlyTradesWithValidStopRisk() {
        val buy = TradeRecord(
            id = "buy", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 100.0, stopLoss = 90.0, exitPrice = 110.0,
            openedAtEpochMillis = 1L, closedAtEpochMillis = 2L, profitLoss = 20.0,
            accountAlias = "Test Account",
            profitCurrencyCode = "USD",
        )
        val sell = TradeRecord(
            id = "sell", symbol = "EURUSD", direction = TradeDirection.SELL,
            entryPrice = 100.0, stopLoss = 110.0, exitPrice = 90.0,
            openedAtEpochMillis = 3L, closedAtEpochMillis = 4L, profitLoss = 10.0,
            accountAlias = "Test Account",
            profitCurrencyCode = "USD",
        )
        assertEquals(1.0, TradeAnalytics.summarize(listOf(buy, sell)).averageRealizedR!!, 0.000001)
        val unknownCurrency = TradeRecord(
            id = "unknown-currency-r", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 100.0, stopLoss = 90.0, exitPrice = 120.0,
            openedAtEpochMillis = 5L, closedAtEpochMillis = 6L, profitLoss = 30.0,
        )
        val unknownGroup = TradeAnalytics.groupByAccountAndCurrency(listOf(unknownCurrency)).single()
        assertNull(unknownGroup.summary.winRatePercent)
        assertEquals(2.0, unknownGroup.summary.averageRealizedR!!, 0.000001)
        assertEquals(0.0, unknownGroup.summary.maximumDrawdownR!!, 0.000001)
        assertEquals(1, unknownGroup.summary.riskScoredTradeCount)
    }

    @Test fun anonymousAccountRiskMetricsAreNotCombined() {
        val first = TradeRecord(
            id = "anonymous-risk-1",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 100.0,
            stopLoss = 90.0,
            exitPrice = 110.0,
            openedAtEpochMillis = 1L,
            closedAtEpochMillis = 2L,
        )
        val second = TradeRecord(
            id = "anonymous-risk-2",
            symbol = "EURUSD",
            direction = TradeDirection.SELL,
            entryPrice = 100.0,
            stopLoss = 110.0,
            exitPrice = 90.0,
            openedAtEpochMillis = 3L,
            closedAtEpochMillis = 4L,
        )

        val groups = TradeAnalytics.groupByAccountAndCurrency(listOf(first, second))
        assertEquals(2, groups.size)
        assertEquals(listOf(1, 1), groups.map { it.summary.riskScoredTradeCount })
        assertEquals(listOf(1.0, 1.0), groups.map { it.summary.averageRealizedR })
        assertTrue(runCatching { TradeAnalytics.summarize(listOf(first, second)) }.isFailure)
    }

    @Test fun computesMaximumDrawdownInRAndLossStreakInCloseTimeOrder() {
        val trades = listOf(
            riskTrade("late-win", 50.0, exit = 110.0, closedAt = 60L),
            riskTrade("breakeven", 0.0, exit = 100.0, closedAt = 40L),
            riskTrade("second-loss", -100.0, exit = 80.0, closedAt = 30L),
            riskTrade("first-loss", -50.0, exit = 90.0, closedAt = 20L),
            riskTrade("early-win", 200.0, exit = 120.0, closedAt = 10L),
        )

        val summary = TradeAnalytics.summarize(trades)

        assertEquals(5, summary.riskScoredTradeCount)
        assertEquals(3.0, summary.maximumDrawdownR!!, 0.000001)
        assertEquals(2, summary.maximumConsecutiveLosses)
        assertEquals(0.0, summary.averageRealizedR!!, 0.000001)
    }

    @Test
    fun cumulativeRealizedRUsesRecordedClosedTradesInCloseTimeOrderAndSkipsUnknownRisk() {
        val trades = listOf(
            riskTrade("late-win", 20.0, exit = 120.0, closedAt = 30L),
            TradeRecord(
                id = "missing-stop",
                symbol = "EURUSD",
                direction = TradeDirection.BUY,
                entryPrice = 100.0,
                exitPrice = 105.0,
                openedAtEpochMillis = 15L,
                closedAtEpochMillis = 20L,
            ),
            riskTrade("early-loss", -10.0, exit = 90.0, closedAt = 10L),
        )

        assertEquals(listOf(-1.0, 1.0), TradeAnalytics.cumulativeRealizedR(trades))
        assertEquals(listOf(1.0), TradeAnalytics.cumulativeRealizedR(listOf(riskTrade("single", 10.0, exit = 110.0, closedAt = 10L))))
    }

    @Test fun breakevenAndWinsResetTheLongestLossStreak() {
        val trades = listOf(
            trade("loss-1", -10.0, closedAt = 10L),
            trade("flat", 0.0, closedAt = 20L),
            trade("loss-2", -20.0, closedAt = 30L),
            trade("loss-3", -30.0, closedAt = 40L),
            trade("win", 40.0, closedAt = 50L),
            trade("loss-4", -10.0, closedAt = 60L),
        )

        assertEquals(2, TradeAnalytics.summarize(trades).maximumConsecutiveLosses)
    }

    @Test fun deterministicFixturesPreservePnlAndCountInvariants() {
        for (fixtureSize in 1..40) {
            val trades = (0 until fixtureSize).map { index ->
                val pnl = when (index % 5) {
                    0 -> 120.0
                    1 -> -45.0
                    2 -> 0.0
                    3 -> 25.0
                    else -> -80.0
                }
                trade(
                    id = "property-$fixtureSize-$index",
                    pnl = pnl,
                    closedAt = (index + 1L) * 100L,
                )
            }.reversed()
            val summary = TradeAnalytics.summarize(trades)

            assertEquals(
                summary.scoredTradeCount,
                summary.wins + summary.losses + summary.breakeven,
            )
            assertEquals(
                summary.grossProfit - summary.grossLoss,
                summary.netProfit,
                0.000001,
            )
            assertEquals(
                summary.netProfit / summary.scoredTradeCount,
                summary.expectancyPerTrade!!,
                0.000001,
            )
            assertTrue(summary.maximumDrawdown >= 0.0)
            if (summary.grossLoss == 0.0) {
                assertNull(summary.profitFactor)
            } else {
                assertEquals(summary.grossProfit / summary.grossLoss, summary.profitFactor!!, 0.000001)
            }
        }
    }

    @Test fun onlyWinningTradesHaveUndefinedProfitFactorAndZeroLossStreak() {
        val summary = TradeAnalytics.summarize(
            listOf(
                trade("winner-1", 10.0, closedAt = 10L),
                trade("winner-2", 20.0, closedAt = 20L),
            ),
        )

        assertNull(summary.profitFactor)
        assertEquals(0, summary.maximumConsecutiveLosses)
        assertEquals(15.0, summary.expectancyPerTrade!!, 0.000001)
    }

    @Test fun lowSampleWarningUsesThirtyScoredTradesAsAnInformationalThreshold() {
        val twentyNine = (1..29).map { index ->
            trade("sample-29-$index", 10.0, closedAt = (index + 1L))
        }
        val thirty = (1..30).map { index ->
            trade("sample-30-$index", 10.0, closedAt = (index + 1L))
        }

        assertTrue(TradeAnalytics.summarize(twentyNine).shouldWarnSmallSample)
        assertEquals(false, TradeAnalytics.summarize(thirty).shouldWarnSmallSample)
    }

    @Test fun allLosingTradesHaveZeroProfitFactorAndCorrectDrawdown() {
        val summary = TradeAnalytics.summarize(
            listOf(
                trade("loss-1", -10.0, closedAt = 10L),
                trade("loss-2", -20.0, closedAt = 20L),
            ),
        )

        assertEquals(0.0, summary.profitFactor!!, 0.0)
        assertEquals(30.0, summary.maximumDrawdown, 0.0)
        assertEquals(2, summary.maximumConsecutiveLosses)
    }

    private fun riskTrade(
        id: String,
        pnl: Double,
        exit: Double,
        closedAt: Long,
    ) = TradeRecord(
        id = id,
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 100.0,
        stopLoss = 90.0,
        exitPrice = exit,
        openedAtEpochMillis = closedAt - 1,
        closedAtEpochMillis = closedAt,
        profitLoss = pnl,
        accountAlias = "Test Account",
        profitCurrencyCode = "USD",
    )

    private fun trade(
        id: String,
        pnl: Double,
        closedAt: Long,
        accountAlias: String? = "Test Account",
        currency: String? = "USD",
    ) = TradeRecord(
        id = id, symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2000.0,
        exitPrice = 2001.0, openedAtEpochMillis = closedAt - 1, closedAtEpochMillis = closedAt,
        profitLoss = pnl, accountAlias = accountAlias, profitCurrencyCode = currency,
    )

    private fun openTrade(id: String, currency: String? = null) = TradeRecord(
        id = id, symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2000.0,
        openedAtEpochMillis = 100L, accountAlias = "Test Account", profitCurrencyCode = currency,
    )
}
