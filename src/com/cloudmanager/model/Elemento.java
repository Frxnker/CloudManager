package com.cloudmanager.model;

import java.time.LocalDateTime;

/**
 * Clase abstracta que representa un elemento base del sistema (Archivo o Carpeta).
 * Define los atributos comunes como ID, nombre y fecha.
 */
public abstract class Elemento {
    protected int id;
    protected String nombre;
    protected LocalDateTime fechaCreacion;
    protected boolean favorito = false;

    public Elemento(int id, String nombre, LocalDateTime fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.fechaCreacion = fechaCreacion;
    }

    // Getters y Setters
    public int getId() { 
        return id; 
    }

    public String getNombre() { 
        return nombre; 
    }
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public LocalDateTime getFechaCreacion() { 
        return fechaCreacion; 
    }
    
    public boolean isFavorito() { 
        return favorito; 
    }

    public void setFavorito(boolean favorito) { 
        this.favorito = favorito; 
    }

    /**
     * Devuelve el tipo de elemento como cadena para la UI.
     */
    public abstract String getTipo();

    /**
     * Devuelve el tamaño formateado (ej: "4.5 KB").
     */
    public abstract String getTamanoFormateado();
}