package ir.trader.journal.platform

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import ir.trader.journal.Mt5NotificationListenerService

/** Reads Android's exact NotificationListenerService grant without depending on UI code. */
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
}
