/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Looks for a newer version on the GitHub Releases page of the project. Only the version number of the
 * latest release is read; the update itself is downloaded by the user from the release page.
 */
final class ZdUpdate {
    private static final String TAG = "ZdUpdate";
    private static final String OWNER_REPO = "hikunofly/Zuma-Deluxe-Android";
    private static final String API = "https://api.github.com/repos/" + OWNER_REPO + "/releases/latest";
    static final String RELEASES_PAGE = "https://github.com/" + OWNER_REPO + "/releases/latest";

    private static final String PREFS = "zuma_deluxe_update";
    private static final long CHECK_INTERVAL_MS = 3L * 60 * 60 * 1000;  // look again after 3 hours
    private static final long SNOOZE_MS = 24L * 60 * 60 * 1000;         // "Later" hides the prompt for a day
    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);

    /** Version name of the installed app, e.g. "1.0". */
    static String installedVersion(Context c) {
        try {
            PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return pi.versionName == null ? "0" : pi.versionName;
        } catch (Exception e) {
            return "0";
        }
    }

    /** True when remote is a higher version than local ("v1.1" > "1.0", "1.10" > "1.9"). */
    static boolean isNewer(String remote, String local) {
        int[] a = parse(remote);
        int[] b = parse(local);
        int n = Math.max(a.length, b.length);
        for (int i = 0; i < n; i++) {
            int x = i < a.length ? a[i] : 0;
            int y = i < b.length ? b[i] : 0;
            if (x != y) return x > y;
        }
        return false;
    }

    private static int[] parse(String v) {
        if (v == null) return new int[]{0};
        v = v.trim();
        int start = 0;
        while (start < v.length() && !Character.isDigit(v.charAt(start))) start++;
        int end = start;
        while (end < v.length() && (Character.isDigit(v.charAt(end)) || v.charAt(end) == '.')) end++;
        String[] parts = v.substring(start, end).split("\\.");
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                out[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                out[i] = 0;
            }
        }
        return out.length == 0 ? new int[]{0} : out;
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Version of the newest release seen so far (empty if none / unknown). */
    static String latestVersion(Context c) {
        return prefs(c).getString("latest_tag", "");
    }

    /** Address of the release page to open (always a github.com page). */
    static String releaseUrl(Context c) {
        String url = prefs(c).getString("latest_url", "");
        return url.startsWith("https://github.com/") ? url : RELEASES_PAGE;
    }

    /** A newer release is known and the player has not postponed it today. */
    static boolean hasPending(Context c) {
        String tag = latestVersion(c);
        if (tag.isEmpty() || !isNewer(tag, installedVersion(c))) return false;
        SharedPreferences sp = prefs(c);
        boolean snoozed = tag.equals(sp.getString("snooze_tag", ""))
            && System.currentTimeMillis() < sp.getLong("snooze_until", 0);
        return !snoozed;
    }

    /** True when a newer release is known, even if it was postponed (for the small banner). */
    static boolean isUpdateKnown(Context c) {
        String tag = latestVersion(c);
        return !tag.isEmpty() && isNewer(tag, installedVersion(c));
    }

    static String displayVersion(String tag) {
        return tag.startsWith("v") || tag.startsWith("V") ? tag.substring(1) : tag;
    }

    static void snooze(Context c) {
        prefs(c).edit()
            .putString("snooze_tag", latestVersion(c))
            .putLong("snooze_until", System.currentTimeMillis() + SNOOZE_MS)
            .apply();
    }

    /**
     * Asks GitHub for the latest release on a background thread (at most every few hours) and stores the
     * answer. onDone runs on that thread afterwards (also when nothing had to be fetched); it may be null.
     */
    static void checkAsync(final Context appContext, final Runnable onDone) {
        final SharedPreferences sp = prefs(appContext);
        long now = System.currentTimeMillis();
        long last = sp.getLong("checked_at", 0);
        if (now >= last && now - last < CHECK_INTERVAL_MS) {
            if (onDone != null) onDone.run();
            return;
        }
        if (!RUNNING.compareAndSet(false, true)) return;

        new Thread(() -> {
            try {
                fetch(appContext);
            } catch (Exception e) {
                Log.i(TAG, "Update check failed: " + e);
            } finally {
                RUNNING.set(false);
                if (onDone != null) onDone.run();
            }
        }, "zd-update-check").start();
    }

    private static void fetch(Context c) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(API).openConnection();
        conn.setConnectTimeout(6000);
        conn.setReadTimeout(6000);
        conn.setRequestProperty("Accept", "application/vnd.github+json");
        conn.setRequestProperty("User-Agent", "ZumaDeluxeAndroid/" + installedVersion(c));
        try {
            int code = conn.getResponseCode();
            if (code == 404) { // the project has no release yet
                prefs(c).edit().putString("latest_tag", "").putString("latest_url", "")
                    .putLong("checked_at", System.currentTimeMillis()).apply();
                return;
            }
            if (code != 200) return;

            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            try (InputStream in = conn.getInputStream()) {
                byte[] tmp = new byte[8192];
                int n;
                while ((n = in.read(tmp)) > 0 && buf.size() < 512 * 1024) buf.write(tmp, 0, n);
            }
            JSONObject json = new JSONObject(buf.toString("UTF-8"));
            String tag = json.optString("tag_name", "");
            String url = json.optString("html_url", RELEASES_PAGE);
            prefs(c).edit()
                .putString("latest_tag", tag)
                .putString("latest_url", url)
                .putLong("checked_at", System.currentTimeMillis())
                .apply();
        } finally {
            conn.disconnect();
        }
    }

    private ZdUpdate() {}
}
