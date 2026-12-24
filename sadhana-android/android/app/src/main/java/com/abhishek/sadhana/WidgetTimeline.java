package com.abhishek.sadhana;

import android.content.Context;
import android.widget.RemoteViews;
import org.json.JSONObject;
import java.util.Calendar;

public class WidgetTimeline extends BaseWidget {
    @Override int layout() { return R.layout.widget_timeline; }

    @Override
    void bind(Context ctx, RemoteViews v, JSONObject day) {
        t(v, R.id.w_date, head(true));
        if (day == null) { empty(v, day, R.id.w_title, 0); t(v, R.id.w_sub, ""); t(v, R.id.w_v1, ""); t(v, R.id.w_v2, ""); t(v, R.id.w_v3, ""); return; }
        t(v, R.id.w_sub, s(day, "tithi"));
        t(v, R.id.w_title, s(day, "nak"));
        t(v, R.id.w_v1, s(day, "sr"));
        t(v, R.id.w_v2, "Rahu " + s(day, "rahu"));
        t(v, R.id.w_v3, s(day, "ss"));
        v.setImageViewBitmap(R.id.w_bar, bar(day));
    }

    static android.graphics.Bitmap bar(JSONObject day) {
        int W = 720, H = 36;
        android.graphics.Bitmap bm = android.graphics.Bitmap.createBitmap(W, H, android.graphics.Bitmap.Config.ARGB_8888);
        android.graphics.Canvas c = new android.graphics.Canvas(bm);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        int top = 10, bot = 26;
        double s0 = day.optDouble("srm", 390), s1 = day.optDouble("ssm", 1080), span = Math.max(1, s1 - s0);
        p.setColor(0xFF232B42);
        c.drawRoundRect(new android.graphics.RectF(0, top, W, bot), 8, 8, p);
        double[][] segs = { { day.optDouble("abm0", -1), day.optDouble("abm1", -1) }, { day.optDouble("rm0", -1), day.optDouble("rm1", -1) } };
        int[] cols = { 0xFF7FD9A6, 0xFFF08A86 };
        for (int i = 0; i < 2; i++) {
            if (segs[i][0] < 0) continue;
            float x0 = (float) (Math.max(0, (segs[i][0] - s0) / span) * W), x1 = (float) (Math.min(1, (segs[i][1] - s0) / span) * W);
            p.setColor(cols[i]);
            c.drawRoundRect(new android.graphics.RectF(x0, top, Math.max(x1, x0 + 6), bot), 8, 8, p);
        }
        java.util.Calendar n = java.util.Calendar.getInstance();
        double now = n.get(java.util.Calendar.HOUR_OF_DAY) * 60 + n.get(java.util.Calendar.MINUTE);
        if (now >= s0 && now <= s1) {
            float x = (float) ((now - s0) / span * W);
            p.setColor(0xFFFFFFFF);
            c.drawRoundRect(new android.graphics.RectF(x - 3, 2, x + 3, H - 2), 3, 3, p);
        }
        return bm;
    }
}
