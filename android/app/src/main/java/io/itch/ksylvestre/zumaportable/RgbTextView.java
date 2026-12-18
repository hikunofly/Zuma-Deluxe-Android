/*
 * Zuma Duluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.animation.LinearInterpolator;
import android.widget.TextView;

/** Text with a glowing, endlessly scrolling RGB rainbow. */
public class RgbTextView extends TextView {
    private static final int[] RAINBOW = {
        0xFFFF2D55, 0xFFFF9500, 0xFFFFE600, 0xFF34E36B,
        0xFF21D4FD, 0xFF5B6CFF, 0xFFC13BFF, 0xFFFF2D55
    };

    private ValueAnimator animator;
    private float phase = 0f;
    private final float[] hsv = new float[]{0f, 0.85f, 1f};

    public RgbTextView(Context c) {
        super(c);
        init();
    }

    public RgbTextView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        setTypeface(ZdUi.heavy());
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        setLetterSpacing(0.14f);
        setGravity(Gravity.CENTER);
        setSingleLine(true);
        int pad = ZdUi.dp(getContext(), 14);
        setPadding(pad, pad / 2, pad, pad / 2);
        setTextColor(Color.WHITE);
        setShadowLayer(18f, 0f, 0f, 0xFFFF2D55);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2800);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            phase = a.getAnimatedFraction();
            hsv[0] = phase * 360f;
            setShadowLayer(18f, 0f, 0f, Color.HSVToColor(hsv)); // also invalidates the view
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

    @Override
    protected void onDraw(Canvas canvas) {
        int w = Math.max(1, getWidth());
        float shift = phase * w;
        getPaint().setShader(new LinearGradient(shift, 0f, shift + w, 0f, RAINBOW, null, Shader.TileMode.REPEAT));
        super.onDraw(canvas);
    }
}
