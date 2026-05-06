import javax.swing.*;
import java.awt.*;

public class ShadowPanel extends JPanel {
    private final int radius;
    private final int shadowSize;
    private final Color shadowColor;

    public ShadowPanel(int radius, int shadowSize) {
        this.radius = radius;
        this.shadowSize = shadowSize;
        this.shadowColor = Theme.COLOR_SOMBRA;
        setOpaque(false);
    }

    public ShadowPanel(LayoutManager layout, int radius, int shadowSize) {
        super(layout);
        this.radius = radius;
        this.shadowSize = shadowSize;
        this.shadowColor = Theme.COLOR_SOMBRA;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Sombra (gradiente suave)
        int shadowX = shadowSize + 2;
        int shadowY = shadowSize + 2;
        for (int i = shadowSize; i > 0; i--) {
            g2.setColor(new Color(0, 0, 0, Math.max(0, 30 - i * 3)));
            g2.fillRoundRect(shadowX - i, shadowY - i, getWidth() - 4 + i * 2, 
                            getHeight() - 4 + i * 2, radius + i, radius + i);
        }

        // Fondo
        g2.setColor(getBackground());
        g2.fillRoundRect(shadowX - 1, shadowY - 1, getWidth() - shadowX - 1, 
                        getHeight() - shadowY - 1, radius, radius);

        // Borde sutil
        g2.setColor(Theme.COLOR_BORDE);
        g2.setStroke(new BasicStroke(0.5f));
        g2.drawRoundRect(shadowX - 1, shadowY - 1, getWidth() - shadowX - 2, 
                        getHeight() - shadowY - 2, radius, radius);

        g2.dispose();
        super.paintComponent(g);
    }
}
