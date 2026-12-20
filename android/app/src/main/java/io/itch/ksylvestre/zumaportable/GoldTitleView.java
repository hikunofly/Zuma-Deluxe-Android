/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/** "ZUMA / DULUXE" logo drawn as carved gold lettering with an "ANDROID EDITION" ribbon line. */
public class GoldTitleView extends View {
    private static final String LINE1 = "ZUMA";
    private static final String LINE2 = "DELUXE";

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String subtitle = "ANDROID EDITION";

    public GoldTitleView(Context c) {
        super(c);
        init();
    }

    public GoldTitleView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        fill.setTypeface(ZdUi.heavy());
        fill.setTextAlign(Paint.Align.CENTER);
        fill.setLetterSpacing(0.06f);

        outline.setTypeface(ZdUi.heavy());
        outline.setTextAlign(Paint.Align.CENTER);
        outline.setLetterSpacing(0.06f);
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeJoin(Paint.Join.ROUND);
        outline.setColor(0xFF2B1200);

        sub.setTypeface(ZdUi.heavy());
        sub.setTextAlign(Paint.Align.CENTER);
        sub.setLetterSpacing(0.32f);
        sub.setColor(ZdUi.CYAN);
        sub.setShadowLayer(10f, 0f, 0f, 0xFF38E1C8);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    public void setSubtitle(String s) {
        subtitle = s;
        invalidate();
    }

    private static float fit(Paint p, String text, float maxW, float maxH) {
        p.setTextSize(maxH);
        float w = p.measureText(text);
        return w > maxW ? maxH * maxW / w : maxH;
    }

    private void drawLine(Canvas c, String text, float cx, float baseline, float size) {
        outline.setTextSize(size);
        outline.setStrokeWidth(size * 0.11f);
        fill.setTextSize(size);
        fill.setShader(new LinearGradient(0, baseline - size * 0.8f, 0, baseline,
            new int[]{0xFFFFF6C2, 0xFFFFD25A, 0xFFE39A1F, 0xFF9A5A10},
            new float[]{0f, 0.42f, 0.75f, 1f}, Shader.TileMode.CLAMP));
        c.drawText(text, cx, baseline + size * 0.06f, outline);
        c.drawText(text, cx, baseline, fill);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float cx = w / 2f;

        float s1 = fit(fill, LINE1, w * 0.80f, h * 0.44f);
        float s2 = fit(fill, LINE2, w * 0.90f, h * 0.34f);
        float s = Math.min(s1, s2 * 1.25f);

        drawLine(canvas, LINE1, cx, h * 0.42f, s);
        drawLine(canvas, LINE2, cx, h * 0.76f, Math.min(s2, s * 0.85f));

        sub.setTextSize(Math.max(ZdUi.dp(getContext(), 11), h * 0.075f));
        canvas.drawText(subtitle, cx, h * 0.95f, sub);

        // marbles on both sides of the ribbon line
        Paint ball = new Paint(Paint.ANTI_ALIAS_FLAG);
        float r = h * 0.03f;
        float off = w * 0.30f;
        ball.setColor(ZdUi.ORANGE);
        canvas.drawCircle(cx - off, h * 0.925f, r, ball);
        canvas.drawCircle(cx + off, h * 0.925f, r, ball);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int h = ZdUi.dp(getContext(), 112);
        setMeasuredDimension(w, resolveSize(h, heightSpec));
    }
}
