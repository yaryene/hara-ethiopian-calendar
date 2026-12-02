package com.haracalendar.core

import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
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
}
