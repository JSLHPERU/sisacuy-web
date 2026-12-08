package com.lerihuira.sisacuy.dao;

import com.lerihuira.sisacuy.config.MySQLConexion;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VentaDAO {

    public List listarAptosComerciales(double pesoMinimo, String lineaGenetica) throws SQLException {
        List lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT a.id_animal, a.codigo_arete, a.linea_genetica, a.sexo, a.peso_actual, p.codigo_poza " +
            "FROM animal a INNER JOIN poza p ON a.id_poza = p.id_poza " +
            "WHERE a.estado = 'Activo' AND a.peso_actual >= ? "
        );
        if (lineaGenetica != null && !lineaGenetica.isEmpty() && !"TODAS".equalsIgnoreCase(lineaGenetica)) {
            sql.append(" AND a.linea_genetica = ? ");
        }
        sql.append(" ORDER BY p.codigo_poza ASC, a.peso_actual DESC");

        try (Connection cn = MySQLConexion.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            ps.setDouble(1, pesoMinimo);
            if (lineaGenetica != null && !lineaGenetica.isEmpty() && !"TODAS".equalsIgnoreCase(lineaGenetica)) {
                ps.setString(2, lineaGenetica);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("idAnimal", rs.getInt("id_animal"));
                    item.put("codigoArete", rs.getString("codigo_arete"));
                    item.put("lineaGenetica", rs.getString("linea_genetica"));
                    item.put("sexo", rs.getString("sexo"));
                    item.put("pesoActual", rs.getDouble("peso_actual"));
                    item.put("codigoPoza", rs.getString("codigo_poza"));
                    lista.add(item);
                }
            }
        }
        return lista;
    }

    public int registrarVentaYDescontarStock(String cliente, List<Integer> idsAnimales, double precioUnitario)
            throws SQLException {
        String sqlVenta = "INSERT INTO venta (fecha_venta, cliente, total_pagar) VALUES (NOW(), ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_venta (id_venta, id_animal, peso_registrado, precio_unitario) VALUES (?, ?, ?, ?)";
        String sqlAnimalInfo = "SELECT id_poza, peso_actual FROM animal WHERE id_animal = ? AND estado = 'Activo' AND peso_actual >= 900";
        String sqlMarcarVendido = "UPDATE animal SET estado = 'Vendido' WHERE id_animal = ?";

        try (Connection cn = MySQLConexion.getInstancia().getConexion()) {
            cn.setAutoCommit(false);
            try {
                double totalPagar = idsAnimales.size() * precioUnitario;
                int idVentaGenerado = 0;

                try (PreparedStatement psV = cn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                    psV.setString(1, cliente);
                    psV.setDouble(2, totalPagar);
                    psV.executeUpdate();
                    try (ResultSet rs = psV.getGeneratedKeys()) {
                        if (rs.next())
                            idVentaGenerado = rs.getInt(1);
                    }
                }

                for (Integer idAnimal : idsAnimales) {
                    int idPoza;
                    double peso;
                    try (PreparedStatement psInfo = cn.prepareStatement(sqlAnimalInfo)) {
                        psInfo.setInt(1, idAnimal);
                        try (ResultSet rs = psInfo.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("El ejemplar ID " + idAnimal
                                        + " no cumple peso comercial (>= 900g) o no está activo.");
                            }
                            idPoza = rs.getInt("id_poza");
                            peso = rs.getDouble("peso_actual");
                        }
                    }

                    try (PreparedStatement psDet = cn.prepareStatement(sqlDetalle)) {
                        psDet.setInt(1, idVentaGenerado);
                        psDet.setInt(2, idAnimal);
                        psDet.setDouble(3, peso);
                        psDet.setDouble(4, precioUnitario);
                        psDet.executeUpdate();
                    }

                    try (PreparedStatement psUpd = cn.prepareStatement(sqlMarcarVendido)) {
                        psUpd.setInt(1, idAnimal);
                        psUpd.executeUpdate();
                    }

                    new PozaDAO().recalcularEstadoPoza(cn, idPoza);
                }

                cn.commit();
                return idVentaGenerado;
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }
}
