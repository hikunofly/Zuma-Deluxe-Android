/*
 * Copyright (C) 2026 Zhou Qiankang <wszqkzqk@qq.com>
 *
 * SPDX-License-Identifier: LGPL-3.0-or-later
 *
 * This file is part of PvZ-Portable.
 *
 * PvZ-Portable is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PvZ-Portable is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with PvZ-Portable. If not, see <https://www.gnu.org/licenses/>.
 */

package io.itch.ksylvestre.zumaportable;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.libsdl.app.SDLActivity;

import java.io.File;

public class ZumaPortableActivity extends SDLActivity {
    private static final String TAG = "ZumaPortable";

    private ModMenuView modMenu;
    private MenuIconButton modButton;
    private final int[] viewport = new int[4];

    // the mod menu is only offered on the game's main menu (screen code 2 reported by the native game)
    private final Handler uiHandler = new Handler(Looper.getMainLooper());
    private boolean onMainMenu = false;
    private final Runnable screenPoll = new Runnable() {
        @Override
        public void run() {
            boolean main = false;
            try {
                main = nativeGetScreen() == 2;
            } catch (Throwable t) {
                main = false;
            }
            try {
                nativeGetViewport(viewport);
            } catch (Throwable t) {
                viewport[2] = 0;
            }
            positionModButton();
            if (main != onMainMenu) {
                onMainMenu = main;
                updateModButton();
            }
            uiHandler.postDelayed(this, 250);
        }
    };

    /** Puts the menu button in the top-right corner of the game picture (not of the whole screen). */
    private void positionModButton() {
        if (modButton == null) return;
        int size = ZdUi.dp(this, 42);
        int margin = ZdUi.dp(this, 8);
        int left;
        int top;
        if (viewport[2] > 0 && viewport[3] > 0) {
            left = viewport[0] + viewport[2] - size - margin;
            top = viewport[1] + margin;
        } else {
            left = getResources().getDisplayMetrics().widthPixels - size - margin;
            top = margin;
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) modButton.getLayoutParams();
        if (lp.leftMargin != left || lp.topMargin != top) {
            lp.gravity = Gravity.TOP | Gravity.START;
            lp.leftMargin = left;
            lp.topMargin = top;
            modButton.setLayoutParams(lp);
        }
    }

    private void updateModButton() {
        if (modButton == null) return;
        boolean show = onMainMenu && (modMenu == null || !modMenu.isOpen());
        modButton.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        File extDir = getExternalFilesDir(null);
        if (extDir != null && !extDir.exists()) extDir.mkdirs();
        Log.i(TAG, "Resource dir: " + (extDir != null ? extDir.getAbsolutePath() : "null"));

        // settings from the launcher / mod menu: the native game reads them at start-up
        ZdSettings.load(this);
        ZdSettings.writeConfig(this);
        ZdImages.apply(this, ZdSettings.lang); // pictures with text in the chosen language, before the game loads them

        if (!hasGameResources(extDir)) {
            super.onCreate(savedInstanceState);
            startActivity(new Intent(this, ResourceImportActivity.class));
            finish();
            return;
        }

        super.onCreate(savedInstanceState);
        hideSystemUI();
		nativeSetWorkingDir(extDir.getAbsolutePath());
        setupModMenu();
    }

    // ------------------------------------------------------------------ mod menu overlay

    private void setupModMenu() {
        FrameLayout root = new FrameLayout(this);

        modMenu = new ModMenuView(this, new ModMenuView.Host() {
            @Override
            public void onSettingsChanged() {
                try {
                    nativeApplySettings();
                } catch (UnsatisfiedLinkError e) {
                    Log.w(TAG, "nativeApplySettings not available", e);
                }
            }

            @Override
            public void onOpened() {
                modButton.setVisibility(View.GONE);
                pauseGameForMenu(true);
            }

            @Override
            public void onClosed() {
                updateModButton();
                pauseGameForMenu(false);
                hideSystemUI();
            }
        });
        modMenu.setVisibility(View.GONE);
        root.addView(modMenu, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        modButton = new MenuIconButton(this);
        modButton.setAlpha(0.92f);
        modButton.setOnClickListener(v -> modMenu.open());
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
            ZdUi.dp(this, 42), ZdUi.dp(this, 42), Gravity.TOP | Gravity.START);
        blp.leftMargin = getResources().getDisplayMetrics().widthPixels - ZdUi.dp(this, 50);
        blp.topMargin = ZdUi.dp(this, 8);
        root.addView(modButton, blp);
        modButton.setVisibility(View.GONE); // shown only while the main menu is on screen
        uiHandler.post(screenPoll);

        addContentView(root, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /** Tells SDL the window lost / regained focus so the game pauses while the menu is open. */
    private void pauseGameForMenu(boolean pause) {
        try {
            nativeFocusChanged(!pause);
        } catch (Throwable t) {
            Log.w(TAG, "focus change not delivered", t);
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (modMenu != null) {
            int code = event.getKeyCode();
            if (code == KeyEvent.KEYCODE_BUTTON_SELECT && !modMenu.isOpen()) {
                // Select / Back button of a gamepad opens the menu (main menu only)
                if (onMainMenu && event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) modMenu.open();
                return onMainMenu;
            }
            if (modMenu.isOpen()) {
                if (event.getAction() == KeyEvent.ACTION_DOWN) modMenu.handleKey(code);
                return true; // the game must not see the keys while the menu is open
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent ev) {
        if (modMenu != null && modMenu.isOpen()
                && (ev.getSource() & InputDevice.SOURCE_JOYSTICK) != 0
                && ev.getAction() == MotionEvent.ACTION_MOVE) {
            modMenu.handleJoystick(ev);
            return true;
        }
        return super.dispatchGenericMotionEvent(ev);
    }

    @Override
    public void onBackPressed() {
        if (modMenu != null && modMenu.isOpen()) {
            modMenu.close();
            return;
        }
        super.onBackPressed();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUI();
    }

    private void hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Window window = getWindow();
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    @Override
    protected String[] getLibraries() {
        return new String[]{
            "SDL2",
            "main"
        };
    }

    @Override
    public void setRequestedOrientation(int requestedOrientation) {
        if (requestedOrientation == android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE;
        }
        super.setRequestedOrientation(requestedOrientation);
    }

    private static boolean hasGameResources(File dir) {
        if (dir == null || !dir.isDirectory()) return false;
        File props = new File(dir, "properties");
        return props.isDirectory();
    }
	public native void nativeSetWorkingDir(String path);
    public native void nativeApplySettings();
    public native int nativeGetScreen();
    public native void nativeGetViewport(int[] out);

    @Override
    protected void onDestroy() {
        uiHandler.removeCallbacks(screenPoll);
        if (modMenu != null) modMenu.release();
        super.onDestroy();
    }
}
