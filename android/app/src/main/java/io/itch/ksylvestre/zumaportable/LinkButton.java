/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * Eye-catching link button (GitHub / Telegram): gradient pill with an icon, a glowing pulsing outline
 * and a light sweep that runs over it, so that it stands out from the stone buttons of the launcher.
 */
public class LinkButton extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint caption = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    private String titleText = "";
    private String captionText = "";
    private boolean telegram = false;
    private float t = 0f; // 0..1 animation phase
    private ValueAnimator animator;

    public LinkButton(Context c) {
        super(c);
        init();
    }

    public LinkButton(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        setClickable(true);
        setFocusable(true);
        setLayerType(LAYER_TYPE_SOFTWARE, null); // needed for the blurred glow

        glow.setStyle(Paint.Style.STROKE);
        glow.setStrokeWidth(ZdUi.dp(getContext(), 2));

        icon.setStyle(Paint.Style.STROKE);
        icon.setStrokeWidth(ZdUi.dp(getContext(), 2));
        icon.setStrokeCap(Paint.Cap.ROUND);
        icon.setColor(0xFFFFFFFF);
        iconFill.setStyle(Paint.Style.FILL);
        iconFill.setColor(0xFFFFFFFF);

        title.setTypeface(ZdUi.heavy());
        title.setColor(0xFFFFFFFF);
        title.setTextSize(ZdUi.dp(getContext(), 15));
        title.setShadowLayer(3f, 0f, 1.5f, 0x88000000);
        caption.setColor(0xDDFFFFFF);
        caption.setTextSize(ZdUi.dp(getContext(), 10));
    }

    /** The first button is GitHub, the second one Telegram: decided by the id set in the layout. */
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        telegram = getId() == R.id.btn_telegram;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2400);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            t = a.getAnimatedFraction();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        super.onDetachedFromWindow();
    }

    public void setTexts(String titleText, String captionText) {
        this.titleText = titleText;
        this.captionText = captionText;
        invalidate();
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(resolveSize(ZdUi.dp(getContext(), 150), w), resolveSize(ZdUi.dp(getContext(), 54), h));
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        float pad = ZdUi.dp(getContext(), 4);
        float r = h * 0.30f;
        rect.set(pad, pad, w - pad, h - pad);

        // body
        int c1 = telegram ? 0xFF3BC0F5 : 0xFF2B1F4D;
        int c2 = telegram ? 0xFF1480C4 : 0xFF7B47E0;
        if (isPressed()) {
            c1 = ZdUi.darken(c1, 0.25f);
            c2 = ZdUi.darken(c2, 0.25f);
        }
        fill.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom, c1, c2, Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, r, r, fill);

        // pulsing glow outline
        float pulse = 0.5f + 0.5f * (float) Math.sin(t * 2.0 * Math.PI);
        int glowColor = telegram ? 0xFF7FE3FF : 0xFFC9A8FF;
        glow.setColor(glowColor);
        glow.setShadowLayer(ZdUi.dp(getContext(), 3) + ZdUi.dp(getContext(), 7) * pulse, 0f, 0f, glowColor);
        glow.setAlpha((int) (150 + 105 * pulse));
        c.drawRoundRect(rect, r, r, glow);

        // light sweep
        c.save();
        path.reset();
        path.addRoundRect(rect, r, r, Path.Direction.CW);
        c.clipPath(path);
        float sweep = -w * 0.4f + (w * 1.8f) * t;
        shine.setShader(new LinearGradient(sweep, 0, sweep + w * 0.35f, h * 0.4f,
            new int[]{0x00FFFFFF, 0x55FFFFFF, 0x00FFFFFF}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(rect, shine);
        c.restore();

        // icon on the left
        float is = h * 0.52f;
        float ix = rect.left + h * 0.30f;
        float iy = (h - is) / 2f;
        if (telegram) drawPlane(c, ix, iy, is);
        else drawBranch(c, ix, iy, is);

        // texts
        float tx = ix + is + h * 0.22f;
        float avail = rect.right - tx - h * 0.18f;
        title.setTextSize(ZdUi.dp(getContext(), 15));
        while (title.measureText(titleText) > avail && title.getTextSize() > 9) title.setTextSize(title.getTextSize() - 1);
        caption.setTextSize(ZdUi.dp(getContext(), 10));
        while (caption.measureText(captionText) > avail && caption.getTextSize() > 7) caption.setTextSize(caption.getTextSize() - 1);
        c.drawText(titleText, tx, h * 0.46f, title);
        c.drawText(captionText, tx, h * 0.70f, caption);
    }

    /** Paper plane. */
    private void drawPlane(Canvas c, float x, float y, float s) {
        path.reset();
        path.moveTo(x + s * 0.97f, y + s * 0.10f);
        path.lineTo(x + s * 0.05f, y + s * 0.47f);
        path.lineTo(x + s * 0.33f, y + s * 0.58f);
        path.lineTo(x + s * 0.43f, y + s * 0.88f);
        path.lineTo(x + s * 0.58f, y + s * 0.69f);
        path.lineTo(x + s * 0.78f, y + s * 0.85f);
        path.close();
        c.drawPath(path, iconFill);
        // the fold of the plane
        path.reset();
        path.moveTo(x + s * 0.33f, y + s * 0.58f);
        path.lineTo(x + s * 0.88f, y + s * 0.22f);
        path.lineTo(x + s * 0.43f, y + s * 0.74f);
        path.close();
        iconFill.setAlpha(110);
        c.drawPath(path, iconFill);
        iconFill.setAlpha(255);
    }

    /** Git branch symbol (three dots joined by lines). */
    private void drawBranch(Canvas c, float x, float y, float s) {
        float rad = s * 0.12f;
        float ax = x + s * 0.25f, ay = y + s * 0.16f;
        float bx = x + s * 0.25f, by = y + s * 0.84f;
        float cx = x + s * 0.78f, cy = y + s * 0.30f;
        c.drawLine(ax, ay + rad, bx, by - rad, icon);
        path.reset();
        path.moveTo(cx, cy + rad);
        path.quadTo(cx, y + s * 0.58f, ax, y + s * 0.62f);
        c.drawPath(path, icon);
        c.drawCircle(ax, ay, rad, icon);
        c.drawCircle(bx, by, rad, icon);
        c.drawCircle(cx, cy, rad, icon);
    }
}
