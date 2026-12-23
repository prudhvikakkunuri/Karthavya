package app.habits.tracker;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.Toast;
import org.json.JSONObject;

/** Your site, full screen, with the phone's own voice typing behind its microphone. */
public class MainActivity extends Activity {
    private static final int SPEECH = 8;
    private WebView web;
    private boolean revealed = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        boolean night = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        applySystemBars(night);
        if (b == null) web.setAlpha(0f);
        else revealed = true;
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        CookieManager.getInstance().setAcceptCookie(true);
        web.addJavascriptInterface(new Voice(), "HabitAndroid");
        web.setWebViewClient(new WebViewClient() {
            // only your own site opens in here; every other link goes to the browser
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl(), home = Uri.parse(Api.site(MainActivity.this));
                if ("https".equals(u.getScheme()) && u.getHost() != null && u.getHost().equalsIgnoreCase(home.getHost())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (ActivityNotFoundException ignored) { /* nothing opens it */ }
                return true;
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (!revealed) { revealed = true; v.animate().alpha(1f).setDuration(260).start(); }
                CookieManager.getInstance().flush();
                Api.WORK.execute(() -> TodayWidget.refresh(getApplicationContext()));
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) new AlertDialog.Builder(MainActivity.this).setMessage("Could not open " + Api.site(MainActivity.this) + ". Check your connection or the address.")
                    .setPositiveButton("Try again", (d, w) -> web.loadUrl(Api.site(MainActivity.this) + "/")).setNegativeButton("Change address", (d, w) -> askSite()).show();
            }
        });
        if (Api.site(this).isEmpty()) askSite();
        else if (b == null || web.restoreState(b) == null) web.loadUrl(Api.site(this) + "/");
    }

    private void askSite() {
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        e.setHint("your-habits.vercel.app");
        e.setText(Api.site(this).replace("https://", ""));
        new AlertDialog.Builder(this).setTitle("Your site's address").setView(e).setCancelable(false).setPositiveButton("Open", (d, w) -> {
            String t = e.getText().toString().trim().replaceFirst("(?i)^https?://", "").replaceFirst("/.*$", "").toLowerCase(java.util.Locale.ROOT);
            if (!t.matches("[a-z0-9.-]+\\.[a-z]{2,}(:\\d+)?")) { Toast.makeText(this, "That does not look like a web address", Toast.LENGTH_LONG).show(); askSite(); return; }
            Api.prefs(this).edit().putString("site", "https://" + t).commit();
            web.loadUrl("https://" + t + "/");
        }).show();
    }

    private void applySystemBars(boolean dark) {
        int bg = dark ? 0xFF171326 : 0xFFCBB9FF;
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        if (web != null) web.setBackgroundColor(bg);
        View decor = getWindow().getDecorView();
        int flags = decor.getSystemUiVisibility();
        int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility(dark ? (flags & ~light) : (flags | light));
    }

    private final class Voice {
        @JavascriptInterface public void listen() {
            runOnUiThread(() -> { try { startActivityForResult(VoiceActivity.speech(), SPEECH); } catch (ActivityNotFoundException e) { heard(""); Toast.makeText(MainActivity.this, "This phone has no voice typing", Toast.LENGTH_LONG).show(); } });
        }
        @JavascriptInterface public void setDark(boolean dark) {
            runOnUiThread(() -> applySystemBars(dark));
        }
        @JavascriptInterface public void speak(String text) {
            runOnUiThread(() -> Tts.speak(MainActivity.this, text));
        }
        @JavascriptInterface public void stopSpeak() {
            runOnUiThread(Tts::stop);
        }
        @JavascriptInterface public boolean isReminderOn() {
            return ReminderReceiver.enabled(MainActivity.this);
        }
        @JavascriptInterface public void setReminder(boolean on) {
            runOnUiThread(() -> {
                if (on && Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 19);
                }
                ReminderReceiver.setEnabled(MainActivity.this, on);
            });
        }
    }
    private void heard(String t) { web.evaluateJavascript("window.onHabitVoice&&window.onHabitVoice(" + JSONObject.quote(t) + ")", null); }

    @Override protected void onActivityResult(int request, int result, Intent data) { if (request == SPEECH) heard(VoiceActivity.words(result, data)); }
    @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); web.saveState(b); }
    @Override protected void onPause() { super.onPause(); CookieManager.getInstance().flush(); Api.WORK.execute(() -> TodayWidget.refresh(getApplicationContext())); }
    @SuppressWarnings("deprecation") @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
    @Override protected void onDestroy() { Tts.shutdown(); web.destroy(); super.onDestroy(); }
}
