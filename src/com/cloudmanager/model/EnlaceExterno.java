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

    @Override
    public String getTipo() {
        return "Enlace";
    }

    @Override
    public String getTamanoFormateado() {
        return "--";
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
