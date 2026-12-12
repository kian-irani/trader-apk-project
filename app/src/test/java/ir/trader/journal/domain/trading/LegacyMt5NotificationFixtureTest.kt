package ir.trader.journal.domain.trading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Identity-free fixtures derived from the legacy grammar and the eight visible phone examples.
 * All account/ticket identifiers, prices, symbols and timestamps are synthetic.
 *
 * This suite records the current Native parser boundary. Position Modified is parsed as a typed
 * domain event, but Room v8 capture rejects it until its before/after values can be persisted.
 */
class LegacyMt5NotificationFixtureTest {
    private data class Expected(
        val kind: Mt5EventKind,
        val ticket: String,
        val side: Mt5TradeSide,
        val volume: Double,
        val symbol: String,
        val price: Double?,
        val stopLoss: Double? = null,
        val takeProfit: Double? = null,
        val profit: Double? = null,
        val currency: String? = null,
        val orderOperation: Mt5OrderOperation? = null,
        val orderType: Mt5OrderType? = null,
        val previousStopLoss: Mt5LevelChange = Mt5LevelChange.Unspecified,
        val updatedStopLoss: Mt5LevelChange = Mt5LevelChange.Unspecified,
        val previousTakeProfit: Mt5LevelChange = Mt5LevelChange.Unspecified,
        val updatedTakeProfit: Mt5LevelChange = Mt5LevelChange.Unspecified,
    )

    private data class Fixture(
        val name: String,
        val grammar: String,
        val notification: String,
        val expected: Expected? = null,
        val screenshotExample: Int? = null,
    )

    private val postedAt = 1_800_000_000_000L
    private val serverTitle = "Synthetic-Demo-Server"
    private val account = "111111"

    private fun fixture(
        name: String,
        grammar: String,
        body: String,
        expected: Expected? = null,
        screenshotExample: Int? = null,
    ) = Fixture(name, grammar, "'$account': $body", expected, screenshotExample)

    private val fixtures = listOf(
        // Eight screenshot examples: these are synthetic rewrites, not copied notification text.
        fixture("visual market buy", "added-market-buy",
            "added order #900001 buy 0.02 BTCUSD at market sl: 43877.70 tp: 41452.12",
            Expected(Mt5EventKind.ORDER, "900001", Mt5TradeSide.BUY, 0.02, "BTCUSD", null,
                stopLoss = 43877.70, takeProfit = 41452.12,
                orderOperation = Mt5OrderOperation.ADDED, orderType = Mt5OrderType.MARKET),
            screenshotExample = 1),
        fixture("visual market sell", "added-market-sell",
            "added order #900002 sell 0.02 BTCUSD at market sl: 43900.00 tp: 41000.00",
            Expected(Mt5EventKind.ORDER, "900002", Mt5TradeSide.SELL, 0.02, "BTCUSD", null,
                stopLoss = 43900.00, takeProfit = 41000.00,
                orderOperation = Mt5OrderOperation.ADDED, orderType = Mt5OrderType.MARKET),
            screenshotExample = 2),
        fixture("visual deal entry", "deal-entry",
            "deal #910001 sell 0.02 BTCUSD at 42808.53 done, based on order #900001",
            Expected(Mt5EventKind.DEAL, "910001", Mt5TradeSide.SELL, 0.02, "BTCUSD", 42808.53),
            screenshotExample = 3),
        fixture("visual deal exit", "deal-exit-negative-profit",
            "deal #910002 buy 0.02 BTCUSD at 42869.29 done, profit: -1.22 USD, based on order #900001",
            Expected(Mt5EventKind.DEAL, "910002", Mt5TradeSide.BUY, 0.02, "BTCUSD", 42869.29,
                profit = -1.22, currency = "USD"),
            screenshotExample = 4),
        fixture("visual position SL modification", "position-modified-sl",
            "position sell 0.02 BTCUSD modified: sl: 43877.70, tp: 40822.16 -> sl: 43560.57, tp: 40822.16",
            Expected(Mt5EventKind.POSITION_MODIFIED, "", Mt5TradeSide.SELL, 0.02, "BTCUSD", null,
                previousStopLoss = Mt5LevelChange.Set(43877.70),
                updatedStopLoss = Mt5LevelChange.Set(43560.57),
                previousTakeProfit = Mt5LevelChange.Set(40822.16),
                updatedTakeProfit = Mt5LevelChange.Set(40822.16)),
            screenshotExample = 5),
        fixture("visual position TP modification", "position-modified-tp",
            "position sell 0.02 BTCUSD modified: sl: 43560.57, tp: 40822.16 -> sl: 43560.57, tp: 42673.48",
            Expected(Mt5EventKind.POSITION_MODIFIED, "", Mt5TradeSide.SELL, 0.02, "BTCUSD", null,
                previousStopLoss = Mt5LevelChange.Set(43560.57),
                updatedStopLoss = Mt5LevelChange.Set(43560.57),
                previousTakeProfit = Mt5LevelChange.Set(40822.16),
                updatedTakeProfit = Mt5LevelChange.Set(42673.48)),
            screenshotExample = 6),
        fixture("visual pending sell limit added", "added-sell-limit",
            "added order #900003 sell limit 0.02 BTCUSD at 43042.03 sl: 43984.83 tp: 41477.83",
            Expected(Mt5EventKind.ORDER, "900003", Mt5TradeSide.SELL, 0.02, "BTCUSD", 43042.03,
                stopLoss = 43984.83, takeProfit = 41477.83,
                orderOperation = Mt5OrderOperation.ADDED, orderType = Mt5OrderType.LIMIT),
            screenshotExample = 7),
        fixture("visual pending sell limit canceled", "canceled-sell-limit",
            "canceled order #900003 sell limit 0.02 BTCUSD at 43042.03 sl: 43984.83 tp: 42120.65",
            Expected(Mt5EventKind.ORDER, "900003", Mt5TradeSide.SELL, 0.02, "BTCUSD", 43042.03,
                stopLoss = 43984.83, takeProfit = 42120.65,
                orderOperation = Mt5OrderOperation.CANCELED, orderType = Mt5OrderType.LIMIT),
            screenshotExample = 8),

        // Market-price variants assert MARKET classification and a null quote without inventing execution data.
        fixture("added market operation", "operation-added",
            "added order #900010 buy 0.10 XAUUSD at market",
            Expected(Mt5EventKind.ORDER, "900010", Mt5TradeSide.BUY, 0.10, "XAUUSD", null,
                orderOperation = Mt5OrderOperation.ADDED, orderType = Mt5OrderType.MARKET)),
        fixture("modified market operation", "operation-modified",
            "modified order #900011 sell 0.10 XAUUSD at market",
            Expected(Mt5EventKind.ORDER, "900011", Mt5TradeSide.SELL, 0.10, "XAUUSD", null,
                orderOperation = Mt5OrderOperation.MODIFIED, orderType = Mt5OrderType.MARKET)),
        fixture("canceled market operation", "operation-canceled",
            "canceled order #900012 buy 0.10 XAUUSD at market",
            Expected(Mt5EventKind.ORDER, "900012", Mt5TradeSide.BUY, 0.10, "XAUUSD", null,
                orderOperation = Mt5OrderOperation.CANCELED, orderType = Mt5OrderType.MARKET)),
        fixture("British canceled spelling", "operation-cancelled",
            "cancelled order #900013 buy 0.10 XAUUSD at market",
            Expected(Mt5EventKind.ORDER, "900013", Mt5TradeSide.BUY, 0.10, "XAUUSD", null,
                orderOperation = Mt5OrderOperation.CANCELED, orderType = Mt5OrderType.MARKET)),
        fixture("expired pending operation", "operation-expired",
            "expired order #900014 sell stop 0.10 XAUUSD at 2650.00",
            Expected(Mt5EventKind.ORDER, "900014", Mt5TradeSide.SELL, 0.10, "XAUUSD", 2650.00,
                orderOperation = Mt5OrderOperation.EXPIRED, orderType = Mt5OrderType.STOP)),
        fixture("added limit order", "order-type-limit",
            "added order #900015 buy limit 0.10 XAUUSD at 2640.00",
            Expected(Mt5EventKind.ORDER, "900015", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2640.00,
                orderOperation = Mt5OrderOperation.ADDED, orderType = Mt5OrderType.LIMIT)),
        fixture("added stop order", "order-type-stop",
            "added order #900016 sell stop 0.10 XAUUSD at 2660.00",
            Expected(Mt5EventKind.ORDER, "900016", Mt5TradeSide.SELL, 0.10, "XAUUSD", 2660.00,
                orderOperation = Mt5OrderOperation.ADDED, orderType = Mt5OrderType.STOP)),
        fixture("added stop-limit order", "order-type-stop-limit",
            "added order #900017 buy stop limit 0.10 XAUUSD at 2670.00",
            Expected(Mt5EventKind.ORDER, "900017", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2670.00,
                orderOperation = Mt5OrderOperation.ADDED, orderType = Mt5OrderType.STOP_LIMIT)),

        // Operation-only order fixtures use a numeric quote to isolate operation parsing.
        fixture("added operation", "operation-added-priced",
            "added order #900030 buy 0.10 XAUUSD at 2650.00",
            Expected(Mt5EventKind.ORDER, "900030", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2650.00,
                orderOperation = Mt5OrderOperation.ADDED, orderType = Mt5OrderType.UNKNOWN)),
        fixture("modified operation", "operation-modified-priced",
            "modified order #900031 sell 0.10 XAUUSD at 2650.00",
            Expected(Mt5EventKind.ORDER, "900031", Mt5TradeSide.SELL, 0.10, "XAUUSD", 2650.00,
                orderOperation = Mt5OrderOperation.MODIFIED, orderType = Mt5OrderType.UNKNOWN)),
        fixture("canceled operation", "operation-canceled-priced",
            "canceled order #900032 buy 0.10 XAUUSD at 2650.00",
            Expected(Mt5EventKind.ORDER, "900032", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2650.00,
                orderOperation = Mt5OrderOperation.CANCELED, orderType = Mt5OrderType.UNKNOWN)),
        fixture("cancelled operation", "operation-cancelled-priced",
            "cancelled order #900033 buy 0.10 XAUUSD at 2650.00",
            Expected(Mt5EventKind.ORDER, "900033", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2650.00,
                orderOperation = Mt5OrderOperation.CANCELED, orderType = Mt5OrderType.UNKNOWN)),
        fixture("expired operation", "operation-expired-priced",
            "expired order #900034 sell 0.10 XAUUSD at 2650.00",
            Expected(Mt5EventKind.ORDER, "900034", Mt5TradeSide.SELL, 0.10, "XAUUSD", 2650.00,
                orderOperation = Mt5OrderOperation.EXPIRED, orderType = Mt5OrderType.UNKNOWN)),
        fixture("unknown operation", "operation-unknown",
            "replaced order #900035 buy 0.10 XAUUSD at 2650.00",
            Expected(Mt5EventKind.ORDER, "900035", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2650.00,
                orderOperation = Mt5OrderOperation.UNKNOWN, orderType = Mt5OrderType.UNKNOWN)),

        // Deal semantics: absent, positive, negative and explicit zero profit are distinct fixtures.
        fixture("deal entry without profit", "deal-entry-no-profit",
            "deal #910010 buy 0.10 XAUUSD at 2650.50 done, based on order #900010",
            Expected(Mt5EventKind.DEAL, "910010", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2650.50)),
        fixture("deal exit positive profit", "deal-exit-positive-profit",
            "deal #910011 sell 0.10 XAUUSD at 2660.50 done, profit: 10.00 USD, based on order #900010",
            Expected(Mt5EventKind.DEAL, "910011", Mt5TradeSide.SELL, 0.10, "XAUUSD", 2660.50,
                profit = 10.00, currency = "USD")),
        fixture("deal exit zero profit", "deal-exit-zero-profit",
            "deal #910012 sell 0.10 XAUUSD at 2650.50 done, profit: 0.00 USD, based on order #900010",
            Expected(Mt5EventKind.DEAL, "910012", Mt5TradeSide.SELL, 0.10, "XAUUSD", 2650.50,
                profit = 0.00, currency = "USD")),

        // Position modifications retain before/after values; explicit zero means Remove.
        fixture("position changes both limits", "position-modified-both",
            "position buy 0.10 XAUUSD modified: sl: 2640.00, tp: 2670.00 -> sl: 2645.00, tp: 2680.00",
            Expected(Mt5EventKind.POSITION_MODIFIED, "", Mt5TradeSide.BUY, 0.10, "XAUUSD", null,
                previousStopLoss = Mt5LevelChange.Set(2640.00),
                updatedStopLoss = Mt5LevelChange.Set(2645.00),
                previousTakeProfit = Mt5LevelChange.Set(2670.00),
                updatedTakeProfit = Mt5LevelChange.Set(2680.00))),
        fixture("position removes stop loss", "position-remove-sl-zero",
            "position buy 0.10 XAUUSD modified: sl: 2640.00, tp: 2670.00 -> sl: 0.00, tp: 2670.00",
            Expected(Mt5EventKind.POSITION_MODIFIED, "", Mt5TradeSide.BUY, 0.10, "XAUUSD", null,
                previousStopLoss = Mt5LevelChange.Set(2640.00),
                updatedStopLoss = Mt5LevelChange.Removed,
                previousTakeProfit = Mt5LevelChange.Set(2670.00),
                updatedTakeProfit = Mt5LevelChange.Set(2670.00))),
        fixture("position removes take profit", "position-remove-tp-zero",
            "position buy 0.10 XAUUSD modified: sl: 2640.00, tp: 2670.00 -> sl: 2640.00, tp: 0.00",
            Expected(Mt5EventKind.POSITION_MODIFIED, "", Mt5TradeSide.BUY, 0.10, "XAUUSD", null,
                previousStopLoss = Mt5LevelChange.Set(2640.00),
                updatedStopLoss = Mt5LevelChange.Set(2640.00),
                previousTakeProfit = Mt5LevelChange.Set(2670.00),
                updatedTakeProfit = Mt5LevelChange.Removed)),
        fixture("position preserves omitted stop loss", "position-omitted-sl",
            "position buy 0.10 XAUUSD modified: tp: 2670.00 -> tp: 2680.00",
            Expected(Mt5EventKind.POSITION_MODIFIED, "", Mt5TradeSide.BUY, 0.10, "XAUUSD", null,
                previousTakeProfit = Mt5LevelChange.Set(2670.00),
                updatedTakeProfit = Mt5LevelChange.Set(2680.00))),

        // Malformed, ambiguous or locale-specific messages must not be partially imported.
        Fixture("missing account header", "malformed-header",
            "deal #910020 buy 0.10 XAUUSD at 2650.50 done"),
        fixture("missing ticket", "malformed-missing-ticket",
            "deal # buy 0.10 XAUUSD at 2650.50 done"),
        fixture("zero volume", "malformed-zero-volume",
            "deal #910021 buy 0 XAUUSD at 2650.50 done"),
        fixture("zero execution price", "malformed-zero-price",
            "deal #910022 buy 0.10 XAUUSD at 0 done"),
        fixture("malformed profit", "malformed-profit",
            "deal #910023 buy 0.10 XAUUSD at 2650.50 done, profit: unknown USD"),
        fixture("duplicate profit field", "malformed-duplicate-profit",
            "deal #910024 buy 0.10 XAUUSD at 2650.50 done, profit: 1.00 USD profit: 2.00 USD"),
        fixture("zero stop loss is not a valid set value", "malformed-zero-sl",
            "order #900024 buy 0.10 XAUUSD at 2650.50 sl: 0.00"),
        fixture("order without stop loss", "optional-sl-absent",
            "order #900040 buy 0.10 XAUUSD at 2650.50 tp: 2670.00",
            Expected(Mt5EventKind.ORDER, "900040", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2650.50,
                takeProfit = 2670.00, orderOperation = Mt5OrderOperation.UNKNOWN,
                orderType = Mt5OrderType.UNKNOWN)),
        fixture("order without take profit", "optional-tp-absent",
            "order #900041 sell 0.10 XAUUSD at 2650.50 sl: 2670.00",
            Expected(Mt5EventKind.ORDER, "900041", Mt5TradeSide.SELL, 0.10, "XAUUSD", 2650.50,
                stopLoss = 2670.00, orderOperation = Mt5OrderOperation.UNKNOWN,
                orderType = Mt5OrderType.UNKNOWN)),
        fixture("order without either stop field", "optional-sl-tp-absent",
            "order #900042 buy 0.10 XAUUSD at 2650.50",
            Expected(Mt5EventKind.ORDER, "900042", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2650.50,
                orderOperation = Mt5OrderOperation.UNKNOWN, orderType = Mt5OrderType.UNKNOWN)),
        fixture("duplicate stop loss field", "malformed-duplicate-sl",
            "order #900043 buy 0.10 XAUUSD at 2650.50 sl: 2640.00 sl: 2635.00"),
        fixture("duplicate take profit field", "malformed-duplicate-tp",
            "order #900044 buy 0.10 XAUUSD at 2650.50 tp: 2670.00 tp: 2680.00"),
        fixture("zero take profit is not a valid set value", "malformed-zero-tp",
            "order #900045 buy 0.10 XAUUSD at 2650.50 tp: 0.00"),
        fixture("malformed stop loss value", "malformed-sl-value",
            "order #900046 buy 0.10 XAUUSD at 2650.50 sl: unknown"),
        fixture("malformed take profit value", "malformed-tp-value",
            "order #900047 buy 0.10 XAUUSD at 2650.50 tp: unknown"),
        fixture("missing volume", "malformed-missing-volume",
            "order #900048 buy XAUUSD at 2650.50"),
        fixture("missing symbol", "malformed-missing-symbol",
            "order #900049 buy 0.10 at 2650.50"),
        fixture("missing execution price", "malformed-missing-price",
            "order #900050 buy 0.10 XAUUSD"),
        fixture("unknown trade side", "malformed-unknown-side",
            "order #900051 hold 0.10 XAUUSD at 2650.50"),
        fixture("locale decimal separator", "malformed-locale-decimal",
            "deal #910025 buy 0,10 XAUUSD at 2650.50 done"),
        fixture("locale thousands separator", "malformed-thousands-separator",
            "deal #910026 buy 0.10 XAUUSD at 2,650.50 done"),
        fixture("grouped notifications", "malformed-grouped",
            "deal #910027 buy 0.10 XAUUSD at 2650.50 done\n'111111': deal #910028 sell 0.10 EURUSD at 1.07500 done"),
        fixture("multiline continuation deal", "deal-entry-multiline",
            "deal #910029 buy 0.10 XAUUSD at 2650.50\ndone",
            Expected(Mt5EventKind.DEAL, "910029", Mt5TradeSide.BUY, 0.10, "XAUUSD", 2650.50)),
        fixture("non-trading notification", "non-trading",
            "account balance updated"),
    )

    @Test
    fun screenshotExamplesMapToEightSyntheticFixtures() {
        assertEquals(
            (1..8).toSet(),
            fixtures.mapNotNull { it.screenshotExample }.toSet(),
        )
        assertEquals(8, fixtures.count { it.screenshotExample != null })
    }

    @Test
    fun screenshotFixtureSupportBoundaryIsExplicit() {
        val screenshotFixtures = fixtures.filter { it.screenshotExample != null }

        assertEquals(
            setOf(
                "added-market-buy",
                "added-market-sell",
                "deal-entry",
                "deal-exit-negative-profit",
                "position-modified-sl",
                "position-modified-tp",
                "added-sell-limit",
                "canceled-sell-limit",
            ),
            screenshotFixtures.filter { it.expected != null }.map { it.grammar }.toSet(),
        )
        assertEquals(0, screenshotFixtures.count { it.expected == null })
    }

    @Test
    fun legacyGrammarFixturesExposeCurrentNativeParserBoundary() {
        assertEquals(
            setOf(
                "added-market-buy", "added-market-sell", "deal-entry",
                "deal-exit-negative-profit", "position-modified-sl", "position-modified-tp",
                "added-sell-limit", "canceled-sell-limit",
            ),
            fixtures.mapNotNull { it.screenshotExample?.let { _ -> it.grammar } }.toSet(),
        )

        fixtures.forEach { fixture ->
            val parsed = Mt5NotificationParser.parse(fixture.notification, postedAt)
            if (fixture.expected == null) {
                assertNull("Unsupported or malformed fixture must remain pending: ${fixture.name}", parsed)
            } else {
                assertNotNull("Expected current Native parser support: ${fixture.name}", parsed)
                val expected = fixture.expected
                assertEquals(fixture.name, expected.kind, parsed!!.eventKind)
                assertEquals(fixture.name, expected.orderOperation, parsed.orderOperation)
                assertEquals(fixture.name, expected.orderType, parsed.orderType)
                assertEquals(fixture.name, expected.ticket, parsed.referenceTicket)
                assertEquals(fixture.name, expected.side, parsed.side)
                assertEquals(fixture.name, expected.volume, parsed.volume, 0.000001)
                assertEquals(fixture.name, expected.symbol, parsed.symbol)
                if (expected.price == null) assertNull(fixture.name, parsed.price)
                else assertEquals(fixture.name, expected.price, parsed.price!!, 0.000001)
                assertEquals(fixture.name, expected.stopLoss, parsed.stopLoss)
                assertEquals(fixture.name, expected.takeProfit, parsed.takeProfit)
                assertEquals(fixture.name, expected.profit, parsed.profit)
                assertEquals(fixture.name, expected.currency, parsed.profitCurrency)
                assertEquals(fixture.name, expected.previousStopLoss, parsed.previousStopLoss)
                assertEquals(fixture.name, expected.updatedStopLoss, parsed.updatedStopLoss)
                assertEquals(fixture.name, expected.previousTakeProfit, parsed.previousTakeProfit)
                assertEquals(fixture.name, expected.updatedTakeProfit, parsed.updatedTakeProfit)
                assertEquals(postedAt, parsed.postedAtEpochMillis)
            }
        }
    }

    @Test
    fun fixturesUseOnlySyntheticIdentityAndNeverCarryRawServerOrAccountData() {
        fixtures.forEach { fixture ->
            assertEquals(false, fixture.notification.contains("00000000"))
            assertEquals(false, fixture.notification.contains("123456"))
            assertEquals(false, fixture.notification.contains("LiteFinance"))
            assertEquals(false, fixture.notification.contains("LiteFinance-MT5-Demo"))
        }
        assertEquals("Synthetic-Demo-Server", serverTitle)
        assertEquals("111111", account)
        assertEquals(1_800_000_000_000L, postedAt)
    }
}
