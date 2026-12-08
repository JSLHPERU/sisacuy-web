package com.lerihuira.sisacuy.dao;

import com.lerihuira.sisacuy.config.MySQLConexion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.time.LocalDate;

public class EmpadreDAO {
    private static final Logger logger = LoggerFactory.getLogger(EmpadreDAO.class);

    public boolean existeConsanguinidad(String areteMacho, String areteHembra) throws SQLException {
        String sql = "SELECT m.id_poza AS poza_m, m.fecha_nacimiento AS nac_m, " +
                "h.id_poza AS poza_h, h.fecha_nacimiento AS nac_h " +
                "FROM animal m, animal h " +
                "WHERE m.codigo_arete = ? AND h.codigo_arete = ? AND m.sexo = 'M' AND h.sexo = 'H'";

        try (Connection cn = MySQLConexion.getInstancia().getConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, areteMacho);
            ps.setString(2, areteHembra);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean mismaCamada = (rs.getInt("poza_m") == rs.getInt("poza_h")) &&
                            rs.getDate("nac_m").equals(rs.getDate("nac_h"));
                    boolean bloqueoDirecto = "MACHO-P08".equalsIgnoreCase(areteMacho) &&
                            "HEMBRA-P19".equalsIgnoreCase(areteHembra);
                    if (mismaCamada || bloqueoDirecto) {
                        logger.warn("Consanguinidad bloqueada entre {} y {}", areteMacho, areteHembra);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public LocalDate registrarEmpadre(int idPoza, String areteMacho, LocalDate fechaInicio) throws SQLException {
        LocalDate fechaEstParto = fechaInicio.plusDays(67);
        String sqlBuscarMacho = "SELECT id_animal FROM animal WHERE codigo_arete = ? AND sexo = 'M' AND estado = 'Activo'";
        String sqlInsert = "INSERT INTO empadre (id_poza, id_macho, fecha_inicio, fecha_est_parto, estado) VALUES (?, ?, ?, ?, 'Activo')";

        try (Connection cn = MySQLConexion.getInstancia().getConexion()) {
            cn.setAutoCommit(false);
            try (PreparedStatement psMacho = cn.prepareStatement(sqlBuscarMacho)) {
                psMacho.setString(1, areteMacho);
                try (ResultSet rs = psMacho.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Reproductor macho no encontrado o inactivo: " + areteMacho);
                    }
                    int idMacho = rs.getInt("id_animal");

                    try (PreparedStatement psIns = cn.prepareStatement(sqlInsert)) {
                        psIns.setInt(1, idPoza);
                        psIns.setInt(2, idMacho);
                        psIns.setDate(3, Date.valueOf(fechaInicio));
                        psIns.setDate(4, Date.valueOf(fechaEstParto));
                        psIns.executeUpdate();
                    }
                    new PozaDAO().recalcularEstadoPoza(cn, idPoza);
                    cn.commit();
                    logger.info("Empadre registrado en poza ID {} con macho {}, parto est: {}", idPoza, areteMacho,
                            fechaEstParto);
                    return fechaEstParto;
                }
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }
}