# UI/UX Review

Overall: one cohesive product in dark mode, with strong Ethiopian artwork and clean Ethiopic type. The weak spots are light-mode contrast, large text, and Android navigation.

| Screen | Good | To improve |
|---|---|---|
| Launch / terms | Clear and bilingual | Notification prompt appears before any context |
| Home | Artwork, dual dates, coloured dots | No selected-day state; Pagume uses a simpler drawn image than other months; month title reports as clickable but did nothing |
| Year | Readable cards | Friday abbreviation is ዓ here, አርብ on Home |
| Converter | Specific errors | Old result stays under an error (BUG-023) |
| Holidays | Search, filters, detail cards | The Eid detail artwork is a carved stone stele, unrelated to the holiday |
| Events | Suggestion explained | Long form; messages cover Save; no AM/PM in GC mode |
| Tasks | Overdue is obvious | "Pick Date" is a typed field; "Save Event" label |
| Habits | Clear 7-day grid | Tab label truncated; no history |
| Review | Useful guidance text | "2w" label; 0% for an empty week |
| Planner | Clean blocks | Two separate lists; no overlap cue |
| Journal | Comfortable writing area | No sad, anxious or stressed mood; no lock |
| Notes | Pin and colour work well | A new note can land above the visible area |
| Birthdays / Anniversaries | Years and countdown at a glance | Long names cut in the header; "Today! ✨" on a memorial |
| Settings | Live preview | Invalid hex gives no feedback |
| Widgets | Consistent look, instant sync | No picker previews; white box behind the logo; stretched badge |

## Accessibility
- Contrast measured from pixels: lavender chips 1.4:1, white on gold buttons 2.2:1 in Light mode (WCAG AA text: 4.5:1).
- At 1.5× font, the Year "+" in the event form is off screen.
- Calendar day cells expose no description or selected state to accessibility services. TalkBack itself was not run.
- Most touch targets reported by the accessibility tree are 132 px (48 dp); the EC/GC toggles are 94 px (34 dp) wide.

## Language
- Amharic UI is nearly complete. GC months, the season gloss and the example sentence stay English.
- Likely typos are in BUG-029. They need a native speaker's confirmation, as does naming Sep–Dec "Tseday".

## Recommendations
1. Make system Back follow the screen hierarchy.
2. Fix the Light palette for chips and gold buttons.
3. Let pickers and tabs wrap at large font sizes.
4. Give each dialog its own save label.
5. Show a selected day on the calendar.
