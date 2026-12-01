package com.habeshacalendar.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.habeshacalendar.MainActivity
import com.habeshacalendar.app.R
import com.habeshacalendar.core.CalendarCore
import com.habeshacalendar.model.UserEvent
import com.habeshacalendar.platform.AndroidEventRepository
import com.habeshacalendar.platform.AndroidReminderScheduler
import com.habeshacalendar.platform.AndroidSettingsRepository
import com.habeshacalendar.platform.currentLocalGcDate

private fun launchAppPendingIntent(context: Context, openEvents: Boolean = false, reqCode: Int = 100): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(MainActivity.EXTRA_OPEN_EVENTS, openEvents)
    }
    return PendingIntent.getActivity(
        context,
        reqCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

private fun recoverPendingAlarms(context: Context) {
    val events = AndroidEventRepository(context).getAllEvents()
    AndroidReminderScheduler(context).rescheduleAllPending(events)
}

class WidgetSmallProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        recoverPendingAlarms(context)
        val useGeez = AndroidSettingsRepository(context).loadSettings().useGeezInWidget
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)
        val todayJdn = CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year)
        val weekLabels = listOf(
            R.id.ws_day_0, R.id.ws_day_1, R.id.ws_day_2, R.id.ws_day_3,
            R.id.ws_day_4, R.id.ws_day_5, R.id.ws_day_6
        )

        // Saturday-first 7-day rolling strip (matches docs/02 & 03)
        val wdMon0 = CalendarCore.weekdayMon0FromJdn(todayJdn) // 0=Mon..6=Sun
        val offsetFromSat = (wdMon0 + 2) % 7 // Sat=0, Sun=1, Mon=2..Fri=6
        val satShort = listOf("ቅ", "እ", "ሰ", "ማ", "ረ", "ሐ", "ዓ")

        for (widgetId in appWidgetIds) {
            val rv = RemoteViews(context.packageName, R.layout.widget_small)
            val etMonth = CalendarCore.ET_MONTHS_AMHARIC[todayEt.month0]
            val etYearText = if (useGeez) CalendarCore.formatGeezYear(todayEt.year) else todayEt.year.toString()
            rv.setTextViewText(
                R.id.widget_small_header,
                "$etMonth $etYearText | ${CalendarCore.GC_MONTHS_SHORT[todayGc.month1 - 1]} ${todayGc.day}, ${todayGc.year}"
            )
            for (i in 0 until 7) {
                val dJdn = todayJdn - offsetFromSat + i
                val dEt = CalendarCore.jdnToEt(dJdn)
                val dayText = if (useGeez) CalendarCore.formatGeezDay(dEt.day) else dEt.day.toString()
                rv.setTextViewText(weekLabels[i], "${satShort[i]}\n$dayText")
                if (i == offsetFromSat) {
                    rv.setInt(weekLabels[i], "setBackgroundResource", R.drawable.widget_today_ring)
                    rv.setTextColor(weekLabels[i], 0xFFF9A114.toInt())
                } else {
                    rv.setInt(weekLabels[i], "setBackgroundResource", 0)
                    rv.setTextColor(weekLabels[i], if (i == 1) 0xFFF9A114.toInt() else 0xFFCCCCCC.toInt())
                }
            }
            rv.setOnClickPendingIntent(R.id.widget_small_root, launchAppPendingIntent(context, false, 201))
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }
}

class WidgetMediumProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        recoverPendingAlarms(context)
        val useGeez = AndroidSettingsRepository(context).loadSettings().useGeezInWidget
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)
        val etWd = CalendarCore.ET_WEEKDAYS_LONG[CalendarCore.weekdayMon0(todayEt)]
        val gcWd = CalendarCore.GC_WEEKDAYS_LONG[CalendarCore.weekdayMon0(todayGc)]

        for (widgetId in appWidgetIds) {
            val rv = RemoteViews(context.packageName, R.layout.widget_medium)
            rv.setTextViewText(R.id.wm_et_month, CalendarCore.ET_MONTHS_AMHARIC[todayEt.month0])
            rv.setTextViewText(
                R.id.wm_et_day,
                if (useGeez) CalendarCore.formatGeezDay(todayEt.day) else todayEt.day.toString()
            )
            val etYearText = if (useGeez) CalendarCore.formatGeezYear(todayEt.year) else todayEt.year.toString()
            rv.setTextViewText(R.id.wm_et_year, "$etYearText • $etWd")

            rv.setTextViewText(R.id.wm_gc_month, CalendarCore.GC_MONTHS_LONG[todayGc.month1 - 1])
            rv.setTextViewText(R.id.wm_gc_day, todayGc.day.toString())
            rv.setTextViewText(R.id.wm_gc_year, "${todayGc.year} • $gcWd")

            rv.setOnClickPendingIntent(R.id.widget_medium_root, launchAppPendingIntent(context, false, 202))
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }
}

class WidgetLargeProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        recoverPendingAlarms(context)
        val useGeez = AndroidSettingsRepository(context).loadSettings().useGeezInWidget
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)

        for (widgetId in appWidgetIds) {
            val rv = RemoteViews(context.packageName, R.layout.widget_large)
            val etDayStr = if (useGeez) CalendarCore.formatGeezDay(todayEt.day) else todayEt.day.toString()
            val etYearStr = if (useGeez) CalendarCore.formatGeezYear(todayEt.year) else todayEt.year.toString()
            rv.setTextViewText(
                R.id.widget_large_header,
                "${CalendarCore.ET_MONTHS_AMHARIC[todayEt.month0]} $etDayStr, $etYearStr | ${CalendarCore.GC_MONTHS_SHORT[todayGc.month1 - 1]} ${todayGc.day}"
            )

            val svcIntent = Intent(context, WidgetLargeService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
            rv.setRemoteAdapter(R.id.widget_large_events_list, svcIntent)
            rv.setEmptyView(R.id.widget_large_events_list, R.id.widget_large_empty)

            rv.setOnClickPendingIntent(R.id.widget_large_header, launchAppPendingIntent(context, false, 203))
            rv.setOnClickPendingIntent(R.id.widget_large_add_btn, launchAppPendingIntent(context, true, 204))
            rv.setOnClickPendingIntent(R.id.widget_large_empty, launchAppPendingIntent(context, true, 205))
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }
}

class WidgetLargeService : android.widget.RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return WidgetLargeListFactory(applicationContext)
    }
}

private class WidgetLargeListFactory(private val context: Context) : android.widget.RemoteViewsService.RemoteViewsFactory {
    private var events: List<UserEvent> = emptyList()

    override fun onCreate() {}

    override fun onDataSetChanged() {
        events = AndroidEventRepository(context).getAllEvents()
    }

    override fun onDestroy() {}

    override fun getCount(): Int = events.size

    override fun getViewAt(position: Int): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_large_event_item)
        val ev = events.getOrNull(position) ?: return rv
        val minStr = ev.minute.toString().padStart(2, '0')
        val placeStr = if (ev.place.isNotBlank()) " • ${ev.place}" else ""
        rv.setTextViewText(R.id.widget_event_title, ev.name)
        rv.setTextViewText(
            R.id.widget_event_subtitle,
            "${CalendarCore.ET_MONTHS_AMHARIC[ev.month0]} ${ev.day}, ${ev.year} • ${ev.hour}:$minStr ${ev.magnitude.amharicLabel}$placeStr"
        )
        return rv
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = events.getOrNull(position)?.id ?: position.toLong()
    override fun hasStableIds(): Boolean = true
}
