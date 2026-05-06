package com.cloudmanager.model;

/**
 * EnlaceExterno: apunta a una URL remota.
 */
public class EnlaceExterno extends Elemento {

    private String url;

    public EnlaceExterno(int id, String nombre, String propietario, String url) {
        super(id, nombre, propietario);
        this.url = url;
    }

    @Override public String getTipo()             { return "Link"; }
    @Override public String getTamanoFormateado() { return "—"; }

    public String getUrl()          { return url; }
    public void   setUrl(String u)  { this.url = u; }

    @Override public String toString() { return super.toString() + " → " + url; }
}
