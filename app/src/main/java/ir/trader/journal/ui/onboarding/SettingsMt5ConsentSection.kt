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
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.onboarding.NotificationListenerAccess

@Composable
internal fun SettingsMt5ConsentSection(journalConsent:Boolean,onConsentChange:(Boolean)->Unit,notificationListenerEnabled:Boolean,context:android.content.Context) {
    Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(TraderSpacing.lg),verticalArrangement=Arrangement.spacedBy(TraderSpacing.sm)) {
            Text("ژورنال خودکار از اعلان‌های MT5",style=MaterialTheme.typography.titleMedium)
            SettingSwitch("ثبت رضایت برای استفاده از اعلان‌های MT5",journalConsent,onCheckedChange=onConsentChange,switchTag="settings_mt5_consent")
            Text("پس از فعال‌کردن رضایت و اعطای دسترسی Android، اعلان‌های معاملاتی MT5 به صف رویدادهای در انتظار بررسی افزوده می‌شوند. اعلان برنامه‌های دیگر پردازش نمی‌شوند و هیچ معامله‌ای بدون تأیید شما نهایی نمی‌شود.",color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
            Text(if(notificationListenerEnabled)"وضعیت دسترسی Android: فعال" else "وضعیت دسترسی Android: غیرفعال",color=if(notificationListenerEnabled)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodyMedium)
            if(!journalConsent) Text("برای فعال‌کردن دسترسی، ابتدا رضایت را روشن و تنظیمات را ذخیره کنید.",color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { NotificationListenerAccess.openSettings(context) },
                enabled = journalConsent,
                modifier = Modifier.fillMaxWidth().testTag("settings_mt5_notification_access")) {
                Text(if(notificationListenerEnabled)"مدیریت دسترسی اعلان‌ها در Android" else "اعطای دسترسی اعلان‌ها در Android")
            }
        }
    }
}
