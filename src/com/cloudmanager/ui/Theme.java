package com.cloudmanager.ui;

import java.awt.*;
import java.io.*;
import java.util.Properties;

/**
 * Tema visual dinámico con persistencia en fichero de configuración.
 */
public class Theme {

    public static boolean darkMode = false;
    private static final String CONFIG_FILE = "config.properties";

    static {
        load();
    }

    // ── Persistencia ──────────────────────────────────────────

    public static void load() {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
            darkMode = Boolean.parseBoolean(props.getProperty("darkMode", "false"));
        } catch (IOException e) {
            // Si no existe, usamos valores por defecto
            darkMode = false;
        }
    }

    public static void save() {
        Properties props = new Properties();
        props.setProperty("darkMode", String.valueOf(darkMode));
        try (OutputStream out = new FileOutputStream(CONFIG_FILE)) {
            props.store(out, "CloudManager Config");
        } catch (IOException e) {
            System.err.println("Error saving config: " + e.getMessage());
        }
    }

    // ── Colores de Fondo ───────────────────────────────────────
    
    public static Color bg()      { return darkMode ? new Color(18, 18, 18) : new Color(248, 248, 248); }
    public static Color bgWhite() { return darkMode ? new Color(28, 28, 28) : new Color(255, 255, 255); }
    public static Color bgHover() { return darkMode ? new Color(45, 45, 45) : new Color(240, 240, 240); }

    // ── Colores de Texto ───────────────────────────────────────
    
    public static Color text()      { return darkMode ? new Color(240, 240, 240) : new Color(20, 20, 20); }
    public static Color textMuted() { return darkMode ? new Color(150, 150, 150) : new Color(140, 140, 140); }
    public static Color textWhite() { return Color.WHITE; }

    // ── Bordes y Separadores ──────────────────────────────────
    
    public static Color border()      { return darkMode ? new Color(50, 50, 50)  : new Color(210, 210, 210); }
    public static Color borderFocus() { return darkMode ? new Color(120, 120, 120) : new Color(80, 80, 80); }

    // ── Acentos y Sidebar ──────────────────────────────────────
    
    public static Color sidebarBg() { return darkMode ? new Color(10, 10, 10) : new Color(30, 30, 30); }
    public static Color accent()    { return darkMode ? new Color(255, 255, 255) : new Color(30, 30, 30); }
    public static Color textOnAccent() { return darkMode ? new Color(10, 10, 10) : Color.WHITE; }
    public static Color accentDanger() { return new Color(220, 50, 50); }

    // ── Fuentes ────────────────────────────────────────────────
    public static final Font F_XS   = new Font("Segoe UI", Font.PLAIN, 10);
    public static final Font F_SM   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font F_BASE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font F_MD   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font F_LG   = new Font("Segoe UI", Font.PLAIN, 18);
    public static final Font F_BOLD = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font F_TITLE= new Font("Segoe UI", Font.PLAIN, 22);
}
