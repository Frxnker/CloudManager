package com.cloudmanager.model;

import java.time.LocalDateTime;

/**
 * EnlaceExterno: Representa un acceso directo a una URL remota.
 */
public class EnlaceExterno extends Elemento {

    private String url;

    public EnlaceExterno(int id, String nombre, String url, LocalDateTime fecha) {
        super(id, nombre, fecha);
        this.url = url;
    }

    // El tipo de un enlace externo es siempre "Enlace"
    @Override
    public String getTipo() {
        return "Enlace";
    }

    // Los enlaces externos no tienen un tamaño individual, se muestra como "--"
    @Override
    public String getTamanoFormateado() {
        return "--";
    }

    // Getters y Setters para la URL
    public String getUrl() {
         return url; 
    }

    public void setUrl(String url) { 
        this.url = url; 
    }
}
