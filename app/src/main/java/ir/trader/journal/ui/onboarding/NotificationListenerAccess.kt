package ir.trader.journal.ui.onboarding

import android.content.Context
import android.content.Intent
import android.provider.Settings

/** UI entry point for listener Settings; grant inspection lives in the platform layer. */
object NotificationListenerAccess {
    fun isEnabled(context: Context): Boolean =
        ir.trader.journal.platform.NotificationListenerAccess.isEnabled(context)

    fun openSettings(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
