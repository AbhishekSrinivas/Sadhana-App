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

public abstract class BaseWidget extends AppWidgetProvider {
    static final String PREFS = "sadhana_widget";
    static final String ACTION_REFRESH = "com.abhishek.sadhana.WIDGET_REFRESH";

    abstract int layout();
    abstract void bind(Context ctx, RemoteViews v, JSONObject day);

    static BaseWidget[] all() {
        return new BaseWidget[] { new WidgetMinimal(), new WidgetTimeline(), new WidgetTiles(), new WidgetRahu(), new WidgetSmall(), new WidgetPaper() };
    }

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
        for (BaseWidget bw : all()) {
            int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, bw.getClass()));
            if (ids.length == 0) continue;
            RemoteViews rv = bw.build(ctx);
            for (int id : ids) mgr.updateAppWidget(id, rv);
        }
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
            Intent i = new Intent(ctx, WidgetTiles.class);
            i.setAction(ACTION_REFRESH);
            PendingIntent pi = PendingIntent.getBroadcast(ctx, 7, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.set(AlarmManager.RTC, c.getTimeInMillis(), pi);
        } catch (Exception e) { }
    }

    static String s(JSONObject o, String k) { return o == null ? "" : o.optString(k, "").trim(); }

    static JSONObject today(Context ctx) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONArray a = new JSONArray(sp.getString("days", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                if (today.equals(o.optString("d"))) return o;
            }
        } catch (Exception e) { }
        return null;
    }

    static String head(boolean longForm) {
        return new SimpleDateFormat(longForm ? "EEE, MMM d" : "MMM d", Locale.getDefault()).format(new Date()).toUpperCase(Locale.getDefault());
    }

    RemoteViews build(Context ctx) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), layout());
        Intent open = new Intent(ctx, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        v.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(ctx, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        try { bind(ctx, v, today(ctx)); } catch (Exception e) { }
        return v;
    }

    static void t(RemoteViews v, int id, String text) { v.setTextViewText(id, text); }
    static void empty(RemoteViews v, JSONObject day, int titleId, int subId) {
        if (day == null) { t(v, titleId, "Open Sadhana"); if (subId != 0) t(v, subId, "Tap to load today's timings"); }
    }
}
