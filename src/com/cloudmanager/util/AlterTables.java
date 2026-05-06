package com.cloudmanager.util;

import com.cloudmanager.dao.DBConexion;
import java.sql.*;

public class AlterTables {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DBConexion.get(); Statement st = conn.createStatement()) {

            String[] sqls = {
                "ALTER TABLE Archivos ADD COLUMN favorito TINYINT(1) NOT NULL DEFAULT 0",
                "ALTER TABLE Archivos ADD COLUMN eliminado TINYINT(1) NOT NULL DEFAULT 0",
                "ALTER TABLE Carpetas ADD COLUMN favorito TINYINT(1) NOT NULL DEFAULT 0",
                "ALTER TABLE Carpetas ADD COLUMN eliminado TINYINT(1) NOT NULL DEFAULT 0",
            };

            for (String sql : sqls) {
                try {
                    st.executeUpdate(sql);
                    System.out.println("OK: " + sql);
                } catch (SQLException e) {
                    if (e.getErrorCode() == 1060) { // Duplicate column name
                        System.out.println("INFO: La columna ya existe en " + sql.split(" ")[2]);
                    } else {
                        System.out.println("ERROR en " + sql + ": " + e.getMessage());
                    }
                }
            }
            System.out.println("Migration complete.");
        }
    }
}
