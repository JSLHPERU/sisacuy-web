package com.lerihuira.sisacuy.dao;

import com.lerihuira.sisacuy.config.MySQLConexion;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

public class BackupDAO {

    // Orden respetando integridad referencial
    private static final List<String> TABLAS_ORDEN = Arrays.asList(
            "usuario", "galpon", "poza", "animal", "empadre", "sanidad", "venta", "detalle_venta");

    public String generarScriptBackup() throws SQLException {
        StringBuilder sb = new StringBuilder();
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        sb.append("-- ==========================================================\n");
        sb.append("-- RESPALDO DE BASE DE DATOS: sisacuy_db\n");
        sb.append("-- Granja de Cuyes LERIHUIRA - Tayacaja, Huancavelica\n");
        sb.append("-- Fecha de generacion: ").append(fecha).append("\n");
        sb.append("-- ==========================================================\n\n");
        sb.append("SET FOREIGN_KEY_CHECKS = 0;\n\n");

        try (Connection cn = MySQLConexion.getInstancia().getConexion();
                Statement st = cn.createStatement()) {

            for (String tabla : TABLAS_ORDEN) {
                // 1. Estructura DDL de la tabla
                sb.append("DROP TABLE IF EXISTS `").append(tabla).append("`;\n");
                try (ResultSet rsCreate = st.executeQuery("SHOW CREATE TABLE `" + tabla + "`")) {
                    if (rsCreate.next()) {
                        sb.append(rsCreate.getString(2)).append(";\n\n");
                    }
                }

                // 2. Registros DML (INSERT)
                try (ResultSet rsData = st.executeQuery("SELECT * FROM `" + tabla + "`")) {
                    ResultSetMetaData meta = rsData.getMetaData();
                    int colCount = meta.getColumnCount();

                    while (rsData.next()) {
                        sb.append("INSERT INTO `").append(tabla).append("` VALUES (");
                        for (int i = 1; i <= colCount; i++) {
                            Object val = rsData.getObject(i);
                            if (val == null) {
                                sb.append("NULL");
                            } else if (val instanceof Number) {
                                sb.append(val.toString());
                            } else if (val instanceof Boolean) {
                                sb.append(((Boolean) val) ? "1" : "0");
                            } else {
                                String escaped = val.toString()
                                        .replace("\\", "\\\\")
                                        .replace("'", "\\'")
                                        .replace("\r", "\\r")
                                        .replace("\n", "\\n");
                                sb.append("'").append(escaped).append("'");
                            }
                            if (i < colCount)
                                sb.append(", ");
                        }
                        sb.append(");\n");
                    }
                    sb.append("\n");
                }
            }
        }

        sb.append("SET FOREIGN_KEY_CHECKS = 1;\n");
        return sb.toString();
    }

    public int restaurarDesdeStream(InputStream sqlStream) throws Exception {
        StringBuilder contenido = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(sqlStream, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String trim = linea.trim();
                if (trim.isEmpty() || trim.startsWith("--") || trim.startsWith("/*")) {
                    continue;
                }
                contenido.append(linea).append("\n");
            }
        }

        String[] sentencias = contenido.toString().split(";\\s*\\r?\\n");
        int ejecutadas = 0;

        try (Connection cn = MySQLConexion.getInstancia().getConexion();
                Statement st = cn.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String sql : sentencias) {
                String limpia = sql.trim();
                if (!limpia.isEmpty()) {
                    st.execute(limpia);
                    ejecutadas++;
                }
            }
            st.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
        return ejecutadas;
    }
}