# Hara Calendar (ሓራ ቀን መቁጠሪያ)

Offline-first Kotlin Multiplatform & Compose Multiplatform Ethiopian and Gregorian calendar mobile application for **Android** and **iOS** (`com.haracalendar.app`, v1.0.0).

## Core Capabilities

- **Dual Calendar System (`EC` ↔ `GC`)**: Seamless switching between the 13-month Ethiopian Calendar and 12-month Gregorian Calendar on Home, Year Overview, National Holidays, and Personal Events.
- **Ge'ez & Arabic Numerals**: Toggle between Ethiopic Ge'ez numerals (`፩–፴`, `፳፻፲፱`) and Arabic numerals across the app and Android home screen widgets.
- **12 Ethiopian National & Religious Holidays**: Includes fixed civic/religious holidays, Bahire Hasab Easter (`Fasika`) and Good Friday (`Siklet`), and Hijri lunar holidays (`Eid al-Fitr`, `Eid al-Adha`, `Mawlid`) with search and category filtering.
- **Bi-Directional Date Converter & Duration Calculator**: Synchronized Ethiopian ↔ Gregorian date conversion with Years / Months / Days and total-day duration delta.
- **Personal Events & Exact Reminders**: Offline local storage (`SQLite` on Android, `NSUserDefaults` on iOS) with Ethiopian 12-hour sun-clock scheduling (`ጠዋት / ቀን / ምሽት / ሌሊት`) and `AlarmManager` / `UNUserNotificationCenter` notifications.
- **Ethiopian Design System**: **Abbay Night** (Dark) and **Soft Ivory** (Light) themes inspired by the Blue Nile, Lake Tana, Ethiopian Highlands, and Warm Gold craftsmanship, paired with Amharic and English localization.
- **Android Home Screen Widgets**: `4×1` Week Strip, `3×2` Dual EC/GC Card, and `4×3` Events Agenda.

## Project Structure

- `app/composeApp/` — Shared Compose Multiplatform UI, `CalendarCore`, localization, and Android/iOS platform implementations.
- `app/iosApp/` — SwiftUI host application and Xcode project.
- `design/design-tokens.json` — Hara Calendar color, spacing, and corner-radius tokens.
