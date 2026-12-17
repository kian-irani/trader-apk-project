package ir.trader.journal.ui.life

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.domain.presentation.formatReportNumber
import java.time.Instant
import java.time.ZoneId

@Composable
internal fun SleepSection(
    records: List<SleepRecord>,
    zone: ZoneId,
    sdkAvailable: Boolean,
    permissionGranted: Boolean,
    error: String?,
    onRequestAccess: () -> Unit,
    onOpenSettings: () -> Unit,
    onImport: () -> Unit,
    onDelete: (String) -> Unit,
) {
    val localeTag = LocalConfiguration.current.locales[0].toLanguageTag()
    Text(stringResource(R.string.life_sleep_auto_title), style = MaterialTheme.typography.titleLarge)
    Text(
        stringResource(R.string.life_sleep_source_description),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    when {
        !sdkAvailable -> Text(stringResource(R.string.life_health_connect_install_required))
        !permissionGranted -> Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            Button(onClick = onRequestAccess, modifier = Modifier.fillMaxWidth().testTag("sleep_connect_health")) {
                Text(stringResource(R.string.life_connect_health_read_sleep))
            }
            TextButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.life_open_health_settings))
            }
        }
        else -> Button(onClick = onImport, modifier = Modifier.fillMaxWidth().testTag("sleep_sync_health")) {
            Text(stringResource(R.string.life_sync_recent_sleep))
        }
    }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Text(stringResource(R.string.life_sleep_history_title), style = MaterialTheme.typography.titleLarge)
    if (records.isEmpty()) {
        TraderEmptyState(stringResource(R.string.life_sleep_empty_title), stringResource(R.string.life_sleep_empty_description), Modifier.testTag("life_sleep_empty"))
    } else {
        records.forEach { record ->
            val start = Instant.ofEpochMilli(record.bedtimeEpochMillis).atZone(zone)
            val end = Instant.ofEpochMilli(record.wakeTimeEpochMillis).atZone(zone)
            Card {
                Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    Text(
                        stringResource(
                            R.string.life_sleep_time_range,
                            DateFormatter.formatDate(start.toLocalDate(), localeTag),
                            DateFormatter.formatTime(start.toLocalTime(), localeTag),
                            DateFormatter.formatTime(end.toLocalTime(), localeTag),
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(stringResource(R.string.life_sleep_duration, formatReportNumber(record.durationMinutes / 60, localeTag), formatReportNumber(record.durationMinutes % 60, localeTag)))
                    record.note?.takeIf(String::isNotBlank)?.let { Text(it) }
                    TextButton(onClick = { onDelete(record.id) }) { Text(stringResource(R.string.life_delete_local_sleep)) }
                }
            }
        }
    }
}
