package com.cloudmanager.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase de utilidad para gestionar la conexión con la base de datos MySQL.
 * Centraliza la configuración de acceso (URL, usuario y contraseña).
 */
public class DBConexion {

    // Configuración de la base de datos (puerto 3307 según entorno del usuario)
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
}
