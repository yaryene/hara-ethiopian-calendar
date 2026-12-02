package com.haracalendar.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.haracalendar.app.R
import java.util.Calendar

/** Redraws the home screen widgets and keeps them on the current date. */
object WidgetRefresher {
    const val ACTION_NEW_DAY = "com.haracalendar.app.action.WIDGET_NEW_DAY"
    private const val NEW_DAY_REQUEST_CODE = 900_001
    private const val NEW_DAY_WINDOW_MILLIS = 10 * 60_000L // shortest window Android 12+ honours

    private val providers = listOf(
        WidgetSmallProvider::class.java,
        WidgetMediumProvider::class.java,
        WidgetLargeProvider::class.java,
        WidgetMonthlyCalendarProvider::class.java,
        WidgetAgendaProvider::class.java,
        WidgetCountdownProvider::class.java
    )

    fun refreshAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        providers.forEach { cls ->
            val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isEmpty()) return@forEach
            context.sendBroadcast(
                Intent(context, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
            )
            if (cls == WidgetLargeProvider::class.java) {
                mgr.notifyAppWidgetViewDataChanged(ids, R.id.widget_large_events_list)
            } else if (cls == WidgetAgendaProvider::class.java) {
                mgr.notifyAppWidgetViewDataChanged(ids, R.id.widget_agenda_list)
            }
        }
    }

    /** Arms one refresh for the next local midnight. Called on every widget update, so it re-arms itself. */
    fun scheduleNextMidnight(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val midnight = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 1)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val pi = PendingIntent.getBroadcast(
            context,
            NEW_DAY_REQUEST_CODE,
            Intent(context, WidgetDateReceiver::class.java).setAction(ACTION_NEW_DAY),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Non-wakeup: nobody sees the widgets while the device sleeps, and it fires on wake
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExact(AlarmManager.RTC, midnight, pi)
        } else {
            alarmManager.setWindow(AlarmManager.RTC, midnight, NEW_DAY_WINDOW_MILLIS, pi)
        }
    }
}

class WidgetDateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            WidgetRefresher.ACTION_NEW_DAY,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> WidgetRefresher.refreshAll(context)
        }
    }
}
