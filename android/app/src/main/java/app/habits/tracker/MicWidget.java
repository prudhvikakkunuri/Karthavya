package app.habits.tracker;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;

/** A single microphone button. */
public class MicWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_mic);
        v.setOnClickPendingIntent(R.id.mic, TodayWidget.voice(c));
        m.updateAppWidget(ids, v);
    }
}
