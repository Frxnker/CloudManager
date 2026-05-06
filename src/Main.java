import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RegistroGUI ventanaRegistro = new RegistroGUI();
            ventanaRegistro.setVisible(true);
        });
    }
}
