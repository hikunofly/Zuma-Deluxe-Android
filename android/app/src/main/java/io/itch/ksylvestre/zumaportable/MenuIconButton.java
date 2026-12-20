/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/** Stone-and-gold "menu" (hamburger) icon button for the top-right corner of the main menu. */
public class MenuIconButton extends View {
    private final Paint face = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barShadow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public MenuIconButton(Context c) {
        super(c);
        init();
    }

    public MenuIconButton(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        setClickable(true);
        setFocusable(false);
        face.setStyle(Paint.Style.FILL);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(ZdUi.dp(getContext(), 2));
        bar.setStyle(Paint.Style.FILL);
        barShadow.setStyle(Paint.Style.FILL);
        barShadow.setColor(0xAA2B1200);
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        float inset = rim.getStrokeWidth();
        rect.set(inset, inset, w - inset, h - inset);
        float radius = w * 0.24f;

        boolean pressed = isPressed();
        face.setShader(new LinearGradient(0, 0, 0, h,
            pressed ? new int[]{0xFF2F7A5E, 0xFF1B4A39} : new int[]{0xFF4F7A5E, 0xFF25422F},
            null, Shader.TileMode.CLAMP));
        rim.setColor(pressed ? ZdUi.GOLD_LIGHT : ZdUi.GOLD);
        c.drawRoundRect(rect, radius, radius, face);
        c.drawRoundRect(rect, radius, radius, rim);

        // three gold bars
        bar.setShader(new LinearGradient(0, h * 0.30f, 0, h * 0.70f,
            new int[]{0xFFFFF6C2, 0xFFFFD25A, 0xFFE39A1F}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        float bw = w * 0.52f;
        float bh = h * 0.085f;
        float left = (w - bw) / 2f;
        float gap = h * 0.17f;
        float cy = h / 2f;
        for (int i = -1; i <= 1; i++) {
            float top = cy + i * gap - bh / 2f;
            rect.set(left, top + bh * 0.35f, left + bw, top + bh * 1.35f);
            c.drawRoundRect(rect, bh, bh, barShadow);
            rect.set(left, top, left + bw, top + bh);
            c.drawRoundRect(rect, bh, bh, bar);
        }
    }
}
