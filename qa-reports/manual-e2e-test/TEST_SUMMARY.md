# Test Summary

## Recommendation: NOT READY for Google Play

The date engine is accurate and no crash or data loss was seen. But events, reminders and the "today" display can each put a user on the wrong time or day, and system Back closes the app. No defect met the CRITICAL definition; 9 are HIGH.

## Results

| # | Feature | PASS | FAIL | BLOCKED | NOT IMPLEMENTED | NOT TESTED | Total |
|---|---|---|---|---|---|---|---|
| 1 | Dual Calendar (EC/GC) | 6 | 4 | 0 | 0 | 0 | 10 |
| 2 | Date Converter & Lookup | 5 | 2 | 0 | 0 | 0 | 7 |
| 3 | Holidays | 6 | 1 | 0 | 2 | 0 | 9 |
| 4 | Personal Events | 4 | 6 | 0 | 2 | 0 | 12 |
| 5 | Natural Language Events | 6 | 10 | 0 | 0 | 0 | 16 |
| 6 | Smart Reminders | 3 | 5 | 0 | 1 | 0 | 9 |
| 7 | To-Do List | 6 | 0 | 0 | 0 | 0 | 6 |
| 8 | Habit Tracker | 4 | 0 | 0 | 2 | 1 | 7 |
| 9 | Weekly Review | 4 | 1 | 0 | 0 | 0 | 5 |
| 10 | Daily Planner | 2 | 2 | 0 | 1 | 0 | 5 |
| 11 | Journal | 4 | 1 | 0 | 1 | 1 | 7 |
| 12 | Date Notes | 4 | 0 | 0 | 0 | 1 | 5 |
| 13 | Birthday Manager | 6 | 3 | 0 | 0 | 1 | 10 |
| 14 | Anniversary Tracker | 3 | 1 | 0 | 1 | 0 | 5 |
| 15 | Themes & Bilingual UI | 3 | 5 | 0 | 0 | 0 | 8 |
| 16 | Home Screen Widgets | 5 | 5 | 0 | 0 | 1 | 11 |
| 17 | Cross-feature / platform | 2 | 3 | 0 | 0 | 1 | 6 |
| | **Total** | **73** | **49** | **0** | **10** | **6** | **138** |

A FAIL is one scenario, so a defect can account for several. Feature 17 holds platform checks outside the 16 listed. Not every bullet in the brief became its own case; gaps are listed in TEST_EXECUTION.md.

## Defects

31 in total: 9 HIGH, 14 MEDIUM, 8 LOW. By priority: 4 P0, 6 P1, 12 P2, 9 P3.

| ID | Priority | HIGH defect |
|---|---|---|
| BUG-001 | P0 | Ethiopian clock produces impossible and wrong times |
| BUG-002 | P0 | Natural-language parser silently guesses dates, times and recurrence |
| BUG-006 | P0 | App and widgets show yesterday after midnight |
| BUG-030 | P0 | System Back exits the app from sub-screens and sheets |
| BUG-003 | P1 | Yearly events entered in GC recur on the wrong Gregorian date |
| BUG-004 | P1 | Reminders are inexact, though About promises exact reminders |
| BUG-005 | P1 | Reminders shift after a time-zone change |
| BUG-007 | P1 | Yearly events are not re-scheduled after they fire |
| BUG-008 | P1 | Changing calendar in birthday/anniversary forms corrupts the date |

## Answers to the nine questions

1. **Does every feature work?** No. The basic create and view flows worked in all 16, but events, natural language, reminders and widgets have major faults.
2. **Are EC/GC dates accurate?** Yes where tested: the month grids, conversions, leap years, Pagume, Fasika and Genna matched the oracle. Exceptions are in forms: BUG-002, BUG-003, BUG-008.
3. **Is Ethiopian time right?** No (BUG-001).
4. **Are records consistent?** Mostly. Tasks, habits, review, notes and journal agreed, and all counts survived a reboot.
5. **Are reminders reliable?** No (BUG-004, 005, 007). Reboot and offline delivery worked.
6. **Do widgets work?** They install, sync, resize and survive a reboot, but show yesterday after midnight (BUG-006).
7. **Is the UI polished and consistent?** Largely: one visual language in dark mode. Light-mode contrast and large text need work.
8. **Is it stable?** No crash was seen in one session on one emulator.
9. **Release blockers?** Yes: the HIGH list above.

## Prioritised recommendations

1. **P0, before any release:** BUG-001 (clock), BUG-002 (ask instead of guessing), BUG-006 (midnight), BUG-030 (Back).
2. **P1, before release:** BUG-003, 004, 005, 007, 008, and settle BUG-031 (privacy wording or backup setting).
3. **P2/P3:** contrast, large text, notification content, widget settings, planner timeline, copy.
4. **Then retest** on a signed release build and at least one physical phone, including a real overnight widget check and TalkBack.
