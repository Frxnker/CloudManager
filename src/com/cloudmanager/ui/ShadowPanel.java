package com.cloudmanager.ui;

import javax.swing.*;
import java.awt.*;

/** Panel sin sombra — solo un borde fino opcional. */
public class ShadowPanel extends JPanel {

    public ShadowPanel(int radius, int ignored) { setOpaque(true); }
    public ShadowPanel(LayoutManager l, int radius, int ignored) { super(l); setOpaque(true); }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}
