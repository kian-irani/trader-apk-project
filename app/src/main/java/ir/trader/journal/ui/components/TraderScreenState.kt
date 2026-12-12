package ir.trader.journal.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing

/** Explicit UI states prevent loading, no-data and disabled modules from looking alike. */
sealed interface TraderScreenState {
    data class Loading(val message: String? = null, val testTag: String = TraderStateTags.LOADING) : TraderScreenState
    data class Empty(val title: String, val message: String, val testTag: String = TraderStateTags.EMPTY) : TraderScreenState
    data class NoData(val title: String, val message: String, val testTag: String = TraderStateTags.NO_DATA) : TraderScreenState
    data class Error(
        val message: String,
        val onRetry: (() -> Unit)? = null,
        val testTag: String = TraderStateTags.ERROR,
    ) : TraderScreenState
    data class Disabled(val title: String, val reason: String, val testTag: String = TraderStateTags.DISABLED) : TraderScreenState
    data class PermissionDenied(
        val permissionName: String,
        val guidance: String,
        val onOpenSettings: (() -> Unit)? = null,
    ) : TraderScreenState
    data object Success : TraderScreenState
}

object TraderStateTags {
    const val LOADING = "trader_state_loading"
    const val EMPTY = "trader_state_empty"
    const val NO_DATA = "trader_state_no_data"
    const val ERROR = "trader_state_error"
    const val DISABLED = "trader_state_disabled"
    const val PERMISSION_DENIED = "trader_state_permission_denied"
    const val RETRY = "trader_state_retry"
    const val OPEN_SETTINGS = "trader_state_open_settings"
}

/** Renders a destination state; the content slot is visible only for Success. */
@Composable
fun TraderStateHost(
    state: TraderScreenState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    when (state) {
        is TraderScreenState.Loading -> TraderLoadingState(
            message = state.message ?: stringResource(R.string.state_loading),
            modifier = modifier,
            testTag = state.testTag,
        )
        is TraderScreenState.Empty -> TraderEmptyState(
            title = state.title,
            message = state.message,
            modifier = modifier.testTag(state.testTag).semantics(mergeDescendants = true) {
                contentDescription = state.title + ". " + state.message
            },
        )
        is TraderScreenState.NoData -> TraderEmptyState(
            title = state.title,
            message = state.message,
            modifier = modifier.testTag(state.testTag).semantics(mergeDescendants = true) {
                contentDescription = state.title + ". " + state.message
            },
        )
        is TraderScreenState.Error -> Column(
            modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                contentDescription = state.message
            },
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            TraderErrorState(state.message, testTag = state.testTag)
            state.onRetry?.let { retry ->
                Button(onClick = retry, modifier = Modifier.testTag(TraderStateTags.RETRY)) {
                    Text(stringResource(R.string.state_retry))
                }
            }
        }
        is TraderScreenState.Disabled -> Card(
            modifier = modifier.fillMaxWidth().testTag(state.testTag).semantics(mergeDescendants = true) {
                contentDescription = state.title + ". " + state.reason
            },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
            ) {
                Text(state.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    state.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        is TraderScreenState.PermissionDenied -> Card(
            modifier = modifier.fillMaxWidth().testTag(TraderStateTags.PERMISSION_DENIED).semantics(
                mergeDescendants = true,
            ) {
                contentDescription = state.permissionName + ". " + state.guidance
            },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Text(
                    stringResource(R.string.state_permission_denied_title, state.permissionName),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                Text(
                    state.guidance,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                state.onOpenSettings?.let { open ->
                    Button(onClick = open, modifier = Modifier.testTag(TraderStateTags.OPEN_SETTINGS)) {
                        Text(stringResource(R.string.state_open_settings))
                    }
                }
            }
        }
        TraderScreenState.Success -> content()
    }
}
