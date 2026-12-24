package com.abhishek.sadhana;

import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONObject;


public class WidgetPaper extends BaseWidget {
    @Override int layout() { return R.layout.widget_paper; }

    @Override
    void bind(Context ctx, RemoteViews v, JSONObject day) {
        t(v, R.id.w_date, head(true));
        if (day == null) { empty(v, day, R.id.w_title, R.id.w_sub); t(v, R.id.w_v1, ""); t(v, R.id.w_v2, ""); return; }
        t(v, R.id.w_title, s(day, "tithi"));
        t(v, R.id.w_sub, s(day, "nak") + " nakshatra");
        t(v, R.id.w_v1, s(day, "sr"));
        t(v, R.id.w_v2, s(day, "rahu"));
    }
}
