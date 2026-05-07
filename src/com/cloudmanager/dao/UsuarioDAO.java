package com.cloudmanager.dao;

import java.sql.*;

/**
 * Data Access Object (DAO) para la gestión de usuarios en la base de datos.
 * Maneja las operaciones de registro y autenticación.
 */
public class UsuarioDAO {

    /**
     * Intenta autenticar a un usuario en el sistema.
     * @param nombre Nombre de usuario o email.
     * @param password Contraseña en texto plano.
     * @return El ID del usuario si es exitoso, -1 si falla.
     */

    // El login permite usar tanto el nombre de usuario como el email para autenticarse
    public int login(String nombre, String password) {
        String sql = "SELECT id FROM Usuarios WHERE (nombre = ? OR email = ?) AND password = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, nombre);
            ps.setString(3, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Registra un nuevo usuario en la base de datos.
     * @param nombre Nombre de usuario único.
     * @param email Correo electrónico único.
     * @param password Contraseña elegida.
     * @return true si el registro fue exitoso, false si el usuario/email ya existe.
     */

    // El registro verifica que el nombre de usuario no exista antes de insertar
    public boolean registrar(String nombre, String email, String password) {
        if (existeNombre(nombre)) return false;

        String sql = "INSERT INTO Usuarios (nombre, email, password) VALUES (?, ?, ?)";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre.trim());
            ps.setString(2, email.trim());
            ps.setString(3, password);
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    BackupManager.guardarDatosUsuario(rs.getInt(1));
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Obtiene el nombre de un usuario por su ID.
     */
    public String getNombreUsuario(int id) {
        String sql = "SELECT nombre FROM Usuarios WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("nombre");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /**
     * Obtiene los datos completos de un usuario para el backup.
     * Devuelve un array con [nombre, email, password].
     */
    public String[] getDatosCompletos(int id) {
        String sql = "SELECT nombre, email, password FROM Usuarios WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{rs.getString("nombre"), rs.getString("email"), rs.getString("password")};
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    /**
     * Verifica si un nombre de usuario ya está registrado.
     */
    private boolean existeNombre(String nombre) {
        String sql = "SELECT id FROM Usuarios WHERE nombre = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }
}