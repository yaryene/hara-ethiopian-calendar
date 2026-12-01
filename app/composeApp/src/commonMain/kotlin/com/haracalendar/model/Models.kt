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
    val language: AppLanguage = AppLanguage.AMHARIC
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
