/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;

/** In-game mod menu drawn over the game surface: stone panel, gold lettering, ◄ ► selectors. */
public class ModMenuView extends FrameLayout {
    public interface Host {
        void onSettingsChanged();
        void onOpened();
        void onClosed();
    }

    private static final String[] ROW_KEYS = {
        "mod_language", "mod_aspect", "mod_resolution", "mod_texture", "mod_audio"
    };

    private final Host host;
    private final TextView title;
    private final ScrollView scroll;
    private final TextView[] labels = new TextView[ROW_KEYS.length];
    private final ArrowSelector[] selectors = new ArrowSelector[ROW_KEYS.length];
    private final LinearLayout[] boxes = new LinearLayout[ROW_KEYS.length];
    private final TextView noteText;
    private final TextView hintText;
    private final TextView controlsText;
    private final Button closeBtn;

    private SoundPool sounds;
    private int sndClick;   // the game's own button click (sounds/button1.ogg)
    private int sndHover;   // the game's own button hover sound (sounds/button2.ogg)

    private int focus = 0;
    private boolean opened = false;
    private boolean fromGamepad = false; // only gamepad / key navigation may scroll the list by itself
    private int joyDir = 0;
    private long lastDpadKeyMs = 0;

    public ModMenuView(Context c, Host host) {
        super(c);
        this.host = host;

        initSounds(c);

        setBackgroundColor(0xCC000000);
        setClickable(true);
        setOnClickListener(v -> close());

        LinearLayout panel = new LinearLayout(c);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true); // taps inside the panel must not close the menu
        panel.setBackground(ZdUi.roundRect(c, 0xEE0A1D15, ZdUi.GOLD, 2.5f, 20f));
        panel.setPadding(ZdUi.dp(c, 16), ZdUi.dp(c, 10), ZdUi.dp(c, 16), ZdUi.dp(c, 10));

        int screenW = c.getResources().getDisplayMetrics().widthPixels;
        int panelW = Math.min(ZdUi.dp(c, 520), (int) (screenW * 0.94f));
        LayoutParams plp = new LayoutParams(panelW, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER);
        plp.topMargin = ZdUi.dp(c, 10);
        plp.bottomMargin = ZdUi.dp(c, 10);
        addView(panel, plp);

        title = new TextView(c);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);
        title.setTypeface(ZdUi.heavy());
        title.setLetterSpacing(0.1f);
        title.setGravity(Gravity.CENTER);
        ZdUi.goldText(title);
        panel.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        scroll = new ScrollView(c);
        scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(c);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        for (int i = 0; i < ROW_KEYS.length; i++) {
            final int row = i;
            LinearLayout box = new LinearLayout(c);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(ZdUi.dp(c, 10), ZdUi.dp(c, 6), ZdUi.dp(c, 10), ZdUi.dp(c, 8));
            boxes[i] = box;

            TextView lab = ZdUi.label(c, "", 12f, ZdUi.GOLD_LIGHT);
            labels[i] = lab;
            box.addView(lab, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            ArrowSelector sel = new ArrowSelector(c);
            sel.setListener(idx -> onValueChanged(row, idx));
            selectors[i] = sel;
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.topMargin = ZdUi.dp(c, 4);
            box.addView(sel, slp);

            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = ZdUi.dp(c, 5);
            list.addView(box, blp);
        }

        noteText = ZdUi.label(c, "", 11f, 0xFFB9C9BE);
        noteText.setTypeface(android.graphics.Typeface.DEFAULT);
        noteText.setLetterSpacing(0f);
        hintText = ZdUi.label(c, "", 11f, ZdUi.CYAN);
        hintText.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        hintText.setLetterSpacing(0f);
        controlsText = ZdUi.label(c, "", 11f, 0xFFB9C9BE);
        controlsText.setTypeface(android.graphics.Typeface.DEFAULT);
        controlsText.setLetterSpacing(0f);
        for (TextView t : new TextView[]{noteText, hintText, controlsText}) {
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = ZdUi.dp(c, 8);
            tlp.leftMargin = ZdUi.dp(c, 10);
            tlp.rightMargin = ZdUi.dp(c, 10);
            list.addView(t, tlp);
        }

        LinearLayout footer = new LinearLayout(c);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        closeBtn = new Button(c);
        closeBtn.setBackgroundResource(R.drawable.zd_btn_gold);
        closeBtn.setTextColor(0xFF3B1D00);
        closeBtn.setTypeface(ZdUi.heavy());
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        closeBtn.setStateListAnimator(null);
        closeBtn.setMinHeight(ZdUi.dp(c, 44));
        closeBtn.setMinimumHeight(ZdUi.dp(c, 44));
        closeBtn.setOnClickListener(v -> close());
        footer.addView(closeBtn, new LinearLayout.LayoutParams(ZdUi.dp(c, 140), ZdUi.dp(c, 46)));

        RgbTextView credit = new RgbTextView(c);
        credit.setText("PORT BY : HIKUNOFLY");
        credit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        footer.addView(credit, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = ZdUi.dp(c, 8);
        panel.addView(footer, flp);

        refreshTexts();
        setFocusRow(0, false, false);
    }

    // ------------------------------------------------------------------ sound effects

    /** Uses the click sounds of the game itself (from the imported game data); silent if they are missing. */
    private void initSounds(Context c) {
        try {
            AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
            sounds = new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attrs).build();
            File dir = c.getExternalFilesDir(null);
            File click = new File(dir, "sounds/button1.ogg");
            File hover = new File(dir, "sounds/button2.ogg");
            if (click.isFile()) sndClick = sounds.load(click.getAbsolutePath(), 1);
            else sndClick = sounds.load(c, R.raw.zd_select, 1);
            if (hover.isFile()) sndHover = sounds.load(hover.getAbsolutePath(), 1);
            else sndHover = sounds.load(c, R.raw.zd_tick, 1);
        } catch (RuntimeException e) {
            sounds = null; // the menu works silently if audio is not available
        }
    }

    private void play(int id) {
        if (sounds != null && id != 0) sounds.play(id, 0.9f, 0.9f, 1, 0, 1.0f);
    }

    /** Frees the sound effects (call when the activity is destroyed). */
    public void release() {
        if (sounds != null) {
            sounds.release();
            sounds = null;
        }
    }

    // ------------------------------------------------------------------ state

    public boolean isOpen() {
        return opened;
    }

    public void open() {
        if (opened) return;
        opened = true;
        joyDir = 0;
        refreshTexts();
        setFocusRow(0, false, false);
        scroll.scrollTo(0, 0);
        setVisibility(VISIBLE);
        play(sndClick);
        host.onOpened();
    }

    public void close() {
        if (!opened) return;
        opened = false;
        setVisibility(GONE);
        play(sndClick);
        host.onClosed();
    }

    /** Re-applies all texts (title, labels, option names) in the current language and the saved values. */
    private void refreshTexts() {
        title.setText(Lang.t("mod_title"));
        for (int i = 0; i < ROW_KEYS.length; i++) {
            labels[i].setText(Lang.t(ROW_KEYS[i]));
        }
        selectors[0].setOptions(Lang.languageNames());
        selectors[0].setIndex(ZdSettings.lang);
        selectors[1].setOptions(Lang.aspectOptions());
        selectors[1].setIndex(ZdSettings.aspect);
        selectors[2].setOptions(Lang.resolutionOptions());
        selectors[2].setIndex(ZdSettings.res);
        selectors[3].setOptions(Lang.textureOptions());
        selectors[3].setIndex(ZdSettings.tex);
        selectors[4].setOptions(Lang.audioOptions());
        selectors[4].setIndex(ZdSettings.audio);
        noteText.setText(Lang.t("mod_note_lang"));
        hintText.setText(Lang.t("mod_hint"));
        controlsText.setText(Lang.t("mod_controls"));
        closeBtn.setText(Lang.t("mod_close").toUpperCase());
    }

    private void onValueChanged(int row, int idx) {
        switch (row) {
            case 0: ZdSettings.lang = idx; break;
            case 1: ZdSettings.aspect = idx; break;
            case 2: ZdSettings.res = idx; break;
            case 3: ZdSettings.tex = idx; break;
            case 4: ZdSettings.audio = idx; break;
            default: return;
        }
        // a touch must not move the list: only the gamepad scrolls it by itself
        setFocusRow(row, fromGamepad, false);
        play(sndClick);
        ZdSettings.save(getContext());
        if (row == 0) {
            ZdImages.apply(getContext(), ZdSettings.lang);
            refreshTexts();
        }
        host.onSettingsChanged();
    }

    private void setFocusRow(int row, boolean scrollToRow, boolean sound) {
        int n = ROW_KEYS.length;
        int old = focus;
        focus = ((row % n) + n) % n;
        for (int i = 0; i < n; i++) {
            boolean on = i == focus;
            boxes[i].setBackground(on
                ? ZdUi.roundRect(getContext(), 0x33E9B949, ZdUi.GOLD, 2f, 14f)
                : ZdUi.roundRect(getContext(), 0x22000000, 0x22FFFFFF, 1f, 14f));
        }
        if (sound && old != focus) play(sndHover);
        if (scrollToRow) {
            final View target = boxes[focus];
            scroll.post(() -> scroll.smoothScrollTo(0, Math.max(0, target.getTop() - ZdUi.dp(getContext(), 30))));
        }
    }

    // ------------------------------------------------------------------ gamepad / keyboard

    /** Handles a key press while the menu is open (call only when {@link #isOpen()}). */
    public void handleKey(int keyCode) {
        fromGamepad = true;
        try {
            switch (keyCode) {
                case KeyEvent.KEYCODE_DPAD_UP:
                    lastDpadKeyMs = SystemClock.uptimeMillis();
                    setFocusRow(focus - 1, true, true);
                    break;
                case KeyEvent.KEYCODE_DPAD_DOWN:
                    lastDpadKeyMs = SystemClock.uptimeMillis();
                    setFocusRow(focus + 1, true, true);
                    break;
                case KeyEvent.KEYCODE_DPAD_LEFT:
                    lastDpadKeyMs = SystemClock.uptimeMillis();
                    selectors[focus].move(-1);
                    break;
                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    lastDpadKeyMs = SystemClock.uptimeMillis();
                    selectors[focus].move(1);
                    break;
                case KeyEvent.KEYCODE_BUTTON_A:
                case KeyEvent.KEYCODE_ENTER:
                case KeyEvent.KEYCODE_NUMPAD_ENTER:
                case KeyEvent.KEYCODE_DPAD_CENTER:
                    selectors[focus].move(1);
                    break;
                case KeyEvent.KEYCODE_BUTTON_B:
                case KeyEvent.KEYCODE_BACK:
                case KeyEvent.KEYCODE_ESCAPE:
                case KeyEvent.KEYCODE_BUTTON_START:
                case KeyEvent.KEYCODE_BUTTON_SELECT:
                    close();
                    break;
                default:
                    break;
            }
        } finally {
            fromGamepad = false;
        }
    }

    /** Hat axes / left stick navigation for pads that do not send D-pad key events. */
    public void handleJoystick(MotionEvent e) {
        float hx = e.getAxisValue(MotionEvent.AXIS_HAT_X);
        float hy = e.getAxisValue(MotionEvent.AXIS_HAT_Y);
        float sx = e.getAxisValue(MotionEvent.AXIS_X);
        float sy = e.getAxisValue(MotionEvent.AXIS_Y);

        float ax = Math.abs(hx) > 0.5f ? hx : (Math.abs(sx) > 0.6f ? sx : 0f);
        float ay = Math.abs(hy) > 0.5f ? hy : (Math.abs(sy) > 0.6f ? sy : 0f);

        int dir = 0; // 1 up, 2 down, 3 left, 4 right
        if (ay != 0f && Math.abs(ay) >= Math.abs(ax)) dir = ay < 0 ? 1 : 2;
        else if (ax != 0f) dir = ax < 0 ? 3 : 4;

        if (dir == joyDir) return;
        joyDir = dir;
        if (dir == 0) return;
        if (SystemClock.uptimeMillis() - lastDpadKeyMs < 250) return; // the same press already arrived as a key event

        switch (dir) {
            case 1: handleKey(KeyEvent.KEYCODE_DPAD_UP); break;
            case 2: handleKey(KeyEvent.KEYCODE_DPAD_DOWN); break;
            case 3: handleKey(KeyEvent.KEYCODE_DPAD_LEFT); break;
            default: handleKey(KeyEvent.KEYCODE_DPAD_RIGHT); break;
        }
    }
}
