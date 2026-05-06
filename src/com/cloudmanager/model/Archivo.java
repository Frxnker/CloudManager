package com.cloudmanager.model;

/**
 * Archivo genérico (imagen, binario, etc.) cuyo tipo no es "documento" de texto.
 * Alternativa a Documento para archivos sin extensión conocida.
 */
public class Archivo extends Elemento {

    private long   tamano;
    private String tipo;      // MIME simplificado o extensión

    public Archivo(int id, String nombre, String propietario, long tamano, String tipo) {
        super(id, nombre, propietario);
        this.tamano = tamano;
        this.tipo   = tipo;
    }

    @Override public String getTipo()             { return tipo; }
    @Override public String getTamanoFormateado() { return fmtBytes(tamano); }

    private static String fmtBytes(long b) {
        if (b < 1024)         return b + " B";
        if (b < 1024 * 1024)  return String.format("%.0f KB", b / 1024.0);
        return                       String.format("%.1f MB", b / (1024.0 * 1024));
    }

    public long   getTamano()          { return tamano; }
    public void   setTamano(long t)    { this.tamano = t; }
    public String getTipoRaw()         { return tipo; }
    public void   setTipoRaw(String t) { this.tipo = t; }
}
