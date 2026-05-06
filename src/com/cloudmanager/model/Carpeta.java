package com.cloudmanager.model;

import java.util.ArrayList;
import java.util.List;

public class Carpeta extends Elemento {

    // Atributos específicos de Carpeta
    private List<Elemento> elementos;

    // Constructor
    public Carpeta(int id, String nombre, String propietario) {
        super(id, nombre, propietario);
        this.elementos = new ArrayList<>();
    }

    // Método para agregar un elemento a la carpeta
    public void agregarElemento(Elemento elemento) {
        elementos.add(elemento);
    }

    // Método para mostrar información de la carpeta y sus elementos
    @Override
    public void mostrarInformacion() {
        System.out.println("Carpeta: " + getNombre() + " (Propietario: " + getPropietario() + ")");
        System.out.println("Elementos en la carpeta:");
        for (Elemento elemento : elementos) {
            System.out.println("- " + elemento.getNombre());
        }
    }
}
