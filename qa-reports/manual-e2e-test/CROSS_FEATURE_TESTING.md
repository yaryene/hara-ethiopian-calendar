# Cross-Feature Testing

| Workflow | Result | What was observed |
|---|---|---|
| A. Ethiopian birthday | **Partial** | Tahsas 5, 1990 → Dec 14 2026, turns 29; alarms on the 13th and 14th; persisted. Its appearance in the month sheet failed (BUG-027). The countdown widget showed another birthday (today's), not this one |
| B. Natural language scheduling | **Partial** | "Meeting with the team tomorrow at 9 AM" → event, calendar, planner; alarms correct. Edited to 10:00 and alarms moved. The agenda widget was checked with a different event, created for today. Other sentences fail (BUG-002) |
| C. Tasks and habits | **Pass** | Completion 50%, priorities, habits 5/15 and Move to Today all matched the hand count |
| D. Date-linked information | **Pass** | Note, event, task, birthday and memorial on Hidar 23 appear on Dec 2 in GC. The journal entry is kept on the same date but is not shown in the day dialog |
| E. Weekly planning | **Pass** | Review showed focus blocks 1/3 and journal days 1, as created; tasks and habits matched |
| F. Theme and language | **Partial** | Amharic+Dark and English+Light toured on 10 screens; custom colour, System mode and English persisted after force-stop. Contrast and overflow defects found |
| G. Offline and recovery | **Pass, limited** | In airplane mode an event was created, its reminder arrived after a reboot, and all counts matched. Tasks, habits and notes had been created online; only an event was created offline |

## Data consistency
- All record counts matched before and after force-stop and reboot: events 6, open tasks 3, habits 3, blocks 3, notes 1, journal 1, birthdays 4, anniversaries 2.
- Deleting an event or anniversary removed its alarms; editing an event moved them.

## Cross-feature defects
BUG-001 (event → alarm on another day), BUG-003 (GC → EC anchoring), BUG-005 and BUG-007 (alarms), BUG-006 (clock → app and widgets), BUG-010 (settings → widgets), BUG-020 (events → planner), BUG-027 (birthdays → month sheet).
