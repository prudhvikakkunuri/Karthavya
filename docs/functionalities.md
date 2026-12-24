# Karthavya: Functional Rules

The exact rules, limits, calculations and messages. Each line that starts with a dash is one requirement. Text in double quotes appears on the screen exactly as written.

## Worked examples for the calculations

| Case | Calculation | Shown |
| --- | --- | --- |
| Monthly target, 5 days a week, 31-day month | 31 x 5 / 7 = 22.1, rounded | 22 |
| Monthly target, 3 days a week, 31-day month | 31 x 3 / 7 = 13.3, rounded | 13 |
| Monthly target, every day, 28-day month | 28 x 7 / 7 | 28 |
| Month completion, one habit done 11 of 22 days | 11 / 22 | 50% |
| Month completion, habit A 25 of 22 and habit B 0 of 31 | (22 + 0) / (22 + 31) | 42% |

## Signing in

- FN-LOGIN-01 The Password field is required, so pressing Sign in with an empty field sends nothing and stays on the sign-in page.
- FN-LOGIN-02 After 10 wrong passwords within 15 minutes, even the correct password is refused with "Too many wrong passwords. Try again in 15 minutes."
- FN-LOGIN-03 A sign-in lasts one year on the same browser.

## Dates

- FN-DATE-01 The current day is taken from the clock and time zone of the browser.
- FN-DATE-02 The Next day button is disabled while the current day is open, so a future day cannot be opened on the Today screen.
- FN-DATE-03 The Previous day button is disabled on 1 December 2026, the first day of the tracker.
- FN-DATE-04 Weeks run from Sunday to Saturday everywhere in the app.
- FN-DATE-05 The greeting is Good morning from 4:00, Good afternoon from 12:00, Good evening from 17:00 and Rest well from midnight to 4:00.

## Habits

- FN-HABIT-01 A habit name is required, has at most 60 characters, and spaces at both ends are removed.
- FN-HABIT-02 A new habit starts at 7 days a week, shown as "every day".
- FN-HABIT-03 The number of days a week is a whole number from 1 to 7.
- FN-HABIT-04 A new habit is added at the end of the list and starts in the month that is open.
- FN-HABIT-05 Removing a habit ends it from the open month onward, and earlier months still show the habit and its ticks.

## Ticks

- FN-TICK-01 A tick belongs to one habit on one day, and ticking one habit never changes another.
- FN-TICK-02 A day in the future cannot be ticked, and its box in the week and month tables is disabled.
- FN-TICK-03 A day in the past can be ticked or unticked at any time, back to 1 December 2026.
- FN-TICK-04 Pressing a ticked box again removes the tick.

## Targets, completion and streaks

- FN-CALC-01 A habit's monthly target is the number of days in the month times its days a week, divided by 7, rounded, and never less than 1.
- FN-CALC-02 A month's completion is the sum of days done divided by the sum of targets, where days done above a habit's target are not counted.
- FN-CALC-03 The streak of a habit is the number of days in a row it was done, ending today, or yesterday if today is not done yet.
- FN-CALC-04 A streak is shown on the Today screen only for habits set to every day, and only from two days on.
- FN-CALC-05 A rest day neither adds to a habit's streak nor breaks it.
- FN-CALC-06 The 2027 totals in the year view do not include December 2026.
- FN-CALC-07 In a dot chart, a darker square means a larger share of that day's habits was done, and the strongest color means all of them.

## Notes

- FN-NOTE-01 A note needs text, so pressing Save note with an empty field saves nothing.
- FN-NOTE-02 A note has at most 5000 characters, and spaces at both ends are removed.
- FN-NOTE-03 A new note always gets the current day as its written date.
- FN-NOTE-04 Only Plan and Research later notes can have a due date, and changing a note to another kind removes its due date.
- FN-NOTE-05 An unfinished note whose due date was yesterday is marked "Due yesterday".
- FN-NOTE-06 Marking a note as done does not delete it, and pressing the tick box again makes it unfinished.
- FN-NOTE-07 The Don't forget section lists at most five notes, overdue and soon due first, then undated notes with the oldest first.

## Categories

- FN-CAT-01 A category name is required and has at most 40 characters.
- FN-CAT-02 Creating a category with a name that already exists, in capital or small letters, chooses the existing one and does not create a second.
- FN-CAT-03 A note belongs to one category at most.
- FN-CAT-04 Deleting a category does not delete its notes.

## Filters and search

- FN-FILTER-01 A note must match the period, the type, the category and the search text together to be listed.
- FN-FILTER-02 The search ignores capital and small letters and looks only at the text of the note.
- FN-FILTER-03 Each number on a type or category button is the count of notes that pressing it would list, with the other filters kept.
- FN-FILTER-04 With Written, notes are grouped by written date with the newest first, and with Due, by due date with the soonest first.
- FN-FILTER-05 With Due chosen, notes without a due date are not listed.
- FN-FILTER-06 Saving a note that the active filters would hide clears the filters, so the new note is always visible.
- FN-FILTER-07 With the period Day set to the current day and Due chosen, and nothing due, the list says "No notes due today."

## Goals

- FN-GOAL-01 A goal needs text, has at most 100 characters and belongs to one month.
- FN-GOAL-02 Goals can be added to a month that has not started yet.

## Analytics

- FN-STATS-01 Counting starts on the first day with a tick, and days before it, future days and rest days are left out.
- FN-STATS-02 A habit's result for a period is its days done divided by its target for the counted days, and is never above 100%.
- FN-STATS-03 A perfect day is a counted day on which every habit was done.
- FN-STATS-04 A week or month still in progress is compared with the same number of days of the one before.
- FN-STATS-05 With no ticks in the period before, no comparison is shown.
- FN-STATS-06 The next arrow is disabled at the current week or month, and the previous arrow at the first week or month with data.
- FN-STATS-07 The same habit is never named twice in The week in short or The month in short.

## Backup and export

- FN-DATA-01 Restoring a backup adds its items to the existing data, and where both have the same item the backup replaces it.
- FN-DATA-02 Restoring the same backup twice does not create duplicates.
- FN-DATA-03 The first line of the CSV export is Date,Type,Name,Status,Details,Category,Due.

## Assistant

- FN-AI-01 An empty message is not sent.
- FN-AI-02 Shift and Enter adds a new line in the message field, and Enter alone sends the message.
- FN-AI-03 The assistant cannot tick a future day or a habit that does not exist.
- FN-AI-04 If the AI service fails, the person's words are saved as a Journal note and the answer says "I saved your words in the journal so nothing is lost."

## Saving and connection

- FN-SAVE-01 Without a connection, a change is shown at once and the header shows a text beginning with "Offline," and ending with "saved on this device".
- FN-SAVE-02 When the connection returns, waiting changes are sent without any action, and the offline text disappears.
- FN-SAVE-03 Changes to different habits or days made on two devices are both kept.

## Server addresses

- FN-API-01 GET /api/health answers with status 200 and {"ok":true} without signing in.
- FN-API-02 Every other address under /api/ except /api/login answers with status 401 to a visitor who is not signed in.
- FN-API-03 POST /api/login with a wrong password answers with status 401 and does not set a cookie.
- FN-API-04 A signed-in request to an unknown address under /api/ answers with status 404.
