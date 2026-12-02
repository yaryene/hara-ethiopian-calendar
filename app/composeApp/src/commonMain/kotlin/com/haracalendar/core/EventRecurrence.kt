package com.haracalendar.core

import com.haracalendar.model.EtDate
import com.haracalendar.model.EventRepeat
import com.haracalendar.model.UserEvent

/** Single source of truth for which dates a personal event falls on. */
object EventRecurrence {

    /** JDN of the event's stored (first) date. */
    fun startJdn(event: UserEvent): Int =
        CalendarCore.etToJdn(event.day, event.month0, event.year)

    fun occursOn(event: UserEvent, date: EtDate): Boolean = when (event.repeat) {
        EventRepeat.NONE ->
            event.month0 == date.month0 && event.day == date.day &&
                (!event.notifyThisYearOnly || event.year == date.year)
        EventRepeat.DAILY, EventRepeat.WEEKLY -> {
            val elapsed = CalendarCore.etToJdn(date.day, date.month0, date.year) - startJdn(event)
            elapsed >= 0 && elapsed % event.repeat.periodDays == 0
        }
    }

    /** First occurrence of a daily/weekly event on or after [fromJdn]. */
    fun nextRepeatJdn(event: UserEvent, fromJdn: Int): Int {
        val start = startJdn(event)
        val period = event.repeat.periodDays
        if (period <= 0 || fromJdn <= start) return start
        val periods = (fromJdn - start + period - 1) / period
        return start + periods * period
    }

    /** Date to show in lists: the next occurrence for daily/weekly events, otherwise the stored date. */
    fun displayDate(event: UserEvent, today: EtDate): EtDate =
        if (event.repeat == EventRepeat.NONE) {
            EtDate(event.day, event.month0, event.year)
        } else {
            CalendarCore.jdnToEt(
                nextRepeatJdn(event, CalendarCore.etToJdn(today.day, today.month0, today.year))
            )
        }
}
