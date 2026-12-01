# 04 — User Flows, Gestures & System Diagrams

## 1. Navigation & Interaction Map

```mermaid
flowchart TD
    Launch([App Launch: SplashActivity]) --> EULA{EULA Accepted?}
    EULA -- No --> License[LicenseActivity / EULA Prompt]
    License -- Accept --> Home
    EULA -- Yes --> Home[HomeActivity: Month Grid + Landmark Hero]

    Home -->|Hamburger Menu| Drawer[Navigation Drawer]
    Home -->|Swipe Left / Right| MonthFlip[ViewFlipper Prev / Next Month]
    Home -->|Tap Month Title or Today Bar| ResetToday[Jump to Current EC Month & Today]
    Home -->|Single-Tap Day Cell| DayPopup[Dual-Card Day Detail Popup EC vs GC]
    Home -->|Long-Press Day Cell| EventsNew[UserEventsActivity Pre-filled with Day]
    Home -->|Tap / Drag Up Bottom Bar| BottomSheet[Sliding Drawer: Month Holidays & Plans]

    Drawer --> Year[YearActivity: 13-Month Alternating Grid]
    Drawer --> Converter[ConvertorActivity: EC <-> GC + Age Calc]
    Drawer --> National[NationalDaysActivity: 13 Holidays List]
    Drawer --> Events[UserEventsActivity: New & All Events Tabs]
    Drawer --> Settings[MyPreferenceActivity: 4 Toggles]
    Drawer --> Feedback[UserFeedbackActivity: Online Form + Rating]
    Drawer --> About[AboutActivity: v2.1 + Update Check]
    Drawer --> Help[Usage Help Dialog]
    Drawer --> Terms[LicenseActivity: EULA]
    Drawer --> Share[System Share Sheet]
    Drawer --> Rate[Play Store Intent]

    Year -->|Long-Press Month| Home
    National -->|Tap Info Icon| HolidayDetail[NationalDayDetailsActivity]
    Drawer -.->|Hidden Menu Item 0x7f0901b7| ClientMenu[ClientMenuActivity: Articles / Events / Greetings / Notifs]
```

---

## 2. Core User Flows

### Flow A: Month Exploration & Day Inspection (`HomeActivity`)
```mermaid
stateDiagram-v2
    [*] --> MonthView: Display Current Month + Hero Landmark
    MonthView --> MonthView: Swipe Left/Right (Flipper Animation)
    MonthView --> MonthView: Tap Month Title or Today Bar (Reset to Today)
    MonthView --> DayDetailPopup: Single-Tap Day Cell (if popup pref ON)
    DayDetailPopup --> MonthView: Tap Outside / Back
    MonthView --> HolidaysDrawer: Tap or Drag Up 'በዓላትና ዕቅዶች'
    HolidaysDrawer --> MonthView: Tap (X) Close Button (+ optional sound if enabled)
    MonthView --> AddEvent: Long-Press Day Cell (passes LONG_PRESSED_DAY/MONTH/YEAR)
```

### Flow B: Personal Event & Reminder Lifecycle (`UserEventsActivity` + `AlarmManagement`)
```mermaid
sequenceDiagram
    participant U as User
    participant UE as UserEventsActivity
    participant DB as HabeshaDb (SQLite)
    participant CC as CalendarCore
    participant AM as AlarmManagement
    participant AR as AlarmReceiver
    participant W as Home Screen Widget

    U->>UE: Enter Title, Place, EC Date, Ethiopian Time (ጠዋት/ቀን/ምሽት/ሌሊት)
    U->>UE: Toggle 'አስታውሰኝ' (notifyme) & 'This Year Only'
    U->>UE: Tap Save (+)
    UE->>UE: Validate non-empty name, valid hour/min, not past date
    UE->>DB: INSERT INTO USER_EVENT_TABLE
    alt notifyme == 1
        UE->>CC: ECtoGC_Converter(day, month, year)
        UE->>AM: get24HourFormat(magnitude, hour) + setAlarm(...)
        AM->>AR: Schedule AlarmManager.setExactAndAllowWhileIdle
    end
    UE->>W: Broadcast APPWIDGET_UPDATE (refreshes 4x3 Large Widget list)
    Note over W,AM: Every widget update tick & BOOT_COMPLETED calls reSetNoneTriggeredNotifications()
    AR-->>U: Fires Notification ('የሐበሻ ቀን ማስታወሻ') + Vibration
```

### Flow C: Bi-Directional Date Conversion & Age Calculation (`ConvertorActivity`)
1. Screen initializes both Ethiopian (`ኢት`) and Gregorian (`GC`) 3-wheel `NumberPicker` groups to **today's date**, showing `0 ዓመት / 0 ወር / 0 ቀን`.
2. Scrolling any **Ethiopian wheel** (Month/Day/Year) adjusts Pagume max days (`5` or `6` via `isLeapYear`), calls `CalendarCore.ECtoGC_Converter`, updates the 3 Gregorian wheels silently (preventing listener loops), updates the formatted Amharic & English date headers, and recalculates the elapsed/remaining difference against today.
3. Scrolling any **Gregorian wheel** adjusts Feb/month max days (`gcMonthDaysCount`), calls `CalendarCore.GCtoEC_Converter`, syncs the Ethiopian wheels, and updates the duration delta.
4. Tapping **`ዛሬ/TODAY`** resets all 6 wheels back to the current system date.

---

## 3. Discovered Hidden & Power-User Interactions

| Interaction | Trigger | Resulting Behavior |
|---|---|---|
| **Quick Return to Today** | Tap `ዛሬ: ...` bar **or** Month title `ሕዳር ፳፻፲፱` | Smoothly resets `HomeActivity` back to current Ethiopian month and highlights today. |
| **Month Paging** | Horizontal swipe left/right over the 42-cell grid | Transitions `ViewFlipper` with slide animation to next/previous month & swaps landmark image. |
| **Ge'ez Quick Reader** | Single-tap any day cell | Opens `template_day_detail` dual-card modal showing large Ge'ez + Arabic/Gregorian numbers. |
| **Quick Event Creation** | Long-press any day cell | Launches `UserEventsActivity` with that exact Ethiopian day, month, and year pre-selected. |
| **Year → Month Jump** | Long-press a month block in `YearActivity` | Opens that month directly in `HomeActivity` (`long_press_to_go_to_month`). |
| **Sound Easter Egg** | Enable `ድምጽ ይኑር` in Settings | Plays `res/raw/beer_actually.mp3` (Habesha Beer brand audio) on drawer slide-up/events. |
| **Battery-Saver Alarm Shield** | Place any of the 3 Widgets on device home screen | Periodic widget updates automatically re-register pending alarms wiped by OEM battery optimization. |
