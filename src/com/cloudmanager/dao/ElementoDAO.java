package com.cloudmanager.dao;

import com.cloudmanager.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para la gestión de archivos y carpetas.
 * Implementa toda la lógica CRUD y filtrado (Favoritos, Papelera, Búsqueda).
 */
public class ElementoDAO {

    /**
     * Lista los elementos según la sección seleccionada en la UI.
     * @param usuarioId ID del usuario propietario.
     * @param seccion Nombre de la sección ("Papelera", "Favoritos", etc.).
     * @return Lista de objetos Elemento (Archivos o Carpetas).
     */

    // Según la sección, aplicar diferentes filtros al listar los elementos
    public List<Elemento> listarSeccion(int usuarioId, String seccion) {
        List<Elemento> lista = new ArrayList<>();
        boolean soloFavoritos = seccion.equals("Favoritos");
        boolean enPapelera = seccion.equals("Papelera");
        boolean reciente = seccion.equals("Recientes");

        lista.addAll(listarArchivos(usuarioId, soloFavoritos, enPapelera, reciente));
        lista.addAll(listarCarpetas(usuarioId, soloFavoritos, enPapelera, reciente));
        return lista;
    }

    /**
     * Obtiene archivos de la base de datos aplicando filtros de estado.
     */
    private List<Archivo> listarArchivos(int uId, boolean fav, boolean trash, boolean rec) {
        List<Archivo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Archivos WHERE usuario_id = ? AND eliminado = ?";
        if (fav) sql += " AND favorito = 1";
        if (rec) sql += " ORDER BY fecha_subida DESC LIMIT 10";

        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uId);
            ps.setInt(2, trash ? 1 : 0);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Archivo a = new Archivo(rs.getInt("id"), rs.getString("nombre"),
                                        rs.getString("tipo"), rs.getLong("tamano"),
                                        rs.getTimestamp("fecha_subida").toLocalDateTime());
                a.setFavorito(rs.getBoolean("favorito"));
                lista.add(a);
            }
        } catch (SQLException e) {
            System.err.println("[ElementoDAO.listarArchivos] " + e.getMessage());
        }
        return lista;
    }

    private List<Carpeta> listarCarpetas(int uId, boolean fav, boolean trash, boolean rec) {
        List<Carpeta> lista = new ArrayList<>();
        String sql = "SELECT * FROM Carpetas WHERE usuario_id = ? AND eliminado = ?";
        if (fav) sql += " AND favorito = 1";
        if (rec) sql += " ORDER BY fecha_creacion DESC LIMIT 5";

        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uId);
            ps.setInt(2, trash ? 1 : 0);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Carpeta c = new Carpeta(rs.getInt("id"), rs.getString("nombre"),
                                        rs.getTimestamp("fecha_creacion").toLocalDateTime());
                c.setFavorito(rs.getBoolean("favorito"));
                lista.add(c);
            }
        } catch (SQLException e) {
            System.err.println("[ElementoDAO.listarCarpetas] " + e.getMessage());
        }
        return lista;
    }

    /**
     * Guarda los metadatos de un archivo recién subido.
     */
    public void guardarArchivo(String nombre, String tipo, long tamano, int uId) {
        String sql = "INSERT INTO Archivos (nombre, tipo, tamano, fecha_subida, usuario_id) VALUES (?,?,?,?,?)";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, tipo);
            ps.setLong(3, tamano);
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(5, uId);
            ps.executeUpdate();
            BackupManager.guardarDatosUsuario(uId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Crea una nueva carpeta en la base de datos.
     */
    public void guardarCarpeta(String nombre, int uId) {
        String sql = "INSERT INTO Carpetas (nombre, fecha_creacion, usuario_id) VALUES (?,?,?)";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(3, uId);
            ps.executeUpdate();
            BackupManager.guardarDatosUsuario(uId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ── Métodos de Actualización de Estado (Favorito, Eliminado, Renombrar) ──

    public void setEstadoArchivo(int id, String columna, boolean valor) {
        String sql = "UPDATE Archivos SET " + columna + " = ? WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, valor ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
            BackupManager.guardarDatosUsuario(getUsuarioIdDeArchivo(id));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void setEstadoCarpeta(int id, String columna, boolean valor) {
        String sql = "UPDATE Carpetas SET " + columna + " = ? WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, valor ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
            BackupManager.guardarDatosUsuario(getUsuarioIdDeCarpeta(id));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void renombrarArchivo(int id, String nuevoNombre) {
        String sql = "UPDATE Archivos SET nombre = ? WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setInt(2, id);
            ps.executeUpdate();
            BackupManager.guardarDatosUsuario(getUsuarioIdDeArchivo(id));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void renombrarCarpeta(int id, String nuevoNombre) {
        String sql = "UPDATE Carpetas SET nombre = ? WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setInt(2, id);
            ps.executeUpdate();
            BackupManager.guardarDatosUsuario(getUsuarioIdDeCarpeta(id));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * Elimina definitivamente un archivo de la base de datos.
     */
    public void eliminarArchivoFisico(int id) {
        String sql = "DELETE FROM Archivos WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int uId = getUsuarioIdDeArchivo(id);
            ps.setInt(1, id);
            ps.executeUpdate();
            if (uId != -1) BackupManager.guardarDatosUsuario(uId);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * Elimina definitivamente una carpeta de la base de datos.
     */
    public void eliminarCarpetaFisica(int id) {
        String sql = "DELETE FROM Carpetas WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int uId = getUsuarioIdDeCarpeta(id);
            ps.setInt(1, id);
            ps.executeUpdate();
            if (uId != -1) BackupManager.guardarDatosUsuario(uId);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * Busca elementos que coincidan con un criterio de texto.
     */
    public List<Elemento> listarTodo(int uId) {
        List<Elemento> lista = new ArrayList<>();
        String sqlA = "SELECT * FROM Archivos WHERE usuario_id = ?";
        String sqlC = "SELECT * FROM Carpetas WHERE usuario_id = ?";

        try (Connection conn = DBConexion.get()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlA)) {
                ps.setInt(1, uId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Archivo a = new Archivo(rs.getInt("id"), rs.getString("nombre"),
                                            rs.getString("tipo"), rs.getLong("tamano"),
                                            rs.getTimestamp("fecha_subida").toLocalDateTime());
                    a.setFavorito(rs.getBoolean("favorito"));
                    lista.add(a);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlC)) {
                ps.setInt(1, uId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Carpeta c = new Carpeta(rs.getInt("id"), rs.getString("nombre"),
                                            rs.getTimestamp("fecha_creacion").toLocalDateTime());
                    c.setFavorito(rs.getBoolean("favorito"));
                    lista.add(c);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    /**
     * Busca elementos que coincidan con un criterio de texto.
     */
    public List<Elemento> buscar(int uId, String query) {
        List<Elemento> lista = new ArrayList<>();
        String q = "%" + query + "%";
        
        String sqlA = "SELECT * FROM Archivos WHERE usuario_id = ? AND nombre LIKE ? AND eliminado = 0";
        String sqlC = "SELECT * FROM Carpetas WHERE usuario_id = ? AND nombre LIKE ? AND eliminado = 0";

        try (Connection conn = DBConexion.get()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlA)) {
                ps.setInt(1, uId); ps.setString(2, q);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Archivo a = new Archivo(rs.getInt("id"), rs.getString("nombre"),
                                            rs.getString("tipo"), rs.getLong("tamano"),
                                            rs.getTimestamp("fecha_subida").toLocalDateTime());
                    a.setFavorito(rs.getBoolean("favorito"));
                    lista.add(a);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlC)) {
                ps.setInt(1, uId); ps.setString(2, q);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Carpeta c = new Carpeta(rs.getInt("id"), rs.getString("nombre"),
                                            rs.getTimestamp("fecha_creacion").toLocalDateTime());
                    c.setFavorito(rs.getBoolean("favorito"));
                    lista.add(c);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    // ── Métodos auxiliares para Backups ──

    private int getUsuarioIdDeArchivo(int id) {
        String sql = "SELECT usuario_id FROM Archivos WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("usuario_id");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private int getUsuarioIdDeCarpeta(int id) {
        String sql = "SELECT usuario_id FROM Carpetas WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("usuario_id");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }
}
