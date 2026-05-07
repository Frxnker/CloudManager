package com.cloudmanager.ui;

import javax.swing.*;
import java.awt.*;

/** Panel sin sombra — solo un borde fino opcional. */
public class ShadowPanel extends JPanel {

    // Constructores para crear un panel con sombra (el segundo parámetro es ignorado, solo para mantener la firma similar a RoundedPanel)
    public ShadowPanel(int radius, int ignored) { 
        setOpaque(true); 
    }

    public ShadowPanel(LayoutManager l, int radius, int ignored) { 
        super(l); setOpaque(true); 
    }

    // Sobrescribe el método de pintura para dibujar un fondo sólido (sin sombra)
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}
