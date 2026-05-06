package com.cloudmanager.model;

/**
 * Documento: archivo almacenado físicamente en el sistema.
 * Atributos propios: extensión y ruta física en disco.
 */
public class Documento extends Elemento {

    private String extension;   // "pdf", "docx", "jpg", …
    private String rutaFisica;  // ruta absoluta al archivo en storage/
    private long   tamano;      // bytes

    public Documento(int id, String nombre, String propietario,
                     String extension, String rutaFisica, long tamano,
                     boolean favorito, boolean eliminado) {
        super(id, nombre, propietario, favorito, eliminado);
        this.extension  = extension;
        this.rutaFisica = rutaFisica;
        this.tamano     = tamano;
    }

    @Override public String getTipo()             { return extension.toUpperCase(); }
    @Override public String getTamanoFormateado() { return fmtBytes(tamano); }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static String fmtBytes(long b) {
        if (b < 1024)          return b + " B";
        if (b < 1024 * 1024)   return String.format("%.0f KB", b / 1024.0);
        return                        String.format("%.1f MB", b / (1024.0 * 1024));
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getExtension()             { return extension; }
    public void   setExtension(String e)     { this.extension = e; }

    public String getRutaFisica()            { return rutaFisica; }
    public void   setRutaFisica(String r)    { this.rutaFisica = r; }

    public long   getTamano()               { return tamano; }
    public void   setTamano(long t)         { this.tamano = t; }
}
