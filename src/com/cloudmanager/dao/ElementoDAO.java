package com.cloudmanager.dao;

import com.cloudmanager.model.Elemento;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ElementoDAO {
    

    public void guardarElemento(Elemento elemento) {

        final String URL = "jdbc:mysql://localhost:3307/programacion";
        final String USER = "daw1b";
        final String PASS = "Daw1B$";

        String sql = "INSERT INTO elementos (id, nombre, propietario, fecha_creacion) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, elemento.getId());
            stmt.setString(2, elemento.getNombre());
            stmt.setString(3, elemento.getPropietario());
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(elemento.getFechaCreacion()));

            stmt.executeUpdate();
            System.out.println("Elemento guardado correctamente.");

        } catch (SQLException e) {
            e.printStackTrace();
        }

    }
}
