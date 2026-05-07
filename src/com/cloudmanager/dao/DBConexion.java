package com.cloudmanager.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase de utilidad para gestionar la conexión con la base de datos MySQL.
 * Centraliza la configuración de acceso (URL, usuario y contraseña).
 */
public class DBConexion {

    // Configuración de la base de datos
    private static final String URL  = "jdbc:mysql://localhost:3307/programacion";
    private static final String USER = "daw1b";
    private static final String PASS = "Daw1B$";

    /**
     * Establece y devuelve una conexión activa con el servidor MySQL.
     * @return Connection objeto de conexión.
     * @throws SQLException si ocurre un error al conectar.
     */
    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /**
     * Verifica si la base de datos está accesible.
     * @return true si se puede establecer conexión, false en caso contrario.
     */
    public static boolean estaDisponible() {
        try (Connection conn = get()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
