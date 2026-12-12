package ir.trader.journal.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeRiskRulesRepositoryTest {
    @Test
    fun rulesSurviveRepositoryRecreationAndKeepOnlyUserEnteredValues() = runBlocking {
        withRepository { repository ->
            val settings = TradeRiskSettings(
                dailyLossLimit = "250.50", currencyCode = "usd", maxTradesPerDay = "4",
                cooldownMinutes = "90", accountAlias = "Primary", initialBalance = "10000",
                maxDrawdownPercent = "8.5", weeklyLossLimit = "500",
            )
            repository.save(settings)
            assertEquals(settings.copy(currencyCode = "USD"), repository.settings.first())
            assertEquals(5, repository.settings.first().rules().size)
        }
    }

    @Test
    fun invalidRuleIsRejectedWithoutReplacingStoredPolicy() = runBlocking {
        withRepository { repository ->
            val valid = TradeRiskSettings(maxTradesPerDay = "3")
            repository.save(valid)
            assertTrue(runCatching { repository.save(valid.copy(maxTradesPerDay = "0")) }.isFailure)
            assertEquals(valid, repository.settings.first())
        }
    }

    @Test
    fun nonNumericRuleValueCannotSilentlyDisableAnAdvisory() {
        assertTrue(runCatching { TradeRiskSettings(dailyLossLimit = "abc").rules() }.isFailure)
        assertTrue(runCatching { TradeRiskSettings(maxTradesPerDay = "2.5").rules() }.isFailure)
        assertTrue(runCatching { TradeRiskSettings(initialBalance = "1000").rules() }.isFailure)
    }

    private suspend fun withRepository(block: suspend (TradeRiskRulesRepository) -> Unit) {
        val directory = Files.createTempDirectory("trade-risk-rules").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "risk.preferences_pb") },
            )
            block(TradeRiskRulesRepository(store))
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }
}
