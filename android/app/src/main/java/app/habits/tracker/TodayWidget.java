package app.habits.tracker;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.RemoteViews;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Today's progress, habits you can tick, and a microphone. */
public class TodayWidget extends AppWidgetProvider {
    private static final String TICK = "app.habits.tracker.TICK", REFRESH = "app.habits.tracker.REFRESH";
    private static final int[] ROWS = {R.id.h0, R.id.h1, R.id.h2, R.id.h3, R.id.h4, R.id.h5};

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { work(c, null); }

    @Override public void onReceive(Context c, Intent i) {
        if (TICK.equals(i.getAction())) work(c, i);
        else if (REFRESH.equals(i.getAction())) work(c, null);
        else super.onReceive(c, i);
    }

    private void work(Context context, Intent tick) {
        Context c = context.getApplicationContext();
        PendingResult done = goAsync();
        Api.WORK.execute(() -> {
            try {
                if (tick != null) {
                    String id = tick.getStringExtra("id"), day = tick.getStringExtra("day");
                    boolean on = tick.getBooleanExtra("on", true);
                    if (id != null && day != null) { Api.keep(c, "patch", Api.tick(id, day, on)); mark(c, id, day, on); draw(c, null); }
                }
                refresh(c);
            } catch (JSONException e) { draw(c, "Could not read your habits"); }
            finally { done.finish(); }
        });
    }

    /** Sends anything waiting, then loads today again. Call off the main thread. */
    static void refresh(Context c) {
        try {
            Api.sendAll(c);
            JSONObject s = Api.call(c, "widget?d=" + Api.today(), null);
            Api.prefs(c).edit().putString("today", s.toString()).commit();
            draw(c, null);
        } catch (Api.Refused e) { draw(c, e.status == 401 ? "Open the app and sign in" : e.getMessage()); }
        catch (IOException e) { int n = Api.waiting(c); draw(c, n > 0 ? "Offline, " + n + " saved on this phone" : "Offline"); }
        catch (JSONException e) { draw(c, "Could not read your habits"); }
    }

    private static JSONObject cached(Context c) {
        try {
            JSONObject s = new JSONObject(Api.prefs(c).getString("today", "{}"));
            if (Api.today().equals(s.optString("day"))) return s;
            JSONArray h = s.optJSONArray("habits");                 // a new day: same habits, nothing ticked yet
            if (h != null) for (int i = 0; i < h.length(); i++) h.getJSONObject(i).put("on", false);
            return s.put("day", Api.today()).put("done", 0);
        } catch (JSONException e) { return new JSONObject(); }
    }
    private static void mark(Context c, String id, String day, boolean on) throws JSONException {
        JSONObject s = cached(c);
        JSONArray h = s.optJSONArray("habits");
        if (h == null || !day.equals(s.optString("day"))) return;
        int n = 0;
        for (int i = 0; i < h.length(); i++) { JSONObject x = h.getJSONObject(i); if (id.equals(x.optString("id"))) x.put("on", on); if (x.optBoolean("on")) n++; }
        Api.prefs(c).edit().putString("today", s.put("done", n).toString()).commit();
    }

    static void draw(Context c, String problem) {
        JSONObject s = cached(c);
        String day = Api.today();
        int total = s.optInt("total"), done = s.optInt("done"), streak = s.optInt("streak");
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_today);
        v.setTextViewText(R.id.title, total == 0 ? "Karthavya" : done >= total ? "All " + total + " done" : done + " of " + total + " done");
        v.setProgressBar(R.id.prog, 100, total == 0 ? 0 : Math.min(100, Math.round(done * 100f / total)), false);
        JSONArray rem = s.optJSONArray("remember");
        JSONObject first = rem == null ? null : rem.optJSONObject(0);
        v.setTextViewText(R.id.sub, problem != null ? problem : s.optBoolean("rest", false) ? "Rest day \u2014 streaks are safe" : first != null ? "Don't forget: " + first.optString("text") : !s.optString("quote").isEmpty() ? s.optString("quote") : streak > 1 ? streak + " day streak" : "Tap the mic to add anything");
        JSONArray h = s.optJSONArray("habits");
        for (int i = 0; i < ROWS.length; i++) {
            JSONObject x = h == null ? null : h.optJSONObject(i);
            if (x == null) { v.setViewVisibility(ROWS[i], View.GONE); continue; }
            boolean on = x.optBoolean("on");
            v.setViewVisibility(ROWS[i], View.VISIBLE);
            v.setTextViewText(ROWS[i], x.optString("name"));
            v.setContentDescription(ROWS[i], x.optString("name") + (on ? ", done" : ", not done"));
            v.setTextViewCompoundDrawablesRelative(ROWS[i], on ? R.drawable.box_on : R.drawable.box_off, 0, 0, 0);
            Intent t = new Intent(c, TodayWidget.class).setAction(TICK).setData(Uri.fromParts("habit", x.optString("id"), null))
                .putExtra("id", x.optString("id")).putExtra("day", day).putExtra("on", !on);
            v.setOnClickPendingIntent(ROWS[i], PendingIntent.getBroadcast(c, 0, t, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        v.setOnClickPendingIntent(R.id.mic, voice(c));
        v.setOnClickPendingIntent(R.id.refresh, PendingIntent.getBroadcast(c, 1, new Intent(c, TodayWidget.class).setAction(REFRESH), PendingIntent.FLAG_IMMUTABLE));
        v.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(c, 2, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c, TodayWidget.class), v);
    }
    static PendingIntent voice(Context c) {
        return PendingIntent.getActivity(c, 3, new Intent(c, VoiceActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK), PendingIntent.FLAG_IMMUTABLE);
    }
}
