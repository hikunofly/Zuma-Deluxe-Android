/*
 * Zuma Deluxe Android - UI additions (launcher styling, language, mod menu).
 * SPDX-License-Identifier: LGPL-3.0-or-later
 */
package io.itch.ksylvestre.zumaportable;

import java.util.HashMap;
import java.util.Map;

/** Tiny built-in translation table for the launcher and the mod menu (English, Indonesian, Spanish). */
final class Lang {
    static final int EN = 0, ID = 1, ES = 2;
    static final String[] NAMES = {"English", "Bahasa Indonesia", "Español"};

    private static int current = EN;
    private static final Map<String, String[]> T = new HashMap<>();

    private static void p(String key, String en, String id, String es) {
        T.put(key, new String[]{en, id, es});
    }

    static {
        // ---- launcher
        p("title_sub", "ANDROID EDITION", "EDISI ANDROID", "EDICIÓN ANDROID");
        p("status_ready", "Game resources found. Ready to play!", "Data game ditemukan. Siap dimainkan!", "¡Recursos del juego encontrados! ¡Listo para jugar!");
        p("status_missing", "Game resources not found.\nPlease import the game to continue.", "Data game tidak ditemukan.\nSilakan impor game untuk melanjutkan.", "No se encontraron los recursos del juego.\nImporta el juego para continuar.");
        p("section_import", "IMPORT GAME RESOURCES", "IMPOR DATA GAME", "IMPORTAR RECURSOS DEL JUEGO");
        p("import_help", "Select a ZIP file or a folder with your own copy of Zuma Deluxe.", "Pilih file ZIP atau folder berisi salinan Zuma Deluxe milikmu.", "Elige un ZIP o una carpeta con tu propia copia de Zuma Deluxe.");
        p("btn_pick_zip", "Select ZIP file", "Pilih file ZIP", "Seleccionar archivo ZIP");
        p("btn_pick_dir", "Select resource folder", "Pilih folder data", "Seleccionar carpeta de recursos");
        p("section_save", "SAVE DATA (OPTIONAL)", "DATA SIMPAN (OPSIONAL)", "DATOS GUARDADOS (OPCIONAL)");
        p("btn_export_save", "Export save data", "Ekspor data simpan", "Exportar partidas");
        p("btn_import_save_zip", "Import save ZIP", "Impor ZIP data simpan", "Importar ZIP de partidas");
        p("btn_import_save_dir", "Import save folder", "Impor folder data simpan", "Importar carpeta de partidas");
        p("btn_launch_game", "Start game", "Mulai game", "Iniciar juego");
        p("import_success", "Import completed successfully!", "Impor berhasil!", "¡Importación completada!");
        p("import_failed", "Import failed: %s", "Impor gagal: %s", "Error al importar: %s");
        p("export_success", "Save data exported successfully!", "Data simpan berhasil diekspor!", "¡Partidas exportadas!");
        p("export_failed", "Export failed: %s", "Ekspor gagal: %s", "Error al exportar: %s");
        p("no_save_data", "No save data found to export.", "Tidak ada data simpan untuk diekspor.", "No hay partidas para exportar.");
        p("link_github", "Follow on GitHub", "Ikuti di GitHub", "Sígueme en GitHub");
        p("link_telegram", "Join on Telegram", "Gabung di Telegram", "Únete en Telegram");
        p("update_title", "UPDATE AVAILABLE", "PEMBARUAN TERSEDIA", "ACTUALIZACIÓN DISPONIBLE");
        p("update_message", "Version %1$s is available (you have %2$s). Open the GitHub release page to download it?",
                            "Versi %1$s tersedia (kamu memakai %2$s). Buka halaman rilis GitHub untuk mengunduhnya?",
                            "La versión %1$s está disponible (tienes la %2$s). ¿Abrir la página de la versión en GitHub para descargarla?");
        p("update_now", "Update", "Perbarui", "Actualizar");
        p("update_later", "Later", "Nanti", "Más tarde");
        p("update_banner", "Update available: v%s - tap to open the download page", "Pembaruan tersedia: v%s - ketuk untuk membuka halaman unduhan", "Actualización disponible: v%s - toca para abrir la descarga");
        p("copyright",
            "Copyright Notice:\nZuma and Zuma Deluxe are trademarks and copyrights of PopCap Games / Electronic Arts (EA). This repository does not include any copyrighted game assets. You must provide your own legally obtained game data files to play. This project is non-commercial and is not affiliated with PopCap Games or EA.",
            "Pemberitahuan Hak Cipta:\nZuma dan Zuma Deluxe adalah merek dagang dan hak cipta PopCap Games / Electronic Arts (EA). Repositori ini tidak menyertakan aset game berhak cipta apa pun. Kamu harus menyediakan file data game milikmu sendiri yang diperoleh secara legal untuk bermain. Proyek ini bersifat nonkomersial dan tidak berafiliasi dengan PopCap Games maupun EA.",
            "Aviso de derechos de autor:\nZuma y Zuma Deluxe son marcas registradas y derechos de autor de PopCap Games / Electronic Arts (EA). Este repositorio no incluye ningún recurso del juego protegido por derechos de autor. Debes proporcionar tus propios archivos de datos del juego obtenidos legalmente para jugar. Este proyecto no es comercial y no está afiliado a PopCap Games ni a EA.");

        // ---- mod menu
        p("mod_title", "MOD MENU", "MENU MOD", "MENÚ MOD");
        p("mod_language", "LANGUAGE", "BAHASA", "IDIOMA");
        p("mod_aspect", "ASPECT RATIO", "RASIO ASPEK", "RELACIÓN DE ASPECTO");
        p("aspect_original", "Original (4:3)", "Asli (4:3)", "Original (4:3)");
        p("aspect_169", "16:9", "16:9", "16:9");
        p("aspect_stretch", "Full screen", "Layar penuh", "Pantalla completa");
        p("mod_resolution", "RENDER RESOLUTION", "RESOLUSI RENDER", "RESOLUCIÓN DE RENDER");
        p("res_auto", "Auto (Native)", "Otomatis (Asli)", "Auto (Nativa)");
        p("mod_texture", "TEXTURE QUALITY", "KUALITAS TEKSTUR", "CALIDAD DE TEXTURAS");
        p("tex_low", "Low (Sharp)", "Rendah (Tajam)", "Baja (Nítida)");
        p("tex_medium", "Medium (Original)", "Sedang (Asli)", "Media (Original)");
        p("tex_high", "High (Smooth)", "Tinggi (Halus)", "Alta (Suave)");
        p("tex_ultra", "Ultra (Smooth + 2x SSAA)", "Ultra (Halus + SSAA 2x)", "Ultra (Suave + SSAA 2x)");
        p("mod_audio", "AUDIO OUTPUT", "KELUARAN AUDIO", "SALIDA DE AUDIO");
        p("audio_auto", "Auto", "Otomatis", "Auto");
        p("audio_mono", "Mono", "Mono", "Mono");
        p("audio_stereo", "Stereo", "Stereo", "Estéreo");
        p("mod_close", "Close", "Tutup", "Cerrar");
        p("mod_hint", "D-Pad / Stick: ◄ ► change   ▲ ▼ select   A / ✕ confirm   B / ○ close",
                      "D-Pad / Stik: ◄ ► ubah   ▲ ▼ pilih   A / ✕ konfirmasi   B / ○ tutup",
                      "D-Pad / Stick: ◄ ► cambiar   ▲ ▼ elegir   A / ✕ confirmar   B / ○ cerrar");
        p("mod_controls", "Gamepad: D-Pad / Left stick = aim   A (Xbox) / ✕ (PlayStation) = confirm   RB / R1 = shoot   LB / L1 = change ball color   Start = intro screen   Select = this menu",
                          "Gamepad: D-Pad / Stik kiri = bidik   A (Xbox) / ✕ (PlayStation) = konfirmasi   RB / R1 = tembak   LB / L1 = ganti warna bola   Start = layar awal   Select = menu ini",
                          "Gamepad: D-Pad / Stick izq. = apuntar   A (Xbox) / ✕ (PlayStation) = confirmar   RB / R1 = disparar   LB / L1 = cambiar color de bola   Start = pantalla inicial   Select = este menú");
        p("mod_note_lang", "Game texts change right away. Text painted into the artwork stays in English unless localized pictures are installed.", "Teks game berubah langsung. Teks yang tergambar di dalam artwork tetap berbahasa Inggris kecuali gambar terjemahan dipasang.", "Los textos del juego cambian al instante. El texto pintado en las imágenes sigue en inglés salvo que se instalen imágenes traducidas.");
    }

    static void set(int lang) {
        current = (lang < 0 || lang > 2) ? EN : lang;
    }

    static int get() {
        return current;
    }

    static String t(String key) {
        String[] v = T.get(key);
        if (v == null) return key;
        return v[current];
    }

    static String[] languageNames() {
        return NAMES;
    }

    static String[] aspectOptions() {
        return new String[]{t("aspect_original"), t("aspect_169"), t("aspect_stretch")};
    }

    static String[] resolutionOptions() {
        return new String[]{t("res_auto"), "480p", "576p", "720p", "900p", "1080p", "1440p", "2160p (4K)"};
    }

    static String[] textureOptions() {
        return new String[]{t("tex_low"), t("tex_medium"), t("tex_high"), t("tex_ultra")};
    }

    static String[] audioOptions() {
        return new String[]{t("audio_auto"), t("audio_mono"), t("audio_stereo")};
    }

    private Lang() {}
}
