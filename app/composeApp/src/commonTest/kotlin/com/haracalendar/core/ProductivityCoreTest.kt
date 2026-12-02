package com.haracalendar.core

import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppThemePreset
import com.haracalendar.model.DateNote
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import com.haracalendar.model.Habit
import com.haracalendar.model.HabitCategory
import com.haracalendar.model.HabitFrequency
import com.haracalendar.model.JournalEntry
import com.haracalendar.model.JournalMood
import com.haracalendar.model.NoteColorTag
import com.haracalendar.model.PlannerBlock
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.TodoItem
import com.haracalendar.model.TodoPriority
import com.haracalendar.model.UserEvent
import com.haracalendar.theme.formatHexColorRgb
import com.haracalendar.theme.parseHexColorArgb
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProductivityCoreTest {

    // Hidar 22, 2019 EC = Tuesday, Dec 1, 2026
    private val tuesdayJdn = CalendarCore.etToJdn(22, 2, 2019)

    @Test
    fun tcProd01_dailyHabitCurrentAndBestStreaks() {
        val habit = Habit(
            id = 1L,
            name = "Morning Run",
            category = HabitCategory.HEALTH,
            frequency = HabitFrequency.DAILY,
            createdJdn = tuesdayJdn - 20,
            completedJdns = setOf(
                tuesdayJdn - 12,
                tuesdayJdn - 11,
                tuesdayJdn - 10,
                tuesdayJdn - 9, // 4-day historical run
                tuesdayJdn - 3,
                tuesdayJdn - 2,
                tuesdayJdn - 1 // 3-day active run ending yesterday
            )
        )
        // Still alive before today ends
        assertEquals(3, ProductivityCore.currentStreak(habit, tuesdayJdn))
        assertEquals(4, ProductivityCore.bestStreak(habit, tuesdayJdn))

        // Checking off today extends active streak to 4
        val checkedToday = habit.copy(completedJdns = habit.completedJdns + tuesdayJdn)
        assertEquals(4, ProductivityCore.currentStreak(checkedToday, tuesdayJdn))
        assertEquals(4, ProductivityCore.bestStreak(checkedToday, tuesdayJdn))
    }

    @Test
    fun tcProd02_weekdayHabitSkipsWeekendsWithoutBreakingStreak() {
        // tuesdayJdn is Tuesday (wd = 1). Monday = -1, Sunday = -2, Saturday = -3, Friday = -4, Thursday = -5
        val monJdn = tuesdayJdn - 1
        val friJdn = tuesdayJdn - 4
        val thuJdn = tuesdayJdn - 5
        val mondayToday = monJdn

        val habit = Habit(
            id = 2L,
            name = "Deep Work",
            category = HabitCategory.WORK,
            frequency = HabitFrequency.WEEKDAYS,
            createdJdn = thuJdn - 10,
            completedJdns = setOf(thuJdn, friJdn, mondayToday)
        )
        assertEquals(3, ProductivityCore.currentStreak(habit, mondayToday))
        assertEquals(3, ProductivityCore.bestStreak(habit, mondayToday))
        assertTrue(ProductivityCore.isScheduledOnJdn(habit, friJdn))
        assertFalse(ProductivityCore.isScheduledOnJdn(habit, mondayToday - 1)) // Sunday
        assertFalse(ProductivityCore.isScheduledOnJdn(habit, mondayToday - 2)) // Saturday
    }

    @Test
    fun tcProd03_threePerWeekHabitCountsConsecutiveQualifyingWeeks() {
        // Current week starts Monday = tuesdayJdn - 1
        val curMon = tuesdayJdn - 1
        val prevMon = curMon - 7
        val twoWeeksAgoMon = curMon - 14

        val habit = Habit(
            id = 3L,
            name = "Ge'ez Reading",
            category = HabitCategory.LEARNING,
            frequency = HabitFrequency.THREE_PER_WEEK,
            createdJdn = twoWeeksAgoMon,
            completedJdns = setOf(
                twoWeeksAgoMon, twoWeeksAgoMon + 2, twoWeeksAgoMon + 4, // 3/3
                prevMon + 1, prevMon + 3, prevMon + 5, // 3/3
                curMon // 1/3 so far this week
            )
        )
        // Current week in progress shouldn't break the 2-week streak
        assertEquals(2, ProductivityCore.currentStreak(habit, tuesdayJdn))
        assertEquals(1 to 3, ProductivityCore.weeklyProgress(habit, tuesdayJdn))

        val completedWeek = habit.copy(
            completedJdns = habit.completedJdns + setOf(curMon + 1, curMon + 2)
        )
        assertEquals(3, ProductivityCore.currentStreak(completedWeek, tuesdayJdn))
        assertEquals(3 to 3, ProductivityCore.weeklyProgress(completedWeek, tuesdayJdn))
        assertEquals(3, ProductivityCore.bestStreak(completedWeek, tuesdayJdn))
    }

    @Test
    fun tcProd04_todoSortingDueFlagsAndLastSevenDays() {
        val overdueLow = TodoItem(
            id = 1L,
            title = "Pay bill",
            priority = TodoPriority.LOW,
            dueJdn = tuesdayJdn - 1,
            isCompleted = false,
            createdJdn = tuesdayJdn - 5
        )
        val todayMedium = TodoItem(
            id = 2L,
            title = "Team standup",
            priority = TodoPriority.MEDIUM,
            dueJdn = tuesdayJdn,
            isCompleted = false,
            createdJdn = tuesdayJdn - 2
        )
        val unscheduledHigh = TodoItem(
            id = 3L,
            title = "Plan holiday trip",
            priority = TodoPriority.HIGH,
            dueJdn = null,
            isCompleted = false,
            createdJdn = tuesdayJdn
        )
        val completedHigh = TodoItem(
            id = 4L,
            title = "Done item",
            priority = TodoPriority.HIGH,
            dueJdn = tuesdayJdn - 2,
            isCompleted = true,
            createdJdn = tuesdayJdn - 4,
            completedJdn = tuesdayJdn
        )

        assertTrue(ProductivityCore.isTodoOverdue(overdueLow, tuesdayJdn))
        assertTrue(ProductivityCore.isTodoDueToday(todayMedium, tuesdayJdn))
        assertFalse(ProductivityCore.isTodoOverdue(completedHigh, tuesdayJdn))

        val sorted = ProductivityCore.sortTodos(listOf(completedHigh, unscheduledHigh, todayMedium, overdueLow))
        assertEquals(listOf(1L, 2L, 3L, 4L), sorted.map { it.id })

        val sevenDays = ProductivityCore.lastSevenDays(tuesdayJdn)
        assertEquals(7, sevenDays.size)
        assertEquals(tuesdayJdn - 6, sevenDays.first())
        assertEquals(tuesdayJdn, sevenDays.last())
        assertEquals(EtDate(22, 2, 2019), CalendarCore.jdnToEt(sevenDays.last()))
    }

    @Test
    fun tcProd05_plannerBlockChronologicalEthiopianClockSorting() {
        val midnightStart = PlannerBlock(
            id = 1L,
            dateJdn = tuesdayJdn,
            title = "Quiet prayer",
            hour12 = 12,
            minute = 0,
            magnitude = TimeMagnitude.MIDNIGHT // 00:00 (0 min)
        )
        val morningBlock = PlannerBlock(
            id = 2L,
            dateJdn = tuesdayJdn,
            title = "Coffee & plan",
            hour12 = 2,
            minute = 30,
            magnitude = TimeMagnitude.MORNING // 08:30 (510 min)
        )
        val afternoonBlock = PlannerBlock(
            id = 3L,
            dateJdn = tuesdayJdn,
            title = "Design review",
            hour12 = 8,
            minute = 0,
            magnitude = TimeMagnitude.DAY // 14:00 (840 min)
        )
        val eveningBlock = PlannerBlock(
            id = 4L,
            dateJdn = tuesdayJdn,
            title = "Dinner & family",
            hour12 = 1,
            minute = 15,
            magnitude = TimeMagnitude.EVENING // 19:15 (1155 min)
        )

        val sorted = ProductivityCore.sortPlannerBlocks(
            listOf(eveningBlock, afternoonBlock, morningBlock, midnightStart)
        )
        assertEquals(listOf(1L, 2L, 3L, 4L), sorted.map { it.id })
    }

    @Test
    fun tcProd06_journalSearchAndChronologicalOrder() {
        val older = JournalEntry(
            dateJdn = tuesdayJdn - 2,
            mood = JournalMood.PEACEFUL,
            title = "Lake Tana sunrise",
            body = "Calm morning walk",
            gratitude = "Fresh mountain air"
        )
        val newer = JournalEntry(
            dateJdn = tuesdayJdn,
            mood = JournalMood.FOCUSED,
            title = "Shipped planner",
            body = "Implemented daily timeline and reflection notes",
            gratitude = "Smooth Kotlin Multiplatform build"
        )

        val all = ProductivityCore.searchJournalEntries(listOf(older, newer), "")
        assertEquals(listOf(tuesdayJdn, tuesdayJdn - 2), all.map { it.dateJdn })

        val byGratitude = ProductivityCore.searchJournalEntries(listOf(older, newer), "mountain")
        assertEquals(listOf(older), byGratitude)

        val byMood = ProductivityCore.searchJournalEntries(listOf(older, newer), "focused")
        assertEquals(listOf(newer), byMood)
    }

    @Test
    fun tcProd07_todayAgendaCombinesHolidaysBlocksEventsTodosHabits() {
        // Meskerem 1, 2019 EC = Ethiopian New Year
        val newYearEt = EtDate(1, 0, 2019)
        val newYearJdn = CalendarCore.etToJdn(1, 0, 2019)
        val agenda = ProductivityCore.buildTodayAgenda(
            todayEt = newYearEt,
            events = listOf(
                UserEvent(
                    id = 10L,
                    name = "Family Lunch",
                    place = "Addis",
                    year = 2019,
                    month0 = 0,
                    day = 1,
                    hour = 6,
                    minute = 30,
                    magnitude = TimeMagnitude.DAY,
                    notifyMe = false,
                    notifyThisYearOnly = false
                )
            ),
            todos = listOf(
                TodoItem(id = 1L, title = "Send greetings", priority = TodoPriority.HIGH, dueJdn = newYearJdn)
            ),
            blocks = listOf(
                PlannerBlock(id = 2L, dateJdn = newYearJdn, title = "Morning meditation", hour12 = 1, minute = 0, magnitude = TimeMagnitude.MORNING)
            ),
            habits = listOf(
                Habit(id = 3L, name = "Hydrate", completedJdns = setOf(newYearJdn))
            ),
            language = AppLanguage.ENGLISH
        )

        assertEquals(5, agenda.size)
        assertEquals(AgendaItemKind.HOLIDAY, agenda[0].kind)
        assertEquals(AgendaItemKind.PLANNER_BLOCK, agenda[1].kind)
        assertEquals(AgendaItemKind.EVENT, agenda[2].kind)
        assertEquals(AgendaItemKind.TODO, agenda[3].kind)
        assertEquals(AgendaItemKind.HABIT_SUMMARY, agenda[4].kind)
        assertTrue(agenda[4].isCompleted)
    }

    @Test
    fun tcProd08_upcomingCountdownsAndHexColorParsing() {
        // Hidar 22, 2019 -> Genna (Tahsas 29, 2019) is 37 days ahead; personal event 5 days ahead should rank first
        val todayEt = EtDate(22, 2, 2019)
        val upcoming = ProductivityCore.buildUpcomingCountdowns(
            todayEt = todayEt,
            events = listOf(
                UserEvent(
                    id = 1L,
                    name = "Project Demo",
                    place = "",
                    year = 2019,
                    month0 = 2,
                    day = 27, // 5 days after Hidar 22
                    hour = 4,
                    minute = 0,
                    magnitude = TimeMagnitude.MORNING,
                    notifyMe = false,
                    notifyThisYearOnly = true
                )
            ),
            todos = listOf(
                TodoItem(id = 2L, title = "Renew license", dueJdn = tuesdayJdn + 2)
            ),
            language = AppLanguage.ENGLISH,
            limit = 3
        )

        assertEquals(3, upcoming.size)
        assertEquals(2, upcoming[0].daysRemaining)
        assertEquals("Renew license", upcoming[0].title)
        assertEquals(5, upcoming[1].daysRemaining)
        assertEquals("Project Demo", upcoming[1].title)
        assertEquals(37, upcoming[2].daysRemaining)
        assertTrue(upcoming[2].isHoliday)

        // Hex color helper validation
        val parsed = parseHexColorArgb("#1B5B40")
        assertEquals(AppThemePreset.SIMIEN_HIGHLAND.primaryArgb, parsed)
        assertEquals("#1B5B40", formatHexColorRgb(parsed!!))
        assertEquals(null, parseHexColorArgb("invalid"))
    }

    @Test
    fun tcProd09_weeklyReviewCompletedMissedOnTimeLateAndPriorities() {
        // Wednesday JDN (Dec 2, 2026) -> Mon = today - 2, Tue = today - 1, Wed = today, Fri = today + 2
        val wedJdn = tuesdayJdn + 1
        val monJdn = wedJdn - 2
        val tueJdn = wedJdn - 1
        val friJdn = wedJdn + 2

        val doneOnTime = TodoItem(
            id = 1L,
            title = "Write spec",
            priority = TodoPriority.HIGH,
            dueJdn = tueJdn,
            isCompleted = true,
            createdJdn = monJdn,
            completedJdn = monJdn
        )
        val doneLate = TodoItem(
            id = 2L,
            title = "Submit invoice",
            priority = TodoPriority.MEDIUM,
            dueJdn = monJdn,
            isCompleted = true,
            createdJdn = monJdn,
            completedJdn = tueJdn
        )
        val missedHigh = TodoItem(
            id = 3L,
            title = "Call bank",
            priority = TodoPriority.HIGH,
            dueJdn = monJdn,
            isCompleted = false,
            createdJdn = monJdn
        )
        val stillDueFri = TodoItem(
            id = 4L,
            title = "Weekly deploy",
            priority = TodoPriority.HIGH,
            dueJdn = friJdn,
            isCompleted = false,
            createdJdn = monJdn
        )

        val summary = ProductivityCore.computeWeeklyReview(
            todayJdn = wedJdn,
            weekOffset = 0,
            todos = listOf(doneOnTime, doneLate, missedHigh, stillDueFri),
            habits = emptyList()
        )

        assertEquals(monJdn, summary.weekStartJdn)
        assertEquals(monJdn + 6, summary.weekEndJdn)
        assertEquals(2, summary.completedTasks.size)
        assertEquals(1, summary.missedTasks.size)
        assertEquals(1, summary.upcomingOpenTasks.size)
        assertEquals(1, summary.completedOnTimeCount)
        assertEquals(1, summary.completedLateCount)
        // 2 completed out of 3 concluded (2 completed + 1 missed) = 66%
        assertEquals(66, summary.completionRatePercent)
        assertEquals(1, summary.completedByPriority[TodoPriority.HIGH])
        assertEquals(1, summary.completedByPriority[TodoPriority.MEDIUM])
        assertEquals(1, summary.missedByPriority[TodoPriority.HIGH])
    }

    @Test
    fun tcProd10_weeklyReviewPastWeekOffsetAndHabitPlannerMetrics() {
        val wedJdn = tuesdayJdn + 1
        val curMon = wedJdn - 2
        val lastMon = curMon - 7
        val lastSun = curMon - 1

        val summary = ProductivityCore.computeWeeklyReview(
            todayJdn = wedJdn,
            weekOffset = -1,
            todos = listOf(
                TodoItem(
                    id = 10L,
                    title = "Last week done",
                    priority = TodoPriority.LOW,
                    dueJdn = lastMon + 2,
                    isCompleted = true,
                    createdJdn = lastMon,
                    completedJdn = lastMon + 2
                ),
                TodoItem(
                    id = 11L,
                    title = "Last week missed",
                    priority = TodoPriority.MEDIUM,
                    dueJdn = lastSun,
                    isCompleted = false,
                    createdJdn = lastMon
                )
            ),
            habits = listOf(
                Habit(
                    id = 1L,
                    name = "Walk",
                    frequency = HabitFrequency.THREE_PER_WEEK,
                    completedJdns = setOf(lastMon, lastMon + 3, curMon) // 2 in last week, 1 in current week
                )
            ),
            blocks = listOf(
                PlannerBlock(id = 1L, dateJdn = lastMon + 1, title = "Focus", durationMinutes = 45, isDone = true),
                PlannerBlock(id = 2L, dateJdn = lastMon + 4, title = "Review", durationMinutes = 30, isDone = false)
            ),
            journalEntries = listOf(
                JournalEntry(dateJdn = lastMon + 2, mood = JournalMood.FOCUSED, title = "Midweek check")
            )
        )

        assertEquals(lastMon, summary.weekStartJdn)
        assertEquals(lastSun, summary.weekEndJdn)
        assertEquals(50, summary.completionRatePercent)
        assertEquals(2, summary.habitCheckInsThisWeek)
        assertEquals(3, summary.habitTargetTotalThisWeek)
        assertEquals(1, summary.plannerDoneCount)
        assertEquals(2, summary.plannerTotalCount)
        assertEquals(45, summary.plannedMinutesDone)
        assertEquals(1, summary.journalDaysCount)
    }

    @Test
    fun tcProd11_dateNotesOrderingPinningSearchAndCalendarGridIndicator() {
        val noteDay = EtDate(25, 2, 2019) // Hidar 25, 2019
        val noteJdn = CalendarCore.etToJdn(noteDay.day, noteDay.month0, noteDay.year)
        val unpinnedRecent = DateNote(
            id = 1L,
            dateJdn = noteJdn,
            title = "Grocery stop",
            content = "Pick up injera teff & coffee",
            colorTag = NoteColorTag.GREEN,
            isPinned = false,
            updatedJdn = noteJdn
        )
        val pinnedOlder = DateNote(
            id = 2L,
            dateJdn = noteJdn,
            title = "Passport appointment",
            content = "Bring two photos at 9 AM",
            colorTag = NoteColorTag.CORAL,
            isPinned = true,
            updatedJdn = noteJdn - 2
        )
        val otherDayNote = DateNote(
            id = 3L,
            dateJdn = noteJdn + 3,
            title = "",
            content = "Call brother on Friday",
            colorTag = NoteColorTag.SKY,
            isPinned = false,
            updatedJdn = noteJdn
        )

        val all = listOf(unpinnedRecent, pinnedOlder, otherDayNote)

        val dayNotes = ProductivityCore.notesForDate(all, noteJdn)
        assertEquals(listOf(2L, 1L), dayNotes.map { it.id })

        val searched = ProductivityCore.searchAndSortDateNotes(all, "injera")
        assertEquals(listOf(1L), searched.map { it.id })

        val allSorted = ProductivityCore.searchAndSortDateNotes(all, "")
        assertEquals(listOf(2L, 3L, 1L), allSorted.map { it.id })

        val jdnSet = ProductivityCore.noteDateJdnSet(all)
        val etGrid = CalendarCore.buildMonthGrid(
            month0 = 2,
            etYear = 2019,
            todayEt = EtDate(22, 2, 2019),
            dateNoteJdns = jdnSet
        )
        val annotatedEtCell = etGrid.first { it.etDate == noteDay }
        val plainEtCell = etGrid.first { it.etDate == EtDate(22, 2, 2019) }
        assertTrue(annotatedEtCell.hasDateNote)
        assertFalse(plainEtCell.hasDateNote)

        val gcNoteDate = CalendarCore.ecToGc(noteDay)
        val gcGrid = CalendarCore.buildGregorianMonthGrid(
            month1 = gcNoteDate.month1,
            gcYear = gcNoteDate.year,
            todayGc = GcDate(1, 12, 2026),
            dateNoteJdns = jdnSet
        )
        assertTrue(gcGrid.first { it.gcDate == gcNoteDate }.hasDateNote)
    }
}
