# Test Execution Log

## Environment
| Item | Value |
|---|---|
| Build | `composeApp-debug.apk` v1.0.0 (1), SHA-256 `7f2b66d1…e0459`, built 2 Dec 2026 10:12; no file under `composeApp/src` or the build script is newer. **Debug build**, not a release build |
| Device | Android emulator, AVD `Pixel_4` (`emulator-5554`), Android 16 / API 36, 1080×2280, Google Play image, Pixel Launcher |
| Locale / time | Africa/Addis_Ababa, 2 Dec 2026 = Hidar 23, 2019 (Wed) |
| Install | Fresh install; the app's own terms were accepted on the emulator |
| Input | Real taps, swipes and typing on the app's UI, sent through adb; results read from the screen, with screenshots |
| Not used | A physical phone (BNE-LX1) was briefly connected by USB. It was identified with a few read-only queries (model, Android version, uptime, whether Hara is installed), then left alone |

## Log (2 Dec 2026, host time)
| Time | Activity |
|---|---|
| 11:53–12:08 | Boot, install, terms, calendar sweeps, settings |
| 12:08–12:33 | Converter batches |
| 12:33–12:56 | Holidays; system Back defect found |
| 12:57–13:06 | Event form, Ethiopian time map, first event |
| 13:06–14:22 | Natural-language sentences |
| 14:22–14:33 | Alarms, edit, delete, yearly recurrence, delivery |
| 14:33–14:48 | Tasks, habits, review, planner |
| 14:48–15:02 | Journal, notes, birthdays, anniversaries |
| 15:02–15:09 | Languages and themes |
| 15:10–15:20 | Six launcher widgets |
| 15:20–15:30 | Airplane mode, reboot, time zone, persistence |
| 15:30–15:34 | Midnight and next-day clock jumps, 1.5× font, restore |
| 15:38 | Extra evidence: anniversary calendar toggle, System dark |

## Tester errors and how they were handled
- **12:12:** a script pressed Back with no keyboard open and left Hara. Later taps landed on the launcher and the Google app, which ran one suggested search. No account was signed in and the Google and Gmail permissions read as defaults. A guard was then added that refuses input outside Hara.
- **~15:14:** during widget setup the app drawer's search bar was tapped. Nothing was typed.
- **~15:33:** one swipe too many opened the launcher's Google feed; the guard stopped there.
- Taps that missed (a task reopen, a habit frequency, an edit's Update button, a holiday detail) were redone and not logged as defects.
- Natural-language runs altered by leftover text, fast typing or Gboard autocorrect were discarded and repeated with verified text.
- **A suspected "stale alarm after reboot" defect was withdrawn:** the emulator had come up in the Los Angeles zone, so those alarms were legitimately in the future.

## Emulator changes
- Temporary and restored: keyboard (Appium Unicode IME, used for Amharic and for typing without autocorrect), airplane mode, night mode, time zone, clock, font scale.
- Left in place: Hara with its test data, six Hara widgets on the home screen, notification permission granted by adb after the denial test.

## Limitations
- One emulator, one Android version, a debug build. A second AVD (Android 9) crashed on this Mac and could not be used.
- Midnight was simulated by setting the clock. Widgets were viewed about 45 s later; the real length of staleness was not measured.
- The time-zone test ran on an emulator with airplane mode on.
- BUG-007 was checked after force-stop and relaunch, not after a reboot.
- Text entry used a hardware-style keyboard, so on-screen keyboard overlap was not assessed.
- Screenshots `f00_*` to `f06_*` in the top `screenshots/` folder come from an earlier session that left no log. They were left untouched and **not** used as evidence.
- Islamic dates were compared with recalled published estimates, not a live source.

## Not executed
- TC-08-07 Habit Tracker: Delete habit
- TC-11-06 Journal: Edit a saved entry
- TC-12-05 Date Notes: Notes on historical dates
- TC-13-10 Birthday Manager: Delete birthday
- TC-16-11 Home Screen Widgets: Widget empty states and configuration
- TC-17-06 Cross-feature / platform: TalkBack, physical device, other Android versions, app upgrade, Share
- Brief items with no case of their own: travel/location conditions, tasks or habits across a missed week, birthday year-crossing, graduation milestones, switching System mode with dialogs open.

## Blocked
None recorded.

## Screenshots
Grouped by feature in `screenshots/F01-calendar` … `F16-widgets`, plus `00-launch` and `X-cross`. Defect-to-screenshot links are in BUG_REPORT.md.
