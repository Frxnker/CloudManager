package com.cloudmanager.model;

public class EnlaceExterno extends Elemento {
    
    // Atributos específicos de EnlaceExterno
    private String url;

    // Constructor
    public EnlaceExterno(int id, String nombre, String propietario, String url) {
        super(id, nombre, propietario);
        this.url = url;
    }

    // Implementación del método abstracto
    @Override
    public void mostrarInformacion() {
        System.out.println("Enlace Externo: " + getNombre());
        System.out.println("Propietario: " + getPropietario());
        System.out.println("Fecha de Creación: " + getFechaCreacion());
        System.out.println("URL: " + url);
    }

    // Getters y Setters
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    // toString
    @Override
    public String toString() {
        return super.toString() + ", EnlaceExterno{url='" + url + "'}";
    }
    
}
