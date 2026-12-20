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
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.documentfile.provider.DocumentFile;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Resource import and save data management via SAF.
 * No runtime storage permissions required.
 */
public class ResourceImportActivity extends AppCompatActivity {
    static final String ACTION_SHOW_LAUNCHER = "io.itch.ksylvestre.zumaportable.SHOW_LAUNCHER";

    private static final String TAG = "ResImport";
    private static final int BUFFER_SIZE = 8192;

    private File gameDir;
    private TextView statusText;
    private ProgressBar progressBar;
    private Button btnPickZip;
    private Button btnPickDir;
    private Button btnExportSave;
    private Button btnImportSaveZip;
    private Button btnImportSaveDir;
    private Button btnLaunchGame;
    private GoldTitleView titleView;
    private LanguageButton languageButton;
    private TextView copyrightText;
    private PopupWindow languagePopup;
    private TextView sectionImport;
    private TextView importHelp;
    private TextView sectionSave;

    private final ActivityResultLauncher<String[]> zipPicker =
        registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) importFromZip(uri);
        });

    private final ActivityResultLauncher<Uri> dirPicker =
        registerForActivityResult(new ActivityResultContracts.OpenDocumentTree(), uri -> {
            if (uri != null) importFromDirectory(uri);
        });

    private final ActivityResultLauncher<String> saveExporter =
        registerForActivityResult(new ActivityResultContracts.CreateDocument("application/zip"), uri -> {
            if (uri != null) exportSaveData(uri);
        });

    private final ActivityResultLauncher<String[]> saveZipImporter =
        registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) importSaveDataFromZip(uri);
        });

    private final ActivityResultLauncher<Uri> saveDirImporter =
        registerForActivityResult(new ActivityResultContracts.OpenDocumentTree(), uri -> {
            if (uri != null) importSaveDataFromDir(uri);
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ZdSettings.load(this);

        gameDir = getExternalFilesDir(null);
        if (gameDir != null && !gameDir.exists()) gameDir.mkdirs();

        // Once the game data is imported the app opens straight into the game. The launcher
        // (language, import, save data) stays available from the long-press shortcut of the app icon.
        if (!ACTION_SHOW_LAUNCHER.equals(getIntent().getAction()) && hasResources()) {
            launchGame();
            return;
        }
        setContentView(R.layout.activity_resource_import);

        statusText    = findViewById(R.id.status_text);
        progressBar   = findViewById(R.id.progress_bar);
        btnPickZip    = findViewById(R.id.btn_pick_zip);
        btnPickDir    = findViewById(R.id.btn_pick_dir);
        btnExportSave = findViewById(R.id.btn_export_save);
        btnImportSaveZip = findViewById(R.id.btn_import_save_zip);
        btnImportSaveDir = findViewById(R.id.btn_import_save_dir);
        btnLaunchGame = findViewById(R.id.btn_launch_game);
        titleView     = findViewById(R.id.title_view);
        languageButton = findViewById(R.id.language_button);
        copyrightText = findViewById(R.id.copyright_text);
        sectionImport = findViewById(R.id.section_import);
        importHelp    = findViewById(R.id.import_help);
        sectionSave   = findViewById(R.id.section_save);

        // keep the column readable on tablets / landscape and clear of the system bars
        LinearLayout column = findViewById(R.id.content_column);
        int maxW = ZdUi.dp(this, 460);
        int screenW = getResources().getDisplayMetrics().widthPixels;
        column.getLayoutParams().width = Math.min(screenW, maxW);
        findViewById(R.id.root).setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });

        languageButton.setLanguage(ZdSettings.lang);
        languageButton.setOnClickListener(v -> showLanguagePopup(v));
        ZdSettings.writeConfig(this);

        btnPickZip.setOnClickListener(v ->
            zipPicker.launch(new String[]{"application/zip", "application/x-zip-compressed"})
        );
        btnPickDir.setOnClickListener(v ->
            dirPicker.launch(null)
        );
        btnExportSave.setOnClickListener(v ->
            saveExporter.launch("zuma-deluxe-savedata.zip")
        );
        btnImportSaveZip.setOnClickListener(v ->
            saveZipImporter.launch(new String[]{"application/zip", "application/x-zip-compressed"})
        );
        btnImportSaveDir.setOnClickListener(v ->
            saveDirImporter.launch(null)
        );
        btnLaunchGame.setOnClickListener(v -> launchGame());

        applyLanguage();
    }

    /** Drop-down with the three languages, opened by the globe button at the top-right corner. */
    private void showLanguagePopup(View anchor) {
        if (languagePopup != null && languagePopup.isShowing()) {
            languagePopup.dismiss();
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(ZdUi.roundRect(this, 0xF20A1D15, ZdUi.GOLD, 2f, 16f));
        int pad = ZdUi.dp(this, 6);
        box.setPadding(pad, pad, pad, pad);

        for (int i = 0; i < Lang.NAMES.length; i++) {
            final int lang = i;
            boolean current = i == ZdSettings.lang;
            TextView row = new TextView(this);
            row.setText((current ? "\u2713  " : "     ") + Lang.NAMES[i]);
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            row.setTypeface(ZdUi.heavy());
            row.setTextColor(current ? ZdUi.GOLD_LIGHT : ZdUi.CREAM);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinHeight(ZdUi.dp(this, 48));
            row.setMinWidth(ZdUi.dp(this, 210));
            row.setPadding(ZdUi.dp(this, 14), 0, ZdUi.dp(this, 14), 0);
            row.setFocusable(true);
            row.setClickable(true);
            row.setBackground(ZdUi.roundRect(this, current ? 0x33E9B949 : 0x00000000, 0x00000000, 0f, 10f));
            row.setOnClickListener(v -> {
                ZdSettings.lang = lang;
                ZdSettings.save(this);
                languagePopup.dismiss();
                applyLanguage();
            });
            box.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        languagePopup = new PopupWindow(box, ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, true);
        languagePopup.setBackgroundDrawable(new ColorDrawable(0x00000000));
        languagePopup.setElevation(ZdUi.dp(this, 10));
        languagePopup.showAsDropDown(anchor, 0, ZdUi.dp(this, 4), Gravity.END);
    }

    /** Puts every text of the launcher into the language chosen with the globe button. */
    private void applyLanguage() {
        titleView.setSubtitle(Lang.t("title_sub"));
        languageButton.setLanguage(ZdSettings.lang);
        sectionImport.setText(Lang.t("section_import"));
        importHelp.setText(Lang.t("import_help"));
        sectionSave.setText(Lang.t("section_save"));
        btnPickZip.setText(Lang.t("btn_pick_zip"));
        btnPickDir.setText(Lang.t("btn_pick_dir"));
        btnExportSave.setText(Lang.t("btn_export_save"));
        btnImportSaveZip.setText(Lang.t("btn_import_save_zip"));
        btnImportSaveDir.setText(Lang.t("btn_import_save_dir"));
        btnLaunchGame.setText(Lang.t("btn_launch_game"));
        copyrightText.setText(Lang.t("copyright"));
        refreshStatus();
    }

    private boolean hasResources() {
        if (gameDir == null) return false;
        File props = new File(gameDir, "properties");
        return props.isDirectory();
    }

    private boolean hasSaveData() {
        if (gameDir == null) return false;
        File save = new File(gameDir, "userdata");
        return save.isDirectory() && save.list() != null && save.list().length > 0;
    }

    private void refreshStatus() {
        boolean ready = hasResources();
        if (ready) {
            statusText.setText(Lang.t("status_ready"));
            btnLaunchGame.setEnabled(true);
        } else {
            statusText.setText(Lang.t("status_missing"));
            btnLaunchGame.setEnabled(false);
        }
        btnExportSave.setEnabled(hasSaveData());
        progressBar.setVisibility(View.GONE);
    }

    private void launchGame() {
        Intent intent = new Intent(this, ZumaPortableActivity.class);
        startActivity(intent);
        finish();
    }

    private void importFromZip(Uri uri) {
        setWorking(true);
        new Thread(() -> {
            try (InputStream is = getContentResolver().openInputStream(uri);
                 ZipInputStream zis = new ZipInputStream(is)) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (!entry.isDirectory()) {
						String name = getResourcePath(entry.getName());
						if (name != null) {
							File outFile = new File(gameDir, name);
							File parent = outFile.getParentFile();
							if (parent != null && !parent.exists()) parent.mkdirs();

							try (OutputStream os = new BufferedOutputStream(new FileOutputStream(outFile), BUFFER_SIZE)) {
								byte[] buf = new byte[BUFFER_SIZE];
								int len;
								while ((len = zis.read(buf)) > 0) os.write(buf, 0, len);
							}
						}
                    }
                    zis.closeEntry();
                }

				File resourcesFile = new File(gameDir, "properties/resources.xml");
				if (!resourcesFile.isFile()) {
					throw new Exception("Missing properties/resources.xml");
				}
				
                ZdImages.reset(this);
                runOnUiThread(() -> {
                    Toast.makeText(this, Lang.t("import_success"), Toast.LENGTH_SHORT).show();
                    refreshStatus();
                });
            } catch (Exception e) {
                Log.e(TAG, "ZIP import failed", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, String.format(Lang.t("import_failed"), e.getMessage()), Toast.LENGTH_LONG).show();
                    refreshStatus();
                });
            } finally {
                runOnUiThread(() -> setWorking(false));
            }
        }).start();
    }

    /**
     * Extract relative game directory from full path
     */
    private String getResourcePath(String name) {
		String result = null;
		if (!name.startsWith("__MACOSX")) {
			String[] relpaths = {
				"properties/",
				"fonts/",
				"images_id/",
				"images_es/",
				"images/",
				"levels/",
				"music/",
				"sounds/"
			};
			String nameLower = name.toLowerCase(Locale.ROOT);
			for (String str : relpaths) {
				int i = nameLower.indexOf(str);
				if (i != -1) {
					result = name.substring(i);
					break;
				}
			}
		}
		return result;
    }

    private void importFromDirectory(Uri treeUri) {
        setWorking(true);
        new Thread(() -> {
            try {
                DocumentFile root = DocumentFile.fromTreeUri(this, treeUri);
                if (root == null) throw new IOException("Cannot open directory");

                // If properties isn't here, check one level of subdirectories
                DocumentFile sourceDir = root;
                if (root.findFile("properties") == null) {
                    for (DocumentFile child : root.listFiles()) {
                        if (child.isDirectory()) {
                            DocumentFile nested = child.findFile("properties");
                            if (nested != null) {
                                sourceDir = child;
                                break;
                            }
                        }
                    }
                }

                copyDocumentTree(sourceDir, gameDir);

                ZdImages.reset(this);
                runOnUiThread(() -> {
                    Toast.makeText(this, Lang.t("import_success"), Toast.LENGTH_SHORT).show();
                    refreshStatus();
                });
            } catch (IOException e) {
                Log.e(TAG, "Directory import failed", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, String.format(Lang.t("import_failed"), e.getMessage()), Toast.LENGTH_LONG).show();
                    refreshStatus();
                });
            } finally {
                runOnUiThread(() -> setWorking(false));
            }
        }).start();
    }

    private void copyDocumentTree(DocumentFile src, File destDir) throws IOException {
        if (!destDir.exists()) destDir.mkdirs();
        for (DocumentFile child : src.listFiles()) {
            if (child.isDirectory()) {
                String name = child.getName();
                if (name == null) continue;
                copyDocumentTree(child, new File(destDir, name));
            } else {
                String name = child.getName();
                if (name == null) continue;
                File outFile = new File(destDir, name);
                try (InputStream is = getContentResolver().openInputStream(child.getUri());
                     OutputStream os = new BufferedOutputStream(new FileOutputStream(outFile), BUFFER_SIZE)) {
                    if (is == null) continue;
                    byte[] buf = new byte[BUFFER_SIZE];
                    int len;
                    while ((len = is.read(buf)) > 0) os.write(buf, 0, len);
                }
            }
        }
    }

    private void exportSaveData(Uri destUri) {
        setWorking(true);
        new Thread(() -> {
            File saveDir = new File(gameDir, "userdata");
            if (!saveDir.isDirectory()) {
                runOnUiThread(() -> {
                    Toast.makeText(this, Lang.t("no_save_data"), Toast.LENGTH_SHORT).show();
                    setWorking(false);
                });
                return;
            }
            try (OutputStream os = getContentResolver().openOutputStream(destUri);
                 java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(os)) {
                addDirToZip(zos, saveDir, "userdata/");
                runOnUiThread(() -> {
                    Toast.makeText(this, Lang.t("export_success"), Toast.LENGTH_SHORT).show();
                    refreshStatus();
                });
            } catch (IOException e) {
                Log.e(TAG, "Save export failed", e);
                runOnUiThread(() ->
                    Toast.makeText(this, String.format(Lang.t("export_failed"), e.getMessage()), Toast.LENGTH_LONG).show()
                );
            } finally {
                runOnUiThread(() -> setWorking(false));
            }
        }).start();
    }

    private void addDirToZip(java.util.zip.ZipOutputStream zos, File dir, String prefix) throws IOException {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                addDirToZip(zos, f, prefix + f.getName() + "/");
            } else {
                zos.putNextEntry(new ZipEntry(prefix + f.getName()));
                try (InputStream is = new java.io.FileInputStream(f)) {
                    byte[] buf = new byte[BUFFER_SIZE];
                    int len;
                    while ((len = is.read(buf)) > 0) zos.write(buf, 0, len);
                }
                zos.closeEntry();
            }
        }
    }

    private void importSaveDataFromDir(Uri treeUri) {
        setWorking(true);
        new Thread(() -> {
            try {
                DocumentFile root = DocumentFile.fromTreeUri(this, treeUri);
                if (root == null) throw new IOException("Cannot open directory");

                // Resolve source: pick the userdata/ subfolder if present
                DocumentFile sourceDir = root;
                File destDir = new File(gameDir, "userdata");
                if (!"userdata".equals(root.getName())) {
                    DocumentFile nested = root.findFile("userdata");
                    if (nested != null && nested.isDirectory()) {
                        sourceDir = nested;
                    }
                }

                copyDocumentTree(sourceDir, destDir);

                ZdImages.reset(this);
                runOnUiThread(() -> {
                    Toast.makeText(this, Lang.t("import_success"), Toast.LENGTH_SHORT).show();
                    refreshStatus();
                });
            } catch (IOException e) {
                Log.e(TAG, "Save directory import failed", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, String.format(Lang.t("import_failed"), e.getMessage()), Toast.LENGTH_LONG).show();
                    refreshStatus();
                });
            } finally {
                runOnUiThread(() -> setWorking(false));
            }
        }).start();
    }

    private void importSaveDataFromZip(Uri uri) {
        setWorking(true);
        new Thread(() -> {
            try (InputStream is = getContentResolver().openInputStream(uri);
                 ZipInputStream zis = new ZipInputStream(is)) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (entry.isDirectory()) { zis.closeEntry(); continue; }
                    String name = entry.getName();
                    if (!name.startsWith("userdata/")) name = "userdata/" + name;
                    File outFile = new File(gameDir, name);
                    File parent = outFile.getParentFile();
                    if (parent != null && !parent.exists()) parent.mkdirs();
                    try (OutputStream os = new BufferedOutputStream(new FileOutputStream(outFile), BUFFER_SIZE)) {
                        byte[] buf = new byte[BUFFER_SIZE];
                        int len;
                        while ((len = zis.read(buf)) > 0) os.write(buf, 0, len);
                    }
                    zis.closeEntry();
                }
                ZdImages.reset(this);
                runOnUiThread(() -> {
                    Toast.makeText(this, Lang.t("import_success"), Toast.LENGTH_SHORT).show();
                    refreshStatus();
                });
            } catch (IOException e) {
                Log.e(TAG, "Save import failed", e);
                runOnUiThread(() ->
                    Toast.makeText(this, String.format(Lang.t("import_failed"), e.getMessage()), Toast.LENGTH_LONG).show()
                );
            } finally {
                runOnUiThread(() -> setWorking(false));
            }
        }).start();
    }

    private void setWorking(boolean working) {
        progressBar.setVisibility(working ? View.VISIBLE : View.GONE);
        btnPickZip.setEnabled(!working);
        btnPickDir.setEnabled(!working);
        btnExportSave.setEnabled(!working && hasSaveData());
        btnImportSaveZip.setEnabled(!working);
        btnImportSaveDir.setEnabled(!working);
        btnLaunchGame.setEnabled(!working && hasResources());
    }
}
