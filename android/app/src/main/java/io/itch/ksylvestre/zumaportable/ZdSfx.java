/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.view.MotionEvent;
import android.view.View;

import java.io.File;

/** Button click of the launcher: the game's own click sound (sounds/button1.ogg) once the game data is imported. */
final class ZdSfx {
    private SoundPool pool;
    private int click;

    ZdSfx(Context c) {
        try {
            AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
            pool = new SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attrs).build();
            File dir = c.getExternalFilesDir(null);
            File game = new File(dir, "sounds/button1.ogg");
            click = game.isFile() ? pool.load(game.getAbsolutePath(), 1) : pool.load(c, R.raw.zd_select, 1);
        } catch (RuntimeException e) {
            pool = null;
        }
    }

    void click() {
        if (pool != null && click != 0) pool.play(click, 0.9f, 0.9f, 1, 0, 1.0f);
    }

    /** Plays the click the moment the view is touched (the normal click handling goes on as usual). */
    void attach(View v) {
        if (v == null) return;
        v.setOnTouchListener((view, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN && view.isEnabled()) click();
            return false;
        });
    }

    void release() {
        if (pool != null) {
            pool.release();
            pool = null;
        }
    }
}
