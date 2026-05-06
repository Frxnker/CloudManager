package com.cloudmanager.model;

import java.time.LocalDateTime;

/**
 * Clase base abstracta para todos los elementos del sistema.
 */
public abstract class Elemento {

    private int           id;
    private String        nombre;
    private String        propietario;
    private LocalDateTime fechaCreacion;
    private boolean       favorito;
    private boolean       eliminado;

    public Elemento(int id, String nombre, String propietario) {
        this(id, nombre, propietario, false, false);
    }

    public Elemento(int id, String nombre, String propietario, boolean favorito, boolean eliminado) {
        this.id            = id;
        this.nombre        = nombre;
        this.propietario   = propietario;
        this.fechaCreacion = LocalDateTime.now();
        this.favorito      = favorito;
        this.eliminado     = eliminado;
    }

    /** Devuelve el tipo de elemento como texto para mostrar en la tabla. */
    public abstract String getTipo();

    /** Devuelve el tamaño formateado (o "—" si no aplica). */
    public abstract String getTamanoFormateado();

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public int           getId()           { return id; }
    public void          setId(int id)     { this.id = id; }

    public String        getNombre()       { return nombre; }
    public void          setNombre(String n) { this.nombre = n; }

    public String        getPropietario()  { return propietario; }
    public void          setPropietario(String p) { this.propietario = p; }

    public LocalDateTime getFechaCreacion(){ return fechaCreacion; }
    public void          setFechaCreacion(LocalDateTime f) { this.fechaCreacion = f; }

    public boolean       isFavorito()      { return favorito; }
    public void          setFavorito(boolean f) { this.favorito = f; }

    public boolean       isEliminado()     { return eliminado; }
    public void          setEliminado(boolean e) { this.eliminado = e; }

    @Override
    public String toString() {
        return "Elemento{id=" + id + ", nombre='" + nombre + "', tipo=" + getTipo() + "}";
    }
}