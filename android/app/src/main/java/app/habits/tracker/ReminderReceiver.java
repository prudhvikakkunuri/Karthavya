package app.habits.tracker;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;
import org.json.JSONException;
import org.json.JSONObject;

/** Optional daily 8:00 PM evening nudge if habits are still unticked and today is not a rest day. */
public class ReminderReceiver extends BroadcastReceiver {
    private static final String CH = "karthavya_daily";
    private static final String KEY = "daily_reminder";
    private static final int ID = 2027;

    static boolean enabled(Context c) { return Api.prefs(c).getBoolean(KEY, false); }

    static void setEnabled(Context c, boolean on) {
        Api.prefs(c).edit().putBoolean(KEY, on).commit();
        if (on) schedule(c);
        else cancel(c);
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 20);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_MONTH, 1);
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pending(c));
    }

    static void cancel(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pending(c));
    }

    private static PendingIntent pending(Context c) {
        return PendingIntent.getBroadcast(c, ID, new Intent(c, ReminderReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override public void onReceive(Context c, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            if (enabled(c)) schedule(c);
            return;
        }
        if (!enabled(c) || !Api.signedIn(c)) return;
        try {
            JSONObject s = new JSONObject(Api.prefs(c).getString("today", "{}"));
            if (!Api.today().equals(s.optString("day"))) return;
            if (s.optBoolean("rest", false)) return;
            int total = s.optInt("total"), done = s.optInt("done"), left = total - done;
            if (total <= 0 || left <= 0) return;

            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(new NotificationChannel(CH, "Daily reminders", NotificationManager.IMPORTANCE_DEFAULT));
            }
            PendingIntent open = PendingIntent.getActivity(c, ID, new Intent(c, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            String text = left == 1 ? "1 habit left for today." : left + " habits left for today.";
            Notification n = (Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CH) : new Notification.Builder(c))
                .setSmallIcon(R.drawable.ic_mic)
                .setContentTitle("Karthavya")
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build();
            nm.notify(ID, n);
        } catch (JSONException | SecurityException ignored) {}
    }
}
