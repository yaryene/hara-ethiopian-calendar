# Bug Report

## Retest, 2 December 2026 (after fixes)

The rest of this report describes the build tested before the fixes. Retested on the same emulator, installed over the existing data:

| ID | Result |
|---|---|
| BUG-002 | **Fixed for dates and repetition.** Not changed: the guess for a bare "at 3" and Amharic time words, because the Ethiopian clock was left as it is. Monthly and other unsupported repeats are refused with a message |
| BUG-006 | **Fixed.** The resumed app shows the new date. Widgets changed 2 min after midnight with the app in the background and 4.5 min with its process killed (Android allows up to 10 min without exact-alarm access) |
| BUG-030 | **Fixed.** Back returns to Home, closes the sheet and drawer, and asks before dropping an unsaved event |
| BUG-001 | Left as is, as requested |

Screenshots: `screenshots/FIX-verify/`.

31 defects: 0 CRITICAL, 9 HIGH, 14 MEDIUM, 8 LOW. Each was observed on the running app. No source was read to diagnose them and nothing was fixed.

| ID | Severity | Priority | Feature | Title |
|---|---|---|---|---|
| BUG-001 | HIGH | P0 | Personal Events | Ethiopian clock produces impossible and wrong times |
| BUG-002 | HIGH | P0 | Natural Language Events | Natural-language parser silently guesses dates, times and recurrence |
| BUG-006 | HIGH | P0 | Home Screen Widgets | App and widgets show yesterday after midnight |
| BUG-030 | HIGH | P0 | Cross-feature / platform | System Back exits the app from sub-screens and sheets |
| BUG-003 | HIGH | P1 | Personal Events | Yearly events entered in GC recur on the wrong Gregorian date |
| BUG-004 | HIGH | P1 | Smart Reminders | Reminders are inexact, though About promises exact reminders |
| BUG-005 | HIGH | P1 | Smart Reminders | Reminders shift after a time-zone change |
| BUG-007 | HIGH | P1 | Smart Reminders | Yearly events are not re-scheduled after they fire |
| BUG-008 | HIGH | P1 | Birthday Manager | Changing calendar in birthday/anniversary forms corrupts the date |
| BUG-031 | MEDIUM | P1 | Cross-feature / platform | Privacy statement may not match the backup setting |
| BUG-009 | MEDIUM | P2 | Home Screen Widgets | Countdown shows past events; widget rows are not tappable |
| BUG-010 | MEDIUM | P2 | Home Screen Widgets | Some widgets ignore the language and calendar setting |
| BUG-011 | MEDIUM | P2 | Dual Calendar (EC/GC) | Selected date is lost when switching calendars |
| BUG-012 | MEDIUM | P2 | Themes & Bilingual UI | Large text hides controls and truncates tabs |
| BUG-013 | MEDIUM | P2 | Themes & Bilingual UI | Light-mode contrast below WCAG AA |
| BUG-014 | MEDIUM | P2 | Themes & Bilingual UI | System theme change restarts the app |
| BUG-015 | MEDIUM | P2 | Birthday Manager | Invalid birth year silently dropped |
| BUG-016 | MEDIUM | P2 | Personal Events | Yearly event rejected if its date passed this year |
| BUG-017 | MEDIUM | P2 | Personal Events | New events repeat yearly by default |
| BUG-018 | MEDIUM | P2 | Smart Reminders | Permission handling |
| BUG-019 | MEDIUM | P2 | Smart Reminders | Notification is hard to use |
| BUG-020 | MEDIUM | P2 | Daily Planner | Planner is not one timeline |
| BUG-021 | MEDIUM | P3 | Journal | Journal cannot be searched by date |
| BUG-022 | LOW | P3 | Personal Events | Day dialog order and weekday language |
| BUG-023 | LOW | P3 | Date Converter & Lookup | Stale result under a converter error |
| BUG-024 | LOW | P3 | Date Converter & Lookup | Month-end duration off by one day |
| BUG-025 | LOW | P3 | Holidays | No moon-sighting notice for Islamic dates |
| BUG-026 | LOW | P3 | Weekly Review | Past weeks count habits that did not exist |
| BUG-027 | LOW | P3 | Birthday Manager | Month sheet leaves out birthdays |
| BUG-028 | LOW | P3 | Themes & Bilingual UI | No feedback on an invalid hex colour |
| BUG-029 | LOW | P3 | Themes & Bilingual UI | Copy errors |

## BUG-001 — Ethiopian clock produces impossible and wrong times

- **Feature:** Personal Events
- **Severity / priority:** HIGH / P0
- **Steps:** Events > New Event. Set 8 / Evening. Read the 24h label. Save with a 15m reminder.
- **Expected:** Evening hours end at 23:xx; 12 Day = 18:00; 12 Night = 06:00; 3 PM shown as 9 Day.
- **Actual:** Evening 6–11 reads 24:00–29:00; an 8 Evening event on Dec 2 has its alarm on Dec 3 at 01:45. 12 Day=12:00, 12 Night=00:00. 3 PM is displayed as '3:00 Day', while 9 Day is also 15:00.
- **Test cases:** TC-04-01, TC-04-02
- **Evidence:** [time_25h.png](screenshots/F04-events/time_25h.png), [list_26h.png](screenshots/F04-events/list_26h.png)

## BUG-002 — Natural-language parser silently guesses dates, times and recurrence

- **Feature:** Natural Language Events
- **Severity / priority:** HIGH / P0
- **Steps:** Type each sentence in section 5 of TEST_CASES.
- **Expected:** Correct date, or a question.
- **Actual:** 'two weeks from today', 'in three days', 'yesterday', 'February 30' and misspellings become today; 15/12/2026 becomes Aug 21, 2034; 'every Monday' is saved One-time; Amharic times are ignored.
- **Test cases:** TC-05-05, TC-05-06, TC-05-07, TC-05-08, TC-05-09, TC-05-10, TC-05-11, TC-05-12, TC-05-13, TC-05-15
- **Evidence:** [35_list.png](screenshots/F05-nlp/35_list.png), [26.png](screenshots/F05-nlp/26.png), [07.png](screenshots/F05-nlp/07.png), [08.png](screenshots/F05-nlp/08.png), [09.png](screenshots/F05-nlp/09.png), [13.png](screenshots/F05-nlp/13.png), [14.png](screenshots/F05-nlp/14.png), [20.png](screenshots/F05-nlp/20.png), [24.png](screenshots/F05-nlp/24.png), [21.png](screenshots/F05-nlp/21.png)

## BUG-006 — App and widgets show yesterday after midnight

- **Feature:** Home Screen Widgets
- **Severity / priority:** HIGH / P0
- **Steps:** Leave the app in background and widgets on the home screen past midnight.
- **Expected:** New date.
- **Actual:** All six widgets and the resumed app still show Dec 2 on Dec 3. The widgets' declared refresh periods are 5–30 min; how long they actually stay stale was not measured.
- **Test cases:** TC-01-10, TC-16-06
- **Evidence:** [stale_today_dec3.png](screenshots/F01-calendar/stale_today_dec3.png), [midnight_p1.png](screenshots/F16-widgets/midnight_p1.png)

## BUG-030 — System Back exits the app from sub-screens and sheets

- **Feature:** Cross-feature / platform
- **Severity / priority:** HIGH / P0
- **Steps:** Open National Holidays (or the Holidays & Plans sheet), press Back.
- **Expected:** Returns to the calendar / closes the sheet.
- **Actual:** App exits; a part-filled event form is lost.
- **Test cases:** TC-17-01
- **Evidence:** [after_back_relaunch.png](screenshots/F04-events/after_back_relaunch.png)

## BUG-003 — Yearly events entered in GC recur on the wrong Gregorian date

- **Feature:** Personal Events
- **Severity / priority:** HIGH / P1
- **Steps:** In GC, create a yearly event on Dec 3 2026. Open Dec 2027.
- **Expected:** Dec 3 2027.
- **Actual:** Dec 4 2027 (always anchored to the EC date).
- **Test cases:** TC-04-04
- **Evidence:** [recur_dec2027_gc.png](screenshots/F04-events/recur_dec2027_gc.png)

## BUG-004 — Reminders are inexact, though About promises exact reminders

- **Feature:** Smart Reminders
- **Severity / priority:** HIGH / P1
- **Steps:** Create an 'At time' reminder; compare the delivery time and dumpsys alarm.
- **Expected:** Exact delivery, or access requested.
- **Actual:** 14:31 arrived 14:33:03; alarms have window=+1h. The app never asked for exact-alarm access.
- **Test cases:** TC-06-03
- **Evidence:** [notification_shade.png](screenshots/F06-reminders/notification_shade.png)

## BUG-005 — Reminders shift after a time-zone change

- **Feature:** Smart Reminders
- **Severity / priority:** HIGH / P1
- **Steps:** With reminders set, change the zone without a reboot.
- **Expected:** Same local wall time.
- **Actual:** 11 h off; not fixed by reopening.
- **Test cases:** TC-06-07
- **Evidence:** log: [alarm_evidence.txt](screenshots/X-cross/alarm_evidence.txt)

## BUG-007 — Yearly events are not re-scheduled after they fire

- **Feature:** Smart Reminders
- **Severity / priority:** HIGH / P1
- **Steps:** Let a yearly event fire, then inspect alarms.
- **Expected:** Next year's alarm exists.
- **Actual:** None, even after force-stop and relaunch. A reboot was not tried.
- **Test cases:** TC-06-08
- **Evidence:** log: [alarm_evidence.txt](screenshots/X-cross/alarm_evidence.txt)

## BUG-008 — Changing calendar in birthday/anniversary forms corrupts the date

- **Feature:** Birthday Manager
- **Severity / priority:** HIGH / P1
- **Steps:** Add Birthday (Hidar 23), tap Gregorian.
- **Expected:** December 2.
- **Actual:** March 23. Same in Add Milestone.
- **Test cases:** TC-13-06, TC-14-04
- **Evidence:** [gc_toggle_bug.png](screenshots/F14-anniv/gc_toggle_bug.png)

## BUG-031 — Privacy statement may not match the backup setting

- **Feature:** Cross-feature / platform
- **Severity / priority:** MEDIUM / P1
- **Steps:** Read the terms; dumpsys package flags.
- **Expected:** Consistent.
- **Actual:** 'Stored strictly locally', while ALLOW_BACKUP is set. Actual upload not tested.
- **Test cases:** TC-17-03
- **Evidence:** [eula_gate.png](screenshots/00-launch/eula_gate.png)

## BUG-009 — Countdown shows past events; widget rows are not tappable

- **Feature:** Home Screen Widgets
- **Severity / priority:** MEDIUM / P2
- **Steps:** View the countdown after an event passed; tap a 4×3 row.
- **Expected:** Next item; opens the event.
- **Actual:** Past event shown as upcoming; tap does nothing.
- **Test cases:** TC-16-07, TC-16-08
- **Evidence:** [w_countdown.png](screenshots/F16-widgets/w_countdown.png), [tap_row.png](screenshots/F16-widgets/tap_row.png)

## BUG-010 — Some widgets ignore the language and calendar setting

- **Feature:** Home Screen Widgets
- **Severity / priority:** MEDIUM / P2
- **Steps:** English + GC, look at the 4×1, 4×3 and Countdown widgets.
- **Expected:** Follow settings.
- **Actual:** Amharic text and EC dates remain.
- **Test cases:** TC-16-04, TC-16-05
- **Evidence:** [gc_light_b.png](screenshots/F16-widgets/gc_light_b.png), [w_4x3.png](screenshots/F16-widgets/w_4x3.png)

## BUG-011 — Selected date is lost when switching calendars

- **Feature:** Dual Calendar (EC/GC)
- **Severity / priority:** MEDIUM / P2
- **Steps:** Select Hidar 5, tap GC. Open Pagume 2019, tap GC then EC.
- **Expected:** Date kept.
- **Actual:** Goes to today's month; Pagume returns as Meskerem of the next year; no selection highlight.
- **Test cases:** TC-01-05, TC-01-06, TC-01-08
- **Evidence:** [sel_hidar5_gc.png](screenshots/F01-calendar/sel_hidar5_gc.png), [gc_after_switch.png](screenshots/F01-calendar/gc_after_switch.png), [popupoff_sel.png](screenshots/F01-calendar/popupoff_sel.png)

## BUG-012 — Large text hides controls and truncates tabs

- **Feature:** Themes & Bilingual UI
- **Severity / priority:** MEDIUM / P2
- **Steps:** Set font scale 1.5, open New Event.
- **Expected:** All controls reachable.
- **Actual:** Year '+' off screen; tabs truncated (also in Amharic at 1.0).
- **Test cases:** TC-15-08
- **Evidence:** [events.png](screenshots/X-cross/font15/events.png)

## BUG-013 — Light-mode contrast below WCAG AA

- **Feature:** Themes & Bilingual UI
- **Severity / priority:** MEDIUM / P2
- **Steps:** Soft Ivory; view Anniversaries.
- **Expected:** ≥ 4.5:1.
- **Actual:** 1.4:1 lavender chips; 2.2:1 gold buttons.
- **Test cases:** TC-15-03
- **Evidence:** [9.png](screenshots/F15-themes/en_light/9.png)

## BUG-014 — System theme change restarts the app

- **Feature:** Themes & Bilingual UI
- **Severity / priority:** MEDIUM / P2
- **Steps:** System mode; toggle night mode.
- **Expected:** Stays on the screen.
- **Actual:** Splash, then Home.
- **Test cases:** TC-15-02
- **Evidence:** [system_dark.png](screenshots/F15-themes/system_dark.png)

## BUG-015 — Invalid birth year silently dropped

- **Feature:** Birthday Manager
- **Severity / priority:** MEDIUM / P2
- **Steps:** Year 9999, save.
- **Expected:** Error.
- **Actual:** Saved with no year or age.
- **Test cases:** TC-13-07
- **Evidence:** [bad_year.png](screenshots/F13-birthdays/bad_year.png)

## BUG-016 — Yearly event rejected if its date passed this year

- **Feature:** Personal Events
- **Severity / priority:** MEDIUM / P2
- **Steps:** Yearly, Dec 1, on Dec 2.
- **Expected:** Accepted.
- **Actual:** 'Already in the past'.
- **Test cases:** TC-04-05
- **Evidence:** [yearly_saved.png](screenshots/F04-events/yearly_saved.png)

## BUG-017 — New events repeat yearly by default

- **Feature:** Personal Events
- **Severity / priority:** MEDIUM / P2
- **Steps:** Open the form.
- **Expected:** One-time default.
- **Actual:** 'This year only' unchecked.
- **Test cases:** TC-04-06
- **Evidence:** [empty.png](screenshots/F04-events/empty.png)

## BUG-018 — Permission handling

- **Feature:** Smart Reminders
- **Severity / priority:** MEDIUM / P2
- **Steps:** Deny at launch; relaunch; create an event.
- **Expected:** Asked in context; warned when off.
- **Actual:** Asked at launch and again on relaunch; no warning seen that reminders cannot show.
- **Test cases:** TC-06-04, TC-17-02
- **Evidence:** [list_26h.png](screenshots/F04-events/list_26h.png), [permission_renag.png](screenshots/00-launch/permission_renag.png)

## BUG-019 — Notification is hard to use

- **Feature:** Smart Reminders
- **Severity / priority:** MEDIUM / P2
- **Steps:** Receive and tap one.
- **Expected:** UI language, event time, opens the event.
- **Actual:** Amharic title in English UI, no event time or actions, opens a blank form.
- **Test cases:** TC-06-05
- **Evidence:** [notification_shade.png](screenshots/F06-reminders/notification_shade.png)

## BUG-020 — Planner is not one timeline

- **Feature:** Daily Planner
- **Severity / priority:** MEDIUM / P2
- **Steps:** Overlap two blocks; add events.
- **Expected:** Overlap flagged; one timeline.
- **Actual:** No cue; events and tasks in a separate, unsorted list.
- **Test cases:** TC-10-02, TC-10-03
- **Evidence:** [overlap_result.png](screenshots/F10-planner/overlap_result.png), [dec3.png](screenshots/F10-planner/dec3.png)

## BUG-021 — Journal cannot be searched by date

- **Feature:** Journal
- **Severity / priority:** MEDIUM / P3
- **Steps:** Search 'Hidar 22'.
- **Expected:** Entry found.
- **Actual:** Nothing; 'No journal entries written yet'.
- **Test cases:** TC-11-04
- **Evidence:** [search_none.png](screenshots/F11-journal/search_none.png)

## BUG-022 — Day dialog order and weekday language

- **Feature:** Personal Events
- **Severity / priority:** LOW / P3
- **Steps:** Open Dec 3 in English.
- **Expected:** Sorted, English.
- **Actual:** 4:00 before 3:00; Amharic weekday.
- **Test cases:** TC-04-11
- **Evidence:** [day_dialog_dec3.png](screenshots/F04-events/day_dialog_dec3.png)

## BUG-023 — Stale result under a converter error

- **Feature:** Date Converter & Lookup
- **Severity / priority:** LOW / P3
- **Steps:** Valid then invalid date.
- **Expected:** Cleared.
- **Actual:** Old result remains.
- **Test cases:** TC-02-04
- **Evidence:** [ec_batch_end.png](screenshots/F02-converter/ec_batch_end.png)

## BUG-024 — Month-end duration off by one day

- **Feature:** Date Converter & Lookup
- **Severity / priority:** LOW / P3
- **Steps:** 31/01/2026 on Dec 2 2026.
- **Expected:** 10m 2d.
- **Actual:** 10m 1d (total 305 is right).
- **Test cases:** TC-02-05
- **Evidence:** [duration_29feb2000.png](screenshots/F02-converter/duration_29feb2000.png)

## BUG-025 — No moon-sighting notice for Islamic dates

- **Feature:** Holidays
- **Severity / priority:** LOW / P3
- **Steps:** Open Eid al-Fitr.
- **Expected:** Notice.
- **Actual:** None.
- **Test cases:** TC-03-05
- **Evidence:** [detail_eid.png](screenshots/F03-holidays/detail_eid.png)

## BUG-026 — Past weeks count habits that did not exist

- **Feature:** Weekly Review
- **Severity / priority:** LOW / P3
- **Steps:** Open a past week.
- **Expected:** Not counted.
- **Actual:** 0/15; an empty week shows 0%.
- **Test cases:** TC-09-05
- **Evidence:** [empty.png](screenshots/F09-review/empty.png)

## BUG-027 — Month sheet leaves out birthdays

- **Feature:** Birthday Manager
- **Severity / priority:** LOW / P3
- **Steps:** Open Tahsas sheet.
- **Expected:** Listed.
- **Actual:** Missing.
- **Test cases:** TC-13-08
- **Evidence:** [sheet_tahsas.png](screenshots/F13-birthdays/sheet_tahsas.png)

## BUG-028 — No feedback on an invalid hex colour

- **Feature:** Themes & Bilingual UI
- **Severity / priority:** LOW / P3
- **Steps:** #ZZZ999.
- **Expected:** Error.
- **Actual:** None.
- **Test cases:** TC-15-05
- **Evidence:** [hex_invalid.png](screenshots/F15-themes/hex_invalid.png)

## BUG-029 — Copy errors

- **Feature:** Themes & Bilingual UI
- **Severity / priority:** LOW / P3
- **Steps:** Inspect text.
- **Expected:** Correct copy.
- **Actual:** 'ክእኛ ጋር' (likely ከእኛ ጋር); 'የላባደሮች ቀን' (likely የላብአደሮች); 'Save Event' on task, habit, block, note and birthday dialogs; '1 weeks'; 'Today! ✨' on a memorial. Amharic items need a native check.
- **Test cases:** TC-15-06
- **Evidence:** [3.png](screenshots/F15-themes/am_dark/3.png)
