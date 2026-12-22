# 2027 habit tracker

Habits, a journal with your own categories, analytics and an AI assistant. One site for Mac, Windows and phones, plus an Android app with home screen widgets.

## 1. Put the code on GitHub

1. Create a new **private** repository on github.com.
2. Upload everything in this folder, including the hidden `.github` folder. (On a Mac, press Cmd+Shift+. in Finder to show hidden files.)

Keep the repository private: it holds the key that signs your Android app.

## 2. Deploy on Vercel

1. On vercel.com choose **Add New > Project** and import the repository. Leave the build settings as they are.
2. In the project, open **Storage** and create a **Neon** Postgres database in the Singapore region. Connect it to the project. This adds `DATABASE_URL` for you.
3. Open **Settings > Environment Variables** and add:

| Name | Value |
| --- | --- |
| `APP_PASSWORD` | A password you make up, 8 characters or more. You sign in with it. |
| `AI_API_KEY` | Your Groq key (starts `gsk_`) or xAI Grok key (starts `xai-`). |
| `AI_MODEL` | Optional. Leave it out to use the built-in choice. |

4. Open **Deployments** and redeploy, so the new settings apply.
5. Open your site and sign in. `/api/health` should answer `{"ok":true}`.

Never put the key or password in the code or in a chat. They belong only in these settings.

**Render instead:** New > Blueprint, pick the repository, and fill in the same values. `DATABASE_URL` can come from Neon or any Postgres.
**Netlify instead:** import the repository and add the same values under environment variables.

## 3. Bring your data over

In the Claude version, open **Analytics > Your data > Copy backup**. On your new site, open **Analytics > Your data > Restore a backup** and paste it.

After that, use only the new site. The two do not sync with each other.

## 4. Install it

- **Windows:** open the site in Edge or Chrome and click the install icon in the address bar. Right-click the taskbar icon for **Speak a note**.
- **Mac:** in Chrome, click the install icon; in Safari, choose **File > Add to Dock**.
- **iPhone:** in Safari, **Share > Add to Home Screen**. (The voice widgets are Android only.)

## 5. Android app and widgets

1. On GitHub open **Actions > Build Android app > Run workflow**.
2. When it finishes, open the run and download **habit-tracker-android**. Unzip it to get the APK.
3. Send the APK to your phone, open it, and allow installing from that source.
4. Open **Habits**, type your site's address (for example `my-habits.vercel.app`) and sign in once.
5. Long-press the home screen > **Widgets** > **Habits**, and add either:
   - **Today's habits and voice:** progress, up to six habits you can tick, and a microphone.
   - **Voice button:** just the microphone.

Tap the microphone and talk, for example: "I worked out and read ten pages. Remind me to research index funds next week."

## How your data is kept safe

- Every change is saved on the device first, then sent to your database. Offline changes are sent when you reconnect.
- Resending a change never applies it twice, and two devices changing different things never overwrite each other.
- The `ops` table keeps every change ever made, so older values can be recovered.
- Words you give the assistant are stored before the AI sees them. If the AI fails, they go into the journal.
- Free database plans have limits and can change. Use **Download backup** on the Analytics page about once a month.

## Running and testing it yourself

```
npm install
DATABASE_URL=postgres://... APP_PASSWORD=... AI_API_KEY=... npm start
TEST_DATABASE_URL=postgres://...an-empty-database npm test
```
