package com.cloudmanager.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilidad de conexión a la base de datos MySQL.
 * Centraliza la cadena de conexión en un único lugar.
 */
public class DBConexion {

    private static final String URL  =
        "jdbc:mysql://localhost:3307/programacion" +
        "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "daw1b";
    private static final String PASS = "Daw1B$";

    static {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL driver not found", e);
        }
    }

    /** Devuelve una nueva conexión a la BD. El llamador debe cerrarla (try-with-resources). */
    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
