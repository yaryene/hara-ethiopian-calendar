# Test Cases

Test date: 2 December 2026. Preconditions for every case unless stated: app installed, terms accepted, English UI, EC primary. Expected dates come from an independent oracle (Julian Day arithmetic and Python `datetime`), not from app code.

## 1. Dual Calendar (EC/GC)

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-01-01 | EC months, all 13 | Page forward 24 and back 14 months with the arrows; compare all 42 cells (EC day, GC day, weekday column) with the independent oracle | All cells match | Hidar 2019 – Pagume 2020: all cells match | **PASS** | [home_first.png](screenshots/F01-calendar/home_first.png) | — |
| TC-01-02 | GC months, all 12 | Page 28 months from Dec 2026 to Mar 2029 in GC mode | All cells match, Feb 2028 has 29 days | All cells match | **PASS** | [gc_today.png](screenshots/F01-calendar/gc_today.png) | — |
| TC-01-03 | Pagume leap (2019=6 days) and New Year boundary | Open Pagume 2019 and Pagume 2020 | 6 and 5 days; Meskerem 1, 2020 = 12 Sep 2027 | As expected | **PASS** | [pagume_2019_leap.png](screenshots/F01-calendar/pagume_2019_leap.png) | — |
| TC-01-04 | Today highlight and Today pill | Launch; page away; tap Today pill | Hidar 23 2019 / Dec 2 2026 (Wed) highlighted; returns | As expected | **PASS** | [home_first.png](screenshots/F01-calendar/home_first.png) | — |
| TC-01-05 | EC→GC keeps the selected date | Tap Hidar 5, close dialog, tap GC | Nov 2026 shown, Nov 14 selected | Dec 2026 shown; Nov 14 not visible; no selection highlight | **FAIL** | [sel_hidar5_gc.png](screenshots/F01-calendar/sel_hidar5_gc.png) | BUG-011 |
| TC-01-06 | Pagume round trip EC→GC→EC | Open Pagume 2019, tap GC, tap EC | Returns to Pagume 2019 | Lands on Meskerem 2020 (3/3 tries) | **FAIL** | [gc_after_switch.png](screenshots/F01-calendar/gc_after_switch.png) | BUG-011 |
| TC-01-07 | Ge'ez / Arabic numeral toggle | Settings: Ge'ez off; view grid; on again | Grid changes; dates still right | Works. The Today pill stays Arabic with Ge'ez on | **PASS** | [arabic_numerals_popup_off.png](screenshots/F01-calendar/arabic_numerals_popup_off.png) | — |
| TC-01-08 | Day tap with popup off | Turn off dual-card popup; tap a day | The day is selected | Nothing happens | **FAIL** | [popupoff_sel.png](screenshots/F01-calendar/popupoff_sel.png) | BUG-011 |
| TC-01-09 | Year overview | Drawer > Year Overview | 12/13 month cards, today marked | Works | **PASS** | [year_ec.png](screenshots/F01-calendar/year_ec.png) | — |
| TC-01-10 | Date rollover while app is in background | Clock passes midnight; resume app | Today = Dec 3 | Still shows Dec 2 until the process restarts | **FAIL** | [stale_today_dec3.png](screenshots/F01-calendar/stale_today_dec3.png) | BUG-006 |

## 2. Date Converter & Lookup

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-02-01 | EC→GC lookup, valid dates | Look up 14 EC dates incl. Pagume 5/6 and 1950 EC | Match oracle: date, weekday, leap, day of year, day count | All match | **PASS** | [ec_batch_end.png](screenshots/F02-converter/ec_batch_end.png) | — |
| TC-02-02 | GC→EC lookup, valid dates | Look up 29/02/2028, 29/02/2000, 11-12/09, 31/12/1999, 07/01/2027 etc. | Match oracle | All match | **PASS** | [gc_batch_end.png](screenshots/F02-converter/gc_batch_end.png) | — |
| TC-02-03 | Invalid input rejected | 31/01, month 14, Pagume 6 in a common year, 29/02/2027, 29/02/2100, abc, empty, out of range | Specific error | Every one rejected with a specific message | **PASS** | [ec_batch_end.png](screenshots/F02-converter/ec_batch_end.png) | — |
| TC-02-04 | Result area after invalid input | Enter an invalid date after a valid one | Old result cleared | Previous date's result stays under the error | **FAIL** | [ec_batch_end.png](screenshots/F02-converter/ec_batch_end.png) | BUG-023 |
| TC-02-05 | Age / duration | 8 dates vs independent arithmetic | Years/months/days and total match | Totals 8/8; Y/M/D 7/8 (Jan 31→Dec 2 2026 shows 10m 1d, expected 10m 2d) | **FAIL** | [duration_29feb2000.png](screenshots/F02-converter/duration_29feb2000.png) | BUG-024 |
| TC-02-06 | Wheel clamping at Pagume | Nehase 30 +month; +year; +day | Pagume 6, then 5, then wraps to 1 | As expected | **PASS** | [wheel_pagume.png](screenshots/F02-converter/wheel_pagume.png) | — |
| TC-02-07 | Season identification | Read the season for dates in 8 months | Consistent seasons | Consistent. Sep–Dec is called Tseday; traditional sources name it Metsew. Needs a content-owner decision | **PASS** | [initial.png](screenshots/F02-converter/initial.png) | — |

## 3. Holidays

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-03-01 | Fixed civil/religious holidays, EC 2019–2023 | Scroll each year's list | Dates match, including the Sep 12/28 and Jan 20 leap shifts | All match | **PASS** | [list_ec.png](screenshots/F03-holidays/list_ec.png) | — |
| TC-03-02 | Fasika and Siklet | Compare 2019–2023 EC (and GC 2026) with the Julian computus | Match | All match (2031 checked against the known date, not the oracle table) | **PASS** | [list_ec.png](screenshots/F03-holidays/list_ec.png) | — |
| TC-03-03 | Genna after a leap year | Look up 07/01/2028 | Tahsas 28, 2020 shown as Genna | As expected | **PASS** | [dur_07-01-2028_top.png](screenshots/F02-converter/dur_07-01-2028_top.png) | — |
| TC-03-04 | Islamic holidays | Compare with recalled published estimates, ±1 day tolerated | Within ±1 day | Within ±1 day (Eid al-Fitr 2026 Mar 19, 2027 Mar 8) | **PASS** | [detail_eid.png](screenshots/F03-holidays/detail_eid.png) | — |
| TC-03-05 | Moon-sighting notice | Open the Eid detail | User told the date may shift | No notice and no way to adjust | **FAIL** | [detail_eid.png](screenshots/F03-holidays/detail_eid.png) | BUG-025 |
| TC-03-06 | Fasting periods and other movable feasts | Search fast, Hosanna, Filseta, Abiy | Listed where supported | None exist | **NOT IMPLEMENTED** | [search_fast.png](screenshots/F03-holidays/search_fast.png) | — |
| TC-03-07 | Bahire Hasab values shown | Look for Abekte/Metqi etc. in the screens visited | Displayed | Not found in the UI; only Fasika/Siklet are derived | **NOT IMPLEMENTED** | [list_ec.png](screenshots/F03-holidays/list_ec.png) | — |
| TC-03-08 | Search, filters, detail | Christian/Islamic/Civic filters; search Easter, eid | Correct subsets | Works | **PASS** | [search_Easter.png](screenshots/F03-holidays/search_Easter.png) | — |
| TC-03-09 | Two holidays on one date | May 5, 2028 in GC | Both listed, no duplicates | Patriots' Day and Eid al-Adha both listed | **PASS** | [may2028_sheet.png](screenshots/F03-holidays/may2028_sheet.png) | — |

## 4. Personal Events

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-04-01 | Ethiopian time mapping | Cycle 12 hours × 4 periods and read the 24h value | Valid 24h times following Ethiopian convention | Evening 6–11 = 24:00–29:00; 12 Day = 12:00 (expected 18:00); 12 Night = 00:00 (expected 06:00); 3 Day and 9 Day both = 15:00 | **FAIL** | [time_25h.png](screenshots/F04-events/time_25h.png) | BUG-001 |
| TC-04-02 | Save an 8 Evening event | Dec 2, 8 Evening, 15m reminder | Rejected, or stored consistently | Saved as Dec 2 but the reminder is scheduled for Dec 3 01:45 | **FAIL** | [list_26h.png](screenshots/F04-events/list_26h.png) | BUG-001 |
| TC-04-03 | Create one-time event | Fill form, tick This year only, save | Listed once | Works | **PASS** | [list_26h.png](screenshots/F04-events/list_26h.png) | — |
| TC-04-04 | Yearly event entered in GC | Create yearly on Dec 3 2026 in GC; open Dec 2027 | Recurs on Dec 3 | Recurs on Dec 4, 2027 (anchored to Hidar 24) | **FAIL** | [recur_dec2027_gc.png](screenshots/F04-events/recur_dec2027_gc.png) | BUG-003 |
| TC-04-05 | Yearly event whose date already passed this year | Yearly, Dec 1 2026, save | Accepted, next in 2027 | Rejected as 'already in the past' | **FAIL** | [yearly_saved.png](screenshots/F04-events/yearly_saved.png) | BUG-016 |
| TC-04-06 | Default recurrence | Open the new-event form | One-time by default | 'This year only' is unchecked, so new events repeat yearly by default | **FAIL** | [empty.png](screenshots/F04-events/empty.png) | BUG-017 |
| TC-04-07 | Empty title | Save without title | Validation message | Shown; the message covers the Save button | **PASS** | [empty_title_save.png](screenshots/F04-events/empty_title_save.png) | — |
| TC-04-08 | Edit event | Change 3→4 Morning, Update | List and alarms move | Alarms moved to 09:00 and 09:45 | **PASS** | [after_edit.png](screenshots/F04-events/after_edit.png) | — |
| TC-04-09 | Delete event | Delete; Cancel; Delete | Cancel keeps it; confirm removes it and its alarm | As expected | **PASS** | [delete_dialog.png](screenshots/F04-events/delete_dialog.png) | — |
| TC-04-10 | Event description field | Look for it in the form | Title and description | Only title and location | **NOT IMPLEMENTED** | [form_bottom.png](screenshots/F04-events/form_bottom.png) | — |
| TC-04-11 | Day dialog order and language | Open Dec 3 with two events | Time order, English weekday | 4:00 listed before 3:00; weekday Amharic in English UI | **FAIL** | [day_dialog_dec3.png](screenshots/F04-events/day_dialog_dec3.png) | BUG-022 |
| TC-04-12 | AM/PM entry in GC mode | Switch the form to GC | AM/PM entry | Only the Ethiopian clock | **NOT IMPLEMENTED** | [form_gc.png](screenshots/F04-events/form_gc.png) | — |

## 5. Natural Language Events

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-05-01 | Relative day + time | '…tomorrow at 9 AM', '…next Friday at 3 PM' | Dec 3 09:00; Dec 11 or 4 at 15:00 | Dec 3 09:00; Dec 11 15:00 (no clarification for 'next Friday') | **PASS** | [02.png](screenshots/F05-nlp/02.png) | — |
| TC-05-02 | Next Sunday | 'Visit my parents next Sunday' | Dec 6 or 13 | Dec 13, 09:00 assumed | **PASS** | [03.png](screenshots/F05-nlp/03.png) | — |
| TC-05-03 | Gregorian month name | 'Pay the electricity bill on December 15' | Dec 15 2026 | As expected | **PASS** | [04.png](screenshots/F05-nlp/04.png) | — |
| TC-05-04 | Ethiopian date | 'Birthday of my sister on Meskerem 10'; Pagume 6 | Meskerem 10 2020; Pagume 6 2019 | As expected | **PASS** | [06.png](screenshots/F05-nlp/06.png) | — |
| TC-05-05 | Weekly recurrence | 'Remind me every Monday to exercise' > Quick Save | Weekly, title 'Exercise' | Saved One-time, titled 'Every to exercise' | **FAIL** | [35_list.png](screenshots/F05-nlp/35_list.png) | BUG-002 |
| TC-05-06 | Daily / monthly recurrence | 'Exercise every day at 6 AM'; 'Rent every month on the 1st' | Recurring, or a message | Phrase left in the title, dated today, no recurrence in the preview | **FAIL** | [26.png](screenshots/F05-nlp/26.png) | BUG-002 |
| TC-05-07 | 'two weeks from today' | Type sentence | Dec 16 | Today | **FAIL** | [07.png](screenshots/F05-nlp/07.png) | BUG-002 |
| TC-05-08 | 'in three days' | Type sentence | Dec 5 | Today | **FAIL** | [08.png](screenshots/F05-nlp/08.png) | BUG-002 |
| TC-05-09 | Past date | 'Meeting yesterday at 5 PM' | Warning or clarification | Silently today 17:00 | **FAIL** | [09.png](screenshots/F05-nlp/09.png) | BUG-002 |
| TC-05-10 | Invalid date | 'Dinner on February 30 at 7 PM' | Error | Silently today 19:00 | **FAIL** | [13.png](screenshots/F05-nlp/13.png) | BUG-002 |
| TC-05-11 | Numeric date | 'Dentist on 15/12/2026 at 14:30' (EC mode) | Dec 15 2026 or a question | Aug 21, 2034 (read as EC year 2026) | **FAIL** | [14.png](screenshots/F05-nlp/14.png) | BUG-002 |
| TC-05-12 | Misspelling | 'Meting with tem tommorow at 9 AM' without autocorrect | Asks or flags | Silently today | **FAIL** | [20.png](screenshots/F05-nlp/20.png) | BUG-002 |
| TC-05-13 | Ambiguous time | 'Call mom at 3' | Asks: 3 PM or Ethiopian 3 (9 AM)? | Assumes 3 PM | **FAIL** | [24.png](screenshots/F05-nlp/24.png) | BUG-002 |
| TC-05-14 | Amharic dates | 'መስከረም 10 የእህቴ ልደት'; mixed 'ነገ Meeting…' | Parsed | Parsed | **PASS** | [23.png](screenshots/F05-nlp/23.png) | — |
| TC-05-15 | Amharic time | 'ነገ ከሰዓት 9 ሰዓት ስብሰባ' | 15:00 | 09:00; time words left in the title | **FAIL** | [21.png](screenshots/F05-nlp/21.png) | BUG-002 |
| TC-05-16 | Review and edit before saving | Fill Form, then Save | Parsed values editable | Works (preview, Fill Form, Quick Save) | **PASS** | [34_fillform_bottom.png](screenshots/F05-nlp/34_fillform_bottom.png) | — |

## 6. Smart Reminders

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-06-01 | Suggested timing | Create High and travel-like events | Reasonable, explained | Explained; 'Delivery test' rated Critical from its wording | **PASS** | [recommendation.png](screenshots/F06-reminders/recommendation.png) | — |
| TC-06-02 | Multiple schedules | 1h + 15m before | Two alarms | Two alarms at the right times | **PASS** | [after_edit.png](screenshots/F04-events/after_edit.png) | — |
| TC-06-03 | Delivery punctuality | 'At time' reminder for 14:31 | 14:31 | Posted 14:33:03; alarms are inexact with up to a 1-hour window | **FAIL** | [notification_shade.png](screenshots/F06-reminders/notification_shade.png) | BUG-004 |
| TC-06-04 | Notification permission denied | Deny twice; create an event | Warned that reminders are off | No warning seen while creating and listing the event; bell still shown | **FAIL** | [list_26h.png](screenshots/F04-events/list_26h.png) | BUG-018 |
| TC-06-05 | Notification content and actions | Read and tap the notification | UI language, event time, opens the event | Title Amharic in English UI; no event time; no actions; opens a blank New Event form | **FAIL** | [notification_shade.png](screenshots/F06-reminders/notification_shade.png) | BUG-019 |
| TC-06-06 | Reboot | Airplane mode; event; reboot; do not open the app | Alarms restored | All 14 restored; 15:27 reminder seen by 15:30 (polled while other checks ran) | **PASS** | [after_reboot_shade.png](screenshots/F06-reminders/after_reboot_shade.png) | — |
| TC-06-07 | Time-zone change | Los Angeles → Addis Ababa without a reboot | Alarms keep local wall time | Alarms 11 h off; reopening or cold start does not fix; force-stop + launch does | **FAIL** | log: [alarm_evidence.txt](screenshots/X-cross/alarm_evidence.txt) | BUG-005 |
| TC-06-08 | Next year's alarm for a yearly event | Let the Dec 3 event fire; check alarms; force-stop + launch | Dec 2027 alarm exists | None, even after relaunch (birthdays do get theirs) | **FAIL** | log: [alarm_evidence.txt](screenshots/X-cross/alarm_evidence.txt) | BUG-007 |
| TC-06-09 | Location-aware reminders | Look for location permission/use | Uses location | No location permission is declared; only text matching on the place | **NOT IMPLEMENTED** | [yearly_form.png](screenshots/F04-events/yearly_form.png) | — |

## 7. To-Do List

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-07-01 | Create, validate, priority, due date | Empty title; High/today; Medium/tomorrow; Low/no date | Saved correctly | Works; button reads 'Save Event' | **PASS** | [list_sorted.png](screenshots/F07-tasks/list_sorted.png) | — |
| TC-07-02 | Pick Date | 31/03/2019; 21/03/2019; 14/03/2019 (EC) | Invalid rejected; past = overdue | As expected; typed text only, no picker | **PASS** | [invalid_due.png](screenshots/F07-tasks/invalid_due.png) | — |
| TC-07-03 | Overdue marking and sorting | View Pending | Overdue first, flagged | As expected | **PASS** | [list_sorted.png](screenshots/F07-tasks/list_sorted.png) | — |
| TC-07-04 | Complete and reopen | Toggle the checkbox both ways | Moves between tabs | As expected | **PASS** | [reopened.png](screenshots/F07-tasks/reopened.png) | — |
| TC-07-05 | Edit and delete | Edit title/priority; delete with confirm | Applied | As expected | **PASS** | [delete.png](screenshots/F07-tasks/delete.png) | — |
| TC-07-06 | Empty state | Open with no tasks | Helpful empty state | Good | **PASS** | [empty.png](screenshots/F07-tasks/empty.png) | — |

## 8. Habit Tracker

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-08-01 | Create daily, weekday, 3×/week | Save three habits | Right targets 7/5/3 | As expected | **PASS** | [three.png](screenshots/F08-habits/three.png) | — |
| TC-08-02 | Weekday streak | Thu Fri Mon Tue; + Wed; remove Mon | 4; 5; 2 | 4; 5; 2 | **PASS** | [weekday_streak.png](screenshots/F08-habits/weekday_streak.png) | — |
| TC-08-03 | Weekly-goal streak | 2/3, 3/3, undo | 0, 1, 0 weeks | As expected ('1 weeks') | **PASS** | [gym.png](screenshots/F08-habits/gym.png) | — |
| TC-08-04 | Schedule change | Weekdays→Daily→Weekdays | 3 then 5; check-ins kept | As expected | **PASS** | [gym.png](screenshots/F08-habits/gym.png) | — |
| TC-08-05 | History beyond 7 days | Look for it | History view | Only the last 7 days | **NOT IMPLEMENTED** | [three.png](screenshots/F08-habits/three.png) | — |
| TC-08-06 | Custom weekdays | Look in the form | Choose weekdays | Only Daily, Mon–Fri, 3 days/week | **NOT IMPLEMENTED** | [new_form.png](screenshots/F08-habits/new_form.png) | — |
| TC-08-07 | Delete habit | — | — | Not executed | **NOT TESTED** | — | — |

## 9. Weekly Review

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-09-01 | Completion rate | Compare with a hand count | 1 done / (1 done + 1 missed) = 50% | 50% | **PASS** | [current.png](screenshots/F09-review/current.png) | — |
| TC-09-02 | Priority and habit metrics | Compare | High 1/1; habits 5/15 | As expected | **PASS** | [current.png](screenshots/F09-review/current.png) | — |
| TC-09-03 | Week boundaries and navigation | Prev, prev, current; EC/GC | Mon–Sun | As expected ('2w' label is cryptic) | **PASS** | [prev.png](screenshots/F09-review/prev.png) | — |
| TC-09-04 | Missed-task recovery | Move to Today | Task due today; missed 0 | As expected | **PASS** | [moved.png](screenshots/F09-review/moved.png) | — |
| TC-09-05 | Weeks before a habit existed | Open past weeks | Habit not counted | 0/15 counted for habits created today; empty week shows 0% | **FAIL** | [empty.png](screenshots/F09-review/empty.png) | BUG-026 |

## 10. Daily Planner

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-10-01 | Create, edit, complete, delete blocks | Four blocks out of order | Sorted, counters right | As expected | **PASS** | [timeline.png](screenshots/F10-planner/timeline.png) | — |
| TC-10-02 | Overlapping blocks | 3:00–4:00 and 3:30–4:30 | Flagged or shown side by side | No indication | **FAIL** | [overlap_result.png](screenshots/F10-planner/overlap_result.png) | BUG-020 |
| TC-10-03 | Events and tasks in the timeline | Day with events, tasks, blocks | One chronological timeline | Separate 'Also On This Day' list, events not in time order | **FAIL** | [dec3.png](screenshots/F10-planner/dec3.png) | BUG-020 |
| TC-10-04 | Day navigation and empty day | Prev/next | Right day, empty state | As expected | **PASS** | [empty_yesterday.png](screenshots/F10-planner/empty_yesterday.png) | — |
| TC-10-05 | All-day activities | Look in the block form | All-day option | None | **NOT IMPLEMENTED** | [block_form.png](screenshots/F10-planner/block_form.png) | — |

## 11. Journal

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-11-01 | Create with mood, Amharic, symbols, long text | Save entry | Stored exactly | As expected | **PASS** | [filled.png](screenshots/F11-journal/filled.png) | — |
| TC-11-02 | Entries on two dates | Today and yesterday | Attached to the right dates | As expected | **PASS** | [history.png](screenshots/F11-journal/history.png) | — |
| TC-11-03 | Text search | 'ጥሩ', 'yesterday' | Found | Found | **PASS** | [history.png](screenshots/F11-journal/history.png) | — |
| TC-11-04 | Date search | 'Hidar 22', 'December 2', '01/12/2026' | Finds the entry | Never matches; says 'No journal entries written yet' | **FAIL** | [search_none.png](screenshots/F11-journal/search_none.png) | BUG-021 |
| TC-11-05 | Delete entry | Delete with confirm | Removed | As expected | **PASS** | [delete.png](screenshots/F11-journal/delete.png) | — |
| TC-11-06 | Edit a saved entry | — | — | Not executed (form shows Save/Delete for the entry) | **NOT TESTED** | — | — |
| TC-11-07 | Privacy lock | Look in Settings | Lock option | None | **NOT IMPLEMENTED** | [settings_en_bottom.png](screenshots/F15-themes/settings_en_bottom.png) | — |

## 12. Date Notes

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-12-01 | Create, multiple per date, empty content | Two notes; empty save | Saved; empty rejected | As expected | **PASS** | [two_pinned.png](screenshots/F12-notes/two_pinned.png) | — |
| TC-12-02 | Pin, unpin, colour | Coral+pin; Sky | Pinned first | As expected; a new note can land above the visible area | **PASS** | [after_edit.png](screenshots/F12-notes/after_edit.png) | — |
| TC-12-03 | Edit, search, delete | Edit body; search; delete | Works | As expected | **PASS** | [delete_dialog.png](screenshots/F12-notes/delete_dialog.png) | — |
| TC-12-04 | EC/GC and calendar link | Toggle; open the day dialog | Same note on Dec 2 / Hidar 23 | As expected | **PASS** | [wfD_gc_dec2.png](screenshots/X-cross/wfD_gc_dec2.png) | — |
| TC-12-05 | Notes on historical dates | — | — | Not executed | **NOT TESTED** | — | — |

## 13. Birthday Manager

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-13-01 | EC birthday | Tahsas 5, 1990 | Dec 14 2026, turns 29, 12 days | As expected | **PASS** | [abebe_1990.png](screenshots/F13-birthdays/abebe_1990.png) | — |
| TC-13-02 | Feb 29 birthday | Feb 29, 2000 GC | Feb 28/Mar 1 2027, turns 27 | Feb 28 2027, 27 | **PASS** | [list.png](screenshots/F13-birthdays/list.png) | — |
| TC-13-03 | Pagume 6 birthday | Pagume 6, 2003 | Sep 11 2027, turns 16 | As expected | **PASS** | [list2.png](screenshots/F13-birthdays/list2.png) | — |
| TC-13-04 | Birthday today | Hidar 23, 1980 | Today, 39 | As expected | **PASS** | [today_dialog.png](screenshots/F13-birthdays/today_dialog.png) | — |
| TC-13-05 | Advance reminders | Check alarms | Day before and day of, 09:00 | As expected | **PASS** | [list.png](screenshots/F13-birthdays/list.png) | — |
| TC-13-06 | Switch EC→GC in the form | Hidar 23, tap Gregorian | December 2 | March 23 (raw month/day numbers kept). Read from the screen text; the screenshot is the same toggle in the anniversary form | **FAIL** | [gc_toggle_bug.png](screenshots/F14-anniv/gc_toggle_bug.png) | BUG-008 |
| TC-13-07 | Invalid birth year | Year 9999, save | Error | Saved with the year silently blank | **FAIL** | [bad_year.png](screenshots/F13-birthdays/bad_year.png) | BUG-015 |
| TC-13-08 | Month sheet | Holidays & Plans for Tahsas | Lists Abebe's birthday | Not listed | **FAIL** | [sheet_tahsas.png](screenshots/F13-birthdays/sheet_tahsas.png) | BUG-027 |
| TC-13-09 | Search and filter | 'coffee'; Friend | Finds; helpful empty text | Search works; filter says 'No birthdays saved yet' | **PASS** | [filter_friend.png](screenshots/F13-birthdays/filter_friend.png) | — |
| TC-13-10 | Delete birthday | — | — | Not executed | **NOT TESTED** | — | — |

## 14. Anniversary Tracker

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-14-01 | Wedding (EC), work (GC), memorial | Create three | 9th, 7th, 19th year | As expected | **PASS** | [list.png](screenshots/F14-anniv/list.png) | — |
| TC-14-02 | Days elapsed | Compare with date arithmetic | 3,280 and 2,513 | As expected | **PASS** | [list.png](screenshots/F14-anniv/list.png) | — |
| TC-14-03 | Reminders, edit, delete | Edit title; delete the job item | Alarms set; removed on delete | As expected | **PASS** | [list2.png](screenshots/F14-anniv/list2.png) | — |
| TC-14-04 | Switch EC→GC in the form | Hidar 23, tap Gregorian | December 2 | March 23. Repeated for the screenshot with Hidar 24 → March 24 | **FAIL** | [gc_toggle_bug.png](screenshots/F14-anniv/gc_toggle_bug.png) | BUG-008 |
| TC-14-05 | Anniversary history | Look for past occurrences | History | None | **NOT IMPLEMENTED** | [list.png](screenshots/F14-anniv/list.png) | — |

## 15. Themes & Bilingual UI

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-15-01 | Light, Dark, presets, custom | Apply each | Consistent | Applied on every screen toured | **PASS** | [light_default.png](screenshots/F15-themes/light_default.png) | — |
| TC-15-02 | System mode | Toggle night mode | Follows, keeps the screen | Follows dark (system_dark_result.png), but the app restarts through the splash to Home | **FAIL** | [system_dark.png](screenshots/F15-themes/system_dark.png) | BUG-014 |
| TC-15-03 | Light-mode contrast | Measure pixels | ≥ 4.5:1 | Lavender chips 1.4:1; white on gold buttons 2.2:1 | **FAIL** | [9.png](screenshots/F15-themes/en_light/9.png) | BUG-013 |
| TC-15-04 | Theme persistence | Force-stop, relaunch | Kept | Kept | **PASS** | [after_restart.png](screenshots/F15-themes/after_restart.png) | — |
| TC-15-05 | Invalid hex colour | #ZZZ999 | Error shown | No feedback | **FAIL** | [hex_invalid.png](screenshots/F15-themes/hex_invalid.png) | BUG-028 |
| TC-15-06 | Amharic coverage | Tour 10 screens | Fully Amharic | Mostly; GC months, season gloss and the example sentence stay English; typos found | **FAIL** | [3.png](screenshots/F15-themes/am_dark/3.png) | BUG-029 |
| TC-15-07 | Ethiopic rendering | Inspect all screens | No missing glyphs | Clean | **PASS** | [1.png](screenshots/F15-themes/am_dark/1.png) | — |
| TC-15-08 | Tab label overflow | Amharic and 1.5× font | Readable | Tabs truncated in Amharic; at 1.5× the Year '+' is off screen in the event form | **FAIL** | [events.png](screenshots/X-cross/font15/events.png) | BUG-012 |

## 16. Home Screen Widgets

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-16-01 | Install all six widgets | Add from the launcher picker | All render correct dates | All six work; the picker shows icons only, no previews | **PASS** | [w_monthly.png](screenshots/F16-widgets/w_monthly.png) | — |
| TC-16-02 | Event sync | Add an event in the app | Updates with no manual refresh | Agenda count 9→10 immediately | **PASS** | [sync_agenda_after_event.png](screenshots/F16-widgets/sync_agenda_after_event.png) | — |
| TC-16-03 | Theme sync | Soft Ivory | All follow | All follow | **PASS** | [gc_light_c.png](screenshots/F16-widgets/gc_light_c.png) | — |
| TC-16-04 | Calendar switch | Set GC as primary | All follow | Monthly and Agenda only; 4×1, 4×3, Countdown stay EC | **FAIL** | [gc_light_b.png](screenshots/F16-widgets/gc_light_b.png) | BUG-010 |
| TC-16-05 | Language | English app | English widgets | 4×3 rows and 4×1 weekday letters Amharic | **FAIL** | [w_4x3.png](screenshots/F16-widgets/w_4x3.png) | BUG-010 |
| TC-16-06 | Midnight rollover | Clock passes midnight | All show Dec 3 | All six still Dec 2 (checked about 45 s after midnight) | **FAIL** | [midnight_p1.png](screenshots/F16-widgets/midnight_p1.png) | BUG-006 |
| TC-16-07 | Countdown accuracy | View at 15:11 | Next future item | Shows the 14:31 event as upcoming; badge stretched to an oval | **FAIL** | [w_countdown.png](screenshots/F16-widgets/w_countdown.png) | BUG-009 |
| TC-16-08 | Tap navigation | 3×2; + New Plan; 4×3 row | Open the relevant screen | First two work; event rows do nothing | **FAIL** | [tap_row.png](screenshots/F16-widgets/tap_row.png) | BUG-009 |
| TC-16-09 | Resize | Widen the countdown | Layout adapts | Works | **PASS** | [resized_final.png](screenshots/F16-widgets/resized_final.png) | — |
| TC-16-10 | Multiple widgets and reboot | Six at once; reboot | All persist | Page 1 confirmed after reboot, all pages after midnight | **PASS** | [after_reboot.png](screenshots/F16-widgets/after_reboot.png) | — |
| TC-16-11 | Widget empty states and configuration | — | — | Not executed; no configuration screen appeared on install | **NOT TESTED** | — | — |

## 17. Cross-feature / platform

| ID | Scenario | Steps | Expected | Actual | Status | Evidence | Defect |
|---|---|---|---|---|---|---|---|
| TC-17-01 | System Back from sub-screens and sheets | Press Back in National Holidays and on the Holidays & Plans sheet; Back on a part-filled event form | Goes back / closes the sheet / warns | Exits the app each time; the form input is lost | **FAIL** | [after_back_relaunch.png](screenshots/F04-events/after_back_relaunch.png) | BUG-030 |
| TC-17-02 | Permission prompt | First launch; relaunch | Asked in context | Asked at launch before any context, and again on relaunch | **FAIL** | [permission_renag.png](screenshots/00-launch/permission_renag.png) | BUG-018 |
| TC-17-03 | Privacy wording vs backup flag | Read terms; read package flags | Consistent | Terms say data is stored strictly locally; package has ALLOW_BACKUP set. Whether a backup uploads data was not tested | **FAIL** | [eula_gate.png](screenshots/00-launch/eula_gate.png) | BUG-031 |
| TC-17-04 | Persistence of all records | Force-stop and reboot | Nothing lost | All counts unchanged | **PASS** | [after_reboot_shade.png](screenshots/F06-reminders/after_reboot_shade.png) | — |
| TC-17-05 | Stability | Whole session | No crash or ANR | No Hara entries in the crash buffer (since the reboot); exit records list only my own kills | **PASS** | log: [alarm_evidence.txt](screenshots/X-cross/alarm_evidence.txt) | — |
| TC-17-06 | TalkBack, physical device, other Android versions, app upgrade, Share | — | — | Not executed | **NOT TESTED** | — | — |
