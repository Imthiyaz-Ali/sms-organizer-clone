package com.buddyapps.smsorganizerclone;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ColorDrawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

public class Ui {

    public static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    public static int color(Context c, int res) {
        return c.getResources().getColor(res, c.getTheme());
    }

    public static boolean dark(Context c) {
        int mode = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    public static GradientDrawable round(Context c, float radiusDp, int fill) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(c, radiusDp));
        d.setColor(fill);
        return d;
    }

    public static GradientDrawable roundStroke(Context c, float radiusDp, int fill, int stroke, float strokeDp) {
        GradientDrawable d = round(c, radiusDp, fill);
        d.setStroke(dp(c, strokeDp), stroke);
        return d;
    }

    public static GradientDrawable circle(Context c, int fill) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(fill);
        return d;
    }

    public static GradientDrawable pill(Context c, int fill) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(c, 100));
        d.setColor(fill);
        return d;
    }

    public static Drawable ripple(Context c, int fill, float radiusDp) {
        return new RippleDrawable(android.content.res.ColorStateList.valueOf(0x22808080),
                round(c, radiusDp, fill), null);
    }

    public static TextView text(Context c, String s, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        t.setIncludeFontPadding(false);
        return t;
    }

    public static void pad(View v, int l, int t, int r, int b) {
        v.setPadding(dp(v.getContext(), l), dp(v.getContext(), t), dp(v.getContext(), r), dp(v.getContext(), b));
    }

    public static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
