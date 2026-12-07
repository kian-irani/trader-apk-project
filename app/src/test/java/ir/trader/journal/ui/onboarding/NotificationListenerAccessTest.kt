package ir.trader.journal.ui.onboarding

import android.content.ComponentName
import android.content.Intent
import android.provider.Settings
import ir.trader.journal.Mt5NotificationListenerService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class NotificationListenerAccessTest {
    private val context = RuntimeEnvironment.getApplication()
    private val listener = ComponentName(context, Mt5NotificationListenerService::class.java)

    @Test
    fun accessIsDisabledWhenAndroidHasNoEnabledListeners() {
        Settings.Secure.putString(context.contentResolver, ENABLED_LISTENERS, null)

        assertFalse(NotificationListenerAccess.isEnabled(context))
    }

    @Test
    fun accessDetectsExactListenerAmongOtherEnabledComponents() {
        val unrelated = ComponentName("example.other", "example.other.Listener")
        Settings.Secure.putString(
            context.contentResolver,
            ENABLED_LISTENERS,
            listOf(unrelated.flattenToString(), listener.flattenToString()).joinToString(":"),
        )

        assertTrue(NotificationListenerAccess.isEnabled(context))
    }

    @Test
    fun accessDoesNotAcceptAnotherComponentFromTheSamePackage() {
        val lookalike = ComponentName(
            context.packageName,
            "ir.trader.journal.OtherNotificationListenerService",
        )
        Settings.Secure.putString(
            context.contentResolver,
            ENABLED_LISTENERS,
            lookalike.flattenToString(),
        )

        assertFalse(NotificationListenerAccess.isEnabled(context))
    }

    @Test
    fun revokingTheAndroidGrantIsObservedOnTheNextRead() {
        Settings.Secure.putString(
            context.contentResolver,
            ENABLED_LISTENERS,
            listener.flattenToString(),
        )
        assertTrue(NotificationListenerAccess.isEnabled(context))

        Settings.Secure.putString(context.contentResolver, ENABLED_LISTENERS, "")

        assertFalse(NotificationListenerAccess.isEnabled(context))
    }

    @Test
    fun opensTheSystemNotificationListenerSettingsScreen() {
        NotificationListenerAccess.openSettings(context)

        val started = shadowOf(context).nextStartedActivity
        assertEquals(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS, started.action)
        assertTrue(started.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
    }

    private companion object {
        const val ENABLED_LISTENERS = "enabled_notification_listeners"
    }
}
