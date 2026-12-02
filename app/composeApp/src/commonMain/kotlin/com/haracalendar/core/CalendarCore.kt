package com.haracalendar.core

import com.haracalendar.model.AnniversaryEntry
import com.haracalendar.model.AppLanguage
import com.haracalendar.model.BirthdayEntry
import com.haracalendar.model.CalendarCell
import com.haracalendar.model.CalendarSystem
import com.haracalendar.model.DateLookupDetails
import com.haracalendar.model.DateParseResult
import com.haracalendar.model.EtDate
import com.haracalendar.model.EthiopianSeason
import com.haracalendar.model.GcDate
import com.haracalendar.model.HolidayCategory
import com.haracalendar.model.HolidayId
import com.haracalendar.model.NationalHoliday
import com.haracalendar.model.TimeMagnitude
import com.haracalendar.model.UserEvent
import kotlin.math.abs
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
        "የታችኛው የኦሞ ሸለቆ",
        "የኢትዮጵያ ደጋ • Ethiopian Highlands",
        "አክሱም",
        "የኮንሶ መልክዓ-ምድር",
        "ላሊበላ",
        "የሰሜን ተራሮች",
        "የጢያ ትክል ድንጋይ",
        "ፋሲል ግቢ",
        "ሶፍ ዑመር",
        "የጮቄ ተራራ • Choke Mountain",
        "ሐረር ጀጎል",
        "የትግራይ መልክዓ-ምድር",
        "ጳጉሜ • ጥስ ዓባይ"
    )

    val MONTH_LANDMARKS_ENGLISH = listOf(
        "Lower Omo Valley",
        "Ethiopian Highlands",
        "Axum Obelisks",
        "Konso Cultural Landscape",
        "Lalibela Rock-Hewn Churches",
        "Simien Mountains National Park",
        "Tiya Megalithic Site",
        "Fasil Ghebbi, Gondar",
        "Sof Omar Caves",
        "Choke Mountain",
        "Harar Jugol",
        "Tigray Highlands",
        "Pagume • Tis Abay (Blue Nile Falls)"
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

        fun addHoliday(
            id: HolidayId,
            amTitle: String,
            enTitle: String,
            date: EtDate,
            descAm: String,
            descEn: String,
            category: HolidayCategory
        ) {
            val wd = ET_WEEKDAYS_LONG[weekdayMon0(date)]
            list.add(
                NationalHoliday(
                    id = id,
                    amharicTitle = amTitle,
                    englishTitle = enTitle,
                    etDate = date,
                    weekdayNameAmharic = wd,
                    descriptionAmharic = descAm,
                    descriptionEnglish = descEn,
                    category = category
                )
            )
        }

        addHoliday(
            HolidayId.NEW_YEAR,
            "የኢትዮጵያ አዲስ ዓመት/እንቁጣጣሽ/",
            "Ethiopian New Year (Enkutatash)",
            EtDate(1, 0, etYear),
            "ዝናባማው የክረምት ወር አልፎ መጭው ሲገባ፤ በመስከረም ወር የመጀመሪያዋን ዕለት እንቁጣጣሽ እያልን፡ አዲሱን ዓመት እንቀበላለን",
            "Celebrated on Meskerem 1 at the close of the Kiremt rainy season, marking the Ethiopian New Year with Adey Abeba wildflowers and traditional songs.",
            HolidayCategory.CIVIC
        )
        addHoliday(
            HolidayId.MESKEL,
            "የመስቀል በዓል",
            "Meskel (Finding of the True Cross)",
            EtDate(17, 0, etYear),
            "የክርስትና እምነት ተከታዮች፤ ንግሥት እሌኒ ኢየሱስ ክርስቶስ የተሰቀለበትን መስቀል፡ ተቀብሮ ከተሰወረበት ሥፍራ ያገኘችበትን ዕለት የሚያከብሩበት በዓል",
            "Commemorates the discovery of the True Cross by Empress Helena in the 4th century, celebrated with the lighting of the Demera bonfire.",
            HolidayCategory.CHRISTIAN
        )
        addHoliday(
            HolidayId.GENNA,
            "ልደቱ ለእግዚእነ/ገና/",
            "Genna (Ethiopian Christmas)",
            EtDate(gennaDay, 3, etYear),
            "በዘመነ ንጉስ ሄሮድስ፤ ኢየሱስ ክርስቶስ ከእናቱ ቅድስት ድንግል ማርያም፣ በቤተልሔም ከተማ፣ አንዲት የከብቶች ማደሪያ ግርግም ውስጥ መወለዱን ለማስታወስ የክርስትና እምነት ተከታዮች የሚያከብሩበት በዓል",
            "Ethiopian Orthodox Christmas celebrating the birth of Jesus Christ, observed on Tahsas 29 (or Tahsas 28 following an Ethiopian leap year).",
            HolidayCategory.CHRISTIAN
        )
        addHoliday(
            HolidayId.TIMKET,
            "የጥምቀት በዓል",
            "Timket (Epiphany)",
            EtDate(11, 4, etYear),
            "የክርስትና እምነት ተከታዮች ኢየሱስ ክርስቶስ ከገሊላ ወደ ዮርዳኖስ ወርዶ በመጥምቁ ዮሐንስ እጅ የተጠመቀበትን ዕለት የሚያከብሩበት በዓል",
            "Celebrates the baptism of Jesus Christ in the Jordan River, featuring ceremonial processions of the Tabot and blessing of water.",
            HolidayCategory.CHRISTIAN
        )
        addHoliday(
            HolidayId.ADWA,
            "የአድዋ ድል በዓል",
            "Victory of Adwa",
            EtDate(23, 5, etYear),
            "በጀነራል ባራቲዬሪ የጦር መሪነት መላ ኢትዮጵያን ቅኝ ለመግዛት የዘመተው የጥልያን ጦር፡ በአጤ ምኒልክ አዝማችነት ከመላው ኢትዮጵያ ከከተተው ሠራዊት ጋር አድዋ ላይ ገጠሙ። በየካቲት ፳፫/23/ ቀን ፲፰፻፹፰ /1888/ ዓ.ም. እብሪተኛው የጥልያን ጦር ለመጀመሪያ ጊዜ በጥቁር ክንድ ድባቅ ተመቶ ድል የሆነበት ቀን መታሰቢያ",
            "Commemorates Ethiopia's historic 1896 (1888 EC) victory at Adwa under Emperor Menelik II and Empress Taytu, preserving national sovereignty.",
            HolidayCategory.CIVIC
        )
        if (eidFitr != null) {
            addHoliday(
                HolidayId.EID_AL_FITR,
                "የኢድ አልፈጥር በዓል",
                "Eid al-Fitr",
                eidFitr,
                "የእስልምና እምነት ማዕዘናት አንዱ የሆነውን የረመዳን ቅዱስ ወር በፆምና በፀሎት አሳልፈው የኢድ አልፈጥር በዓልን የሚያከብሩበት ቀን",
                "Marks the joyful conclusion of the holy fasting month of Ramadan with communal prayers, charity, and family gatherings.",
                HolidayCategory.ISLAMIC
            )
        }
        addHoliday(
            HolidayId.SIKLET,
            "የስቅለት በዓል",
            "Good Friday (Siklet)",
            siklet,
            "የክርስትና እምነት ተከታዮች ኢየሱስ ክርስቶስ የአይሁድ ካህናት በመሰረቱበት የሀሰት ክስ ተወንጅሎ፣ ተገርፎና በምስማር ተቸንክሮ፣ ጎልጎታ በተሰኘ ጉብታ ሥፍራ ላይ በ፴፫/33/ ዓመት ዕድሜው የተሰቀለበትን ዕለት የሚያስቡበት በዓል",
            "Ethiopian Orthodox Good Friday observed with solemn prayer and prostrations ahead of Easter (Fasika), computed via Bahire Hasab.",
            HolidayCategory.CHRISTIAN
        )
        addHoliday(
            HolidayId.LABOUR_DAY,
            "የላባደሮች ቀን",
            "International Labour Day",
            EtDate(23, 7, etYear),
            "በአውሮፓውያን የዘመን ቀመር በየዓመቱ May 1 ቀን ዓለም አቀፍ የላብ አደሮች ቀን ይከበራል። በኢትዮጵያም ከ፲፱፻፷፯/1967 ዓ.ም. ጀምሮ ይህ ዕለት ከብሔራዊ በዓላት አንዱ ሆኖ መከበር ጀመረ።",
            "Annual celebration honoring workers and their contributions, observed in Ethiopia alongside the May 1 international date since 1967 EC.",
            HolidayCategory.CIVIC
        )
        addHoliday(
            HolidayId.FASIKA,
            "የትንሳኤ በዓል",
            "Easter (Fasika)",
            fasika,
            "የክርስትና እምነት ተከታዮች ኢየሱስ ክርስቶስ በተሰቀለ በሦስተኛው ቀን፣ ግዙፉን የመቃብር ድንጋይ ፈንቅሎ ከሙታን መካከል የተነሳበትን ዕለት የሚያከብሩበት በዓል",
            "Ethiopian Orthodox Easter celebrating the Resurrection after the 55-day Great Lent (Abiy Tsom), computed via Bahire Hasab.",
            HolidayCategory.CHRISTIAN
        )
        addHoliday(
            HolidayId.ARBEGNOCH,
            "የአርበኞች የድል ቀን",
            "Patriots' Victory Day",
            EtDate(27, 7, etYear),
            "ከ፲፱፻፳፰/1928 - ፲፱፻፴፫/1933 ዓ.ም. ለ፭/5/ ዓመታት ከወራሪው ፋሽስት ኢጣሊያ ጋር ለተዋጉትና ድል ላደረጉት የኢትዮጵያ አርበኞች መታሰቢያነት የሚከበር በዓል",
            "Honors the Ethiopian patriots who resisted and overcame the five-year occupation between 1928 and 1933 EC (1936–1941 GC).",
            HolidayCategory.CIVIC
        )
        if (eidAdha != null) {
            addHoliday(
                HolidayId.EID_AL_ADHA,
                "የኢድ አልአድሀ/አረፋ/ በዓል",
                "Eid al-Adha (Arafa)",
                eidAdha,
                "ኢብራሂም የፈጣሪውን ትዕዛዝ በማክበር ልጁ እስማኤልን ለመሰዋት ወደ ተራራ ይዞት ወጣ፤ ፈጣሪውም ለእርሱ ያለውን መታመን አስተውሎ፡ በልጁ ምትክ የሚሰዋውን ነጭ በግ ለኢብራሂም ያቀረበለትን ዕለት የእስልምና እምነት ተከታዮች የሚያከብሩበት ቀን",
                "The Feast of Sacrifice commemorating Prophet Ibrahim's devotion, celebrated with prayers, sharing, and hospitality.",
                HolidayCategory.ISLAMIC
            )
        }
        if (mawlid != null) {
            addHoliday(
                HolidayId.MAWLID,
                "የመውሊድ በዓል",
                "Mawlid (Prophet's Birthday)",
                mawlid,
                "ነብዩ መሐመድ ከእናታቸው ፋጡማ እና ከአባታቸው አብዱላ ሚታሊብ እ.አ.አ. በ570 ዓመት በመካ ከተማ የተወለዱበት ቀን",
                "Observes the birth of the Prophet Muhammad with spiritual recitations, remembrance, and community gatherings.",
                HolidayCategory.ISLAMIC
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
        userEvents: List<UserEvent> = emptyList(),
        dateNoteJdns: Set<Int> = emptySet(),
        birthdays: List<BirthdayEntry> = emptyList(),
        anniversaries: List<AnniversaryEntry> = emptyList()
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
            val hasBirthdayOnCell = birthdays.any { BirthdayCore.isBirthdayOnDate(it, et, gc) }
            val hasAnniversaryOnCell = anniversaries.any { AnniversaryCore.isAnniversaryOnDate(it, et, gc) }
            cells.add(
                CalendarCell(
                    etDate = et,
                    gcDate = gc,
                    isCurrentMonth = isCurrentMonth,
                    isToday = isToday,
                    isSunday = isSunday,
                    holidayTitles = holidaysOnDay,
                    hasUserEvent = hasEvent,
                    hasDateNote = cellJdn in dateNoteJdns,
                    hasBirthday = hasBirthdayOnCell,
                    hasAnniversary = hasAnniversaryOnCell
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

    fun shiftGcMonth(month1: Int, year: Int, delta: Int): Pair<Int, Int> {
        val total = year * 12 + (month1 - 1) + delta
        val newYear = floorDiv(total, 12)
        val newMonth1 = floorMod(total, 12) + 1
        return newMonth1 to newYear
    }

    /**
     * Builds the 42-cell (7 columns × 6 rows, Monday-first) grid for any Gregorian month,
     * paired with exact Ethiopian dates, national holidays, and user events.
     */
    fun buildGregorianMonthGrid(
        month1: Int,
        gcYear: Int,
        todayGc: GcDate,
        userEvents: List<UserEvent> = emptyList(),
        dateNoteJdns: Set<Int> = emptySet(),
        birthdays: List<BirthdayEntry> = emptyList(),
        anniversaries: List<AnniversaryEntry> = emptyList()
    ): List<CalendarCell> {
        val firstJdn = gcToJdn(1, month1, gcYear)
        val startOffset = weekdayMon0FromJdn(firstJdn) // 0=Mon..6=Sun
        val cells = ArrayList<CalendarCell>(42)
        val holidayCache = mutableMapOf<Int, List<NationalHoliday>>()

        fun holidaysForEtYear(etYear: Int): List<NationalHoliday> =
            holidayCache.getOrPut(etYear) { getHolidaysForYear(etYear) }

        for (i in 0 until 42) {
            val cellJdn = firstJdn - startOffset + i
            val et = jdnToEt(cellJdn)
            val gc = jdnToGc(cellJdn)
            val isCurrentMonth = gc.month1 == month1 && gc.year == gcYear
            val isToday = gc == todayGc
            val isSunday = weekdayMon0FromJdn(cellJdn) == 6
            val holidaysOnDay = holidaysForEtYear(et.year)
                .filter { it.etDate.month0 == et.month0 && it.etDate.day == et.day }
                .map { it.amharicTitle }
            val hasEvent = userEvents.any { ev ->
                ev.month0 == et.month0 && ev.day == et.day &&
                    (!ev.notifyThisYearOnly || ev.year == et.year)
            }
            val hasBirthdayOnCell = birthdays.any { BirthdayCore.isBirthdayOnDate(it, et, gc) }
            val hasAnniversaryOnCell = anniversaries.any { AnniversaryCore.isAnniversaryOnDate(it, et, gc) }
            cells.add(
                CalendarCell(
                    etDate = et,
                    gcDate = gc,
                    isCurrentMonth = isCurrentMonth,
                    isToday = isToday,
                    isSunday = isSunday,
                    holidayTitles = holidaysOnDay,
                    hasUserEvent = hasEvent,
                    hasDateNote = cellJdn in dateNoteJdns,
                    hasBirthday = hasBirthdayOnCell,
                    hasAnniversary = hasAnniversaryOnCell
                )
            )
        }
        return cells
    }

    fun getHolidaysForGcYear(gcYear: Int): List<NationalHoliday> {
        val combined = getHolidaysForYear(gcYear - 8) + getHolidaysForYear(gcYear - 7)
        return combined.mapNotNull { holiday ->
            val gc = ecToGc(holiday.etDate)
            if (gc.year == gcYear) holiday to gc else null
        }.sortedWith(compareBy({ it.second.month1 }, { it.second.day }))
            .map { it.first }
    }

    fun getHolidaysInGcMonth(month1: Int, gcYear: Int): List<NationalHoliday> {
        return getHolidaysForGcYear(gcYear).filter { ecToGc(it.etDate).month1 == month1 }
    }

    fun totalDaysBetween(a: GcDate, b: GcDate): Int {
        return abs(gcToJdn(b.day, b.month1, b.year) - gcToJdn(a.day, a.month1, a.year))
    }

    fun to12HourFrom24(hour24: Int): Pair<Int, TimeMagnitude> {
        val h = floorMod(hour24, 24)
        return when (h) {
            6 -> 12 to TimeMagnitude.MORNING
            in 7..11 -> (h - 6) to TimeMagnitude.MORNING
            12 -> 12 to TimeMagnitude.DAY
            in 13..17 -> (h - 12) to TimeMagnitude.DAY
            18 -> 12 to TimeMagnitude.EVENING
            in 19..23 -> (h - 18) to TimeMagnitude.EVENING
            0 -> 12 to TimeMagnitude.MIDNIGHT
            else -> h to TimeMagnitude.MIDNIGHT
        }
    }

    fun formatEtLocalized(et: EtDate, language: AppLanguage, useGeez: Boolean = false): String {
        val wdIdx = weekdayMon0(et)
        val dayStr = if (useGeez) formatGeezDay(et.day) else et.day.toString()
        val yearStr = if (useGeez) formatGeezYear(et.year) else et.year.toString()
        return when (language) {
            AppLanguage.AMHARIC -> "${ET_WEEKDAYS_LONG[wdIdx]}፥ ${ET_MONTHS_AMHARIC[et.month0]} $dayStr፥ $yearStr ዓ.ም"
            AppLanguage.ENGLISH -> "${GC_WEEKDAYS_LONG[wdIdx]}, ${ET_MONTHS_ENGLISH[et.month0]} $dayStr, $yearStr EC"
        }
    }

    fun formatGcLocalized(gc: GcDate, language: AppLanguage): String {
        val wdIdx = weekdayMon0(gc)
        return when (language) {
            AppLanguage.AMHARIC -> "${ET_WEEKDAYS_LONG[wdIdx]}፥ ${GC_MONTHS_LONG[gc.month1 - 1]} ${gc.day}፥ ${gc.year}"
            AppLanguage.ENGLISH -> "${GC_WEEKDAYS_LONG[wdIdx]}, ${GC_MONTHS_LONG[gc.month1 - 1]} ${gc.day}, ${gc.year}"
        }
    }

    fun etMonthName(month0: Int, language: AppLanguage): String = when (language) {
        AppLanguage.AMHARIC -> ET_MONTHS_AMHARIC[month0.coerceIn(0, 12)]
        AppLanguage.ENGLISH -> ET_MONTHS_ENGLISH[month0.coerceIn(0, 12)]
    }

    fun landmarkForMonth(month0: Int, language: AppLanguage): String = when (language) {
        AppLanguage.AMHARIC -> MONTH_LANDMARKS[month0.coerceIn(0, 12)]
        AppLanguage.ENGLISH -> MONTH_LANDMARKS_ENGLISH[month0.coerceIn(0, 12)]
    }

    fun heroMonthIndexForGcMonth(month1: Int): Int {
        // Maps GC Jan(1)->Tir(4), Feb(2)->Yekatit(5), ..., Sep(9)->Meskerem(0), ..., Dec(12)->Tahsas(3)
        return (month1.coerceIn(1, 12) + 3) % 12
    }

    fun ethiopianSeason(month0: Int): EthiopianSeason = when (month0.coerceIn(0, 12)) {
        in 0..2 -> EthiopianSeason.TSEDAY
        in 3..5 -> EthiopianSeason.BEGA
        in 6..8 -> EthiopianSeason.BELG
        else -> EthiopianSeason.KIREMT
    }

    fun etDayOfYear(et: EtDate): Int = et.month0 * 30 + et.day

    fun gcDayOfYear(gc: GcDate): Int = gcToJdn(gc.day, gc.month1, gc.year) - gcToJdn(1, 1, gc.year) + 1

    /**
     * Parses a user-entered date string in dd/mm/yyyy format (accepting '/', '-', or '.' separators)
     * in either Ethiopian (EC) or Gregorian (GC) calendar and converts to both systems.
     */
    fun parseDdMmYyyy(input: String, system: CalendarSystem): DateParseResult {
        val trimmed = input.trim()
        val parts = trimmed.split('/', '-', '.')
        if (parts.size != 3) return DateParseResult.InvalidFormat
        val day = parts[0].trim().toIntOrNull() ?: return DateParseResult.InvalidFormat
        val month = parts[1].trim().toIntOrNull() ?: return DateParseResult.InvalidFormat
        val yearStr = parts[2].trim()
        if (yearStr.length != 4) return DateParseResult.InvalidFormat
        val year = yearStr.toIntOrNull() ?: return DateParseResult.InvalidFormat

        return when (system) {
            CalendarSystem.ETHIOPIAN -> {
                if (year !in 1900..2100) return DateParseResult.InvalidYear(1900, 2100)
                if (month !in 1..13) return DateParseResult.InvalidMonth(13)
                val maxDay = etMonthDays(month - 1, year)
                if (day !in 1..maxDay) return DateParseResult.InvalidDay(maxDay)
                val et = EtDate(day = day, month0 = month - 1, year = year)
                DateParseResult.Success(etDate = et, gcDate = ecToGc(et))
            }
            CalendarSystem.GREGORIAN -> {
                if (year !in 1908..2108) return DateParseResult.InvalidYear(1908, 2108)
                if (month !in 1..12) return DateParseResult.InvalidMonth(12)
                val maxDay = gcMonthDays(month, year)
                if (day !in 1..maxDay) return DateParseResult.InvalidDay(maxDay)
                val gc = GcDate(day = day, month1 = month, year = year)
                DateParseResult.Success(etDate = gcToEc(gc), gcDate = gc)
            }
        }
    }

    fun inspectDate(et: EtDate, todayGc: GcDate): DateLookupDetails {
        val gc = ecToGc(et)
        val wd = weekdayMon0(et)
        val etLeap = isEtLeapYear(et.year)
        val gcLeap = isGcLeapYear(gc.year)
        val signedDays = gcToJdn(gc.day, gc.month1, gc.year) - gcToJdn(todayGc.day, todayGc.month1, todayGc.year)
        return DateLookupDetails(
            etDate = et,
            gcDate = gc,
            weekdayMon0 = wd,
            weekdayAmharic = ET_WEEKDAYS_LONG[wd],
            weekdayEnglish = GC_WEEKDAYS_LONG[wd],
            season = ethiopianSeason(et.month0),
            etDayOfYear = etDayOfYear(et),
            etDaysInYear = if (etLeap) 366 else 365,
            gcDayOfYear = gcDayOfYear(gc),
            gcDaysInYear = if (gcLeap) 366 else 365,
            isEtLeapYear = etLeap,
            isGcLeapYear = gcLeap,
            signedDaysFromToday = signedDays,
            holidays = getHolidaysOnDate(et)
        )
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
