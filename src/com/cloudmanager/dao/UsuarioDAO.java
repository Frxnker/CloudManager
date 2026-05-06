package com.cloudmanager.dao;

import java.util.HashMap;
import java.util.Map;

/**
 * DAO de usuarios en memoria.
 * Cuando haya BD, se sustituye el HashMap por consultas SQL.
 */
public class UsuarioDAO {

    // Almacén en memoria: username (minúsculas) → contraseña
    private static final Map<String, String> usuarios = new HashMap<>();

    // Usuario de demostración precargado
    static {
        usuarios.put("admin", "admin123");
    }

    /**
     * Intenta iniciar sesión.
     * @return true si las credenciales son correctas.
     */
    public boolean login(String username, String password) {
        if (username == null || password == null) return false;
        String stored = usuarios.get(username.trim().toLowerCase());
        return stored != null && stored.equals(password);
    }

    /**
     * Registra un nuevo usuario.
     * @return true si se creó correctamente, false si el usuario ya existe.
     */
    public boolean registrar(String username, String email, String password) {
        if (username == null || username.isBlank()) return false;
        String key = username.trim().toLowerCase();
        if (usuarios.containsKey(key)) return false;   // ya existe
        usuarios.put(key, password);
        return true;
    }

    /**
     * Comprueba si un nombre de usuario ya está registrado.
     */
    public boolean existeUsuario(String username) {
        if (username == null) return false;
        return usuarios.containsKey(username.trim().toLowerCase());
    }
}