package com.haracalendar

import android.appwidget.AppWidgetManager
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.haracalendar.core.CalendarCore
import com.haracalendar.model.AnniversaryCategory
import com.haracalendar.model.AnniversaryEntry
import com.haracalendar.model.AppSettings
import com.haracalendar.model.AppThemePreset
import com.haracalendar.model.BirthdayEntry
import com.haracalendar.model.BirthdayRelation
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.DateNote
import com.haracalendar.model.EventImportance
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
import com.haracalendar.platform.AndroidEventRepository
import com.haracalendar.platform.AndroidProductivityRepository
import com.haracalendar.platform.AndroidReminderScheduler
import com.haracalendar.platform.AndroidSettingsRepository
import com.haracalendar.receiver.AlarmReceiver
import com.haracalendar.receiver.BootReceiver
import com.haracalendar.widget.WidgetAgendaProvider
import com.haracalendar.widget.WidgetCountdownProvider
import com.haracalendar.widget.WidgetLargeProvider
import com.haracalendar.widget.WidgetMediumProvider
import com.haracalendar.widget.WidgetMonthlyCalendarProvider
import com.haracalendar.widget.WidgetSmallProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AndroidIntegrationTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun tcAnd01_sqliteEventCrudLifecycle() {
        val repo = AndroidEventRepository(context)
        val initialCount = repo.getAllEvents().size

        val insertedId = repo.insertEvent(
            UserEvent(
                name = "Integration Test Event",
                place = "Addis Ababa",
                year = 2020,
                month0 = 2,
                day = 25,
                hour = 4,
                minute = 15,
                magnitude = TimeMagnitude.MORNING,
                notifyMe = true,
                notifyThisYearOnly = false,
                importance = EventImportance.CRITICAL,
                reminderOffsetsMinutes = listOf(1440, 60, 15)
            )
        )
        assertTrue(insertedId > 0L)

        val allAfterInsert = repo.getAllEvents()
        assertEquals(initialCount + 1, allAfterInsert.size)
        val fetched = allAfterInsert.first { it.id == insertedId }
        assertEquals("Integration Test Event", fetched.name)
        assertEquals("Addis Ababa", fetched.place)
        assertEquals(TimeMagnitude.MORNING, fetched.magnitude)
        assertEquals(EventImportance.CRITICAL, fetched.importance)
        assertEquals(listOf(1440, 60, 15), fetched.reminderOffsetsMinutes)
        assertTrue(fetched.notifyMe)

        // Update & verify
        repo.updateEvent(fetched.copy(name = "Updated Test Event", place = "Bole"))
        val updated = repo.getEventsForDay(25, 2, 2020).first { it.id == insertedId }
        assertEquals("Updated Test Event", updated.name)
        assertEquals("Bole", updated.place)

        // Mark notified & verify
        repo.markNotified(insertedId)
        val notifiedEvent = repo.getAllEvents().first { it.id == insertedId }
        assertTrue(notifiedEvent.notified)

        // Delete & verify cleanup
        repo.deleteEvent(insertedId)
        assertFalse(repo.getAllEvents().any { it.id == insertedId })
    }

    @Test
    fun tcAnd02_settingsPreferencesPersistence() {
        val repo = AndroidSettingsRepository(context)
        val original = repo.loadSettings()

        val modified = AppSettings(
            useGeezInApp = false,
            useGeezInWidget = false,
            soundEffectEnabled = true,
            dayClickPopupEnabled = false,
            eulaAccepted = true,
            themePreset = AppThemePreset.CUSTOM,
            customPrimaryArgb = 0xFF7D2B22L,
            customAccentArgb = 0xFF52B788L
        )
        repo.saveSettings(modified)
        assertEquals(modified, repo.loadSettings())

        // Restore original settings so device UX remains clean
        repo.saveSettings(original)
        assertEquals(original, repo.loadSettings())
    }

    @Test
    fun tcAnd03_alarmSchedulerAndReceivers() {
        val scheduler = AndroidReminderScheduler(context)
        val ev = UserEvent(
            id = 9999L,
            name = "Alarm Verify",
            place = "Office",
            year = 2025,
            month0 = 0,
            day = 10,
            hour = 3,
            minute = 30,
            magnitude = TimeMagnitude.MORNING,
            notifyMe = true,
            notifyThisYearOnly = true
        )
        scheduler.scheduleEvent(ev)
        scheduler.cancelEvent(ev.id)

        // Verify BootReceiver and AlarmReceiver execute safely
        BootReceiver().onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
        AlarmReceiver().onReceive(
            context,
            Intent(context, AlarmReceiver::class.java).apply {
                putExtra(AlarmReceiver.EXTRA_EVENT_ID, -1L)
                putExtra(AlarmReceiver.EXTRA_TITLE, "ሓራ ቀን መቁጠሪያ ማስታወሻ")
                putExtra(AlarmReceiver.EXTRA_MESSAGE, "Test notification")
            }
        )
    }

    @Test
    fun tcAnd04_widgetProvidersUpdateSafely() {
        val mgr = AppWidgetManager.getInstance(context)
        WidgetSmallProvider().onUpdate(context, mgr, intArrayOf(1))
        WidgetMediumProvider().onUpdate(context, mgr, intArrayOf(2))
        WidgetLargeProvider().onUpdate(context, mgr, intArrayOf(3))
        WidgetMonthlyCalendarProvider().onUpdate(context, mgr, intArrayOf(4))
        WidgetAgendaProvider().onUpdate(context, mgr, intArrayOf(5))
        WidgetCountdownProvider().onUpdate(context, mgr, intArrayOf(6))
    }

    @Test
    fun tcAnd05_sqliteProductivityTodosAndHabitsCrudLifecycle() {
        val repo = AndroidProductivityRepository(context)
        val todayJdn = CalendarCore.etToJdn(22, 2, 2019)

        // 1. To-Do CRUD
        val todoId = repo.insertTodo(
            TodoItem(
                title = "Verify productivity SQLite",
                notes = "Check Ethiopian due date",
                priority = TodoPriority.HIGH,
                dueJdn = todayJdn,
                isCompleted = false,
                createdJdn = todayJdn
            )
        )
        assertTrue(todoId > 0L)
        val insertedTodo = repo.getTodos().first { it.id == todoId }
        assertEquals("Verify productivity SQLite", insertedTodo.title)
        assertEquals(TodoPriority.HIGH, insertedTodo.priority)
        assertEquals(todayJdn, insertedTodo.dueJdn)
        assertFalse(insertedTodo.isCompleted)

        repo.updateTodo(insertedTodo.copy(isCompleted = true, completedJdn = todayJdn))
        val updatedTodo = repo.getTodos().first { it.id == todoId }
        assertTrue(updatedTodo.isCompleted)
        assertEquals(todayJdn, updatedTodo.completedJdn)

        repo.clearCompletedTodos()
        assertFalse(repo.getTodos().any { it.id == todoId })

        // 2. Habit + Check-in Log CRUD
        val habitId = repo.insertHabit(
            Habit(
                name = "Ge'ez Daily Practice",
                category = HabitCategory.LEARNING,
                frequency = HabitFrequency.DAILY,
                createdJdn = todayJdn,
                completedJdns = setOf(todayJdn - 1)
            )
        )
        assertTrue(habitId > 0L)
        val insertedHabit = repo.getHabits().first { it.id == habitId }
        assertEquals(setOf(todayJdn - 1), insertedHabit.completedJdns)

        // Toggle today ON
        repo.toggleHabitCheckIn(habitId, todayJdn)
        assertEquals(setOf(todayJdn - 1, todayJdn), repo.getHabits().first { it.id == habitId }.completedJdns)

        // Toggle today OFF
        repo.toggleHabitCheckIn(habitId, todayJdn)
        assertEquals(setOf(todayJdn - 1), repo.getHabits().first { it.id == habitId }.completedJdns)

        // Delete & verify cleanup
        repo.deleteHabit(habitId)
        assertFalse(repo.getHabits().any { it.id == habitId })
    }

    @Test
    fun tcAnd06_sqlitePlannerAndJournalLifecycle() {
        val repo = AndroidProductivityRepository(context)
        val todayJdn = CalendarCore.etToJdn(22, 2, 2019)

        // 1. Planner Block CRUD
        val blockId = repo.insertPlannerBlock(
            PlannerBlock(
                dateJdn = todayJdn,
                title = "Deep Focus Sprint",
                notes = "Finish planner UI",
                hour12 = 3,
                minute = 15,
                magnitude = TimeMagnitude.MORNING,
                durationMinutes = 90,
                isDone = false
            )
        )
        assertTrue(blockId > 0L)
        val loadedBlock = repo.getPlannerBlocks(todayJdn).first { it.id == blockId }
        assertEquals("Deep Focus Sprint", loadedBlock.title)
        assertEquals(90, loadedBlock.durationMinutes)
        assertFalse(loadedBlock.isDone)

        repo.updatePlannerBlock(loadedBlock.copy(isDone = true, title = "Sprint Complete"))
        val updatedBlock = repo.getPlannerBlocks(todayJdn).first { it.id == blockId }
        assertTrue(updatedBlock.isDone)
        assertEquals("Sprint Complete", updatedBlock.title)

        repo.deletePlannerBlock(blockId)
        assertFalse(repo.getAllPlannerBlocks().any { it.id == blockId })

        // 2. Journal Entry Upsert & Delete
        val entry = JournalEntry(
            dateJdn = todayJdn,
            mood = JournalMood.GRATEFUL,
            title = "Great progress",
            body = "Built Hara Super App features",
            gratitude = "Productive evening"
        )
        repo.upsertJournalEntry(entry)
        val loadedEntry = repo.getJournalEntry(todayJdn)
        assertEquals("Great progress", loadedEntry?.title)
        assertEquals(JournalMood.GRATEFUL, loadedEntry?.mood)

        repo.upsertJournalEntry(entry.copy(mood = JournalMood.ENERGETIC, title = "Updated headline"))
        assertEquals("Updated headline", repo.getJournalEntry(todayJdn)?.title)
        assertEquals(JournalMood.ENERGETIC, repo.getJournalEntry(todayJdn)?.mood)

        repo.deleteJournalEntry(todayJdn)
        assertEquals(null, repo.getJournalEntry(todayJdn))
    }

    @Test
    fun tcAnd07_sqliteDateNotesCrudLifecycle() {
        val repo = AndroidProductivityRepository(context)
        val targetJdn = CalendarCore.etToJdn(25, 2, 2019)

        val insertedId = repo.insertDateNote(
            DateNote(
                dateJdn = targetJdn,
                title = "Clinic Visit",
                content = "Bring lab paperwork",
                colorTag = NoteColorTag.SKY,
                isPinned = false,
                updatedJdn = targetJdn
            )
        )
        assertTrue(insertedId > 0L)

        val dayNotes = repo.getDateNotesForDate(targetJdn)
        val loaded = dayNotes.first { it.id == insertedId }
        assertEquals("Clinic Visit", loaded.title)
        assertEquals("Bring lab paperwork", loaded.content)
        assertEquals(NoteColorTag.SKY, loaded.colorTag)
        assertFalse(loaded.isPinned)

        repo.updateDateNote(
            loaded.copy(
                title = "Morning Clinic Visit",
                colorTag = NoteColorTag.CORAL,
                isPinned = true
            )
        )
        val updated = repo.getDateNotes().first { it.id == insertedId }
        assertEquals("Morning Clinic Visit", updated.title)
        assertEquals(NoteColorTag.CORAL, updated.colorTag)
        assertTrue(updated.isPinned)

        repo.deleteDateNote(insertedId)
        assertFalse(repo.getDateNotesForDate(targetJdn).any { it.id == insertedId })
    }

    @Test
    fun tcAnd08_sqliteBirthdaysCrudLifecycle() {
        val repo = AndroidProductivityRepository(context)
        val bdayId = repo.insertBirthday(
            BirthdayEntry(
                personName = "Kidist Haile",
                relation = BirthdayRelation.FAMILY,
                calendarSystem = CalendarSystem.ETHIOPIAN,
                monthNumber = 3,
                day = 28,
                birthYear = 1992,
                notes = "Loves Jazz vinyl",
                notifyMe = true,
                reminderDaysBefore = listOf(3, 1, 0)
            )
        )
        assertTrue(bdayId > 0L)

        val loaded = repo.getBirthdays().first { it.id == bdayId }
        assertEquals("Kidist Haile", loaded.personName)
        assertEquals(BirthdayRelation.FAMILY, loaded.relation)
        assertEquals(CalendarSystem.ETHIOPIAN, loaded.calendarSystem)
        assertEquals(1992, loaded.birthYear)
        assertEquals(listOf(3, 1, 0), loaded.reminderDaysBefore)

        repo.updateBirthday(
            loaded.copy(
                personName = "Kidist H.",
                calendarSystem = CalendarSystem.GREGORIAN,
                monthNumber = 12,
                day = 9,
                birthYear = null,
                reminderDaysBefore = listOf(1, 0)
            )
        )
        val updated = repo.getBirthdays().first { it.id == bdayId }
        assertEquals("Kidist H.", updated.personName)
        assertEquals(CalendarSystem.GREGORIAN, updated.calendarSystem)
        assertEquals(null, updated.birthYear)
        assertEquals(listOf(1, 0), updated.reminderDaysBefore)

        repo.deleteBirthday(bdayId)
        assertFalse(repo.getBirthdays().any { it.id == bdayId })
    }

    @Test
    fun tcAnd09_sqliteAnniversariesCrudLifecycle() {
        val repo = AndroidProductivityRepository(context)
        val annivId = repo.insertAnniversary(
            AnniversaryEntry(
                title = "Wedding Anniversary",
                subtitle = "Family dinner in Bahir Dar",
                category = AnniversaryCategory.WEDDING,
                calendarSystem = CalendarSystem.ETHIOPIAN,
                monthNumber = 3,
                day = 25,
                originYear = 2012,
                notifyMe = true,
                reminderDaysBefore = listOf(7, 1, 0)
            )
        )
        assertTrue(annivId > 0L)

        val loaded = repo.getAnniversaries().first { it.id == annivId }
        assertEquals("Wedding Anniversary", loaded.title)
        assertEquals(AnniversaryCategory.WEDDING, loaded.category)
        assertEquals(CalendarSystem.ETHIOPIAN, loaded.calendarSystem)
        assertEquals(2012, loaded.originYear)
        assertEquals(listOf(7, 1, 0), loaded.reminderDaysBefore)

        repo.updateAnniversary(
            loaded.copy(
                title = "Golden Milestone",
                category = AnniversaryCategory.FAMILY,
                calendarSystem = CalendarSystem.GREGORIAN,
                monthNumber = 12,
                day = 12,
                originYear = null,
                reminderDaysBefore = listOf(1, 0)
            )
        )
        val updated = repo.getAnniversaries().first { it.id == annivId }
        assertEquals("Golden Milestone", updated.title)
        assertEquals(AnniversaryCategory.FAMILY, updated.category)
        assertEquals(CalendarSystem.GREGORIAN, updated.calendarSystem)
        assertEquals(null, updated.originYear)
        assertEquals(listOf(1, 0), updated.reminderDaysBefore)

        repo.deleteAnniversary(annivId)
        assertFalse(repo.getAnniversaries().any { it.id == annivId })
    }
}
