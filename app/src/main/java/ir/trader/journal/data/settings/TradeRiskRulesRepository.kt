package ir.trader.journal.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.trading.TradeRiskRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Currency
import java.util.Locale

private val Context.tradeRiskDataStore by preferencesDataStore(name = "trade_risk_rules")

data class TradeRiskSettings(
    val dailyLossLimit: String = "",
    val currencyCode: String = "USD",
    val maxTradesPerDay: String = "",
    val cooldownMinutes: String = "",
    val accountAlias: String = "",
    val initialBalance: String = "",
    val maxDrawdownPercent: String = "",
    val weeklyLossLimit: String = "",
) {
    fun rules(): List<TradeRiskRule> {
        val alias = accountAlias.trim().takeIf(String::isNotEmpty)
        val currency = currencyCode.trim().uppercase(Locale.ROOT)
        require(runCatching { Currency.getInstance(currency) }.isSuccess) { "Invalid currency" }
        fun decimal(value: String): Double? = value.trim().takeIf(String::isNotEmpty)?.toDoubleOrNull()
            .also { parsed -> require(value.isBlank() || parsed != null) { "Invalid amount" } }
        fun integer(value: String): Int? = value.trim().takeIf(String::isNotEmpty)?.toIntOrNull()
            .also { parsed -> require(value.isBlank() || parsed != null) { "Invalid whole number" } }
        val daily = decimal(dailyLossLimit)
        val weekly = decimal(weeklyLossLimit)
        val tradeLimit = integer(maxTradesPerDay)
        val cooldown = integer(cooldownMinutes)
        val rules = buildList {
            daily?.let { add(TradeRiskRule.DailyLossLimit(it, currency, alias)) }
            weekly?.let { add(TradeRiskRule.WeeklyLossLimit(it, currency, alias)) }
            tradeLimit?.let { add(TradeRiskRule.MaxTradesPerDay(it, alias)) }
            cooldown?.let { add(TradeRiskRule.CooldownAfterLoss(it, alias)) }
            if (initialBalance.isNotBlank() || maxDrawdownPercent.isNotBlank()) {
                val balance = initialBalance.toDoubleOrNull()
                    ?: throw IllegalArgumentException("Starting balance must be a positive number")
                val percent = maxDrawdownPercent.toDoubleOrNull()
                    ?: throw IllegalArgumentException("Maximum drawdown must be a percentage")
                add(TradeRiskRule.InitialBalanceDrawdownLimit(balance, percent, currency, alias))
            }
        }
        rules.forEach { rule ->
            when (rule) {
                is TradeRiskRule.DailyLossLimit -> require(rule.limit.isFinite() && rule.limit > 0)
                is TradeRiskRule.WeeklyLossLimit -> require(rule.limit.isFinite() && rule.limit > 0)
                is TradeRiskRule.MaxTradesPerDay -> require(rule.limit > 0)
                is TradeRiskRule.CooldownAfterLoss -> require(rule.minutes > 0)
                is TradeRiskRule.InitialBalanceDrawdownLimit -> require(
                    rule.initialBalance.isFinite() && rule.initialBalance > 0 &&
                        rule.maximumPercent.isFinite() && rule.maximumPercent in 0.01..100.0,
                )
            }
        }
        return rules
    }
}

class TradeRiskRulesRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.tradeRiskDataStore)

    val settings: Flow<TradeRiskSettings> = dataStore.data.map { preferences ->
        TradeRiskSettings(
            dailyLossLimit = preferences[DAILY_LOSS].orEmpty(),
            currencyCode = preferences[CURRENCY] ?: "USD",
            maxTradesPerDay = preferences[MAX_TRADES].orEmpty(),
            cooldownMinutes = preferences[COOLDOWN].orEmpty(),
            accountAlias = preferences[ACCOUNT].orEmpty(),
            initialBalance = preferences[INITIAL_BALANCE].orEmpty(),
            maxDrawdownPercent = preferences[MAX_DRAWDOWN].orEmpty(),
            weeklyLossLimit = preferences[WEEKLY_LOSS].orEmpty(),
        )
    }

    suspend fun save(settings: TradeRiskSettings) {
        settings.rules()
        require(settings.accountAlias.length <= 64 && settings.accountAlias == settings.accountAlias.trim())
        require(settings.currencyCode.length == 3)
        dataStore.edit { preferences ->
            preferences[DAILY_LOSS] = settings.dailyLossLimit.trim()
            preferences[CURRENCY] = settings.currencyCode.trim().uppercase(Locale.ROOT)
            preferences[MAX_TRADES] = settings.maxTradesPerDay.trim()
            preferences[COOLDOWN] = settings.cooldownMinutes.trim()
            preferences[ACCOUNT] = settings.accountAlias.trim()
            preferences[INITIAL_BALANCE] = settings.initialBalance.trim()
            preferences[MAX_DRAWDOWN] = settings.maxDrawdownPercent.trim()
            preferences[WEEKLY_LOSS] = settings.weeklyLossLimit.trim()
        }
    }

    private companion object {
        val DAILY_LOSS = stringPreferencesKey("daily_loss_limit")
        val CURRENCY = stringPreferencesKey("currency")
        val MAX_TRADES = stringPreferencesKey("max_trades_per_day")
        val COOLDOWN = stringPreferencesKey("cooldown_minutes")
        val ACCOUNT = stringPreferencesKey("account_alias")
        val INITIAL_BALANCE = stringPreferencesKey("initial_balance")
        val MAX_DRAWDOWN = stringPreferencesKey("max_drawdown_percent")
        val WEEKLY_LOSS = stringPreferencesKey("weekly_loss_limit")
    }
}
