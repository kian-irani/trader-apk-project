package ir.trader.journal.ui.trading

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.delay
import ir.trader.journal.domain.trading.RuleEvaluation
import ir.trader.journal.ui.components.TraderSectionHeader
import java.time.Instant

@Composable
internal fun TradingScreenHeader(
    riskEvaluations: List<RuleEvaluation>,
    showSessionClock: Boolean,
    brokerUtcOffsetHours: Int?,
) {
    TraderSectionHeader(
        title = "برنامه‌ریزی و ژورنال معاملات",
        subtitle = "ثبت دستی و محلی؛ هیچ سفارش یا پوزیشنی از این صفحه ارسال یا تغییر داده نمی‌شود.",
    )
    TradeRiskBanner(riskEvaluations)
    if (showSessionClock) {
        val sessionNow by produceState(initialValue = Instant.now()) {
            while (true) {
                delay(30_000L)
                value = Instant.now()
            }
        }
        SessionClockCard(
            now = sessionNow,
            serverUtcOffsetMinutes = brokerUtcOffsetHours?.times(60),
        )
    }
}
