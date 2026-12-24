# Karthavya: Product Requirements

Karthavya ("Your daily duty, done gently") is a private habit tracker and journal for one person. It covers December 2026 (a warm-up month) and all of 2027. It runs in a browser and can be installed on a computer or phone. There is also an Android app with home screen widgets, which is outside the scope of these web tests.

This file gives the overview and the rules that apply everywhere. The other files go deeper:

| File | What it answers | ID prefix |
| --- | --- | --- |
| prd.md | What is the product, and what must be true on every screen? | PRD |
| features.md | What must be visible on each screen? | FT |
| userstories.md | What can the person do, step by step, and what is the result? | US |
| functionalities.md | What are the exact rules, limits, calculations and error messages? | FN |

## How to read these files

Every line that starts with a dash is one requirement that can be tested alone. Each has a permanent ID, such as FN-TICK-02. IDs are never reused or renumbered.

Text in double quotes is shown on the screen exactly as written, and seeing it proves the requirement. Buttons and fields are named without quotes, for example the Save note button. Headings, tables and paragraphs like this one are background for people and are not requirements.

## Goals

| Goal | How we know it works |
| --- | --- |
| Make daily habits quick to log | A habit is ticked with one press from the first screen |
| Show progress honestly | Every percentage follows the formulas in functionalities.md |
| Remember ideas and plans | Open research and plans come back on the Today screen |
| Never lose what was entered | Changes survive reloads, lost connections and other devices |

## Out of scope for these tests

Other user accounts, sharing, payments, the Android app and its widgets, phone notifications, spoken replies, and the wording of AI answers.

## Screens and addresses

The app is one page. The part after the hash selects the screen.

| Screen | Address | Main heading |
| --- | --- | --- |
| Sign in | /login.html | Karthavya |
| Today | / or /#today | Today |
| Journal | /#journal | Journal |
| Analytics | /#stats | Analytics |
| Calendar, week | /#week | This week's habits |
| Calendar, month | /#dec-2026, /#jan, /#feb ... /#dec | The month and year, such as January 2027 |
| Calendar, year | /#year | 2027 at a glance |

## Test environment

| Item | Value |
| --- | --- |
| Where to test | A separate copy of the app with its own empty database. Never the copy that holds real data, because tests add and delete records. |
| Account | There is one password and no user name. In TestPilot, save it as a secret named karthavya.password. |
| Browser clock | TestPilot runs in UTC. The app uses the browser's own date, so Today can differ from India time. |
| Dates that work | 1 December 2026 to 31 December 2027 |
| Test records | Start every name with TP, such as TP Stretch, so test records are easy to find and remove. |
| Wrong passwords | Ten wrong passwords in 15 minutes block all sign-ins. Run the wrong-password test at most a few times in a row. |

## Values that change between runs

Do not check these for exact text: the date and weekday, the greeting, the daily encouraging line, streaks, percentages, counts, download file dates and AI replies. Check the fixed text next to them instead.

## Requirements for the whole product

- PRD-01 A visitor who is not signed in and opens any screen of the app is sent to the sign-in page at /login.html.
- PRD-02 A person who has signed in stays signed in after the page is reloaded.
- PRD-03 The browser tab title is "Karthavya" on every screen after signing in.
- PRD-04 The page header shows the name "Karthavya" and the line "Your daily duty, done gently" on every screen after signing in.
- PRD-05 The main navigation always has exactly four links, in this order: Today, Journal, Analytics, Calendar.
- PRD-06 The link of the open screen is marked as current in the main navigation, and Calendar is marked for the week, month and year views.
- PRD-07 A habit, tick, goal, note or category that was saved is still there after the page is reloaded.
- PRD-08 Pressing the browser's Back button returns to the screen that was open before.
- PRD-09 An address with an unknown part after the hash, such as /#nonsense, opens the Today screen.
- PRD-10 Text typed by the person is always shown as plain text, so a note containing HTML tags shows the tags and does not run or format them.
- PRD-11 Every action that removes something shows a message with an Undo button, and pressing Undo brings the item back.
- PRD-12 A change made without an internet connection is kept on the device and sent by itself when the connection returns.
- PRD-13 At a width of 390 pixels no screen scrolls sideways as a whole, and the navigation is a bar at the bottom of the screen.
- PRD-14 The Dark mode switch changes the whole app between light and dark, and the choice is kept after a reload.
- PRD-15 The password is never shown as readable text on the sign-in page.
