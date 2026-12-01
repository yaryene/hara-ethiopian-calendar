package com.haracalendar.core

import com.haracalendar.model.AppLanguage
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.DateParseResult
import com.haracalendar.model.EtDate
import com.haracalendar.model.EthiopianSeason
import com.haracalendar.model.GcDate
import com.haracalendar.model.HolidayCategory
import com.haracalendar.model.HolidayId
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.UserEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CalendarCoreTest {

    @Test
    fun tc01_dec1_2026_mapsTo_hidar_22_2019_tuesday() {
        val gc = GcDate(day = 1, month1 = 12, year = 2026)
        val et = CalendarCore.gcToEc(gc)
        assertEquals(EtDate(day = 22, month0 = 2, year = 2019), et)
        assertEquals(gc, CalendarCore.ecToGc(et))
        assertEquals(1, CalendarCore.weekdayMon0(et))
        assertEquals("ማክሰኞ", CalendarCore.ET_WEEKDAYS_LONG[CalendarCore.weekdayMon0(et)])
        assertEquals("ማክሰኞ፥ ሕዳር 22፥ 2019", CalendarCore.formatEtFull(et))
        assertEquals("Tuesday, December 1, 2026", CalendarCore.formatGcFull(gc))
    }

    @Test
    fun tc02_roundTripAcrossEightConsecutiveEthiopianYears() {
        var totalDaysChecked = 0
        var prevJdn = CalendarCore.etToJdn(1, 0, 2015) - 1
        for (year in 2015..2022) {
            for (month0 in 0..12) {
                val maxDay = CalendarCore.etMonthDays(month0, year)
                for (day in 1..maxDay) {
                    val et = EtDate(day, month0, year)
                    val jdn = CalendarCore.etToJdn(day, month0, year)
                    assertEquals(prevJdn + 1, jdn, "JDN must advance strictly by 1 at $et")
                    prevJdn = jdn
                    val gc = CalendarCore.ecToGc(et)
                    assertEquals(et, CalendarCore.gcToEc(gc), "Round-trip failed for $et <-> $gc")
                    totalDaysChecked++
                }
            }
        }
        assertEquals(2922, totalDaysChecked)
    }

    @Test
    fun tc03_leapYearsAndPagumeAndFeb29Boundaries() {
        assertTrue(CalendarCore.isEtLeapYear(2015))
        assertTrue(CalendarCore.isEtLeapYear(2019))
        assertFalse(CalendarCore.isEtLeapYear(2018))
        assertEquals(6, CalendarCore.etMonthDays(12, 2019))
        assertEquals(5, CalendarCore.etMonthDays(12, 2018))

        // Pagume 6, 2019 -> Sept 11, 2027; Meskerem 1, 2020 -> Sept 12, 2027
        assertEquals(GcDate(11, 9, 2027), CalendarCore.ecToGc(EtDate(6, 12, 2019)))
        assertEquals(GcDate(12, 9, 2027), CalendarCore.ecToGc(EtDate(1, 0, 2020)))
        assertEquals(GcDate(11, 9, 2026), CalendarCore.ecToGc(EtDate(1, 0, 2019)))

        // Gregorian leap day Feb 29, 2024 <-> Yekatit 21, 2016 EC
        val gcLeap = GcDate(29, 2, 2024)
        val etLeap = CalendarCore.gcToEc(gcLeap)
        assertEquals(EtDate(21, 5, 2016), etLeap)
        assertEquals(gcLeap, CalendarCore.ecToGc(etLeap))
        assertEquals(29, CalendarCore.gcMonthDays(2, 2024))
        assertEquals(28, CalendarCore.gcMonthDays(2, 2026))
    }

    @Test
    fun tc04_geezDayAndYearFormatting() {
        assertEquals("፩", CalendarCore.formatGeezDay(1))
        assertEquals("፲፭", CalendarCore.formatGeezDay(15))
        assertEquals("፳፪", CalendarCore.formatGeezDay(22))
        assertEquals("፴", CalendarCore.formatGeezDay(30))
        assertEquals("፳፻፲፱", CalendarCore.formatGeezYear(2019))
        assertEquals("፳፻፳", CalendarCore.formatGeezYear(2020))
        assertEquals("፳፻", CalendarCore.formatGeezYear(2000))
        assertEquals("፲፱፻፺፱", CalendarCore.formatGeezYear(1999))
    }

    @Test
    fun tc05_bahireHasabEasterAndGoodFridayAcrossYears() {
        // 2016 EC -> Good Friday Miazia 25, Easter Miazia 27 (May 5, 2024)
        val (siklet16, fasika16) = CalendarCore.computeEasterAndGoodFriday(2016)
        assertEquals(EtDate(25, 7, 2016), siklet16)
        assertEquals(EtDate(27, 7, 2016), fasika16)

        // 2017 EC -> Good Friday Miazia 10, Easter Miazia 12 (Apr 20, 2025)
        val (siklet17, fasika17) = CalendarCore.computeEasterAndGoodFriday(2017)
        assertEquals(EtDate(10, 7, 2017), siklet17)
        assertEquals(EtDate(12, 7, 2017), fasika17)

        // 2018 EC -> Good Friday Miazia 2, Easter Miazia 4 (Apr 12, 2026)
        val (siklet18, fasika18) = CalendarCore.computeEasterAndGoodFriday(2018)
        assertEquals(EtDate(2, 7, 2018), siklet18)
        assertEquals(EtDate(4, 7, 2018), fasika18)

        // 2019 EC -> Good Friday Miazia 22, Easter Miazia 24 (May 2, 2027)
        val (siklet19, fasika19) = CalendarCore.computeEasterAndGoodFriday(2019)
        assertEquals(EtDate(22, 7, 2019), siklet19)
        assertEquals(EtDate(24, 7, 2019), fasika19)

        listOf(siklet16, siklet17, siklet18, siklet19).forEach {
            assertEquals(4, CalendarCore.weekdayMon0(it), "Good Friday must fall on Friday")
        }
        listOf(fasika16, fasika17, fasika18, fasika19).forEach {
            assertEquals(6, CalendarCore.weekdayMon0(it), "Easter must fall on Sunday")
        }
    }

    @Test
    fun tc06_all12HolidaysIn2019AndHijriOverrides() {
        val holidays2019 = CalendarCore.getHolidaysForYear(2019)
        assertEquals(12, holidays2019.size)
        val byId = holidays2019.associateBy { it.id }

        assertEquals(EtDate(1, 0, 2019), byId[HolidayId.NEW_YEAR]?.etDate)
        assertEquals(EtDate(17, 0, 2019), byId[HolidayId.MESKEL]?.etDate)
        assertEquals(EtDate(29, 3, 2019), byId[HolidayId.GENNA]?.etDate)
        assertEquals(EtDate(11, 4, 2019), byId[HolidayId.TIMKET]?.etDate)
        assertEquals(EtDate(23, 5, 2019), byId[HolidayId.ADWA]?.etDate)
        assertEquals(EtDate(29, 5, 2019), byId[HolidayId.EID_AL_FITR]?.etDate)
        assertEquals(EtDate(22, 7, 2019), byId[HolidayId.SIKLET]?.etDate)
        assertEquals(EtDate(23, 7, 2019), byId[HolidayId.LABOUR_DAY]?.etDate)
        assertEquals(EtDate(24, 7, 2019), byId[HolidayId.FASIKA]?.etDate)
        assertEquals(EtDate(27, 7, 2019), byId[HolidayId.ARBEGNOCH]?.etDate)
        assertEquals(EtDate(9, 8, 2019), byId[HolidayId.EID_AL_ADHA]?.etDate)
        assertEquals(EtDate(9, 11, 2019), byId[HolidayId.MAWLID]?.etDate)
        assertFalse(holidays2019.any { it.englishTitle.contains("Derg") })

        // Historical Hijri overrides
        assertEquals(EtDate(9, 0, 2002), CalendarCore.computeLunarHoliday(2002, "F"))
        assertEquals(EtDate(2, 0, 2009), CalendarCore.computeLunarHoliday(2009, "A"))
        assertEquals(EtDate(5, 0, 2017), CalendarCore.computeLunarHoliday(2017, "M"))
    }

    @Test
    fun tc07_gennaLeapPrecededRule() {
        val genna2019 = CalendarCore.getHolidaysForYear(2019).first { it.id == HolidayId.GENNA }
        val genna2020 = CalendarCore.getHolidaysForYear(2020).first { it.id == HolidayId.GENNA }
        assertEquals(EtDate(29, 3, 2019), genna2019.etDate)
        assertEquals(EtDate(28, 3, 2020), genna2020.etDate)
    }

    @Test
    fun tc08_ethiopian12HourClockConversion() {
        assertEquals(6, CalendarCore.to24Hour(12, TimeMagnitude.MORNING))
        assertEquals(9, CalendarCore.to24Hour(3, TimeMagnitude.MORNING))
        assertEquals(12, CalendarCore.to24Hour(12, TimeMagnitude.DAY))
        assertEquals(14, CalendarCore.to24Hour(8, TimeMagnitude.DAY))
        assertEquals(18, CalendarCore.to24Hour(12, TimeMagnitude.EVENING))
        assertEquals(21, CalendarCore.to24Hour(3, TimeMagnitude.EVENING))
        assertEquals(0, CalendarCore.to24Hour(12, TimeMagnitude.MIDNIGHT))
        assertEquals(3, CalendarCore.to24Hour(9, TimeMagnitude.MIDNIGHT))
    }

    @Test
    fun tc09_monthGrid42CellsAndRecurringVsOneTimeEvents() {
        val today = EtDate(22, 2, 2019)
        val recurringEvent = UserEvent(
            id = 1L, name = "Annual Event", place = "Addis",
            year = 2018, month0 = 2, day = 25,
            hour = 3, minute = 0, magnitude = TimeMagnitude.MORNING,
            notifyMe = true, notifyThisYearOnly = false
        )
        val oneTimePastYearEvent = UserEvent(
            id = 2L, name = "2018 Only", place = "Bole",
            year = 2018, month0 = 2, day = 26,
            hour = 4, minute = 30, magnitude = TimeMagnitude.MORNING,
            notifyMe = false, notifyThisYearOnly = true
        )
        val grid = CalendarCore.buildMonthGrid(
            month0 = 2,
            etYear = 2019,
            todayEt = today,
            userEvents = listOf(recurringEvent, oneTimePastYearEvent)
        )
        assertEquals(42, grid.size)
        val todayCell = grid.first { it.isToday }
        assertEquals(today, todayCell.etDate)
        assertEquals(GcDate(1, 12, 2026), todayCell.gcDate)
        assertTrue(grid.first { it.isCurrentMonth && it.etDate.day == 25 }.hasUserEvent)
        assertFalse(grid.first { it.isCurrentMonth && it.etDate.day == 26 }.hasUserEvent)
        assertEquals(6, grid.count { it.isSunday })
    }

    @Test
    fun tc10_monthShiftAndDurationDeltaCalculator() {
        assertEquals(0 to 2020, CalendarCore.shiftEtMonth(12, 2019, 1))
        assertEquals(12 to 2018, CalendarCore.shiftEtMonth(0, 2019, -1))
        assertEquals(2 to 2019, CalendarCore.shiftEtMonth(2, 2019, 0))

        val a = GcDate(1, 12, 2026)
        assertEquals(Triple(0, 0, 0), CalendarCore.computeDateDelta(a, a))
        val b = GcDate(15, 1, 2029)
        val forward = CalendarCore.computeDateDelta(a, b)
        val reverse = CalendarCore.computeDateDelta(b, a)
        assertEquals(forward, reverse)
        assertEquals(Triple(2, 1, 14), forward)
    }

    @Test
    fun tc11_gregorianMonthGrid42CellsAndHolidaysAndEvents() {
        val todayGc = GcDate(1, 12, 2026) // Hidar 22, 2019 EC (Tuesday)
        val recurringEvent = UserEvent(
            id = 10L, name = "Hidar Recurring", place = "Addis",
            year = 2015, month0 = 2, day = 25,
            hour = 4, minute = 0, magnitude = TimeMagnitude.MORNING,
            notifyMe = true, notifyThisYearOnly = false
        )
        val grid = CalendarCore.buildGregorianMonthGrid(
            month1 = 12,
            gcYear = 2026,
            todayGc = todayGc,
            userEvents = listOf(recurringEvent)
        )
        assertEquals(42, grid.size)
        val todayCell = grid.first { it.isToday }
        assertEquals(todayGc, todayCell.gcDate)
        assertEquals(EtDate(22, 2, 2019), todayCell.etDate)
        assertTrue(todayCell.isCurrentMonth)
        assertEquals(6, grid.count { it.isSunday })

        // Hidar 25, 2019 EC maps to Dec 4, 2026 GC and should show the recurring event
        val eventCell = grid.first { it.isCurrentMonth && it.etDate == EtDate(25, 2, 2019) }
        assertEquals(GcDate(4, 12, 2026), eventCell.gcDate)
        assertTrue(eventCell.hasUserEvent)
    }

    @Test
    fun tc12_gregorianMonthShiftHolidaysAndTotalDays() {
        assertEquals(1 to 2027, CalendarCore.shiftGcMonth(12, 2026, 1))
        assertEquals(12 to 2025, CalendarCore.shiftGcMonth(1, 2026, -1))
        assertEquals(6 to 2026, CalendarCore.shiftGcMonth(6, 2026, 0))

        val jan2026Holidays = CalendarCore.getHolidaysInGcMonth(1, 2026)
        assertTrue(jan2026Holidays.any { it.id == HolidayId.GENNA })
        assertTrue(jan2026Holidays.any { it.id == HolidayId.TIMKET })

        val gcHolidays2026 = CalendarCore.getHolidaysForGcYear(2026)
        assertTrue(gcHolidays2026.size >= 12)

        assertEquals(
            31,
            CalendarCore.totalDaysBetween(GcDate(1, 12, 2026), GcDate(1, 1, 2027))
        )
    }

    @Test
    fun tc13_reverse24HourAndLocalizedFormatting() {
        assertEquals(12 to TimeMagnitude.MORNING, CalendarCore.to12HourFrom24(6))
        assertEquals(3 to TimeMagnitude.MORNING, CalendarCore.to12HourFrom24(9))
        assertEquals(12 to TimeMagnitude.DAY, CalendarCore.to12HourFrom24(12))
        assertEquals(2 to TimeMagnitude.DAY, CalendarCore.to12HourFrom24(14))
        assertEquals(12 to TimeMagnitude.EVENING, CalendarCore.to12HourFrom24(18))
        assertEquals(3 to TimeMagnitude.EVENING, CalendarCore.to12HourFrom24(21))
        assertEquals(12 to TimeMagnitude.MIDNIGHT, CalendarCore.to12HourFrom24(0))
        assertEquals(3 to TimeMagnitude.MIDNIGHT, CalendarCore.to12HourFrom24(3))

        val et = EtDate(22, 2, 2019)
        assertTrue(CalendarCore.formatEtLocalized(et, AppLanguage.AMHARIC, useGeez = true).contains("፳፪"))
        assertTrue(CalendarCore.formatEtLocalized(et, AppLanguage.ENGLISH, useGeez = false).contains("Hidar 22, 2019 EC"))
        assertEquals(4, CalendarCore.heroMonthIndexForGcMonth(1))
        assertEquals(0, CalendarCore.heroMonthIndexForGcMonth(9))
    }

    @Test
    fun tc14_holidayCategoriesAndEnglishDescriptions() {
        val holidays = CalendarCore.getHolidaysForYear(2019)
        assertEquals(12, holidays.size)
        assertTrue(holidays.all { it.descriptionEnglish.isNotBlank() })
        assertTrue(holidays.any { it.category == HolidayCategory.CHRISTIAN })
        assertTrue(holidays.any { it.category == HolidayCategory.ISLAMIC })
        assertTrue(holidays.any { it.category == HolidayCategory.CIVIC })
    }

    @Test
    fun tc15_parseDdMmYyyyValidationAndBounds() {
        val ecOk = CalendarCore.parseDdMmYyyy("22/03/2019", CalendarSystem.ETHIOPIAN)
        assertTrue(ecOk is DateParseResult.Success)
        assertEquals(EtDate(22, 2, 2019), ecOk.etDate)
        assertEquals(GcDate(1, 12, 2026), ecOk.gcDate)

        val gcOk = CalendarCore.parseDdMmYyyy("01/12/2026", CalendarSystem.GREGORIAN)
        assertTrue(gcOk is DateParseResult.Success)
        assertEquals(EtDate(22, 2, 2019), gcOk.etDate)

        // Pagume 6 valid in leap year 2019 EC, invalid in normal year 2018 EC
        assertTrue(CalendarCore.parseDdMmYyyy("06/13/2019", CalendarSystem.ETHIOPIAN) is DateParseResult.Success)
        val nonLeapPagume = CalendarCore.parseDdMmYyyy("06/13/2018", CalendarSystem.ETHIOPIAN)
        assertEquals(DateParseResult.InvalidDay(5), nonLeapPagume)

        // Feb 29 valid in 2024 GC, invalid in 2026 GC
        assertTrue(CalendarCore.parseDdMmYyyy("29/02/2024", CalendarSystem.GREGORIAN) is DateParseResult.Success)
        assertEquals(DateParseResult.InvalidDay(28), CalendarCore.parseDdMmYyyy("29/02/2026", CalendarSystem.GREGORIAN))

        // Invalid month & format checks
        assertEquals(DateParseResult.InvalidMonth(12), CalendarCore.parseDdMmYyyy("01/13/2026", CalendarSystem.GREGORIAN))
        assertEquals(DateParseResult.InvalidFormat, CalendarCore.parseDdMmYyyy("2026-12-01", CalendarSystem.GREGORIAN))
    }

    @Test
    fun tc16_inspectDateWeekdaySeasonDayOfYearAndHolidays() {
        val todayGc = GcDate(1, 12, 2026)
        val gennaEt = EtDate(29, 3, 2019) // Tahsas 29, 2019 EC -> Jan 7, 2027 GC (Thursday)
        val details = CalendarCore.inspectDate(gennaEt, todayGc)

        assertEquals("ሐሙስ", details.weekdayAmharic)
        assertEquals("Thursday", details.weekdayEnglish)
        assertEquals(EthiopianSeason.BEGA, details.season)
        assertEquals(119, details.etDayOfYear) // 3*30 + 29
        assertEquals(366, details.etDaysInYear) // 2019 EC is leap
        assertTrue(details.isEtLeapYear)
        assertEquals(7, details.gcDayOfYear)
        assertEquals(365, details.gcDaysInYear)
        assertFalse(details.isGcLeapYear)
        assertEquals(37, details.signedDaysFromToday)
        assertTrue(details.holidays.any { it.id == HolidayId.GENNA })
    }
}
