package com.haracalendar.core

import com.haracalendar.model.AnniversaryCategory
import com.haracalendar.model.AnniversaryEntry
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AnniversaryCoreTest {

    // Hidar 22, 2019 EC = Tuesday, Dec 1, 2026 GC
    private val todayEt = EtDate(22, 2, 2019)

    @Test
    fun tcAnniv01_ethiopianAndGregorianMilestonesYearsOrdinalAndDaysSince() {
        val wedding = AnniversaryEntry(
            id = 1L,
            title = "Wedding Anniversary",
            subtitle = "Dinner reservation",
            category = AnniversaryCategory.WEDDING,
            calendarSystem = CalendarSystem.ETHIOPIAN,
            monthNumber = 3,
            day = 27,
            originYear = 2012
        )
        val occWedding = AnniversaryCore.nextOccurrence(wedding, todayEt)
        assertEquals(5, occWedding.daysRemaining)
        assertEquals(EtDate(27, 2, 2019), occWedding.nextEtDate)
        assertEquals(7, occWedding.anniversaryYears)
        assertTrue((occWedding.totalDaysSinceOrigin ?: 0) > 2500)

        // Past GC anniversary this year (Nov 1, 2021 -> Nov 1, 2027 = 6th Year)
        val graduation = AnniversaryEntry(
            id = 2L,
            title = "University Graduation",
            category = AnniversaryCategory.WORK,
            calendarSystem = CalendarSystem.GREGORIAN,
            monthNumber = 11,
            day = 1,
            originYear = 2021
        )
        val occGrad = AnniversaryCore.nextOccurrence(graduation, todayEt)
        assertEquals(GcDate(1, 11, 2027), occGrad.nextGcDate)
        assertEquals(6, occGrad.anniversaryYears)

        // Omitted originYear -> null year/days
        val unknownYear = AnniversaryEntry(
            id = 3L,
            title = "Family Reunion",
            calendarSystem = CalendarSystem.ETHIOPIAN,
            monthNumber = 3,
            day = 22,
            originYear = null
        )
        val occUnknown = AnniversaryCore.nextOccurrence(unknownYear, todayEt)
        assertEquals(0, occUnknown.daysRemaining)
        assertNull(occUnknown.anniversaryYears)
        assertNull(occUnknown.totalDaysSinceOrigin)
    }

    @Test
    fun tcAnniv02_ordinalFormattingAndMilestoneDetection() {
        assertEquals("1st Year", AnniversaryCore.formatOrdinalYears(1, AppLanguage.ENGLISH))
        assertEquals("2nd Year", AnniversaryCore.formatOrdinalYears(2, AppLanguage.ENGLISH))
        assertEquals("3rd Year", AnniversaryCore.formatOrdinalYears(3, AppLanguage.ENGLISH))
        assertEquals("11th Year", AnniversaryCore.formatOrdinalYears(11, AppLanguage.ENGLISH))
        assertEquals("12th Year", AnniversaryCore.formatOrdinalYears(12, AppLanguage.ENGLISH))
        assertEquals("13th Year", AnniversaryCore.formatOrdinalYears(13, AppLanguage.ENGLISH))
        assertEquals("21st Year", AnniversaryCore.formatOrdinalYears(21, AppLanguage.ENGLISH))
        assertEquals("5ኛ ዓመት", AnniversaryCore.formatOrdinalYears(5, AppLanguage.AMHARIC))

        assertTrue(AnniversaryCore.isMilestoneYear(1))
        assertTrue(AnniversaryCore.isMilestoneYear(5))
        assertTrue(AnniversaryCore.isMilestoneYear(10))
        assertTrue(AnniversaryCore.isMilestoneYear(25))
        assertFalse(AnniversaryCore.isMilestoneYear(4))
        assertFalse(AnniversaryCore.isMilestoneYear(null))
    }

    @Test
    fun tcAnniv03_filteringSortingCalendarGridAgendaAndCountdowns() {
        val todayAnniv = AnniversaryEntry(
            id = 10L,
            title = "Company Launch",
            subtitle = "5th year celebration",
            category = AnniversaryCategory.WORK,
            calendarSystem = CalendarSystem.ETHIOPIAN,
            monthNumber = 3,
            day = 22,
            originYear = 2014
        )
        val upcomingMemorial = AnniversaryEntry(
            id = 11L,
            title = "Grandfather Memorial",
            category = AnniversaryCategory.MEMORIAL,
            calendarSystem = CalendarSystem.GREGORIAN,
            monthNumber = 12,
            day = 6,
            originYear = 2016
        )

        val all = AnniversaryCore.upcomingAnniversaries(listOf(upcomingMemorial, todayAnniv), todayEt)
        assertEquals(listOf(10L, 11L), all.map { it.entry.id })

        val onlyMemorial = AnniversaryCore.upcomingAnniversaries(
            listOf(upcomingMemorial, todayAnniv),
            todayEt,
            categoryFilter = AnniversaryCategory.MEMORIAL
        )
        assertEquals(listOf(11L), onlyMemorial.map { it.entry.id })

        val bySearch = AnniversaryCore.upcomingAnniversaries(
            listOf(upcomingMemorial, todayAnniv),
            todayEt,
            query = "celebration"
        )
        assertEquals(listOf(10L), bySearch.map { it.entry.id })

        val grid = CalendarCore.buildMonthGrid(
            month0 = 2,
            etYear = 2019,
            todayEt = todayEt,
            anniversaries = listOf(todayAnniv, upcomingMemorial)
        )
        assertTrue(grid.first { it.etDate == todayEt }.hasAnniversary)
        assertTrue(grid.first { it.gcDate == GcDate(6, 12, 2026) }.hasAnniversary)
        assertFalse(grid.first { it.etDate == EtDate(23, 2, 2019) }.hasAnniversary)

        val agenda = ProductivityCore.buildTodayAgenda(
            todayEt = todayEt,
            events = emptyList(),
            todos = emptyList(),
            blocks = emptyList(),
            habits = emptyList(),
            language = AppLanguage.ENGLISH,
            anniversaries = listOf(todayAnniv)
        )
        assertEquals(1, agenda.size)
        assertEquals(AgendaItemKind.ANNIVERSARY, agenda.first().kind)
        assertTrue(agenda.first().title.contains("Company Launch"))
        assertTrue(agenda.first().title.contains("5th Year"))

        val countdowns = ProductivityCore.buildUpcomingCountdowns(
            todayEt = todayEt,
            events = emptyList(),
            todos = emptyList(),
            language = AppLanguage.ENGLISH,
            limit = 3,
            anniversaries = listOf(todayAnniv, upcomingMemorial)
        )
        assertEquals(0, countdowns.first().daysRemaining)
        assertTrue(countdowns.first().title.contains("Company Launch"))
    }
}
