package com.abhishek.sadhana;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class SadhanaWidget extends AppWidgetProvider {
    static final String PREFS = "sadhana_widget";
    static final String ACTION_REFRESH = "com.abhishek.sadhana.WIDGET_REFRESH";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(ctx));
        scheduleMidnight(ctx);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String a = intent.getAction();
        if (ACTION_REFRESH.equals(a) || Intent.ACTION_DATE_CHANGED.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(a) || Intent.ACTION_BOOT_COMPLETED.equals(a)) {
            updateAll(ctx);
        }
    }

    @Override
    public void onEnabled(Context ctx) { scheduleMidnight(ctx); }

    static void updateAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, SadhanaWidget.class));
        for (int id : ids) mgr.updateAppWidget(id, build(ctx));
        scheduleMidnight(ctx);
    }

    static void scheduleMidnight(Context ctx) {
        try {
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_YEAR, 1);
            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 1);
            c.set(Calendar.SECOND, 0);
            Intent i = new Intent(ctx, SadhanaWidget.class);
            i.setAction(ACTION_REFRESH);
            PendingIntent pi = PendingIntent.getBroadcast(ctx, 7, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.set(AlarmManager.RTC, c.getTimeInMillis(), pi);
        } catch (Exception e) { }
    }

    static String s(JSONObject o, String k) { return o.optString(k, "").trim(); }

    static RemoteViews build(Context ctx) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_sadhana);
        Intent open = new Intent(ctx, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        v.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(ctx, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String head = new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(new Date()).toUpperCase(Locale.getDefault());
        JSONObject day = null;
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray a = new JSONArray(sp.getString("days", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                if (today.equals(o.optString("d"))) { day = o; break; }
            }
        } catch (Exception e) { }
        v.setTextViewText(R.id.w_date, head);
        if (day == null) {
            v.setTextViewText(R.id.w_fest, "");
            v.setTextViewText(R.id.w_title, "Open Sadhana");
            v.setTextViewText(R.id.w_sub, "Tap to load today's tithi and timings");
            v.setTextViewText(R.id.w_v1, "-");
            v.setTextViewText(R.id.w_v2, "-");
            v.setTextViewText(R.id.w_v3, "-");
            v.setTextViewText(R.id.w_v4, "-");
            v.setTextViewText(R.id.w_mantra, "");
            return v;
        }
        v.setTextViewText(R.id.w_fest, s(day, "fest"));
        v.setTextViewText(R.id.w_title, s(day, "tithi"));
        v.setTextViewText(R.id.w_sub, s(day, "nak") + " nakshatra");
        v.setTextViewText(R.id.w_v1, s(day, "sr"));
        v.setTextViewText(R.id.w_v2, s(day, "rahu"));
        v.setTextViewText(R.id.w_v3, s(day, "abh"));
        v.setTextViewText(R.id.w_v4, s(day, "brm"));
        String m = s(day, "m");
        v.setTextViewText(R.id.w_mantra, m.isEmpty() ? "" : "Today's mantra: " + m);
        return v;
    }
}
