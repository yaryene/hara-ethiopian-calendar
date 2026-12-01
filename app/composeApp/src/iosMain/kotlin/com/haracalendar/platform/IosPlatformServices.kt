package com.haracalendar.platform

import androidx.compose.runtime.Composable
import com.haracalendar.core.CalendarCore
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.AppSettings
import com.haracalendar.model.AppThemeMode
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.UserEvent
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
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
                notified = parts[11] == "1"
            )
        }
    }

    override fun getEventsForMonth(month0: Int, etYear: Int): List<UserEvent> =
        getAllEvents().filter { it.month0 == month0 && (!it.notifyThisYearOnly || it.year == etYear) }

    override fun getEventsForDay(day: Int, month0: Int, etYear: Int): List<UserEvent> =
        getEventsForMonth(month0, etYear).filter { it.day == day }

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
                if (ev.notified) "1" else "0"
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
        val langRaw = defaults.stringForKey("APP_LANGUAGE")
        return AppSettings(
            useGeezInApp = defaults.boolForKey("DATE_NUMBER_FORMAT"),
            useGeezInWidget = defaults.boolForKey("DATE_NUMBER_FORMAT_YEAR"),
            soundEffectEnabled = defaults.boolForKey("SLIDE_UP_SOUND_EFFECT"),
            dayClickPopupEnabled = defaults.boolForKey("DAY_CLICK_SHOW_DETAIL"),
            eulaAccepted = defaults.boolForKey("USER_READ_AGREED_LICENSE"),
            calendarSystem = CalendarSystem.entries.firstOrNull { it.name == calRaw } ?: CalendarSystem.ETHIOPIAN,
            themeMode = AppThemeMode.entries.firstOrNull { it.name == themeRaw } ?: AppThemeMode.DARK,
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
            val gc = CalendarCore.ecToGc(EtDate(event.day, event.month0, event.year))
            val hour24 = CalendarCore.to24Hour(event.hour, event.magnitude)
            val comps = NSDateComponents().apply {
                year = gc.year.toLong()
                month = gc.month1.toLong()
                day = gc.day.toLong()
                hour = hour24.toLong()
                minute = event.minute.toLong()
                calendar = NSCalendar.currentCalendar
            }
            val content = UNMutableNotificationContent().apply {
                setTitle("ሓራ ቀን መቁጠሪያ ማስታወሻ")
                setBody(if (event.place.isNotBlank()) "${event.name} (${event.place})" else event.name)
                setSound(UNNotificationSound.defaultSound())
            }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(
                comps,
                repeats = !event.notifyThisYearOnly
            )
            val req = UNNotificationRequest.requestWithIdentifier(
                identifier = "hara_event_${event.id}",
                content = content,
                trigger = trigger
            )
            center.addNotificationRequest(req, withCompletionHandler = null)
        }
    }

    override fun cancelEvent(eventId: Long) {
        center.removePendingNotificationRequestsWithIdentifiers(listOf("hara_event_$eventId"))
    }

    override fun rescheduleAllPending(events: List<UserEvent>) {
        events.filter { it.notifyMe && !it.notified }.forEach(::scheduleEvent)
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
    settings = IosSettingsRepository(),
    reminders = IosReminderScheduler(),
    sound = IosSoundPlayer(),
    actions = IosPlatformActions()
)
