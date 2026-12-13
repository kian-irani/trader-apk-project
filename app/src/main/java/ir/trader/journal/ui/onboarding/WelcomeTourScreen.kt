package ir.trader.journal.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.components.v2.TraderHeroCard
import ir.trader.journal.ui.components.v2.traderEnter
import ir.trader.journal.ui.theme.TraderSpacing

@Composable
fun WelcomeTourScreen(
    onStart: () -> Unit,
    onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(TraderSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        TraderHeroCard(
            title = stringResource(R.string.welcome_tour_title),
            headline = stringResource(R.string.welcome_tour_subtitle),
            progressPercent = 0,
            showProgress = false,
            supporting = stringResource(R.string.v2_welcome_local_first),
            modifier = Modifier.testTag("welcome_tour_hero"),
        ) {
            Text(
                stringResource(R.string.v2_welcome_setup_hint),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        listOf(
            R.string.welcome_tour_planner to R.string.welcome_tour_planner_detail,
            R.string.welcome_tour_journal to R.string.welcome_tour_journal_detail,
            R.string.welcome_tour_privacy to R.string.welcome_tour_privacy_detail,
        ).forEachIndexed { index, (title, detail) ->
            Card(
                modifier = Modifier.fillMaxWidth().testTag("welcome_tour_feature_$index").traderEnter(index),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(
                    Modifier.padding(TraderSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                ) {
                    Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(detail), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().testTag("welcome_tour_start"),
        ) {
            Text(stringResource(R.string.welcome_tour_start))
        }
        TextButton(
            onClick = onSkip,
            modifier = Modifier.fillMaxWidth().testTag("welcome_tour_skip"),
        ) {
            Text(stringResource(R.string.welcome_tour_skip))
        }
    }
}
