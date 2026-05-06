package com.cloudmanager.model;

import java.time.LocalDateTime;

public abstract class Elemento {

    // Atributos
    private int id;
    private String nombre;
    private String propietario;
    private LocalDateTime fechaCreacion;

    // Constructor
    public Elemento(int id, String nombre, String propietario) {
        this.id = id;
        this.nombre = nombre;
        this.propietario = propietario;
        this.fechaCreacion = LocalDateTime.now();
    }

    // Método abstracto que cada hijo implementará a su manera
    public abstract void mostrarInformacion();

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPropietario() { return propietario; }
    public void setPropietario(String propietario) { this.propietario = propietario; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    // toString
    @Override
    public String toString() {
        return "Elemento{id=" + id + ", nombre='" + nombre + "', propietario='" + propietario + "'}";
    }
}