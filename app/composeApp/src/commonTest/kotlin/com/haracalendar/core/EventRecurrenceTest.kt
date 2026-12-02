package com.haracalendar.core

import com.haracalendar.model.EtDate
import com.haracalendar.model.EventRepeat
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.UserEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EventRecurrenceTest {
    // Monday Dec 7, 2026 = Hidar 28, 2019 EC
    private fun event(repeat: EventRepeat, thisYearOnly: Boolean = true) = UserEvent(
        name = "e", place = "", year = 2019, month0 = 2, day = 28, hour = 3, minute = 0,
        magnitude = TimeMagnitude.MORNING, notifyMe = true, notifyThisYearOnly = thisYearOnly, repeat = repeat
    )
    private val start = CalendarCore.etToJdn(28, 2, 2019)
    private fun on(offset: Int) = CalendarCore.jdnToEt(start + offset)

    @Test
    fun weeklyFallsOnEverySeventhDayFromItsStart() {
        val ev = event(EventRepeat.WEEKLY)
        // 280 days crosses Pagume 6 into Ethiopian year 2020
        listOf(0, 7, 280, 364).forEach { assertTrue(EventRecurrence.occursOn(ev, on(it)), "$it") }
        listOf(-7, 1, 6, 283).forEach { assertFalse(EventRecurrence.occursOn(ev, on(it)), "$it") }
        assertEquals(start, EventRecurrence.nextRepeatJdn(ev, start - 5))
        assertEquals(start, EventRecurrence.nextRepeatJdn(ev, start))
        assertEquals(start + 7, EventRecurrence.nextRepeatJdn(ev, start + 1))
    }

    @Test
    fun dailyOneTimeAndYearly() {
        assertTrue(EventRecurrence.occursOn(event(EventRepeat.DAILY), on(1)))
        assertFalse(EventRecurrence.occursOn(event(EventRepeat.DAILY), on(-1)))
        val nextYear = EtDate(28, 2, 2020)
        assertFalse(EventRecurrence.occursOn(event(EventRepeat.NONE), nextYear))
        assertTrue(EventRecurrence.occursOn(event(EventRepeat.NONE, thisYearOnly = false), nextYear))
    }
}
