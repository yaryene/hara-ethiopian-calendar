package com.haracalendar.core

import com.haracalendar.model.AppLanguage
import com.haracalendar.model.BirthdayEntry
import com.haracalendar.model.BirthdayRelation
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BirthdayCoreTest {

    // Hidar 22, 2019 EC = Tuesday, Dec 1, 2026 GC
    private val todayEt = EtDate(22, 2, 2019)

    @Test
    fun tcBday01_ethiopianAndGregorianNextOccurrenceAndRollover() {
        // Upcoming Ethiopian birthday 5 days ahead: Hidar 27 (monthNumber = 3)
        val upcomingEt = BirthdayEntry(
            id = 1L,
            personName = "Abebe Kebede",
            relation = BirthdayRelation.FAMILY,
            calendarSystem = CalendarSystem.ETHIOPIAN,
            monthNumber = 3,
            day = 27,
            birthYear = 1990
        )
        val occUpcoming = BirthdayCore.nextOccurrence(upcomingEt, todayEt)
        assertEquals(5, occUpcoming.daysRemaining)
        assertEquals(EtDate(27, 2, 2019), occUpcoming.nextEtDate)
        assertEquals(29, occUpcoming.turningAge)

        // Past Gregorian birthday this year: Nov 10 (rolls over to Nov 10, 2027)
        val passedGc = BirthdayEntry(
            id = 2L,
            personName = "Sara Tesfaye",
            relation = BirthdayRelation.FRIEND,
            calendarSystem = CalendarSystem.GREGORIAN,
            monthNumber = 11,
            day = 10,
            birthYear = 2000
        )
        val occRolled = BirthdayCore.nextOccurrence(passedGc, todayEt)
        assertEquals(GcDate(10, 11, 2027), occRolled.nextGcDate)
        assertEquals(27, occRolled.turningAge)
        assertTrue(occRolled.daysRemaining > 300)

        // Birthday Today with omitted birth year
        val todayBday = BirthdayEntry(
            id = 3L,
            personName = "Dawit M",
            calendarSystem = CalendarSystem.ETHIOPIAN,
            monthNumber = 3,
            day = 22,
            birthYear = null
        )
        val occToday = BirthdayCore.nextOccurrence(todayBday, todayEt)
        assertEquals(0, occToday.daysRemaining)
        assertNull(occToday.turningAge)
    }

    @Test
    fun tcBday02_pagume6AndFeb29LeapBoundarySafety() {
        // Pagume 6 in leap EC year 2019 stays Pagume 6, 2019
        val pagume6 = BirthdayEntry(
            id = 4L,
            personName = "Pagume Baby",
            calendarSystem = CalendarSystem.ETHIOPIAN,
            monthNumber = 13,
            day = 6,
            birthYear = 2015
        )
        val occPagumeLeap = BirthdayCore.nextOccurrence(pagume6, todayEt)
        assertEquals(EtDate(6, 12, 2019), occPagumeLeap.nextEtDate)
        assertEquals(4, occPagumeLeap.turningAge)

        // In non-leap EC year 2020, Pagume 6 clamps safely to Pagume 5, 2020
        val occPagumeNonLeap = BirthdayCore.nextOccurrence(pagume6, EtDate(1, 0, 2020))
        assertEquals(EtDate(5, 12, 2020), occPagumeNonLeap.nextEtDate)
        assertEquals(5, occPagumeNonLeap.turningAge)

        // Feb 29 in non-leap 2027 -> clamps safely to Feb 28, 2027
        val leapGc = BirthdayEntry(
            id = 5L,
            personName = "Leap Friend",
            calendarSystem = CalendarSystem.GREGORIAN,
            monthNumber = 2,
            day = 29,
            birthYear = 2004
        )
        val occLeap = BirthdayCore.nextOccurrence(leapGc, todayEt)
        assertEquals(GcDate(28, 2, 2027), occLeap.nextGcDate)
        assertEquals(23, occLeap.turningAge)
    }

    @Test
    fun tcBday03_filteringSortingAndCalendarGridHasBirthdayFlag() {
        val dec5Gc = BirthdayEntry(
            id = 10L,
            personName = "Mekdes",
            relation = BirthdayRelation.FAMILY,
            calendarSystem = CalendarSystem.GREGORIAN,
            monthNumber = 12,
            day = 5,
            notes = "Coffee gift set"
        )
        val hidar24Et = BirthdayEntry(
            id = 11L,
            personName = "Yonas",
            relation = BirthdayRelation.WORK,
            calendarSystem = CalendarSystem.ETHIOPIAN,
            monthNumber = 3,
            day = 24
        )

        val sortedAll = BirthdayCore.upcomingBirthdays(listOf(dec5Gc, hidar24Et), todayEt)
        assertEquals(listOf(11L, 10L), sortedAll.map { it.entry.id })

        val searchCoffee = BirthdayCore.upcomingBirthdays(listOf(dec5Gc, hidar24Et), todayEt, query = "coffee")
        assertEquals(listOf(10L), searchCoffee.map { it.entry.id })

        val filterWork = BirthdayCore.upcomingBirthdays(
            listOf(dec5Gc, hidar24Et),
            todayEt,
            relationFilter = BirthdayRelation.WORK
        )
        assertEquals(listOf(11L), filterWork.map { it.entry.id })

        val etGrid = CalendarCore.buildMonthGrid(
            month0 = 2,
            etYear = 2019,
            todayEt = todayEt,
            birthdays = listOf(dec5Gc, hidar24Et)
        )
        assertTrue(etGrid.first { it.etDate == EtDate(24, 2, 2019) }.hasBirthday)
        // Dec 5, 2026 = Hidar 26, 2019 EC
        assertTrue(etGrid.first { it.gcDate == GcDate(5, 12, 2026) }.hasBirthday)
        assertFalse(etGrid.first { it.etDate == todayEt }.hasBirthday)
    }

    @Test
    fun tcBday04_agendaAndCountdownIncludeBirthdays() {
        val todayBday = BirthdayEntry(
            id = 20L,
            personName = "Hanna",
            relation = BirthdayRelation.FRIEND,
            calendarSystem = CalendarSystem.ETHIOPIAN,
            monthNumber = 3,
            day = 22,
            birthYear = 1996
        )
        val agenda = ProductivityCore.buildTodayAgenda(
            todayEt = todayEt,
            events = emptyList(),
            todos = emptyList(),
            blocks = emptyList(),
            habits = emptyList(),
            language = AppLanguage.ENGLISH,
            birthdays = listOf(todayBday)
        )
        assertEquals(1, agenda.size)
        assertEquals(AgendaItemKind.BIRTHDAY, agenda.first().kind)
        assertTrue(agenda.first().title.contains("Hanna"))
        assertTrue(agenda.first().title.contains("Turns 23"))

        val countdowns = ProductivityCore.buildUpcomingCountdowns(
            todayEt = todayEt,
            events = emptyList(),
            todos = emptyList(),
            language = AppLanguage.ENGLISH,
            limit = 3,
            birthdays = listOf(todayBday)
        )
        assertEquals(0, countdowns.first().daysRemaining)
        assertTrue(countdowns.first().title.contains("Hanna"))
    }
}
