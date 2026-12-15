package ir.trader.journal.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import ir.trader.journal.ui.theme.TraderSpacing

@Composable
internal fun SettingsSearchControls(selectedGroup: String,onGroupSelected:(String)->Unit,searchQuery:String,onSearchQueryChanged:(String)->Unit,hasSearchResults:Boolean) {
    val groups = listOf(
        "all" to stringResource(R.string.settings_group_all),"profile" to stringResource(R.string.settings_group_profile),
        "general" to stringResource(R.string.settings_group_general),"appearance" to stringResource(R.string.settings_group_appearance),
        "daily" to stringResource(R.string.settings_group_daily),"trading" to stringResource(R.string.settings_group_trading),
        "risk" to stringResource(R.string.settings_group_risk),"reminders" to stringResource(R.string.settings_group_reminders),
        "mt5" to stringResource(R.string.settings_group_mt5),"health" to stringResource(R.string.settings_group_health),
        "modules" to stringResource(R.string.settings_group_modules),"backup" to stringResource(R.string.settings_group_backup),
        "privacy" to stringResource(R.string.settings_group_privacy),
    )
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(TraderSpacing.xs)) {
        groups.forEach { (id,label) ->
            androidx.compose.material3.FilterChip(selected=selectedGroup==id,onClick={onGroupSelected(id)},label={Text(label)},modifier=Modifier.testTag("settings_group_${'$'}id"))
        }
    }
    OutlinedTextField(value=searchQuery,onValueChange=onSearchQueryChanged,modifier=Modifier.fillMaxWidth().testTag("settings_search"),label={Text(stringResource(R.string.settings_search_label))},supportingText={Text(stringResource(R.string.settings_search_support))},singleLine=true)
    if(searchQuery.isNotBlank()&&!hasSearchResults) Card(Modifier.fillMaxWidth().testTag("settings_search_empty_state"),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(TraderSpacing.lg),verticalArrangement=Arrangement.spacedBy(TraderSpacing.xs)) {
            Text(stringResource(R.string.settings_search_empty_title),style=MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.settings_search_empty_detail),color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
