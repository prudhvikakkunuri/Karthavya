package app.habits.tracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.CookieManager;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Talks to your site with the sign-in the app already has, and keeps anything unsent on the phone. */
final class Api {
    static final ExecutorService WORK = Executors.newSingleThreadExecutor();

    static final class Refused extends IOException {
        final int status;
        Refused(int status, String message) { super(message); this.status = status; }
    }

    private Api() {}

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("habits", Context.MODE_PRIVATE); }
    private static SharedPreferences queue(Context c) { return c.getSharedPreferences("unsent", Context.MODE_PRIVATE); }
    static String site(Context c) { return prefs(c).getString("site", ""); }
    static boolean signedIn(Context c) {
        String s = site(c);
        if (s.isEmpty()) return false;
        String cookie = CookieManager.getInstance().getCookie(s);
        return cookie != null && cookie.contains("habit=");
    }
    static String today() { return LocalDate.now().toString(); }

    static JSONObject call(Context c, String path, JSONObject body) throws IOException, JSONException {
        String site = site(c);
        if (site.isEmpty()) throw new Refused(401, "Open the app and sign in first.");
        HttpURLConnection h = (HttpURLConnection) new URL(site + "/api/" + path).openConnection();
        try {
            h.setConnectTimeout(12000);
            h.setReadTimeout(60000);
            h.setInstanceFollowRedirects(false);
            String cookie = CookieManager.getInstance().getCookie(site);
            if (cookie != null) h.setRequestProperty("Cookie", cookie);
            if (body != null) {
                h.setRequestMethod("POST");
                h.setDoOutput(true);
                h.setRequestProperty("Content-Type", "application/json");
                h.getOutputStream().write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            int status = h.getResponseCode();
            InputStream in = status < 400 ? h.getInputStream() : h.getErrorStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            if (in != null) { byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) out.write(b, 0, n); }
            String text = new String(out.toByteArray(), StandardCharsets.UTF_8);
            if (status != 200) {
                String m = "The site had a problem.";
                try { m = new JSONObject(text).optString("error", m); } catch (JSONException ignored) { /* not JSON */ }
                throw new Refused(status, m);
            }
            return new JSONObject(text);
        } finally { h.disconnect(); }
    }

    /** Saves to the phone first. It only leaves the phone once the site has confirmed it. */
    static String keep(Context c, String path, JSONObject body) throws JSONException {
        String key = String.format("%015d-%s", System.currentTimeMillis(), UUID.randomUUID());
        queue(c).edit().putString(key, new JSONObject().put("path", path).put("body", body).toString()).commit();
        return key;
    }
    static JSONObject send(Context c, String key) throws IOException, JSONException {
        String s = queue(c).getString(key, null);
        if (s == null) return new JSONObject();
        JSONObject o = new JSONObject(s);
        try {
            JSONObject r = call(c, o.getString("path"), o.getJSONObject("body"));
            queue(c).edit().remove(key).commit();
            return r;
        } catch (Refused e) {
            // the site says this one can never work: drop it so it does not block the rest
            if (e.status == 400 || e.status == 413) queue(c).edit().remove(key).commit();
            throw e;
        }
    }
    static void sendAll(Context c) throws IOException, JSONException {
        for (Map.Entry<String, ?> e : new TreeMap<>(queue(c).getAll()).entrySet()) send(c, e.getKey());
    }
    static int waiting(Context c) { return queue(c).getAll().size(); }

    static JSONObject ask(String text) throws JSONException {
        return new JSONObject().put("rid", "w" + UUID.randomUUID()).put("text", text).put("today", today());
    }
    static JSONObject tick(String habit, String day, boolean on) throws JSONException {
        JSONObject days = new JSONObject().put(String.valueOf(LocalDate.parse(day).getDayOfMonth()), on);
        JSONObject patch = new JSONObject().put("ticks", new JSONObject().put(habit, days));
        JSONObject op = new JSONObject().put("op", "w" + UUID.randomUUID()).put("id", "m-" + day.substring(0, 7)).put("patch", patch);
        return new JSONObject().put("ops", new JSONArray().put(op));
    }
}
