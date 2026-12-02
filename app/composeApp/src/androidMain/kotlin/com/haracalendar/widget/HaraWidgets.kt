package com.haracalendar.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.haracalendar.MainActivity
import com.haracalendar.app.R
import com.haracalendar.core.AgendaItem
import com.haracalendar.core.CalendarCore
import com.haracalendar.core.EventRecurrence
import com.haracalendar.core.ProductivityCore
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.AppThemeMode
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.model.UserEvent
import com.haracalendar.platform.AndroidEventRepository
import com.haracalendar.platform.AndroidProductivityRepository
import com.haracalendar.platform.AndroidReminderScheduler
import com.haracalendar.platform.AndroidSettingsRepository
import com.haracalendar.platform.currentLocalGcDate
import com.haracalendar.theme.resolvedThemeArgb

private data class WidgetPalette(
    val bgResId: Int,
    val primaryText: Int,
    val secondaryText: Int,
    val mutedText: Int,
    val overflowText: Int,
    val accentColor: Int,
    val secondaryAccent: Int
)

private fun resolveWidgetPalette(context: Context, settings: AppSettings): WidgetPalette {
    val isSysDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val useDark = when (settings.themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSysDark
    }
    val (primaryArgb, accentArgb) = settings.resolvedThemeArgb()
    val accentInt = accentArgb.toInt()
    val primaryInt = primaryArgb.toInt()
    return if (useDark) {
        WidgetPalette(
            bgResId = R.drawable.widget_bg_dark,
            primaryText = 0xFFFCF9F2.toInt(),
            secondaryText = 0xFFD5DCE6.toInt(),
            mutedText = 0xFF96A5B8.toInt(),
            overflowText = 0xFF55657A.toInt(),
            accentColor = accentInt,
            secondaryAccent = 0xFF47C5DF.toInt()
        )
    } else {
        WidgetPalette(
            bgResId = R.drawable.widget_bg_light,
            primaryText = 0xFF161E29.toInt(),
            secondaryText = 0xFF4B586B.toInt(),
            mutedText = 0xFF748194.toInt(),
            overflowText = 0xFFB5AC9B.toInt(),
            accentColor = primaryInt,
            secondaryAccent = 0xFF145E78.toInt()
        )
    }
}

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
    val prodRepo = AndroidProductivityRepository(context)
    val scheduler = AndroidReminderScheduler(context)
    scheduler.rescheduleAllPending(events)
    scheduler.rescheduleAllBirthdays(prodRepo.getBirthdays())
    scheduler.rescheduleAllAnniversaries(prodRepo.getAnniversaries())
}

class WidgetSmallProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRefresher.scheduleNextMidnight(context)
        recoverPendingAlarms(context)
        val settings = AndroidSettingsRepository(context).loadSettings()
        val palette = resolveWidgetPalette(context, settings)
        val useGeez = settings.useGeezInWidget
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)
        val todayJdn = CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year)
        val weekLabels = listOf(
            R.id.ws_day_0, R.id.ws_day_1, R.id.ws_day_2, R.id.ws_day_3,
            R.id.ws_day_4, R.id.ws_day_5, R.id.ws_day_6
        )

        val wdMon0 = CalendarCore.weekdayMon0FromJdn(todayJdn)
        val offsetFromSat = (wdMon0 + 2) % 7
        val satShort = listOf("ቅ", "እ", "ሰ", "ማ", "ረ", "ሐ", "ዓ")

        for (widgetId in appWidgetIds) {
            val rv = RemoteViews(context.packageName, R.layout.widget_small)
            rv.setInt(R.id.widget_small_root, "setBackgroundResource", palette.bgResId)
            val etMonth = CalendarCore.etMonthName(todayEt.month0, settings.language)
            val etYearText = if (useGeez) CalendarCore.formatGeezYear(todayEt.year) else todayEt.year.toString()
            rv.setTextViewText(
                R.id.widget_small_header,
                "$etMonth $etYearText | ${CalendarCore.GC_MONTHS_SHORT[todayGc.month1 - 1]} ${todayGc.day}, ${todayGc.year}"
            )
            rv.setTextColor(R.id.widget_small_header, palette.accentColor)
            for (i in 0 until 7) {
                val dJdn = todayJdn - offsetFromSat + i
                val dEt = CalendarCore.jdnToEt(dJdn)
                val dayText = if (useGeez) CalendarCore.formatGeezDay(dEt.day) else dEt.day.toString()
                rv.setTextViewText(weekLabels[i], "${satShort[i]}\n$dayText")
                if (i == offsetFromSat) {
                    rv.setInt(weekLabels[i], "setBackgroundResource", R.drawable.widget_today_ring)
                    rv.setTextColor(weekLabels[i], palette.accentColor)
                } else {
                    rv.setInt(weekLabels[i], "setBackgroundResource", 0)
                    rv.setTextColor(weekLabels[i], if (i == 1) palette.accentColor else palette.secondaryText)
                }
            }
            rv.setOnClickPendingIntent(R.id.widget_small_root, launchAppPendingIntent(context, false, 201))
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }
}

class WidgetMediumProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRefresher.scheduleNextMidnight(context)
        recoverPendingAlarms(context)
        val settings = AndroidSettingsRepository(context).loadSettings()
        val palette = resolveWidgetPalette(context, settings)
        val useGeez = settings.useGeezInWidget
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)
        val etWd = CalendarCore.ET_WEEKDAYS_LONG[CalendarCore.weekdayMon0(todayEt)]
        val gcWd = CalendarCore.GC_WEEKDAYS_LONG[CalendarCore.weekdayMon0(todayGc)]

        for (widgetId in appWidgetIds) {
            val rv = RemoteViews(context.packageName, R.layout.widget_medium)
            rv.setInt(R.id.widget_medium_root, "setBackgroundResource", palette.bgResId)
            rv.setTextViewText(R.id.wm_et_month, CalendarCore.etMonthName(todayEt.month0, settings.language))
            rv.setTextViewText(
                R.id.wm_et_day,
                if (useGeez) CalendarCore.formatGeezDay(todayEt.day) else todayEt.day.toString()
            )
            rv.setTextColor(R.id.wm_et_day, palette.accentColor)
            val etYearText = if (useGeez) CalendarCore.formatGeezYear(todayEt.year) else todayEt.year.toString()
            rv.setTextViewText(R.id.wm_et_year, "$etYearText • $etWd")
            rv.setTextColor(R.id.wm_et_year, palette.secondaryText)

            rv.setTextViewText(R.id.wm_gc_month, CalendarCore.GC_MONTHS_LONG[todayGc.month1 - 1])
            rv.setTextViewText(R.id.wm_gc_day, todayGc.day.toString())
            rv.setTextViewText(R.id.wm_gc_year, "${todayGc.year} • $gcWd")
            rv.setTextColor(R.id.wm_gc_day, palette.primaryText)
            rv.setTextColor(R.id.wm_gc_year, palette.secondaryText)

            rv.setOnClickPendingIntent(R.id.widget_medium_root, launchAppPendingIntent(context, false, 202))
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }
}

class WidgetLargeProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRefresher.scheduleNextMidnight(context)
        recoverPendingAlarms(context)
        val settings = AndroidSettingsRepository(context).loadSettings()
        val palette = resolveWidgetPalette(context, settings)
        val useGeez = settings.useGeezInWidget
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)

        for (widgetId in appWidgetIds) {
            val rv = RemoteViews(context.packageName, R.layout.widget_large)
            rv.setInt(R.id.widget_large_root, "setBackgroundResource", palette.bgResId)
            val etDayStr = if (useGeez) CalendarCore.formatGeezDay(todayEt.day) else todayEt.day.toString()
            val etYearStr = if (useGeez) CalendarCore.formatGeezYear(todayEt.year) else todayEt.year.toString()
            rv.setTextViewText(
                R.id.widget_large_header,
                "${CalendarCore.etMonthName(todayEt.month0, settings.language)} $etDayStr, $etYearStr | ${CalendarCore.GC_MONTHS_SHORT[todayGc.month1 - 1]} ${todayGc.day}"
            )
            rv.setTextColor(R.id.widget_large_header, palette.accentColor)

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

class WidgetLargeService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return WidgetLargeListFactory(applicationContext)
    }
}

private class WidgetLargeListFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {
    private var events: List<UserEvent> = emptyList()
    private var palette: WidgetPalette? = null
    private var todayEt: EtDate = CalendarCore.gcToEc(currentLocalGcDate())

    override fun onCreate() {}

    override fun onDataSetChanged() {
        todayEt = CalendarCore.gcToEc(currentLocalGcDate())
        events = AndroidEventRepository(context).getAllEvents()
        val settings = AndroidSettingsRepository(context).loadSettings()
        palette = resolveWidgetPalette(context, settings)
    }

    override fun onDestroy() {}

    override fun getCount(): Int = events.size

    override fun getViewAt(position: Int): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_large_event_item)
        val ev = events.getOrNull(position) ?: return rv
        val date = EventRecurrence.displayDate(ev, todayEt)
        val p = palette
        val minStr = ev.minute.toString().padStart(2, '0')
        val placeStr = if (ev.place.isNotBlank()) " • ${ev.place}" else ""
        rv.setTextViewText(R.id.widget_event_title, ev.name)
        rv.setTextViewText(
            R.id.widget_event_subtitle,
            "${CalendarCore.ET_MONTHS_AMHARIC[date.month0]} ${date.day}, ${date.year} • ${ev.hour}:$minStr ${ev.magnitude.amharicLabel}$placeStr"
        )
        if (p != null) {
            rv.setTextColor(R.id.widget_event_title, p.primaryText)
            rv.setTextColor(R.id.widget_event_subtitle, p.accentColor)
        }
        return rv
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = events.getOrNull(position)?.id ?: position.toLong()
    override fun hasStableIds(): Boolean = true
}

/**
 * Full 6×7 Monthly Calendar Home Widget (Ethiopian or Gregorian mode matching app settings).
 */
class WidgetMonthlyCalendarProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRefresher.scheduleNextMidnight(context)
        recoverPendingAlarms(context)
        val settings = AndroidSettingsRepository(context).loadSettings()
        val palette = resolveWidgetPalette(context, settings)
        val events = AndroidEventRepository(context).getAllEvents()
        val prodRepo = AndroidProductivityRepository(context)
        val birthdays = prodRepo.getBirthdays()
        val anniversaries = prodRepo.getAnniversaries()
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)
        val isEt = settings.calendarSystem == CalendarSystem.ETHIOPIAN
        val useGeez = settings.useGeezInWidget

        val cells = if (isEt) {
            CalendarCore.buildMonthGrid(
                todayEt.month0,
                todayEt.year,
                todayEt,
                events,
                birthdays = birthdays,
                anniversaries = anniversaries
            )
        } else {
            CalendarCore.buildGregorianMonthGrid(
                todayGc.month1,
                todayGc.year,
                todayGc,
                events,
                birthdays = birthdays,
                anniversaries = anniversaries
            )
        }

        val weekdayIds = listOf(
            R.id.wm_wd_0, R.id.wm_wd_1, R.id.wm_wd_2, R.id.wm_wd_3,
            R.id.wm_wd_4, R.id.wm_wd_5, R.id.wm_wd_6
        )
        val cellIds = listOf(
            R.id.wmc_0, R.id.wmc_1, R.id.wmc_2, R.id.wmc_3, R.id.wmc_4, R.id.wmc_5, R.id.wmc_6,
            R.id.wmc_7, R.id.wmc_8, R.id.wmc_9, R.id.wmc_10, R.id.wmc_11, R.id.wmc_12, R.id.wmc_13,
            R.id.wmc_14, R.id.wmc_15, R.id.wmc_16, R.id.wmc_17, R.id.wmc_18, R.id.wmc_19, R.id.wmc_20,
            R.id.wmc_21, R.id.wmc_22, R.id.wmc_23, R.id.wmc_24, R.id.wmc_25, R.id.wmc_26, R.id.wmc_27,
            R.id.wmc_28, R.id.wmc_29, R.id.wmc_30, R.id.wmc_31, R.id.wmc_32, R.id.wmc_33, R.id.wmc_34,
            R.id.wmc_35, R.id.wmc_36, R.id.wmc_37, R.id.wmc_38, R.id.wmc_39, R.id.wmc_40, R.id.wmc_41
        )

        val monthTitle = if (isEt) {
            val m = CalendarCore.etMonthName(todayEt.month0, settings.language)
            val y = if (useGeez) CalendarCore.formatGeezYear(todayEt.year) else todayEt.year.toString()
            "$m $y"
        } else {
            "${CalendarCore.GC_MONTHS_LONG[todayGc.month1 - 1]} ${todayGc.year}"
        }
        val activeCells = cells.filter { it.isCurrentMonth }
        val first = activeCells.firstOrNull()
        val last = activeCells.lastOrNull()
        val subtitle = if (first == null || last == null) {
            ""
        } else if (isEt) {
            val g1 = CalendarCore.GC_MONTHS_SHORT[first.gcDate.month1 - 1]
            val g2 = CalendarCore.GC_MONTHS_SHORT[last.gcDate.month1 - 1]
            if (g1 == g2) "$g1 ${first.gcDate.year}" else "$g1 – $g2 ${last.gcDate.year}"
        } else {
            val e1 = CalendarCore.etMonthName(first.etDate.month0, settings.language)
            val e2 = CalendarCore.etMonthName(last.etDate.month0, settings.language)
            if (e1 == e2) "$e1 ${first.etDate.year}" else "$e1 – $e2 ${last.etDate.year}"
        }
        val todayPill = if (settings.language == AppLanguage.AMHARIC) {
            "ዛሬ ${CalendarCore.formatGeezDay(todayEt.day)}"
        } else {
            "Today ${todayGc.day}"
        }

        for (widgetId in appWidgetIds) {
            val rv = RemoteViews(context.packageName, R.layout.widget_monthly)
            rv.setInt(R.id.widget_monthly_root, "setBackgroundResource", palette.bgResId)
            rv.setTextViewText(R.id.widget_monthly_title, monthTitle)
            rv.setTextColor(R.id.widget_monthly_title, palette.accentColor)
            rv.setTextViewText(R.id.widget_monthly_subtitle, subtitle)
            rv.setTextColor(R.id.widget_monthly_subtitle, palette.secondaryText)
            rv.setTextViewText(R.id.widget_monthly_today_pill, todayPill)
            rv.setTextColor(R.id.widget_monthly_today_pill, palette.accentColor)

            for (col in 0 until 7) {
                val wdLabel = if (settings.language == AppLanguage.AMHARIC) {
                    CalendarCore.ET_WEEKDAYS_SHORT[col]
                } else {
                    CalendarCore.GC_WEEKDAYS_SHORT[col]
                }
                rv.setTextViewText(weekdayIds[col], wdLabel)
                rv.setTextColor(weekdayIds[col], if (col == 6) palette.accentColor else palette.mutedText)
            }

            for (i in 0 until 42) {
                val cell = cells.getOrNull(i) ?: continue
                val etDay = if (useGeez) CalendarCore.formatGeezDay(cell.etDate.day) else cell.etDate.day.toString()
                val gcDay = cell.gcDate.day.toString()
                val primary = if (isEt) etDay else gcDay
                val dot = if ((cell.hasUserEvent || cell.hasBirthday || cell.hasAnniversary) && cell.isCurrentMonth) "•" else ""
                val secondary = if (isEt) "$gcDay$dot" else "$etDay$dot"
                rv.setTextViewText(cellIds[i], "$primary\n$secondary")

                if (cell.isToday) {
                    rv.setInt(cellIds[i], "setBackgroundResource", R.drawable.widget_today_ring)
                    rv.setTextColor(cellIds[i], palette.accentColor)
                } else {
                    rv.setInt(cellIds[i], "setBackgroundResource", 0)
                    val color = when {
                        !cell.isCurrentMonth -> palette.overflowText
                        cell.holidayTitles.isNotEmpty() || cell.isSunday -> palette.accentColor
                        else -> palette.primaryText
                    }
                    rv.setTextColor(cellIds[i], color)
                }
            }

            rv.setOnClickPendingIntent(R.id.widget_monthly_root, launchAppPendingIntent(context, false, 206))
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }
}

/**
 * Today's Agenda Widget combining National Holidays, Planner Blocks, Personal Events,
 * Pending To-Dos due today/overdue, and Daily Habit Check-in Status.
 */
class WidgetAgendaProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRefresher.scheduleNextMidnight(context)
        recoverPendingAlarms(context)
        val settings = AndroidSettingsRepository(context).loadSettings()
        val palette = resolveWidgetPalette(context, settings)
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)
        val todayJdn = CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year)

        val events = AndroidEventRepository(context).getAllEvents()
        val prodRepo = AndroidProductivityRepository(context)
        val agenda = ProductivityCore.buildTodayAgenda(
            todayEt = todayEt,
            events = events,
            todos = prodRepo.getTodos(),
            blocks = prodRepo.getPlannerBlocks(todayJdn),
            habits = prodRepo.getHabits(),
            language = settings.language,
            useGeez = settings.useGeezInWidget,
            birthdays = prodRepo.getBirthdays(),
            anniversaries = prodRepo.getAnniversaries()
        )

        val headerTitle = if (settings.language == AppLanguage.AMHARIC) "የዛሬ መርሐግብር" else "Today's Agenda"
        val dateSub = if (settings.calendarSystem == CalendarSystem.ETHIOPIAN) {
            CalendarCore.formatEtLocalized(todayEt, settings.language, settings.useGeezInWidget)
        } else {
            CalendarCore.formatGcLocalized(todayGc, settings.language)
        }
        val emptyText = if (settings.language == AppLanguage.AMHARIC) {
            "ለዛሬ የተያዘ ቀጠሮ ወይም ተግባር የለም"
        } else {
            "No scheduled events or tasks for today"
        }

        for (widgetId in appWidgetIds) {
            val rv = RemoteViews(context.packageName, R.layout.widget_agenda)
            rv.setInt(R.id.widget_agenda_root, "setBackgroundResource", palette.bgResId)
            rv.setTextViewText(R.id.widget_agenda_title, headerTitle)
            rv.setTextColor(R.id.widget_agenda_title, palette.accentColor)
            rv.setTextViewText(R.id.widget_agenda_date, dateSub)
            rv.setTextColor(R.id.widget_agenda_date, palette.secondaryText)
            rv.setTextViewText(R.id.widget_agenda_count, agenda.size.toString())
            rv.setTextColor(R.id.widget_agenda_count, palette.secondaryAccent)
            rv.setTextViewText(R.id.widget_agenda_empty, emptyText)
            rv.setTextColor(R.id.widget_agenda_empty, palette.mutedText)

            val svcIntent = Intent(context, WidgetAgendaService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
            rv.setRemoteAdapter(R.id.widget_agenda_list, svcIntent)
            rv.setEmptyView(R.id.widget_agenda_list, R.id.widget_agenda_empty)
            rv.setOnClickPendingIntent(R.id.widget_agenda_root, launchAppPendingIntent(context, false, 207))
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }
}

class WidgetAgendaService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return WidgetAgendaFactory(applicationContext)
    }
}

private class WidgetAgendaFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {
    private var items: List<AgendaItem> = emptyList()
    private var palette: WidgetPalette? = null

    override fun onCreate() {}

    override fun onDataSetChanged() {
        val settings = AndroidSettingsRepository(context).loadSettings()
        palette = resolveWidgetPalette(context, settings)
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)
        val todayJdn = CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year)
        val events = AndroidEventRepository(context).getAllEvents()
        val prodRepo = AndroidProductivityRepository(context)
        items = ProductivityCore.buildTodayAgenda(
            todayEt = todayEt,
            events = events,
            todos = prodRepo.getTodos(),
            blocks = prodRepo.getPlannerBlocks(todayJdn),
            habits = prodRepo.getHabits(),
            language = settings.language,
            useGeez = settings.useGeezInWidget,
            birthdays = prodRepo.getBirthdays(),
            anniversaries = prodRepo.getAnniversaries()
        )
    }

    override fun onDestroy() {}
    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_large_event_item)
        val row = items.getOrNull(position) ?: return rv
        val p = palette
        rv.setTextViewText(R.id.widget_event_title, row.title)
        rv.setTextViewText(R.id.widget_event_subtitle, row.subtitle)
        if (p != null) {
            rv.setTextColor(R.id.widget_event_title, p.primaryText)
            rv.setTextColor(R.id.widget_event_subtitle, p.accentColor)
        }
        return rv
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = false
}

/**
 * Holiday, Event & Task Countdown Home Widget showing the closest upcoming milestone
 * and next 2 upcoming dates.
 */
class WidgetCountdownProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetRefresher.scheduleNextMidnight(context)
        recoverPendingAlarms(context)
        val settings = AndroidSettingsRepository(context).loadSettings()
        val palette = resolveWidgetPalette(context, settings)
        val todayGc = currentLocalGcDate()
        val todayEt = CalendarCore.gcToEc(todayGc)
        val events = AndroidEventRepository(context).getAllEvents()
        val prodRepo = AndroidProductivityRepository(context)
        val todos = prodRepo.getTodos()

        val upcoming = ProductivityCore.buildUpcomingCountdowns(
            todayEt = todayEt,
            events = events,
            todos = todos,
            language = settings.language,
            limit = 3,
            birthdays = prodRepo.getBirthdays(),
            anniversaries = prodRepo.getAnniversaries()
        )
        val primary = upcoming.firstOrNull()
        val headerLabel = if (settings.language == AppLanguage.AMHARIC) "ቀጣይ በዓል / ዕቅድ" else "UPCOMING COUNTDOWN"

        for (widgetId in appWidgetIds) {
            val rv = RemoteViews(context.packageName, R.layout.widget_countdown)
            rv.setInt(R.id.widget_countdown_root, "setBackgroundResource", palette.bgResId)
            rv.setTextViewText(R.id.widget_cd_label, headerLabel)
            rv.setTextColor(R.id.widget_cd_label, palette.mutedText)

            if (primary != null) {
                val daysText = if (primary.daysRemaining == 0) {
                    if (settings.language == AppLanguage.AMHARIC) "ዛሬ" else "0"
                } else {
                    primary.daysRemaining.toString()
                }
                val unitText = when {
                    primary.daysRemaining == 0 -> if (settings.language == AppLanguage.AMHARIC) "ዛሬ ነው!" else "TODAY!"
                    primary.daysRemaining == 1 -> if (settings.language == AppLanguage.AMHARIC) "ቀን ቀረው" else "DAY LEFT"
                    settings.language == AppLanguage.AMHARIC -> "ቀናት ቀሩ"
                    else -> "DAYS LEFT"
                }
                val titleText = if (primary.isHoliday) "★ ${primary.title}" else primary.title

                rv.setTextViewText(R.id.widget_cd_days, daysText)
                rv.setTextColor(R.id.widget_cd_days, palette.accentColor)
                rv.setTextViewText(R.id.widget_cd_unit, unitText)
                rv.setTextColor(R.id.widget_cd_unit, palette.secondaryText)
                rv.setTextViewText(R.id.widget_cd_primary_title, titleText)
                rv.setTextColor(R.id.widget_cd_primary_title, palette.primaryText)
                rv.setTextViewText(R.id.widget_cd_primary_date, primary.subtitle)
                rv.setTextColor(R.id.widget_cd_primary_date, palette.accentColor)

                val rest = upcoming.drop(1).joinToString("\n") { item ->
                    val dTag = if (item.daysRemaining == 0) {
                        if (settings.language == AppLanguage.AMHARIC) "ዛሬ" else "Today"
                    } else if (settings.language == AppLanguage.AMHARIC) {
                        "${item.daysRemaining} ቀን"
                    } else {
                        "${item.daysRemaining}d"
                    }
                    "• ${item.title} ($dTag)"
                }
                rv.setTextViewText(R.id.widget_cd_next_two, rest)
                rv.setTextColor(R.id.widget_cd_next_two, palette.secondaryText)
            } else {
                rv.setTextViewText(R.id.widget_cd_days, "—")
                rv.setTextViewText(R.id.widget_cd_unit, "")
                rv.setTextViewText(
                    R.id.widget_cd_primary_title,
                    if (settings.language == AppLanguage.AMHARIC) "ምንም መጪ ቀን የለም" else "No upcoming dates"
                )
                rv.setTextViewText(R.id.widget_cd_primary_date, "")
                rv.setTextViewText(R.id.widget_cd_next_two, "")
            }

            rv.setOnClickPendingIntent(R.id.widget_countdown_root, launchAppPendingIntent(context, false, 208))
            appWidgetManager.updateAppWidget(widgetId, rv)
        }
    }
}
