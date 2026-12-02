package com.haracalendar.core

import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.model.EventRepeat
import com.haracalendar.model.GcDate
import com.haracalendar.model.TimeMagnitude
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NaturalLanguageEventParserTest {

    // Anchor: Tuesday Dec 1, 2026 = Hidar 22, 2019 EC
    private val tuesdayEt = EtDate(22, 2, 2019)

    @Test
    fun tcNlp01_remindMeNextFridayAt3Pm() {
        val parsed = NaturalLanguageEventParser.parse(
            rawInput = "Remind me to call my brother next Friday at 3 PM.",
            todayEt = tuesdayEt,
            activeSystem = CalendarSystem.ETHIOPIAN
        )
        assertNotNull(parsed)
        assertEquals("Call my brother", parsed.title)
        assertEquals(15, parsed.hour24)
        // CalendarCore.to12HourFrom24(15) maps 15:00 to 3 DAY (round-trips via to24Hour(3, DAY) == 15)
        assertEquals(3, parsed.hour12)
        assertEquals(0, parsed.minute)
        assertEquals(TimeMagnitude.DAY, parsed.magnitude)
        // Tuesday Dec 1 -> next week's Friday is Dec 11, 2026 = Tahsas 2, 2019 EC
        assertEquals(GcDate(11, 12, 2026), parsed.gcDate)
        assertEquals(EtDate(2, 3, 2019), parsed.etDate)
        assertTrue(parsed.notifyMe)
        assertTrue(parsed.hasExplicitDate)
        assertTrue(parsed.hasExplicitTime)
    }

    @Test
    fun tcNlp02_tomorrowMorningWithLocation() {
        val parsed = NaturalLanguageEventParser.parse(
            rawInput = "Coffee meeting tomorrow at 9:30 AM at Edna Mall",
            todayEt = tuesdayEt,
            activeSystem = CalendarSystem.ETHIOPIAN
        )
        assertNotNull(parsed)
        assertEquals("Coffee meeting", parsed.title)
        assertEquals("Edna Mall", parsed.place)
        assertEquals(GcDate(2, 12, 2026), parsed.gcDate)
        assertEquals(EtDate(23, 2, 2019), parsed.etDate)
        assertEquals(9, parsed.hour24)
        assertEquals(3, parsed.hour12)
        assertEquals(30, parsed.minute)
        assertEquals(TimeMagnitude.MORNING, parsed.magnitude)
    }

    @Test
    fun tcNlp03_thisWeekWeekdayAndInNDaysAnd24HourClock() {
        val friday = NaturalLanguageEventParser.parse(
            rawInput = "Dentist on Friday at 10am",
            todayEt = tuesdayEt
        )
        assertNotNull(friday)
        assertEquals("Dentist", friday.title)
        assertEquals(GcDate(4, 12, 2026), friday.gcDate)
        assertEquals(4, friday.hour12)
        assertEquals(TimeMagnitude.MORNING, friday.magnitude)

        val in3Days = NaturalLanguageEventParser.parse(
            rawInput = "Project demo in 3 days at 14:45",
            todayEt = tuesdayEt
        )
        assertNotNull(in3Days)
        assertEquals("Project demo", in3Days.title)
        assertEquals(GcDate(4, 12, 2026), in3Days.gcDate)
        assertEquals(14, in3Days.hour24)
        assertEquals(2, in3Days.hour12)
        assertEquals(45, in3Days.minute)
        assertEquals(TimeMagnitude.DAY, in3Days.magnitude)
    }

    @Test
    fun tcNlp04_ethiopianAndGregorianNamedMonthsAndNumericDate() {
        val gcMonth = NaturalLanguageEventParser.parse(
            rawInput = "Holiday trip on Jan 7 at 8:00 AM",
            todayEt = tuesdayEt
        )
        assertNotNull(gcMonth)
        assertEquals(GcDate(7, 1, 2027), gcMonth.gcDate)
        assertEquals(EtDate(29, 3, 2019), gcMonth.etDate)

        val etMonth = NaturalLanguageEventParser.parse(
            rawInput = "Timket celebration Tir 11 at 7am",
            todayEt = tuesdayEt
        )
        assertNotNull(etMonth)
        assertEquals(EtDate(11, 4, 2019), etMonth.etDate)
        assertEquals(1, etMonth.hour12)
        assertEquals(TimeMagnitude.MORNING, etMonth.magnitude)

        val numericDate = NaturalLanguageEventParser.parse(
            rawInput = "Pay rent 29/04/2019 at 5pm",
            todayEt = tuesdayEt,
            activeSystem = CalendarSystem.ETHIOPIAN
        )
        assertNotNull(numericDate)
        assertEquals(EtDate(29, 3, 2019), numericDate.etDate)
        assertEquals(17, numericDate.hour24)
        assertEquals(5, numericDate.hour12)
        assertEquals(TimeMagnitude.DAY, numericDate.magnitude)
    }

    @Test
    fun tcNlp05_amharicPhrasesAndBlankGuard() {
        assertNull(NaturalLanguageEventParser.parse("   ", tuesdayEt))

        val amh = NaturalLanguageEventParser.parse(
            rawInput = "ነገ ጠዋት 3 ሰዓት ስብሰባ",
            todayEt = tuesdayEt
        )
        assertNotNull(amh)
        assertEquals("ስብሰባ", amh.title)
        assertEquals(EtDate(23, 2, 2019), amh.etDate)
        assertEquals(3, amh.hour12)
        assertEquals(TimeMagnitude.MORNING, amh.magnitude)
        assertEquals(9, amh.hour24)
    }

    // Anchor: Wednesday Dec 2, 2026 = Hidar 23, 2019 EC
    private val wednesdayEt = EtDate(23, 2, 2019)

    private fun parse(text: String, system: CalendarSystem = CalendarSystem.ETHIOPIAN) =
        assertNotNull(NaturalLanguageEventParser.parse(text, wednesdayEt, system), text)

    @Test
    fun tcNlp06_relativeOffsets() {
        mapOf(
            "Remind me in three days" to GcDate(5, 12, 2026),
            "Schedule a meeting two weeks from today" to GcDate(16, 12, 2026),
            "Call Abebe in a week" to GcDate(9, 12, 2026),
            "Renew passport in 2 months" to GcDate(2, 2, 2027),
            "Demo next week" to GcDate(9, 12, 2026),
            "Meting with tem tommorow at 9 AM" to GcDate(3, 12, 2026)
        ).forEach { (text, date) ->
            val p = parse(text)
            assertEquals(date, p.gcDate, text)
            assertTrue(p.hasExplicitDate, text)
            assertNull(p.issue, text)
        }
        assertEquals("Meeting", parse("Schedule a meeting two weeks from today").title)
        assertEquals("", parse("Remind me in three days").place)
    }

    @Test
    fun tcNlp07_unresolvableDatesAreFlagged() {
        mapOf(
            "Dinner on February 30 at 7 PM" to ParseIssue.INVALID_DATE,
            "Dinner on 30 February" to ParseIssue.INVALID_DATE,
            "Visit on 31/04/2027" to ParseIssue.INVALID_DATE,
            "Party Meskerem 31" to ParseIssue.INVALID_DATE,
            "Meeting yesterday at 5 PM" to ParseIssue.PAST_DATE,
            "Report 3 days ago" to ParseIssue.PAST_DATE,
            "Trip on 01/12/2026" to ParseIssue.PAST_DATE,
            "Call mom in 3 hours" to ParseIssue.UNCLEAR_DATE,
            "Rent every month on the 1st" to ParseIssue.UNSUPPORTED_REPEAT,
            "Standup every Monday and Friday" to ParseIssue.UNSUPPORTED_REPEAT
        ).forEach { (text, issue) -> assertEquals(issue, parse(text).issue, text) }
        assertTrue(!parse("Buy milk").hasExplicitDate)
    }

    @Test
    fun tcNlp08_numericYearPicksTheMatchingCalendar() {
        CalendarSystem.entries.forEach { system ->
            assertEquals(GcDate(15, 12, 2026), parse("Dentist on 15/12/2026 at 14:30", system).gcDate)
            assertEquals(GcDate(15, 12, 2026), parse("Dentist on 2026-12-15", system).gcDate)
            assertEquals(EtDate(29, 3, 2019), parse("Genna 29/04/2019", system).etDate)
        }
        assertEquals(GcDate(15, 12, 2026), parse("Pay rent on the 15th of December").gcDate)
        assertEquals(GcDate(29, 2, 2028), parse("Leap party February 29").gcDate)
    }

    @Test
    fun tcNlp09_repetition() {
        val monday = parse("Remind me every Monday to exercise")
        assertEquals("Exercise", monday.title)
        assertEquals(EventRepeat.WEEKLY, monday.repeat)
        assertEquals(GcDate(7, 12, 2026), monday.gcDate)
        assertNull(monday.issue)
        assertEquals(EventRepeat.WEEKLY, monday.toUserEvent().repeat)

        assertEquals(GcDate(14, 12, 2026), parse("Gym every Monday starting December 10").gcDate)
        assertEquals("Gym", parse("Gym every Monday starting December 10").title)
        assertEquals(EventRepeat.WEEKLY, parse("በየሰኞው ስብሰባ").repeat)

        val daily = parse("Exercise every day at 6 AM")
        assertEquals("Exercise", daily.title)
        assertEquals(EventRepeat.DAILY, daily.repeat)
        assertEquals(6, daily.hour24)
        assertEquals(20, parse("Pray every night").hour24)

        val yearly = parse("Renew license every year on December 15")
        assertTrue(yearly.repeatsYearly)
        assertTrue(!yearly.toUserEvent().notifyThisYearOnly)

        // A one-off sentence stays one-off
        assertEquals(EventRepeat.NONE, parse("Weekly report on Friday").repeat)
        assertTrue(parse("Meeting on Friday").toUserEvent().notifyThisYearOnly)
    }
}
