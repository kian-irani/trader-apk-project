package ir.trader.journal.ui.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun DailyProgressRing(
    progressPercent: Int,
    modifier: Modifier = Modifier,
) {
    val progress = progressPercent.coerceIn(0, 100)
    val progressDescription = stringResource(R.string.daily_progress_description, progress)
    Box(
        modifier = modifier.size(68.dp).semantics(mergeDescendants = true) {
            contentDescription = progressDescription
            progressBarRangeInfo = ProgressBarRangeInfo(progress / 100f, 0f..1f)
        },
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = { progress / 100f },
            modifier = Modifier.fillMaxSize().testTag("today_progress"),
            strokeWidth = 6.dp,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        Text("$progress%", style = MaterialTheme.typography.labelLarge)
    }
}
