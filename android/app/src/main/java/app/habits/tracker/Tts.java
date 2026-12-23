package app.habits.tracker;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import java.util.Locale;
import java.util.Set;

/** Shared device Text-to-Speech helper preferring a clear male voice. */
final class Tts {
    private static TextToSpeech tts;
    private static boolean ready = false;
    private static String pending = null;

    private Tts() {}

    static void speak(Context c, String text) {
        if (text == null || text.trim().isEmpty()) return;
        final String clean = text.trim();
        if (tts == null) {
            pending = clean;
            tts = new TextToSpeech(c.getApplicationContext(), status -> {
                if (status != TextToSpeech.SUCCESS) return;
                ready = true;
                pickMaleVoice();
                tts.setPitch(0.92f);
                tts.setSpeechRate(1.0f);
                if (pending != null) {
                    String p = pending;
                    pending = null;
                    tts.speak(p, TextToSpeech.QUEUE_FLUSH, null, "karthavya-reply");
                }
            });
            return;
        }
        if (!ready) { pending = clean; return; }
        tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "karthavya-reply");
    }

    static void stop() {
        pending = null;
        if (tts != null && ready) tts.stop();
    }

    static void shutdown() {
        pending = null;
        ready = false;
        if (tts != null) {
            try { tts.stop(); tts.shutdown(); } catch (RuntimeException ignored) {}
            tts = null;
        }
    }

    private static void pickMaleVoice() {
        if (tts == null) return;
        Locale def = Locale.getDefault();
        tts.setLanguage(def);
        try {
            Set<Voice> voices = tts.getVoices();
            if (voices == null) return;
            Voice best = null;
            int bestScore = -1;
            String[] maleHints = {"male", "iom", "tpd", "gbd", "rjs", "end", "ene", "sfg", "iol", "david", "daniel", "mark", "alex", "guy", "ryan", "rishi", "george"};
            for (Voice v : voices) {
                if (v.isNetworkConnectionRequired()) continue;
                String lang = v.getLocale() == null ? "" : v.getLocale().getLanguage();
                if (!lang.equalsIgnoreCase(def.getLanguage()) && !lang.equalsIgnoreCase("en")) continue;
                String name = v.getName() == null ? "" : v.getName().toLowerCase(Locale.ROOT);
                if (name.contains("female")) continue;
                int score = lang.equalsIgnoreCase(def.getLanguage()) ? 2 : 1;
                if (v.getLocale() != null && v.getLocale().getCountry().equalsIgnoreCase(def.getCountry())) score += 2;
                for (String h : maleHints) if (name.contains(h)) { score += 5; break; }
                if (score > bestScore) { bestScore = score; best = v; }
            }
            if (best != null) tts.setVoice(best);
        } catch (RuntimeException ignored) {}
    }
}
