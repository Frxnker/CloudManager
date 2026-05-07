package com.cloudmanager;

import com.cloudmanager.dao.DBConexion;
import com.cloudmanager.gui.RegistroGUI;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Clase principal que arranca la aplicación CloudManager.
 */
public class Main {

    /**
     * Punto de entrada principal. Inicia la interfaz de registro en el hilo de Swing.
     */
    public static void main(String[] args) {
        // Si la base de datos no está disponible, avisar al usuario y no iniciar la aplicación.
        if (!DBConexion.estaDisponible()) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "No se puede conectar con la base de datos. Comprueba que el contenedor MySQL esté iniciado.",
                    "Error de conexión",
                    JOptionPane.ERROR_MESSAGE
            ));
            return;
        }

        // Cargar backups de ficheros a la base de datos (por si Docker se reinició)
        com.cloudmanager.dao.BackupManager.cargarTodosLosDatos();

        // Iniciar la interfaz gráfica de registro en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> {
            RegistroGUI ventanaRegistro = new RegistroGUI();
            ventanaRegistro.setVisible(true);
        });
    }
}
