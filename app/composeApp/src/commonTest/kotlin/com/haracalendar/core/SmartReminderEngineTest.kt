package com.haracalendar.core

import com.haracalendar.model.AppLanguage
import com.haracalendar.model.EtDate
import com.haracalendar.model.EventImportance
import kotlin.test.Test
import kotlin.test.assertEquals

class SmartReminderEngineTest {

    @Test
    fun tcSmart01_criticalEventKeywordsRecommendMultiLeadAlerts() {
        val flightRec = SmartReminderEngine.recommend("Catch Ethiopian Airlines flight", "Bole Airport")
        assertEquals(EventImportance.CRITICAL, flightRec.importance)
        assertEquals(listOf(1440, 60, 15), flightRec.recommendedOffsetsMinutes)

        val amhExam = SmartReminderEngine.recommend("የዩኒቨርሲቲ ፈተና", "")
        assertEquals(EventImportance.CRITICAL, amhExam.importance)
        assertEquals(listOf(1440, 60, 15), amhExam.recommendedOffsetsMinutes)
    }

    @Test
    fun tcSmart02_highKeywordsAndLocationTravelTimeInference() {
        val doctor = SmartReminderEngine.recommend("Doctor appointment", "")
        assertEquals(EventImportance.HIGH, doctor.importance)
        assertEquals(listOf(60, 15), doctor.recommendedOffsetsMinutes)

        val placeBased = SmartReminderEngine.recommend("Lunch with friend", "Piassa")
        assertEquals(EventImportance.HIGH, placeBased.importance)
        assertEquals(listOf(60, 15), placeBased.recommendedOffsetsMinutes)
    }

    @Test
    fun tcSmart03_normalLowDefaultsAndFormatting() {
        val normal = SmartReminderEngine.recommend("Call my brother", "")
        assertEquals(EventImportance.NORMAL, normal.importance)
        assertEquals(listOf(15), normal.recommendedOffsetsMinutes)

        val low = SmartReminderEngine.recommend("Optional reading note", "")
        assertEquals(EventImportance.LOW, low.importance)
        assertEquals(listOf(0), low.recommendedOffsetsMinutes)

        assertEquals(
            "1d before, 1h before, 15m before",
            SmartReminderEngine.formatOffsetsSummary(listOf(15, 1440, 60), AppLanguage.ENGLISH)
        )
        assertEquals(
            "1 ቀን በፊት, 1 ሰዓት በፊት",
            SmartReminderEngine.formatOffsetsSummary(listOf(60, 1440), AppLanguage.AMHARIC)
        )
    }

    @Test
    fun tcSmart04_naturalLanguageParserCarriesRecommendedImportance() {
        val today = EtDate(22, 2, 2019)
        val parsed = NaturalLanguageEventParser.parse("Remind me of visa interview tomorrow at 9 AM at Embassy", today)!!
        val userEvent = parsed.toUserEvent()
        assertEquals(EventImportance.CRITICAL, userEvent.importance)
        assertEquals(listOf(1440, 60, 15), userEvent.reminderOffsetsMinutes)
    }
}
