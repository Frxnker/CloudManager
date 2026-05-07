package com.cloudmanager.model;

import java.time.LocalDateTime;

/**
 * Representa un contenedor de archivos en el sistema.
 */
public class Carpeta extends Elemento {

    public Carpeta(int id, String nombre, LocalDateTime fecha) {
        super(id, nombre, fecha);
    }

    // El tipo de una carpeta es siempre "Carpeta"
    @Override
    public String getTipo() {
        return "Carpeta";
    }

    // Las carpetas no tienen un tamaño individual, se muestra como "--"
    @Override
    public String getTamanoFormateado() {
        return "--";
    }
}
