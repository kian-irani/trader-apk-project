package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import ir.trader.journal.R
import ir.trader.journal.domain.sessions.MarketSessionClock
import ir.trader.journal.domain.sessions.SessionStatus
import ir.trader.journal.ui.components.TraderStatusChip
import ir.trader.journal.ui.components.TraderStatusTone
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.currentLocaleTag
import java.time.Duration
import java.time.Instant

object SessionClockTags {
    const val CARD = "session_clock_card"
    const val TEHRAN = "session_clock_tehran"
    fun row(id: String) = "session_clock_$id"
}


/**
 * Local clocks for London/New York/Tokyo plus Tehran. The [now] parameter is hoisted to keep
 * rendering deterministic in tests. The session hours are approximate local business hours.
 */
@Composable
fun SessionClockCard(
    now: Instant,
    modifier: Modifier = Modifier,
    serverUtcOffsetMinutes: Int? = null,
) {
    val localeTag = currentLocaleTag()
    val tehran = MarketSessionClock.zoneClock("Asia/Tehran", now)
    val cardDescription = stringResource(R.string.session_clock_title)
    Card(
        modifier.fillMaxWidth().testTag(SessionClockTags.CARD).semantics {
            contentDescription = cardDescription
        },
    ) {
        Column(
            Modifier.padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(stringResource(R.string.session_clock_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.session_clock_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MarketSessionClock.statuses(now).forEach { SessionRow(it, localeTag) }
            val tehranLabel = stringResource(R.string.session_tehran)
            val tehranTime = DateFormatter.formatTime(tehran.localNow.toLocalTime(), localeTag)
            Row(
                Modifier.fillMaxWidth()
                    .testTag(SessionClockTags.TEHRAN)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "$tehranLabel $tehranTime"
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tehranLabel)
                Text(tehranTime, style = TextStyle(textDirection = TextDirection.Ltr))
            }
            MarketSessionClock.serverTime(now, serverUtcOffsetMinutes)?.let { server ->
                Text(
                    stringResource(R.string.session_server_time, DateFormatter.formatTime(server.toLocalTime(), localeTag)),
                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                )
            }
        }
    }
}

@Composable
private fun SessionRow(status: SessionStatus, localeTag: String) {
    val name = stringResource(
        when (status.session.id) {
            "london" -> R.string.session_london
            "new_york" -> R.string.session_new_york
            "tokyo" -> R.string.session_tokyo
            else -> R.string.session_custom
        },
    )
    val stateLabel = stringResource(if (status.isOpen) R.string.session_open else R.string.session_closed)
    val time = DateFormatter.formatTime(status.localNow.toLocalTime(), localeTag)
    val accessibilitySeparator = stringResource(R.string.trading_accessibility_separator)
    val countdown = status.untilNextChange
    val next = if (countdown == null) {
        null
    } else {
        val message = if (status.isOpen) R.string.session_closes_in else R.string.session_opens_in
        stringResource(message, formatDuration(countdown))
    }
    Row(
        Modifier.fillMaxWidth()
            .testTag(SessionClockTags.row(status.session.id))
            .semantics(mergeDescendants = true) {
                contentDescription = listOfNotNull(name, time, stateLabel, next).joinToString(accessibilitySeparator)
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xxs)) {
            Text(name)
            if (next != null) {
                Text(next, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Text(time, style = TextStyle(textDirection = TextDirection.Ltr))
            TraderStatusChip(stateLabel, if (status.isOpen) TraderStatusTone.POSITIVE else TraderStatusTone.NEUTRAL)
        }
    }
}

@Composable
private fun formatDuration(duration: Duration): String {
    val totalMinutes = duration.toMinutes().coerceAtLeast(0)
    val days = totalMinutes / (24 * 60)
    val hours = (totalMinutes / 60) % 24
    val minutes = totalMinutes % 60
    return if (days > 0) stringResource(R.string.session_duration_days, days, hours)
    else stringResource(R.string.session_duration_hm, hours, minutes)
}
