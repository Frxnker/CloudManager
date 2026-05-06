package com.cloudmanager.model;

public class Documento extends Elemento {
    
    // Atributos específicos de Documento
    private String contenido;
    private String formato;

    // Constructor
    public Documento(int id, String nombre, String propietario, String contenido, String formato) {
        super(id, nombre, propietario);
        this.contenido = contenido;
        this.formato = formato;
    }

    // Implementación del método abstracto
    @Override
    public void mostrarInformacion() {
        System.out.println("Documento: " + getNombre());
        System.out.println("Propietario: " + getPropietario());
        System.out.println("Fecha de Creación: " + getFechaCreacion());
        System.out.println("Formato: " + formato);
        System.out.println("Contenido: " + contenido);
    }

    // Getters y Setters
    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        this.formato = formato;
    }

    // toString
    @Override
    public String toString() {
        return super.toString() + ", Documento{formato='" + formato + "'}";
    }
}
