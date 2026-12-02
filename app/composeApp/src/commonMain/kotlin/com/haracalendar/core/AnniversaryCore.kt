package com.haracalendar.core

import com.haracalendar.model.AnniversaryCategory
import com.haracalendar.model.AnniversaryEntry
import com.haracalendar.model.AnniversaryOccurrence
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate

/**
 * Pure multiplatform domain engine for Anniversary tracking across Ethiopian and Gregorian dates.
 * Reuses [BirthdayCore]'s dual-calendar annual date resolution so leap years and calendar rollovers stay identical.
 */
object AnniversaryCore {

    fun isAnniversaryOnDate(entry: AnniversaryEntry, etDate: EtDate, gcDate: GcDate): Boolean =
        BirthdayCore.isAnnualDateMatch(entry.calendarSystem, entry.monthNumber, entry.day, etDate, gcDate)

    fun totalDaysSinceOrigin(entry: AnniversaryEntry, targetJdn: Int): Int? {
        val originYear = entry.originYear ?: return null
        val (_, _, originJdn) = BirthdayCore.resolveAnnualForYear(
            calendarSystem = entry.calendarSystem,
            monthNumber = entry.monthNumber,
            day = entry.day,
            calendarYear = originYear
        )
        val delta = targetJdn - originJdn
        return if (delta >= 0) delta else null
    }

    fun nextOccurrence(entry: AnniversaryEntry, todayEt: EtDate): AnniversaryOccurrence {
        val todayJdn = CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year)
        val occ = BirthdayCore.computeNextAnnualOccurrence(
            calendarSystem = entry.calendarSystem,
            monthNumber = entry.monthNumber,
            day = entry.day,
            originYear = entry.originYear,
            todayEt = todayEt
        )
        return AnniversaryOccurrence(
            entry = entry,
            nextEtDate = occ.nextEtDate,
            nextGcDate = occ.nextGcDate,
            nextJdn = occ.nextJdn,
            daysRemaining = occ.daysRemaining,
            anniversaryYears = occ.yearsElapsed,
            totalDaysSinceOrigin = totalDaysSinceOrigin(entry, todayJdn)
        )
    }

    fun upcomingAnniversaries(
        entries: List<AnniversaryEntry>,
        todayEt: EtDate,
        query: String = "",
        categoryFilter: AnniversaryCategory? = null
    ): List<AnniversaryOccurrence> {
        val q = query.trim().lowercase()
        return entries
            .filter { a ->
                (categoryFilter == null || a.category == categoryFilter) &&
                    (q.isEmpty() ||
                        a.title.lowercase().contains(q) ||
                        a.subtitle.lowercase().contains(q) ||
                        a.category.amharicLabel.lowercase().contains(q) ||
                        a.category.englishLabel.lowercase().contains(q))
            }
            .map { nextOccurrence(it, todayEt) }
            .sortedWith(
                compareBy<AnniversaryOccurrence>(
                    { it.daysRemaining },
                    { it.entry.title.lowercase() },
                    { it.entry.id }
                )
            )
    }

    fun anniversariesOnDate(
        entries: List<AnniversaryEntry>,
        etDate: EtDate,
        gcDate: GcDate
    ): List<AnniversaryOccurrence> {
        val jdn = CalendarCore.etToJdn(etDate.day, etDate.month0, etDate.year)
        return entries
            .filter { isAnniversaryOnDate(it, etDate, gcDate) }
            .map { entry ->
                AnniversaryOccurrence(
                    entry = entry,
                    nextEtDate = etDate,
                    nextGcDate = gcDate,
                    nextJdn = jdn,
                    daysRemaining = 0,
                    anniversaryYears = BirthdayCore.yearsElapsedOnYear(
                        entry.calendarSystem,
                        entry.originYear,
                        etDate.year,
                        gcDate.year
                    ),
                    totalDaysSinceOrigin = totalDaysSinceOrigin(entry, jdn)
                )
            }
            .sortedBy { it.entry.title.lowercase() }
    }

    fun formatOriginDateLabel(
        entry: AnniversaryEntry,
        language: AppLanguage,
        useGeez: Boolean
    ): String = BirthdayCore.formatAnnualOriginLabel(
        calendarSystem = entry.calendarSystem,
        monthNumber = entry.monthNumber,
        day = entry.day,
        originYear = entry.originYear,
        language = language,
        useGeez = useGeez
    )

    fun formatOrdinalYears(years: Int, language: AppLanguage): String {
        if (language == AppLanguage.AMHARIC) {
            return if (years == 0) "መጀመሪያ ቀን" else "${years}ኛ ዓመት"
        }
        if (years == 0) return "Origin Day"
        val mod100 = years % 100
        val suffix = when {
            mod100 in 11..13 -> "th"
            years % 10 == 1 -> "st"
            years % 10 == 2 -> "nd"
            years % 10 == 3 -> "rd"
            else -> "th"
        }
        return "$years$suffix Year"
    }

    fun isMilestoneYear(years: Int?): Boolean =
        years != null && (years == 1 || (years >= 5 && years % 5 == 0))
}
