package com.haracalendar.platform

import androidx.compose.runtime.Composable
import com.haracalendar.model.AnniversaryEntry
import com.haracalendar.model.AppSettings
import com.haracalendar.model.BirthdayEntry
import com.haracalendar.model.DateNote
import com.haracalendar.model.GcDate
import com.haracalendar.model.Habit
import com.haracalendar.model.JournalEntry
import com.haracalendar.model.PlannerBlock
import com.haracalendar.model.TodoItem
import com.haracalendar.model.UserEvent

interface EventRepository {
    fun getAllEvents(): List<UserEvent>
    fun getEventsForMonth(month0: Int, etYear: Int): List<UserEvent>
    fun getEventsForDay(day: Int, month0: Int, etYear: Int): List<UserEvent>
    fun insertEvent(event: UserEvent): Long
    fun updateEvent(event: UserEvent)
    fun deleteEvent(id: Long)
}

interface ProductivityRepository {
    fun getTodos(): List<TodoItem>
    fun insertTodo(todo: TodoItem): Long
    fun updateTodo(todo: TodoItem)
    fun deleteTodo(id: Long)
    fun clearCompletedTodos()
    fun getHabits(): List<Habit>
    fun insertHabit(habit: Habit): Long
    fun updateHabit(habit: Habit)
    fun toggleHabitCheckIn(habitId: Long, jdn: Int)
    fun deleteHabit(id: Long)
    fun getPlannerBlocks(dateJdn: Int): List<PlannerBlock>
    fun getAllPlannerBlocks(): List<PlannerBlock>
    fun insertPlannerBlock(block: PlannerBlock): Long
    fun updatePlannerBlock(block: PlannerBlock)
    fun deletePlannerBlock(id: Long)
    fun getJournalEntries(): List<JournalEntry>
    fun getJournalEntry(dateJdn: Int): JournalEntry?
    fun upsertJournalEntry(entry: JournalEntry)
    fun deleteJournalEntry(dateJdn: Int)
    fun getDateNotes(): List<DateNote>
    fun getDateNotesForDate(dateJdn: Int): List<DateNote>
    fun insertDateNote(note: DateNote): Long
    fun updateDateNote(note: DateNote)
    fun deleteDateNote(id: Long)
    fun getBirthdays(): List<BirthdayEntry>
    fun insertBirthday(entry: BirthdayEntry): Long
    fun updateBirthday(entry: BirthdayEntry)
    fun deleteBirthday(id: Long)
    fun getAnniversaries(): List<AnniversaryEntry>
    fun insertAnniversary(entry: AnniversaryEntry): Long
    fun updateAnniversary(entry: AnniversaryEntry)
    fun deleteAnniversary(id: Long)
}

interface SettingsRepository {
    fun loadSettings(): AppSettings
    fun saveSettings(settings: AppSettings)
}

interface ReminderScheduler {
    fun scheduleEvent(event: UserEvent)
    fun cancelEvent(eventId: Long)
    fun rescheduleAllPending(events: List<UserEvent>)
    fun scheduleBirthday(birthday: BirthdayEntry)
    fun cancelBirthday(birthdayId: Long)
    fun rescheduleAllBirthdays(birthdays: List<BirthdayEntry>)
    fun scheduleAnniversary(anniversary: AnniversaryEntry)
    fun cancelAnniversary(anniversaryId: Long)
    fun rescheduleAllAnniversaries(anniversaries: List<AnniversaryEntry>)
}

interface SoundPlayer {
    fun playDrawerCue()
}

interface PlatformActions {
    fun shareApp()
    fun openUrl(url: String)
    fun notifyWidgetsUpdated()
    fun showToast(message: String)
}

class AppDependencies(
    val events: EventRepository,
    val productivity: ProductivityRepository,
    val settings: SettingsRepository,
    val reminders: ReminderScheduler,
    val sound: SoundPlayer,
    val actions: PlatformActions
)

expect fun currentLocalGcDate(): GcDate
expect fun currentLocalHour24(): Int
expect fun isPastEthiopianDateTime(day: Int, month0: Int, etYear: Int, hour24: Int, minute: Int): Boolean

/** Intercepts the Android system Back action. No-op on iOS, which has no such action. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean = true, onBack: () -> Unit)

/** Runs [action] every time the app returns to the foreground. */
@Composable
expect fun OnAppResumed(action: () -> Unit)

@Composable
expect fun SystemBarAppearance(useLightIcons: Boolean)
