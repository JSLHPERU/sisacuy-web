package com.lerihuira.sisacuy.dao;

import com.lerihuira.sisacuy.config.MySQLConexion;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SanidadDAO {

    public List listarHistorialSanitario() throws SQLException {
        List lista = new ArrayList<>();
        String sql = "SELECT s.id_sanidad, a.codigo_arete, a.linea_genetica, p.codigo_poza, " +
                     "DATE_FORMAT(s.fecha_atencion, '%d/%m/%Y %H:%i') AS fecha, s.diagnostico, s.tratamiento, s.es_mortalidad, a.estado " +
                     "FROM sanidad s " +
                     "INNER JOIN animal a ON s.id_animal = a.id_animal " +
                     "INNER JOIN poza p ON a.id_poza = p.id_poza " +
                     "ORDER BY s.fecha_atencion DESC";
        try (Connection cn = MySQLConexion.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("idSanidad", rs.getInt("id_sanidad"));
                row.put("codigoArete", rs.getString("codigo_arete"));
                row.put("lineaGenetica", rs.getString("linea_genetica"));
                row.put("codigoPoza", rs.getString("codigo_poza"));
                row.put("fecha", rs.getString("fecha"));
                row.put("diagnostico", rs.getString("diagnostico"));
                row.put("tratamiento", rs.getString("tratamiento"));
                row.put("esMortalidad", rs.getBoolean("es_mortalidad"));
                row.put("estadoAnimal", rs.getString("estado"));
                lista.add(row);
            }
        }
        return lista;
    }

    public LocalDate registrarParto(int idPoza, String lineaGenetica, int nacidosVivos, int nacidosMuertos)
            throws SQLException {
        LocalDate hoy = LocalDate.now();
        LocalDate fechaDestete = hoy.plusDays(14);
        String sqlGazapo = "INSERT INTO animal (id_poza, codigo_arete, linea_genetica, sexo, fecha_nacimiento, peso_actual, estado) "
                +
                "VALUES (?, ?, ?, ?, ?, 135.00, 'Activo')";

        try (Connection cn = MySQLConexion.getInstancia().getConexion()) {
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(sqlGazapo)) {
                for (int i = 1; i <= nacidosVivos; i++) {
                    String arete = "GAZ-" + idPoza + "-" + (System.nanoTime() % 100000) + "-" + i;
                    ps.setInt(1, idPoza);
                    ps.setString(2, arete);
                    ps.setString(3, lineaGenetica);
                    ps.setString(4, (i % 2 == 0) ? "H" : "M");
                    ps.setDate(5, Date.valueOf(hoy));
                    ps.addBatch();
                }
                ps.executeBatch();
                new PozaDAO().recalcularEstadoPoza(cn, idPoza);
                cn.commit();
                return fechaDestete;
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    public void registrarEventoSanitario(String codigoArete, String diagnostico, String tratamiento,
            boolean esMortalidad, boolean darAlta) throws SQLException {
        String sqlBuscar = "SELECT id_animal, id_poza FROM animal WHERE codigo_arete = ? AND estado IN ('Activo', 'Aislado')";
        String sqlSanidad = "INSERT INTO sanidad (id_animal, fecha_atencion, diagnostico, tratamiento, es_mortalidad) VALUES (?, NOW(), ?, ?, ?)";
        String sqlEstadoAnimal = "UPDATE animal SET estado = ?, id_poza = ? WHERE id_animal = ?";

        try (Connection cn = MySQLConexion.getInstancia().getConexion()) {
            cn.setAutoCommit(false);
            try {
                int idAnimal;
                int idPozaOriginal;
                try (PreparedStatement psB = cn.prepareStatement(sqlBuscar)) {
                    psB.setString(1, codigoArete);
                    try (ResultSet rs = psB.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("No se encontró el ejemplar activo con arete: " + codigoArete);
                        }
                        idAnimal = rs.getInt("id_animal");
                        idPozaOriginal = rs.getInt("id_poza");
                    }
                }

                try (PreparedStatement psS = cn.prepareStatement(sqlSanidad)) {
                    psS.setInt(1, idAnimal);
                    psS.setString(2, diagnostico);
                    psS.setString(3, tratamiento);
                    psS.setBoolean(4, esMortalidad);
                    psS.executeUpdate();
                }

                String nuevoEstado = esMortalidad ? "Muerto" : (darAlta ? "Activo" : "Aislado");
                int pozaDestino = (!esMortalidad && !darAlta) ? 3 : idPozaOriginal;

                try (PreparedStatement psA = cn.prepareStatement(sqlEstadoAnimal)) {
                    psA.setString(1, nuevoEstado);
                    psA.setInt(2, pozaDestino);
                    psA.setInt(3, idAnimal);
                    psA.executeUpdate();
                }

                new PozaDAO().recalcularEstadoPoza(cn, idPozaOriginal);
                if (pozaDestino != idPozaOriginal) {
                    new PozaDAO().recalcularEstadoPoza(cn, pozaDestino);
                }
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }
}
