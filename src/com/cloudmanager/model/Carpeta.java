package com.cloudmanager.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Carpeta: puede contener otros Elementos (Documentos, otras Carpetas, EnlacesExternos).
 */
public class Carpeta extends Elemento {

    private List<Elemento> elementos;

    public Carpeta(int id, String nombre, String propietario, boolean favorito, boolean eliminado) {
        super(id, nombre, propietario, favorito, eliminado);
        this.elementos = new ArrayList<>();
    }

    @Override public String getTipo()             { return "Folder"; }
    @Override public String getTamañoFormateado() { return elementos.size() + " items"; }

    public void      agregar(Elemento e)  { elementos.add(e); }
    public void      eliminar(Elemento e) { elementos.remove(e); }
    public List<Elemento> getElementos()  { return elementos; }
}
