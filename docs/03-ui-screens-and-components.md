# 03 — UI Screens, Component Anatomy & Widgets

## 1. Visual Design System Overview

The app uses an **OLED-dark editorial theme** (`#000000` primary canvas, `#191919` grid container, `#85000000` translucent scrims) paired with **warm Ethiopian gold/amber** (`#F9A114`, `#FDC927`) for headers, Sundays, holidays, and active selections, plus **teal-blue** (`#10A5AF`, `#126A7C`) for converter dates, feedback links, and CTAs.

---

## 2. Screen-by-Screen UI Anatomy

### Screen 1: Home Month View (`HomeActivity` + `content_home_drawer.xml`)
- **Screenshot**: [00_initial.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/00_initial.png), [14_next_month.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/14_next_month.png)
- **Vertical Layout Split** (`LinearLayout` vertical):
  1. **Hero Banner (`layout_weight="5"`)**:
     - `ImageView#image_month_advert` (`scaleType="centerCrop"`): Full-bleed Ethiopian landmark illustration (`mipmap/image_1.jpg` … `image_13.jpg`), e.g., Axum Obelisk for Hidar (`ሕዳር`), Konso Terraces for Tahsas (`ታህሳስ`), Lalibela for Tir (`ጥር`), Simien Mountains for Yekatit (`የካቲት`).
     - Floating top-left `Toolbar` (`#26,137..209,280`) with white hamburger icon (`Open navigation drawer`).
     - Bottom-pinned `120dp` translucent overlay (`#85000000`):
       - `TextView#text_month_year_value` (`17sp`, `#F9A114`, clickable → resets to current month): e.g. `ሕዳር ፳፻፲፱`
       - `Button#button_et_date_today` (`10sp`, `#F9A114`, clickable → resets to today): `ዛሬ: ሕዳር 22, 2019 | TODAY: DEC 1, 2026`
       - 7-column Weekday Header (`10dp`, `#EEEEEE`): `ሰኞ | ማክሰኞ | ረቡዕ | ሐሙስ | ዓርብ | ቅዳሜ | እሁድ`
  2. **Calendar Grid (`layout_weight="4.2"`, `#191919` background)**:
     - `ViewFlipper#view_flipper` (2 child containers toggled with slide animations on left/right swipe) containing a 7-column × 6-row `GridView`.
     - **Day Cell (`template_month_day_portrait.xml`, `40dp × 40dp` base)**:
       - `TextView#text_day_local` (`18sp` default, centered): Primary Ge'ez numeral (`፳፪`) or Arabic numeral (`22`) depending on `DATE_NUMBER_FORMAT`.
       - `TextView#text_day_gregorian` (`9sp`, centered below): Corresponding Gregorian day (`1`).
       - `TextView#text_day_local_foreign` (`9sp`, right-aligned `layout_weight=1`): Secondary Arabic numeral (`22`) when Ge'ez is active, or green badge (`bg_has_event`) when a personal event exists on that day.
     - **Cell Visual States**:
       - *Previous/Next month overflow days*: `#555555` (`colorExtemDarkerGray`)
       - *Current month weekdays*: `#AAAAAA` (`colorDarkGray`) or `#CCCCCC`
       - *Sundays (`(pos + 1) % 7 == 0`) & National Holidays*: `#F9A114` (`colorYellowOne`)
       - *Today*: Gold circular ring (`drawable/border_today` / `border_today_solid`) around the cell
       - *Personal Event Day*: Highlighted badge on `text_day_local_foreign` (`drawable/bg_has_event`)
  3. **Bottom Handle Bar (`layout_weight="0.4"`, `#000000`)**:
     - `ImageView#btn_handle` (`drawable/slide_up` gold upward triangle)
     - `Button#button_national_days` (`15sp`, `#F9A114`): `በዓላትና ዕቅዶች`

---

### Screen 2: Holidays & Plans Sliding Drawer (`events_container_scroll` Overlay)
- **Screenshots**: [11c_bottom_sheet_open.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/11c_bottom_sheet_open.png), [14b_next_month_holidays.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/14b_next_month_holidays.png)
- Expands from bottom over the `4.2`-weight grid area with `#85000000` semi-transparent dark backdrop.
- Displays `ListView#events_list_container` combining:
  - National Holidays in the viewed month (`template_events_in_month_national_row.xml`) with gold star icon `★` and formatted date (`ታህሳስ ፳፱/29 ልደቱ ለእግዚእነ/ገና/`).
  - Personal User Events in the viewed month (`template_events_in_month_user_row.xml`).
  - Empty state (`#txt_month_national_event_event`): `በዚህ ወር ምንም ብሔራዊ ቀን ወይም የግል ክንዋኔ አልተገኘም።`
- Close button (`ImageButton#btn_close`, `40dp × 40dp`, `ic_cancel_dark_gray_30dp`) swaps in at the bottom center.

---

### Screen 3: Day Detail Dual-Card Popup (`template_day_detail.xml`)
- **Screenshot**: [12b_day_tap.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/12b_day_tap.png)
- Triggered by single-tapping any day cell (when `dayClickShowDetailPreference` is ON).
- Two side-by-side cards (`minWidth="120dp"` each, `10dp` gap):
  - **Left Card (Ethiopian, `bg_black_transparent_with_border`)**: `text_month_name_ethiopia` (`25sp`, `ሕዳር-22`), `text_day_ethiopian` (`80sp`, `፳፪`), `text_year_ethiopian` (`25sp`, `2019`).
  - **Right Card (Gregorian, `bg_white_transparent_with_border`)**: `text_month_name_gregorian` (`25sp`, `December`), `text_day_gregorian` (`80sp`, `1`), `text_year_gregorian` (`25sp`, `2026`).

---

### Screen 4: Navigation Drawer (`activity_home_drawer_drawer.xml`)
- **Screenshot**: [01_drawer.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/01_drawer.png)
- Width `536px` (~`200–220dp` scaled), dark translucent background.
- **Header (`nav_header_home_drawer.xml`, `120dp` height)**: Centered `lucy_transparent.png` circular mascot illustration (`204×204px` on device).
- **Menu Items (gold `20dp` icons + Amharic labels)**:
  1. `ዓመት` (`ic_menu_year_gold_20dp`) → `YearActivity`
  2. `የቀን መቀየሪያ` (`ic_menu_converter_gold_20dp`) → `ConvertorActivity`
  3. `ብሔራዊ ቀናት` (`ic_menu_holiday_gold_20dp`) → `NationalDaysActivity`
  4. `ልዩ ክንዋኔ` (`ic_menu_event_gold_20dp`) → `UserEventsActivity`
  5. *(Hidden item `id=0x7f0901b7`, `visible=false`: `ሐበሻ` / `ClientMenuActivity`)*
  6. Section Group (`ክእኛ ጋር ይቀራረቡ` / Connect With Us):
     - `መተግበሪያውን ያጋሩ` (Share)
     - `ደረጃ ይስጡን` (Rate Us)
     - `አማራጭ` (Settings → `MyPreferenceActivity`)
     - `የተጠቃሚ አስተያየት` (Feedback → `UserFeedbackActivity`)
     - `ስለ መተግበሪያው` (About → `AboutActivity`)
     - `አጠቃቀም` (How to Use → `template_dialog_how_to_use.xml`)
     - `ደንብና ሁኔታዎች` (Terms → `LicenseActivity`)

---

### Screen 5: Year Overview (`YearActivity` + `activity_year.xml` + `template_year_month*.xml`)
- **Screenshot**: [02_year_view.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/02_year_view.png)
- **Top Header Bar (`layout_weight="0.8"`)**: Prev year (`<<`, `#button_prev_year`), Year label (`፳፻፲፱ - ዓ.ም`, `20sp`), Next year (`>>`, `#button_next_year`).
- **Staggered 2-Column Alternating List (`ListView#year_month_list`, `layout_weight="10"`)**:
  - Odd rows (`template_year_month_reverse.xml`): **Left** = `ImageView` month hero illustration (`alpha=0.8`) with top translucent holiday callout (`layout_event_advertisment`, `#50000000`) & bottom-right landmark title; **Right** = Month title (`14sp` `#F9A114`) + 7-column Ge'ez mini-grid (`ሰ ማ ረ ሐ ዓ ቅ እ`).
  - Even rows (`template_year_month.xml`): **Left** = Mini-grid; **Right** = Landmark illustration + holiday callout.
  - Long-pressing a month jumps directly to that month in `HomeActivity`.

---

### Screen 6: Date Converter & Age Calculator (`ConvertorActivity` + `activity_convertor.xml`)
- **Screenshot**: [03_converter.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/03_converter.png)
- **Top Title**: `የቀን መቀየሪያ / Date Convertor` (`20sp`, `#777777`).
- **Ethiopian Picker Row (`ኢት` label + 3 synchronized `NumberPicker` wheels)**: Month (`2` weight), Day (`1.2` weight), Year (`1.5` weight) with `bg_white_transparent_with_border` and `#F9A114` active text. Below right: full formatted Amharic date (`#10A5AF`, `ማክሰኞ፥ ሕዳር 22፥ 2019`).
- **Gregorian Picker Row (`GC` label + 3 synchronized `NumberPicker` wheels)**: Month, Day, Year. Below right: full formatted English date (`#10A5AF`, `Tuesday, December 1, 2026`).
- **Age / Duration Delta Block (`layout_weight="3"`)**: Large `30dp` stacked counters for `ዓመት` (Years), `ወር` (Months), `ቀን` (Days) comparing the selected date against today, plus bottom-right `ዛሬ/TODAY` reset button (`#10A5AF`).

---

### Screen 7: National Holidays List & Details (`NationalDaysActivity` & `NationalDayDetailsActivity`)
- **Screenshots**: [04_national_days.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/04_national_days.png), [04b_national_day_detail.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/04b_national_day_detail.png)
- **List View**: Year selector header (`<< ፳፻፲፱ - ዓ.ም >>`) + `ListView` rows with info icon `(i)` (`#image_event_icon`), Amharic holiday title (`#text_event_name`), and formatted weekday + date (`#text_event_date`).
- **Detail View**: Centered hero image (`#national_event_main_image`), gold title (`#national_event_title`), and full historical/cultural Amharic narrative (`#national_event_detail`).

---

### Screen 8: Personal Events & Reminders (`UserEventsActivity` + `activity_user_events.xml`)
- **Screenshot**: [05_user_events.png](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/screenshots/05_user_events.png)
- **2-Tab `TabHost`**: `አዲስ ክንዋኔ` (New Event) | `ዝርዝር ክንዋኔዎች` (Events List).
- **New Event Tab**:
  - `EditText#edit_text_event_name` (`ክንዋኔው`) & `EditText#edit_text_event_place` (`የክንዋኔው ቦታ`)
  - `ቀን` (Ethiopian Date 3-wheel `NumberPicker`)
  - `ሰዓት` (Ethiopian Time: `hour_picker : minute_picker` + `btn_time_range_picker` cycling `ጠዋት / ቀን / ምሽት / ሌሊት`)
  - Toolbar row: Home (`#button_home`), Reset (`#button_reset_event_entry`), `አስታውሰኝ` (`#chk_notify_me`), `ለታቀደበት ዓመት ብቻ ይታይ` (`#chk_mark_this_year_only`), Save `+` (`#button_save_event`).
  - Inline table below showing existing plans for the selected day (`ቀን | ሰዓት | ክንዋኔው | የክንዋኔው ቦታ`).

---

### Screen 9: Settings (`MyPreferenceActivity`), Feedback, About, Help & Terms
- **Settings (`06_settings.png`)**: 4 visible `TableRow` toggles with custom `switch_on.png` / `switch_off.png` gold-textured switches (`#30FFFFFF` row background) + 4 hidden notification channel rows.
- **Feedback (`07_feedback.png`)**: Form (`Comment*`, `Name`, `Gender*` radio, `Age*` range selector dialog, `Mobile`, `Email`, `Rate 0-5★` SeekBar, `Send` button) requiring Internet.
- **About (`08_about.png`)**: Version `2.1`, `CHECK FOR UPDATE HERE.` button, links to `www.habeshabreweries.com` and `www.elexicontech.com`, and 8 bulleted feature highlights.
- **Usage Help (`09_usage.png`)**: Scrollable `AlertDialog` documenting hidden gestures, widgets, battery-saver alarm recovery, and offline privacy.
- **Terms & Conditions (`10_license.png`)**: Full EULA text with bottom `VISIT OUR WEBSITE FOR MORE` link.

---

## 3. Home Screen App Widgets (`Widgets/`)

| Widget | Provider | Min Size | Resize | Update Period | Layout & Purpose | Preview |
|---|---|---|---|---|---|---|
| **Small (4×1)** | `WidgetSmallProvider` | `300×40 dp` | H & V | `300,000 ms` | Dual month header + Lucy avatar + 7-day rolling strip (`ቅ–ዓ`) with gold circle on today. | [widget_small_preview.jpg](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/design/assets/widgets/widget_small_preview.jpg) |
| **Medium (3×2)** | `WidgetProvider` | `200×120 dp` | H & V | `300,000 ms` | Split card: Ethiopian weekday/month/day/year on left, Gregorian on right, Lucy badge in center. | [widget_medium_preview.jpg](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/design/assets/widgets/widget_medium_preview.jpg) |
| **Large (4×3)** | `WidgetLargeProvider` + `WidgetLargeService` | `300×180 dp` | H & V | `300,000 ms` | Week strip header + scrollable `ListView` of personal events (date, Ethiopian time, title, location, bell/done icons) + `+ አዲስ ዕቅድ` quick-add footer. | [widget_large_preview.jpg](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/design/assets/widgets/widget_large_preview.jpg) |
