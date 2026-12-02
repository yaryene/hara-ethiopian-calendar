package com.haracalendar.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.haracalendar.MainActivity
import com.haracalendar.model.EventRepeat
import com.haracalendar.platform.AndroidEventRepository
import com.haracalendar.platform.AndroidProductivityRepository
import com.haracalendar.platform.AndroidReminderScheduler

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getLongExtra(EXTRA_EVENT_ID, -1L)
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, eventId.toInt()).coerceAtLeast(1)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "ሓራ ቀን መቁጠሪያ ማስታወሻ"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: ""

        if (eventId > 0L) {
            val repository = AndroidEventRepository(context)
            val event = repository.getAllEvents().firstOrNull { it.id == eventId }
            if (event != null && event.repeat != EventRepeat.NONE) {
                AndroidReminderScheduler(context).scheduleEvent(event)
            } else {
                repository.markNotified(eventId)
            }
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hara Calendar Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_EVENTS, eventId > 0L)
        }
        val pi = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        nm.notify(notificationId, notification)
    }

    companion object {
        const val CHANNEL_ID = "hara_reminders"
        const val EXTRA_EVENT_ID = "event_id"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_MESSAGE = "message"
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val events = AndroidEventRepository(context).getAllEvents()
            val prodRepo = AndroidProductivityRepository(context)
            val scheduler = AndroidReminderScheduler(context)
            scheduler.rescheduleAllPending(events)
            scheduler.rescheduleAllBirthdays(prodRepo.getBirthdays())
            scheduler.rescheduleAllAnniversaries(prodRepo.getAnniversaries())
        }
    }
}
