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
    }
}
