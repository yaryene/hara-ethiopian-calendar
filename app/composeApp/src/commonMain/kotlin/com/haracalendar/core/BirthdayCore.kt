package com.haracalendar.core

import com.haracalendar.model.AppLanguage
import com.haracalendar.model.BirthdayEntry
import com.haracalendar.model.BirthdayOccurrence
import com.haracalendar.model.BirthdayRelation
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.EtDate
import com.haracalendar.model.GcDate

internal data class AnnualDateOccurrence(
    val nextEtDate: EtDate,
    val nextGcDate: GcDate,
    val nextJdn: Int,
    val daysRemaining: Int,
    val yearsElapsed: Int?
)

/**
 * Pure multiplatform domain engine for dual-calendar (Ethiopian & Gregorian) Birthday tracking
 * and shared annual recurring milestone date calculations.
 */
object BirthdayCore {

    val REMINDER_DAY_OPTIONS = listOf(0, 1, 3, 7)

    internal fun isAnnualDateMatch(
        calendarSystem: CalendarSystem,
        monthNumber: Int,
        day: Int,
        etDate: EtDate,
        gcDate: GcDate
    ): Boolean = when (calendarSystem) {
        CalendarSystem.ETHIOPIAN -> {
            val month0 = (monthNumber - 1).coerceIn(0, 12)
            val targetDay = day.coerceIn(1, CalendarCore.etMonthDays(month0, etDate.year))
            etDate.month0 == month0 && etDate.day == targetDay
        }
        CalendarSystem.GREGORIAN -> {
            val month1 = monthNumber.coerceIn(1, 12)
            val targetDay = day.coerceIn(1, CalendarCore.gcMonthDays(month1, gcDate.year))
            gcDate.month1 == month1 && gcDate.day == targetDay
        }
    }

    internal fun yearsElapsedOnYear(
        calendarSystem: CalendarSystem,
        originYear: Int?,
        etYear: Int,
        gcYear: Int
    ): Int? {
        val startYear = originYear ?: return null
        val targetYear = if (calendarSystem == CalendarSystem.ETHIOPIAN) etYear else gcYear
        val diff = targetYear - startYear
        return if (diff >= 0) diff else null
    }

    internal fun resolveAnnualForYear(
        calendarSystem: CalendarSystem,
        monthNumber: Int,
        day: Int,
        calendarYear: Int
    ): Triple<EtDate, GcDate, Int> = when (calendarSystem) {
        CalendarSystem.ETHIOPIAN -> {
            val month0 = (monthNumber - 1).coerceIn(0, 12)
            val clampedDay = day.coerceIn(1, CalendarCore.etMonthDays(month0, calendarYear))
            val et = EtDate(clampedDay, month0, calendarYear)
            val jdn = CalendarCore.etToJdn(et.day, et.month0, et.year)
            Triple(et, CalendarCore.jdnToGc(jdn), jdn)
        }
        CalendarSystem.GREGORIAN -> {
            val month1 = monthNumber.coerceIn(1, 12)
            val clampedDay = day.coerceIn(1, CalendarCore.gcMonthDays(month1, calendarYear))
            val gc = GcDate(clampedDay, month1, calendarYear)
            val jdn = CalendarCore.gcToJdn(gc.day, gc.month1, gc.year)
            Triple(CalendarCore.jdnToEt(jdn), gc, jdn)
        }
    }

    internal fun computeNextAnnualOccurrence(
        calendarSystem: CalendarSystem,
        monthNumber: Int,
        day: Int,
        originYear: Int?,
        todayEt: EtDate
    ): AnnualDateOccurrence {
        val todayJdn = CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year)
        val todayGc = CalendarCore.jdnToGc(todayJdn)
        val baseYear = if (calendarSystem == CalendarSystem.ETHIOPIAN) todayEt.year else todayGc.year

        var (nextEt, nextGc, nextJdn) = resolveAnnualForYear(calendarSystem, monthNumber, day, baseYear)
        if (nextJdn < todayJdn) {
            val rolled = resolveAnnualForYear(calendarSystem, monthNumber, day, baseYear + 1)
            nextEt = rolled.first
            nextGc = rolled.second
            nextJdn = rolled.third
        }
        return AnnualDateOccurrence(
            nextEtDate = nextEt,
            nextGcDate = nextGc,
            nextJdn = nextJdn,
            daysRemaining = (nextJdn - todayJdn).coerceAtLeast(0),
            yearsElapsed = yearsElapsedOnYear(calendarSystem, originYear, nextEt.year, nextGc.year)
        )
    }

    internal fun formatAnnualOriginLabel(
        calendarSystem: CalendarSystem,
        monthNumber: Int,
        day: Int,
        originYear: Int?,
        language: AppLanguage,
        useGeez: Boolean
    ): String = when (calendarSystem) {
        CalendarSystem.ETHIOPIAN -> {
            val m0 = (monthNumber - 1).coerceIn(0, 12)
            val monthName = CalendarCore.etMonthName(m0, language)
            val dayStr = if (useGeez) CalendarCore.formatGeezDay(day) else day.toString()
            val yearSuffix = originYear?.let { y ->
                val yStr = if (useGeez) CalendarCore.formatGeezYear(y) else y.toString()
                ", $yStr ${if (language == AppLanguage.AMHARIC) "ዓ.ም" else "EC"}"
            } ?: ""
            "$monthName $dayStr$yearSuffix"
        }
        CalendarSystem.GREGORIAN -> {
            val m1 = monthNumber.coerceIn(1, 12)
            val monthName = CalendarCore.GC_MONTHS_LONG[m1 - 1]
            val yearSuffix = originYear?.let { ", $it" } ?: ""
            "$monthName $day$yearSuffix"
        }
    }

    fun isBirthdayOnDate(entry: BirthdayEntry, etDate: EtDate, gcDate: GcDate): Boolean =
        isAnnualDateMatch(entry.calendarSystem, entry.monthNumber, entry.day, etDate, gcDate)

    fun turningAgeOnDate(entry: BirthdayEntry, etYear: Int, gcYear: Int): Int? =
        yearsElapsedOnYear(entry.calendarSystem, entry.birthYear, etYear, gcYear)

    fun resolveOccurrenceForYear(entry: BirthdayEntry, calendarYear: Int): Triple<EtDate, GcDate, Int> =
        resolveAnnualForYear(entry.calendarSystem, entry.monthNumber, entry.day, calendarYear)

    fun nextOccurrence(entry: BirthdayEntry, todayEt: EtDate): BirthdayOccurrence {
        val occ = computeNextAnnualOccurrence(
            calendarSystem = entry.calendarSystem,
            monthNumber = entry.monthNumber,
            day = entry.day,
            originYear = entry.birthYear,
            todayEt = todayEt
        )
        return BirthdayOccurrence(
            entry = entry,
            nextEtDate = occ.nextEtDate,
            nextGcDate = occ.nextGcDate,
            nextJdn = occ.nextJdn,
            daysRemaining = occ.daysRemaining,
            turningAge = occ.yearsElapsed
        )
    }

    fun upcomingBirthdays(
        entries: List<BirthdayEntry>,
        todayEt: EtDate,
        query: String = "",
        relationFilter: BirthdayRelation? = null
    ): List<BirthdayOccurrence> {
        val q = query.trim().lowercase()
        return entries
            .filter { b ->
                (relationFilter == null || b.relation == relationFilter) &&
                    (q.isEmpty() ||
                        b.personName.lowercase().contains(q) ||
                        b.notes.lowercase().contains(q) ||
                        b.relation.amharicLabel.lowercase().contains(q) ||
                        b.relation.englishLabel.lowercase().contains(q))
            }
            .map { nextOccurrence(it, todayEt) }
            .sortedWith(
                compareBy<BirthdayOccurrence>(
                    { it.daysRemaining },
                    { it.entry.personName.lowercase() },
                    { it.entry.id }
                )
            )
    }

    fun birthdaysOnDate(
        entries: List<BirthdayEntry>,
        etDate: EtDate,
        gcDate: GcDate
    ): List<BirthdayOccurrence> {
        val jdn = CalendarCore.etToJdn(etDate.day, etDate.month0, etDate.year)
        return entries
            .filter { isBirthdayOnDate(it, etDate, gcDate) }
            .map { entry ->
                BirthdayOccurrence(
                    entry = entry,
                    nextEtDate = etDate,
                    nextGcDate = gcDate,
                    nextJdn = jdn,
                    daysRemaining = 0,
                    turningAge = turningAgeOnDate(entry, etDate.year, gcDate.year)
                )
            }
            .sortedBy { it.entry.personName.lowercase() }
    }

    fun formatBirthDateLabel(
        entry: BirthdayEntry,
        language: AppLanguage,
        useGeez: Boolean
    ): String = formatAnnualOriginLabel(
        calendarSystem = entry.calendarSystem,
        monthNumber = entry.monthNumber,
        day = entry.day,
        originYear = entry.birthYear,
        language = language,
        useGeez = useGeez
    )

    fun formatReminderDayLabel(daysBefore: Int, language: AppLanguage): String = when (daysBefore) {
        0 -> if (language == AppLanguage.AMHARIC) "በዕለቱ (ጠዋት 3:00)" else "On the day (9 AM)"
        1 -> if (language == AppLanguage.AMHARIC) "1 ቀን ቀደም ብሎ" else "1 day before"
        3 -> if (language == AppLanguage.AMHARIC) "3 ቀን ቀደም ብሎ" else "3 days before"
        7 -> if (language == AppLanguage.AMHARIC) "1 ሳምንት ቀደም ብሎ" else "1 week before"
        else -> if (language == AppLanguage.AMHARIC) "$daysBefore ቀን በፊት" else "$daysBefore days before"
    }
}
