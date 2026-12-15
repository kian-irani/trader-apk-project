package ir.trader.journal.ui.trading

import androidx.compose.ui.test.assertIsDisplayed
import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.onNodeWithText
import java.util.Locale
import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.onNodeWithText
import java.util.Locale
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.createComposeRule
import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradeEditorProfileSelectionTest {
    @get:Rule val compose = createComposeRule()

    private val account = TradingAccountProfile(
        id = "account-usd",
        name = "Demo USD",
        currencyCode = "USD",
        balance = 1_000.0,
        riskBasis = AccountRiskBasis.BALANCE,
        riskPercent = 1.0,
        confirmedAtEpochMillis = 1L,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L,
    )

    private val instrument = TradingInstrumentProfile(
        id = "instrument-xauusd",
        symbol = "XAUUSD",
        contractSize = 100.0,
        tickSize = 0.01,
        tickValuePerLot = 1.0,
        tickValueCurrencyCode = "USD",
        minimumVolume = 0.01,
        maximumVolume = 10.0,
        volumeStep = 0.01,
        confirmedAtEpochMillis = 1L,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L,
    )

    private fun render(
        initial: TradeRecord? = null,
        defaultSymbol: String = "XAUUSD",
        accounts: List<TradingAccountProfile> = listOf(account),
        instruments: List<TradingInstrumentProfile> = listOf(instrument),
        onSave: (TradeRecord) -> Unit = {},
    ) {
        compose.setContent {
            TraderJournalTheme {
                TradeEditorDialog(
                    initial = initial,
                    defaultSymbol = defaultSymbol,
                    setups = emptyList(),
                    accountProfiles = accounts,
                    instrumentProfiles = instruments,
                    onDismiss = {},
                    onSave = onSave,
                )
            }
        }
    }

    @Test
    fun matchingConfirmedProfilesShowAdvisoryPreviewWithoutFillingTradeVolume() {
        var saved: TradeRecord? = null
        render(onSave = { saved = it })

        compose.onNodeWithTag("trade_entry_price").performTextInput("100")
        compose.onNodeWithTag("trade_stop_loss").performTextInput("99")
        compose.onNodeWithTag("trade_profile_account_account-usd").performScrollTo().performClick()
        compose.onNodeWithTag("trade_profile_instrument_instrument-xauusd").performScrollTo().performClick()
        compose.onNodeWithTag("trade_sizing_preview_available").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_save").performClick()

        compose.runOnIdle {
            assertEquals("account-usd", saved?.accountProfileId)
            assertEquals("instrument-xauusd", saved?.instrumentProfileId)
            assertNull(saved?.volume)
        }
    }

    @Test
    fun symbolMismatchKeepsSizingUnavailable() {
        render(defaultSymbol = "EURUSD")

        compose.onNodeWithTag("trade_profile_account_account-usd").performScrollTo().performClick()
        compose.onNodeWithTag("trade_profile_instrument_instrument-xauusd").performScrollTo().performClick()
        compose.onNodeWithTag("trade_sizing_symbol_mismatch").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun currencyMismatchKeepsSizingUnavailable() {
        val euroInstrument = instrument.copy(tickValueCurrencyCode = "EUR")
        render(instruments = listOf(euroInstrument))

        compose.onNodeWithTag("trade_profile_account_account-usd").performScrollTo().performClick()
        compose.onNodeWithTag("trade_profile_instrument_instrument-xauusd").performScrollTo().performClick()
        compose.onNodeWithTag("trade_sizing_currency_mismatch").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun noProfilesMeansNoSizingPreview() {
        render(accounts = emptyList(), instruments = emptyList())

        compose.onNodeWithTag("trade_sizing_profiles_required").performScrollTo().assertIsDisplayed()
    }


    @Test
    fun tradeDeleteConfirmationUsesEnglishResources() {
        val trade = TradeRecord(
            id = "delete-trade",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 1L,
        )
        compose.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("en-US"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                TraderJournalTheme {
                    TradeManagementDialogHost(
                        editingNotification = null,
                        tradeEditorVisible = false,
                        editingTrade = null,
                        defaultSymbol = "XAUUSD",
                        setups = emptyList(),
                        setupEditorVisible = false,
                        editingSetup = null,
                        archiveSetupTarget = null,
                        deleteTarget = trade,
                        onDismissEditingNotification = {},
                        onSaveEditingNotification = { _, _ -> },
                        onDismissTradeEditor = {},
                        onSaveTrade = {},
                        onDismissSetupEditor = {},
                        onSaveSetup = { _ -> },
                        onDismissArchive = {},
                        onConfirmArchive = { _ -> },
                        onDismissDelete = {},
                        onConfirmDelete = {},
                    )
                }
            }
        }

        compose.onNodeWithText("Delete trade?").assertIsDisplayed()
        compose.onNodeWithText("This record will be removed from the local journal.").assertIsDisplayed()
        compose.onNodeWithText("Delete").assertIsDisplayed()
        compose.onNodeWithText("Cancel").assertIsDisplayed()
    }

    @Test
    fun archivedHistoricalLinksRemainAttachedWhenEditingExistingTrade() {
        val archivedAccount = account.copy(
            archivedAtEpochMillis = 2L,
            updatedAtEpochMillis = 2L,
        )
        val archivedInstrument = instrument.copy(
            archivedAtEpochMillis = 2L,
            updatedAtEpochMillis = 2L,
        )
        val existingTrade = TradeRecord(
            id = "historical-trade",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 100.0,
            openedAtEpochMillis = 1L,
            accountProfileId = archivedAccount.id,
            instrumentProfileId = archivedInstrument.id,
        )
        var saved: TradeRecord? = null
        render(
            initial = existingTrade,
            accounts = listOf(archivedAccount),
            instruments = listOf(archivedInstrument),
            onSave = { saved = it },
        )

        compose.onNodeWithTag("trade_profile_historical_account").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_profile_historical_instrument").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_sizing_preview_unavailable").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_save").performClick()

        compose.runOnIdle {
            assertEquals(archivedAccount.id, saved?.accountProfileId)
            assertEquals(archivedInstrument.id, saved?.instrumentProfileId)
        }
    }

    @Test
    fun tradeEditorUsesEnglishResourcesForFieldsChecklistAndValidation() {
        compose.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("en-US"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                TraderJournalTheme {
                    TradeEditorDialog(
                        initial = null,
                        defaultSymbol = "XAUUSD",
                        setups = emptyList(),
                        onDismiss = {},
                        onSave = {},
                    )
                }
            }
        }

        compose.onNodeWithText("New trade").assertIsDisplayed()
        compose.onNodeWithText("Symbol").assertIsDisplayed()
        compose.onNodeWithText("Buy").assertIsDisplayed()
        compose.onNodeWithText("Sell").assertIsDisplayed()
        compose.onNodeWithText("Entry price").assertIsDisplayed()
        compose.onNodeWithText("Stop loss (optional)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Take profit (optional)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Exit price; leave blank for an open trade").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Volume (optional)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Profit/loss currency (ISO 4217 code)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Pre-entry checklist").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Trade notes and rationale").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_save").performScrollTo().performClick()
        compose.onNodeWithText("The entry price is not valid.").performScrollTo().assertIsDisplayed()
    }

}
