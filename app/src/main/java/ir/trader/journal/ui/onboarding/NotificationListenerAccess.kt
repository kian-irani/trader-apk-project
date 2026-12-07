package ir.trader.journal.ui.onboarding

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import ir.trader.journal.Mt5NotificationListenerService

/** Reads Android's actual listener grant; the in-app consent preference is checked separately. */
object NotificationListenerAccess {
    private const val ENABLED_LISTENERS = "enabled_notification_listeners"

    fun isEnabled(context: Context): Boolean {
        val expected = ComponentName(context, Mt5NotificationListenerService::class.java)
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            ENABLED_LISTENERS,
        ).orEmpty()
        return enabled.split(':').any { flattened ->
            ComponentName.unflattenFromString(flattened) == expected
        }
    }

    fun openSettings(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
