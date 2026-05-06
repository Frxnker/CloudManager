package com.cloudmanager.util;

import com.cloudmanager.dao.DBConexion;
import java.sql.*;

public class FixColumnNames {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DBConexion.get(); Statement st = conn.createStatement()) {
            // Renombrar tamaño a tamano para evitar problemas de codificación (ñ)
            try {
                // Intentar renombrar. En MySQL 8+ se usa RENAME COLUMN, en versiones anteriores CHANGE
                st.executeUpdate("ALTER TABLE Archivos CHANGE COLUMN tamaño tamano BIGINT NOT NULL");
                System.out.println("Column 'tamaño' renamed to 'tamano' successfully.");
            } catch (SQLException e) {
                // Si falla, quizás ya se llama tamano o la sintaxis es distinta
                try {
                    st.executeUpdate("ALTER TABLE Archivos RENAME COLUMN tamaño TO tamano");
                    System.out.println("Column 'tamaño' renamed to 'tamano' successfully (MySQL 8 syntax).");
                } catch (SQLException e2) {
                    System.out.println("Info: No se pudo renombrar (¿quizás ya es tamano?): " + e2.getMessage());
                }
            }
        }
    }
}
