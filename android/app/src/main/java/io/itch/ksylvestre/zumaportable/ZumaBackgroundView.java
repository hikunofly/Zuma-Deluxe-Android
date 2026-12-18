/*
 * Zuma Duluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.Random;

/** Jungle-green backdrop with a chain of glossy marbles rolling along a spiral track, like the game. */
public class ZumaBackgroundView extends View {
    private final Paint bgPaint = new Paint();
    private final Paint groovePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grooveEdge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ballPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint vignettePaint = new Paint();
    private final RadialGradient[] shaders = new RadialGradient[ZdUi.BALLS.length];
    private final int[] colorIndex = new int[1024];
    private final float[] pos = new float[2];

    private Path track = new Path();
    private PathMeasure measure;
    private float length = 1f;
    private float ballR;
    private float spacing;
    private float offset = 0f;
    private ValueAnimator animator;

    public ZumaBackgroundView(Context c) {
        super(c);
        init();
    }

    public ZumaBackgroundView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        groovePaint.setStyle(Paint.Style.STROKE);
        groovePaint.setStrokeCap(Paint.Cap.ROUND);
        groovePaint.setColor(0x66000000);
        grooveEdge.setStyle(Paint.Style.STROKE);
        grooveEdge.setStrokeCap(Paint.Cap.ROUND);
        grooveEdge.setColor(0x33E9B949);

        // random colors, but in small runs of the same color like a real Zuma chain
        Random rnd = new Random(7);
        int i = 0;
        while (i < colorIndex.length) {
            int col = rnd.nextInt(ZdUi.BALLS.length);
            int run = 1 + rnd.nextInt(3);
            for (int k = 0; k < run && i < colorIndex.length; k++) colorIndex[i++] = col;
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;

        bgPaint.setShader(new LinearGradient(0, 0, 0, h,
            new int[]{0xFF03160F, 0xFF0B3B2A, 0xFF04241A},
            new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));

        float cx = w / 2f;
        float cy = h / 2f;
        float diag = (float) Math.hypot(w, h);
        vignettePaint.setShader(new RadialGradient(cx, cy, diag * 0.55f,
            new int[]{0x00000000, 0x00000000, 0xCC000000}, new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));

        ballR = ZdUi.dp(getContext(), 15);
        spacing = ballR * 2f * 0.97f;
        groovePaint.setStrokeWidth(ballR * 2.6f);
        grooveEdge.setStrokeWidth(ballR * 2.6f + ZdUi.dp(getContext(), 3));

        for (int k = 0; k < shaders.length; k++) {
            int base = ZdUi.BALLS[k];
            shaders[k] = new RadialGradient(-ballR * 0.35f, -ballR * 0.40f, ballR * 1.25f,
                new int[]{ZdUi.lighten(base, 0.75f), base, ZdUi.darken(base, 0.55f)},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
        }

        // inward spiral
        float maxR = diag * 0.52f;
        float minR = Math.min(w, h) * 0.10f;
        float turns = 2.7f;
        int steps = 520;
        Path p = new Path();
        for (int s = 0; s <= steps; s++) {
            float t = s / (float) steps;
            double ang = t * turns * 2.0 * Math.PI - Math.PI / 2.0;
            float r = maxR + (minR - maxR) * t;
            float x = cx + (float) Math.cos(ang) * r;
            float y = cy + (float) Math.sin(ang) * r * 0.82f;
            if (s == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        track = p;
        measure = new PathMeasure(track, false);
        length = Math.max(1f, measure.getLength());

        restartAnimator();
    }

    private void restartAnimator() {
        if (animator != null) animator.cancel();
        float speedPxPerSec = ZdUi.dp(getContext(), 34);
        animator = ValueAnimator.ofFloat(0f, length);
        animator.setDuration((long) (length / speedPxPerSec * 1000f));
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            offset = (Float) a.getAnimatedValue();
            invalidate();
        });
        if (isAttachedToWindow()) animator.start();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (animator != null && !animator.isStarted()) animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        canvas.drawRect(0, 0, w, h, bgPaint);
        if (measure == null) return;

        canvas.drawPath(track, grooveEdge);
        canvas.drawPath(track, groovePaint);

        int count = (int) (length / spacing) + 1;
        ballPaint.setAlpha(170);
        for (int i = 0; i < count; i++) {
            float dist = (offset + i * spacing) % length;
            if (!measure.getPosTan(dist, pos, null)) continue;
            float x = pos[0];
            float y = pos[1];
            if (x < -ballR || x > w + ballR || y < -ballR || y > h + ballR) continue;
            canvas.save();
            canvas.translate(x, y);
            ballPaint.setShader(shaders[colorIndex[i % colorIndex.length]]);
            canvas.drawCircle(0f, 0f, ballR, ballPaint);
            canvas.restore();
        }
        canvas.drawRect(0, 0, w, h, vignettePaint);
    }
}
