package com.cloudmanager.model;

/**
 * Documento: archivo almacenado físicamente en el sistema.
 * Atributos propios: extensión y ruta física en disco.
 */
public class Documento extends Elemento {

    private String extension;   // "pdf", "docx", "jpg", …
    private String rutaFisica;  // ruta absoluta al archivo en storage/
    private long   tamaño;      // bytes

    public Documento(int id, String nombre, String propietario,
                     String extension, String rutaFisica, long tamaño,
                     boolean favorito, boolean eliminado) {
        super(id, nombre, propietario, favorito, eliminado);
        this.extension  = extension;
        this.rutaFisica = rutaFisica;
        this.tamaño     = tamaño;
    }

    @Override public String getTipo()             { return extension.toUpperCase(); }
    @Override public String getTamañoFormateado() { return fmtBytes(tamaño); }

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

    public long   getTamaño()               { return tamaño; }
    public void   setTamaño(long t)         { this.tamaño = t; }
}
