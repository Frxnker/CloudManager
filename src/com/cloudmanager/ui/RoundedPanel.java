package com.cloudmanager.ui;

import javax.swing.*;
import java.awt.*;

/** Panel redondeado simple, sin sombras. */
public class RoundedPanel extends JPanel {
    private final int r;

    // Constructores para crear un panel redondeado con un radio específico
    public RoundedPanel(int r) { 
        this.r = r; setOpaque(false); 
    }

    public RoundedPanel(LayoutManager l, int r) { 
        super(l); this.r = r; setOpaque(false); 
    }

    // Sobrescribe el método de pintura para dibujar un rectángulo redondeado como fondo
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), r, r);
        g2.dispose();
        super.paintComponent(g);
    }
}
