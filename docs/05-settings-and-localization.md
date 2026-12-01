# 05 — Settings, Preferences & Localization Reference

## 1. Settings Screen (`MyPreferenceActivity`)

All settings are persisted via Android `SharedPreferences` under package-scoped keys.

### Visible Settings (`06_settings.png`)

| # | UI View ID | Amharic Label | English Meaning | SharedPreferences Key | Effect |
|---|---|---|---|---|---|
| 1 | `toggle_number_format_month` | `የግዕዝ ቁጥሮችን ለመተግበሪያው ተጠቀም` | Use Ge'ez numbers for the app | `com.habeshabreweries.calendar.DATE_NUMBER_FORMAT` | Toggles primary day numerals in Month/Year grids between Ge'ez (`፩–፴`) and Arabic (`1–30`). |
| 2 | `toggle_number_format_year` | `የግዕዝ ቁጥሮችን ለመግብር (Widget) ተጠቀም` | Use Ge'ez numbers for Widget | `com.habeshabreweries.calendar.DATE_NUMBER_FORMAT_YEAR` | Toggles Ge'ez vs Arabic numerals across all 3 Home Screen Widgets (`APPWIDGET_UPDATE` broadcast fired immediately). |
| 3 | `toggle_slide_up_sound_effect` | `ድምጽ ይኑር` | Enable sound effect | `com.habeshabreweries.calendar.SLIDE_UP_SOUND_EFFECT` | Enables/disables `res/raw/beer_actually.mp3` audio cue on slide-up drawer interactions. |
| 4 | `toggle_day_cell_popup_trigger` | `ቀንን በመጫን ተጨማሪ ዕይታ` | Extra view on tapping a day | `com.habeshabreweries.calendar.DAY_CLICK_SHOW_DETAIL` *(exact field: `dayClickShowDetailPreference`)* | Enables/disables the dual-card Day Detail Popup when tapping a cell in the Month grid. |

### Hidden / Cloud-Channel Settings (Present in `activity_my_preference.xml` with `visibility="invisible"`)

| UI View ID | Label String | SharedPreferences Key |
|---|---|---|
| `btn_notify_notifications` | `የሐበሻ ጊዜያዊ መረጃዎች` | `com.habeshabreweries.calendar.NOTIFY_NOTIFICATIONS` |
| `btn_notify_greetings` | `የበዓላት መልዕክቶች` | `com.habeshabreweries.calendar.NOTIFY_GREETINGS` |
| `btn_notify_habesha_events` | `የሐበሻ ክንውኖች` | `com.habeshabreweries.calendar.NOTIFY_HABESHA_EVENT` |
| `btn_notify_iconic_articles` | `ጠቃሚና አስተማሪ ጽሑፎች` | `com.habeshabreweries.calendar.NOTIFY_ICONIC_ARTICLE` |

### Other Internal Preference Keys
- `com.habeshabreweries.calendar.USER_READ_AGREED_LICENSE` — Tracks EULA acceptance (`LicenseActivity`).
- `notificationCountPre` — Tracks unread notification count badge.

---

## 2. Localization Dictionary (`Common` + `strings.xml`)

### Months (Ethiopian ↔ English)
| Index | Full Amharic | Short Amharic | Transliteration | Image Asset |
|---|---|---|---|---|
| `0` | `መስከረም` | `መስከ` | Meskerem | `image_1.jpg` |
| `1` | `ጥቅምት` | `ጥቅም` | Tikimt | `image_2.jpg` |
| `2` | `ሕዳር` | `ሕዳር` | Hidar | `image_3.jpg` (Axum / አክሱም) |
| `3` | `ታህሳስ` | `ታህሳ` | Tahsas | `image_4.jpg` (Konso / የኮንሶ መልክዓ-ምድር) |
| `4` | `ጥር` | `ጥር` | Tir | `image_5.jpg` (Lalibela / ላሊበላ) |
| `5` | `የካቲት` | `የካቲ` | Yekatit | `image_6.jpg` (Simien Mountains / የሰሜን ተራሮች) |
| `6` | `መጋቢት` | `መጋቢ` | Megabit | `image_7.jpg` |
| `7` | `ሚያዝያ` | `ሚያዝ` | Miazia | `image_8.jpg` |
| `8` | `ግንቦት` | `ግንቦ` | Ginbot | `image_9.jpg` |
| `9` | `ሰኔ` | `ሰኔ` | Sene | `image_10.jpg` |
| `10` | `ሐምሌ` | `ሐምሌ` | Hamle | `image_11.jpg` |
| `11` | `ነሐሴ` | `ነሐሴ` | Nehase | `image_12.jpg` |
| `12` | `ጳጉሜ` | `ጳጉሜ` | Pagume | `image_13.jpg` |

### Weekdays
| Day | Full Amharic | Short Amharic | English |
|---|---|---|---|
| Monday | `ሰኞ` | `ሰ` | Monday / Mon |
| Tuesday | `ማክሰኞ` | `ማ` | Tuesday / Tue |
| Wednesday | `ረቡዕ` | `ረ` | Wednesday / Wed |
| Thursday | `ሐሙስ` | `ሐ` | Thursday / Thu |
| Friday | `ዓርብ` / `አርብ` | `ዓ` | Friday / Fri |
| Saturday | `ቅዳሜ` | `ቅ` | Saturday / Sat |
| Sunday | `እሁድ` | `እ` | Sunday / Sun |

### Time-of-Day Splash Greetings (`SplashActivity` & `strings.xml`)
- Morning (`ጠዋት`): `እንደምን አደሩ`
- Late Morning: `እንደምን አረፈዱ`
- Day (`ቀን`): `እንደምን ዋሉ`
- Evening (`ምሽት`): `እንደምን አመሹ`

### Form Validation & Toast Messages
- Missing event name: `እባክዎን ክንዋኔውን ያስገቡ...`
- Past date entered: `ይቅርታ፤ ያስገቡት ቀን/ሰዓት ያለፈ ነው።`
- Invalid hour / minute: `ያስገቡት ሰዓት ተሳስቷል` / `ያስገቡት ደቂቃ ተሳስቷል`
- Event saved / updated / deleted: `ክንዋኔው በተሳካ ሁኔታ ተቀምጧል።` / `ተቀይሮ ተቀምጧል።` / `ተሰርዟል።`
- Feedback sent: `መልዕክትዎ በተሳካ ሁኔታ ተልኳል። ስለገንቢ አስተያየትዎ ከልብ እናመሰግናለን።`
- Offline error: `እባክዎ መልዕክትዎን ለመላክ ኢንተርኔትዎን ይክፈቱ`
