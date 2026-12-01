package com.haracalendar

import android.appwidget.AppWidgetManager
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.haracalendar.model.AppSettings
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.UserEvent
import com.haracalendar.platform.AndroidEventRepository
import com.haracalendar.platform.AndroidReminderScheduler
import com.haracalendar.platform.AndroidSettingsRepository
import com.haracalendar.receiver.AlarmReceiver
import com.haracalendar.receiver.BootReceiver
import com.haracalendar.widget.WidgetLargeProvider
import com.haracalendar.widget.WidgetMediumProvider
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
                notifyThisYearOnly = false
            )
        )
        assertTrue(insertedId > 0L)

        val allAfterInsert = repo.getAllEvents()
        assertEquals(initialCount + 1, allAfterInsert.size)
        val fetched = allAfterInsert.first { it.id == insertedId }
        assertEquals("Integration Test Event", fetched.name)
        assertEquals("Addis Ababa", fetched.place)
        assertEquals(TimeMagnitude.MORNING, fetched.magnitude)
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
            eulaAccepted = true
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
    }
}
