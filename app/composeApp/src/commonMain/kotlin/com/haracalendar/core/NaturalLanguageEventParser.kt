package com.haracalendar.core

import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.DateParseResult
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.UserEvent

data class ParsedNaturalEvent(
    val title: String,
    val place: String,
    val etDate: EtDate,
    val gcDate: GcDate,
    val hour12: Int,
    val minute: Int,
    val magnitude: TimeMagnitude,
    val hour24: Int,
    val notifyMe: Boolean,
    val hasExplicitDate: Boolean,
    val hasExplicitTime: Boolean
) {
    fun toUserEvent(): UserEvent {
        val rec = SmartReminderEngine.recommend(title, place)
        return UserEvent(
            name = title,
            place = place,
            year = etDate.year,
            month0 = etDate.month0,
            day = etDate.day,
            hour = hour12,
            minute = minute,
            magnitude = magnitude,
            notifyMe = notifyMe,
            notifyThisYearOnly = true,
            importance = rec.importance,
            reminderOffsetsMinutes = rec.recommendedOffsetsMinutes
        )
    }
}

/**
 * Offline multiplatform natural language parser for creating Ethiopian & Gregorian calendar events.
 * Supports English and Amharic date, weekday, time, location, and reminder expressions, e.g.:
 *   "Remind me to call my brother next Friday at 3 PM"
 *   "Dinner tomorrow at 7:30 pm at Bole"
 */
object NaturalLanguageEventParser {

    private val WEEKDAY_ALIASES: Map<String, Int> = mapOf(
        "monday" to 0, "mon" to 0, "ሰኞ" to 0,
        "tuesday" to 1, "tue" to 1, "tues" to 1, "ማክሰኞ" to 1,
        "wednesday" to 2, "wed" to 2, "ረቡዕ" to 2,
        "thursday" to 3, "thu" to 3, "thur" to 3, "thurs" to 3, "ሐሙስ" to 3,
        "friday" to 4, "fri" to 4, "አርብ" to 4, "ዓርብ" to 4,
        "saturday" to 5, "sat" to 5, "ቅዳሜ" to 5,
        "sunday" to 6, "sun" to 6, "እሁድ" to 6, "እሑድ" to 6
    )

    private val GC_MONTH_ALIASES: Map<String, Int> = mapOf(
        "january" to 1, "jan" to 1,
        "february" to 2, "feb" to 2,
        "march" to 3, "mar" to 3,
        "april" to 4, "apr" to 4,
        "may" to 5,
        "june" to 6, "jun" to 6,
        "july" to 7, "jul" to 7,
        "august" to 8, "aug" to 8,
        "september" to 9, "sep" to 9, "sept" to 9,
        "october" to 10, "oct" to 10,
        "november" to 11, "nov" to 11,
        "december" to 12, "dec" to 12
    )

    private val ET_MONTH_ALIASES: Map<String, Int> = mapOf(
        "meskerem" to 0, "መስከረም" to 0,
        "tikimt" to 1, "ጥቅምት" to 1,
        "hidar" to 2, "ሕዳር" to 2, "ኅዳር" to 2,
        "tahsas" to 3, "ታህሳስ" to 3, "ታኅሣሥ" to 3,
        "tir" to 4, "ጥር" to 4,
        "yekatit" to 5, "የካቲት" to 5,
        "megabit" to 6, "መጋቢት" to 6,
        "miazia" to 7, "ሚያዝያ" to 7, "ሚያዚያ" to 7,
        "ginbot" to 8, "ግንቦት" to 8,
        "sene" to 9, "ሰኔ" to 9,
        "hamle" to 10, "ሐምሌ" to 10,
        "nehase" to 11, "ነሐሴ" to 11,
        "pagume" to 12, "ጳጉሜ" to 12, "ጳጕሜ" to 12
    )

    private val REMINDER_PREFIX_REGEX = Regex(
        """^(?:please\s+)?(?:remind\s+me\s+(?:to\s+|about\s+)?|set\s+(?:a\s+)?reminder\s+(?:to\s+|for\s+|about\s+)?|reminder\s*(?::|\s+to|\s+for)?\s*|schedule\s+(?:a\s+|an\s+)?|add\s+(?:an?\s+)?event\s+(?:to\s+|for\s+)?|plan\s+to\s+|አስታውሰኝ\s*)""",
        RegexOption.IGNORE_CASE
    )

    fun parse(
        rawInput: String,
        todayEt: EtDate,
        activeSystem: CalendarSystem = CalendarSystem.ETHIOPIAN
    ): ParsedNaturalEvent? {
        val trimmed = rawInput.trim().replace(Regex("""\s+"""), " ")
        if (trimmed.isEmpty()) return null

        val todayJdn = CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year)
        val todayGc = CalendarCore.jdnToGc(todayJdn)
        val todayWd = CalendarCore.weekdayMon0FromJdn(todayJdn)

        var working = trimmed
        var notifyMe = true

        val prefixMatch = REMINDER_PREFIX_REGEX.find(working)
        if (prefixMatch != null) {
            notifyMe = true
            working = working.removeRange(prefixMatch.range).trim()
        }

        // 1. Extract Time
        var hour24 = 9 // Sensible default 9:00 AM (3:00 Morning EC) if omitted
        var minute = 0
        var hasExplicitTime = false

        val timeExtraction = extractTime(working)
        if (timeExtraction != null) {
            hour24 = timeExtraction.hour24
            minute = timeExtraction.minute
            hasExplicitTime = true
            working = timeExtraction.remainingText
        }

        // 2. Extract Date
        var resolvedJdn = todayJdn
        var hasExplicitDate = false

        val dateExtraction = extractDate(working, todayEt, todayGc, todayJdn, todayWd, activeSystem)
        if (dateExtraction != null) {
            resolvedJdn = dateExtraction.targetJdn
            hasExplicitDate = true
            working = dateExtraction.remainingText
        }

        // 3. Extract optional trailing Location ("... at <Place>" or "... in <Place>")
        var place = ""
        val locationMatch = Regex(
            """(?:^|\s)(?:at|in)\s+([A-Za-z0-9\u1200-\u137F][A-Za-z0-9\u1200-\u137F\s,.'-]{1,40})$""",
            RegexOption.IGNORE_CASE
        ).find(working)
        if (locationMatch != null) {
            val candidatePlace = locationMatch.groupValues[1].trim()
            if (candidatePlace.isNotEmpty()) {
                place = candidatePlace
                working = working.removeRange(locationMatch.range).trim()
            }
        }

        // 4. Clean up remaining title (strip dangling prepositions & punctuation)
        var title = working
            .replace(Regex("""^(?:to|on|for|at|by|about|and)\b\s*""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s*\b(?:on|at|for|by|this|next|to)\s*$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+"""), " ")
            .trim(' ', '.', ',', '-', ':', ';')

        if (title.isEmpty()) {
            title = trimmed
        } else {
            val first = title.first()
            if (first.isLowerCase()) {
                title = first.uppercaseChar() + title.substring(1)
            }
        }

        val resolvedEt = CalendarCore.jdnToEt(resolvedJdn)
        val resolvedGc = CalendarCore.jdnToGc(resolvedJdn)
        val (hour12, magnitude) = CalendarCore.to12HourFrom24(hour24)

        return ParsedNaturalEvent(
            title = title,
            place = place,
            etDate = resolvedEt,
            gcDate = resolvedGc,
            hour12 = hour12,
            minute = minute,
            magnitude = magnitude,
            hour24 = hour24,
            notifyMe = notifyMe,
            hasExplicitDate = hasExplicitDate,
            hasExplicitTime = hasExplicitTime
        )
    }

    private data class TimeResult(val hour24: Int, val minute: Int, val remainingText: String)
    private data class DateResult(val targetJdn: Int, val remainingText: String)

    private fun extractTime(input: String): TimeResult? {
        // Amharic period + hour, e.g. "ጠዋት 3 ሰዓት" / "ምሽት 1:30"
        val amharicTimeRegex = Regex(
            """(?:^|\s)(ጠዋት|ቀን|ምሽት|ሌሊት)\s+(\d{1,2})(?::(\d{2}))?(?:\s*ሰዓት)?(?=$|\s|,|\.)"""
        )
        amharicTimeRegex.find(input)?.let { m ->
            val mag = when (m.groupValues[1]) {
                "ጠዋት" -> TimeMagnitude.MORNING
                "ቀን" -> TimeMagnitude.DAY
                "ምሽት" -> TimeMagnitude.EVENING
                else -> TimeMagnitude.MIDNIGHT
            }
            val h12 = (m.groupValues[2].toIntOrNull() ?: 3).coerceIn(1, 12)
            val min = (m.groupValues[3].toIntOrNull() ?: 0).coerceIn(0, 59)
            val h24 = CalendarCore.to24Hour(h12, mag)
            return TimeResult(h24, min, removeAndCollapse(input, m.range))
        }

        // Standard 12-hour clock with AM/PM, e.g. "at 3 PM", "9:30am", "12:15 p.m."
        val amPmRegex = Regex(
            """(?:^|\s)(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*(am|pm|a\.m\.|p\.m\.)(?=$|\s|,|\.)""",
            RegexOption.IGNORE_CASE
        )
        amPmRegex.find(input)?.let { m ->
            val rawHour = m.groupValues[1].toIntOrNull()
            val min = (m.groupValues[2].toIntOrNull() ?: 0).coerceIn(0, 59)
            val meridiem = m.groupValues[3].lowercase()
            if (rawHour != null && rawHour in 1..12) {
                val isPm = meridiem.startsWith("p")
                val h24 = when {
                    rawHour == 12 && !isPm -> 0
                    rawHour == 12 && isPm -> 12
                    isPm -> rawHour + 12
                    else -> rawHour
                }
                return TimeResult(h24, min, removeAndCollapse(input, m.range))
            }
        }

        // Explicit 24-hour HH:MM, e.g. "at 15:30" or "08:45"
        val hhMmRegex = Regex(
            """(?:^|\s)(?:at\s+)?(\d{1,2}):(\d{2})(?=$|\s|,|\.)""",
            RegexOption.IGNORE_CASE
        )
        hhMmRegex.find(input)?.let { m ->
            val h = m.groupValues[1].toIntOrNull()
            val min = m.groupValues[2].toIntOrNull()
            if (h != null && min != null && h in 0..23 && min in 0..59) {
                return TimeResult(h, min, removeAndCollapse(input, m.range))
            }
        }

        // Bare "at 3" / "at 10" (assume 1..7 -> PM daytime unless context says morning? Keep simple: 1..6 -> PM (13..18), 7..11 -> AM, 12 -> noon)
        val bareAtHour = Regex(
            """(?:^|\s)at\s+(\d{1,2})(?=$|\s|,|\.)""",
            RegexOption.IGNORE_CASE
        )
        bareAtHour.find(input)?.let { m ->
            val h = m.groupValues[1].toIntOrNull()
            if (h != null && h in 1..23) {
                val h24 = when {
                    h in 1..6 -> h + 12
                    h in 7..12 -> h
                    else -> h
                }
                return TimeResult(h24, 0, removeAndCollapse(input, m.range))
            }
        }

        // Named times of day
        val namedRegex = Regex(
            """(?:^|\s)(?:at\s+|in\s+the\s+|this\s+)?(noon|midnight|morning|afternoon|evening|tonight)(?=$|\s|,|\.)""",
            RegexOption.IGNORE_CASE
        )
        namedRegex.find(input)?.let { m ->
            val word = m.groupValues[1].lowercase()
            val h24 = when (word) {
                "noon" -> 12
                "midnight" -> 0
                "morning" -> 9
                "afternoon" -> 15
                "evening" -> 19
                "tonight" -> 20
                else -> 9
            }
            // Keep "tonight" if we still want date extractor? Wait: "tonight" implies today; removing it cleanly resolves today by default anyway!
            return TimeResult(h24, 0, removeAndCollapse(input, m.range))
        }

        return null
    }

    private fun extractDate(
        input: String,
        todayEt: EtDate,
        todayGc: GcDate,
        todayJdn: Int,
        todayWd: Int,
        activeSystem: CalendarSystem
    ): DateResult? {
        // 1. Explicit dd/mm/yyyy or dd-mm-yyyy
        val numericDateRegex = Regex("""(?:^|\s)(?:on\s+)?(\d{1,2}[/-]\d{1,2}[/-]\d{4})(?=$|\s|,|\.)""", RegexOption.IGNORE_CASE)
        numericDateRegex.find(input)?.let { m ->
            val dateToken = m.groupValues[1].replace('-', '/')
            val inferredSystem = inferCalendarSystemFromYear(dateToken, activeSystem)
            val parsed = CalendarCore.parseDdMmYyyy(dateToken, inferredSystem)
            if (parsed is DateParseResult.Success) {
                val jdn = CalendarCore.etToJdn(parsed.etDate.day, parsed.etDate.month0, parsed.etDate.year)
                return DateResult(jdn, removeAndCollapse(input, m.range))
            }
        }

        // 2. "in N days" / "after N days"
        val inDaysRegex = Regex("""(?:^|\s)(?:in|after)\s+(\d{1,3})\s+days?(?=$|\s|,|\.)""", RegexOption.IGNORE_CASE)
        inDaysRegex.find(input)?.let { m ->
            val offset = m.groupValues[1].toIntOrNull()
            if (offset != null && offset >= 0) {
                return DateResult(todayJdn + offset, removeAndCollapse(input, m.range))
            }
        }

        // 3. "day after tomorrow" / Amharic "ከነገ ወዲያ"
        val dayAfterTomorrowRegex = Regex("""(?:^|\s)(?:the\s+)?day\s+after\s+tomorrow(?=$|\s|,|\.)""", RegexOption.IGNORE_CASE)
        dayAfterTomorrowRegex.find(input)?.let { m ->
            return DateResult(todayJdn + 2, removeAndCollapse(input, m.range))
        }
        val amharicDayAfter = Regex("""(?:^|\s)ከነገ\s*ወዲያ(?=$|\s|,|\.)""")
        amharicDayAfter.find(input)?.let { m ->
            return DateResult(todayJdn + 2, removeAndCollapse(input, m.range))
        }

        // 4. "tomorrow" / "tmrw" / "ነገ"
        val tomorrowRegex = Regex("""(?:^|\s)(?:tomorrow|tmrw|ነገ)(?=$|\s|,|\.)""", RegexOption.IGNORE_CASE)
        tomorrowRegex.find(input)?.let { m ->
            return DateResult(todayJdn + 1, removeAndCollapse(input, m.range))
        }

        // 5. "today" / "ዛሬ"
        val todayRegex = Regex("""(?:^|\s)(?:today|ዛሬ)(?=$|\s|,|\.)""", RegexOption.IGNORE_CASE)
        todayRegex.find(input)?.let { m ->
            return DateResult(todayJdn, removeAndCollapse(input, m.range))
        }

        // 6. Weekdays: "(next | this | on | የፊታችን )?<weekday>"
        val wdNamesPattern = WEEKDAY_ALIASES.keys.joinToString("|") { Regex.escape(it) }
        val weekdayRegex = Regex(
            """(?:^|\s)(?:(next|this|on|የፊታችን)\s+)?($wdNamesPattern)(?=$|\s|,|\.)""",
            RegexOption.IGNORE_CASE
        )
        weekdayRegex.find(input)?.let { m ->
            val modifier = m.groupValues[1].lowercase()
            val wdWord = m.groupValues[2].lowercase()
            val targetWd = WEEKDAY_ALIASES[wdWord]
            if (targetWd != null) {
                val delta = if (modifier == "next") {
                    // Calendar-week "next <weekday>": Monday-Sunday week following the current week
                    7 - todayWd + targetWd
                } else {
                    val diff = (targetWd - todayWd + 7) % 7
                    if (modifier == "this" || modifier.isEmpty()) {
                        diff
                    } else {
                        if (diff == 0) 7 else diff
                    }
                }
                return DateResult(todayJdn + delta, removeAndCollapse(input, m.range))
            }
        }

        // 7. Month Name + Day (+ optional Year) for both GC and EC months
        val allMonthPattern = (GC_MONTH_ALIASES.keys + ET_MONTH_ALIASES.keys).joinToString("|") { Regex.escape(it) }
        val monthDayRegex = Regex(
            """(?:^|\s)(?:on\s+)?($allMonthPattern)\s+(\d{1,2})(?:st|nd|rd|th)?(?:,?\s+(\d{4}))?(?=$|\s|,|\.)""",
            RegexOption.IGNORE_CASE
        )
        monthDayRegex.find(input)?.let { m ->
            val monthToken = m.groupValues[1].lowercase()
            val day = m.groupValues[2].toIntOrNull()
            val explicitYear = m.groupValues[3].toIntOrNull()

            if (day != null) {
                GC_MONTH_ALIASES[monthToken]?.let { month1 ->
                    var year = explicitYear ?: todayGc.year
                    var maxDay = CalendarCore.gcMonthDays(month1, year)
                    if (day in 1..maxDay) {
                        var jdn = CalendarCore.gcToJdn(day, month1, year)
                        if (explicitYear == null && jdn < todayJdn) {
                            year += 1
                            maxDay = CalendarCore.gcMonthDays(month1, year)
                            if (day <= maxDay) jdn = CalendarCore.gcToJdn(day, month1, year)
                        }
                        return DateResult(jdn, removeAndCollapse(input, m.range))
                    }
                }
                ET_MONTH_ALIASES[monthToken]?.let { month0 ->
                    var year = explicitYear ?: todayEt.year
                    var maxDay = CalendarCore.etMonthDays(month0, year)
                    if (day in 1..maxDay) {
                        var jdn = CalendarCore.etToJdn(day, month0, year)
                        if (explicitYear == null && jdn < todayJdn) {
                            year += 1
                            maxDay = CalendarCore.etMonthDays(month0, year)
                            if (day <= maxDay) jdn = CalendarCore.etToJdn(day, month0, year)
                        }
                        return DateResult(jdn, removeAndCollapse(input, m.range))
                    }
                }
            }
        }

        return null
    }

    private fun inferCalendarSystemFromYear(dateText: String, fallback: CalendarSystem): CalendarSystem {
        val parts = dateText.split('/')
        val year = parts.getOrNull(2)?.toIntOrNull() ?: return fallback
        return when {
            year in 1990..2035 && fallback == CalendarSystem.ETHIOPIAN -> CalendarSystem.ETHIOPIAN
            year >= 2036 -> CalendarSystem.GREGORIAN
            year < 2015 -> CalendarSystem.GREGORIAN
            else -> fallback
        }
    }

    private fun removeAndCollapse(input: String, range: IntRange): String {
        return input.removeRange(range).replace(Regex("""\s+"""), " ").trim()
    }
}
