package com.cloudmanager.dao;

import com.cloudmanager.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO que gestiona las tablas Archivos y Carpetas con soporte para secciones.
 */
public class ElementoDAO {

    // ─────────────────────────────────────────────────────────────────────────
    // CONSULTAS BASE
    // ─────────────────────────────────────────────────────────────────────────

    private Documento mapDocumento(ResultSet rs, int usuarioId) throws SQLException {
        Documento d = new Documento(
                rs.getInt("id"),
                rs.getString("nombre"),
                String.valueOf(usuarioId),
                rs.getString("tipo"),
                null,
                rs.getLong("tamano"),
                rs.getBoolean("favorito"),
                rs.getBoolean("eliminado"));
        Timestamp ts = rs.getTimestamp("fecha_subida");
        if (ts != null)
            d.setFechaCreacion(ts.toLocalDateTime());
        return d;
    }

    private Carpeta mapCarpeta(ResultSet rs, int usuarioId) throws SQLException {
        Carpeta c = new Carpeta(
                rs.getInt("id"),
                rs.getString("nombre"),
                String.valueOf(usuarioId),
                rs.getBoolean("favorito"),
                rs.getBoolean("eliminado"));
        Timestamp ts = rs.getTimestamp("fecha_creacion");
        if (ts != null)
            c.setFechaCreacion(ts.toLocalDateTime());
        return c;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ARCHIVOS
    // ─────────────────────────────────────────────────────────────────────────

    public int guardarArchivo(String nombre, String tipo, long tamano, int usuarioId) {
        String sql = "INSERT INTO Archivos (nombre, tipo, tamano, fecha_subida, usuario_id, favorito, eliminado) " +
                "VALUES (?, ?, ?, NOW(), ?, 0, 0)";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setString(2, tipo);
            ps.setLong(3, tamano);
            ps.setInt(4, usuarioId);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next())
                return keys.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("[ElementoDAO.guardarArchivo] " + e.getMessage());
        }
        return -1;
    }

    public List<Documento> listarArchivos(int usuarioId, boolean soloFavoritos, boolean eliminado) {
        List<Documento> lista = new ArrayList<>();
        String sql = "SELECT * FROM Archivos WHERE usuario_id = ? AND eliminado = ?";
        if (soloFavoritos)
            sql += " AND favorito = 1";
        sql += " ORDER BY fecha_subida DESC";

        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setBoolean(2, eliminado);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapDocumento(rs, usuarioId));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("[ElementoDAO.listarArchivos] " + e.getMessage());
        }
        return lista;
    }

    public List<Documento> buscarArchivos(int usuarioId, String query) {
        List<Documento> lista = new ArrayList<>();
        String like = "%" + query.trim() + "%";
        String sql = "SELECT * FROM Archivos WHERE usuario_id = ? AND eliminado = 0 AND (nombre LIKE ? OR tipo LIKE ?) "
                +
                "ORDER BY fecha_subida DESC";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setString(2, like);
            ps.setString(3, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapDocumento(rs, usuarioId));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("[ElementoDAO.buscarArchivos] " + e.getMessage());
        }
        return lista;
    }

    public boolean renombrarArchivo(int id, String nuevoNombre) {
        String sql = "UPDATE Archivos SET nombre = ? WHERE id = ?";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ElementoDAO.renombrarArchivo] " + e.getMessage());
            return false;
        }
    }

    public boolean setEstadoArchivo(int id, String columna, boolean valor) {
        String sql = "UPDATE Archivos SET " + columna + " = ? WHERE id = ?";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, valor);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ElementoDAO.setEstadoArchivo] " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarArchivoFisico(int id) {
        String sql = "DELETE FROM Archivos WHERE id = ?";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ElementoDAO.eliminarArchivoFisico] " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CARPETAS
    // ─────────────────────────────────────────────────────────────────────────

    public int guardarCarpeta(String nombre, int usuarioId) {
        String sql = "INSERT INTO Carpetas (nombre, fecha_creacion, usuario_id, favorito, eliminado) VALUES (?, NOW(), ?, 0, 0)";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setInt(2, usuarioId);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next())
                return keys.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("[ElementoDAO.guardarCarpeta] " + e.getMessage());
        }
        return -1;
    }

    public List<Carpeta> listarCarpetas(int usuarioId, boolean soloFavoritos, boolean eliminado) {
        List<Carpeta> lista = new ArrayList<>();
        String sql = "SELECT * FROM Carpetas WHERE usuario_id = ? AND eliminado = ?";
        if (soloFavoritos)
            sql += " AND favorito = 1";
        sql += " ORDER BY nombre";

        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setBoolean(2, eliminado);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapCarpeta(rs, usuarioId));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("[ElementoDAO.listarCarpetas] " + e.getMessage());
        }
        return lista;
    }

    public boolean renombrarCarpeta(int id, String nuevoNombre) {
        String sql = "UPDATE Carpetas SET nombre = ? WHERE id = ?";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ElementoDAO.renombrarCarpeta] " + e.getMessage());
            return false;
        }
    }

    public boolean setEstadoCarpeta(int id, String columna, boolean valor) {
        String sql = "UPDATE Carpetas SET " + columna + " = ? WHERE id = ?";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, valor);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ElementoDAO.setEstadoCarpeta] " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarCarpetaFisica(int id) {
        String sql = "DELETE FROM Carpetas WHERE id = ?";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ElementoDAO.eliminarCarpetaFisica] " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // COMBINADO (SECCIONES)
    // ─────────────────────────────────────────────────────────────────────────

    public List<Elemento> listarSeccion(int usuarioId, String seccion) {
        List<Elemento> todo = new ArrayList<>();
        switch (seccion) {
            case "All files":
                todo.addAll(listarCarpetas(usuarioId, false, false));
                todo.addAll(listarArchivos(usuarioId, false, false));
                break;
            case "Favorites":
                todo.addAll(listarCarpetas(usuarioId, true, false));
                todo.addAll(listarArchivos(usuarioId, true, false));
                break;
            case "Recent":
                // Podríamos combinar y ordenar, o simplemente sacar los últimos N archivos
                todo.addAll(listarArchivos(usuarioId, false, false));
                // Opcional: ordenar por fecha y limitar
                todo.sort((a, b) -> b.getFechaCreacion().compareTo(a.getFechaCreacion()));
                if (todo.size() > 20)
                    todo = todo.subList(0, 20);
                break;
            case "Trash":
                todo.addAll(listarCarpetas(usuarioId, false, true));
                todo.addAll(listarArchivos(usuarioId, false, true));
                break;
        }
        return todo;
    }

    public List<Elemento> buscar(int usuarioId, String query) {
        List<Elemento> todo = new ArrayList<>();
        if (query == null || query.isBlank())
            return listarSeccion(usuarioId, "All files");
        String q = query.trim().toLowerCase();
        for (Carpeta c : listarCarpetas(usuarioId, false, false))
            if (c.getNombre().toLowerCase().contains(q))
                todo.add(c);
        todo.addAll(buscarArchivos(usuarioId, query));
        return todo;
    }
}
