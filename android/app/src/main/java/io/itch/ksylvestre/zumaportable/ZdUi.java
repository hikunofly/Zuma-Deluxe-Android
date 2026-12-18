/*
 * Zuma Duluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TextView;

/** Palette and small helpers that give the UI the stone / gold / jade look of Zuma. */
final class ZdUi {
    static final int GOLD = 0xFFE9B949;
    static final int GOLD_LIGHT = 0xFFFFE08A;
    static final int CREAM = 0xFFFFF1C9;
    static final int CYAN = 0xFF38E1C8;
    static final int ORANGE = 0xFFFF8A1F;

    /** Blue, red, yellow, green, purple, white: the marble colors of the game. */
    static final int[] BALLS = {0xFF2E7BFF, 0xFFE53935, 0xFFFFD54F, 0xFF43C463, 0xFFA855F7, 0xFFF2F2F2};

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static Typeface heavy() {
        return Typeface.create("sans-serif-black", Typeface.NORMAL);
    }

    static GradientDrawable roundRect(Context c, int fill, int stroke, float strokeDp, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(dp(c, radiusDp));
        if (strokeDp > 0) d.setStroke(Math.max(1, dp(c, strokeDp)), stroke);
        return d;
    }

    /** Vertical gold gradient on the text (needs no width, so it can be set once). */
    static void goldText(TextView tv) {
        float h = tv.getTextSize() * 1.25f;
        tv.getPaint().setShader(new LinearGradient(0, 0, 0, h,
            new int[]{0xFFFFF6C2, 0xFFFFD25A, 0xFFE39A1F, 0xFFB8731A},
            new float[]{0f, 0.45f, 0.78f, 1f}, Shader.TileMode.CLAMP));
        tv.setShadowLayer(6f, 0f, 3f, 0xCC2B1200);
    }

    static TextView label(Context c, String text, float sp, int color) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        tv.setTypeface(heavy());
        tv.setLetterSpacing(0.08f);
        tv.setGravity(Gravity.START);
        return tv;
    }

    static int lighten(int color, float f) {
        return Color.rgb(
            Math.min(255, (int) (Color.red(color) + (255 - Color.red(color)) * f)),
            Math.min(255, (int) (Color.green(color) + (255 - Color.green(color)) * f)),
            Math.min(255, (int) (Color.blue(color) + (255 - Color.blue(color)) * f)));
    }

    static int darken(int color, float f) {
        return Color.rgb(
            (int) (Color.red(color) * (1f - f)),
            (int) (Color.green(color) * (1f - f)),
            (int) (Color.blue(color) * (1f - f)));
    }

    private ZdUi() {}
}
