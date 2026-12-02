package com.haracalendar.platform

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.view.SoundEffectConstants
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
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
import com.haracalendar.receiver.AlarmReceiver
import com.haracalendar.widget.WidgetRefresher
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.Calendar

actual fun currentLocalGcDate(): GcDate {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return GcDate(day = now.dayOfMonth, month1 = now.monthNumber, year = now.year)
}

actual fun currentLocalHour24(): Int {
    return Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).hour
}

actual fun isPastEthiopianDateTime(day: Int, month0: Int, etYear: Int, hour24: Int, minute: Int): Boolean {
    val gc = CalendarCore.ecToGc(EtDate(day, month0, etYear))
    val target = Calendar.getInstance().apply {
        set(gc.year, gc.month1 - 1, gc.day, hour24, minute, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return target.timeInMillis < System.currentTimeMillis()
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = BackHandler(enabled, onBack)

@Composable
actual fun OnAppResumed(action: () -> Unit) {
    val current by rememberUpdatedState(action)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) current()
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
}

@Composable
actual fun SystemBarAppearance(useLightIcons: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            var ctx = view.context
            while (ctx is ContextWrapper && ctx !is Activity) {
                ctx = ctx.baseContext
            }
            val window = (ctx as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useLightIcons
            controller.isAppearanceLightNavigationBars = !useLightIcons
        }
    }
}

class HaraDbHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_USER_EVENTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                place TEXT,
                year INTEGER,
                month INTEGER,
                day INTEGER,
                hour INTEGER,
                minute INTEGER,
                magnitude INTEGER,
                notifyme INTEGER,
                notify_this_year_only INTEGER,
                notified INTEGER,
                url TEXT,
                importance INTEGER NOT NULL DEFAULT 1,
                reminder_offsets TEXT NOT NULL DEFAULT '0',
                repeat_rule INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_TODOS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                notes TEXT NOT NULL,
                priority INTEGER NOT NULL,
                due_jdn INTEGER,
                is_completed INTEGER NOT NULL,
                created_jdn INTEGER NOT NULL,
                completed_jdn INTEGER
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_HABITS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category INTEGER NOT NULL,
                frequency INTEGER NOT NULL,
                created_jdn INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_HABIT_LOGS (
                habit_id INTEGER NOT NULL,
                jdn INTEGER NOT NULL,
                PRIMARY KEY (habit_id, jdn)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_PLANNER_BLOCKS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date_jdn INTEGER NOT NULL,
                title TEXT NOT NULL,
                notes TEXT NOT NULL,
                hour12 INTEGER NOT NULL,
                minute INTEGER NOT NULL,
                magnitude INTEGER NOT NULL,
                duration_minutes INTEGER NOT NULL,
                is_done INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_JOURNAL_ENTRIES (
                date_jdn INTEGER PRIMARY KEY,
                mood INTEGER NOT NULL,
                title TEXT NOT NULL,
                body TEXT NOT NULL,
                gratitude TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_DATE_NOTES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date_jdn INTEGER NOT NULL,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                color_tag INTEGER NOT NULL,
                is_pinned INTEGER NOT NULL,
                updated_jdn INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_BIRTHDAYS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                person_name TEXT NOT NULL,
                relation INTEGER NOT NULL,
                calendar_system TEXT NOT NULL,
                month_number INTEGER NOT NULL,
                day INTEGER NOT NULL,
                birth_year INTEGER,
                notes TEXT NOT NULL,
                notify_me INTEGER NOT NULL,
                reminder_days TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_ANNIVERSARIES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                subtitle TEXT NOT NULL,
                category INTEGER NOT NULL,
                calendar_system TEXT NOT NULL,
                month_number INTEGER NOT NULL,
                day INTEGER NOT NULL,
                origin_year INTEGER,
                notify_me INTEGER NOT NULL,
                reminder_days TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onCreate(db)
        ensureEventSmartColumns(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        ensureEventSmartColumns(db)
    }

    private fun ensureEventSmartColumns(db: SQLiteDatabase) {
        val existingCols = mutableSetOf<String>()
        db.rawQuery("PRAGMA table_info($TABLE_USER_EVENTS)", null).use { c ->
            while (c.moveToNext()) {
                val colNameIdx = c.getColumnIndex("name")
                if (colNameIdx >= 0) existingCols.add(c.getString(colNameIdx))
            }
        }
        if ("importance" !in existingCols) {
            db.execSQL("ALTER TABLE $TABLE_USER_EVENTS ADD COLUMN importance INTEGER NOT NULL DEFAULT 1")
        }
        if ("reminder_offsets" !in existingCols) {
            db.execSQL("ALTER TABLE $TABLE_USER_EVENTS ADD COLUMN reminder_offsets TEXT NOT NULL DEFAULT '0'")
        }
        if ("repeat_rule" !in existingCols) {
            db.execSQL("ALTER TABLE $TABLE_USER_EVENTS ADD COLUMN repeat_rule INTEGER NOT NULL DEFAULT 0")
        }
    }

    companion object {
        const val DB_NAME = "USER_EVENT_DATABASE"
        const val DB_VERSION = 8
        const val TABLE_USER_EVENTS = "USER_EVENT_TABLE"
        const val TABLE_TODOS = "TODO_ITEMS_TABLE"
        const val TABLE_HABITS = "HABITS_TABLE"
        const val TABLE_HABIT_LOGS = "HABIT_LOGS_TABLE"
        const val TABLE_PLANNER_BLOCKS = "PLANNER_BLOCKS_TABLE"
        const val TABLE_JOURNAL_ENTRIES = "JOURNAL_ENTRIES_TABLE"
        const val TABLE_DATE_NOTES = "DATE_NOTES_TABLE"
        const val TABLE_BIRTHDAYS = "BIRTHDAYS_TABLE"
        const val TABLE_ANNIVERSARIES = "ANNIVERSARIES_TABLE"
    }
}

class AndroidEventRepository(context: Context) : EventRepository {
    private val helper = HaraDbHelper(context.applicationContext)

    override fun getAllEvents(): List<UserEvent> {
        val list = mutableListOf<UserEvent>()
        val db = helper.readableDatabase
        db.rawQuery(
            "SELECT id, name, place, year, month, day, hour, minute, magnitude, notifyme, notify_this_year_only, notified, importance, reminder_offsets, repeat_rule FROM ${HaraDbHelper.TABLE_USER_EVENTS} ORDER BY year DESC, month ASC, day ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val rawOffsets = c.getString(13).orEmpty()
                val parsedOffsets = rawOffsets.split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .ifEmpty { listOf(0) }
                list.add(
                    UserEvent(
                        id = c.getLong(0),
                        name = c.getString(1).orEmpty(),
                        place = c.getString(2).orEmpty(),
                        year = c.getInt(3),
                        month0 = c.getInt(4),
                        day = c.getInt(5),
                        hour = c.getInt(6),
                        minute = c.getInt(7),
                        magnitude = TimeMagnitude.fromCode(c.getInt(8)),
                        notifyMe = c.getInt(9) == 1,
                        notifyThisYearOnly = c.getInt(10) == 1,
                        notified = c.getInt(11) == 1,
                        importance = EventImportance.fromCode(c.getInt(12)),
                        reminderOffsetsMinutes = parsedOffsets,
                        repeat = EventRepeat.fromCode(c.getInt(14))
                    )
                )
            }
        }
        return list
    }

    override fun getEventsForMonth(month0: Int, etYear: Int): List<UserEvent> =
        getAllEvents().filter { ev ->
            (1..CalendarCore.etMonthDays(month0, etYear)).any { EventRecurrence.occursOn(ev, EtDate(it, month0, etYear)) }
        }

    override fun getEventsForDay(day: Int, month0: Int, etYear: Int): List<UserEvent> =
        getAllEvents().filter { EventRecurrence.occursOn(it, EtDate(day, month0, etYear)) }

    override fun insertEvent(event: UserEvent): Long {
        val values = toContentValues(event)
        return helper.writableDatabase.insert(HaraDbHelper.TABLE_USER_EVENTS, null, values)
    }

    override fun updateEvent(event: UserEvent) {
        val values = toContentValues(event)
        helper.writableDatabase.update(
            HaraDbHelper.TABLE_USER_EVENTS,
            values,
            "id = ?",
            arrayOf(event.id.toString())
        )
    }

    override fun deleteEvent(id: Long) {
        helper.writableDatabase.delete(
            HaraDbHelper.TABLE_USER_EVENTS,
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun markNotified(id: Long) {
        val values = ContentValues().apply { put("notified", 1) }
        helper.writableDatabase.update(
            HaraDbHelper.TABLE_USER_EVENTS,
            values,
            "id = ?",
            arrayOf(id.toString())
        )
    }

    private fun toContentValues(event: UserEvent) = ContentValues().apply {
        put("name", event.name)
        put("place", event.place)
        put("year", event.year)
        put("month", event.month0)
        put("day", event.day)
        put("hour", event.hour)
        put("minute", event.minute)
        put("magnitude", event.magnitude.code)
        put("notifyme", if (event.notifyMe) 1 else 0)
        put("notify_this_year_only", if (event.notifyThisYearOnly) 1 else 0)
        put("notified", if (event.notified) 1 else 0)
        put("url", "")
        put("importance", event.importance.code)
        put("reminder_offsets", event.reminderOffsetsMinutes.distinct().ifEmpty { listOf(0) }.joinToString(","))
        put("repeat_rule", event.repeat.code)
    }
}

class AndroidSettingsRepository(context: Context) : SettingsRepository {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadSettings(): AppSettings {
        val calRaw = prefs.getString(KEY_CALENDAR_SYSTEM, CalendarSystem.ETHIOPIAN.name)
        val themeRaw = prefs.getString(KEY_THEME_MODE, AppThemeMode.DARK.name)
        val presetRaw = prefs.getString(KEY_THEME_PRESET, AppThemePreset.ABBAY_GOLD.name)
        val langRaw = prefs.getString(KEY_LANGUAGE, AppLanguage.AMHARIC.name)
        return AppSettings(
            useGeezInApp = prefs.getBoolean(KEY_GEEZ_APP, true),
            useGeezInWidget = prefs.getBoolean(KEY_GEEZ_WIDGET, true),
            soundEffectEnabled = prefs.getBoolean(KEY_SOUND, false),
            dayClickPopupEnabled = prefs.getBoolean(KEY_DAY_POPUP, true),
            eulaAccepted = prefs.getBoolean(KEY_EULA, false),
            calendarSystem = CalendarSystem.entries.firstOrNull { it.name == calRaw } ?: CalendarSystem.ETHIOPIAN,
            themeMode = AppThemeMode.entries.firstOrNull { it.name == themeRaw } ?: AppThemeMode.DARK,
            themePreset = AppThemePreset.entries.firstOrNull { it.name == presetRaw } ?: AppThemePreset.ABBAY_GOLD,
            customPrimaryArgb = prefs.getLong(KEY_CUSTOM_PRIMARY, AppThemePreset.ABBAY_GOLD.primaryArgb),
            customAccentArgb = prefs.getLong(KEY_CUSTOM_ACCENT, AppThemePreset.ABBAY_GOLD.accentArgb),
            language = AppLanguage.entries.firstOrNull { it.name == langRaw } ?: AppLanguage.AMHARIC
        )
    }

    override fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_GEEZ_APP, settings.useGeezInApp)
            .putBoolean(KEY_GEEZ_WIDGET, settings.useGeezInWidget)
            .putBoolean(KEY_SOUND, settings.soundEffectEnabled)
            .putBoolean(KEY_DAY_POPUP, settings.dayClickPopupEnabled)
            .putBoolean(KEY_EULA, settings.eulaAccepted)
            .putString(KEY_CALENDAR_SYSTEM, settings.calendarSystem.name)
            .putString(KEY_THEME_MODE, settings.themeMode.name)
            .putString(KEY_THEME_PRESET, settings.themePreset.name)
            .putLong(KEY_CUSTOM_PRIMARY, settings.customPrimaryArgb)
            .putLong(KEY_CUSTOM_ACCENT, settings.customAccentArgb)
            .putString(KEY_LANGUAGE, settings.language.name)
            .apply()
    }

    companion object {
        const val PREFS_NAME = "com.haracalendar.app.PREFS"
        const val KEY_GEEZ_APP = "DATE_NUMBER_FORMAT"
        const val KEY_GEEZ_WIDGET = "DATE_NUMBER_FORMAT_YEAR"
        const val KEY_SOUND = "SLIDE_UP_SOUND_EFFECT"
        const val KEY_DAY_POPUP = "DAY_CLICK_SHOW_DETAIL"
        const val KEY_EULA = "USER_READ_AGREED_LICENSE"
        const val KEY_CALENDAR_SYSTEM = "CALENDAR_SYSTEM_MODE"
        const val KEY_THEME_MODE = "THEME_MODE"
        const val KEY_THEME_PRESET = "THEME_PRESET"
        const val KEY_CUSTOM_PRIMARY = "THEME_CUSTOM_PRIMARY"
        const val KEY_CUSTOM_ACCENT = "THEME_CUSTOM_ACCENT"
        const val KEY_LANGUAGE = "APP_LANGUAGE"
    }
}

class AndroidReminderScheduler(private val context: Context) : ReminderScheduler {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private companion object {
        const val MAX_OFFSETS = 8
    }

    override fun scheduleEvent(event: UserEvent) {
        if (!event.notifyMe) return
        val hour24 = CalendarCore.to24Hour(event.hour, event.magnitude)
        fun startMillis(jdn: Int): Long {
            val gc = CalendarCore.jdnToGc(jdn)
            return Calendar.getInstance().apply {
                set(gc.year, gc.month1 - 1, gc.day, hour24, event.minute, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
        val startJdn = EventRecurrence.startJdn(event)
        val period = event.repeat.periodDays
        val today = currentLocalGcDate()
        // Look one period back: an "Evening" event can still lie ahead on the day after its date
        val firstJdn = if (period == 0) startJdn else {
            EventRecurrence.nextRepeatJdn(event, CalendarCore.gcToJdn(today.day, today.month1, today.year) - period)
        }
        val nowMillis = System.currentTimeMillis()
        val offsets = event.reminderOffsetsMinutes.distinct().ifEmpty { listOf(0) }

        offsets.take(MAX_OFFSETS).forEachIndexed { idx, offsetMin ->
            var occurrenceJdn = firstJdn
            var triggerMillis = startMillis(occurrenceJdn) - offsetMin * 60_000L
            while (period > 0 && triggerMillis <= nowMillis) {
                occurrenceJdn += period
                triggerMillis = startMillis(occurrenceJdn) - offsetMin * 60_000L
            }
            if (triggerMillis <= nowMillis) return@forEachIndexed

            val importanceTag = event.importance.amharicLabel
            val leadNote = if (offsetMin > 0) {
                " (${SmartReminderEngine.formatOffsetLabel(offsetMin, AppLanguage.AMHARIC)})"
            } else {
                ""
            }
            val placePart = if (event.place.isNotBlank()) " • ${event.place}" else ""
            val body = "${event.name}$placePart$leadNote"

            val intent = Intent(appContext, AlarmReceiver::class.java).apply {
                putExtra(AlarmReceiver.EXTRA_EVENT_ID, event.id)
                putExtra(AlarmReceiver.EXTRA_TITLE, "ሓራ ቀን መቁጠሪያ • $importanceTag")
                putExtra(AlarmReceiver.EXTRA_MESSAGE, body)
            }
            // Alternate between two slots so arming the next occurrence never replaces an alarm
            // that is already due but that Android has not delivered yet
            val slot = if (period > 0) ((occurrenceJdn - startJdn) / period) % 2 else 0
            val requestCode = (event.id.toInt() * 100) + slot * MAX_OFFSETS + idx
            val pi = PendingIntent.getBroadcast(
                appContext,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                scheduleExactOrFallback(triggerMillis, pi)
            } catch (_: SecurityException) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        }
    }

    override fun cancelEvent(eventId: Long) {
        val intent = Intent(appContext, AlarmReceiver::class.java)
        val reqCodes = listOf(eventId.toInt()) + (0 until 2 * MAX_OFFSETS).map { (eventId.toInt() * 100) + it }
        reqCodes.forEach { rc ->
            val pi = PendingIntent.getBroadcast(
                appContext,
                rc,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
    }

    override fun rescheduleAllPending(events: List<UserEvent>) {
        events.filter { it.notifyMe && !it.notified }.forEach(::scheduleEvent)
    }

    override fun scheduleBirthday(birthday: BirthdayEntry) {
        if (!birthday.notifyMe || birthday.id <= 0L) return
        val todayEt = CalendarCore.gcToEc(currentLocalGcDate())
        val occ = BirthdayCore.nextOccurrence(birthday, todayEt)
        val ageNote = occ.turningAge?.let { " ($it)" } ?: ""
        scheduleAnnualMorningAlarms(
            baseCode = 500_000,
            entryId = birthday.id,
            nextJdn = occ.nextJdn,
            reminderDaysBefore = birthday.reminderDaysBefore,
            title = "የልደት ማስታወሻ • ${birthday.personName}$ageNote",
            messageBuilder = { daysBefore ->
                val whenNote = when (daysBefore) {
                    0 -> "ዛሬ ነው! 🎂"
                    1 -> "ነገ ነው 🎂"
                    else -> "ከ$daysBefore ቀናት በኋላ 🎂"
                }
                "${birthday.personName} ልደት $whenNote"
            }
        )
    }

    override fun cancelBirthday(birthdayId: Long) {
        cancelAnnualRequestRange(baseCode = 500_000, entryId = birthdayId)
    }

    override fun rescheduleAllBirthdays(birthdays: List<BirthdayEntry>) {
        birthdays.filter { it.notifyMe }.forEach(::scheduleBirthday)
    }

    override fun scheduleAnniversary(anniversary: AnniversaryEntry) {
        if (!anniversary.notifyMe || anniversary.id <= 0L) return
        val todayEt = CalendarCore.gcToEc(currentLocalGcDate())
        val occ = AnniversaryCore.nextOccurrence(anniversary, todayEt)
        val yrNote = occ.anniversaryYears?.let { " (${AnniversaryCore.formatOrdinalYears(it, AppLanguage.AMHARIC)})" } ?: ""
        scheduleAnnualMorningAlarms(
            baseCode = 600_000,
            entryId = anniversary.id,
            nextJdn = occ.nextJdn,
            reminderDaysBefore = anniversary.reminderDaysBefore,
            title = "የመታሰቢያ ቀን • ${anniversary.title}$yrNote",
            messageBuilder = { daysBefore ->
                val whenNote = when (daysBefore) {
                    0 -> "ዛሬ ነው! ${anniversary.category.emoji}"
                    1 -> "ነገ ነው ${anniversary.category.emoji}"
                    else -> "ከ$daysBefore ቀናት በኋላ ${anniversary.category.emoji}"
                }
                "${anniversary.title} $whenNote"
            }
        )
    }

    override fun cancelAnniversary(anniversaryId: Long) {
        cancelAnnualRequestRange(baseCode = 600_000, entryId = anniversaryId)
    }

    override fun rescheduleAllAnniversaries(anniversaries: List<AnniversaryEntry>) {
        anniversaries.filter { it.notifyMe }.forEach(::scheduleAnniversary)
    }

    private fun scheduleAnnualMorningAlarms(
        baseCode: Int,
        entryId: Long,
        nextJdn: Int,
        reminderDaysBefore: List<Int>,
        title: String,
        messageBuilder: (Int) -> String
    ) {
        val nowMillis = System.currentTimeMillis()
        val daysList = reminderDaysBefore.distinct().ifEmpty { listOf(0) }
        daysList.take(4).forEachIndexed { idx, daysBefore ->
            val targetGc = CalendarCore.jdnToGc(nextJdn - daysBefore)
            val cal = Calendar.getInstance().apply {
                set(targetGc.year, targetGc.month1 - 1, targetGc.day, 9, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val triggerMillis = cal.timeInMillis
            if (triggerMillis <= nowMillis) return@forEachIndexed

            val intent = Intent(appContext, AlarmReceiver::class.java).apply {
                putExtra(AlarmReceiver.EXTRA_EVENT_ID, -entryId)
                putExtra(AlarmReceiver.EXTRA_NOTIFICATION_ID, baseCode + entryId.toInt())
                putExtra(AlarmReceiver.EXTRA_TITLE, title)
                putExtra(AlarmReceiver.EXTRA_MESSAGE, messageBuilder(daysBefore))
            }
            val requestCode = baseCode + (entryId.toInt() * 10) + idx
            val pi = PendingIntent.getBroadcast(
                appContext,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                scheduleExactOrFallback(triggerMillis, pi)
            } catch (_: SecurityException) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        }
    }

    private fun cancelAnnualRequestRange(baseCode: Int, entryId: Long) {
        val intent = Intent(appContext, AlarmReceiver::class.java)
        (0 until 4).forEach { idx ->
            val rc = baseCode + (entryId.toInt() * 10) + idx
            val pi = PendingIntent.getBroadcast(
                appContext,
                rc,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
    }

    private fun scheduleExactOrFallback(triggerMillis: Long, pi: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        }
    }
}

class AndroidSoundPlayer(private val context: Context) : SoundPlayer {
    private val appContext = context.applicationContext

    override fun playDrawerCue() {
        try {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.playSoundEffect(SoundEffectConstants.CLICK)
        } catch (_: Throwable) {
        }
    }
}

class AndroidPlatformActions(private val context: Context) : PlatformActions {
    private val appContext = context.applicationContext

    override fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Hara Calendar • ሓራ ቀን መቁጠሪያ")
            putExtra(Intent.EXTRA_TEXT, "ይህንን ሓራ ቀን መቁጠሪያ (Hara Calendar) መተግበሪያ ቢጠቀሙበት ጠቃሚ መረጃዎችን ያገኙበታል።")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, "ማጋሪያ ይምረጡ").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        appContext.startActivity(chooser)
    }

    override fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        appContext.startActivity(intent)
    }

    override fun notifyWidgetsUpdated() = WidgetRefresher.refreshAll(appContext)

    override fun showToast(message: String) {
        Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
    }
}

fun buildAndroidDependencies(context: Context): AppDependencies = AppDependencies(
    events = AndroidEventRepository(context),
    productivity = AndroidProductivityRepository(context),
    settings = AndroidSettingsRepository(context),
    reminders = AndroidReminderScheduler(context),
    sound = AndroidSoundPlayer(context),
    actions = AndroidPlatformActions(context)
)

class AndroidProductivityRepository(context: Context) : ProductivityRepository {
    private val helper = HaraDbHelper(context.applicationContext)

    override fun getTodos(): List<TodoItem> {
        val list = mutableListOf<TodoItem>()
        helper.readableDatabase.rawQuery(
            "SELECT id, title, notes, priority, due_jdn, is_completed, created_jdn, completed_jdn FROM ${HaraDbHelper.TABLE_TODOS} ORDER BY is_completed ASC, COALESCE(due_jdn, 2147483647) ASC, priority DESC, id DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    TodoItem(
                        id = c.getLong(0),
                        title = c.getString(1).orEmpty(),
                        notes = c.getString(2).orEmpty(),
                        priority = TodoPriority.fromCode(c.getInt(3)),
                        dueJdn = if (c.isNull(4)) null else c.getInt(4),
                        isCompleted = c.getInt(5) == 1,
                        createdJdn = c.getInt(6),
                        completedJdn = if (c.isNull(7)) null else c.getInt(7)
                    )
                )
            }
        }
        return list
    }

    override fun insertTodo(todo: TodoItem): Long {
        return helper.writableDatabase.insert(HaraDbHelper.TABLE_TODOS, null, toTodoValues(todo))
    }

    override fun updateTodo(todo: TodoItem) {
        helper.writableDatabase.update(
            HaraDbHelper.TABLE_TODOS,
            toTodoValues(todo),
            "id = ?",
            arrayOf(todo.id.toString())
        )
    }

    override fun deleteTodo(id: Long) {
        helper.writableDatabase.delete(HaraDbHelper.TABLE_TODOS, "id = ?", arrayOf(id.toString()))
    }

    override fun clearCompletedTodos() {
        helper.writableDatabase.delete(HaraDbHelper.TABLE_TODOS, "is_completed = 1", null)
    }

    override fun getHabits(): List<Habit> {
        val db = helper.readableDatabase
        val logsByHabit = mutableMapOf<Long, MutableSet<Int>>()
        db.rawQuery("SELECT habit_id, jdn FROM ${HaraDbHelper.TABLE_HABIT_LOGS}", null).use { c ->
            while (c.moveToNext()) {
                val hid = c.getLong(0)
                val jdn = c.getInt(1)
                logsByHabit.getOrPut(hid) { mutableSetOf() }.add(jdn)
            }
        }
        val list = mutableListOf<Habit>()
        db.rawQuery(
            "SELECT id, name, category, frequency, created_jdn FROM ${HaraDbHelper.TABLE_HABITS} ORDER BY id DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                list.add(
                    Habit(
                        id = id,
                        name = c.getString(1).orEmpty(),
                        category = HabitCategory.fromCode(c.getInt(2)),
                        frequency = HabitFrequency.fromCode(c.getInt(3)),
                        createdJdn = c.getInt(4),
                        completedJdns = logsByHabit[id]?.toSet() ?: emptySet()
                    )
                )
            }
        }
        return list
    }

    override fun insertHabit(habit: Habit): Long {
        val db = helper.writableDatabase
        db.beginTransaction()
        return try {
            val id = db.insert(HaraDbHelper.TABLE_HABITS, null, toHabitValues(habit))
            if (id > 0L) {
                habit.completedJdns.forEach { jdn ->
                    val logValues = ContentValues().apply {
                        put("habit_id", id)
                        put("jdn", jdn)
                    }
                    db.insertWithOnConflict(
                        HaraDbHelper.TABLE_HABIT_LOGS,
                        null,
                        logValues,
                        SQLiteDatabase.CONFLICT_IGNORE
                    )
                }
            }
            db.setTransactionSuccessful()
            id
        } finally {
            db.endTransaction()
        }
    }

    override fun updateHabit(habit: Habit) {
        helper.writableDatabase.update(
            HaraDbHelper.TABLE_HABITS,
            toHabitValues(habit),
            "id = ?",
            arrayOf(habit.id.toString())
        )
    }

    override fun toggleHabitCheckIn(habitId: Long, jdn: Int) {
        val db = helper.writableDatabase
        val exists = db.rawQuery(
            "SELECT 1 FROM ${HaraDbHelper.TABLE_HABIT_LOGS} WHERE habit_id = ? AND jdn = ? LIMIT 1",
            arrayOf(habitId.toString(), jdn.toString())
        ).use { it.moveToFirst() }
        if (exists) {
            db.delete(
                HaraDbHelper.TABLE_HABIT_LOGS,
                "habit_id = ? AND jdn = ?",
                arrayOf(habitId.toString(), jdn.toString())
            )
        } else {
            val values = ContentValues().apply {
                put("habit_id", habitId)
                put("jdn", jdn)
            }
            db.insertWithOnConflict(
                HaraDbHelper.TABLE_HABIT_LOGS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
            )
        }
    }

    override fun deleteHabit(id: Long) {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            db.delete(HaraDbHelper.TABLE_HABIT_LOGS, "habit_id = ?", arrayOf(id.toString()))
            db.delete(HaraDbHelper.TABLE_HABITS, "id = ?", arrayOf(id.toString()))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun toTodoValues(todo: TodoItem) = ContentValues().apply {
        put("title", todo.title)
        put("notes", todo.notes)
        put("priority", todo.priority.code)
        if (todo.dueJdn != null) put("due_jdn", todo.dueJdn) else putNull("due_jdn")
        put("is_completed", if (todo.isCompleted) 1 else 0)
        put("created_jdn", todo.createdJdn)
        if (todo.completedJdn != null) put("completed_jdn", todo.completedJdn) else putNull("completed_jdn")
    }

    private fun toHabitValues(habit: Habit) = ContentValues().apply {
        put("name", habit.name)
        put("category", habit.category.code)
        put("frequency", habit.frequency.code)
        put("created_jdn", habit.createdJdn)
    }

    override fun getPlannerBlocks(dateJdn: Int): List<PlannerBlock> =
        queryPlannerBlocks("WHERE date_jdn = ?", arrayOf(dateJdn.toString()))

    override fun getAllPlannerBlocks(): List<PlannerBlock> =
        queryPlannerBlocks(null, null)

    private fun queryPlannerBlocks(where: String?, args: Array<String>?): List<PlannerBlock> {
        val list = mutableListOf<PlannerBlock>()
        val sql = buildString {
            append("SELECT id, date_jdn, title, notes, hour12, minute, magnitude, duration_minutes, is_done FROM ")
            append(HaraDbHelper.TABLE_PLANNER_BLOCKS)
            if (where != null) append(" ").append(where)
        }
        helper.readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                list.add(
                    PlannerBlock(
                        id = c.getLong(0),
                        dateJdn = c.getInt(1),
                        title = c.getString(2).orEmpty(),
                        notes = c.getString(3).orEmpty(),
                        hour12 = c.getInt(4),
                        minute = c.getInt(5),
                        magnitude = TimeMagnitude.fromCode(c.getInt(6)),
                        durationMinutes = c.getInt(7),
                        isDone = c.getInt(8) == 1
                    )
                )
            }
        }
        return list
    }

    override fun insertPlannerBlock(block: PlannerBlock): Long {
        return helper.writableDatabase.insert(HaraDbHelper.TABLE_PLANNER_BLOCKS, null, toPlannerValues(block))
    }

    override fun updatePlannerBlock(block: PlannerBlock) {
        helper.writableDatabase.update(
            HaraDbHelper.TABLE_PLANNER_BLOCKS,
            toPlannerValues(block),
            "id = ?",
            arrayOf(block.id.toString())
        )
    }

    override fun deletePlannerBlock(id: Long) {
        helper.writableDatabase.delete(HaraDbHelper.TABLE_PLANNER_BLOCKS, "id = ?", arrayOf(id.toString()))
    }

    override fun getJournalEntries(): List<JournalEntry> {
        val list = mutableListOf<JournalEntry>()
        helper.readableDatabase.rawQuery(
            "SELECT date_jdn, mood, title, body, gratitude FROM ${HaraDbHelper.TABLE_JOURNAL_ENTRIES} ORDER BY date_jdn DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    JournalEntry(
                        dateJdn = c.getInt(0),
                        mood = JournalMood.fromCode(c.getInt(1)),
                        title = c.getString(2).orEmpty(),
                        body = c.getString(3).orEmpty(),
                        gratitude = c.getString(4).orEmpty()
                    )
                )
            }
        }
        return list
    }

    override fun getJournalEntry(dateJdn: Int): JournalEntry? {
        helper.readableDatabase.rawQuery(
            "SELECT date_jdn, mood, title, body, gratitude FROM ${HaraDbHelper.TABLE_JOURNAL_ENTRIES} WHERE date_jdn = ? LIMIT 1",
            arrayOf(dateJdn.toString())
        ).use { c ->
            return if (c.moveToFirst()) {
                JournalEntry(
                    dateJdn = c.getInt(0),
                    mood = JournalMood.fromCode(c.getInt(1)),
                    title = c.getString(2).orEmpty(),
                    body = c.getString(3).orEmpty(),
                    gratitude = c.getString(4).orEmpty()
                )
            } else {
                null
            }
        }
    }

    override fun upsertJournalEntry(entry: JournalEntry) {
        val values = ContentValues().apply {
            put("date_jdn", entry.dateJdn)
            put("mood", entry.mood.code)
            put("title", entry.title)
            put("body", entry.body)
            put("gratitude", entry.gratitude)
        }
        helper.writableDatabase.insertWithOnConflict(
            HaraDbHelper.TABLE_JOURNAL_ENTRIES,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    override fun deleteJournalEntry(dateJdn: Int) {
        helper.writableDatabase.delete(
            HaraDbHelper.TABLE_JOURNAL_ENTRIES,
            "date_jdn = ?",
            arrayOf(dateJdn.toString())
        )
    }

    override fun getDateNotes(): List<DateNote> = queryDateNotes(selection = null, selectionArgs = null)

    override fun getDateNotesForDate(dateJdn: Int): List<DateNote> =
        queryDateNotes(selection = "date_jdn = ?", selectionArgs = arrayOf(dateJdn.toString()))

    override fun insertDateNote(note: DateNote): Long =
        helper.writableDatabase.insert(HaraDbHelper.TABLE_DATE_NOTES, null, toDateNoteValues(note))

    override fun updateDateNote(note: DateNote) {
        helper.writableDatabase.update(
            HaraDbHelper.TABLE_DATE_NOTES,
            toDateNoteValues(note),
            "id = ?",
            arrayOf(note.id.toString())
        )
    }

    override fun deleteDateNote(id: Long) {
        helper.writableDatabase.delete(HaraDbHelper.TABLE_DATE_NOTES, "id = ?", arrayOf(id.toString()))
    }

    private fun queryDateNotes(selection: String?, selectionArgs: Array<String>?): List<DateNote> {
        val list = mutableListOf<DateNote>()
        val whereClause = if (selection != null) "WHERE $selection " else ""
        helper.readableDatabase.rawQuery(
            "SELECT id, date_jdn, title, content, color_tag, is_pinned, updated_jdn FROM ${HaraDbHelper.TABLE_DATE_NOTES} ${whereClause}ORDER BY is_pinned DESC, date_jdn DESC, updated_jdn DESC, id DESC",
            selectionArgs
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    DateNote(
                        id = c.getLong(0),
                        dateJdn = c.getInt(1),
                        title = c.getString(2).orEmpty(),
                        content = c.getString(3).orEmpty(),
                        colorTag = NoteColorTag.fromCode(c.getInt(4)),
                        isPinned = c.getInt(5) == 1,
                        updatedJdn = c.getInt(6)
                    )
                )
            }
        }
        return list
    }

    private fun toDateNoteValues(note: DateNote) = ContentValues().apply {
        put("date_jdn", note.dateJdn)
        put("title", note.title)
        put("content", note.content)
        put("color_tag", note.colorTag.code)
        put("is_pinned", if (note.isPinned) 1 else 0)
        put("updated_jdn", note.updatedJdn)
    }

    private fun toPlannerValues(block: PlannerBlock) = ContentValues().apply {
        put("date_jdn", block.dateJdn)
        put("title", block.title)
        put("notes", block.notes)
        put("hour12", block.hour12)
        put("minute", block.minute)
        put("magnitude", block.magnitude.code)
        put("duration_minutes", block.durationMinutes)
        put("is_done", if (block.isDone) 1 else 0)
    }

    override fun getBirthdays(): List<BirthdayEntry> {
        val list = mutableListOf<BirthdayEntry>()
        helper.readableDatabase.rawQuery(
            "SELECT id, person_name, relation, calendar_system, month_number, day, birth_year, notes, notify_me, reminder_days FROM ${HaraDbHelper.TABLE_BIRTHDAYS} ORDER BY person_name ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val rawDays = c.getString(9).orEmpty()
                val daysList = rawDays.split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .ifEmpty { listOf(0) }
                val calSys = CalendarSystem.entries.firstOrNull { it.name == c.getString(3) }
                    ?: CalendarSystem.ETHIOPIAN
                list.add(
                    BirthdayEntry(
                        id = c.getLong(0),
                        personName = c.getString(1).orEmpty(),
                        relation = BirthdayRelation.fromCode(c.getInt(2)),
                        calendarSystem = calSys,
                        monthNumber = c.getInt(4),
                        day = c.getInt(5),
                        birthYear = if (c.isNull(6)) null else c.getInt(6),
                        notes = c.getString(7).orEmpty(),
                        notifyMe = c.getInt(8) == 1,
                        reminderDaysBefore = daysList
                    )
                )
            }
        }
        return list
    }

    override fun insertBirthday(entry: BirthdayEntry): Long =
        helper.writableDatabase.insert(HaraDbHelper.TABLE_BIRTHDAYS, null, toBirthdayValues(entry))

    override fun updateBirthday(entry: BirthdayEntry) {
        helper.writableDatabase.update(
            HaraDbHelper.TABLE_BIRTHDAYS,
            toBirthdayValues(entry),
            "id = ?",
            arrayOf(entry.id.toString())
        )
    }

    override fun deleteBirthday(id: Long) {
        helper.writableDatabase.delete(HaraDbHelper.TABLE_BIRTHDAYS, "id = ?", arrayOf(id.toString()))
    }

    private fun toBirthdayValues(entry: BirthdayEntry) = ContentValues().apply {
        put("person_name", entry.personName)
        put("relation", entry.relation.code)
        put("calendar_system", entry.calendarSystem.name)
        put("month_number", entry.monthNumber)
        put("day", entry.day)
        if (entry.birthYear != null) put("birth_year", entry.birthYear) else putNull("birth_year")
        put("notes", entry.notes)
        put("notify_me", if (entry.notifyMe) 1 else 0)
        put("reminder_days", entry.reminderDaysBefore.distinct().ifEmpty { listOf(0) }.joinToString(","))
    }

    override fun getAnniversaries(): List<AnniversaryEntry> {
        val list = mutableListOf<AnniversaryEntry>()
        helper.readableDatabase.rawQuery(
            "SELECT id, title, subtitle, category, calendar_system, month_number, day, origin_year, notify_me, reminder_days FROM ${HaraDbHelper.TABLE_ANNIVERSARIES} ORDER BY title ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val rawDays = c.getString(9).orEmpty()
                val daysList = rawDays.split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .ifEmpty { listOf(0) }
                val calSys = CalendarSystem.entries.firstOrNull { it.name == c.getString(4) }
                    ?: CalendarSystem.ETHIOPIAN
                list.add(
                    AnniversaryEntry(
                        id = c.getLong(0),
                        title = c.getString(1).orEmpty(),
                        subtitle = c.getString(2).orEmpty(),
                        category = AnniversaryCategory.fromCode(c.getInt(3)),
                        calendarSystem = calSys,
                        monthNumber = c.getInt(5),
                        day = c.getInt(6),
                        originYear = if (c.isNull(7)) null else c.getInt(7),
                        notifyMe = c.getInt(8) == 1,
                        reminderDaysBefore = daysList
                    )
                )
            }
        }
        return list
    }

    override fun insertAnniversary(entry: AnniversaryEntry): Long =
        helper.writableDatabase.insert(HaraDbHelper.TABLE_ANNIVERSARIES, null, toAnniversaryValues(entry))

    override fun updateAnniversary(entry: AnniversaryEntry) {
        helper.writableDatabase.update(
            HaraDbHelper.TABLE_ANNIVERSARIES,
            toAnniversaryValues(entry),
            "id = ?",
            arrayOf(entry.id.toString())
        )
    }

    override fun deleteAnniversary(id: Long) {
        helper.writableDatabase.delete(HaraDbHelper.TABLE_ANNIVERSARIES, "id = ?", arrayOf(id.toString()))
    }

    private fun toAnniversaryValues(entry: AnniversaryEntry) = ContentValues().apply {
        put("title", entry.title)
        put("subtitle", entry.subtitle)
        put("category", entry.category.code)
        put("calendar_system", entry.calendarSystem.name)
        put("month_number", entry.monthNumber)
        put("day", entry.day)
        if (entry.originYear != null) put("origin_year", entry.originYear) else putNull("origin_year")
        put("notify_me", if (entry.notifyMe) 1 else 0)
        put("reminder_days", entry.reminderDaysBefore.distinct().ifEmpty { listOf(0) }.joinToString(","))
    }
}
