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
     * @param parentId ID de la carpeta actual (null para raíz).
     * @return Lista de objetos Elemento (Archivos o Carpetas).
     */
    public List<Elemento> listarSeccion(int usuarioId, String seccion, Integer parentId) {
        List<Elemento> lista = new ArrayList<>();
        boolean soloFavoritos = seccion.equals("Favoritos");
        boolean enPapelera = seccion.equals("Papelera");
        boolean reciente = seccion.equals("Recientes");

        // Si es "Favoritos" o "Recientes", ignoramos la carpeta actual y mostramos todo el global
        if (soloFavoritos || reciente || enPapelera) {
            lista.addAll(listarArchivos(usuarioId, soloFavoritos, enPapelera, reciente, null));
            lista.addAll(listarCarpetas(usuarioId, soloFavoritos, enPapelera, reciente, null));
        } else {
            // "Todos los archivos" respeta la jerarquía
            lista.addAll(listarArchivos(usuarioId, false, false, false, parentId));
            lista.addAll(listarCarpetas(usuarioId, false, false, false, parentId));
        }
        return lista;
    }

    private List<Archivo> listarArchivos(int uId, boolean fav, boolean trash, boolean rec, Integer parentId) {
        List<Archivo> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Archivos WHERE usuario_id = ? AND eliminado = ?");
        
        if (fav) sql.append(" AND favorito = 1");
        else if (!trash && !rec) {
            if (parentId == null) sql.append(" AND carpeta_id IS NULL");
            else sql.append(" AND carpeta_id = ").append(parentId);
        }

        if (rec) sql.append(" ORDER BY fecha_subida DESC LIMIT 10");

        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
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
        } catch (SQLException e) { System.err.println("[ElementoDAO.listarArchivos] " + e.getMessage()); }
        return lista;
    }

    private List<Carpeta> listarCarpetas(int uId, boolean fav, boolean trash, boolean rec, Integer parentId) {
        List<Carpeta> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Carpetas WHERE usuario_id = ? AND eliminado = ?");
        
        if (fav) sql.append(" AND favorito = 1");
        else if (!trash && !rec) {
            if (parentId == null) sql.append(" AND padre_id IS NULL");
            else sql.append(" AND padre_id = ").append(parentId);
        }

        if (rec) sql.append(" ORDER BY fecha_creacion DESC LIMIT 5");

        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, uId);
            ps.setInt(2, trash ? 1 : 0);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Carpeta c = new Carpeta(rs.getInt("id"), rs.getString("nombre"),
                                        rs.getTimestamp("fecha_creacion").toLocalDateTime());
                c.setFavorito(rs.getBoolean("favorito"));
                lista.add(c);
            }
        } catch (SQLException e) { System.err.println("[ElementoDAO.listarCarpetas] " + e.getMessage()); }
        return lista;
    }

    public void guardarArchivo(String nombre, String tipo, long tamano, int uId, Integer parentId) {
        String sql = "INSERT INTO Archivos (nombre, tipo, tamano, fecha_subida, usuario_id, carpeta_id) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, tipo);
            ps.setLong(3, tamano);
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(5, uId);
            if (parentId == null) ps.setNull(6, Types.INTEGER);
            else ps.setInt(6, parentId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void guardarCarpeta(String nombre, int uId, Integer parentId) {
        String sql = "INSERT INTO Carpetas (nombre, fecha_creacion, usuario_id, padre_id) VALUES (?,?,?,?)";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(3, uId);
            if (parentId == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, parentId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getNombreCarpeta(int id) {
        String sql = "SELECT nombre FROM Carpetas WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("nombre");
        } catch (SQLException e) { e.printStackTrace(); }
        return "Carpeta";
    }

    public Integer getPadreId(int id) {
        String sql = "SELECT padre_id FROM Carpetas WHERE id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int pid = rs.getInt("padre_id");
                return rs.wasNull() ? null : pid;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // ── Métodos de Actualización de Estado (Favorito, Eliminado, Renombrar) ──
    public void setEstadoArchivo(int id, String columna, boolean valor, int uId) {
        String sql = "UPDATE Archivos SET " + columna + " = ? WHERE id = ? AND usuario_id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, valor ? 1 : 0);
            ps.setInt(2, id);
            ps.setInt(3, uId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void setEstadoCarpeta(int id, String columna, boolean valor, int uId) {
        String sql = "UPDATE Carpetas SET " + columna + " = ? WHERE id = ? AND usuario_id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, valor ? 1 : 0);
            ps.setInt(2, id);
            ps.setInt(3, uId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void renombrarArchivo(int id, String nuevoNombre, int uId) {
        String sql = "UPDATE Archivos SET nombre = ? WHERE id = ? AND usuario_id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setInt(2, id);
            ps.setInt(3, uId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void renombrarCarpeta(int id, String nuevoNombre, int uId) {
        String sql = "UPDATE Carpetas SET nombre = ? WHERE id = ? AND usuario_id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setInt(2, id);
            ps.setInt(3, uId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void eliminarArchivoFisico(int id, int uId) {
        String sql = "DELETE FROM Archivos WHERE id = ? AND usuario_id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, uId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void eliminarCarpetaFisica(int id, int uId) {
        String sql = "DELETE FROM Carpetas WHERE id = ? AND usuario_id = ?";
        try (Connection conn = DBConexion.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, uId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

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

}
