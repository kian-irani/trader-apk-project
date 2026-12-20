package ir.trader.journal.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.pm.PackageManager
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat
import ir.trader.journal.R
import ir.trader.journal.data.TraderAppContainer
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.ReminderLog
import ir.trader.journal.domain.model.ReminderOutcome
import ir.trader.journal.domain.scheduling.nextReminderOccurrence
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object ReminderAlarmScheduler {
    const val ACTION_FIRE = "ir.trader.journal.reminders.FIRE"
    const val ACTION_SNOOZE_FIRE = "ir.trader.journal.reminders.SNOOZE_FIRE"
    const val ACTION_DONE = "ir.trader.journal.reminders.DONE"
    const val ACTION_SKIP = "ir.trader.journal.reminders.SKIP"
    const val ACTION_SNOOZE = "ir.trader.journal.reminders.SNOOZE"
    const val EXTRA_REMINDER_ID = "reminder_id"
    const val EXTRA_SCHEDULED_AT = "scheduled_at"
    const val EXTRA_SNOOZE_MINUTES = "snooze_minutes"
    private const val REQUEST_CODE = 4107
    private const val CHANNEL_ID = "routine_reminders"

    suspend fun scheduleNext(context: Context, afterEpochMillis: Long = System.currentTimeMillis()) {
        val app = TraderAppContainer(context.applicationContext)
        val reminders = app.reminderRepository.observeReminders().first()
        val snoozed = reminders.filter { reminder ->
            reminder.isEnabled && reminder.snoozedUntilEpochMillis?.let { it > afterEpochMillis } == true
        }
        snoozed.forEach { reminder ->
            scheduleSnoozeAt(context, reminder.id, checkNotNull(reminder.snoozedUntilEpochMillis))
        }
        reminders.filter { reminder ->
            !reminder.isEnabled || reminder.snoozedUntilEpochMillis?.let { it > afterEpochMillis } != true
        }.forEach { reminder -> cancel(context, reminder.id) }
        val logs = app.reminderRepository.observeLogs().first()
        val zone = ZoneId.of(app.settings.settings.first().timezoneId)
        val next = reminders.asSequence()
            .filterNot { it in snoozed }
            .mapNotNull { reminder ->
                val completedDates = logs.asSequence()
                    .filter { it.reminderId == reminder.id }
                    .map { it.dateEpochDay }
                    .toSet()
                nextReminderOccurrence(reminder, afterEpochMillis, zone, completedDates)?.let { reminder to it }
            }.minByOrNull { it.second }

        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, NativeReminderReceiver::class.java).setAction(ACTION_FIRE)
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (next == null) {
            manager.cancel(pending)
            pending.cancel()
            return
        }
        manager.cancel(pending)
        pending.cancel()
        val fireIntent = Intent(context, NativeReminderReceiver::class.java)
            .setAction(ACTION_FIRE)
            .putExtra(EXTRA_REMINDER_ID, next.first.id)
            .putExtra(EXTRA_SCHEDULED_AT, next.second)
        val firePending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            fireIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.second, firePending)
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.second, firePending)
        }
    }

    fun scheduleSnooze(context: Context, reminderId: String, minutes: Int) {
        scheduleSnoozeAt(context, reminderId, System.currentTimeMillis() + minutes * 60_000L)
    }

    fun scheduleSnoozeAt(context: Context, reminderId: String, atEpochMillis: Long) {
        val intent = Intent(context, NativeReminderReceiver::class.java)
            .setAction(ACTION_SNOOZE_FIRE)
            .putExtra(EXTRA_REMINDER_ID, reminderId)
            .putExtra(EXTRA_SCHEDULED_AT, atEpochMillis)
        val pending = PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atEpochMillis, pending)
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atEpochMillis, pending)
        }
    }

    fun cancel(context: Context, reminderId: String) {
        val manager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, NativeReminderReceiver::class.java).setAction(ACTION_SNOOZE_FIRE)
        val pending = PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        pending?.let {
            manager.cancel(it)
            it.cancel()
        }
    }

    internal fun notificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = context.getString(R.string.reminder_channel_description) }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    internal fun showNotification(context: Context, reminder: Reminder) {
        notificationChannel(context)
        val notificationId = reminder.id.hashCode()
        fun actionIntent(action: String, requestCode: Int) = PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, ReminderActionReceiver::class.java)
                .setAction(action)
                .putExtra(EXTRA_REMINDER_ID, reminder.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.icon)
            .setContentTitle(reminder.title)
            .setContentText(reminder.note ?: context.getString(R.string.reminder_default_content))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(android.R.drawable.checkbox_on_background, context.getString(R.string.reminder_action_done), actionIntent(ACTION_DONE, notificationId + 1))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, context.getString(R.string.reminder_action_skip), actionIntent(ACTION_SKIP, notificationId + 2))
            .addAction(android.R.drawable.ic_lock_idle_alarm, context.getString(R.string.reminder_action_snooze), actionIntent(ACTION_SNOOZE, notificationId + 3))
            .build()
        val notificationsGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (notificationsGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            runCatching { NotificationManagerCompat.from(context).notify(notificationId, notification) }
        }
    }
}

class NativeReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra(ReminderAlarmScheduler.EXTRA_REMINDER_ID) ?: return
        val pending = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                val app = TraderAppContainer(context.applicationContext)
                val reminder = app.reminderRepository.observeReminders().first().firstOrNull {
                    it.id == reminderId && it.isEnabled
                } ?: return@launch
                val zone = ZoneId.of(app.settings.settings.first().timezoneId)
                val date = Instant.now().atZone(zone).toLocalDate().toEpochDay()
                val alreadyHandled = app.reminderRepository.observeLogs().first().any {
                    it.reminderId == reminderId && it.dateEpochDay == date
                }
                var activeReminder = if (
                    intent.action == ReminderAlarmScheduler.ACTION_SNOOZE_FIRE &&
                    reminder.snoozedUntilEpochMillis != null
                ) {
                    reminder.copy(
                        snoozedUntilEpochMillis = null,
                        updatedAtEpochMillis = maxOf(System.currentTimeMillis(), reminder.updatedAtEpochMillis, reminder.createdAtEpochMillis),
                    ).also { app.reminderRepository.saveReminder(it) }
                } else reminder
                if (intent.action == ReminderAlarmScheduler.ACTION_SNOOZE_FIRE) {
                    val today = Instant.now().atZone(zone).toLocalDate()
                    val tasks = app.plannerRepository.observeTasks().first()
                    val statuses = app.plannerRepository.getStatusesBetween(
                        today.toEpochDay(),
                        today.plusDays(31).toEpochDay(),
                    )
                    app.reminderRepository.reconcilePlannerReminders(tasks, statuses, zone)
                    activeReminder = app.reminderRepository.observeReminders().first()
                        .firstOrNull { it.id == reminderId && it.isEnabled } ?: activeReminder
                }
                if (!alreadyHandled) ReminderAlarmScheduler.showNotification(context, activeReminder)
                if (intent.action == ReminderAlarmScheduler.ACTION_FIRE ||
                    intent.action == ReminderAlarmScheduler.ACTION_SNOOZE_FIRE
                ) {
                    ReminderAlarmScheduler.scheduleNext(context)
                }
            } finally {
                pending.finish()
                scope.cancel()
            }
        }
    }
}

class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra(ReminderAlarmScheduler.EXTRA_REMINDER_ID) ?: return
        val pending = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                when (intent.action) {
                    ReminderAlarmScheduler.ACTION_DONE,
                    ReminderAlarmScheduler.ACTION_SKIP -> {
                        val app = TraderAppContainer(context.applicationContext)
                        val zone = ZoneId.of(app.settings.settings.first().timezoneId)
                        val date = Instant.now().atZone(zone).toLocalDate().toEpochDay()
                        val outcome = if (intent.action == ReminderAlarmScheduler.ACTION_DONE) {
                            ReminderOutcome.DONE
                        } else {
                            ReminderOutcome.SKIPPED
                        }
                        app.reminderRepository.saveLog(ReminderLog(reminderId, date, outcome))
                        NotificationManagerCompat.from(context).cancel(reminderId.hashCode())
                        ReminderAlarmScheduler.cancel(context, reminderId)
                        ReminderAlarmScheduler.scheduleNext(context)
                    }
                    ReminderAlarmScheduler.ACTION_SNOOZE -> {
                        val app = TraderAppContainer(context.applicationContext)
                        val reminder = app.reminderRepository.observeReminders().first().firstOrNull {
                            it.id == reminderId && it.isEnabled
                        }
                        if (reminder != null) {
                            val now = System.currentTimeMillis()
                            val snoozeUntil = now + 10 * 60_000L
                            app.reminderRepository.saveReminder(
                                reminder.copy(
                                    snoozedUntilEpochMillis = snoozeUntil,
                                    updatedAtEpochMillis = maxOf(now, reminder.updatedAtEpochMillis, reminder.createdAtEpochMillis),
                                ),
                            )
                            ReminderAlarmScheduler.scheduleSnoozeAt(context, reminderId, snoozeUntil)
                        }
                        NotificationManagerCompat.from(context).cancel(reminderId.hashCode())
                    }
                }
            } finally {
                pending.finish()
                scope.cancel()
            }
        }
    }
}

class NativeReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> Unit
            else -> return
        }

        val pending = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                ReminderAlarmScheduler.scheduleNext(context.applicationContext)
            } finally {
                pending.finish()
                scope.cancel()
            }
        }
    }
}
