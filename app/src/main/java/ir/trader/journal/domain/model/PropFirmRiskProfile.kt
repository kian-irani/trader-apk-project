package ir.trader.journal.domain.model

import ir.trader.journal.domain.trading.TradeRiskRule
import java.util.Currency
import java.util.Locale
import java.util.UUID

/**
 * Manually configured advisory limits for a trading account.
 * All thresholds and their source are user-entered; no balance, leverage or position size is inferred.
 */
data class PropFirmRiskProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    /** User-entered document, prop-firm rulebook or personal-plan source for the thresholds. */
    val sourceLabel: String,
    val currencyCode: String? = null,
    val accountAlias: String? = null,
    // M1: manual net-loss and trading-discipline limits.
    val dailyLossLimit: Double? = null,
    val weeklyLossLimit: Double? = null,
    val maxTradesPerDay: Int? = null,
    val cooldownMinutes: Int? = null,
    // M2: prop-firm-style realized P/L drawdown thresholds.
    val dailyDrawdownLimit: Double? = null,
    val totalDrawdownLimit: Double? = null,
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
) {
    init {
        require(id.isNotBlank() && id.length <= 64)
        require(name == name.trim() && name.isNotBlank() && name.length <= 40)
        require(sourceLabel == sourceLabel.trim() && sourceLabel.isNotBlank() && sourceLabel.length <= 80)
        require(accountAlias == null || (accountAlias == accountAlias.trim() && accountAlias.isNotBlank() && accountAlias.length <= 64))
        require(updatedAtEpochMillis > 0)

        val moneyLimits = listOf(dailyLossLimit, weeklyLossLimit, dailyDrawdownLimit, totalDrawdownLimit)
        require(moneyLimits.all { it == null || (it.isFinite() && it > 0.0 && it <= MAX_MONETARY_THRESHOLD) })
        require(moneyLimits.none { it != null } || isSupportedCurrency(currencyCode))
        require(currencyCode == null || isSupportedCurrency(currencyCode))
        require(maxTradesPerDay == null || maxTradesPerDay in 1..MAX_TRADES_PER_DAY)
        require(cooldownMinutes == null || cooldownMinutes in 1..MAX_COOLDOWN_MINUTES)
        require(moneyLimits.any { it != null } || maxTradesPerDay != null || cooldownMinutes != null)
    }

    fun toRules(): List<TradeRiskRule> = buildList {
        val currency = currencyCode
        if (dailyLossLimit != null && currency != null) {
            add(TradeRiskRule.DailyLossLimit(dailyLossLimit, currency, accountAlias))
        }
        if (weeklyLossLimit != null && currency != null) {
            add(TradeRiskRule.WeeklyLossLimit(weeklyLossLimit, currency, accountAlias))
        }
        if (maxTradesPerDay != null) {
            add(TradeRiskRule.MaxTradesPerDay(maxTradesPerDay, accountAlias))
        }
        if (cooldownMinutes != null) {
            add(TradeRiskRule.CooldownAfterLoss(cooldownMinutes, accountAlias))
        }
        if (dailyDrawdownLimit != null && currency != null) {
            add(TradeRiskRule.DailyDrawdownLimit(dailyDrawdownLimit, currency, accountAlias))
        }
        if (totalDrawdownLimit != null && currency != null) {
            add(TradeRiskRule.OverallDrawdownLimit(totalDrawdownLimit, currency, accountAlias))
        }
    }

    companion object {
        const val MAX_PROFILES = 10
        const val MAX_MONETARY_THRESHOLD = 1_000_000_000.0
        const val MAX_TRADES_PER_DAY = 1_000
        const val MAX_COOLDOWN_MINUTES = 10_080

        fun normalizeCurrency(value: String?): String? {
            val normalized = value?.trim()?.uppercase(Locale.ROOT) ?: return null
            return normalized.takeIf(::isSupportedCurrency)
        }

        private fun isSupportedCurrency(value: String?): Boolean {
            val code = value?.trim()?.uppercase(Locale.ROOT) ?: return false
            if (!code.matches(Regex("[A-Z]{3}")) || code == "XXX") return false
            return runCatching { Currency.getInstance(code) }.isSuccess
        }
    }
}
