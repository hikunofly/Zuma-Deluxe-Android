/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** "◄ value ►" selector: the left / right arrows step through the options. */
public class ArrowSelector extends LinearLayout {
    public interface Listener {
        void onChanged(int index);
    }

    private final TextView left;
    private final TextView right;
    private final TextView label;
    private String[] options = new String[]{""};
    private int index = 0;
    private Listener listener;

    public ArrowSelector(Context c) {
        this(c, null);
    }

    public ArrowSelector(Context c, AttributeSet a) {
        super(c, a);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);

        left = makeArrow(c, "◄");
        right = makeArrow(c, "►");

        label = new TextView(c);
        label.setGravity(Gravity.CENTER);
        label.setTextColor(ZdUi.CREAM);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        label.setTypeface(ZdUi.heavy());
        label.setMinHeight(ZdUi.dp(c, 48));
        label.setPadding(ZdUi.dp(c, 8), ZdUi.dp(c, 4), ZdUi.dp(c, 8), ZdUi.dp(c, 4));
        label.setBackground(ZdUi.roundRect(c, 0xCC07140F, 0x66E9B949, 1.5f, 12f));

        addView(left, new LayoutParams(ZdUi.dp(c, 54), ZdUi.dp(c, 48)));
        LayoutParams lp = new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = ZdUi.dp(c, 8);
        lp.rightMargin = ZdUi.dp(c, 8);
        addView(label, lp);
        addView(right, new LayoutParams(ZdUi.dp(c, 54), ZdUi.dp(c, 48)));

        left.setOnClickListener(v -> move(-1));
        right.setOnClickListener(v -> move(1));
        label.setOnClickListener(v -> move(1));
        update();
    }

    private static TextView makeArrow(Context c, String glyph) {
        TextView t = new TextView(c);
        t.setText(glyph);
        t.setGravity(Gravity.CENTER);
        t.setTextColor(ZdUi.GOLD_LIGHT);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        t.setBackgroundResource(R.drawable.zd_btn_stone);
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    public void setListener(Listener l) {
        listener = l;
    }

    /** Replaces the option texts (e.g. after a language change); keeps the index and does not notify. */
    public void setOptions(String[] opts) {
        options = (opts == null || opts.length == 0) ? new String[]{""} : opts;
        if (index >= options.length) index = 0;
        update();
    }

    public void setIndex(int i) {
        index = (i < 0 || i >= options.length) ? 0 : i;
        update();
    }

    public int getIndex() {
        return index;
    }

    public void move(int delta) {
        int n = options.length;
        if (n == 0) return;
        index = ((index + delta) % n + n) % n;
        update();
        if (listener != null) listener.onChanged(index);
    }

    private void update() {
        label.setText(options[index]);
    }
}
