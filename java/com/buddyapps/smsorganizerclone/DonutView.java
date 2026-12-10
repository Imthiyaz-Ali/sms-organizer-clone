package com.buddyapps.smsorganizerclone;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.TypedValue;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Simple donut chart used on the Money Manager categories screen. */
public class DonutView extends View {

    private final List<Float> values = new ArrayList<>();
    private final List<Integer> colors = new ArrayList<>();
    private String centerTop = "";
    private String centerBottom = "";
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int textColor = 0xFF14201E;
    private int subColor = 0xFF61706D;

    public DonutView(Context c) {
        super(c);
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(dp(20));
        arc.setStrokeCap(Paint.Cap.BUTT);
        text.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(List<Float> v, List<Integer> c, String top, String bottom) {
        values.clear();
        colors.clear();
        values.addAll(v);
        colors.addAll(c);
        centerTop = top == null ? "" : top;
        centerBottom = bottom == null ? "" : bottom;
        invalidate();
    }

    public void setTextColors(int main, int sub) {
        textColor = main;
        subColor = sub;
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float size = Math.min(w, h);
        float stroke = dp(20);
        float pad = stroke / 2f + dp(2);
        RectF box = new RectF((w - size) / 2f + pad, (h - size) / 2f + pad,
                (w + size) / 2f - pad, (h + size) / 2f - pad);

        float total = 0;
        for (Float f : values) total += f == null ? 0 : f;
        if (total <= 0) {
            arc.setColor(0x22808080);
            canvas.drawArc(box, 0, 360, false, arc);
        } else {
            float start = -90;
            for (int i = 0; i < values.size(); i++) {
                float v = values.get(i);
                if (v <= 0) continue;
                float sweep = 360f * v / total;
                arc.setColor(colors.get(i));
                canvas.drawArc(box, start, sweep - 1.5f, false, arc);
                start += sweep;
            }
        }

        text.setColor(textColor);
        text.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        text.setTextSize(dp(17));
        canvas.drawText(centerTop, w / 2f, h / 2f + dp(1), text);
        text.setTypeface(android.graphics.Typeface.DEFAULT);
        text.setColor(subColor);
        text.setTextSize(dp(10));
        canvas.drawText(centerBottom, w / 2f, h / 2f + dp(16), text);
    }
}
