package ir.trader.journal.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing

@Composable
internal fun OnboardingProgressHeader(step: Int, stepTitles: List<String>) {
    Text("به دستیار زندگی و ترید خوش آمدید", style = MaterialTheme.typography.headlineMedium)
    Text(
        "مرحله ${'$'}{step + 1} از ${'$'}{stepTitles.size} · ${'$'}{stepTitles[step]}",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("onboarding_step_title"),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
        repeat(stepTitles.size) { index ->
            Card(
                modifier = Modifier.weight(1f).height(6.dp).testTag("onboarding_step_${'$'}{index + 1}"),
                colors = CardDefaults.cardColors(containerColor = if (index <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
            ) {}
        }
    }
    Text(
        "اطلاعات روی همین دستگاه ذخیره می‌شود. هر مرحله را می‌توانید رد کنید و بعداً از تنظیمات تغییر دهید.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
