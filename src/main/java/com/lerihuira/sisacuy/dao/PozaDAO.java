package com.lerihuira.sisacuy.dao;

import com.lerihuira.sisacuy.config.MySQLConexion;
import com.lerihuira.sisacuy.dto.PozaEstadoDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PozaDAO {

    public List<PozaEstadoDTO> listarDashboardPozas(Integer idGalpon, String tipoPoza) throws SQLException {
        List<PozaEstadoDTO> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_poza, g.nombre AS nombre_galpon, p.codigo_poza, p.tipo_poza, p.aforo_maximo, p.estado, " +
                        "COUNT(a.id_animal) AS stock_vivo, " +
                        "COALESCE(AVG(a.peso_actual), 0) AS peso_promedio, " +
                        "(SELECT DATE_FORMAT(MAX(e.fecha_est_parto), '%d/%m/%Y') FROM empadre e WHERE e.id_poza = p.id_poza AND e.estado = 'Activo') AS fecha_parto "
                        +
                        "FROM poza p " +
                        "INNER JOIN galpon g ON p.id_galpon = g.id_galpon " +
                        "LEFT JOIN animal a ON a.id_poza = p.id_poza AND a.estado IN ('Activo', 'Aislado') " +
                        "WHERE 1=1 ");

        if (idGalpon != null && idGalpon > 0)
            sql.append(" AND p.id_galpon = ? ");
        if (tipoPoza != null && !tipoPoza.isEmpty() && !"TODAS".equalsIgnoreCase(tipoPoza)) {
            sql.append(" AND p.tipo_poza = ? ");
        }
        sql.append(" GROUP BY p.id_poza ORDER BY p.codigo_poza ASC");

        try (Connection cn = MySQLConexion.getInstancia().getConexion();
                PreparedStatement ps = cn.prepareStatement(sql.toString())) {

            int idx = 1;
            if (idGalpon != null && idGalpon > 0)
                ps.setInt(idx++, idGalpon);
            if (tipoPoza != null && !tipoPoza.isEmpty() && !"TODAS".equalsIgnoreCase(tipoPoza)) {
                ps.setString(idx++, tipoPoza);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PozaEstadoDTO dto = new PozaEstadoDTO();
                    dto.setIdPoza(rs.getInt("id_poza"));
                    dto.setNombreGalpon(rs.getString("nombre_galpon"));
                    dto.setCodigoPoza(rs.getString("codigo_poza"));
                    dto.setTipoPoza(rs.getString("tipo_poza"));
                    int aforo = rs.getInt("aforo_maximo");
                    int stock = rs.getInt("stock_vivo");
                    dto.setAforoMaximo(aforo);
                    dto.setStockVivo(stock);
                    dto.setPorcentajeOcupacion(aforo > 0 ? Math.round((stock * 100.0 / aforo) * 10.0) / 10.0 : 0);
                    dto.setEstado(stock > aforo ? "Sobrecargado" : rs.getString("estado"));
                    dto.setPesoPromedio(Math.round(rs.getDouble("peso_promedio") * 100.0) / 100.0);
                    dto.setFechaEstParto(rs.getString("fecha_parto"));
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    public void recalcularEstadoPoza(Connection cn, int idPoza) throws SQLException {
        String sql = "UPDATE poza p SET estado = CASE " +
                "WHEN (SELECT COUNT(*) FROM animal a WHERE a.id_poza = p.id_poza AND a.estado IN ('Activo', 'Aislado')) = 0 THEN 'Disponible' "
                +
                "WHEN (SELECT COUNT(*) FROM animal a WHERE a.id_poza = p.id_poza AND a.estado IN ('Activo', 'Aislado')) > p.aforo_maximo THEN 'Sobrecargado' "
                +
                "ELSE 'Ocupado' END WHERE p.id_poza = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idPoza);
            ps.executeUpdate();
        }
    }
}