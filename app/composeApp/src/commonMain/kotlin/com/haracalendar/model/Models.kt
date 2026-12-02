package com.haracalendar.model

data class EtDate(
    val day: Int,
    val month0: Int, // 0..12 (0 = Meskerem, 12 = Pagume)
    val year: Int
)

data class GcDate(
    val day: Int,
    val month1: Int, // 1..12 (1 = January, 12 = December)
    val year: Int
)

data class CalendarCell(
    val etDate: EtDate,
    val gcDate: GcDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isSunday: Boolean,
    val holidayTitles: List<String>,
    val hasUserEvent: Boolean,
    val hasDateNote: Boolean = false,
    val hasBirthday: Boolean = false,
    val hasAnniversary: Boolean = false
)

enum class TimeMagnitude(val code: Int, val amharicLabel: String, val englishLabel: String) {
    MORNING(0, "ጠዋት", "Morning"),
    DAY(1, "ቀን", "Day"),
    EVENING(2, "ምሽት", "Evening"),
    MIDNIGHT(3, "ሌሊት", "Night");

    companion object {
        fun fromCode(code: Int): TimeMagnitude =
            entries.firstOrNull { it.code == code } ?: MORNING
    }
}

/** Sub-yearly repetition. One-time vs. yearly stays in [UserEvent.notifyThisYearOnly]. */
enum class EventRepeat(
    val code: Int,
    val periodDays: Int,
    val amharicLabel: String,
    val englishLabel: String
) {
    NONE(0, 0, "አይደገምም", "None"),
    DAILY(1, 1, "በየቀኑ", "Daily"),
    WEEKLY(2, 7, "በየሳምንቱ", "Weekly");

    companion object {
        fun fromCode(code: Int): EventRepeat = entries.firstOrNull { it.code == code } ?: NONE
    }
}

enum class EventImportance(
    val code: Int,
    val amharicLabel: String,
    val englishLabel: String,
    val defaultOffsetsMinutes: List<Int>
) {
    LOW(0, "ዝቅተኛ", "Low", listOf(0)),
    NORMAL(1, "መደበኛ", "Normal", listOf(15)),
    HIGH(2, "ከፍተኛ", "High", listOf(60, 15)),
    CRITICAL(3, "እጅግ አስፈላጊ", "Critical", listOf(1440, 60, 15));

    companion object {
        fun fromCode(code: Int): EventImportance =
            entries.firstOrNull { it.code == code } ?: NORMAL
    }
}

data class UserEvent(
    val id: Long = 0L,
    val name: String,
    val place: String,
    val year: Int,
    val month0: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val magnitude: TimeMagnitude,
    val notifyMe: Boolean,
    val notifyThisYearOnly: Boolean,
    val notified: Boolean = false,
    val importance: EventImportance = EventImportance.NORMAL,
    val reminderOffsetsMinutes: List<Int> = listOf(0),
    val repeat: EventRepeat = EventRepeat.NONE
)

enum class HolidayId {
    NEW_YEAR,
    MESKEL,
    GENNA,
    TIMKET,
    ADWA,
    EID_AL_FITR,
    SIKLET,
    LABOUR_DAY,
    FASIKA,
    ARBEGNOCH,
    EID_AL_ADHA,
    MAWLID
}

enum class CalendarSystem {
    ETHIOPIAN,
    GREGORIAN
}

enum class AppThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

enum class AppThemePreset(
    val amharicLabel: String,
    val englishLabel: String,
    val primaryArgb: Long,
    val accentArgb: Long,
    val secondaryArgb: Long
) {
    ABBAY_GOLD(
        amharicLabel = "ዓባይ እና ወርቅ",
        englishLabel = "Abbay & Gold",
        primaryArgb = 0xFF143A6BL,
        accentArgb = 0xFFF4BE4AL,
        secondaryArgb = 0xFF39A3C4L
    ),
    SIMIEN_HIGHLAND(
        amharicLabel = "ሰሜን ተራሮች",
        englishLabel = "Simien Emerald",
        primaryArgb = 0xFF1B5B40L,
        accentArgb = 0xFFE29D22L,
        secondaryArgb = 0xFF52B788L
    ),
    LALIBELA_STONE(
        amharicLabel = "ላሊበላ ድንጋይ",
        englishLabel = "Lalibela Earth",
        primaryArgb = 0xFF7D2B22L,
        accentArgb = 0xFFE9AD42L,
        secondaryArgb = 0xFFD97954L
    ),
    LAKE_TANA(
        amharicLabel = "ጣና ባሕር",
        englishLabel = "Lake Tana Azure",
        primaryArgb = 0xFF0E5470L,
        accentArgb = 0xFF47C5DFL,
        secondaryArgb = 0xFF2896B5L
    ),
    AXUM_ROYAL(
        amharicLabel = "አክሱም ንጉሣዊ",
        englishLabel = "Axum Royal",
        primaryArgb = 0xFF3A2563L,
        accentArgb = 0xFFF4BE4AL,
        secondaryArgb = 0xFF8467C2L
    ),
    CUSTOM(
        amharicLabel = "ብጁ ቀለም",
        englishLabel = "Custom Colors",
        primaryArgb = 0xFF143A6BL,
        accentArgb = 0xFFF4BE4AL,
        secondaryArgb = 0xFF39A3C4L
    )
}

enum class AppLanguage {
    AMHARIC,
    ENGLISH
}

enum class HolidayCategory {
    CHRISTIAN,
    ISLAMIC,
    CIVIC
}

data class NationalHoliday(
    val id: HolidayId,
    val amharicTitle: String,
    val englishTitle: String,
    val etDate: EtDate,
    val weekdayNameAmharic: String,
    val descriptionAmharic: String,
    val descriptionEnglish: String = "",
    val category: HolidayCategory = HolidayCategory.CIVIC
)

data class AppSettings(
    val useGeezInApp: Boolean = true,
    val useGeezInWidget: Boolean = true,
    val soundEffectEnabled: Boolean = false,
    val dayClickPopupEnabled: Boolean = true,
    val eulaAccepted: Boolean = false,
    val calendarSystem: CalendarSystem = CalendarSystem.ETHIOPIAN,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val themePreset: AppThemePreset = AppThemePreset.ABBAY_GOLD,
    val customPrimaryArgb: Long = 0xFF143A6BL,
    val customAccentArgb: Long = 0xFFF4BE4AL,
    val language: AppLanguage = AppLanguage.AMHARIC
)

enum class AppScreen {
    HOME,
    YEAR,
    CONVERTER,
    NATIONAL_DAYS,
    USER_EVENTS,
    PRODUCTIVITY,
    PLANNER_JOURNAL,
    BIRTHDAYS,
    ANNIVERSARIES,
    SETTINGS,
    ABOUT,
    LICENSE
}

enum class TodoPriority(val code: Int, val amharicLabel: String, val englishLabel: String) {
    HIGH(2, "ከፍተኛ", "High"),
    MEDIUM(1, "መካከለኛ", "Medium"),
    LOW(0, "ዝቅተኛ", "Low");

    companion object {
        fun fromCode(code: Int): TodoPriority =
            entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

data class TodoItem(
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val priority: TodoPriority = TodoPriority.MEDIUM,
    val dueJdn: Int? = null,
    val isCompleted: Boolean = false,
    val createdJdn: Int = 0,
    val completedJdn: Int? = null
)

enum class HabitCategory(val code: Int, val amharicLabel: String, val englishLabel: String) {
    HEALTH(0, "ጤና እና አካል", "Health & Fitness"),
    SPIRITUAL(1, "መንፈሳዊ", "Mindfulness & Faith"),
    LEARNING(2, "ትምህርት እና ንባብ", "Learning & Reading"),
    WORK(3, "ሥራ እና ትኩረት", "Work & Focus");

    companion object {
        fun fromCode(code: Int): HabitCategory =
            entries.firstOrNull { it.code == code } ?: HEALTH
    }
}

enum class HabitFrequency(
    val code: Int,
    val amharicLabel: String,
    val englishLabel: String,
    val targetDaysPerWeek: Int
) {
    DAILY(0, "በየቀኑ", "Daily", 7),
    WEEKDAYS(1, "የሥራ ቀናት (ሰኞ–አርብ)", "Weekdays (Mon–Fri)", 5),
    THREE_PER_WEEK(2, "በሳምንት 3 ቀናት", "3 days / week", 3);

    companion object {
        fun fromCode(code: Int): HabitFrequency =
            entries.firstOrNull { it.code == code } ?: DAILY
    }
}

data class Habit(
    val id: Long = 0L,
    val name: String,
    val category: HabitCategory = HabitCategory.HEALTH,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val createdJdn: Int = 0,
    val completedJdns: Set<Int> = emptySet()
)

data class PlannerBlock(
    val id: Long = 0L,
    val dateJdn: Int,
    val title: String,
    val notes: String = "",
    val hour12: Int = 3,
    val minute: Int = 0,
    val magnitude: TimeMagnitude = TimeMagnitude.MORNING,
    val durationMinutes: Int = 60,
    val isDone: Boolean = false
)

enum class JournalMood(
    val code: Int,
    val emoji: String,
    val amharicLabel: String,
    val englishLabel: String
) {
    GRATEFUL(0, "🙏", "አመስጋኝ", "Grateful"),
    FOCUSED(1, "🎯", "ትኩረት", "Focused"),
    PEACEFUL(2, "🌿", "ሰላማዊ", "Peaceful"),
    ENERGETIC(3, "✨", "ንቁ", "Energized"),
    REFLECTIVE(4, "🌙", "አሰላሳይ", "Reflective"),
    TIRED(5, "☕", "ድካም", "Tired");

    companion object {
        fun fromCode(code: Int): JournalMood =
            entries.firstOrNull { it.code == code } ?: GRATEFUL
    }
}

data class JournalEntry(
    val dateJdn: Int,
    val mood: JournalMood = JournalMood.GRATEFUL,
    val title: String = "",
    val body: String = "",
    val gratitude: String = ""
)

enum class NoteColorTag(
    val code: Int,
    val amharicLabel: String,
    val englishLabel: String,
    val tintArgb: Long
) {
    GOLD(0, "ወርቅ", "Gold", 0xFFF4BE4AL),
    SKY(1, "ሰማያዊ", "Sky", 0xFF39A3C4L),
    GREEN(2, "አረንጓዴ", "Green", 0xFF52B788L),
    CORAL(3, "ቀይ", "Coral", 0xFFE07A5FL);

    companion object {
        fun fromCode(code: Int): NoteColorTag =
            entries.firstOrNull { it.code == code } ?: GOLD
    }
}

data class DateNote(
    val id: Long = 0L,
    val dateJdn: Int,
    val title: String = "",
    val content: String,
    val colorTag: NoteColorTag = NoteColorTag.GOLD,
    val isPinned: Boolean = false,
    val updatedJdn: Int = 0
)

enum class BirthdayRelation(
    val code: Int,
    val emoji: String,
    val amharicLabel: String,
    val englishLabel: String
) {
    FAMILY(0, "👨‍👩‍👧‍👦", "ቤተሰብ", "Family"),
    FRIEND(1, "🤝", "ጓደኛ", "Friend"),
    WORK(2, "💼", "የሥራ ባልደረባ", "Work"),
    OTHER(3, "🎂", "ሌላ", "Other");

    companion object {
        fun fromCode(code: Int): BirthdayRelation =
            entries.firstOrNull { it.code == code } ?: FRIEND
    }
}

data class BirthdayEntry(
    val id: Long = 0L,
    val personName: String,
    val relation: BirthdayRelation = BirthdayRelation.FAMILY,
    val calendarSystem: CalendarSystem = CalendarSystem.ETHIOPIAN,
    val monthNumber: Int,
    val day: Int,
    val birthYear: Int? = null,
    val notes: String = "",
    val notifyMe: Boolean = true,
    val reminderDaysBefore: List<Int> = listOf(1, 0)
)

data class BirthdayOccurrence(
    val entry: BirthdayEntry,
    val nextEtDate: EtDate,
    val nextGcDate: GcDate,
    val nextJdn: Int,
    val daysRemaining: Int,
    val turningAge: Int?
)

enum class AnniversaryCategory(
    val code: Int,
    val emoji: String,
    val amharicLabel: String,
    val englishLabel: String
) {
    WEDDING(0, "💍", "ጋብቻ / ሰርግ", "Wedding & Love"),
    WORK(1, "🏆", "የሥራ / ምረቃ", "Work & Graduation"),
    FAMILY(2, "🏡", "የቤተሰብ ታሪክ", "Family Milestone"),
    MEMORIAL(3, "🕯️", "መታሰቢያ", "Memorial"),
    PERSONAL(4, "✨", "ልዩ ቀን", "Important Date");

    companion object {
        fun fromCode(code: Int): AnniversaryCategory =
            entries.firstOrNull { it.code == code } ?: PERSONAL
    }
}

data class AnniversaryEntry(
    val id: Long = 0L,
    val title: String,
    val subtitle: String = "",
    val category: AnniversaryCategory = AnniversaryCategory.WEDDING,
    val calendarSystem: CalendarSystem = CalendarSystem.ETHIOPIAN,
    val monthNumber: Int,
    val day: Int,
    val originYear: Int? = null,
    val notifyMe: Boolean = true,
    val reminderDaysBefore: List<Int> = listOf(7, 1, 0)
)

data class AnniversaryOccurrence(
    val entry: AnniversaryEntry,
    val nextEtDate: EtDate,
    val nextGcDate: GcDate,
    val nextJdn: Int,
    val daysRemaining: Int,
    val anniversaryYears: Int?,
    val totalDaysSinceOrigin: Int?
)

enum class EthiopianSeason(val amharicLabel: String, val englishLabel: String) {
    TSEDAY("ጸደይ", "Tseday (Harvest)"),
    BEGA("በጋ", "Bega (Dry Season)"),
    BELG("በልግ", "Belg (Short Rains)"),
    KIREMT("ክረምት", "Kiremt (Main Rains)")
}

data class DateLookupDetails(
    val etDate: EtDate,
    val gcDate: GcDate,
    val weekdayMon0: Int,
    val weekdayAmharic: String,
    val weekdayEnglish: String,
    val season: EthiopianSeason,
    val etDayOfYear: Int,
    val etDaysInYear: Int,
    val gcDayOfYear: Int,
    val gcDaysInYear: Int,
    val isEtLeapYear: Boolean,
    val isGcLeapYear: Boolean,
    val signedDaysFromToday: Int,
    val holidays: List<NationalHoliday>
)

sealed interface DateParseResult {
    data class Success(val etDate: EtDate, val gcDate: GcDate) : DateParseResult
    data object InvalidFormat : DateParseResult
    data class InvalidYear(val minYear: Int, val maxYear: Int) : DateParseResult
    data class InvalidMonth(val maxMonth: Int) : DateParseResult
    data class InvalidDay(val maxDay: Int) : DateParseResult
}
