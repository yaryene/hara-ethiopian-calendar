package com.haracalendar.core

import com.haracalendar.model.AnniversaryEntry
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.BirthdayEntry
import com.haracalendar.model.DateNote
import com.haracalendar.model.EtDate
import com.haracalendar.model.EventRepeat
import com.haracalendar.model.GcDate
import com.haracalendar.model.Habit
import com.haracalendar.model.HabitFrequency
import com.haracalendar.model.JournalEntry
import com.haracalendar.model.PlannerBlock
import com.haracalendar.model.TodoItem
import com.haracalendar.model.TodoPriority
import com.haracalendar.model.UserEvent

enum class AgendaItemKind {
    HOLIDAY,
    BIRTHDAY,
    ANNIVERSARY,
    PLANNER_BLOCK,
    EVENT,
    TODO,
    HABIT_SUMMARY
}

data class AgendaItem(
    val kind: AgendaItemKind,
    val title: String,
    val subtitle: String,
    val isCompleted: Boolean = false
)

data class CountdownItem(
    val title: String,
    val subtitle: String,
    val daysRemaining: Int,
    val targetEt: EtDate,
    val targetGc: GcDate,
    val isHoliday: Boolean
)

data class WeeklyReviewSummary(
    val weekOffset: Int,
    val weekStartJdn: Int,
    val weekEndJdn: Int,
    val completedTasks: List<TodoItem>,
    val missedTasks: List<TodoItem>,
    val upcomingOpenTasks: List<TodoItem>,
    val completedOnTimeCount: Int,
    val completedLateCount: Int,
    val carryoverOverdueCount: Int,
    val completionRatePercent: Int,
    val completedByPriority: Map<TodoPriority, Int>,
    val missedByPriority: Map<TodoPriority, Int>,
    val habitCheckInsThisWeek: Int,
    val habitTargetTotalThisWeek: Int,
    val plannerDoneCount: Int,
    val plannerTotalCount: Int,
    val plannedMinutesDone: Int,
    val journalDaysCount: Int,
    val insightAmharic: String,
    val insightEnglish: String
)

/**
 * Pure multiplatform domain helpers for To-Do sorting/status and Habit streak analytics.
 */
object ProductivityCore {

    fun lastSevenDays(todayJdn: Int): List<Int> =
        (todayJdn - 6..todayJdn).toList()

    fun isScheduledOnJdn(habit: Habit, jdn: Int): Boolean {
        return when (habit.frequency) {
            HabitFrequency.DAILY -> true
            HabitFrequency.WEEKDAYS -> CalendarCore.weekdayMon0FromJdn(jdn) in 0..4
            HabitFrequency.THREE_PER_WEEK -> true
        }
    }

    /**
     * Current active streak ending today (or yesterday / prior scheduled slot if today is still in progress).
     */
    fun currentStreak(habit: Habit, todayJdn: Int): Int {
        val done = habit.completedJdns
        if (done.isEmpty()) return 0

        return when (habit.frequency) {
            HabitFrequency.DAILY -> {
                var cursor = if (todayJdn in done) todayJdn else todayJdn - 1
                var streak = 0
                while (cursor in done) {
                    streak++
                    cursor--
                }
                streak
            }

            HabitFrequency.WEEKDAYS -> {
                var cursor = todayJdn
                // If today is a weekday and not checked off yet, keep yesterday/previous weekday alive.
                if (CalendarCore.weekdayMon0FromJdn(cursor) in 0..4 && cursor !in done) {
                    cursor--
                }
                var streak = 0
                val minJdn = (done.minOrNull() ?: todayJdn) - 7
                while (cursor >= minJdn) {
                    val wd = CalendarCore.weekdayMon0FromJdn(cursor)
                    if (wd in 0..4) {
                        if (cursor in done) {
                            streak++
                        } else {
                            break
                        }
                    } else if (cursor in done) {
                        // Bonus weekend check-in counts if it matches habit effort
                        streak++
                    }
                    cursor--
                }
                streak
            }

            HabitFrequency.THREE_PER_WEEK -> {
                val todayWd = CalendarCore.weekdayMon0FromJdn(todayJdn)
                val currentWeekMon = todayJdn - todayWd
                val currentWeekCount = countInWeek(done, currentWeekMon)
                var weekMon = if (currentWeekCount >= habit.frequency.targetDaysPerWeek) {
                    currentWeekMon
                } else {
                    currentWeekMon - 7
                }
                var streakWeeks = 0
                val earliest = (done.minOrNull() ?: currentWeekMon) - 7
                while (weekMon >= earliest) {
                    if (countInWeek(done, weekMon) >= habit.frequency.targetDaysPerWeek) {
                        streakWeeks++
                        weekMon -= 7
                    } else {
                        break
                    }
                }
                streakWeeks
            }
        }
    }

    /**
     * Best historical streak across all recorded completions.
     */
    fun bestStreak(habit: Habit, todayJdn: Int): Int {
        val done = habit.completedJdns
        if (done.isEmpty()) return 0

        return when (habit.frequency) {
            HabitFrequency.DAILY -> {
                val sorted = done.sorted()
                var best = 1
                var current = 1
                for (i in 1 until sorted.size) {
                    if (sorted[i] == sorted[i - 1] + 1) {
                        current++
                        if (current > best) best = current
                    } else {
                        current = 1
                    }
                }
                best
            }

            HabitFrequency.WEEKDAYS -> {
                val minJdn = done.minOrNull() ?: return 0
                val maxJdn = maxOf(done.maxOrNull() ?: minJdn, todayJdn)
                var best = 0
                var current = 0
                for (jdn in minJdn..maxJdn) {
                    val wd = CalendarCore.weekdayMon0FromJdn(jdn)
                    if (wd in 0..4) {
                        if (jdn in done) {
                            current++
                            if (current > best) best = current
                        } else {
                            current = 0
                        }
                    } else if (jdn in done) {
                        current++
                        if (current > best) best = current
                    }
                }
                best
            }

            HabitFrequency.THREE_PER_WEEK -> {
                val minJdn = done.minOrNull() ?: return 0
                val maxJdn = maxOf(done.maxOrNull() ?: minJdn, todayJdn)
                val startMon = minJdn - CalendarCore.weekdayMon0FromJdn(minJdn)
                val endMon = maxJdn - CalendarCore.weekdayMon0FromJdn(maxJdn)
                var best = 0
                var current = 0
                var weekMon = startMon
                while (weekMon <= endMon) {
                    if (countInWeek(done, weekMon) >= habit.frequency.targetDaysPerWeek) {
                        current++
                        if (current > best) best = current
                    } else {
                        current = 0
                    }
                    weekMon += 7
                }
                best
            }
        }
    }

    /**
     * Returns (completedCountInCurrentMonToSunWeek, weeklyTarget).
     */
    fun weeklyProgress(habit: Habit, todayJdn: Int): Pair<Int, Int> {
        val weekMon = todayJdn - CalendarCore.weekdayMon0FromJdn(todayJdn)
        val count = countInWeek(habit.completedJdns, weekMon)
        return count to habit.frequency.targetDaysPerWeek
    }

    private fun countInWeek(done: Set<Int>, weekMondayJdn: Int): Int {
        var count = 0
        for (offset in 0..6) {
            if ((weekMondayJdn + offset) in done) count++
        }
        return count
    }

    fun isTodoOverdue(todo: TodoItem, todayJdn: Int): Boolean =
        !todo.isCompleted && todo.dueJdn != null && todo.dueJdn < todayJdn

    fun isTodoDueToday(todo: TodoItem, todayJdn: Int): Boolean =
        todo.dueJdn == todayJdn

    fun sortTodos(todos: List<TodoItem>): List<TodoItem> {
        return todos.sortedWith(
            compareBy<TodoItem>(
                { it.isCompleted },
                { it.dueJdn ?: Int.MAX_VALUE },
                { -it.priority.code },
                { -it.createdJdn },
                { -it.id }
            )
        )
    }

    fun startMinutesOfDay(block: PlannerBlock): Int =
        CalendarCore.to24Hour(block.hour12, block.magnitude) * 60 + block.minute.coerceIn(0, 59)

    fun sortPlannerBlocks(blocks: List<PlannerBlock>): List<PlannerBlock> =
        blocks.sortedWith(
            compareBy<PlannerBlock>(
                { it.dateJdn },
                { startMinutesOfDay(it) },
                { it.id }
            )
        )

    fun searchJournalEntries(entries: List<JournalEntry>, query: String): List<JournalEntry> {
        val q = query.trim().lowercase()
        val sorted = entries.sortedByDescending { it.dateJdn }
        if (q.isEmpty()) return sorted
        return sorted.filter { e ->
            e.title.lowercase().contains(q) ||
                e.body.lowercase().contains(q) ||
                e.gratitude.lowercase().contains(q) ||
                e.mood.amharicLabel.lowercase().contains(q) ||
                e.mood.englishLabel.lowercase().contains(q)
        }
    }

    /**
     * Unified agenda for Today combining National Holidays, Time-Blocked Plans,
     * Personal Events, Due/Overdue Tasks, and Daily Habit Progress.
     */
    fun buildTodayAgenda(
        todayEt: EtDate,
        events: List<UserEvent>,
        todos: List<TodoItem>,
        blocks: List<PlannerBlock>,
        habits: List<Habit>,
        language: AppLanguage,
        useGeez: Boolean = true,
        birthdays: List<BirthdayEntry> = emptyList(),
        anniversaries: List<AnniversaryEntry> = emptyList()
    ): List<AgendaItem> {
        val todayJdn = CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year)
        val todayGc = CalendarCore.jdnToGc(todayJdn)
        val result = mutableListOf<AgendaItem>()

        CalendarCore.getHolidaysOnDate(todayEt).forEach { h ->
            val title = if (language == AppLanguage.AMHARIC) h.amharicTitle else h.englishTitle
            val subtitle = if (language == AppLanguage.AMHARIC) "ብሔራዊ በዓል" else "National Holiday"
            result.add(AgendaItem(AgendaItemKind.HOLIDAY, "★ $title", subtitle))
        }

        BirthdayCore.birthdaysOnDate(birthdays, todayEt, todayGc).forEach { occ ->
            val ageText = occ.turningAge?.let { age ->
                if (language == AppLanguage.AMHARIC) " ($age ዓመት)" else " (Turns $age)"
            } ?: ""
            val relLabel = if (language == AppLanguage.AMHARIC) occ.entry.relation.amharicLabel else occ.entry.relation.englishLabel
            val prefixTitle = if (language == AppLanguage.AMHARIC) {
                "🎂 ${occ.entry.personName} ልደት$ageText"
            } else {
                "🎂 ${occ.entry.personName}'s Birthday$ageText"
            }
            result.add(AgendaItem(AgendaItemKind.BIRTHDAY, prefixTitle, relLabel))
        }

        AnniversaryCore.anniversariesOnDate(anniversaries, todayEt, todayGc).forEach { occ ->
            val yrText = occ.anniversaryYears?.let { y ->
                " (${AnniversaryCore.formatOrdinalYears(y, language)})"
            } ?: ""
            val catLabel = if (language == AppLanguage.AMHARIC) occ.entry.category.amharicLabel else occ.entry.category.englishLabel
            result.add(
                AgendaItem(
                    kind = AgendaItemKind.ANNIVERSARY,
                    title = "${occ.entry.category.emoji} ${occ.entry.title}$yrText",
                    subtitle = catLabel
                )
            )
        }

        sortPlannerBlocks(blocks.filter { it.dateJdn == todayJdn }).forEach { b ->
            val minStr = b.minute.toString().padStart(2, '0')
            val period = if (language == AppLanguage.AMHARIC) b.magnitude.amharicLabel else b.magnitude.englishLabel
            val minUnit = if (language == AppLanguage.AMHARIC) "ደቂቃ" else "min"
            val subtitle = "${b.hour12}:$minStr $period • ${b.durationMinutes} $minUnit"
            val prefix = if (b.isDone) "✓ " else "⏱ "
            result.add(AgendaItem(AgendaItemKind.PLANNER_BLOCK, "$prefix${b.title}", subtitle, b.isDone))
        }

        events.filter { EventRecurrence.occursOn(it, todayEt) }.forEach { ev ->
            val minStr = ev.minute.toString().padStart(2, '0')
            val period = if (language == AppLanguage.AMHARIC) ev.magnitude.amharicLabel else ev.magnitude.englishLabel
            val place = if (ev.place.isNotBlank()) " • ${ev.place}" else ""
            result.add(AgendaItem(AgendaItemKind.EVENT, "• ${ev.name}", "${ev.hour}:$minStr $period$place"))
        }

        sortTodos(todos.filter { !it.isCompleted && it.dueJdn != null && it.dueJdn <= todayJdn }).forEach { t ->
            val isOverdue = t.dueJdn != null && t.dueJdn < todayJdn
            val priLabel = if (language == AppLanguage.AMHARIC) t.priority.amharicLabel else t.priority.englishLabel
            val dueTag = when {
                isOverdue && language == AppLanguage.AMHARIC -> "ጊዜው አልፏል"
                isOverdue -> "Overdue"
                language == AppLanguage.AMHARIC -> "ዛሬ"
                else -> "Today"
            }
            result.add(AgendaItem(AgendaItemKind.TODO, "☐ ${t.title}", "$dueTag • $priLabel"))
        }

        if (habits.isNotEmpty()) {
            val doneCount = habits.count { todayJdn in it.completedJdns }
            val title = if (language == AppLanguage.AMHARIC) {
                "የዛሬ ልማዶች: $doneCount/${habits.size}"
            } else {
                "Habits Today: $doneCount/${habits.size}"
            }
            val sub = if (doneCount == habits.size) {
                if (language == AppLanguage.AMHARIC) "ሁሉም ተከናውነዋል!" else "All habits completed!"
            } else {
                if (language == AppLanguage.AMHARIC) "${habits.size - doneCount} ቀሪ ልማድ" else "${habits.size - doneCount} remaining"
            }
            result.add(
                AgendaItem(
                    kind = AgendaItemKind.HABIT_SUMMARY,
                    title = title,
                    subtitle = sub,
                    isCompleted = doneCount == habits.size
                )
            )
        }

        return result
    }

    /**
     * Ranks upcoming holidays, events, and scheduled due tasks starting from today (>= 0 days).
     */
    fun buildUpcomingCountdowns(
        todayEt: EtDate,
        events: List<UserEvent>,
        todos: List<TodoItem>,
        language: AppLanguage,
        limit: Int = 3,
        birthdays: List<BirthdayEntry> = emptyList(),
        anniversaries: List<AnniversaryEntry> = emptyList()
    ): List<CountdownItem> {
        val todayJdn = CalendarCore.etToJdn(todayEt.day, todayEt.month0, todayEt.year)
        val candidates = mutableListOf<CountdownItem>()

        // 1. Holidays across this year and next year
        val holidays = CalendarCore.getHolidaysForYear(todayEt.year) +
            CalendarCore.getHolidaysForYear(todayEt.year + 1)
        holidays.forEach { h ->
            val jdn = CalendarCore.etToJdn(h.etDate.day, h.etDate.month0, h.etDate.year)
            val diff = jdn - todayJdn
            if (diff >= 0) {
                val gc = CalendarCore.jdnToGc(jdn)
                val title = if (language == AppLanguage.AMHARIC) h.amharicTitle else h.englishTitle
                val sub = formatCountdownDatePair(h.etDate, gc, language)
                candidates.add(CountdownItem(title, sub, diff, h.etDate, gc, isHoliday = true))
            }
        }

        // 2. Personal Events
        events.forEach { ev ->
            val targetEt: EtDate? = if (ev.repeat != EventRepeat.NONE) {
                CalendarCore.jdnToEt(EventRecurrence.nextRepeatJdn(ev, todayJdn))
            } else if (ev.notifyThisYearOnly) {
                val maxDay = CalendarCore.etMonthDays(ev.month0, ev.year)
                val cand = EtDate(ev.day.coerceIn(1, maxDay), ev.month0, ev.year)
                val jdn = CalendarCore.etToJdn(cand.day, cand.month0, cand.year)
                if (jdn >= todayJdn) cand else null
            } else {
                val maxCur = CalendarCore.etMonthDays(ev.month0, todayEt.year)
                val curCand = EtDate(ev.day.coerceIn(1, maxCur), ev.month0, todayEt.year)
                val curJdn = CalendarCore.etToJdn(curCand.day, curCand.month0, curCand.year)
                if (curJdn >= todayJdn) {
                    curCand
                } else {
                    val nextY = todayEt.year + 1
                    val maxNext = CalendarCore.etMonthDays(ev.month0, nextY)
                    EtDate(ev.day.coerceIn(1, maxNext), ev.month0, nextY)
                }
            }
            if (targetEt != null) {
                val jdn = CalendarCore.etToJdn(targetEt.day, targetEt.month0, targetEt.year)
                val diff = jdn - todayJdn
                val gc = CalendarCore.jdnToGc(jdn)
                candidates.add(
                    CountdownItem(
                        title = ev.name,
                        subtitle = formatCountdownDatePair(targetEt, gc, language),
                        daysRemaining = diff,
                        targetEt = targetEt,
                        targetGc = gc,
                        isHoliday = false
                    )
                )
            }
        }

        // 3. Scheduled pending To-Dos
        todos.filter { !it.isCompleted && it.dueJdn != null && it.dueJdn >= todayJdn }.forEach { t ->
            val targetJdn = t.dueJdn!!
            val diff = targetJdn - todayJdn
            val et = CalendarCore.jdnToEt(targetJdn)
            val gc = CalendarCore.jdnToGc(targetJdn)
            candidates.add(
                CountdownItem(
                    title = t.title,
                    subtitle = formatCountdownDatePair(et, gc, language),
                    daysRemaining = diff,
                    targetEt = et,
                    targetGc = gc,
                    isHoliday = false
                )
            )
        }

        // 4. Birthdays
        birthdays.forEach { b ->
            val occ = BirthdayCore.nextOccurrence(b, todayEt)
            val ageText = occ.turningAge?.let { age ->
                if (language == AppLanguage.AMHARIC) " ($age)" else " ($age)"
            } ?: ""
            val label = if (language == AppLanguage.AMHARIC) {
                "🎂 ${b.personName} ልደት$ageText"
            } else {
                "🎂 ${b.personName}'s Birthday$ageText"
            }
            candidates.add(
                CountdownItem(
                    title = label,
                    subtitle = formatCountdownDatePair(occ.nextEtDate, occ.nextGcDate, language),
                    daysRemaining = occ.daysRemaining,
                    targetEt = occ.nextEtDate,
                    targetGc = occ.nextGcDate,
                    isHoliday = false
                )
            )
        }

        // 5. Anniversaries
        anniversaries.forEach { a ->
            val occ = AnniversaryCore.nextOccurrence(a, todayEt)
            val yrText = occ.anniversaryYears?.let { y ->
                " (${AnniversaryCore.formatOrdinalYears(y, language)})"
            } ?: ""
            candidates.add(
                CountdownItem(
                    title = "${a.category.emoji} ${a.title}$yrText",
                    subtitle = formatCountdownDatePair(occ.nextEtDate, occ.nextGcDate, language),
                    daysRemaining = occ.daysRemaining,
                    targetEt = occ.nextEtDate,
                    targetGc = occ.nextGcDate,
                    isHoliday = false
                )
            )
        }

        return candidates
            .distinctBy { "${it.title}_${it.targetEt.year}_${it.targetEt.month0}_${it.targetEt.day}" }
            .sortedWith(
                compareBy<CountdownItem>(
                    { it.daysRemaining },
                    { !it.isHoliday },
                    { it.title }
                )
            )
            .take(limit)
    }

    private fun formatCountdownDatePair(et: EtDate, gc: GcDate, language: AppLanguage): String {
        val etMonth = CalendarCore.etMonthName(et.month0, language)
        val gcMonth = CalendarCore.GC_MONTHS_SHORT[gc.month1 - 1]
        return "$etMonth ${et.day}, ${et.year} • $gcMonth ${gc.day}"
    }

    /**
     * Analyzes completed vs missed tasks, priority distribution, habit adherence,
     * planner blocks, and journal consistency for any Monday–Sunday week relative to today.
     */
    fun computeWeeklyReview(
        todayJdn: Int,
        weekOffset: Int = 0,
        todos: List<TodoItem>,
        habits: List<Habit>,
        blocks: List<PlannerBlock> = emptyList(),
        journalEntries: List<JournalEntry> = emptyList()
    ): WeeklyReviewSummary {
        val currentWeekMon = todayJdn - CalendarCore.weekdayMon0FromJdn(todayJdn)
        val weekStartJdn = currentWeekMon + (weekOffset * 7)
        val weekEndJdn = weekStartJdn + 6

        val completedTasks = todos.filter { t ->
            if (!t.isCompleted) return@filter false
            val refJdn = t.completedJdn ?: t.dueJdn ?: t.createdJdn
            refJdn in weekStartJdn..weekEndJdn
        }.sortedByDescending { it.completedJdn ?: it.dueJdn ?: it.createdJdn }

        val missedTasks = todos.filter { t ->
            !t.isCompleted &&
                t.dueJdn != null &&
                t.dueJdn in weekStartJdn..weekEndJdn &&
                t.dueJdn < todayJdn
        }.sortedWith(compareBy<TodoItem>({ -it.priority.code }, { it.dueJdn ?: Int.MAX_VALUE }))

        val upcomingOpenTasks = todos.filter { t ->
            !t.isCompleted &&
                t.dueJdn != null &&
                t.dueJdn in maxOf(todayJdn, weekStartJdn)..weekEndJdn
        }.sortedWith(compareBy<TodoItem>({ it.dueJdn ?: Int.MAX_VALUE }, { -it.priority.code }))

        val completedLateCount = completedTasks.count { t ->
            t.dueJdn != null && t.completedJdn != null && t.completedJdn > t.dueJdn
        }
        val completedOnTimeCount = (completedTasks.size - completedLateCount).coerceAtLeast(0)

        val carryoverOverdueCount = if (weekOffset == 0) {
            todos.count { !it.isCompleted && it.dueJdn != null && it.dueJdn < weekStartJdn }
        } else {
            0
        }

        val concludedTotal = completedTasks.size + missedTasks.size
        val completionRatePercent = if (concludedTotal == 0) {
            0
        } else {
            ((completedTasks.size * 100) / concludedTotal).coerceIn(0, 100)
        }

        val completedByPriority = TodoPriority.entries.associateWith { p ->
            completedTasks.count { it.priority == p }
        }
        val missedByPriority = TodoPriority.entries.associateWith { p ->
            missedTasks.count { it.priority == p }
        }

        val habitCheckInsThisWeek = habits.sumOf { h ->
            countInWeek(h.completedJdns, weekStartJdn)
        }
        val habitTargetTotalThisWeek = habits.sumOf { it.frequency.targetDaysPerWeek }

        val weekBlocks = blocks.filter { it.dateJdn in weekStartJdn..weekEndJdn }
        val plannerDoneCount = weekBlocks.count { it.isDone }
        val plannedMinutesDone = weekBlocks.filter { it.isDone }.sumOf { it.durationMinutes }

        val journalDaysCount = journalEntries.count { it.dateJdn in weekStartJdn..weekEndJdn }

        val highMissed = missedByPriority[TodoPriority.HIGH] ?: 0
        val (insightAm, insightEn) = when {
            concludedTotal == 0 && upcomingOpenTasks.isEmpty() -> {
                "በዚህ ሳምንት የተመዘገበ ተግባር የለም — ቀጣይ ሳምንትዎን በግልጽ ተግባራት ያቅዱ።" to
                    "No tasks scheduled for this week yet — add due dates to track weekly execution."
            }
            missedTasks.isEmpty() && completedTasks.isNotEmpty() -> {
                val carryNoteAm = if (carryoverOverdueCount > 0) " (ካለፉት ሳምንታት $carryoverOverdueCount ቀሪ ተግባራት አሉ)" else ""
                val carryNoteEn = if (carryoverOverdueCount > 0) " ($carryoverOverdueCount older overdue task(s) remain from prior weeks.)" else ""
                "በጣም ጥሩ! በዚህ ሳምንት ${completedTasks.size} ተግባራትን 100% አጠናቀዋል።$carryNoteAm" to
                    "Strong execution: 100% completion across ${completedTasks.size} concluded task(s) this week!$carryNoteEn"
            }
            highMissed > 0 -> {
                "$highMissed ከፍተኛ ቅድሚያ ያለው(ያላቸው) ተግባር(ተግባራት) ሳይጠናቀቁ አልፈዋል — ከታች 'ወደ ዛሬ አዛውር' በመጫን ቅድሚያ ይስጧቸው።" to
                    "$highMissed high-priority task(s) missed this week — reschedule them to Today or mark done below."
            }
            completionRatePercent >= 70 -> {
                "ጥሩ ግስጋሴ ($completionRatePercent%) — ${missedTasks.size} ያልተጠናቀቀ ተግባር ቀርቷል።" to
                    "Solid week at $completionRatePercent% completion, with ${missedTasks.size} missed task(s) to wrap up."
            }
            else -> {
                "በዚህ ሳምንት ${missedTasks.size} ተግባራት ሳይጠናቀቁ አልፈዋል ($completionRatePercent% ተጠናቋል) — ትላልቅ ተግባራትን ወደ አነስተኛ ዕለታዊ ዕቅድ መከፋፈል ይረዳል።" to
                    "${missedTasks.size} task(s) missed this week ($completionRatePercent% completed) — consider splitting heavy tasks into smaller planner blocks."
            }
        }

        return WeeklyReviewSummary(
            weekOffset = weekOffset,
            weekStartJdn = weekStartJdn,
            weekEndJdn = weekEndJdn,
            completedTasks = completedTasks,
            missedTasks = missedTasks,
            upcomingOpenTasks = upcomingOpenTasks,
            completedOnTimeCount = completedOnTimeCount,
            completedLateCount = completedLateCount,
            carryoverOverdueCount = carryoverOverdueCount,
            completionRatePercent = completionRatePercent,
            completedByPriority = completedByPriority,
            missedByPriority = missedByPriority,
            habitCheckInsThisWeek = habitCheckInsThisWeek,
            habitTargetTotalThisWeek = habitTargetTotalThisWeek,
            plannerDoneCount = plannerDoneCount,
            plannerTotalCount = weekBlocks.size,
            plannedMinutesDone = plannedMinutesDone,
            journalDaysCount = journalDaysCount,
            insightAmharic = insightAm,
            insightEnglish = insightEn
        )
    }

    /** Returns all notes attached to [dateJdn], ordered pinned-first then most recently updated. */
    fun notesForDate(notes: List<DateNote>, dateJdn: Int): List<DateNote> =
        notes.filter { it.dateJdn == dateJdn }.sortedWith(
            compareByDescending<DateNote> { it.isPinned }
                .thenByDescending { it.updatedJdn }
                .thenByDescending { it.id }
        )

    /** Searches and sorts notes by pin state, date, and recency across all dates (or a single date). */
    fun searchAndSortDateNotes(
        notes: List<DateNote>,
        query: String,
        dateJdn: Int? = null
    ): List<DateNote> {
        val trimmed = query.trim().lowercase()
        return notes
            .filter { note ->
                (dateJdn == null || note.dateJdn == dateJdn) &&
                    (trimmed.isEmpty() ||
                        note.title.lowercase().contains(trimmed) ||
                        note.content.lowercase().contains(trimmed))
            }
            .sortedWith(
                compareByDescending<DateNote> { it.isPinned }
                    .thenByDescending { it.dateJdn }
                    .thenByDescending { it.updatedJdn }
                    .thenByDescending { it.id }
            )
    }

    /** Returns the distinct set of Julian Day Numbers that have at least one attached note. */
    fun noteDateJdnSet(notes: List<DateNote>): Set<Int> =
        notes.map { it.dateJdn }.toSet()
}
