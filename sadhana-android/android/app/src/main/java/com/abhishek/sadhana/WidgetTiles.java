package com.abhishek.sadhana;

import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONObject;


public class WidgetTiles extends BaseWidget {
    @Override int layout() { return R.layout.widget_tiles; }

    @Override
    void bind(Context ctx, RemoteViews v, JSONObject day) {
        t(v, R.id.w_date, head(true));
        if (day == null) { empty(v, day, R.id.w_title, R.id.w_sub); t(v, R.id.w_fest, ""); t(v, R.id.w_v1, "-"); t(v, R.id.w_v2, "-"); t(v, R.id.w_v3, "-"); t(v, R.id.w_v4, "-"); return; }
        String f = s(day, "fest");
        t(v, R.id.w_fest, f.isEmpty() ? s(day, "pl") : f);
        t(v, R.id.w_title, s(day, "tithi"));
        t(v, R.id.w_sub, s(day, "nak") + " nakshatra");
        t(v, R.id.w_v1, s(day, "sr"));
        t(v, R.id.w_v2, s(day, "rahu"));
        t(v, R.id.w_v3, s(day, "abh"));
        t(v, R.id.w_v4, s(day, "brm"));
    }
}
