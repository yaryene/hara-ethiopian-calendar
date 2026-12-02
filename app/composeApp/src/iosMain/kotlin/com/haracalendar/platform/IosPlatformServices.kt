package com.haracalendar.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import com.haracalendar.core.AnniversaryCore
import com.haracalendar.core.BirthdayCore
import com.haracalendar.core.CalendarCore
import com.haracalendar.core.EventRecurrence
import com.haracalendar.core.SmartReminderEngine
import com.haracalendar.model.AnniversaryCategory
import com.haracalendar.model.AnniversaryEntry
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.AppThemeMode
import com.haracalendar.model.AppThemePreset
import com.haracalendar.model.BirthdayEntry
import com.haracalendar.model.BirthdayRelation
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.DateNote
import com.haracalendar.model.EtDate
import com.haracalendar.model.EventImportance
import com.haracalendar.model.EventRepeat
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
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

actual fun currentLocalGcDate(): GcDate {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return GcDate(day = now.dayOfMonth, month1 = now.monthNumber, year = now.year)
}

actual fun currentLocalHour24(): Int {
    return Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
}

actual fun isPastEthiopianDateTime(day: Int, month0: Int, etYear: Int, hour24: Int, minute: Int): Boolean {
    val gc = CalendarCore.ecToGc(EtDate(day, month0, etYear))
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    val targetTuple = listOf(gc.year, gc.month1, gc.day, hour24, minute)
    val nowTuple = listOf(now.year, now.monthNumber, now.dayOfMonth, now.hour, now.minute)
    for (i in targetTuple.indices) {
        if (targetTuple[i] != nowTuple[i]) return targetTuple[i] < nowTuple[i]
    }
    return false
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {}

@Composable
actual fun OnAppResumed(action: () -> Unit) {
    val current by rememberUpdatedState(action)
    DisposableEffect(Unit) {
        val observer = NSNotificationCenter.defaultCenter.addObserverForName(
            name = UIApplicationDidBecomeActiveNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue
        ) { _ -> current() }
        onDispose { NSNotificationCenter.defaultCenter.removeObserver(observer) }
    }
}

@Composable
actual fun SystemBarAppearance(useLightIcons: Boolean) {}

class IosEventRepository : EventRepository {
    private val defaults = NSUserDefaults.standardUserDefaults
    private val key = "hara_user_events_v1"
    private val nextIdKey = "hara_user_events_next_id"

    override fun getAllEvents(): List<UserEvent> {
        val raw = defaults.stringForKey(key) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size < 12) return@mapNotNull null
            UserEvent(
                id = parts[0].toLongOrNull() ?: return@mapNotNull null,
                name = decode(parts[1]),
                place = decode(parts[2]),
                year = parts[3].toIntOrNull() ?: 2019,
                month0 = parts[4].toIntOrNull() ?: 0,
                day = parts[5].toIntOrNull() ?: 1,
                hour = parts[6].toIntOrNull() ?: 3,
                minute = parts[7].toIntOrNull() ?: 0,
                magnitude = TimeMagnitude.fromCode(parts[8].toIntOrNull() ?: 0),
                notifyMe = parts[9] == "1",
                notifyThisYearOnly = parts[10] == "1",
                notified = parts[11] == "1",
                importance = parts.getOrNull(12)?.toIntOrNull()?.let { EventImportance.fromCode(it) }
                    ?: EventImportance.NORMAL,
                reminderOffsetsMinutes = parts.getOrNull(13)
                    ?.split(",")
                    ?.mapNotNull { it.trim().toIntOrNull() }
                    ?.ifEmpty { listOf(0) }
                    ?: listOf(0),
                repeat = EventRepeat.fromCode(parts.getOrNull(14)?.toIntOrNull() ?: 0)
            )
        }
    }

    override fun getEventsForMonth(month0: Int, etYear: Int): List<UserEvent> =
        getAllEvents().filter { ev ->
            (1..CalendarCore.etMonthDays(month0, etYear)).any { EventRecurrence.occursOn(ev, EtDate(it, month0, etYear)) }
        }

    override fun getEventsForDay(day: Int, month0: Int, etYear: Int): List<UserEvent> =
        getAllEvents().filter { EventRecurrence.occursOn(it, EtDate(day, month0, etYear)) }

    override fun insertEvent(event: UserEvent): Long {
        val nextId = defaults.integerForKey(nextIdKey).toLong().coerceAtLeast(0L) + 1L
        defaults.setInteger(nextId, forKey = nextIdKey)
        val updated = getAllEvents() + event.copy(id = nextId)
        persist(updated)
        return nextId
    }

    override fun updateEvent(event: UserEvent) {
        val updated = getAllEvents().map { if (it.id == event.id) event else it }
        persist(updated)
    }

    override fun deleteEvent(id: Long) {
        val updated = getAllEvents().filterNot { it.id == id }
        persist(updated)
    }

    private fun persist(events: List<UserEvent>) {
        val serialized = events.joinToString("\n") { ev ->
            listOf(
                ev.id.toString(),
                encode(ev.name),
                encode(ev.place),
                ev.year.toString(),
                ev.month0.toString(),
                ev.day.toString(),
                ev.hour.toString(),
                ev.minute.toString(),
                ev.magnitude.code.toString(),
                if (ev.notifyMe) "1" else "0",
                if (ev.notifyThisYearOnly) "1" else "0",
                if (ev.notified) "1" else "0",
                ev.importance.code.toString(),
                ev.reminderOffsetsMinutes.distinct().ifEmpty { listOf(0) }.joinToString(","),
                ev.repeat.code.toString()
            ).joinToString("\t")
        }
        defaults.setObject(serialized, forKey = key)
    }

    private fun encode(s: String) = s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")
    private fun decode(s: String) = s.replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\")
}

class IosSettingsRepository : SettingsRepository {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun loadSettings(): AppSettings {
        val hasInit = defaults.boolForKey("hara_prefs_init")
        if (!hasInit) {
            val initial = AppSettings()
            saveSettings(initial)
            defaults.setBool(true, forKey = "hara_prefs_init")
            return initial
        }
        val calRaw = defaults.stringForKey("CALENDAR_SYSTEM_MODE")
        val themeRaw = defaults.stringForKey("THEME_MODE")
        val presetRaw = defaults.stringForKey("THEME_PRESET")
        val langRaw = defaults.stringForKey("APP_LANGUAGE")
        val customPrimary = if (defaults.objectForKey("THEME_CUSTOM_PRIMARY") != null) {
            defaults.integerForKey("THEME_CUSTOM_PRIMARY")
        } else {
            AppThemePreset.ABBAY_GOLD.primaryArgb
        }
        val customAccent = if (defaults.objectForKey("THEME_CUSTOM_ACCENT") != null) {
            defaults.integerForKey("THEME_CUSTOM_ACCENT")
        } else {
            AppThemePreset.ABBAY_GOLD.accentArgb
        }
        return AppSettings(
            useGeezInApp = defaults.boolForKey("DATE_NUMBER_FORMAT"),
            useGeezInWidget = defaults.boolForKey("DATE_NUMBER_FORMAT_YEAR"),
            soundEffectEnabled = defaults.boolForKey("SLIDE_UP_SOUND_EFFECT"),
            dayClickPopupEnabled = defaults.boolForKey("DAY_CLICK_SHOW_DETAIL"),
            eulaAccepted = defaults.boolForKey("USER_READ_AGREED_LICENSE"),
            calendarSystem = CalendarSystem.entries.firstOrNull { it.name == calRaw } ?: CalendarSystem.ETHIOPIAN,
            themeMode = AppThemeMode.entries.firstOrNull { it.name == themeRaw } ?: AppThemeMode.DARK,
            themePreset = AppThemePreset.entries.firstOrNull { it.name == presetRaw } ?: AppThemePreset.ABBAY_GOLD,
            customPrimaryArgb = customPrimary,
            customAccentArgb = customAccent,
            language = AppLanguage.entries.firstOrNull { it.name == langRaw } ?: AppLanguage.AMHARIC
        )
    }

    override fun saveSettings(settings: AppSettings) {
        defaults.setBool(true, forKey = "hara_prefs_init")
        defaults.setBool(settings.useGeezInApp, forKey = "DATE_NUMBER_FORMAT")
        defaults.setBool(settings.useGeezInWidget, forKey = "DATE_NUMBER_FORMAT_YEAR")
        defaults.setBool(settings.soundEffectEnabled, forKey = "SLIDE_UP_SOUND_EFFECT")
        defaults.setBool(settings.dayClickPopupEnabled, forKey = "DAY_CLICK_SHOW_DETAIL")
        defaults.setBool(settings.eulaAccepted, forKey = "USER_READ_AGREED_LICENSE")
        defaults.setObject(settings.calendarSystem.name, forKey = "CALENDAR_SYSTEM_MODE")
        defaults.setObject(settings.themeMode.name, forKey = "THEME_MODE")
        defaults.setObject(settings.themePreset.name, forKey = "THEME_PRESET")
        defaults.setInteger(settings.customPrimaryArgb, forKey = "THEME_CUSTOM_PRIMARY")
        defaults.setInteger(settings.customAccentArgb, forKey = "THEME_CUSTOM_ACCENT")
        defaults.setObject(settings.language.name, forKey = "APP_LANGUAGE")
    }
}

class IosReminderScheduler : ReminderScheduler {
    private val center = UNUserNotificationCenter.currentNotificationCenter()

    override fun scheduleEvent(event: UserEvent) {
        center.requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound
        ) { granted, _ ->
            if (!granted) return@requestAuthorizationWithOptions
            val baseJdn = CalendarCore.etToJdn(event.day, event.month0, event.year)
            val baseHour24 = CalendarCore.to24Hour(event.hour, event.magnitude)
            val offsets = event.reminderOffsetsMinutes.distinct().ifEmpty { listOf(0) }
            offsets.take(8).forEach { offsetMin ->
                val totalMin = (baseHour24 * 60) + event.minute - offsetMin
                val dayShift = if (totalMin >= 0) totalMin / 1440 else -((-totalMin + 1439) / 1440)
                val remMin = ((totalMin % 1440) + 1440) % 1440
                val triggerGc = CalendarCore.jdnToGc(baseJdn + dayShift)
                val comps = NSDateComponents().apply {
                    // Repeating triggers match only on the components that are set
                    when (event.repeat) {
                        EventRepeat.NONE -> {
                            year = triggerGc.year.toLong()
                            month = triggerGc.month1.toLong()
                            day = triggerGc.day.toLong()
                        }
                        // iOS weekdays run 1 = Sunday .. 7 = Saturday
                        EventRepeat.WEEKLY ->
                            weekday = ((CalendarCore.weekdayMon0FromJdn(baseJdn + dayShift) + 1) % 7 + 1).toLong()
                        EventRepeat.DAILY -> Unit
                    }
                    hour = (remMin / 60).toLong()
                    minute = (remMin % 60).toLong()
                    calendar = NSCalendar.currentCalendar
                }
                val leadNote = if (offsetMin > 0) {
                    " (${SmartReminderEngine.formatOffsetLabel(offsetMin, AppLanguage.AMHARIC)})"
                } else {
                    ""
                }
                val placePart = if (event.place.isNotBlank()) " • ${event.place}" else ""
                val content = UNMutableNotificationContent().apply {
                    setTitle("ሓራ ቀን መቁጠሪያ • ${event.importance.amharicLabel}")
                    setBody("${event.name}$placePart$leadNote")
                    setSound(UNNotificationSound.defaultSound())
                }
                val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
                    comps,
                    repeats = event.repeat != EventRepeat.NONE || !event.notifyThisYearOnly
                )
                val req = UNNotificationRequest.requestWithIdentifier(
                    identifier = "hara_event_${event.id}_$offsetMin",
                    content = content,
                    trigger = trigger
                )
                center.addNotificationRequest(req, withCompletionHandler = null)
            }
        }
    }

    override fun cancelEvent(eventId: Long) {
        val ids = listOf("hara_event_$eventId") +
            SmartReminderEngine.AVAILABLE_OFFSET_OPTIONS.map { "hara_event_${eventId}_$it" }
        center.removePendingNotificationRequestsWithIdentifiers(ids)
    }

    override fun rescheduleAllPending(events: List<UserEvent>) {
        events.filter { it.notifyMe && !it.notified }.forEach(::scheduleEvent)
    }

    override fun scheduleBirthday(birthday: BirthdayEntry) {
        if (!birthday.notifyMe || birthday.id <= 0L) return
        val todayEt = CalendarCore.gcToEc(currentLocalGcDate())
        val occ = BirthdayCore.nextOccurrence(birthday, todayEt)
        val ageNote = occ.turningAge?.let { " ($it)" } ?: ""
        scheduleAnnualNotifications(
            prefix = "hara_birthday",
            entryId = birthday.id,
            nextJdn = occ.nextJdn,
            reminderDaysBefore = birthday.reminderDaysBefore,
            title = "የልደት ማስታወሻ • ${birthday.personName}$ageNote",
            body = "${birthday.personName} 🎂"
        )
    }

    override fun cancelBirthday(birthdayId: Long) {
        cancelAnnualIdentifiers("hara_birthday", birthdayId)
    }

    override fun rescheduleAllBirthdays(birthdays: List<BirthdayEntry>) {
        birthdays.filter { it.notifyMe }.forEach(::scheduleBirthday)
    }

    override fun scheduleAnniversary(anniversary: AnniversaryEntry) {
        if (!anniversary.notifyMe || anniversary.id <= 0L) return
        val todayEt = CalendarCore.gcToEc(currentLocalGcDate())
        val occ = AnniversaryCore.nextOccurrence(anniversary, todayEt)
        val yrNote = occ.anniversaryYears?.let { " (${AnniversaryCore.formatOrdinalYears(it, AppLanguage.AMHARIC)})" } ?: ""
        scheduleAnnualNotifications(
            prefix = "hara_anniversary",
            entryId = anniversary.id,
            nextJdn = occ.nextJdn,
            reminderDaysBefore = anniversary.reminderDaysBefore,
            title = "የመታሰቢያ ቀን • ${anniversary.title}$yrNote",
            body = "${anniversary.title} ${anniversary.category.emoji}"
        )
    }

    override fun cancelAnniversary(anniversaryId: Long) {
        cancelAnnualIdentifiers("hara_anniversary", anniversaryId)
    }

    override fun rescheduleAllAnniversaries(anniversaries: List<AnniversaryEntry>) {
        anniversaries.filter { it.notifyMe }.forEach(::scheduleAnniversary)
    }

    private fun scheduleAnnualNotifications(
        prefix: String,
        entryId: Long,
        nextJdn: Int,
        reminderDaysBefore: List<Int>,
        title: String,
        body: String
    ) {
        center.requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound
        ) { granted, _ ->
            if (!granted) return@requestAuthorizationWithOptions
            reminderDaysBefore.distinct().ifEmpty { listOf(0) }.take(4).forEach { daysBefore ->
                val triggerGc = CalendarCore.jdnToGc(nextJdn - daysBefore)
                val comps = NSDateComponents().apply {
                    year = triggerGc.year.toLong()
                    month = triggerGc.month1.toLong()
                    day = triggerGc.day.toLong()
                    hour = 9L
                    minute = 0L
                    calendar = NSCalendar.currentCalendar
                }
                val content = UNMutableNotificationContent().apply {
                    setTitle(title)
                    setBody(body)
                    setSound(UNNotificationSound.defaultSound())
                }
                val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
                    comps,
                    repeats = false
                )
                val req = UNNotificationRequest.requestWithIdentifier(
                    identifier = "${prefix}_${entryId}_$daysBefore",
                    content = content,
                    trigger = trigger
                )
                center.addNotificationRequest(req, withCompletionHandler = null)
            }
        }
    }

    private fun cancelAnnualIdentifiers(prefix: String, entryId: Long) {
        val ids = (BirthdayCore.REMINDER_DAY_OPTIONS + listOf(0, 1, 3, 7, 14)).distinct().map {
            "${prefix}_${entryId}_$it"
        }
        center.removePendingNotificationRequestsWithIdentifiers(ids)
    }
}

class IosSoundPlayer : SoundPlayer {
    override fun playDrawerCue() {
        // Optional subtle audio cue hook on iOS
    }
}

class IosPlatformActions : PlatformActions {
    override fun shareApp() {
        val text = "ይህንን ሓራ ቀን መቁጠሪያ (Hara Calendar) መተግበሪያ ቢጠቀሙበት ጠቃሚ መረጃዎችን ያገኙበታል።"
        val vc = UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
        UIApplication.sharedApplication.keyWindow?.rootViewController?.presentViewController(
            vc,
            animated = true,
            completion = null
        )
    }

    override fun openUrl(url: String) {
        NSURL.URLWithString(url)?.let { nsUrl ->
            UIApplication.sharedApplication.openURL(nsUrl)
        }
    }

    override fun notifyWidgetsUpdated() {}

    override fun showToast(message: String) {
        // Inline status feedback handled in UI; native alert optional
    }
}

fun buildIosDependencies(): AppDependencies = AppDependencies(
    events = IosEventRepository(),
    productivity = IosProductivityRepository(),
    settings = IosSettingsRepository(),
    reminders = IosReminderScheduler(),
    sound = IosSoundPlayer(),
    actions = IosPlatformActions()
)

class IosProductivityRepository : ProductivityRepository {
    private val defaults = NSUserDefaults.standardUserDefaults
    private val todosKey = "hara_todos_v1"
    private val todoNextIdKey = "hara_todos_next_id"
    private val habitsKey = "hara_habits_v1"
    private val habitNextIdKey = "hara_habits_next_id"
    private val plannerKey = "hara_planner_blocks_v1"
    private val plannerNextIdKey = "hara_planner_next_id"
    private val journalKey = "hara_journal_entries_v1"
    private val dateNotesKey = "hara_date_notes_v1"
    private val dateNotesNextIdKey = "hara_date_notes_next_id"
    private val birthdaysKey = "hara_birthdays_v1"
    private val birthdaysNextIdKey = "hara_birthdays_next_id"
    private val anniversariesKey = "hara_anniversaries_v1"
    private val anniversariesNextIdKey = "hara_anniversaries_next_id"

    override fun getTodos(): List<TodoItem> {
        val raw = defaults.stringForKey(todosKey) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size < 8) return@mapNotNull null
            TodoItem(
                id = parts[0].toLongOrNull() ?: return@mapNotNull null,
                title = decode(parts[1]),
                notes = decode(parts[2]),
                priority = TodoPriority.fromCode(parts[3].toIntOrNull() ?: TodoPriority.MEDIUM.code),
                dueJdn = parts[4].toIntOrNull(),
                isCompleted = parts[5] == "1",
                createdJdn = parts[6].toIntOrNull() ?: 0,
                completedJdn = parts[7].toIntOrNull()
            )
        }
    }

    override fun insertTodo(todo: TodoItem): Long {
        val nextId = defaults.integerForKey(todoNextIdKey).toLong().coerceAtLeast(0L) + 1L
        defaults.setInteger(nextId, forKey = todoNextIdKey)
        persistTodos(getTodos() + todo.copy(id = nextId))
        return nextId
    }

    override fun updateTodo(todo: TodoItem) {
        persistTodos(getTodos().map { if (it.id == todo.id) todo else it })
    }

    override fun deleteTodo(id: Long) {
        persistTodos(getTodos().filterNot { it.id == id })
    }

    override fun clearCompletedTodos() {
        persistTodos(getTodos().filterNot { it.isCompleted })
    }

    override fun getHabits(): List<Habit> {
        val raw = defaults.stringForKey(habitsKey) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size < 6) return@mapNotNull null
            val jdns = if (parts[5].isBlank()) {
                emptySet()
            } else {
                parts[5].split(",").mapNotNull { it.toIntOrNull() }.toSet()
            }
            Habit(
                id = parts[0].toLongOrNull() ?: return@mapNotNull null,
                name = decode(parts[1]),
                category = HabitCategory.fromCode(parts[2].toIntOrNull() ?: HabitCategory.HEALTH.code),
                frequency = HabitFrequency.fromCode(parts[3].toIntOrNull() ?: HabitFrequency.DAILY.code),
                createdJdn = parts[4].toIntOrNull() ?: 0,
                completedJdns = jdns
            )
        }
    }

    override fun insertHabit(habit: Habit): Long {
        val nextId = defaults.integerForKey(habitNextIdKey).toLong().coerceAtLeast(0L) + 1L
        defaults.setInteger(nextId, forKey = habitNextIdKey)
        persistHabits(getHabits() + habit.copy(id = nextId))
        return nextId
    }

    override fun updateHabit(habit: Habit) {
        persistHabits(getHabits().map { if (it.id == habit.id) habit else it })
    }

    override fun toggleHabitCheckIn(habitId: Long, jdn: Int) {
        val updated = getHabits().map { habit ->
            if (habit.id != habitId) {
                habit
            } else {
                val nextSet = if (jdn in habit.completedJdns) {
                    habit.completedJdns - jdn
                } else {
                    habit.completedJdns + jdn
                }
                habit.copy(completedJdns = nextSet)
            }
        }
        persistHabits(updated)
    }

    override fun deleteHabit(id: Long) {
        persistHabits(getHabits().filterNot { it.id == id })
    }

    private fun persistTodos(todos: List<TodoItem>) {
        val serialized = todos.joinToString("\n") { t ->
            listOf(
                t.id.toString(),
                encode(t.title),
                encode(t.notes),
                t.priority.code.toString(),
                t.dueJdn?.toString() ?: "",
                if (t.isCompleted) "1" else "0",
                t.createdJdn.toString(),
                t.completedJdn?.toString() ?: ""
            ).joinToString("\t")
        }
        defaults.setObject(serialized, forKey = todosKey)
    }

    private fun persistHabits(habits: List<Habit>) {
        val serialized = habits.joinToString("\n") { h ->
            listOf(
                h.id.toString(),
                encode(h.name),
                h.category.code.toString(),
                h.frequency.code.toString(),
                h.createdJdn.toString(),
                h.completedJdns.sorted().joinToString(",")
            ).joinToString("\t")
        }
        defaults.setObject(serialized, forKey = habitsKey)
    }

    private fun encode(s: String) = s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")
    private fun decode(s: String) = s.replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\")

    override fun getPlannerBlocks(dateJdn: Int): List<PlannerBlock> =
        getAllPlannerBlocks().filter { it.dateJdn == dateJdn }

    override fun getAllPlannerBlocks(): List<PlannerBlock> {
        val raw = defaults.stringForKey(plannerKey) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size < 9) return@mapNotNull null
            PlannerBlock(
                id = parts[0].toLongOrNull() ?: return@mapNotNull null,
                dateJdn = parts[1].toIntOrNull() ?: return@mapNotNull null,
                title = decode(parts[2]),
                notes = decode(parts[3]),
                hour12 = parts[4].toIntOrNull() ?: 3,
                minute = parts[5].toIntOrNull() ?: 0,
                magnitude = TimeMagnitude.fromCode(parts[6].toIntOrNull() ?: 0),
                durationMinutes = parts[7].toIntOrNull() ?: 60,
                isDone = parts[8] == "1"
            )
        }
    }

    override fun insertPlannerBlock(block: PlannerBlock): Long {
        val nextId = defaults.integerForKey(plannerNextIdKey).toLong().coerceAtLeast(0L) + 1L
        defaults.setInteger(nextId, forKey = plannerNextIdKey)
        persistPlannerBlocks(getAllPlannerBlocks() + block.copy(id = nextId))
        return nextId
    }

    override fun updatePlannerBlock(block: PlannerBlock) {
        persistPlannerBlocks(getAllPlannerBlocks().map { if (it.id == block.id) block else it })
    }

    override fun deletePlannerBlock(id: Long) {
        persistPlannerBlocks(getAllPlannerBlocks().filterNot { it.id == id })
    }

    override fun getJournalEntries(): List<JournalEntry> {
        val raw = defaults.stringForKey(journalKey) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size < 5) return@mapNotNull null
            JournalEntry(
                dateJdn = parts[0].toIntOrNull() ?: return@mapNotNull null,
                mood = JournalMood.fromCode(parts[1].toIntOrNull() ?: 0),
                title = decode(parts[2]),
                body = decode(parts[3]),
                gratitude = decode(parts[4])
            )
        }.sortedByDescending { it.dateJdn }
    }

    override fun getJournalEntry(dateJdn: Int): JournalEntry? =
        getJournalEntries().firstOrNull { it.dateJdn == dateJdn }

    override fun upsertJournalEntry(entry: JournalEntry) {
        val updated = getJournalEntries().filterNot { it.dateJdn == entry.dateJdn } + entry
        persistJournalEntries(updated)
    }

    override fun deleteJournalEntry(dateJdn: Int) {
        persistJournalEntries(getJournalEntries().filterNot { it.dateJdn == dateJdn })
    }

    override fun getDateNotes(): List<DateNote> {
        val raw = defaults.stringForKey(dateNotesKey) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size < 7) return@mapNotNull null
            DateNote(
                id = parts[0].toLongOrNull() ?: return@mapNotNull null,
                dateJdn = parts[1].toIntOrNull() ?: return@mapNotNull null,
                title = decode(parts[2]),
                content = decode(parts[3]),
                colorTag = NoteColorTag.fromCode(parts[4].toIntOrNull() ?: 0),
                isPinned = parts[5] == "1",
                updatedJdn = parts[6].toIntOrNull() ?: 0
            )
        }.sortedWith(
            compareByDescending<DateNote> { it.isPinned }
                .thenByDescending { it.dateJdn }
                .thenByDescending { it.updatedJdn }
                .thenByDescending { it.id }
        )
    }

    override fun getDateNotesForDate(dateJdn: Int): List<DateNote> =
        getDateNotes().filter { it.dateJdn == dateJdn }

    override fun insertDateNote(note: DateNote): Long {
        val nextId = defaults.integerForKey(dateNotesNextIdKey).toLong().coerceAtLeast(0L) + 1L
        defaults.setInteger(nextId, forKey = dateNotesNextIdKey)
        persistDateNotes(getDateNotes() + note.copy(id = nextId))
        return nextId
    }

    override fun updateDateNote(note: DateNote) {
        persistDateNotes(getDateNotes().map { if (it.id == note.id) note else it })
    }

    override fun deleteDateNote(id: Long) {
        persistDateNotes(getDateNotes().filterNot { it.id == id })
    }

    private fun persistDateNotes(notes: List<DateNote>) {
        val serialized = notes.joinToString("\n") { n ->
            listOf(
                n.id.toString(),
                n.dateJdn.toString(),
                encode(n.title),
                encode(n.content),
                n.colorTag.code.toString(),
                if (n.isPinned) "1" else "0",
                n.updatedJdn.toString()
            ).joinToString("\t")
        }
        defaults.setObject(serialized, forKey = dateNotesKey)
    }

    private fun persistPlannerBlocks(blocks: List<PlannerBlock>) {
        val serialized = blocks.joinToString("\n") { b ->
            listOf(
                b.id.toString(),
                b.dateJdn.toString(),
                encode(b.title),
                encode(b.notes),
                b.hour12.toString(),
                b.minute.toString(),
                b.magnitude.code.toString(),
                b.durationMinutes.toString(),
                if (b.isDone) "1" else "0"
            ).joinToString("\t")
        }
        defaults.setObject(serialized, forKey = plannerKey)
    }

    private fun persistJournalEntries(entries: List<JournalEntry>) {
        val serialized = entries.joinToString("\n") { e ->
            listOf(
                e.dateJdn.toString(),
                e.mood.code.toString(),
                encode(e.title),
                encode(e.body),
                encode(e.gratitude)
            ).joinToString("\t")
        }
        defaults.setObject(serialized, forKey = journalKey)
    }

    override fun getBirthdays(): List<BirthdayEntry> {
        val raw = defaults.stringForKey(birthdaysKey) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size < 10) return@mapNotNull null
            val calSys = CalendarSystem.entries.firstOrNull { it.name == parts[3] }
                ?: CalendarSystem.ETHIOPIAN
            val days = parts[9].split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .ifEmpty { listOf(0) }
            BirthdayEntry(
                id = parts[0].toLongOrNull() ?: return@mapNotNull null,
                personName = decode(parts[1]),
                relation = BirthdayRelation.fromCode(parts[2].toIntOrNull() ?: 0),
                calendarSystem = calSys,
                monthNumber = parts[4].toIntOrNull() ?: 1,
                day = parts[5].toIntOrNull() ?: 1,
                birthYear = parts[6].toIntOrNull(),
                notes = decode(parts[7]),
                notifyMe = parts[8] == "1",
                reminderDaysBefore = days
            )
        }.sortedBy { it.personName.lowercase() }
    }

    override fun insertBirthday(entry: BirthdayEntry): Long {
        val nextId = defaults.integerForKey(birthdaysNextIdKey).toLong().coerceAtLeast(0L) + 1L
        defaults.setInteger(nextId, forKey = birthdaysNextIdKey)
        persistBirthdays(getBirthdays() + entry.copy(id = nextId))
        return nextId
    }

    override fun updateBirthday(entry: BirthdayEntry) {
        persistBirthdays(getBirthdays().map { if (it.id == entry.id) entry else it })
    }

    override fun deleteBirthday(id: Long) {
        persistBirthdays(getBirthdays().filterNot { it.id == id })
    }

    private fun persistBirthdays(entries: List<BirthdayEntry>) {
        val serialized = entries.joinToString("\n") { b ->
            listOf(
                b.id.toString(),
                encode(b.personName),
                b.relation.code.toString(),
                b.calendarSystem.name,
                b.monthNumber.toString(),
                b.day.toString(),
                b.birthYear?.toString() ?: "",
                encode(b.notes),
                if (b.notifyMe) "1" else "0",
                b.reminderDaysBefore.distinct().ifEmpty { listOf(0) }.joinToString(",")
            ).joinToString("\t")
        }
        defaults.setObject(serialized, forKey = birthdaysKey)
    }

    override fun getAnniversaries(): List<AnniversaryEntry> {
        val raw = defaults.stringForKey(anniversariesKey) ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size < 10) return@mapNotNull null
            val calSys = CalendarSystem.entries.firstOrNull { it.name == parts[4] }
                ?: CalendarSystem.ETHIOPIAN
            val days = parts[9].split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .ifEmpty { listOf(0) }
            AnniversaryEntry(
                id = parts[0].toLongOrNull() ?: return@mapNotNull null,
                title = decode(parts[1]),
                subtitle = decode(parts[2]),
                category = AnniversaryCategory.fromCode(parts[3].toIntOrNull() ?: 4),
                calendarSystem = calSys,
                monthNumber = parts[5].toIntOrNull() ?: 1,
                day = parts[6].toIntOrNull() ?: 1,
                originYear = parts[7].toIntOrNull(),
                notifyMe = parts[8] == "1",
                reminderDaysBefore = days
            )
        }.sortedBy { it.title.lowercase() }
    }

    override fun insertAnniversary(entry: AnniversaryEntry): Long {
        val nextId = defaults.integerForKey(anniversariesNextIdKey).toLong().coerceAtLeast(0L) + 1L
        defaults.setInteger(nextId, forKey = anniversariesNextIdKey)
        persistAnniversaries(getAnniversaries() + entry.copy(id = nextId))
        return nextId
    }

    override fun updateAnniversary(entry: AnniversaryEntry) {
        persistAnniversaries(getAnniversaries().map { if (it.id == entry.id) entry else it })
    }

    override fun deleteAnniversary(id: Long) {
        persistAnniversaries(getAnniversaries().filterNot { it.id == id })
    }

    private fun persistAnniversaries(entries: List<AnniversaryEntry>) {
        val serialized = entries.joinToString("\n") { a ->
            listOf(
                a.id.toString(),
                encode(a.title),
                encode(a.subtitle),
                a.category.code.toString(),
                a.calendarSystem.name,
                a.monthNumber.toString(),
                a.day.toString(),
                a.originYear?.toString() ?: "",
                if (a.notifyMe) "1" else "0",
                a.reminderDaysBefore.distinct().ifEmpty { listOf(0) }.joinToString(",")
            ).joinToString("\t")
        }
        defaults.setObject(serialized, forKey = anniversariesKey)
    }
}
