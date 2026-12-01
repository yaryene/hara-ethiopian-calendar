package com.haracalendar.platform

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.haracalendar.app.R
import com.haracalendar.core.CalendarCore
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.AppThemeMode
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.UserEvent
import com.haracalendar.receiver.AlarmReceiver
import com.haracalendar.widget.WidgetLargeProvider
import com.haracalendar.widget.WidgetMediumProvider
import com.haracalendar.widget.WidgetSmallProvider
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
                url TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onCreate(db)
    }

    companion object {
        const val DB_NAME = "USER_EVENT_DATABASE"
        const val DB_VERSION = 2
        const val TABLE_USER_EVENTS = "USER_EVENT_TABLE"
    }
}

class AndroidEventRepository(context: Context) : EventRepository {
    private val helper = HaraDbHelper(context.applicationContext)

    override fun getAllEvents(): List<UserEvent> {
        val list = mutableListOf<UserEvent>()
        val db = helper.readableDatabase
        db.rawQuery(
            "SELECT id, name, place, year, month, day, hour, minute, magnitude, notifyme, notify_this_year_only, notified FROM ${HaraDbHelper.TABLE_USER_EVENTS} ORDER BY year DESC, month ASC, day ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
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
                        notified = c.getInt(11) == 1
                    )
                )
            }
        }
        return list
    }

    override fun getEventsForMonth(month0: Int, etYear: Int): List<UserEvent> =
        getAllEvents().filter { it.month0 == month0 && (!it.notifyThisYearOnly || it.year == etYear) }

    override fun getEventsForDay(day: Int, month0: Int, etYear: Int): List<UserEvent> =
        getEventsForMonth(month0, etYear).filter { it.day == day }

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
    }
}

class AndroidSettingsRepository(context: Context) : SettingsRepository {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadSettings(): AppSettings {
        val calRaw = prefs.getString(KEY_CALENDAR_SYSTEM, CalendarSystem.ETHIOPIAN.name)
        val themeRaw = prefs.getString(KEY_THEME_MODE, AppThemeMode.DARK.name)
        val langRaw = prefs.getString(KEY_LANGUAGE, AppLanguage.AMHARIC.name)
        return AppSettings(
            useGeezInApp = prefs.getBoolean(KEY_GEEZ_APP, true),
            useGeezInWidget = prefs.getBoolean(KEY_GEEZ_WIDGET, true),
            soundEffectEnabled = prefs.getBoolean(KEY_SOUND, false),
            dayClickPopupEnabled = prefs.getBoolean(KEY_DAY_POPUP, true),
            eulaAccepted = prefs.getBoolean(KEY_EULA, false),
            calendarSystem = CalendarSystem.entries.firstOrNull { it.name == calRaw } ?: CalendarSystem.ETHIOPIAN,
            themeMode = AppThemeMode.entries.firstOrNull { it.name == themeRaw } ?: AppThemeMode.DARK,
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
        const val KEY_LANGUAGE = "APP_LANGUAGE"
    }
}

class AndroidReminderScheduler(private val context: Context) : ReminderScheduler {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun scheduleEvent(event: UserEvent) {
        if (!event.notifyMe) return
        val gc = CalendarCore.ecToGc(EtDate(event.day, event.month0, event.year))
        val hour24 = CalendarCore.to24Hour(event.hour, event.magnitude)
        val cal = Calendar.getInstance().apply {
            set(gc.year, gc.month1 - 1, gc.day, hour24, event.minute, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= System.currentTimeMillis()) return

        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_EVENT_ID, event.id)
            putExtra(AlarmReceiver.EXTRA_TITLE, "ሓራ ቀን መቁጠሪያ ማስታወሻ")
            val body = if (event.place.isNotBlank()) "${event.name} (${event.place})" else event.name
            putExtra(AlarmReceiver.EXTRA_MESSAGE, body)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            event.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        }
    }

    override fun cancelEvent(eventId: Long) {
        val intent = Intent(appContext, AlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            appContext,
            eventId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    override fun rescheduleAllPending(events: List<UserEvent>) {
        events.filter { it.notifyMe && !it.notified }.forEach(::scheduleEvent)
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

    override fun notifyWidgetsUpdated() {
        val mgr = AppWidgetManager.getInstance(appContext)
        listOf(
            WidgetSmallProvider::class.java,
            WidgetMediumProvider::class.java,
            WidgetLargeProvider::class.java
        ).forEach { cls ->
            val ids = mgr.getAppWidgetIds(ComponentName(appContext, cls))
            if (ids.isNotEmpty()) {
                val updateIntent = Intent(appContext, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                appContext.sendBroadcast(updateIntent)
                if (cls == WidgetLargeProvider::class.java) {
                    mgr.notifyAppWidgetViewDataChanged(ids, R.id.widget_large_events_list)
                }
            }
        }
    }

    override fun showToast(message: String) {
        Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
    }
}

fun buildAndroidDependencies(context: Context): AppDependencies = AppDependencies(
    events = AndroidEventRepository(context),
    settings = AndroidSettingsRepository(context),
    reminders = AndroidReminderScheduler(context),
    sound = AndroidSoundPlayer(context),
    actions = AndroidPlatformActions(context)
)
