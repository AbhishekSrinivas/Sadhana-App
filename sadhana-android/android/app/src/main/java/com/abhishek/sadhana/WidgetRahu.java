package com.abhishek.sadhana;

import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONObject;


public class WidgetRahu extends BaseWidget {
    @Override int layout() { return R.layout.widget_rahu; }

    @Override
    void bind(Context ctx, RemoteViews v, JSONObject day) {
        if (day == null) { t(v, R.id.w_title, "Open Sadhana"); t(v, R.id.w_sub, "Tap to load today's timings"); t(v, R.id.w_v1, ""); t(v, R.id.w_v2, ""); return; }
        t(v, R.id.w_title, s(day, "rahu"));
        t(v, R.id.w_v1, s(day, "tithi") + "  \u00B7  " + s(day, "nak"));
        t(v, R.id.w_v2, "Sunrise " + s(day, "sr"));
        int a = day.optInt("rm0", -1), b = day.optInt("rm1", -1);
        if (a >= 0 && b > a) {
            java.util.Calendar c = java.util.Calendar.getInstance();
            int n = c.get(java.util.Calendar.HOUR_OF_DAY) * 60 + c.get(java.util.Calendar.MINUTE);
            String note;
            if (n >= a && n < b) { int d = b - n; note = "Active now, ends in " + (d >= 60 ? (d / 60) + "h " : "") + (d % 60) + "m"; v.setTextColor(R.id.w_note, 0xFFF08A86); }
            else if (n < a) { int d = a - n; note = "Starts in " + (d >= 60 ? (d / 60) + "h " : "") + (d % 60) + "m"; v.setTextColor(R.id.w_note, 0xFF9FA9C4); }
            else { note = "Over for today"; v.setTextColor(R.id.w_note, 0xFF9FA9C4); }
            t(v, R.id.w_note, note);
        }
    }
}
