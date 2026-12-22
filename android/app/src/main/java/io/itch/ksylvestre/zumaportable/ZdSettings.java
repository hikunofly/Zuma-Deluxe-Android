/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Persistent settings shared by the launcher, the mod menu and (through a small cfg file) the native game. */
final class ZdSettings {
    private static final String TAG = "ZdSettings";
    private static final String PREFS = "zuma_deluxe";
    static final String CFG_NAME = "zuma_deluxe_settings.cfg";

    static int lang = Lang.EN;   // 0 English, 1 Indonesian, 2 Spanish
    static int aspect = 2;       // 0 original 4:3, 1 16:9, 2 full screen (default)
    static int res = 0;          // 0 auto, 1..7 = 480p .. 2160p
    static int tex = 1;          // 0 low, 1 medium (original), 2 high, 3 ultra
    static int audio = 0;        // 0 auto, 1 mono, 2 stereo

    static void load(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (sp.getInt("ver", 0) < 4) { // the default screen ratio is now "full screen"
            sp.edit().putInt("aspect", 2).putInt("ver", 4).apply();
        }
        lang = clamp(sp.getInt("lang", Lang.EN), 0, 2);
        aspect = clamp(sp.getInt("aspect", 2), 0, 2);
        res = clamp(sp.getInt("res", 0), 0, 7);
        tex = clamp(sp.getInt("tex", 1), 0, 3);
        audio = clamp(sp.getInt("audio", 0), 0, 2);
        Lang.set(lang);
    }

    /** Saves the preferences and refreshes the cfg file read by the native game. */
    static void save(Context c) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("lang", lang)
            .putInt("aspect", aspect)
            .putInt("ver", 4)
            .putInt("res", res)
            .putInt("tex", tex)
            .putInt("audio", audio)
            .apply();
        Lang.set(lang);
        writeConfig(c);
    }

    static void writeConfig(Context c) {
        File dir = c.getExternalFilesDir(null);
        if (dir == null) return;
        if (!dir.exists()) dir.mkdirs();
        String text = "lang=" + lang + "\n"
            + "aspect=" + aspect + "\n"
            + "res=" + res + "\n"
            + "tex=" + tex + "\n"
            + "audio=" + audio + "\n";
        try (FileOutputStream out = new FileOutputStream(new File(dir, CFG_NAME))) {
            out.write(text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            Log.e(TAG, "Could not write settings", e);
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private ZdSettings() {}
}
