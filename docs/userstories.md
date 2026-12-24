# Karthavya: User Stories and Acceptance Criteria

Each story has a short description and its acceptance criteria. Each line that starts with a dash is one criterion and one requirement. It holds the starting point, the action and the visible result, so it can be tested alone. Text in double quotes appears on the screen exactly as written.

## Recording plan for TestPilot

TestPilot builds a test from a recording, so record one flow per row. Every flow cleans up after itself, so the approved test can run again and again. Without the clean-up, a second run would untick a habit or create a second note with the same name. Start each flow by signing in with the saved secret.

| Flow | What to do in the recording | Clean-up before stopping | Stories covered |
| --- | --- | --- | --- |
| 1 Sign in | Open /, insert the secret, press Sign in, wait for Today | None | US-01 |
| 2 Wrong password | Open /, type a wrong password, press Sign in | None | US-01 |
| 3 Create a habit | Add habit, name it TP Stretch, choose 3 days, Save | Edit TP Stretch, Remove | US-02 |
| 4 Tick a habit | Add TP Stretch, tick it, reload the page | Untick it, then remove it | US-03 |
| 5 Rest day | Press Rest day | Press Resume day | US-04 |
| 6 Write a note | Journal, Learned, type TP learned note, Save note | Delete the note | US-05 |
| 7 Plan with a date | Journal, Plan, type TP plan, Tomorrow, Save note, open Today | Journal, delete the note | US-05, US-06 |
| 8 Categories | New category TP Work, save a note in it, filter by it | Delete the note, then the category | US-07 |
| 9 Find a note | Save TP find me, search for find, then for zzz, Clear filters | Delete the note | US-08 |
| 10 Monthly goal | Open /#jan, add TP goal, mark it done | Remove the goal | US-09 |
| 11 Calendar | Open Calendar, then Week, Month and Year | None | US-10 |
| 12 Analytics | Open Analytics, then Month and All time | None | US-11 |
| 13 Backup | Analytics, Restore a backup, type hello, press Restore | None | US-12 |
| 14 Assistant | Tell me, press What's pending today?, wait for the answer | Clear, then Close | US-13 |
| 15 Dark mode | Press the Dark mode switch, reload | Press it again | US-14 |

## US-01 Sign in

As the owner, I want to sign in with my password, so that nobody else can read my habits and notes.

- US-01.1 Given the sign-in page, when the correct password is entered and Sign in is pressed, then the app opens on the Today screen with the heading "Today".
- US-01.2 Given the sign-in page, when a wrong password is entered and Sign in is pressed, then the message "That password is not right." is shown and the person stays on /login.html.
- US-01.3 Given a signed-in person, when the page is reloaded, then the Today screen opens again without asking for the password.

## US-02 Manage my habits

As the owner, I want to add, change and remove habits, so that the list matches my life.

- US-02.1 Given no habits, when Add six basics is pressed, then these six habits are listed: "Wake up on time", "Drink enough water", "Read 10 pages", "Work out", "Plan tomorrow" and "Sleep on time".
- US-02.2 Given the Today screen, when Add habit is pressed, the name TP Stretch is entered, 3 days a week is chosen and Save is pressed, then the habit "TP Stretch" is listed and is not ticked.
- US-02.3 Given the habit TP Stretch, when Edit is pressed, the name is changed to TP Stretch longer and Save is pressed, then "TP Stretch longer" is listed instead of the old name.
- US-02.4 Given the habit TP Stretch, when Edit and then Remove are pressed, then the habit is no longer listed and a message ending in "onward. Earlier months keep it." is shown with an Undo button.
- US-02.5 Given a habit that was just removed, when Undo is pressed, then the habit is listed again.
- US-02.6 Given two habits, when the second is edited and Move up is pressed, then it is listed above the first.
- US-02.7 Given an open habit form with changes, when Cancel is pressed, then the form closes and nothing has changed.

## US-03 Tick habits every day

As the owner, I want to tick a habit with one press, so that logging my day takes seconds.

- US-03.1 Given a habit that is not ticked today, when the habit is pressed on the Today screen, then it is shown as ticked and its count for the month goes up by one.
- US-03.2 Given a habit that is ticked today, when the habit is pressed again, then it is shown as not ticked and its count for the month goes down by one.
- US-03.3 Given a habit that was ticked, when the page is reloaded, then the habit is still ticked.
- US-03.4 Given the Today screen, when Previous day is pressed, then the heading changes to "Yesterday" and the ticks of that day are shown.
- US-03.5 Given the Today screen, when Previous day is pressed twice, then the heading changes to "Catching up".
- US-03.6 Given all habits of the day are ticked, when the last one is ticked, then the progress text is "All done".

## US-04 Take a rest day

As the owner, I want to mark a day as a rest day, so that being ill or travelling does not break my streaks.

- US-04.1 Given the current day, when Rest day is pressed, then the progress text becomes "Rest day — streaks are safe" and the button becomes Resume day.
- US-04.2 Given a rest day, when Resume day is pressed, then the button becomes Rest day again and the normal progress text returns.

## US-05 Write in the journal

As the owner, I want to write down what I learned, my ideas and my plans, so that I do not forget them.

- US-05.1 Given the Journal, when Learned is chosen, TP learned note is typed and Save note is pressed, then the message "Note saved" is shown and "TP learned note" is in the list.
- US-05.2 Given a saved note, when Edit is pressed, the text is changed to TP changed note and Save is pressed, then "TP changed note" is in the list instead of the old text.
- US-05.3 Given a saved note, when Delete is pressed, then the note leaves the list and the message "Note deleted" is shown with an Undo button.
- US-05.4 Given a note that was just deleted, when Undo is pressed, then the note is in the list again.
- US-05.5 Given the kind Plan, when a note is saved with the date choice Tomorrow, then the note in the list is marked "For Tomorrow".
- US-05.6 Given an unfinished Plan or Research later note, when its tick box is pressed, then the message "Marked as done" is shown and its text is struck through.

## US-06 Be reminded of open plans

As the owner, I want open plans and research to come back to me, so that they are not forgotten.

- US-06.1 Given an unfinished plan due tomorrow, when the Today screen is opened, then the plan is listed under "Don't forget".
- US-06.2 Given a plan listed under Don't forget, when its tick box is pressed there, then it leaves that list and the message "Marked as done" is shown.

## US-07 Organise notes in my own categories

As the owner, I want to create my own categories, so that my notes are sorted my way.

- US-07.1 Given the new note form, when New category is pressed, the name TP Work is entered and Save is pressed, then the category "TP Work" exists and is chosen for the new note.
- US-07.2 Given notes with and without the category TP Work, when TP Work is pressed in the category filter, then only notes in that category are listed.
- US-07.3 Given the category filter is set to TP Work, when Edit this category and then Delete are pressed, then the message "Category deleted. Its notes are still here." is shown and the notes stay in the Journal.

## US-08 Find notes

As the owner, I want to filter and search my notes, so that I find an old one quickly.

- US-08.1 Given the note TP find me, when find is typed in the Search notes field, then "TP find me" is listed and notes without that word are not.
- US-08.2 Given a search that matches nothing, when the list is shown, then it says "No notes match these filters." with a Clear filters button.
- US-08.3 Given an active filter or search, when Clear filters is pressed, then all notes are listed and the period filter is back on All.
- US-08.4 Given open and finished notes, when Still to do is pressed in the type filter, then only unfinished Plan and Research later notes are listed.
- US-08.5 Given the period Month and the choice Due, when notes are listed, then only notes with a due date in that month are shown, the soonest first.
- US-08.6 Given an open period calendar, when the Escape key is pressed, then the calendar closes and the chosen period does not change.

## US-09 Set goals for a month

As the owner, I want goals for each month, so that I know what I am working towards.

- US-09.1 Given the month view of January 2027, when TP goal is typed in the New goal field and Add is pressed, then "TP goal" is listed under Goals.
- US-09.2 Given a goal, when the goal is pressed, then it is shown as done, and when it is pressed again it is shown as not done.
- US-09.3 Given a goal, when Remove is pressed, then the message "Goal removed" is shown and Undo brings the goal back.

## US-10 Look at my calendar

As the owner, I want week, month and year views, so that I can see how I am doing over time.

- US-10.1 Given any screen, when Calendar is pressed in the navigation, then the calendar opens in the view that was used last, or in the current month.
- US-10.2 Given the month view, when Year is pressed in the view switch, then the heading "2027 at a glance" is shown.
- US-10.3 Given the month view, when Week is pressed in the view switch, then the heading "This week's habits" is shown.
- US-10.4 Given the week view, when a past day tile is pressed, then the Today screen opens on that day.
- US-10.5 Given the month view, when the box of a habit on a past day is pressed, then that day is ticked for the habit.

## US-11 Review my progress

As the owner, I want weekly and monthly reports, so that I know which habits need care.

- US-11.1 Given at least one ticked habit in the period, when Month is pressed in Analytics, then the section "The month in short" is shown.
- US-11.2 Given at least one ticked habit in the past, when All time is pressed in Analytics, then the section "Daily completion, 7-day average" is shown.
- US-11.3 Given the Week report, when Write my weekly review is pressed, then the Journal opens with the kind Journal chosen and a text beginning with Week of already in the note field.
- US-11.4 Given the Week report, when a bar under Week by week is pressed, then the report of that week is shown.

## US-12 Keep my data safe

As the owner, I want backups and exports, so that my data is always mine.

- US-12.1 Given Analytics, when Download backup is pressed, then a file named habit-backup- followed by the date and .json is downloaded.
- US-12.2 Given Analytics, when Export CSV is pressed, then a file named karthavya-export- followed by the date and .csv is downloaded and the message "CSV exported" is shown.
- US-12.3 Given the Restore a backup window, when a valid backup is pasted and Restore is pressed, then a message beginning with "Backup restored:" is shown.
- US-12.4 Given the Restore a backup window, when hello is typed and Restore is pressed, then "That does not look like a backup from this tracker." is shown and no data changes.

## US-13 Ask the assistant

As the owner, I want to type or say what I did, so that the app updates itself.

- US-13.1 Given the assistant window, when a message is typed and Send or the Enter key is pressed, then the message appears in the conversation and an answer follows.
- US-13.2 Given an answer that changed data, when the answer is shown, then it lists each change and has an Undo button.
- US-13.3 Given an answer that changed data, when Undo is pressed in that answer, then "Undone." is shown and the changes are reversed.
- US-13.4 Given a conversation, when Clear is pressed, then the conversation is empty and "Ask about your habits, log a day, or add a note." is shown.

## US-14 Use light or dark mode

As the owner, I want to switch between light and dark, so that the app is comfortable at night.

- US-14.1 Given light mode, when the Dark mode switch is pressed and the page is reloaded, then the app is still in dark mode.
