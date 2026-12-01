# 02 — Calendar Engine, Date Conversion & Holiday Algorithms

All core calendar math is implemented in `e_lexicon_tech_solution.habesha_calendar.Classes.CalendarCore`, `Common`, and `Utility`.

---

## 1. Ethiopian Calendar Structure & Indexing

- **13 Months**: 12 months × 30 days (`መስከረም` to `ነሐሴ`) + 13th month `ጳጉሜ` (5 days in normal years, 6 days in leap years).
- **Internal Month Index (`0`-based in `CalendarCore` & `Common`)**:
  - `0 = መስከረም (Meskerem)`
  - `1 = ጥቅምት (Tikimt)`
  - `2 = ሕዳር (Hidar)`
  - `3 = ታህሳስ (Tahsas)`
  - `4 = ጥር (Tir)`
  - `5 = የካቲት (Yekatit)`
  - `6 = መጋቢት (Megabit)`
  - `7 = ሚያዝያ (Miazia)`
  - `8 = ግንቦት (Ginbot)`
  - `9 = ሰኔ (Sene)`
  - `10 = ሐምሌ (Hamle)`
  - `11 = ነሐሴ (Nehase)`
  - `12 = ጳጉሜ (Pagume)`
- **Week Start**: Monday-first (`ሰኞ, ማክሰኞ, ረቡዕ, ሐሙስ, ዓርብ, ቅዳሜ, እሁድ`) in the main Month and Year grids; Saturday-first (`ቅ, እ, ሰ, ማ, ረ, ሐ, ዓ`) in the Small and Large Home Screen Widgets.
- **Grid Size**: 6 weeks × 7 columns = **42 cells**, displaying trailing days of the previous month and leading days of the next month in muted gray (`#555555`).

---

## 2. Leap Year & Epoch Rules

- **Anchor Epoch (`CalendarCore.<init>`)**: `initialDay = 1`, `initialMonth = 0`, `initialYear = 1899`.
- **Ethiopian Leap Year (`CalendarCore.isLeapYear(etYear)`)**:
  - Returns `true` iff `etYear >= 1899 && (etYear - 1899) % 4 == 0` (i.e., `etYear % 4 == 3`, such as 2015, 2019, 2023 EC).
  - *Note*: In the Ethiopian leap year `2019 EC` (Sept 2026 – Sept 2027), Pagume 2019 has 6 days, and the *following* year `2020 EC` starts on Sept 12, 2027 instead of Sept 11! Because of this, `ECtoGC_Converter` checks `isLeapYear(etYear - 1)` when computing Gregorian offsets.
- **Gregorian Leap Year (`CalendarCore.isLeapYearGC(gcYear)`)**: Standard `(y % 4 == 0 && y % 100 != 0) || (y % 400 == 0)`.

---

## 3. Ge'ez Numerals (`Common.geezNumbers`)

- **Days 1–30**: Stored in `Common.geezNumbers[0..29]`:
  `፩, ፪, ፫, ፬, ፭, ፮, ፯, ፰, ፱, ፲, ፲፩, ፲፪, ፲፫, ፲፬, ፲፭, ፲፮, ፲፯, ፲፰, ፲፱, ፳, ፳፩, ፳፪, ፳፫, ፳፬, ፳፭, ፳፮, ፳፯, ፳፰, ፳፱, ፴`
- **Year Formatting**: Formatted in Ethiopic numerals using `፳፻` (2000) + tens/ones, e.g., `2019` → `፳፻፲፱` (`20 × 100 + 10 + 9`).
- **Lookup**: `CalendarCore.getGeezFormatDay(int day)` returns `geezNumbers[day - 1]` for `1 <= day <= 30`.

---

## 4. Ethiopian ↔ Gregorian Conversion (`CalendarCore`)

### A. Ethiopian → Gregorian (`ECtoGC_Converter(day, month0, etYear)`)
Returns `"dd/MM/yyyy"` (with `leapPrev = isLeapYear(etYear - 1) ? 1 : 0`):

| Ethiopian Month (`month0`) | Threshold Day (`<= T`) | Before/On Threshold (GC Month, Day, Year) | After Threshold (GC Month, Day, Year) |
|---|---|---|---|
| `0` (መስከረም) | `20 - leapPrev` | `M = 9`, `D = d + 10 + leapPrev`, `Y = y + 7` | `M = 10`, `D = d - (20 - leapPrev)`, `Y = y + 7` |
| `1` (ጥቅምት) | `21 - leapPrev` | `M = 10`, `D = d + 10 + leapPrev`, `Y = y + 7` | `M = 11`, `D = d - (21 - leapPrev)`, `Y = y + 7` |
| `2` (ሕዳር) | `21 - leapPrev` | `M = 11`, `D = d + 9 + leapPrev`, `Y = y + 7` | `M = 12`, `D = d - (21 - leapPrev)`, `Y = y + 7` |
| `3` (ታህሳስ) | `22 - leapPrev` | `M = 12`, `D = d + 9 + leapPrev`, `Y = y + 7` | `M = 1`, `D = d - (22 - leapPrev)`, `Y = y + 8` |
| `4` (ጥር) | `23 - leapPrev` | `M = 1`, `D = d + 8 + leapPrev`, `Y = y + 8` | `M = 2`, `D = d - (23 - leapPrev)`, `Y = y + 8` |
| `5` (የካቲት) | `(21 + gcLeap) - leapPrev` | `M = 2`, `D = d + 7 + leapPrev`, `Y = y + 8` | `M = 3`, `D = d - ((21 + gcLeap) - leapPrev)`, `Y = y + 8` |
| `6` (መጋቢት) | `22` | `M = 3`, `D = d + 9`, `Y = y + 8` | `M = 4`, `D = d - 22`, `Y = y + 8` |
| `7` (ሚያዝያ) | `22` | `M = 4`, `D = d + 8`, `Y = y + 8` | `M = 5`, `D = d - 22`, `Y = y + 8` |
| `8` (ግንቦት) | `23` | `M = 5`, `D = d + 8`, `Y = y + 8` | `M = 6`, `D = d - 23`, `Y = y + 8` |
| `9` (ሰኔ) | `23` | `M = 6`, `D = d + 7`, `Y = y + 8` | `M = 7`, `D = d - 23`, `Y = y + 8` |
| `10` (ሐምሌ) | `24` | `M = 7`, `D = d + 7`, `Y = y + 8` | `M = 8`, `D = d - 24`, `Y = y + 8` |
| `11` (ነሐሴ) | `25` | `M = 8`, `D = d + 6`, `Y = y + 8` | `M = 9`, `D = d - 25`, `Y = y + 8` |
| `12` (ጳጉሜ) | all (1–5/6) | `M = 9`, `D = d + 5`, `Y = y + 8` | — |

*(Note: `gcLeap = isLeapYearGC(y + 8) ? 1 : 0` handles the Feb 28/29 boundary during Ethiopian Yekatit.)*

### B. Gregorian → Ethiopian (`GCtoEC_Converter(day, gcMonth1, gcYear)`)
Converts `gcMonth0 = gcMonth1 - 1`, checks `leapPrev = isLeapYear(gcYear - 9)`, returns `"etDay/etMonth1/etYear"` (note: returns 1-based Ethiopian month `1..13`):
- Example verification for **Dec 1, 2026**: `gcMonth0 = 11`, `gcYear = 2026`. `isLeapYear(2017) = false`, `2026 - 8 = 2018`? Wait: for Nov/Dec (`gcMonth0 == 10` or `11`), `etYear = gcYear - 7` (`2019`) if after Sept 11, handled inside the Nov/Dec branches! Result verified on device (`00_initial.png`): **Hidar 22, 2019 EC = Tuesday, Dec 1, 2026 GC**.

---

## 5. Ethiopian 12-Hour Clock (`Utility.get24HourFormat`)

Ethiopia uses a sun-based 12-hour clock where **12:00** corresponds to sunrise (06:00) and sunset (18:00). `UserEventsActivity` stores `(hour, minute, magnitude)`:

| `magnitude` | Amharic Label | Time Period | Conversion Formula (`hour` in `1..12`) |
|---|---|---|---|
| `0` | `ጠዋት` | Morning (06:00–11:59) | `hour == 12 ? 6 : hour + 6` |
| `1` | `ቀን` | Day / Afternoon (12:00–17:59) | `hour + 6` (where `hour` is 6..11 → 12..17) |
| `2` | `ምሽት` | Evening (18:00–23:59) | `hour == 12 ? 18 : hour + 18` |
| `3` | `ሌሊት` | Night / Midnight (00:00–05:59) | `hour - 6` (where `hour` is 6..11 → 00..05) |

---

## 6. Holiday Computation Engines

### A. Movable Christian Holidays — Bahire Hasab (`etEasterCalculation(etYear)`)
Computes **Good Friday (`ስቅለት`)** and **Easter (`ትንሳኤ`)** returning `"sikletDay/sikletMonth0/fasikaDay/fasikaMonth0"`:
1. `ameteAlem = etYear + 5500`
2. `wenber = (ameteAlem % 19 == 0 ? 19 : ameteAlem % 19) - 1`
3. `abekte / metqi = (wenber * 19) % 30`
4. `metqiMonth0 = (metqi <= 14) ? 1 : 2` (`1=ጥቅምት` if `metqi <= 14`, else `2=ሕዳር`? No: `metqi > 14` → `1` (Meskerem/Meskerem-Tikimt offset), `<= 14` → `2`, mapped to `Tewsak` via weekday of `numberOfDays(metqi, metqiMonth0, etYear)`):
   - Weekday → Tewsak map: `እሁድ=1?` Wait — from bytecode `0e5e78..0e5f14`:
     - `ቅዳሜ` (Sat) → case 0 → `8`
     - `እሁድ` (Sun) → case 1 → `7`
     - `ሰኞ` (Mon) → case 2 → `6`
     - `ማክሰኞ` (Tue) → case 3 → `5`
     - `ረቡዕ` (Wed) → case 4 → `4`
     - `ሐሙስ` (Thu) → case 5 → `3`
     - `ዓርብ` (Fri) → default (-1) → `2`
5. `mebajaHamer = metqi + tewsak`
   - Base month (`6=መጋቢት` if `metqiMonth0 == 1 && mebajaHamer <= 30`, else `7=ሚያዝያ` after subtracting 30 if needed; note `v9=5` + `v4=2` → `7=Miazia` or `6=Megabit`).
   - **Good Friday (`ስቅለት`)**: `mebajaHamer + 7` (wrapping `> 30` into next month).
   - **Easter (`ትንሳኤ`)**: `mebajaHamer + 9` (wrapping `> 30` into next month).

### B. Movable Islamic Holidays — Hijri Drift (`lunarHolyDays(etYear, type)`)
Because Islamic months follow the lunar cycle (~354.37 days vs 365.25 solar days), `CalendarCore.lunarHolyDays` simulates year-by-year from calibrated Ethiopian anchors up to `2050 EC`:
- `"M"` (**Mawlid** / መውሊድ): anchor `startYear = 1988 EC`, `offsetDays = 321`
- `"F"` (**Eid al-Fitr** / ኢድ አልፈጥር): anchor `startYear = 1989 EC`, `offsetDays = 151`
- `"A"` (**Eid al-Adha** / ኢድ አልአድሀ): anchor `startYear = 1991 EC`, `offsetDays = 199`
- Steps through every day of each Ethiopian year (`12 × 30 + (5 or 6)`), incrementing a counter; every `354` days, adds `0.37` to an accumulator; whenever `Math.floor(acc + 0.37) > Math.floor(acc)`, advances an extra leap day (`355`-day lunar year).
- **Historical Overrides (`getHolydayString` / `whatHolydayIsToday`)**: Hardcodes exact dates for `2002 EC` (Eid al-Fitr, `9/0` i.e. Meskerem 9), `2009 EC` (Eid al-Adha, `2/0`), `2017 EC` (Mawlid, `5/0`), and only includes `Ginbot 20` for `etYear >= 1983`.

---

## 7. Complete Catalog of 13 National Holidays (`strings.xml` + `NationalDaysActivity`)

| # | Amharic Title | English Name | Ethiopian Date Rule | Observed Date in 2019 EC (`04_national_days.png`) |
|---|---|---|---|---|
| 1 | የኢትዮጵያ አዲስ ዓመት / እንቁጣጣሽ | Enkutatash (New Year) | Fixed: Meskerem 1 | አርብ, መስከረም 1 |
| 2 | የመስቀል በዓል | Meskel (Finding of True Cross) | Fixed: Meskerem 17 | እሁድ, መስከረም 17 |
| 3 | ልደቱ ለእግዚእነ / ገና | Genna (Ethiopian Christmas) | Fixed: Tahsas 29 (28 in leap-preceded yr) | ሐሙስ, ታህሳስ 29 |
| 4 | የጥምቀት በዓል | Timket (Epiphany) | Fixed: Tir 11 | ማክሰኞ, ጥር 11 |
| 5 | የአድዋ ድል በዓል | Victory of Adwa | Fixed: Yekatit 23 | ማክሰኞ, የካቲት 23 |
| 6 | የኢድ አልፈጥር በዓል | Eid al-Fitr | Movable (Hijri lunar `"F"`) | ሰኞ, የካቲት 29 |
| 7 | የስቅለት በዓል | Good Friday (Siklet) | Movable (Bahire Hasab) | አርብ, ሚያዝያ 22 |
| 8 | የላባደሮች ቀን | International Labour Day | Fixed: Miazia 23 (May 1 GC) | ቅዳሜ, ሚያዝያ 23 |
| 9 | የትንሳኤ በዓል | Easter (Fasika) | Movable (Bahire Hasab) | እሁድ, ሚያዝያ 24 |
| 10 | የአርበኞች የድል ቀን | Patriots' Victory Day | Fixed: Miazia 27 | ረቡዕ, ሚያዝያ 27 |
| 11 | የኢድ አልአድሀ / አረፋ / በዓል | Eid al-Adha (Arafa) | Movable (Hijri lunar `"A"`) | ሰኞ, ግንቦት 9 |
| 12 | ደርግ የወደቀበት ቀን | Downfall of the Derg | Fixed: Ginbot 20 (`>= 1983 EC`) | አርብ, ግንቦት 20 |
| 13 | የመውሊድ በዓል | Mawlid (Prophet's Birthday) | Movable (Hijri lunar `"M"`) | እሁድ, ነሐሴ 9 |

*(Note: When two holidays coincide—such as Good Friday or Easter landing on Miazia 23 or Miazia 27—`whatHolydayIsToday` concatenates both titles with `"/"`.)*
