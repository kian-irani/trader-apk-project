package ir.trader.journal.domain.trading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Synthetic, identity-free fixtures derived from the legacy parser grammar and the
 * owner-supplied notification examples. Account/ticket values and prices are fabricated.
 *
 * These fixtures intentionally record the current Native parser boundary. When MT5-01/02
 * adds support for a legacy grammar, update only that fixture's expected support and add
 * assertions for the newly structured fields in the focused parser test.
 */
class LegacyMt5NotificationFixtureTest {
    private data class Fixture(
        val name: String,
        val grammar: String,
        val notification: String,
        val supportedByCurrentNativeParser: Boolean,
    )

    private val fixtures = listOf(
        Fixture(
            "added market order",
            "added-order-market",
            "'111111': added order #900001 buy 0.02 BTCUSD at market sl: 43877.70 tp: 41452.12",
            false,
        ),
        Fixture(
            "deal linked to originating order",
            "deal-based-on-order",
            "'111111': deal #910001 sell 0.02 BTCUSD at 42808.53 done, based on order #900001 sell 0.02 BTCUSD at market",
            true,
        ),
        Fixture(
            "position stop modification",
            "position-modified",
            "'111111': position sell 0.02 BTCUSD modified: sl: 43877.70, tp: 40822.16 -> sl: 43560.57, tp: 40822.16",
            false,
        ),
        Fixture(
            "position target modification",
            "position-modified",
            "'111111': position sell 0.02 BTCUSD modified: sl: 43560.57, tp: 40822.16 -> sl: 43560.57, tp: 42673.48",
            false,
        ),
        Fixture(
            "deal linked to buy order",
            "deal-based-on-order",
            "'111111': deal #910002 buy 0.02 BTCUSD at 42869.29 done, profit: -1.22 USD, based on order #900002 buy 0.02 BTCUSD at market",
            true,
        ),
        Fixture(
            "added pending limit order",
            "added-order-limit",
            "'111111': added order #900003 sell limit 0.02 BTCUSD at 43042.03 sl: 43984.83 tp: 41477.83",
            false,
        ),
        Fixture(
            "canceled pending limit order",
            "cancelled-order-limit",
            "'111111': canceled order #900003 sell limit 0.02 BTCUSD at 43042.03 sl: 43984.83 tp: 42120.65",
            false,
        ),
        Fixture(
            "modified pending order",
            "modified-order",
            "'111111': modified order #900004 buy stop 0.01 EURUSD at 1.09000 sl: 1.08000 tp: 1.11000",
            false,
        ),
        Fixture(
            "expired pending order",
            "expired-order",
            "'111111': expired order #900005 sell stop limit 0.01 EURUSD at 1.07000",
            false,
        ),
    )

    @Test
    fun legacyGrammarFixturesExposeCurrentNativeParserCoverage() {
        assertEquals(
            setOf(
                "added-order-market",
                "deal-based-on-order",
                "position-modified",
                "added-order-limit",
                "cancelled-order-limit",
                "modified-order",
                "expired-order",
            ),
            fixtures.map { it.grammar }.toSet(),
        )

        fixtures.forEach { fixture ->
            val parsed = Mt5NotificationParser.parse(
                fixture.notification,
                1_800_000_000_000L,
            )
            assertEquals(
                "Unexpected Native parser coverage for ${fixture.name}",
                fixture.supportedByCurrentNativeParser,
                parsed != null,
            )
            if (!fixture.supportedByCurrentNativeParser) {
                assertNull("Unsupported legacy event must not be partially imported: ${fixture.name}", parsed)
            }
        }
    }

    @Test
    fun fixturesContainOnlySyntheticAccountAndTicketIdentifiers() {
        fixtures.forEach { fixture ->
            assertEquals(false, fixture.notification.contains("00000000"))
            assertEquals(false, fixture.notification.contains("123456"))
            assertEquals(false, fixture.notification.contains("LiteFinance"))
        }
    }
}
