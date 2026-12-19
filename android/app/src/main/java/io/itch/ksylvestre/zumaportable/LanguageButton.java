/*
 * Zuma Duluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Round globe button with the current language code ("EN", "ID", "ES") as a small badge. */
public class LanguageButton extends View {
    private static final String[] CODES = {"EN", "ID", "ES"};

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private int lang = 0;

    public LanguageButton(Context c) {
        super(c);
        init();
    }

    public LanguageButton(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        setClickable(true);
        setFocusable(true);

        fill.setStyle(Paint.Style.FILL);
        fill.setColor(0xDD0A1D15);

        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(ZdUi.dp(getContext(), 2));
        ring.setColor(ZdUi.GOLD);

        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(ZdUi.dp(getContext(), 1.6f));
        line.setColor(ZdUi.CREAM);

        badge.setStyle(Paint.Style.FILL);
        badge.setColor(ZdUi.GOLD);

        badgeText.setColor(0xFF3B1D00);
        badgeText.setTypeface(ZdUi.heavy());
        badgeText.setTextAlign(Paint.Align.CENTER);
    }

    public void setLanguage(int l) {
        lang = (l < 0 || l >= CODES.length) ? 0 : l;
        invalidate();
    }

    @Override
    protected void onMeasure(int w, int h) {
        int size = ZdUi.dp(getContext(), 56);
        setMeasuredDimension(resolveSize(size, w), resolveSize(size, h));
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
        float cx = w / 2f;
        float cy = h / 2f - ZdUi.dp(getContext(), 1);
        float r = Math.min(w, h) * 0.42f;

        ring.setColor(isFocused() ? ZdUi.CYAN : (isPressed() ? ZdUi.GOLD_LIGHT : ZdUi.GOLD));
        c.drawCircle(cx, cy, r, fill);
        c.drawCircle(cx, cy, r, ring);

        // globe: outline, meridian ellipse, center line, equator and two latitudes
        float g = r * 0.62f;
        c.drawCircle(cx, cy, g, line);
        rect.set(cx - g * 0.45f, cy - g, cx + g * 0.45f, cy + g);
        c.drawOval(rect, line);
        c.drawLine(cx, cy - g, cx, cy + g, line);
        c.drawLine(cx - g, cy, cx + g, cy, line);
        float lat = g * 0.55f;
        float half = (float) Math.sqrt(g * g - lat * lat);
        c.drawLine(cx - half, cy - lat, cx + half, cy - lat, line);
        c.drawLine(cx - half, cy + lat, cx + half, cy + lat, line);

        // language code badge in the bottom-right corner
        float bw = w * 0.42f;
        float bh = h * 0.28f;
        float bx = w - bw - w * 0.02f;
        float by = h - bh - h * 0.02f;
        rect.set(bx, by, bx + bw, by + bh);
        c.drawRoundRect(rect, bh / 2f, bh / 2f, badge);
        badgeText.setTextSize(bh * 0.66f);
        c.drawText(CODES[lang], bx + bw / 2f, by + bh * 0.72f, badgeText);
    }
}
