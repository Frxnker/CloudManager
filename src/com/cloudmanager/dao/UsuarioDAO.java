package com.cloudmanager.dao;

import java.sql.*;

/**
 * DAO de la tabla Usuarios.
 * Todas las operaciones van directamente a MySQL — sin colecciones en memoria.
 */
public class UsuarioDAO {

    /**
     * Intenta iniciar sesión comparando nombre+password directamente en la BD.
     * @return id del usuario si las credenciales son correctas, -1 si fallan.
     */
    public int login(String nombre, String password) {
        String sql = "SELECT id FROM Usuarios WHERE nombre = ? AND password = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO.login] " + e.getMessage());
        }
        return -1;
    }

    /**
     * Registra un nuevo usuario en la BD.
     * @return true si se insertó correctamente.
     */
    public boolean registrar(String nombre, String email, String password) {
        // Comprobar que el nombre no existe ya
        if (existeNombre(nombre)) return false;

        String sql = "INSERT INTO Usuarios (nombre, email, password) VALUES (?, ?, ?)";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            ps.setString(2, email.trim());
            ps.setString(3, password);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO.registrar] " + e.getMessage());
            return false;
        }
    }

    /**
     * Comprueba si un nombre de usuario ya existe en la BD.
     */
    public boolean existeNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM Usuarios WHERE nombre = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO.existeNombre] " + e.getMessage());
        }
        return false;
    }

    /**
     * Obtiene el nombre de usuario por ID.
     */
    public String getNombre(int id) {
        String sql = "SELECT nombre FROM Usuarios WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("nombre");
        } catch (SQLException e) {
            System.err.println("[UsuarioDAO.getNombre] " + e.getMessage());
        }
        return "Unknown";
    }
}