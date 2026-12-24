# Karthavya: Features by Screen

What must be visible on each screen. Each line that starts with a dash is one requirement. Text in double quotes appears on the screen exactly as written. Step-by-step actions are in userstories.md, and rules and limits are in functionalities.md.

## Sign-in page (/login.html)

- FT-LOGIN-01 The sign-in page shows the heading "Karthavya", one Password field and a Sign in button.
- FT-LOGIN-02 The sign-in page has no user name or email field, because the app has one owner.

## Today screen, day card (/#today)

- FT-TODAY-01 The day card on the Today screen has the heading "Today" when the current date is open.
- FT-TODAY-02 The day card shows the day of the month as a large number, and the weekday and month below it.
- FT-TODAY-03 The day card shows a greeting that fits the time of day, followed by one encouraging sentence.
- FT-TODAY-04 The day card shows a face emoji that reflects how many of the day's habits are done.
- FT-TODAY-05 With no habits done, the caption under the face is "Ready when you are".
- FT-TODAY-06 With some habits done but no more than half, the caption under the face is "Good start".
- FT-TODAY-07 With more than half but not all habits done, the caption under the face is "Nearly there".
- FT-TODAY-08 With all habits done, the caption under the face is "What a day" and the progress text is "All done".
- FT-TODAY-09 On a rest day, the caption under the face is "Resting today" and the progress text is "Rest day — streaks are safe".
- FT-TODAY-10 The day card has a Previous day button, a Next day button and a Rest day button.

## Today screen, habits and reminders

- FT-TODAY-11 With no habits, the Today screen shows the heading "No habits yet" with an Add six basics button and an Add my own button.
- FT-TODAY-12 Each habit on the Today screen shows its name, how many days it was done this month out of its target, a tick box and an Edit button.
- FT-TODAY-13 An Add habit button is below the list of habits on the Today screen.
- FT-TODAY-14 The Today screen shows a section headed "Don't forget" when there is unfinished research or an unfinished plan that is undated or due within seven days.
- FT-TODAY-15 The Today screen shows a dot chart headed "All habits, day by day" with one square for every day from December 2026 to December 2027.
- FT-TODAY-16 Below a dot chart the text "Tap a square to see that day" is shown until a square is chosen.

## Habit form

- FT-HABIT-01 The form for a new habit has the heading "New habit", a Habit name field, a choice of 1 to 7 days a week and a choice of six colors.
- FT-HABIT-02 The form for an existing habit has the heading "Edit habit" and also has Move up, Move down and Remove buttons.

## Journal, new note (/#journal)

- FT-NOTE-01 The new note form offers five kinds of note: Learned, Research later, Plan, Idea and Journal.
- FT-NOTE-02 With Learned chosen, the empty note field shows the hint What did you learn today?
- FT-NOTE-03 With Research later chosen, the empty note field shows the hint What do you want to look into later?
- FT-NOTE-04 With Plan chosen, the empty note field shows the hint What are you planning?
- FT-NOTE-05 With Idea chosen, the empty note field shows the hint What is your idea?
- FT-NOTE-06 With Journal chosen, the empty note field shows the hint How was your day?
- FT-NOTE-07 The section "Bring it back to me" with date choices appears in the new note form only for the kinds Research later and Plan.
- FT-NOTE-08 The date choices for a note are No date, Tomorrow, In a week, This month, Next month and Pick a date.
- FT-NOTE-09 The new note form lets the person choose one category or None, and has a New category link.

## Journal, filters and list

- FT-FILTER-01 The Journal has a period filter with All, Day, Week and Month, and All is chosen at first.
- FT-FILTER-02 With Day, Week or Month chosen, the Journal also shows previous and next arrows, a button with the period, and a choice between Written and Due.
- FT-FILTER-03 The type filter offers All, Still to do, Learned, Research later, Plan, Idea and Journal, each with a count.
- FT-FILTER-04 The category filter is shown only when at least one category exists.
- FT-FILTER-05 The Clear filters link is shown only while a filter or a search is active.
- FT-LIST-01 With no notes at all, the Journal shows "Your notes will be listed here, newest first."
- FT-LIST-02 Each note shows its text, a label with its kind, a label with its category if it has one, and Edit and Delete buttons.
- FT-LIST-03 Only Plan and Research later notes have a tick box to mark them as done.

## Calendar

- FT-CAL-01 The Calendar has a switch with three views: Week, Month and Year.
- FT-CAL-02 The month view has the month and year as its heading, a row of 13 month tiles from December 2026 to December 2027, and previous and next arrows.
- FT-CAL-03 The month view shows four figures: Habits, Check-ins done, Planned and Completion.
- FT-CAL-04 The month view has the sections "Goals", "Share of habits done each day" and "Daily habits".
- FT-CAL-05 The month view of December 2026 shows "A warm-up month. It does not count toward your 2027 totals."
- FT-CAL-06 The month view of January 2027, opened before that month begins, shows "Ticking opens on 1 January. You can set goals now."
- FT-CAL-07 The week view shows seven day tiles from Sunday to Saturday and a table headed "This week's habits".
- FT-CAL-08 The year view has the heading "2027 at a glance" and the figures Check-ins done, Completion so far, Best month and Goals achieved.
- FT-CAL-09 With at least one habit, the year view shows the heading "Each habit, strongest first" and one dot chart for each habit.

## Analytics (/#stats)

- FT-STATS-01 With no habit ever ticked, Analytics shows "Nothing to measure yet".
- FT-STATS-02 Analytics has a period switch with Week, Month and All time, and Week is chosen at first.
- FT-STATS-03 The Week and Month reports show four figures: Completion, Perfect days, Habits a day and Notes written.
- FT-STATS-04 The Week report has the sections "Week by week", "Every habit, day by day", "The week in short" and "What you wrote down".
- FT-STATS-05 The Month report has the sections "Month by month", "Every habit against its target", "The month in short" and "What you wrote down".
- FT-STATS-06 The All time report has the section "Daily completion, 7-day average".
- FT-STATS-07 A week without any ticks shows "Nothing ticked this week", and a month without any ticks shows "Nothing ticked this month".
- FT-DATA-01 Analytics always ends with the section "Your data" with Copy backup, Download backup, Export CSV and Restore a backup buttons.

## Assistant

- FT-AI-01 On a wide screen, a button labelled Tell me is at the bottom right of every screen and opens the assistant.
- FT-AI-02 On a narrow screen, a round microphone button in the middle of the bottom navigation opens the assistant.
- FT-AI-03 An empty assistant window shows "Ask about your habits, log a day, or add a note."
- FT-AI-04 An empty assistant window offers four example questions: What's pending today?, Summarize my week, Summarize this month and What's ahead this week?
- FT-AI-05 The assistant window has a message field, a Send button, a Clear button and a Close button.
