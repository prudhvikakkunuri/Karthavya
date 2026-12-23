package app.habits.tracker;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Custom Karthavya claymorphic voice & quick-note popup opened by the home screen widgets. */
public class VoiceActivity extends Activity {
    private static final int REQ_AUDIO = 11;

    private SpeechRecognizer recognizer;
    private boolean listening = false, busy = false;
    private String baseText = "";
    private JSONArray undoList = null;

    private TextView status, result;
    private EditText input;
    private ImageButton mic;
    private Button send, close, undo;
    private View resultBox;
    private Animation pulse;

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
        setContentView(R.layout.voice_popup);

        findViewById(R.id.backdrop).setOnClickListener(v -> finish());
        status = findViewById(R.id.status);
        input = findViewById(R.id.input);
        mic = findViewById(R.id.mic);
        send = findViewById(R.id.send);
        close = findViewById(R.id.close);
        resultBox = findViewById(R.id.result_box);
        result = findViewById(R.id.result);
        undo = findViewById(R.id.undo);

        pulse = new AlphaAnimation(1f, 0.7f);
        pulse.setDuration(550);
        pulse.setRepeatMode(Animation.REVERSE);
        pulse.setRepeatCount(Animation.INFINITE);

        mic.setOnClickListener(v -> {
            if (busy) return;
            if (listening) stopListening(false);
            else ensureAudioAndListen();
        });
        send.setOnClickListener(v -> submit());
        close.setOnClickListener(v -> finish());
        undo.setOnClickListener(v -> {
            if (undoList != null && undoList.length() > 0) {
                runUndo(undoList);
                undoList = null;
                undo.setVisibility(View.GONE);
                result.setText("Undone.");
                status.setText("Reverted");
            }
        });

        ensureAudioAndListen();
    }

    private void ensureAudioAndListen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            setMicUi(false);
            status.setText("Voice recognition unavailable here — type your note below.");
            input.requestFocus();
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            setMicUi(false);
            status.setText("Allow microphone access to speak, or type below.");
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
            return;
        }
        startListening();
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQ_AUDIO && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening();
        } else {
            status.setText("Mic permission denied — you can still type your note below.");
            input.requestFocus();
        }
    }

    private void startListening() {
        try {
            if (recognizer != null) { recognizer.destroy(); recognizer = null; }
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) { status.setText("Listening\u2026 speak now"); }
                @Override public void onBeginningOfSpeech() { status.setText("Hearing you\u2026"); }
                @Override public void onRmsChanged(float rmsdB) {
                    if (!listening) return;
                    float s = 1f + Math.max(0f, Math.min(0.14f, (rmsdB + 2f) * 0.015f));
                    mic.setScaleX(s);
                    mic.setScaleY(s);
                }
                @Override public void onBufferReceived(byte[] buffer) {}
                @Override public void onEndOfSpeech() { status.setText("Finishing transcript\u2026"); }
                @Override public void onError(int error) {
                    setMicUi(false);
                    if (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                        status.setText("Didn\u2019t catch that — tap the mic to try again or type.");
                    } else if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                        status.setText("Allow microphone access to speak, or type below.");
                    } else {
                        status.setText("Tap the mic to retry, or type your note below.");
                    }
                }
                @Override public void onResults(Bundle results) {
                    String text = pick(results);
                    setMicUi(false);
                    if (!text.isEmpty()) {
                        String combined = baseText.isEmpty() ? text : baseText + " " + text;
                        input.setText(combined);
                        input.setSelection(combined.length());
                        submit();
                    } else {
                        status.setText("Tap the mic to speak, or type below.");
                    }
                }
                @Override public void onPartialResults(Bundle partialResults) {
                    String text = pick(partialResults);
                    if (!text.isEmpty()) {
                        String combined = baseText.isEmpty() ? text : baseText + " " + text;
                        input.setText(combined);
                        input.setSelection(combined.length());
                    }
                }
                @Override public void onEvent(int eventType, Bundle params) {}
            });

            baseText = input.getText().toString().trim();
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
            setMicUi(true);
            status.setText("Listening\u2026 speak now");
            recognizer.startListening(intent);
        } catch (RuntimeException e) {
            setMicUi(false);
            status.setText("Could not start mic — type your note below.");
        }
    }

    private void stopListening(boolean cancel) {
        if (recognizer != null) {
            try { if (cancel) recognizer.cancel(); else recognizer.stopListening(); } catch (RuntimeException ignored) {}
        }
        setMicUi(false);
    }

    private void setMicUi(boolean on) {
        listening = on;
        mic.setBackgroundResource(on ? R.drawable.mic_bg_on : R.drawable.mic_bg);
        mic.setScaleX(1f);
        mic.setScaleY(1f);
        if (on) mic.startAnimation(pulse);
        else mic.clearAnimation();
    }

    private String pick(Bundle b) {
        ArrayList<String> l = b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
        return l == null || l.isEmpty() || l.get(0) == null ? "" : l.get(0).trim();
    }

    private void submit() {
        if (busy) return;
        stopListening(true);
        String said = input.getText().toString().trim();
        if (said.isEmpty()) { status.setText("Say or type something first."); return; }

        busy = true;
        send.setEnabled(false);
        mic.setEnabled(false);
        status.setText("Working on it\u2026");
        resultBox.setVisibility(View.VISIBLE);
        result.setText("\u201C" + said + "\u201D");
        undo.setVisibility(View.GONE);
        undoList = null;

        final android.content.Context app = getApplicationContext();
        Api.WORK.execute(() -> {
            String msg; JSONArray u = null; boolean ok = false;
            try {
                String key = Api.keep(app, "agent", Api.ask(said));
                try {
                    JSONObject r = Api.send(app, key);
                    StringBuilder t = new StringBuilder(r.optString("reply", "Saved."));
                    JSONArray did = r.optJSONArray("did");
                    if (did != null) for (int i = 0; i < did.length(); i++) t.append(i == 0 ? "\n\n" : "\n").append("\u2022 ").append(did.optString(i));
                    msg = t.toString();
                    u = r.optJSONArray("undo");
                    ok = true;
                } catch (Api.Refused e) {
                    msg = e.getMessage() + (e.status == 400 || e.status == 413 ? "" : "\n\nYour words are saved on this phone and will be sent later.");
                } catch (IOException e) {
                    msg = "No connection. Your words are saved on this phone and will be sent when you are back online.";
                }
            } catch (JSONException e) {
                msg = "Something went wrong. Please try again.";
            }
            final String m = msg; final String speakMsg = replyOnly(msg); final JSONArray fu = u; final boolean cleared = ok;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                busy = false;
                send.setEnabled(true);
                mic.setEnabled(true);
                if (cleared) input.setText("");
                status.setText(cleared ? "Saved" : "Check message below");
                result.setText(m);
                resultBox.setVisibility(View.VISIBLE);
                undoList = fu;
                undo.setVisibility(fu != null && fu.length() > 0 ? View.VISIBLE : View.GONE);
                close.setText("Done");
                Tts.speak(VoiceActivity.this, speakMsg);
            });
            TodayWidget.refresh(app);
        });
    }

    private void runUndo(JSONArray list) {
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

    private static String replyOnly(String full) {
        int i = full.indexOf("\n\n");
        return i > 0 ? full.substring(0, i) : full;
    }

    @Override protected void onDestroy() {
        Tts.stop();
        stopListening(true);
        if (recognizer != null) { try { recognizer.destroy(); } catch (RuntimeException ignored) {} recognizer = null; }
        super.onDestroy();
    }
}
