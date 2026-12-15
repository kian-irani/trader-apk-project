package ir.trader.journal.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.onboarding.NotificationListenerAccess

@Composable
internal fun SettingsMt5ConsentSection(journalConsent:Boolean,onConsentChange:(Boolean)->Unit,notificationListenerEnabled:Boolean,context:android.content.Context) {
    Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(TraderSpacing.lg),verticalArrangement=Arrangement.spacedBy(TraderSpacing.sm)) {
            Text(stringResource(R.string.settings_mt5_auto_journal_title),style=MaterialTheme.typography.titleMedium)
            SettingSwitch(stringResource(R.string.settings_mt5_consent_label),journalConsent,onCheckedChange=onConsentChange,switchTag="settings_mt5_consent")
            Text(stringResource(R.string.settings_mt5_consent_detail),color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
            Text(stringResource(if(notificationListenerEnabled) R.string.settings_mt5_access_enabled else R.string.settings_mt5_access_disabled),color=if(notificationListenerEnabled)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodyMedium)
            if(!journalConsent) Text(stringResource(R.string.settings_mt5_consent_required),color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { NotificationListenerAccess.openSettings(context) },
                enabled = journalConsent,
                modifier = Modifier.fillMaxWidth().testTag("settings_mt5_notification_access")) {
                Text(stringResource(if(notificationListenerEnabled) R.string.settings_mt5_manage_access else R.string.settings_mt5_grant_access))
            }
        }
    }
}
