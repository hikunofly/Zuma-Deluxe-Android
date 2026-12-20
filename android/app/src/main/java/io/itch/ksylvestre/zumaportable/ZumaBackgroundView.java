/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import java.util.Random;

/** Static carved-stone backdrop in the colors of the game: blue-gray stone, gold frame, fret bands, marbles. */
public class ZumaBackgroundView extends View {
    private final Paint base = new Paint();
    private final Paint noise = new Paint();
    private final Paint glow = new Paint();
    private final Paint vignette = new Paint();
    private final Paint fretDark = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fretLight = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frame = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frameInner = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ball = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private RadialGradient[] ballShaders;
    private float ballR;

    public ZumaBackgroundView(Context c) {
        super(c);
        init();
    }

    public ZumaBackgroundView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        // small tile of speckled stone grain
        int t = 96;
        Bitmap grain = Bitmap.createBitmap(t, t, Bitmap.Config.ARGB_8888);
        Random rnd = new Random(11);
        for (int y = 0; y < t; y++) {
            for (int x = 0; x < t; x++) {
                int v = rnd.nextInt(100);
                int a = v < 55 ? rnd.nextInt(26) : (v < 80 ? 10 + rnd.nextInt(30) : 0);
                grain.setPixel(x, y, ((rnd.nextBoolean() ? 0xFF : 0x00) * 0x010101) | (a << 24));
            }
        }
        noise.setShader(new BitmapShader(grain, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));

        fretDark.setStyle(Paint.Style.STROKE);
        fretDark.setStrokeJoin(Paint.Join.MITER);
        fretDark.setColor(0x55000000);
        fretLight.setStyle(Paint.Style.STROKE);
        fretLight.setStrokeJoin(Paint.Join.MITER);
        fretLight.setColor(0x22FFFFFF);

        frame.setStyle(Paint.Style.STROKE);
        frameInner.setStyle(Paint.Style.STROKE);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w <= 0 || h <= 0) return;

        base.setShader(new LinearGradient(0, 0, 0, h,
            new int[]{0xFF46596A, 0xFF33434F, 0xFF1D2830},
            new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));

        glow.setShader(new RadialGradient(w / 2f, h * 0.30f, Math.max(w, h) * 0.65f,
            new int[]{0x4438E1C8, 0x00000000}, null, Shader.TileMode.CLAMP));

        float diag = (float) Math.hypot(w, h);
        vignette.setShader(new RadialGradient(w / 2f, h / 2f, diag * 0.55f,
            new int[]{0x00000000, 0x00000000, 0xAA000000}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));

        float dp = getResources().getDisplayMetrics().density;
        frame.setStrokeWidth(2.5f * dp);
        frame.setShader(new LinearGradient(0, 0, 0, h,
            new int[]{0xFFFFE08A, 0xFFE39A1F, 0xFFB8731A, 0xFFE9B949},
            new float[]{0f, 0.4f, 0.75f, 1f}, Shader.TileMode.CLAMP));
        frameInner.setStrokeWidth(1f * dp);
        frameInner.setColor(0x66FFE08A);

        fretDark.setStrokeWidth(2.2f * dp);
        fretLight.setStrokeWidth(1.2f * dp);

        ballR = 9f * dp;
        int[] cols = {ZdUi.BALLS[0], ZdUi.BALLS[1], ZdUi.BALLS[3], ZdUi.BALLS[4]};
        ballShaders = new RadialGradient[cols.length];
        for (int i = 0; i < cols.length; i++) {
            ballShaders[i] = new RadialGradient(-ballR * 0.35f, -ballR * 0.4f, ballR * 1.25f,
                new int[]{ZdUi.lighten(cols[i], 0.75f), cols[i], ZdUi.darken(cols[i], 0.55f)},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
        }
    }

    /** One strip of "greca" meander ornament. */
    private void drawFret(Canvas c, float left, float right, float top, float unit) {
        Path p = new Path();
        float cell = unit * 6f;
        int n = (int) ((right - left) / cell);
        float x0 = left + ((right - left) - n * cell) / 2f;
        for (int i = 0; i < n; i++) {
            float x = x0 + i * cell;
            p.moveTo(x, top + unit * 5);
            p.lineTo(x, top);
            p.lineTo(x + unit * 5, top);
            p.lineTo(x + unit * 5, top + unit * 4);
            p.lineTo(x + unit * 2, top + unit * 4);
            p.lineTo(x + unit * 2, top + unit * 2);
            p.lineTo(x + unit * 3, top + unit * 2);
        }
        c.save();
        c.translate(0f, unit * 0.35f);
        c.drawPath(p, fretLight);
        c.restore();
        c.drawPath(p, fretDark);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float dp = getResources().getDisplayMetrics().density;

        canvas.drawRect(0, 0, w, h, base);
        canvas.drawRect(0, 0, w, h, noise);
        canvas.drawRect(0, 0, w, h, glow);

        float m = 12f * dp;
        // carved bands just inside the frame
        float unit = 3.4f * dp;
        drawFret(canvas, m + 10 * dp, w - m - 10 * dp, m + 10 * dp, unit);
        drawFret(canvas, m + 10 * dp, w - m - 10 * dp, h - m - 10 * dp - unit * 5, unit);

        // gold double frame
        rect.set(m, m, w - m, h - m);
        canvas.drawRoundRect(rect, 14 * dp, 14 * dp, frame);
        rect.set(m + 5 * dp, m + 5 * dp, w - m - 5 * dp, h - m - 5 * dp);
        canvas.drawRoundRect(rect, 10 * dp, 10 * dp, frameInner);

        // four marbles in the corners of the frame
        float[][] pts = {{m, m}, {w - m, m}, {m, h - m}, {w - m, h - m}};
        for (int i = 0; i < pts.length; i++) {
            canvas.save();
            canvas.translate(pts[i][0], pts[i][1]);
            ball.setShader(ballShaders[i]);
            canvas.drawCircle(0, 0, ballR, ball);
            canvas.restore();
        }

        canvas.drawRect(0, 0, w, h, vignette);
    }
}
