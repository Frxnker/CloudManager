package com.cloudmanager.dao;

import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Gestiona el respaldo y recuperación de datos mediante ficheros locales.
 * Esto asegura la persistencia incluso si la base de datos de Docker se borra.
 */
public class BackupManager {

    // Directorio donde se almacenarán los backups
    private static final String BACKUP_DIR = "backups";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // Crear el directorio de backups si no existe
    static {
        try {
            Files.createDirectories(Paths.get(BACKUP_DIR));
        } catch (IOException e) {
            System.err.println("Error al crear directorio de backups: " + e.getMessage());
        }
    }

    /**
     * Guarda toda la información de un usuario y sus archivos en un fichero.
     */
    public static void guardarDatosUsuario(int usuarioId) {
        UsuarioDAO uDao = new UsuarioDAO();
        String nombre = uDao.getNombreUsuario(usuarioId);
        if (nombre == null)
            return;

        String[] datos = uDao.getDatosCompletos(usuarioId);
        if (datos == null)
            return;

        File backupFile = new File(BACKUP_DIR, nombre + ".txt");

        try (PrintWriter out = new PrintWriter(new FileWriter(backupFile))) {
            // Guardar datos del usuario
            out.println("USER:" + datos[0] + "|" + datos[1] + "|" + datos[2]);

            // Guardar todos los elementos (activos y en papelera)
            String sqlA = "SELECT * FROM Archivos WHERE usuario_id = ?";
            String sqlC = "SELECT * FROM Carpetas WHERE usuario_id = ?";

            try (Connection conn = DBConexion.get()) {
                // Archivos
                try (PreparedStatement ps = conn.prepareStatement(sqlA)) {
                    ps.setInt(1, usuarioId);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        out.println("FILE:" + rs.getString("nombre") + "|" + rs.getString("tipo") + "|" +
                                rs.getLong("tamano") + "|" +
                                rs.getTimestamp("fecha_subida").toLocalDateTime().format(FORMATTER) + "|" +
                                (rs.getBoolean("favorito") ? "1" : "0") + "|" +
                                (rs.getBoolean("eliminado") ? "1" : "0"));
                    }
                }
                // Carpetas
                try (PreparedStatement ps = conn.prepareStatement(sqlC)) {
                    ps.setInt(1, usuarioId);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        out.println("DIR:" + rs.getString("nombre") + "|" +
                                rs.getTimestamp("fecha_creacion").toLocalDateTime().format(FORMATTER) + "|" +
                                (rs.getBoolean("favorito") ? "1" : "0") + "|" +
                                (rs.getBoolean("eliminado") ? "1" : "0"));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Carga todos los ficheros de backup en la base de datos.
     */
    public static void cargarTodosLosDatos() {
        File folder = new File(BACKUP_DIR);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".txt"));

        if (files == null)
            return;

        for (File f : files) {
            restaurarDesdeFichero(f);
        }
    }

    // Restaura los datos de un fichero específico a la base de datos
    private static void restaurarDesdeFichero(File file) {
        // Para cada fichero, leer línea por línea e insertar en la base de datos
        UsuarioDAO uDao = new UsuarioDAO();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int currentUserId = -1;

            // Leer el fichero línea por línea
            while ((line = br.readLine()) != null) {
                if (line.startsWith("USER:")) {
                    String[] p = line.substring(5).split("\\|");
                    if (p.length < 3)
                        continue;
                    String nombre = p[0];
                    String email = p[1];
                    String pass = p[2];

                    // Intentar registrar (si ya existe no hará nada)
                    uDao.registrar(nombre, email, pass);
                    currentUserId = uDao.login(nombre, pass);

                // Si es un archivo o carpeta, insertarlo solo si no existe (para evitar duplicados)
                } else if (line.startsWith("FILE:") && currentUserId != -1) {
                    String[] p = line.substring(5).split("\\|");
                    if (p.length < 6)
                        continue;
                    String nombre = p[0];
                    String tipo = p[1];
                    long tamano = Long.parseLong(p[2]);
                    LocalDateTime fecha = LocalDateTime.parse(p[3], FORMATTER);
                    boolean fav = p[4].equals("1");
                    boolean elim = p[5].equals("1");

                    // Insertar solo si no existe para evitar duplicados
                    if (!existeArchivo(currentUserId, nombre)) {
                        insertarArchivoCompleto(nombre, tipo, tamano, fecha, fav, elim, currentUserId);
                    }
                
                // Si es una carpeta, hacer lo mismo
                } else if (line.startsWith("DIR:") && currentUserId != -1) {
                    String[] p = line.substring(4).split("\\|");
                    if (p.length < 4)
                        continue;
                    String nombre = p[0];
                    LocalDateTime fecha = LocalDateTime.parse(p[1], FORMATTER);
                    boolean fav = p[2].equals("1");
                    boolean elim = p[3].equals("1");

                    if (!existeCarpeta(currentUserId, nombre)) {
                        insertarCarpetaCompleta(nombre, fecha, fav, elim, currentUserId);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Métodos auxiliares para verificar existencia e insertar datos completos (con fecha, favorito, eliminado)
    private static boolean existeArchivo(int uId, String nombre) {
        String sql = "SELECT id FROM Archivos WHERE usuario_id = ? AND nombre = ?";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uId);
            ps.setString(2, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    // Similar para carpetas
    private static boolean existeCarpeta(int uId, String nombre) {
        String sql = "SELECT id FROM Carpetas WHERE usuario_id = ? AND nombre = ?";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, uId);
            ps.setString(2, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    // Métodos para insertar archivos y carpetas con todos los datos (incluyendo fecha, favorito, eliminado)
    private static void insertarArchivoCompleto(String nom, String tip, long tam, LocalDateTime f, boolean fav,
            boolean elim, int uId) {
        String sql = "INSERT INTO Archivos (nombre, tipo, tamano, fecha_subida, favorito, eliminado, usuario_id) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, tip);
            ps.setLong(3, tam);
            ps.setTimestamp(4, Timestamp.valueOf(f));
            ps.setInt(5, fav ? 1 : 0);
            ps.setInt(6, elim ? 1 : 0);
            ps.setInt(7, uId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Similar para carpetas
    private static void insertarCarpetaCompleta(String nom, LocalDateTime f, boolean fav, boolean elim, int uId) {
        String sql = "INSERT INTO Carpetas (nombre, fecha_creacion, favorito, eliminado, usuario_id) VALUES (?,?,?,?,?)";
        try (Connection conn = DBConexion.get();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setTimestamp(2, Timestamp.valueOf(f));
            ps.setInt(3, fav ? 1 : 0);
            ps.setInt(4, elim ? 1 : 0);
            ps.setInt(5, uId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
