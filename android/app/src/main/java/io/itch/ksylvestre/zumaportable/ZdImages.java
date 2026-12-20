/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Pictures that contain text (menu buttons, titles) are language specific. Localized copies live in
 * images_id/ and images_es/ inside the game folder (made by tools/zuma_localize_images.py from the
 * player's own game files). Before the game starts the matching copies are put over images/, the
 * English originals are kept in images_orig/.
 */
final class ZdImages {
    private static final String TAG = "ZdImages";
    private static final String MARKER = "images_lang.txt";

    /** Forget what was applied (call after the game data was imported again). */
    static void reset(Context c) {
        File dir = c.getExternalFilesDir(null);
        if (dir == null) return;
        new File(dir, MARKER).delete();
        deleteRecursive(new File(dir, "images_orig"));
    }

    static synchronized void apply(Context c, int lang) {
        File dir = c.getExternalFilesDir(null);
        if (dir == null) return;
        File images = new File(dir, "images");
        if (!images.isDirectory()) return;

        File marker = new File(dir, MARKER);
        File loc = lang == 1 ? new File(dir, "images_id") : (lang == 2 ? new File(dir, "images_es") : null);
        boolean haveLoc = loc != null && loc.isDirectory();
        int wanted = haveLoc ? lang : 0;
        if (readMarker(marker) == wanted) return;

        try {
            File orig = new File(dir, "images_orig");
            // 1) bring the English originals back
            File[] saved = orig.listFiles();
            if (saved != null) {
                for (File f : saved) copy(f, new File(images, f.getName()));
            }
            // 2) put the localized pictures over them
            if (haveLoc) {
                File[] files = loc.listFiles();
                if (files != null) {
                    if (!orig.exists()) orig.mkdirs();
                    for (File f : files) {
                        if (!f.isFile()) continue;
                        File target = new File(images, f.getName());
                        File backup = new File(orig, f.getName());
                        if (!backup.exists() && target.isFile()) copy(target, backup);
                        copy(f, target);
                    }
                }
            }
            writeMarker(marker, wanted);
        } catch (IOException e) {
            Log.e(TAG, "Could not switch the picture language", e);
        }
    }

    private static int readMarker(File f) {
        try (InputStream in = new FileInputStream(f)) {
            int ch = in.read();
            return ch >= '0' && ch <= '2' ? ch - '0' : -1;
        } catch (IOException e) {
            return -1;
        }
    }

    private static void writeMarker(File f, int lang) throws IOException {
        try (OutputStream out = new FileOutputStream(f)) {
            out.write('0' + lang);
        }
    }

    private static void copy(File from, File to) throws IOException {
        try (InputStream in = new FileInputStream(from); OutputStream out = new FileOutputStream(to)) {
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
    }

    private static void deleteRecursive(File f) {
        File[] kids = f.listFiles();
        if (kids != null) for (File k : kids) deleteRecursive(k);
        f.delete();
    }

    private ZdImages() {}
}
