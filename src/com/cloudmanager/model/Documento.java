package com.cloudmanager.model;

import java.time.LocalDateTime;

/**
 * Documento: Representa un archivo almacenado en el sistema.
 * Nota: Esta clase es similar a 'Archivo', se mantiene por compatibilidad.
 */
public class Documento extends Elemento {

    private String extension;
    private long tamano;

    public Documento(int id, String nombre, String extension, long tamano, LocalDateTime fecha) {
        super(id, nombre, fecha);
        this.extension = extension;
        this.tamano = tamano;
    }

    // El tipo se determina por la extensión del archivo
    @Override
    public String getTipo() {
        return extension.toUpperCase();
    }

    // Calcula y devuelve el tamaño en un formato legible (B, KB, MB)
    @Override
    public String getTamanoFormateado() {
        if (tamano < 1024) return tamano + " B";
        if (tamano < 1024 * 1024) return String.format("%.1f KB", tamano / 1024.0);
        return String.format("%.1f MB", tamano / (1024.0 * 1024.0));
    }
}
