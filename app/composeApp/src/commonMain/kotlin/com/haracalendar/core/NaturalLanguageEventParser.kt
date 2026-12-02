package com.haracalendar.core

import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.DateParseResult
import com.haracalendar.model.EtDate
import com.haracalendar.model.EventRepeat
import com.haracalendar.model.GcDate
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.UserEvent
import kotlin.math.abs

/** Why the parsed date or repetition must not be saved without the user correcting it. */
enum class ParseIssue {
    /** A date was written but does not exist, e.g. "February 30". */
    INVALID_DATE,

    /** The sentence points at a day before today. */
    PAST_DATE,

    /** A relative expression was recognised but cannot be turned into a day. */
    UNCLEAR_DATE,

    /** A repetition was requested that events cannot represent, e.g. monthly. */
    UNSUPPORTED_REPEAT
}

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
    val hasExplicitTime: Boolean,
    val repeat: EventRepeat = EventRepeat.NONE,
    val repeatsYearly: Boolean = false,
    val issue: ParseIssue? = null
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
            notifyThisYearOnly = !repeatsYearly,
            importance = rec.importance,
            reminderOffsetsMinutes = rec.recommendedOffsetsMinutes,
            repeat = repeat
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

        // 0. Extract repetition first, so "every Monday" is not mistaken for a single Monday
        val repetition = extractRepetition(working, todayJdn, todayWd)
        if (repetition != null) working = repetition.remainingText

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
        var resolvedJdn = repetition?.firstJdn ?: todayJdn
        var hasExplicitDate = repetition?.firstJdn != null
        var issue = repetition?.issue

        val dateExtraction = extractDate(working, todayEt, todayGc, todayJdn, todayWd, activeSystem)
        if (dateExtraction != null) {
            val target = dateExtraction.targetJdn
            if (target != null) {
                val weekday = repetition?.weekday
                // "every Monday starting Dec 10" begins on the first Monday on or after that day
                resolvedJdn = if (weekday != null) firstWeekdayOnOrAfter(target, weekday) else target
                hasExplicitDate = true
            }
            if (issue == null) {
                issue = dateExtraction.issue
                    ?: ParseIssue.PAST_DATE.takeIf { target != null && target < todayJdn }
            }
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
            .replace(Regex("""^(?:to|on|for|at|by|about|and|starting|from)\b\s*""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s*\b(?:on|at|for|by|this|next|to|starting|from)\s*$""", RegexOption.IGNORE_CASE), "")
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
            hasExplicitTime = hasExplicitTime,
            repeat = repetition?.repeat ?: EventRepeat.NONE,
            repeatsYearly = repetition?.yearly ?: false,
            issue = issue
        )
    }

    private data class TimeResult(val hour24: Int, val minute: Int, val remainingText: String)
    /** [targetJdn] is null when a date was written but could not be resolved; [issue] then says why. */
    private data class DateResult(
        val targetJdn: Int?,
        val remainingText: String,
        val issue: ParseIssue? = null
    )

    private data class RepetitionResult(
        val remainingText: String,
        val repeat: EventRepeat = EventRepeat.NONE,
        val yearly: Boolean = false,
        val weekday: Int? = null,
        val firstJdn: Int? = null,
        val issue: ParseIssue? = null
    )

    private const val END = """(?=$|\s|,|\.)"""

    private val NUMBER_WORDS: Map<String, Int> = mapOf(
        "a" to 1, "an" to 1, "one" to 1, "two" to 2, "three" to 3, "four" to 4, "five" to 5, "six" to 6,
        "seven" to 7, "eight" to 8, "nine" to 9, "ten" to 10, "eleven" to 11, "twelve" to 12
    )
    private val NUMBER_PATTERN = """\d{1,3}|""" + NUMBER_WORDS.keys.sortedByDescending { it.length }.joinToString("|")
    private val WEEKDAY_PATTERN =
        WEEKDAY_ALIASES.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }

    private val UNSUPPORTED_REPEAT_REGEX = Regex(
        """(?:^|\s)(?:(?:every|each)\s+(?:months?|weekdays?|weekends?|other\s+\S+|second\s+\S+|(?:\d+|two|three|four|five|six)\s+\S+|hours?|minutes?|""" +
            """(?:$WEEKDAY_PATTERN)\s*(?:,|and|&)\s*(?:$WEEKDAY_PATTERN))|(?:monthly|biweekly|fortnightly)(?=$|,|\.|\s+(?:on|at|from|starting)\s)|በየወሩ)$END""",
        RegexOption.IGNORE_CASE
    )
    private val EVERY_WEEKDAY_REGEX = Regex(
        """(?:^|\s)(?:on\s+)?(?:(?:every|each)\s+(?:week\s+on\s+)?($WEEKDAY_PATTERN)s?|(?:በየሳምንቱ|ዘወትር|ሁልጊዜ|በየ)\s*($WEEKDAY_PATTERN)(?:ው|ዉ)?)$END""",
        RegexOption.IGNORE_CASE
    )
    private val PERIODIC_REGEX = Regex(
        """(?:^|\s)(?:(?:every|each)\s+(day|morning|afternoon|evening|night|week|year)$END|""" +
            """(daily|weekly|yearly|annually)(?=$|,|\.|\s+(?:on|at|from|starting)\s)|(በየቀኑ|በየዕለቱ|በየሳምንቱ|በየዓመቱ)$END)""",
        RegexOption.IGNORE_CASE
    )

    private fun firstWeekdayOnOrAfter(jdn: Int, weekdayMon0: Int): Int =
        jdn + (weekdayMon0 - CalendarCore.weekdayMon0FromJdn(jdn) + 7) % 7

    private fun extractRepetition(input: String, todayJdn: Int, todayWd: Int): RepetitionResult? {
        UNSUPPORTED_REPEAT_REGEX.find(input)?.let { m ->
            return RepetitionResult(removeAndCollapse(input, m.range), issue = ParseIssue.UNSUPPORTED_REPEAT)
        }
        EVERY_WEEKDAY_REGEX.find(input)?.let { m ->
            val weekday = WEEKDAY_ALIASES[(m.groupValues[1] + m.groupValues[2]).lowercase()] ?: return@let
            return RepetitionResult(
                remainingText = removeAndCollapse(input, m.range),
                repeat = EventRepeat.WEEKLY,
                weekday = weekday,
                firstJdn = todayJdn + (weekday - todayWd + 7) % 7
            )
        }
        PERIODIC_REGEX.find(input)?.let { m ->
            val word = m.groupValues.drop(1).first { it.isNotEmpty() }.lowercase()
            // Keep the part of the day so the time step can still read it
            val keep = when (word) {
                "morning", "afternoon", "evening" -> " $word "
                "night" -> " tonight "
                else -> " "
            }
            val rest = input.replaceRange(m.range, keep).replace(Regex("""\s+"""), " ").trim()
            return when (word) {
                "year", "yearly", "annually", "በየዓመቱ" -> RepetitionResult(rest, yearly = true)
                "week", "weekly", "በየሳምንቱ" -> RepetitionResult(rest, repeat = EventRepeat.WEEKLY)
                else -> RepetitionResult(rest, repeat = EventRepeat.DAILY, firstJdn = todayJdn)
            }
        }
        return null
    }

    private fun addGcMonths(from: GcDate, months: Int): Int {
        val (month1, year) = CalendarCore.shiftGcMonth(from.month1, from.year, months)
        val day = from.day.coerceAtMost(CalendarCore.gcMonthDays(month1, year))
        return CalendarCore.gcToJdn(day, month1, year)
    }

    /** "in three days", "two weeks from today", "a month from now", "next week", "two days ago". */
    private fun extractRelativeDate(input: String, todayGc: GcDate, todayJdn: Int): DateResult? {
        val offsetRegex = Regex(
            """(?:^|\s)(?:(?:in|after)\s+($NUMBER_PATTERN)\s+(minute|hour|day|week|month|year)s?(?:'?\s+time)?|""" +
                """($NUMBER_PATTERN)\s+(minute|hour|day|week|month|year)s?\s+(from\s+(?:today|now)|later|ago))$END""",
            RegexOption.IGNORE_CASE
        )
        offsetRegex.find(input)?.let { m ->
            val amountText = (m.groupValues[1] + m.groupValues[3]).lowercase()
            val amount = amountText.toIntOrNull() ?: NUMBER_WORDS[amountText] ?: return@let
            val rest = removeAndCollapse(input, m.range)
            if (m.groupValues[5].equals("ago", ignoreCase = true)) {
                return DateResult(null, rest, ParseIssue.PAST_DATE)
            }
            return when ((m.groupValues[2] + m.groupValues[4]).lowercase()) {
                "day" -> DateResult(todayJdn + amount, rest)
                "week" -> DateResult(todayJdn + amount * 7, rest)
                "month" -> DateResult(addGcMonths(todayGc, amount), rest)
                "year" -> DateResult(addGcMonths(todayGc, amount * 12), rest)
                else -> DateResult(null, rest, ParseIssue.UNCLEAR_DATE) // minutes/hours need the current clock
            }
        }
        Regex("""(?:^|\s)next\s+(week|month)$END""", RegexOption.IGNORE_CASE).find(input)?.let { m ->
            val jdn = if (m.groupValues[1].equals("week", ignoreCase = true)) todayJdn + 7 else addGcMonths(todayGc, 1)
            return DateResult(jdn, removeAndCollapse(input, m.range))
        }
        Regex("""(?:^|\s)(?:yesterday|ትናንት|ትላንት|last\s+(?:week|month|$WEEKDAY_PATTERN))$END""", RegexOption.IGNORE_CASE)
            .find(input)?.let { m ->
                return DateResult(null, removeAndCollapse(input, m.range), ParseIssue.PAST_DATE)
            }
        return null
    }

    /** Next date on or after today with this month and day, skipping years where it does not exist. */
    private fun nextMonthDay(startYear: Int, todayJdn: Int, day: Int, daysIn: (Int) -> Int, toJdn: (Int) -> Int): Int? =
        (startYear..startYear + 8).firstNotNullOfOrNull { year ->
            if (day in 1..daysIn(year)) toJdn(year).takeIf { it >= todayJdn } else null
        }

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
        // 1. Explicit dd/mm/yyyy, dd-mm-yyyy or yyyy-mm-dd
        val numericDateRegex = Regex(
            """(?:^|\s)(?:on\s+)?(?:(\d{1,2})[/-](\d{1,2})[/-](\d{4})|(\d{4})-(\d{1,2})-(\d{1,2}))$END""",
            RegexOption.IGNORE_CASE
        )
        numericDateRegex.find(input)?.let { m ->
            val g = m.groupValues
            val dateToken = if (g[1].isNotEmpty()) "${g[1]}/${g[2]}/${g[3]}" else "${g[6]}/${g[5]}/${g[4]}"
            val system = inferCalendarSystem(dateToken, todayEt, todayGc, activeSystem)
            val parsed = CalendarCore.parseDdMmYyyy(dateToken, system)
            val rest = removeAndCollapse(input, m.range)
            return if (parsed is DateParseResult.Success) {
                DateResult(CalendarCore.etToJdn(parsed.etDate.day, parsed.etDate.month0, parsed.etDate.year), rest)
            } else {
                DateResult(null, rest, ParseIssue.INVALID_DATE)
            }
        }

        // 2. Relative expressions
        extractRelativeDate(input, todayGc, todayJdn)?.let { return it }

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
        val tomorrowRegex = Regex("""(?:^|\s)(?:tomorrow|tommorow|tommorrow|tomorow|tomorro|tmrw|ነገ)(?=$|\s|,|\.)""", RegexOption.IGNORE_CASE)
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

        // 7. Month name + day ("December 15") or day + month name ("15th of December"), optional year
        val monthPattern = (GC_MONTH_ALIASES.keys + ET_MONTH_ALIASES.keys)
            .sortedByDescending { it.length }
            .joinToString("|") { Regex.escape(it) }
        val monthDayRegex = Regex(
            """(?:^|\s)(?:on\s+)?(?:the\s+)?(?:($monthPattern)\s+(\d{1,2})(?:st|nd|rd|th)?|""" +
                """(\d{1,2})(?:st|nd|rd|th)?\s+(?:of\s+)?($monthPattern))(?:,?\s+(\d{4}))?$END""",
            RegexOption.IGNORE_CASE
        )
        monthDayRegex.find(input)?.let { m ->
            val g = m.groupValues
            val monthToken = (g[1] + g[4]).lowercase()
            val day = (g[2] + g[3]).toInt()
            val explicitYear = g[5].toIntOrNull()
            val gcMonth = GC_MONTH_ALIASES[monthToken]
            val etMonth = ET_MONTH_ALIASES[monthToken]
            val daysIn: (Int) -> Int
            val toJdn: (Int) -> Int
            val thisYear: Int
            if (gcMonth != null) {
                daysIn = { CalendarCore.gcMonthDays(gcMonth, it) }
                toJdn = { CalendarCore.gcToJdn(day, gcMonth, it) }
                thisYear = todayGc.year
            } else {
                val month0 = etMonth ?: return@let
                daysIn = { CalendarCore.etMonthDays(month0, it) }
                toJdn = { CalendarCore.etToJdn(day, month0, it) }
                thisYear = todayEt.year
            }
            val jdn = if (explicitYear != null) {
                if (day in 1..daysIn(explicitYear)) toJdn(explicitYear) else null
            } else {
                nextMonthDay(thisYear, todayJdn, day, daysIn, toJdn)
            }
            return DateResult(
                targetJdn = jdn,
                remainingText = removeAndCollapse(input, m.range),
                issue = if (jdn == null) ParseIssue.INVALID_DATE else null
            )
        }

        return null
    }

    /**
     * Ethiopian years run 7-8 behind Gregorian ones, so the calendar whose current year is closest
     * to the written year is the one meant. A tie falls back to the calendar the app is showing.
     */
    private fun inferCalendarSystem(
        dateText: String,
        todayEt: EtDate,
        todayGc: GcDate,
        fallback: CalendarSystem
    ): CalendarSystem {
        val year = dateText.substringAfterLast('/').toIntOrNull() ?: return fallback
        val etDistance = abs(year - todayEt.year)
        val gcDistance = abs(year - todayGc.year)
        return when {
            abs(etDistance - gcDistance) <= 1 -> fallback
            etDistance < gcDistance -> CalendarSystem.ETHIOPIAN
            else -> CalendarSystem.GREGORIAN
        }
    }

    private fun removeAndCollapse(input: String, range: IntRange): String {
        return input.removeRange(range).replace(Regex("""\s+"""), " ").trim()
    }
}
