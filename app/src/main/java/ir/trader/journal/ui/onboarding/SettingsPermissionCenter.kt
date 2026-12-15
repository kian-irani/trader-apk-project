package ir.trader.journal.ui.onboarding

import android.Manifest
import android.app.AlarmManager
import android.net.Uri
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.launch

@Composable
internal fun PermissionCenter() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val alarmManager = remember(context) { context.getSystemService(AlarmManager::class.java) }
    var notificationGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var exactAlarmGranted by remember {
        mutableStateOf(Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms())
    }
    var mt5ListenerGranted by remember {
        mutableStateOf(NotificationListenerAccess.isEnabled(context))
    }
    val requestNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationGranted = it
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationGranted = Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                exactAlarmGranted = Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
                mt5ListenerGranted = NotificationListenerAccess.isEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Card {
        Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            Text(stringResource(R.string.settings_permission_center_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.settings_permission_notifications_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(if (notificationGranted) R.string.settings_permission_notifications_enabled else R.string.settings_permission_notifications_explain),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!notificationGranted && Build.VERSION.SDK_INT >= 33) {
                Button(onClick = { requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                    Text(stringResource(R.string.settings_permission_notifications_request))
                }
                TextButton(onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                    )
                }) { Text(stringResource(R.string.settings_permission_notifications_open)) }
            }
            Spacer(Modifier.height(TraderSpacing.xs))
            Text(stringResource(R.string.settings_permission_exact_alarm_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(if (exactAlarmGranted) R.string.settings_permission_exact_alarm_enabled else R.string.settings_permission_exact_alarm_explain),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!exactAlarmGranted && Build.VERSION.SDK_INT >= 31) {
                Button(
                    onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                .setData(Uri.parse("package:${context.packageName}")),
                        )
                    },
                    modifier = Modifier.testTag("permission_exact_alarm_request"),
                ) { Text(stringResource(R.string.settings_permission_exact_alarm_request)) }
            }
            Spacer(Modifier.height(TraderSpacing.xs))
            Text(stringResource(R.string.settings_permission_mt5_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(if (mt5ListenerGranted) R.string.settings_permission_mt5_enabled else R.string.settings_permission_mt5_explain),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(stringResource(R.string.settings_permission_exact_alarm_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
