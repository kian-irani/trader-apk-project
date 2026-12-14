package ir.trader.journal.ui.trading

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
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
        title = stringResource(R.string.trading_screen_title),
        subtitle = stringResource(R.string.trading_screen_disclaimer),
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
