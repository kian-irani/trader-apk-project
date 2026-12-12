package ir.trader.journal.ui.trading

import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.sessions.MarketSessionClock
import ir.trader.journal.ui.util.DateFormatter
import java.time.LocalDate
import java.time.ZoneId
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import java.util.Locale

@Composable
internal fun TradeFiltersSection(
    trades: List<TradeRecord>,
    filteredTrades: List<TradeRecord>,
    activeSetups: List<TradeSetup>,
    savedFilters: List<SavedTradeFilter>,
    filterCriteria: TradeFilterCriteria,
    timezoneId: String,
    localeTag: String,
    selectedSavedFilterId: String?,
    filterFailure: String?,
    exportStatus: String?,
    exportFailure: String?,
    exportBusy: Boolean,
    onCriteriaChange: (TradeFilterCriteria) -> Unit,
    onSelectedSavedFilterChange: (String?) -> Unit,
    onPickDate: (TradeDateTarget, LocalDate) -> Unit,
    onSaveFilterRequested: () -> Unit,
    onExportRequested: () -> Unit,
    onDeleteSavedFilter: (SavedTradeFilter) -> Unit,
    onClearFilterFailure: () -> Unit,
) {
            Card(modifier = Modifier.fillMaxWidth().testTag("trade_filter_panel")) {
                Column(
                    Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    Text(stringResource(R.string.trade_filter_title), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.trade_filter_date_basis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = filterCriteria.query,
                        onValueChange = {
                            onCriteriaChange(filterCriteria.copy(query = it.take(120)))
                            onSelectedSavedFilterChange(null)
                            onClearFilterFailure()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("trade_filter_search"),
                        label = { Text(stringResource(R.string.trade_filter_search_label)) },
                        singleLine = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        OutlinedTextField(
                            value = filterCriteria.symbol,
                            onValueChange = {
                                onCriteriaChange(filterCriteria.copy(symbol = it.take(32)).uppercase(Locale.ROOT))
                                selectedSavedFilterId = null
                            },
                            modifier = Modifier.weight(1f).testTag("trade_filter_symbol"),
                            label = { Text(stringResource(R.string.trade_filter_symbol_label)) },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = filterCriteria.accountAlias,
                            onValueChange = {
                                onCriteriaChange(filterCriteria.copy(accountAlias = it.take(64)))
                                selectedSavedFilterId = null
                            },
                            modifier = Modifier.weight(1f).testTag("trade_filter_account"),
                            label = { Text(stringResource(R.string.trade_filter_account_label)) },
                            singleLine = true,
                        )
                    }
                    Text(stringResource(R.string.trade_filter_setup_label), style = MaterialTheme.typography.labelLarge)
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        FilterChip(
                            selected = filterCriteria.setupId == null,
                            onClick = {
                                onCriteriaChange(filterCriteria.copy(setupId = null))
                                selectedSavedFilterId = null
                            },
                            label = { Text(stringResource(R.string.trade_filter_any_setup)) },
                        )
                        activeSetups.forEach { setup ->
                            FilterChip(
                                selected = filterCriteria.setupId == setup.id,
                                onClick = {
                                    onCriteriaChange(filterCriteria.copy(setupId = setup.id))
                                    selectedSavedFilterId = null
                                },
                                label = { Text(setup.name) },
                                modifier = Modifier.testTag("trade_filter_setup_" + setup.id),
                            )
                        }
                    }
                    Text(stringResource(R.string.trade_filter_session_label), style = MaterialTheme.typography.labelLarge)
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        FilterChip(
                            selected = filterCriteria.sessionId == null,
                            onClick = {
                                onCriteriaChange(filterCriteria.copy(sessionId = null))
                                selectedSavedFilterId = null
                            },
                            label = { Text(stringResource(R.string.trade_filter_any_session)) },
                        )
                        MarketSessionClock.defaultSessions.forEach { session ->
                            val label = when (session.id) {
                                "london" -> R.string.trade_filter_london
                                "new_york" -> R.string.trade_filter_new_york
                                else -> R.string.trade_filter_tokyo
                            }
                            FilterChip(
                                selected = filterCriteria.sessionId == session.id,
                                onClick = {
                                    onCriteriaChange(filterCriteria.copy(sessionId = session.id))
                                    selectedSavedFilterId = null
                                },
                                label = { Text(stringResource(label)) },
                                modifier = Modifier.testTag("trade_filter_session_" + session.id),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        TextButton(
                            onClick = {
                                onPickDate(TradeDateTarget.FROM, filterCriteria.fromEpochDay?.let(LocalDate::ofEpochDay) ?: LocalDate.now(ZoneId.of(timezoneId)))
                            },
                            modifier = Modifier.weight(1f).testTag("trade_filter_from_date"),
                        ) {
                            Text(
                                stringResource(
                                    R.string.trade_filter_from_date_value,
                                    filterCriteria.fromEpochDay?.let { DateFormatter.formatDate(LocalDate.ofEpochDay(it), localeTag) }
                                        ?: stringResource(R.string.trade_filter_any_date),
                                ),
                            )
                        }
                        TextButton(
                            onClick = {
                                onPickDate(TradeDateTarget.TO, filterCriteria.toEpochDay?.let(LocalDate::ofEpochDay) ?: LocalDate.now(ZoneId.of(timezoneId)))
                            },
                            modifier = Modifier.weight(1f).testTag("trade_filter_to_date"),
                        ) {
                            Text(
                                stringResource(
                                    R.string.trade_filter_to_date_value,
                                    filterCriteria.toEpochDay?.let { DateFormatter.formatDate(LocalDate.ofEpochDay(it), localeTag) }
                                        ?: stringResource(R.string.trade_filter_any_date),
                                ),
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        TextButton(
                            onClick = {
                                onCriteriaChange(TradeFilterCriteria())
                                selectedSavedFilterId = null
                            },
                            modifier = Modifier.testTag("trade_filter_clear"),
                        ) { Text(stringResource(R.string.trade_filter_clear)) }
                        TextButton(
                            onClick = onSaveFilterRequested,
                            enabled = !filterCriteria.isEmpty && savedFilters.size < 20,
                            modifier = Modifier.testTag("trade_filter_save"),
                        ) { Text(stringResource(R.string.trade_filter_save)) }
                        TextButton(
                            onClick = onExportRequested,
                            enabled = filteredTrades.isNotEmpty() && !exportBusy,
                            modifier = Modifier.testTag("trade_filter_export"),
                        ) { Text(stringResource(R.string.trade_filter_export)) }
                    }
                    Text(
                        stringResource(R.string.trade_filter_results_count, filteredTrades.size, trades.size),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("trade_filter_results_count"),
                    )
                    if (savedFilters.isNotEmpty()) {
                        Text(stringResource(R.string.trade_filter_saved_title), style = MaterialTheme.typography.labelLarge)
                        Text(
                            stringResource(R.string.trade_filter_saved_local_only),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            savedFilters.forEach { saved ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                ) {
                                    FilterChip(
                                        selected = selectedSavedFilterId == saved.id,
                                        onClick = {
                                            filterCriteria = saved.criteria
                                            onSelectedSavedFilterChange(saved.id)
                                        },
                                        label = { Text(saved.name) },
                                        modifier = Modifier.weight(1f).testTag("trade_saved_filter_" + saved.id),
                                    )
                                    TextButton(
                                        onClick = { onDeleteSavedFilter(saved) },
                                        modifier = Modifier.testTag("trade_saved_filter_remove_" + saved.id),
                                    ) { Text(stringResource(R.string.trade_filter_remove)) }
                                }
                            }
                        }
                    }
                    filterFailure?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trade_filter_error")) }
                    exportStatus?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("trade_filter_export_success")) }
                    exportFailure?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trade_filter_export_error")) }
                }
            }
}
