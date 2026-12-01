package com.habeshacalendar.core

import com.habeshacalendar.model.CalendarCell
import com.habeshacalendar.model.EtDate
import com.habeshacalendar.model.GcDate
import com.habeshacalendar.model.HolidayId
import com.habeshacalendar.model.NationalHoliday
import com.habeshacalendar.model.TimeMagnitude
import com.habeshacalendar.model.UserEvent
import kotlin.math.floor

object CalendarCore {

    val ET_MONTHS_AMHARIC = listOf(
        "መስከረም", "ጥቅምት", "ሕዳር", "ታህሳስ", "ጥር", "የካቲት",
        "መጋቢት", "ሚያዝያ", "ግንቦት", "ሰኔ", "ሐምሌ", "ነሐሴ", "ጳጉሜ"
    )

    val ET_MONTHS_SHORT_AMHARIC = listOf(
        "መስከ", "ጥቅም", "ሕዳር", "ታህሳ", "ጥር", "የካቲ",
        "መጋቢ", "ሚያዝ", "ግንቦ", "ሰኔ", "ሐምሌ", "ነሐሴ", "ጳጉሜ"
    )

    val ET_MONTHS_ENGLISH = listOf(
        "Meskerem", "Tikimt", "Hidar", "Tahsas", "Tir", "Yekatit",
        "Megabit", "Miazia", "Ginbot", "Sene", "Hamle", "Nehase", "Pagume"
    )

    val MONTH_LANDMARKS = listOf(
        "", "", "አክሱም", "የኮንሶ መልክዓ-ምድር", "ላሊበላ", "የሰሜን ተራሮች",
        "", "", "", "", "", "", ""
    )

    val GC_MONTHS_LONG = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val GC_MONTHS_SHORT = listOf(
        "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
        "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"
    )

    // Monday-first ordering (0 = Monday .. 6 = Sunday) matching HomeActivity & YearActivity
    val ET_WEEKDAYS_LONG = listOf(
        "ሰኞ", "ማክሰኞ", "ረቡዕ", "ሐሙስ", "አርብ", "ቅዳሜ", "እሁድ"
    )

    val ET_WEEKDAYS_SHORT = listOf(
        "ሰ", "ማ", "ረ", "ሐ", "ዓ", "ቅ", "እ"
    )

    val GC_WEEKDAYS_LONG = listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    )

    val GC_WEEKDAYS_SHORT = listOf(
        "MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"
    )

    val GEEZ_NUMBERS_1_TO_30 = listOf(
        "፩", "፪", "፫", "፬", "፭", "፮", "፯", "፰", "፱", "፲",
        "፲፩", "፲፪", "፲፫", "፲፬", "፲፭", "፲፮", "፲፯", "፲፰", "፲፱", "፳",
        "፳፩", "፳፪", "፳፫", "፳፬", "፳፭", "፳፮", "፳፯", "፳፰", "፳፱", "፴"
    )

    private val GEEZ_TENS = listOf("", "፲", "፳", "፴", "፵", "፶", "፷", "፸", "፹", "፺")
    private val GEEZ_ONES = listOf("", "፩", "፪", "፫", "፬", "፭", "፮", "፯", "፰", "፱")

    fun isEtLeapYear(etYear: Int): Boolean {
        return etYear >= 1899 && (etYear - 1899) % 4 == 0
    }

    fun isGcLeapYear(gcYear: Int): Boolean {
        return (gcYear % 4 == 0 && gcYear % 100 != 0) || (gcYear % 400 == 0)
    }

    fun etMonthDays(month0: Int, etYear: Int): Int {
        return if (month0 == 12) {
            if (isEtLeapYear(etYear)) 6 else 5
        } else {
            30
        }
    }

    fun gcMonthDays(month1: Int, gcYear: Int): Int {
        return when (month1) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isGcLeapYear(gcYear)) 29 else 28
            else -> 30
        }
    }

    fun formatGeezDay(day: Int): String {
        return if (day in 1..30) GEEZ_NUMBERS_1_TO_30[day - 1] else day.toString()
    }

    fun formatGeezYear(year: Int): String {
        if (year <= 0) return year.toString()
        val hundreds = year / 100
        val rem = year % 100
        val hundredsPart = when {
            hundreds == 0 -> ""
            hundreds == 1 -> "፻"
            hundreds < 100 -> "${GEEZ_TENS[hundreds / 10]}${GEEZ_ONES[hundreds % 10]}፻"
            else -> return year.toString()
        }
        val remPart = if (rem == 0) "" else "${GEEZ_TENS[rem / 10]}${GEEZ_ONES[rem % 10]}"
        return hundredsPart + remPart
    }

    fun etToJdn(day: Int, month0: Int, year: Int): Int {
        return 1723856 + 365 + 365 * (year - 1) + floorDiv(year, 4) + 30 * month0 + day - 1
    }

    fun jdnToEt(jdn: Int): EtDate {
        val r = floorMod(jdn - 1723856, 1461)
        val n = (r % 365) + 365 * (r / 1460)
        val year = 4 * floorDiv(jdn - 1723856, 1461) + (r / 365) - (r / 1460)
        val month0 = n / 30
        val day = (n % 30) + 1
        return EtDate(day = day, month0 = month0, year = year)
    }

    fun gcToJdn(day: Int, month1: Int, year: Int): Int {
        val a = (14 - month1) / 12
        val yy = year + 4800 - a
        val mm = month1 + 12 * a - 3
        return day + (153 * mm + 2) / 5 + 365 * yy + yy / 4 - yy / 100 + yy / 400 - 32045
    }

    fun jdnToGc(jdn: Int): GcDate {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val dd = (4 * c + 3) / 1461
        val e = c - (1461 * dd) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month1 = m + 3 - 12 * (m / 10)
        val year = 100 * b + dd - 4800 + (m / 10)
        return GcDate(day = day, month1 = month1, year = year)
    }

    fun ecToGc(et: EtDate): GcDate = jdnToGc(etToJdn(et.day, et.month0, et.year))

    fun gcToEc(gc: GcDate): EtDate = jdnToEt(gcToJdn(gc.day, gc.month1, gc.year))

    /**
     * Returns 0 = Monday, 1 = Tuesday, ..., 6 = Sunday
     */
    fun weekdayMon0FromJdn(jdn: Int): Int = floorMod(jdn, 7)

    fun weekdayMon0(et: EtDate): Int = weekdayMon0FromJdn(etToJdn(et.day, et.month0, et.year))

    fun weekdayMon0(gc: GcDate): Int = weekdayMon0FromJdn(gcToJdn(gc.day, gc.month1, gc.year))

    fun formatEtFull(et: EtDate): String {
        val wd = ET_WEEKDAYS_LONG[weekdayMon0(et)]
        return "$wd፥ ${ET_MONTHS_AMHARIC[et.month0]} ${et.day}፥ ${et.year}"
    }

    fun formatGcFull(gc: GcDate): String {
        val wd = GC_WEEKDAYS_LONG[weekdayMon0(gc)]
        return "$wd, ${GC_MONTHS_LONG[gc.month1 - 1]} ${gc.day}, ${gc.year}"
    }

    fun to24Hour(hour12: Int, magnitude: TimeMagnitude): Int {
        val h = hour12.coerceIn(1, 12)
        return when (magnitude) {
            TimeMagnitude.MORNING -> if (h == 12) 6 else (h + 6)
            TimeMagnitude.DAY -> if (h == 12) 12 else if (h < 6) h + 12 else h + 6
            TimeMagnitude.EVENING -> if (h == 12) 18 else (h + 18)
            TimeMagnitude.MIDNIGHT -> if (h == 12) 0 else if (h >= 6) h - 6 else h
        }
    }

    /**
     * Bahire Hasab computation returning Pair(GoodFriday, Easter) for a given Ethiopian year.
     */
    fun computeEasterAndGoodFriday(etYear: Int): Pair<EtDate, EtDate> {
        val ameteAlem = etYear + 5500
        val mod19 = ameteAlem % 19
        val wenber = (if (mod19 == 0) 19 else mod19) - 1
        val rawMetqi = (wenber * 19) % 30
        val metqi = if (rawMetqi == 0) 30 else rawMetqi
        val metqiMonth0 = if (metqi > 14) 0 else 1 // 0 = Meskerem, 1 = Tikimt
        val metqiWd = weekdayMon0(EtDate(metqi, metqiMonth0, etYear))
        // Tewsak mapping: Sat(5)->8, Sun(6)->7, Mon(0)->6, Tue(1)->5, Wed(2)->4, Thu(3)->3, Fri(4)->2
        val tewsak = when (metqiWd) {
            5 -> 8
            6 -> 7
            0 -> 6
            1 -> 5
            2 -> 4
            3 -> 3
            else -> 2
        }
        val mebajaHamer = metqi + tewsak
        val ninevehDay = ((mebajaHamer - 1) % 30) + 1
        val ninevehMonth0 = if (metqiMonth0 == 0 && mebajaHamer <= 30) 4 else 5 // 4=Tir, 5=Yekatit
        val ninevehJdn = etToJdn(ninevehDay, ninevehMonth0, etYear)
        val siklet = jdnToEt(ninevehJdn + 67)
        val fasika = jdnToEt(ninevehJdn + 69)
        return siklet to fasika
    }

    /**
     * Exact Hijri lunar drift simulator from CalendarCore.lunarHolyDays ("M", "F", "A").
     */
    fun computeLunarHoliday(etYear: Int, type: String): EtDate? {
        if (etYear > 2050) return null
        if (etYear == 2002 && type == "F") return EtDate(9, 0, 2002)
        if (etYear == 2009 && type == "A") return EtDate(2, 0, 2009)
        if (etYear == 2017 && type == "M") return EtDate(5, 0, 2017)

        var startYear: Int
        val offsetDays: Int
        when (type) {
            "M" -> {
                startYear = 1988
                offsetDays = 321
            }
            "F" -> {
                startYear = 1989
                offsetDays = 151
            }
            else -> { // "A"
                startYear = 1991
                offsetDays = 199
            }
        }
        if (etYear < startYear) return null

        var dayCounter = 0
        var fractionalAcc = 0.0
        var y = startYear
        while (y <= 2050) {
            val pagumeDays = if (isEtLeapYear(y)) 6 else 5
            for (m0 in 0..12) {
                val maxD = if (m0 == 12) pagumeDays else 30
                var d = 1
                while (d <= maxD) {
                    dayCounter++
                    val diff = dayCounter - offsetDays
                    if (diff >= 0 && diff % 354 == 0) {
                        val before = floor(fractionalAcc)
                        fractionalAcc += 0.37
                        val after = floor(fractionalAcc)
                        if (after > before) {
                            d++
                            if (d > maxD) {
                                // Roll over cleanly into next month if leap increment lands at month boundary
                                if (y == etYear) {
                                    val nextM = if (m0 == 12) 0 else m0 + 1
                                    val nextY = if (m0 == 12) y + 1 else y
                                    return EtDate(1, nextM, nextY)
                                }
                                break
                            }
                        }
                        if (y == etYear) {
                            return EtDate(d, m0, y)
                        }
                    }
                    d++
                }
            }
            y++
        }
        return null
    }

    fun getHolidaysForYear(etYear: Int): List<NationalHoliday> {
        val list = mutableListOf<NationalHoliday>()
        val gennaDay = if (isEtLeapYear(etYear - 1)) 28 else 29
        val (siklet, fasika) = computeEasterAndGoodFriday(etYear)
        val eidFitr = computeLunarHoliday(etYear, "F")
        val eidAdha = computeLunarHoliday(etYear, "A")
        val mawlid = computeLunarHoliday(etYear, "M")

        fun addHoliday(id: HolidayId, amTitle: String, enTitle: String, date: EtDate, desc: String) {
            val wd = ET_WEEKDAYS_LONG[weekdayMon0(date)]
            list.add(NationalHoliday(id, amTitle, enTitle, date, wd, desc))
        }

        addHoliday(
            HolidayId.NEW_YEAR,
            "የኢትዮጵያ አዲስ ዓመት/እንቁጣጣሽ/",
            "Ethiopian New Year (Enkutatash)",
            EtDate(1, 0, etYear),
            "ዝናባማው የክረምት ወር አልፎ መጭው ሲገባ፤ በመስከረም ወር የመጀመሪያዋን ዕለት እንቁጣጣሽ እያልን፡ አዲሱን ዓመት እንቀበላለን"
        )
        addHoliday(
            HolidayId.MESKEL,
            "የመስቀል በዓል",
            "Meskel (Finding of the True Cross)",
            EtDate(17, 0, etYear),
            "የክርስትና እምነት ተከታዮች፤ ንግሥት እሌኒ ኢየሱስ ክርስቶስ የተሰቀለበትን መስቀል፡ ተቀብሮ ከተሰወረበት ሥፍራ ያገኘችበትን ዕለት የሚያከብሩበት በዓል"
        )
        addHoliday(
            HolidayId.GENNA,
            "ልደቱ ለእግዚእነ/ገና/",
            "Genna (Ethiopian Christmas)",
            EtDate(gennaDay, 3, etYear),
            "በዘመነ ንጉስ ሄሮድስ፤ ኢየሱስ ክርስቶስ ከእናቱ ቅድስት ድንግል ማርያም፣ በቤተልሔም ከተማ፣ አንዲት የከብቶች ማደሪያ ግርግም ውስጥ መወለዱን ለማስታወስ የክርስትና እምነት ተከታዮች የሚያከብሩበት በዓል"
        )
        addHoliday(
            HolidayId.TIMKET,
            "የጥምቀት በዓል",
            "Timket (Epiphany)",
            EtDate(11, 4, etYear),
            "የክርስትና እምነት ተከታዮች ኢየሱስ ክርስቶስ ከገሊላ ወደ ዮርዳኖስ ወርዶ በመጥምቁ ዮሐንስ እጅ የተጠመቀበትን ዕለት የሚያከብሩበት በዓል"
        )
        addHoliday(
            HolidayId.ADWA,
            "የአድዋ ድል በዓል",
            "Victory of Adwa",
            EtDate(23, 5, etYear),
            "በጀነራል ባራቲዬሪ የጦር መሪነት መላ ኢትዮጵያን ቅኝ ለመግዛት የዘመተው የጥልያን ጦር፡ በአጤ ምኒልክ አዝማችነት ከመላው ኢትዮጵያ ከከተተው ሠራዊት ጋር አድዋ ላይ ገጠሙ። በየካቲት ፳፫/23/ ቀን ፲፰፻፹፰ /1888/ ዓ.ም. እብሪተኛው የጥልያን ጦር ለመጀመሪያ ጊዜ በጥቁር ክንድ ድባቅ ተመቶ ድል የሆነበት ቀን መታሰቢያ"
        )
        if (eidFitr != null) {
            addHoliday(
                HolidayId.EID_AL_FITR,
                "የኢድ አልፈጥር በዓል",
                "Eid al-Fitr",
                eidFitr,
                "የእስልምና እምነት ማዕዘናት አንዱ የሆነውን የረመዳን ቅዱስ ወር በፆምና በፀሎት አሳልፈው የኢድ አልፈጥር በዓልን የሚያከብሩበት ቀን"
            )
        }
        addHoliday(
            HolidayId.SIKLET,
            "የስቅለት በዓል",
            "Good Friday (Siklet)",
            siklet,
            "የክርስትና እምነት ተከታዮች ኢየሱስ ክርስቶስ የአይሁድ ካህናት በመሰረቱበት የሀሰት ክስ ተወንጅሎ፣ ተገርፎና በምስማር ተቸንክሮ፣ ጎልጎታ በተሰኘ ጉብታ ሥፍራ ላይ በ፴፫/33/ ዓመት ዕድሜው የተሰቀለበትን ዕለት የሚያስቡበት በዓል"
        )
        addHoliday(
            HolidayId.LABOUR_DAY,
            "የላባደሮች ቀን",
            "International Labour Day",
            EtDate(23, 7, etYear),
            "በአውሮፓውያን የዘመን ቀመር በየዓመቱ May 1 ቀን ዓለም አቀፍ የላብ አደሮች ቀን ይከበራል። በኢትዮጵያም ከ፲፱፻፷፯/1967 ዓ.ም. ጀምሮ ይህ ዕለት ከብሔራዊ በዓላት አንዱ ሆኖ መከበር ጀመረ።"
        )
        addHoliday(
            HolidayId.FASIKA,
            "የትንሳኤ በዓል",
            "Easter (Fasika)",
            fasika,
            "የክርስትና እምነት ተከታዮች ኢየሱስ ክርስቶስ በተሰቀለ በሦስተኛው ቀን፣ ግዙፉን የመቃብር ድንጋይ ፈንቅሎ ከሙታን መካከል የተነሳበትን ዕለት የሚያከብሩበት በዓል"
        )
        addHoliday(
            HolidayId.ARBEGNOCH,
            "የአርበኞች የድል ቀን",
            "Patriots' Victory Day",
            EtDate(27, 7, etYear),
            "ከ፲፱፻፳፰/1928 - ፲፱፻፴፫/1933 ዓ.ም. ለ፭/5/ ዓመታት ከወራሪው ፋሽስት ኢጣሊያ ጋር ለተዋጉትና ድል ላደረጉት የኢትዮጵያ አርበኞች መታሰቢያነት የሚከበር በዓል"
        )
        if (eidAdha != null) {
            addHoliday(
                HolidayId.EID_AL_ADHA,
                "የኢድ አልአድሀ/አረፋ/ በዓል",
                "Eid al-Adha (Arafa)",
                eidAdha,
                "ኢብራሂም የፈጣሪውን ትዕዛዝ በማክበር ልጁ እስማኤልን ለመሰዋት ወደ ተራራ ይዞት ወጣ፤ ፈጣሪውም ለእርሱ ያለውን መታመን አስተውሎ፡ በልጁ ምትክ የሚሰዋውን ነጭ በግ ለኢብራሂም ያቀረበለትን ዕለት የእስልምና እምነት ተከታዮች የሚያከብሩበት ቀን"
            )
        }
        if (etYear >= 1983) {
            addHoliday(
                HolidayId.GINBOT_20,
                "ደርግ የወደቀበት ቀን",
                "Downfall of the Derg",
                EtDate(20, 8, etYear),
                "መስከረም ፪/2 ቀን ፲፱፻፷፯/1967 ዓ.ም. ንጉሠ ነገሥቱን ከዙፋን አውርዶ፣ ሥልጣን የጨበጠው ወታደራዊ የደርግ መንግስት ከ፲፯/17 ዓመት የትጥቅ ትግል በኋላ፤ ግንቦት ፳/20/ ቀን ፲፱፻፹፫/1983 ዓ.ም. በኢህአዴግ ሠራዊት ተገረሰሰ።"
            )
        }
        if (mawlid != null) {
            addHoliday(
                HolidayId.MAWLID,
                "የመውሊድ በዓል",
                "Mawlid (Prophet's Birthday)",
                mawlid,
                "ነብዩ መሐመድ ከእናታቸው ፋጡማ እና ከአባታቸው አብዱላ ሚታሊብ እ.አ.አ. በ570 ዓመት በመካ ከተማ የተወለዱበት ቀን"
            )
        }
        return list.sortedWith(compareBy({ it.etDate.month0 }, { it.etDate.day }))
    }

    fun getHolidaysInMonth(month0: Int, etYear: Int): List<NationalHoliday> {
        return getHolidaysForYear(etYear).filter { it.etDate.month0 == month0 }
    }

    fun getHolidaysOnDate(et: EtDate): List<NationalHoliday> {
        return getHolidaysForYear(et.year).filter {
            it.etDate.month0 == et.month0 && it.etDate.day == et.day
        }
    }

    /**
     * Builds the 42-cell (7 columns × 6 rows, Monday-first) grid for any Ethiopian month.
     */
    fun buildMonthGrid(
        month0: Int,
        etYear: Int,
        todayEt: EtDate,
        userEvents: List<UserEvent> = emptyList()
    ): List<CalendarCell> {
        val firstJdn = etToJdn(1, month0, etYear)
        val startOffset = weekdayMon0FromJdn(firstJdn) // 0=Mon..6=Sun
        val monthHolidays = getHolidaysInMonth(month0, etYear)
        val cells = ArrayList<CalendarCell>(42)

        for (i in 0 until 42) {
            val cellJdn = firstJdn - startOffset + i
            val et = jdnToEt(cellJdn)
            val gc = jdnToGc(cellJdn)
            val isCurrentMonth = et.month0 == month0 && et.year == etYear
            val isToday = et == todayEt
            val isSunday = weekdayMon0FromJdn(cellJdn) == 6
            val holidaysOnDay = if (isCurrentMonth) {
                monthHolidays.filter { it.etDate.day == et.day }.map { it.amharicTitle }
            } else {
                getHolidaysOnDate(et).map { it.amharicTitle }
            }
            val hasEvent = userEvents.any { ev ->
                ev.month0 == et.month0 && ev.day == et.day &&
                    (!ev.notifyThisYearOnly || ev.year == et.year)
            }
            cells.add(
                CalendarCell(
                    etDate = et,
                    gcDate = gc,
                    isCurrentMonth = isCurrentMonth,
                    isToday = isToday,
                    isSunday = isSunday,
                    holidayTitles = holidaysOnDay,
                    hasUserEvent = hasEvent
                )
            )
        }
        return cells
    }

    /**
     * Computes (years, months, days) delta between two Gregorian dates (for Age / Duration calculator).
     */
    fun computeDateDelta(a: GcDate, b: GcDate): Triple<Int, Int, Int> {
        val jdnA = gcToJdn(a.day, a.month1, a.year)
        val jdnB = gcToJdn(b.day, b.month1, b.year)
        val (start, end) = if (jdnA <= jdnB) a to b else b to a

        var years = end.year - start.year
        var months = end.month1 - start.month1
        var days = end.day - start.day

        if (days < 0) {
            months -= 1
            val prevMonth = if (end.month1 == 1) 12 else end.month1 - 1
            val prevYear = if (end.month1 == 1) end.year - 1 else end.year
            days += gcMonthDays(prevMonth, prevYear)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }
        return Triple(years, months, days)
    }

    fun shiftEtMonth(month0: Int, year: Int, delta: Int): Pair<Int, Int> {
        val total = year * 13 + month0 + delta
        val newYear = floorDiv(total, 13)
        val newMonth0 = floorMod(total, 13)
        return newMonth0 to newYear
    }

    private fun floorDiv(a: Int, b: Int): Int {
        var q = a / b
        if ((a xor b) < 0 && q * b != a) q--
        return q
    }

    private fun floorMod(a: Int, b: Int): Int {
        val r = a % b
        return if (r < 0) r + b else r
    }
}
