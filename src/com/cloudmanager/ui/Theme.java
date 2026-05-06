package com.cloudmanager.ui;

import java.awt.*;

/**
 * Tema visual minimalista — basado en escala de grises estricta.
 * Sin colores, sin sombras, sin gradientes.
 */
public class Theme {

    // ── Fondo ──────────────────────────────────────────────────
    public static final Color BG            = new Color(248, 248, 248); // casi blanco
    public static final Color BG_WHITE      = new Color(255, 255, 255);
    public static final Color BG_HOVER      = new Color(240, 240, 240);

    // ── Texto ──────────────────────────────────────────────────
    public static final Color TEXT          = new Color(20, 20, 20);   // casi negro
    public static final Color TEXT_MUTED    = new Color(140, 140, 140);
    public static final Color TEXT_WHITE    = Color.WHITE;

    // ── Bordes ─────────────────────────────────────────────────
    public static final Color BORDER        = new Color(210, 210, 210); // gris claro
    public static final Color BORDER_FOCUS  = new Color(80, 80, 80);   // gris oscuro al enfocar

    // ── Acento (Un solo color de acción) ───────────────────────
    public static final Color ACCENT        = new Color(30, 30, 30);   // negro casi puro
    public static final Color ACCENT_DANGER = new Color(180, 0, 0);    // rojo sobrio

    // ── Fuentes ────────────────────────────────────────────────
    public static final Font  F_XS   = new Font("Segoe UI", Font.PLAIN, 10);
    public static final Font  F_SM   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font  F_BASE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font  F_MD   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font  F_LG   = new Font("Segoe UI", Font.PLAIN, 18);
    public static final Font  F_BOLD = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font  F_TITLE= new Font("Segoe UI", Font.PLAIN, 22);
}
