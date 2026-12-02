package com.haracalendar.core

import com.haracalendar.model.AppLanguage
import com.haracalendar.model.EventImportance

data class ReminderRecommendation(
    val importance: EventImportance,
    val recommendedOffsetsMinutes: List<Int>,
    val reasonAmharic: String,
    val reasonEnglish: String
)

/**
 * Offline rule-based Smart Reminder recommender that infers event importance and
 * optimal advance notification lead times from event title, location, and context.
 */
object SmartReminderEngine {

    val AVAILABLE_OFFSET_OPTIONS = listOf(0, 15, 60, 1440)

    private val CRITICAL_KEYWORDS = listOf(
        "flight", "airport", "visa", "passport", "embassy", "interview", "exam", "test",
        "surgery", "hospital", "clinic", "court", "wedding", "funeral", "deadline", "tax",
        "submission", "board", "graduation",
        "በረራ", "አውሮፕላን", "ፓስፖርት", "ቪዛ", "ኤምባሲ", "ፈተና", "ቃለ መጠይቅ",
        "ሆስፒታል", "ሕክምና", "ቀዶ ጥገና", "ፍርድ ቤት", "ሠርግ", "ቀነ ገደብ", "ምረቃ"
    )

    private val HIGH_KEYWORDS = listOf(
        "meeting", "doctor", "dentist", "appointment", "client", "presentation", "demo",
        "birthday", "anniversary", "bill", "rent", "payment", "pay", "renew", "license",
        "urgent", "important", "church", "conference", "workshop", "pickup",
        "ስብሰባ", "ሐኪም", "ጥርስ", "ቀጠሮ", "ደንበኛ", "ልደት", "ክፍያ", "ኪራይ",
        "አስቸኳይ", "አስፈላጊ", "ጉባኤ"
    )

    private val LOW_KEYWORDS = listOf(
        "optional", "maybe", "someday", "casual", "browse", "idea", "note",
        "አማራጭ", "ምናልባት", "ማስታወሻ"
    )

    fun recommend(title: String, place: String = ""): ReminderRecommendation {
        val text = "${title.trim()} ${place.trim()}".lowercase()
        val hasPlace = place.trim().isNotEmpty()

        return when {
            CRITICAL_KEYWORDS.any { text.contains(it) } -> ReminderRecommendation(
                importance = EventImportance.CRITICAL,
                recommendedOffsetsMinutes = EventImportance.CRITICAL.defaultOffsetsMinutes,
                reasonAmharic = "ወሳኝ ቀጠሮ/ጉዞ ተለይቷል — ከ1 ቀን፣ ከ1 ሰዓት እና ከ15 ደቂቃ በፊት ማስታወሻ ይመከራል።",
                reasonEnglish = "Time-critical milestone detected — 1 day, 1 hour & 15 min alerts recommended."
            )

            HIGH_KEYWORDS.any { text.contains(it) } -> ReminderRecommendation(
                importance = EventImportance.HIGH,
                recommendedOffsetsMinutes = EventImportance.HIGH.defaultOffsetsMinutes,
                reasonAmharic = "ከፍተኛ ትኩረት የሚፈልግ ቀጠሮ — ከ1 ሰዓት እና ከ15 ደቂቃ በፊት ማስታወሻ ይመከራል።",
                reasonEnglish = "High-priority commitment — 1 hour & 15 min advance reminders recommended."
            )

            hasPlace -> ReminderRecommendation(
                importance = EventImportance.HIGH,
                recommendedOffsetsMinutes = listOf(60, 15),
                reasonAmharic = "ቦታ ስላለው የጉዞ ጊዜ እንዲኖርዎ ከ1 ሰዓት እና ከ15 ደቂቃ በፊት ማስታወሻ ይመከራል።",
                reasonEnglish = "Location included — 1 hour & 15 min alerts recommended to allow travel time."
            )

            LOW_KEYWORDS.any { text.contains(it) } -> ReminderRecommendation(
                importance = EventImportance.LOW,
                recommendedOffsetsMinutes = EventImportance.LOW.defaultOffsetsMinutes,
                reasonAmharic = "ዝቅተኛ ቅድሚያ — በተያዘለት ሰዓት ላይ ብቻ ማስታወሻ ይመከራል።",
                reasonEnglish = "Low-priority note — single alert at event start recommended."
            )

            else -> ReminderRecommendation(
                importance = EventImportance.NORMAL,
                recommendedOffsetsMinutes = EventImportance.NORMAL.defaultOffsetsMinutes,
                reasonAmharic = "መደበኛ ክንዋኔ — ከ15 ደቂቃ በፊት ቅድመ ማስታወሻ ይመከራል።",
                reasonEnglish = "Standard event — 15 min early reminder recommended."
            )
        }
    }

    fun formatOffsetLabel(offsetMinutes: Int, language: AppLanguage): String = when (offsetMinutes) {
        0 -> if (language == AppLanguage.AMHARIC) "በሰዓቱ" else "At time"
        15 -> if (language == AppLanguage.AMHARIC) "15 ደቂቃ በፊት" else "15m before"
        60 -> if (language == AppLanguage.AMHARIC) "1 ሰዓት በፊት" else "1h before"
        1440 -> if (language == AppLanguage.AMHARIC) "1 ቀን በፊት" else "1d before"
        else -> if (language == AppLanguage.AMHARIC) "$offsetMinutes ደቂቃ በፊት" else "${offsetMinutes}m before"
    }

    fun formatOffsetsSummary(offsets: List<Int>, language: AppLanguage): String {
        val clean = offsets.distinct().sortedDescending()
        if (clean.isEmpty()) return formatOffsetLabel(0, language)
        return clean.joinToString(", ") { formatOffsetLabel(it, language) }
    }
}
