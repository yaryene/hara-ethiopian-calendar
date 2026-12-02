# Test Plan

## Scope
All 16 features in the brief, workflows A–G, and platform checks (navigation, permissions, reboot, time zone, offline). Source code was not changed, and no fixes were made.

## Strategy
1. Use the app as a person would, through its UI.
2. Compare dates with an independent oracle.
3. Read Android's alarm table for reminders, to see what was really scheduled.
4. Exercise real launcher widgets.
5. Record failures only after ruling out a tester mistake.

## Environment
| Item | Value |
|---|---|
| Build | `composeApp-debug.apk` v1.0.0 (1), SHA-256 `7f2b66d1…e0459`, built 2 Dec 2026 10:12; no file under `composeApp/src` or the build script is newer. **Debug build**, not a release build |
| Device | Android emulator, AVD `Pixel_4` (`emulator-5554`), Android 16 / API 36, 1080×2280, Google Play image, Pixel Launcher |
| Locale / time | Africa/Addis_Ababa, 2 Dec 2026 = Hidar 23, 2019 (Wed) |
| Install | Fresh install; the app's own terms were accepted on the emulator |
| Input | Real taps, swipes and typing on the app's UI, sent through adb; results read from the screen, with screenshots |
| Not used | A physical phone (BNE-LX1) was briefly connected by USB. It was identified with a few read-only queries (model, Android version, uptime, whether Hara is installed), then left alone |

## Assumptions
- Islamic dates may differ by one day with moon sighting.
- Feb 29 birthdays may be observed on Feb 28 in common years.
- Ethiopian convention: day hours 1–12 run 07:00–18:00, night hours 1–12 run 19:00–06:00.
- NLP expectations are relative to Wed 2 Dec 2026.

## Feature inventory and coverage matrix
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
