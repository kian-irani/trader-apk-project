package ir.trader.journal.domain.trading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Mt5NotificationParserTest {
    @Test fun parsesOrderWithOptionalStopAndTarget() {
        val event = Mt5NotificationParser.parse(
            "'123456': order #987 buy 0.10 XAUUSD at 2650.50 sl: 2640.00 tp: 2670.00",
            1_800_000_000_000L,
        )!!

        assertEquals("123456", event.accountTicket)
        assertEquals(Mt5EventKind.ORDER, event.eventKind)
        assertEquals(Mt5OrderOperation.UNKNOWN, event.orderOperation)
        assertEquals(Mt5OrderType.UNKNOWN, event.orderType)
        assertEquals("987", event.referenceTicket)
        assertEquals(Mt5TradeSide.BUY, event.side)
        assertEquals(0.10, event.volume, 0.000001)
        assertEquals("XAUUSD", event.symbol)
        assertEquals(2650.50, event.price!!, 0.000001)
        assertEquals(2640.00, event.stopLoss!!, 0.000001)
        assertEquals(2670.00, event.takeProfit!!, 0.000001)
        assertNull(event.entryPrice)
        assertNull(event.triggerPrice)
        assertNull(event.executionPrice)
        assertNull(event.dealPrice)
        assertNull(event.profit)
    }

    @Test fun parsesClosedDealProfitWithoutInventingMissingRiskFields() {
        val event = Mt5NotificationParser.parse(
            "'123456': deal #987 sell 0.20 EURUSD at 1.07500 done profit: -12.34 USD",
            1_800_000_000_001L,
        )!!

        assertEquals(Mt5EventKind.DEAL, event.eventKind)
        assertNull(event.orderOperation)
        assertNull(event.orderType)
        assertEquals(Mt5TradeSide.SELL, event.side)
        assertEquals("EURUSD", event.symbol)
        assertEquals(1.07500, event.dealPrice!!, 0.000001)
        assertNull(event.entryPrice)
        assertNull(event.triggerPrice)
        assertNull(event.executionPrice)
        assertEquals(-12.34, event.profit!!, 0.000001)
        assertEquals("USD", event.profitCurrency)
        assertNull(event.stopLoss)
        assertNull(event.takeProfit)
    }

    @Test fun keepsNonIsoProfitCodesUnknownInsteadOfPersistingThem() {
        val event = Mt5NotificationParser.parse(
            "'123456': deal #987 buy 0.10 XAUUSD at 2650.50 profit: 3.00 ZZZ done",
            1_800_000_000_000L,
        )!!
        assertEquals(3.0, event.profit!!, 0.000001)
        assertNull(event.profitCurrency)
    }

    @Test
    fun parsesKnownOrderOperationsAndNormalizesBothCanceledSpellings() {
        val cases = listOf(
            "added" to Mt5OrderOperation.ADDED,
            "modified" to Mt5OrderOperation.MODIFIED,
            "canceled" to Mt5OrderOperation.CANCELED,
            "cancelled" to Mt5OrderOperation.CANCELED,
            "expired" to Mt5OrderOperation.EXPIRED,
        )

        cases.forEachIndexed { index, (operation, expected) ->
            val event = Mt5NotificationParser.parse(
                "'123456': " + operation + " order #" + (900100 + index) +
                    " buy 0.10 XAUUSD at 2650.50",
                1_800_000_000_000L,
            )!!

            assertEquals(operation, Mt5EventKind.ORDER, event.eventKind)
            assertEquals(operation, expected, event.orderOperation)
        }
    }

    @Test
    fun mapsMissingOrUnknownOrderOperationToUnknownAndNeverToDeal() {
        val missing = Mt5NotificationParser.parse(
            "'123456': order #900200 buy 0.10 XAUUSD at 2650.50",
            1_800_000_000_000L,
        )!!
        val unknown = Mt5NotificationParser.parse(
            "'123456': replaced order #900201 buy 0.10 XAUUSD at 2650.50",
            1_800_000_000_000L,
        )!!

        assertEquals(Mt5OrderOperation.UNKNOWN, missing.orderOperation)
        assertEquals(Mt5OrderOperation.UNKNOWN, unknown.orderOperation)
        assertEquals(Mt5EventKind.ORDER, unknown.eventKind)
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': added deal #900202 buy 0.10 XAUUSD at 2650.50",
                1_800_000_000_000L,
            ),
        )
    }

    @Test
    fun parsesPendingOrderTypesIndependentlyFromBuyAndSellSide() {
        val cases = listOf(
            Triple("buy", "limit", Mt5OrderType.LIMIT),
            Triple("sell", "limit", Mt5OrderType.LIMIT),
            Triple("buy", "stop", Mt5OrderType.STOP),
            Triple("sell", "stop", Mt5OrderType.STOP),
            Triple("buy", "stop limit", Mt5OrderType.STOP_LIMIT),
            Triple("sell", "stop limit", Mt5OrderType.STOP_LIMIT),
        )

        cases.forEachIndexed { index, (side, type, expectedType) ->
            val event = Mt5NotificationParser.parse(
                "'123456': added order #" + (900300 + index) + " " + side + " " + type +
                    " 0.10 XAUUSD at 2650.50",
                1_800_000_000_000L,
            )!!

            assertEquals(Mt5EventKind.ORDER, event.eventKind)
            assertEquals(expectedType, event.orderType)
            assertEquals(
                if (side == "buy") Mt5TradeSide.BUY else Mt5TradeSide.SELL,
                event.side,
            )
            assertEquals(Mt5OrderOperation.ADDED, event.orderOperation)
            when (expectedType) {
                Mt5OrderType.LIMIT -> {
                    assertEquals(2650.50, event.entryPrice!!, 0.000001)
                    assertNull(event.triggerPrice)
                }
                Mt5OrderType.STOP -> {
                    assertNull(event.entryPrice)
                    assertEquals(2650.50, event.triggerPrice!!, 0.000001)
                }
                Mt5OrderType.STOP_LIMIT -> {
                    assertNull(event.entryPrice)
                    assertNull(event.triggerPrice)
                }
                else -> error("Unexpected fixture type")
            }
            assertNull(event.executionPrice)
            assertNull(event.dealPrice)
        }
    }

    @Test
    fun parsesMarketOrderWithoutInventingAnExecutionPrice() {
        val market = Mt5NotificationParser.parse(
            "'123456': added order #900310 buy 0.10 XAUUSD at market sl: 2640.00 tp: 2670.00",
            1_800_000_000_000L,
        )!!

        assertEquals(Mt5EventKind.ORDER, market.eventKind)
        assertEquals(Mt5OrderType.MARKET, market.orderType)
        assertEquals(Mt5OrderOperation.ADDED, market.orderOperation)
        assertNull(market.price)
        assertNull(market.entryPrice)
        assertNull(market.triggerPrice)
        assertNull(market.executionPrice)
        assertNull(market.dealPrice)
        assertEquals(2640.00, market.stopLoss!!, 0.000001)
        assertEquals(2670.00, market.takeProfit!!, 0.000001)

        val untyped = Mt5NotificationParser.parse(
            "'123456': added order #900311 buy 0.10 XAUUSD at 2650.50",
            1_800_000_000_000L,
        )!!
        assertEquals(Mt5OrderType.UNKNOWN, untyped.orderType)
        assertEquals(2650.50, untyped.price!!, 0.000001)
        assertNull(untyped.entryPrice)
        assertNull(untyped.triggerPrice)
        assertNull(untyped.executionPrice)
        assertNull(untyped.dealPrice)
    }

    @Test fun rejectsNonTradeAndUnrecognizedNotificationShapes() {
        assertNull(Mt5NotificationParser.parse("Balance: 1000 USD", 1_800_000_000_000L))
        assertNull(Mt5NotificationParser.parse("'123456': connected", 1_800_000_000_000L))
        assertNull(Mt5NotificationParser.parse("order #987 buy 0.1 XAUUSD at 2650", 1_800_000_000_000L))
    }

    @Test fun rejectsInvalidNumericValuesAndTimestamps() {
        assertNull(Mt5NotificationParser.parse("'123456': order #987 buy 0 XAUUSD at 2650", 1_800_000_000_000L))
        assertNull(Mt5NotificationParser.parse("'123456': order #987 buy 0.1 XAUUSD at 0", 1_800_000_000_000L))
        assertNull(Mt5NotificationParser.parse("'123456': order #987 buy 0.1 XAUUSD at 2650", 0))
    }

    @Test fun rejectsDirectionallyInvalidOrMalformedOptionalRiskFields() {
        assertNull(Mt5NotificationParser.parse(
            "'123456': order #987 buy 0.10 XAUUSD at 2650.50 sl: 2660.00",
            1_800_000_000_000L,
        ))
        assertNull(Mt5NotificationParser.parse(
            "'123456': order #987 sell 0.10 XAUUSD at 2650.50 tp: 2660.00",
            1_800_000_000_000L,
        ))
        assertNull(Mt5NotificationParser.parse(
            "'123456': order #987 buy 0.10 XAUUSD at 2650.50 sl: unknown",
            1_800_000_000_000L,
        ))
        assertNull(Mt5NotificationParser.parse(
            "'123456': order #987 buy 0.10 XAUUSD at 2650.50 sl: 2640.00 sl: 2630.00",
            1_800_000_000_000L,
        ))
    }

    @Test
    fun rejectsUnknownTrailingTextAndDuplicateCompletionMarkers() {
        val base = "'123456': added order #900410 buy 0.10 XAUUSD at 2650.50"
        assertNull(Mt5NotificationParser.parse("$base unexpected", 1_800_000_000_000L))
        assertNull(Mt5NotificationParser.parse("$base sl: 2640.00 trailing", 1_800_000_000_000L))
        assertNull(Mt5NotificationParser.parse("$base done done", 1_800_000_000_000L))
        assertNull(Mt5NotificationParser.parse("$base tp: unknown", 1_800_000_000_000L))
    }


    @Test
    fun acceptsKnownOrderReferenceMetadataButRejectsUnknownTrailingMetadata() {
        val entry = Mt5NotificationParser.parse(
            "'123456': deal #900413 buy 0.10 XAUUSD at 2650.50 done, based on order #900410",
            1_800_000_000_000L,
        )!!
        val exit = Mt5NotificationParser.parse(
            "'123456': deal #900414 sell 0.10 XAUUSD at 2660.50 done, profit: 10.00 USD, based on order #900410",
            1_800_000_000_000L,
        )!!
        assertEquals(Mt5EventKind.DEAL, entry.eventKind)
        assertEquals(2650.50, entry.dealPrice!!, 0.000001)
        assertEquals(2660.50, exit.dealPrice!!, 0.000001)
        assertEquals(10.00, exit.profit!!, 0.000001)
        assertEquals("USD", exit.profitCurrency)
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': deal #900415 sell 0.10 XAUUSD at 2660.50 done, from terminal #900410",
                1_800_000_000_000L,
            ),
        )
    }

    @Test
    fun acceptsOnlyRecognizedOptionalTailFieldsInDifferentOrders() {
        val first = Mt5NotificationParser.parse(
            "'123456': deal #900411 buy 0.10 XAUUSD at 2650.50 done sl: 2640.00 tp: 2670.00 profit: 3.00 USD",
            1_800_000_000_000L,
        )!!
        val second = Mt5NotificationParser.parse(
            "'123456': deal #900412 buy 0.10 XAUUSD at 2650.50 profit: 3.00 USD tp: 2670.00 sl: 2640.00",
            1_800_000_000_000L,
        )!!
        assertEquals(2640.00, first.stopLoss!!, 0.000001)
        assertEquals(2670.00, first.takeProfit!!, 0.000001)
        assertEquals(3.00, first.profit!!, 0.000001)
        assertEquals(2640.00, second.stopLoss!!, 0.000001)
        assertEquals(2670.00, second.takeProfit!!, 0.000001)
        assertEquals(3.00, second.profit!!, 0.000001)
    }

    
    @Test
    fun parsesLegacyProfitGroupingZeroAndFourLetterCurrencySafely() {
        val spaced = Mt5NotificationParser.parse(
            "'123456': deal #900420 sell 0.10 US30 at 40000.00 done, profit: 1 234.50 USD",
            1_800_000_000_000L,
        )!!
        val comma = Mt5NotificationParser.parse(
            "'123456': deal #900421 sell 0.10 US30 at 40000.00 done, profit: -1,234.50 USD",
            1_800_000_000_000L,
        )!!
        val zero = Mt5NotificationParser.parse(
            "'123456': deal #900422 sell 0.10 US30 at 40000.00 done, profit: 0.00 USD",
            1_800_000_000_000L,
        )!!
        val fourLetter = Mt5NotificationParser.parse(
            "'123456': deal #900423 sell 0.10 US30 at 40000.00 done, profit: 3.00 USDT",
            1_800_000_000_000L,
        )!!

        assertEquals(1234.50, spaced.profit!!, 0.000001)
        assertEquals("USD", spaced.profitCurrency)
        assertEquals(-1234.50, comma.profit!!, 0.000001)
        assertEquals("USD", comma.profitCurrency)
        assertEquals(0.0, zero.profit!!, 0.000001)
        assertEquals("USD", zero.profitCurrency)
        assertEquals(3.0, fourLetter.profit!!, 0.000001)
        assertNull(fourLetter.profitCurrency)
    }

    @Test
    fun rejectsMalformedProfitGroupingInsteadOfGuessingTheAmount() {
        listOf("12 34.50", "1,23.45", "1234 567.89").forEachIndexed { index, amount ->
            assertNull(
                Mt5NotificationParser.parse(
                    "'123456': deal #900430 sell 0.10 US30 at 40000.00 done, profit: $amount USD",
                    1_800_000_000_000L + index,
                ),
            )
        }
    }

    @Test fun rejectsSymbolsOutsideNativeTradeModelAndDoesNotGuessProfitCurrency() {
        assertNull(Mt5NotificationParser.parse(
            "'123456': deal #987 buy 0.10 THIS_SYMBOL_IS_TOO_LONG at 2650.50",
            1_800_000_000_000L,
        ))
        val event = Mt5NotificationParser.parse(
            "'123456': deal #987 buy 0.10 XAUUSD at 2650.50 profit: 3.00 done",
            1_800_000_000_000L,
        )!!
        assertEquals(3.0, event.profit!!, 0.000001)
        assertNull(event.profitCurrency)
    }

    @Test
    fun rejectsGroupedNotificationsInsteadOfParsingOnlyTheFirstTrade() {
        val grouped = listOf(
            "'123456': deal #987 buy 0.10 XAUUSD at 2650.50",
            "'123456': deal #988 sell 0.10 EURUSD at 1.07500",
        ).joinToString(separator = "\n")

        assertNull(Mt5NotificationParser.parse(grouped, 1_800_000_000_000L))
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': deal #987 buy 0.10 XAUUSD at 2650.50\ndeal #988 sell 0.10 EURUSD at 1.07500",
                1_800_000_000_000L,
            ),
        )
    }

    @Test
    fun normalizesPersianArabicDigitsDecimalMarkCaseAndWhitespace() {
        val event = Mt5NotificationParser.parse(
            "  '۱۲۳۴۵۶' :   DeAl  # ۹۸۷  BuY  ٠٫١٠  xauusd.a  at  ٢٦٥٠٫٥٠  done\r\n  profit:  ۳٫۲۵  usd  ",
            1_800_000_000_000L,
        )!!

        assertEquals("123456", event.accountTicket)
        assertEquals("987", event.referenceTicket)
        assertEquals(Mt5EventKind.DEAL, event.eventKind)
        assertEquals(Mt5TradeSide.BUY, event.side)
        assertEquals(0.10, event.volume, 0.000001)
        assertEquals("XAUUSD.A", event.symbol)
        assertEquals(2650.50, event.price!!, 0.000001)
        assertEquals(3.25, event.profit!!, 0.000001)
        assertEquals("USD", event.profitCurrency)
    }

    @Test
    fun preservesBrokerSymbolPrefixAndSuffixInsteadOfGuessingBaseSymbol() {
        val event = Mt5NotificationParser.parse(
            "'123456': order #987 sell 0.10 mXAUUSD.a at 2650.50",
            1_800_000_000_000L,
        )!!

        assertEquals("MXAUUSD.A", event.symbol)
    }

    @Test
    fun normalizesContinuationLinesButRejectsGroupedEvents() {
        val event = Mt5NotificationParser.parse(
            "'123456': deal #987 sell 0.10 EURUSD at 1.07500\r\n done\r\n profit: -12.34 USD",
            1_800_000_000_000L,
        )!!

        assertEquals(-12.34, event.profit!!, 0.000001)
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': deal #987 sell 0.10 EURUSD at 1.07500\n'done'\n'123456': deal #988 buy 0.10 XAUUSD at 2650.50",
                1_800_000_000_000L,
            ),
        )
    }

    @Test
    fun rejectsAmbiguousCommaAndThousandsSeparatorsWithoutGuessing() {
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': deal #987 buy 0,10 XAUUSD at 2650.50",
                1_800_000_000_000L,
            ),
        )
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': deal #987 buy 0.10 XAUUSD at 2,650.50",
                1_800_000_000_000L,
            ),
        )
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': deal #987 buy 0.10 XAUUSD at 2٬650.50",
                1_800_000_000_000L,
            ),
        )
    }

    @Test fun rejectsWhitespaceThousandsSeparatorWithoutGuessing() {
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': deal #987 buy 0.10 XAUUSD at 2 650.50",
                1_800_000_000_000L,
            ),
        )
    }

    @Test fun rejectsPricePrefixesFollowedByUnexpectedLetters() {
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': deal #987 buy 0.10 XAUUSD at 2650.50USD",
                1_800_000_000_000L,
            ),
        )
    }

    @Test
    fun preservesOrderAndDealTicketsAsStringsAndExtractsExplicitRelatedOrderTicket() {
        val orderTicket = "00000000000000000098765432101234567890"
        val relatedOrderTicket = "00000000000000000012345678901234567890"
        val order = Mt5NotificationParser.parse(
            "'123456': added order #$orderTicket buy limit 0.10 XAUUSD at 2650.50",
            1_800_000_000_000L,
        )!!
        val deal = Mt5NotificationParser.parse(
            "'123456': deal #00000000000000000098765432101234567891 buy 0.10 XAUUSD at 2650.50 done, based on order #$relatedOrderTicket",
            1_800_000_000_001L,
        )!!

        assertEquals(orderTicket, order.referenceTicket)
        assertEquals(orderTicket, order.orderTicket)
        assertNull(order.dealTicket)
        assertNull(order.relatedOrderTicket)

        assertEquals("00000000000000000098765432101234567891", deal.referenceTicket)
        assertEquals("00000000000000000098765432101234567891", deal.dealTicket)
        assertNull(deal.orderTicket)
        assertEquals(relatedOrderTicket, deal.relatedOrderTicket)
    }

    @Test
    fun rejectsDuplicateRelatedOrderTicketInsteadOfChoosingOne() {
        assertNull(
            Mt5NotificationParser.parse(
                "'123456': deal #987 buy 0.10 XAUUSD at 2650.50 done, based on order #111, based on order #222",
                1_800_000_000_000L,
            ),
        )
    }

    @Test
    fun parsesPositionModifiedWithSeparateBeforeAndAfterStopAndTargetValues() {
        val event = Mt5NotificationParser.parse(
            "'91616169': position sell 0.02 BTCUSD modified: sl: 43877.70, tp: 40822.16 -> sl: 43560.57, tp: 42673.48",
            1_800_000_000_000L,
        )!!

        assertEquals(Mt5EventKind.POSITION_MODIFIED, event.eventKind)
        assertEquals("91616169", event.accountTicket)
        assertEquals(Mt5TradeSide.SELL, event.side)
        assertEquals(0.02, event.volume, 0.000001)
        assertEquals("BTCUSD", event.symbol)
        assertEquals("", event.referenceTicket)
        assertNull(event.positionTicket)
        assertNull(event.price)
        assertEquals(Mt5LevelChange.Set(43877.70), event.previousStopLoss)
        assertEquals(Mt5LevelChange.Set(43560.57), event.updatedStopLoss)
        assertEquals(Mt5LevelChange.Set(40822.16), event.previousTakeProfit)
        assertEquals(Mt5LevelChange.Set(42673.48), event.updatedTakeProfit)
    }

    @Test
    fun parsesSingleLevelChangesAndLeavesOmittedLevelsUnspecified() {
        val event = Mt5NotificationParser.parse(
            "'91616169': position sell 0.02 BTCUSD modified: sl: 43877.70 -> sl: 43560.57",
            1_800_000_000_000L,
        )!!

        assertEquals(Mt5LevelChange.Set(43877.70), event.previousStopLoss)
        assertEquals(Mt5LevelChange.Set(43560.57), event.updatedStopLoss)
        assertEquals(Mt5LevelChange.Unspecified, event.previousTakeProfit)
        assertEquals(Mt5LevelChange.Unspecified, event.updatedTakeProfit)
    }

    @Test
    fun treatsExplicitZeroAsRemovalWithoutConfusingMissingFieldsWithRemoval() {
        val event = Mt5NotificationParser.parse(
            "'91616169': position buy 0.02 BTCUSD modified: sl: 43560.57, tp: 42673.48 -> sl: 0, tp: 42673.48",
            1_800_000_000_000L,
        )!!

        assertEquals(Mt5LevelChange.Set(43560.57), event.previousStopLoss)
        assertEquals(Mt5LevelChange.Removed, event.updatedStopLoss)
        assertEquals(Mt5LevelChange.Set(42673.48), event.previousTakeProfit)
        assertEquals(Mt5LevelChange.Set(42673.48), event.updatedTakeProfit)
    }

    @Test
    fun acceptsExplicitPositionTicketOnlyWhenPresentInTheNotification() {
        val event = Mt5NotificationParser.parse(
            "'91616169': position #000000000000000000123 buy 0.02 BTCUSD modified: sl: 0 -> tp: 42673.48",
            1_800_000_000_000L,
        )!!

        assertEquals("000000000000000000123", event.positionTicket)
        assertEquals(event.positionTicket, event.referenceTicket)
    }

    @Test
    fun rejectsMalformedAmbiguousOrTicketlessPositionUpdatesWithoutLevelChanges() {
        val base = "'91616169': position sell 0.02 BTCUSD modified:"
        listOf(
            "$base sl: 1 -> sl: 2 -> tp: 3",
            "$base sl: unknown -> sl: 2",
            "$base sl: -1 -> sl: 2",
            "$base sl: 1, sl: 2 -> sl: 3",
            "$base sl: 1, trailing -> sl: 2",
            "$base ->",
        ).forEachIndexed { index, message ->
            assertNull(Mt5NotificationParser.parse(message, 1_800_000_000_000L + index))
        }
    }

    @Test
    fun rejectsGroupedPositionNotificationsInsteadOfParsingOnlyTheFirst() {
        val grouped = listOf(
            "'91616169': position sell 0.02 BTCUSD modified: sl: 1, tp: 2 -> sl: 3, tp: 2",
            "'91616169': position sell 0.02 BTCUSD modified: sl: 3, tp: 2 -> sl: 4, tp: 2",
        ).joinToString("\n")

        assertNull(Mt5NotificationParser.parse(grouped, 1_800_000_000_000L))
    }


    @Test
    fun parsesPositionModifiedBeforeAndAfterStopLossAndTakeProfit() {
        val event = Mt5NotificationParser.parse(
            "'91616169': position sell 0.02 BTCUSD modified: sl: 43877.70, tp: 40822.16 -> sl: 43560.57, tp: 42673.48",
            1_800_000_000_000L,
        )!!

        assertEquals(Mt5EventKind.POSITION_MODIFIED, event.eventKind)
        assertEquals(Mt5TradeSide.SELL, event.side)
        assertEquals(0.02, event.volume, 0.000001)
        assertEquals("BTCUSD", event.symbol)
        assertNull(event.positionTicket)
        assertEquals(Mt5LevelChange.Set(43877.70), event.previousStopLoss)
        assertEquals(Mt5LevelChange.Set(43560.57), event.updatedStopLoss)
        assertEquals(Mt5LevelChange.Set(40822.16), event.previousTakeProfit)
        assertEquals(Mt5LevelChange.Set(42673.48), event.updatedTakeProfit)
    }

    @Test
    fun parsesExplicitPositionTicketAndZeroRemovalButKeepsMissingFieldsUnspecified() {
        val event = Mt5NotificationParser.parse(
            "'91616169': position #000000000000000000123 buy 0.02 BTCUSD modified: sl: 43560.57, tp: 42673.48 -> sl: 0",
            1_800_000_000_000L,
        )!!

        assertEquals("000000000000000000123", event.positionTicket)
        assertEquals(Mt5LevelChange.Set(43560.57), event.previousStopLoss)
        assertEquals(Mt5LevelChange.Removed, event.updatedStopLoss)
        assertEquals(Mt5LevelChange.Set(42673.48), event.previousTakeProfit)
        assertEquals(Mt5LevelChange.Unspecified, event.updatedTakeProfit)
    }

    @Test
    fun rejectsMalformedOrAmbiguousPositionModifiedLevels() {
        val base = "'91616169': position sell 0.02 BTCUSD modified:"
        listOf(
            "$base sl: 1 -> sl: 2 -> tp: 3",
            "$base sl: unknown -> sl: 2",
            "$base sl: -1 -> sl: 2",
            "$base sl: 1, sl: 2 -> sl: 3",
            "$base sl: 1, trailing -> sl: 2",
            "$base ->",
        ).forEachIndexed { index, message ->
            assertNull(Mt5NotificationParser.parse(message, 1_800_000_000_000L + index))
        }
    }

}
