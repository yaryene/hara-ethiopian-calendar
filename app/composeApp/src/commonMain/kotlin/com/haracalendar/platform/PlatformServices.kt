package com.haracalendar.platform

import androidx.compose.runtime.Composable
import com.haracalendar.model.AppSettings
import com.haracalendar.model.GcDate
import com.haracalendar.model.UserEvent

interface EventRepository {
    fun getAllEvents(): List<UserEvent>
    fun getEventsForMonth(month0: Int, etYear: Int): List<UserEvent>
    fun getEventsForDay(day: Int, month0: Int, etYear: Int): List<UserEvent>
    fun insertEvent(event: UserEvent): Long
    fun updateEvent(event: UserEvent)
    fun deleteEvent(id: Long)
}

interface SettingsRepository {
    fun loadSettings(): AppSettings
    fun saveSettings(settings: AppSettings)
}

interface ReminderScheduler {
    fun scheduleEvent(event: UserEvent)
    fun cancelEvent(eventId: Long)
    fun rescheduleAllPending(events: List<UserEvent>)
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
    val settings: SettingsRepository,
    val reminders: ReminderScheduler,
    val sound: SoundPlayer,
    val actions: PlatformActions
)

expect fun currentLocalGcDate(): GcDate
expect fun currentLocalHour24(): Int
expect fun isPastEthiopianDateTime(day: Int, month0: Int, etYear: Int, hour24: Int, minute: Int): Boolean

@Composable
expect fun SystemBarAppearance(useLightIcons: Boolean)
