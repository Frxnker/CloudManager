package com.cloudmanager.model;

public class Archivo extends Elemento {

    // Atributos específicos de Archivo
    private long tamaño; // en bytes
    private String tipo; // por ejemplo, "txt", "pdf", "jpg"

    // Constructor
    public Archivo(int id, String nombre, String propietario, long tamaño, String tipo) {
        super(id, nombre, propietario);
        this.tamaño = tamaño;
        this.tipo = tipo;
    }

    // Implementación del método abstracto
    @Override
    public void mostrarInformacion() {
        System.out.println("Archivo: " + getNombre());
        System.out.println("Propietario: " + getPropietario());
        System.out.println("Tamaño: " + tamaño + " bytes");
        System.out.println("Tipo: " + tipo);
        System.out.println("Fecha de Creación: " + getFechaCreacion());
    }

    // Getters y Setters
    public long getTamaño() {
        return tamaño;
    }

    public void setTamaño(long tamaño) {
        this.tamaño = tamaño;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    // toString
    @Override
    public String toString() {
        return super.toString() + ", tamaño=" + tamaño + ", tipo='" + tipo + "'";
    }
    
}
