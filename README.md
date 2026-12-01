# Habesha Calendar (ሐበሻ ቀን መቁጠሪያ ፪) — Reverse Engineering & Design Package

Reverse-engineered from a live Android device (`BNE-LX1`) and extracted APK (`com.habeshabreweries.calendar`, v2.1, `versionCode=17`).

## App Identity

| Property | Value |
|---|---|
| **Display Name** | ሐበሻ ቀን መቁጠሪያ ፪ (Habesha Calendar 2) |
| **Package Name** | `com.habeshabreweries.calendar` |
| **Namespace** | `e_lexicon_tech_solution.habesha_calendar` |
| **Version** | `2.1` (`versionCode: 17`) |
| **SDK Targets** | `minSdkVersion: 16`, `targetSdkVersion: 29`, `compileSdkVersion: 29` |
| **Sponsors / Developers** | Habesha Breweries S.C. (`www.habeshabreweries.com`) & E-Lexicon Technology Solutions (`www.elexicontech.com`) |
| **Orientation** | Portrait-locked (`screenOrientation="1"`) across main activities |
| **Target Device Tested** | `BNE-LX1` (1080×2400 px, physical density 480 dpi, override density 408 dpi) |

---

## Repository Index

### 1. Documentation & Specifications (`docs/`)
- **[01-architecture-and-tech-stack.md](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/docs/01-architecture-and-tech-stack.md)** — Android components, permissions, Firebase/Facebook integrations, SQLite database schema (all 9 tables in `USER_EVENT_DATABASE`), and `SharedPreferences` storage.
- **[02-calendar-engine-and-holidays.md](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/docs/02-calendar-engine-and-holidays.md)** — `CalendarCore` algorithms: Ethiopian ↔ Gregorian conversion, 1899 EC leap-year epoch, Ge'ez numeral formatting, Bahire Hasab Easter/Good Friday math, Hijri 354.37-day Islamic holiday math, Ethiopian 12-hour time conversion, and all 13 National Holidays.
- **[03-ui-screens-and-components.md](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/docs/03-ui-screens-and-components.md)** — Screen-by-screen UI anatomy, exact view IDs, layout weights, typography, colors, 3 Home Screen App Widgets (`4x1`, `3x2`, `4x3`), and screenshot references.
- **[04-user-flows-and-interactions.md](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/docs/04-user-flows-and-interactions.md)** — Navigation flows, hidden gestures (swipe, long-press, tap popup, bottom sliding drawer, 30-min widget alarm recovery), and Mermaid flowcharts/state diagrams.
- **[05-settings-and-localization.md](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/docs/05-settings-and-localization.md)** — Visible & hidden settings toggles, `SharedPreferences` key map, sound effect (`beer_actually.mp3`), and Amharic/English/Ge'ez localization tables.

### 2. Design & Figma Files (`design/`)
- **[design-tokens.json](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/design/design-tokens.json)** — W3C Design Tokens (DTCG) / Tokens Studio JSON for colors, typography, spacing, border radii, and month hero assets.
- **[figma-variables.json](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/design/figma-variables.json)** — Figma-compatible variables & component frame specifications (Home, Year, Converter, Events, Settings, Day Popup, and 3 Widgets).
- **[figma-screen-specs.svg](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/design/figma-screen-specs.svg)** — Vector screen wireframe & UI artboard sheet ready to import directly into Figma/Illustrator.
- **`design/assets/`** — Extracted month hero illustrations (`image_1.jpg`–`image_13.jpg`), widget previews (`widget_*_preview.jpg`), Lucy brand avatar (`lucy_transparent.png`), and custom switch graphics (`switch_on.png`, `switch_off.png`).

### 3. Interactive UI Prototype (`ui/`)
- **[habesha-calendar-ui-spec.html](file:///Users/mac/IdeaProjects/Apps/ethiopian-calendar-reverse-eng/ui/habesha-calendar-ui-spec.html)** — Standalone interactive HTML/CSS/JS prototype faithfully implementing the dark-gold Habesha Calendar UI: 13-month grid with Ge'ez/Arabic toggle, Month/Year view, Day Detail dual-card popup, interactive Date Converter + Age Difference calculator, Holidays drawer, and Settings panel.

### 4. Captured Device Artifacts (`screenshots/` & `ui_dumps/`)
- 16+ live screenshots (`00_initial.png` through `15_back_to_today.png`) and corresponding Android `uiautomator` XML hierarchy dumps (`00_initial.xml` through `14b_next_month_holidays.xml`).
