package com.habeshacalendar.model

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
    val hasUserEvent: Boolean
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
    val notified: Boolean = false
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
    GINBOT_20,
    MAWLID
}

data class NationalHoliday(
    val id: HolidayId,
    val amharicTitle: String,
    val englishTitle: String,
    val etDate: EtDate,
    val weekdayNameAmharic: String,
    val descriptionAmharic: String
)

data class AppSettings(
    val useGeezInApp: Boolean = true,
    val useGeezInWidget: Boolean = true,
    val soundEffectEnabled: Boolean = false,
    val dayClickPopupEnabled: Boolean = true,
    val eulaAccepted: Boolean = false
)

enum class AppScreen {
    HOME,
    YEAR,
    CONVERTER,
    NATIONAL_DAYS,
    USER_EVENTS,
    SETTINGS,
    ABOUT,
    LICENSE
}
