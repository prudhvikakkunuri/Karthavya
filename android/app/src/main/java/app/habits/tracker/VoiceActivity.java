package app.habits.tracker;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Opened by the widget microphone: listens, sends your words to the assistant, shows what it did. */
public class VoiceActivity extends Activity {
    private static final int SPEECH = 7;
    private AlertDialog box;

    static Intent speech() {
        return new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            .putExtra(RecognizerIntent.EXTRA_PROMPT, "What should I note?");
    }
    static String words(int result, Intent data) {
        ArrayList<String> l = result == RESULT_OK && data != null ? data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS) : null;
        return l == null || l.isEmpty() || l.get(0) == null ? "" : l.get(0).trim();
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!Api.signedIn(this)) { startActivity(new Intent(this, MainActivity.class)); finish(); return; }
        if (b != null) return;                                      // recreated while the speech screen is open
        try { startActivityForResult(speech(), SPEECH); }
        catch (ActivityNotFoundException e) { show("This phone has no voice typing. Install or turn on the Google app, then try again.", null); }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        String said = words(result, data);
        if (said.isEmpty()) { finish(); return; }
        box = new AlertDialog.Builder(this).setMessage("\u201C" + said + "\u201D\n\nWorking on it\u2026").setOnCancelListener(d -> finish()).show();
        final android.content.Context app = getApplicationContext();
        Api.WORK.execute(() -> {
            String msg; JSONArray undo = null;
            try {
                String key = Api.keep(app, "agent", Api.ask(said));  // on the phone before anything can go wrong
                try {
                    JSONObject r = Api.send(app, key);
                    StringBuilder t = new StringBuilder(r.optString("reply", "Saved."));
                    JSONArray did = r.optJSONArray("did");
                    if (did != null) for (int i = 0; i < did.length(); i++) t.append(i == 0 ? "\n\n" : "\n").append("\u2022 ").append(did.optString(i));
                    msg = t.toString(); undo = r.optJSONArray("undo");
                } catch (Api.Refused e) { msg = e.getMessage() + (e.status == 400 || e.status == 413 ? "" : "\n\nYour words are saved on this phone and will be sent later."); }
                catch (IOException e) { msg = "No connection. Your words are saved on this phone and will be sent when you are back online."; }
            } catch (JSONException e) { msg = "Something went wrong. Please say it again."; }
            final String m = msg; final JSONArray u = undo;
            runOnUiThread(() -> { if (!isFinishing() && !isDestroyed()) show(m, u); });
            TodayWidget.refresh(app);
        });
    }

    private void show(String message, JSONArray undo) {
        if (box != null) box.dismiss();
        AlertDialog.Builder a = new AlertDialog.Builder(this).setMessage(message).setPositiveButton("Done", (d, w) -> finish()).setOnCancelListener(d -> finish());
        if (undo != null && undo.length() > 0) a.setNegativeButton("Undo", (d, w) -> { undo(undo); finish(); });
        box = a.show();
    }
    private void undo(JSONArray list) {
        final android.content.Context app = getApplicationContext();
        Api.WORK.execute(() -> {
            try {
                JSONArray ops = new JSONArray();
                for (int i = 0; i < list.length(); i++) ops.put(list.getJSONObject(i).put("op", "u" + java.util.UUID.randomUUID()));
                Api.keep(app, "patch", new JSONObject().put("ops", ops));
            } catch (JSONException ignored) { return; }
            TodayWidget.refresh(app);
        });
    }
    @Override protected void onDestroy() { if (box != null) box.dismiss(); super.onDestroy(); }
}
