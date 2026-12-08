package com.lerihuira.sisacuy.dao;

import com.lerihuira.sisacuy.config.MySQLConexion;
import com.lerihuira.sisacuy.model.Animal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnimalDAO {

    public List<Animal> listarPorPoza(int idPoza) throws SQLException {
        List<Animal> lista = new ArrayList<>();
        String sql = "SELECT * FROM animal WHERE id_poza = ? AND estado IN ('Activo', 'Aislado') ORDER BY sexo DESC, peso_actual DESC";
        try (Connection cn = MySQLConexion.getInstancia().getConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idPoza);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAnimal(rs));
                }
            }
        }
        return lista;
    }

    public List<Animal> listarActivos() throws SQLException {
        List<Animal> lista = new ArrayList<>();
        String sql = "SELECT * FROM animal WHERE estado IN ('Activo', 'Aislado') ORDER BY codigo_arete ASC";
        try (Connection cn = MySQLConexion.getInstancia().getConexion();
                PreparedStatement ps = cn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearAnimal(rs));
            }
        }
        return lista;
    }

    public void actualizarPesoManual(int idAnimal, double nuevoPeso) throws SQLException {
        if (nuevoPeso <= 0) {
            throw new SQLException("El peso debe ser mayor a 0 gramos.");
        }
        String sql = "UPDATE animal SET peso_actual = ? WHERE id_animal = ?";
        try (Connection cn = MySQLConexion.getInstancia().getConexion();
                PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDouble(1, nuevoPeso);
            ps.setInt(2, idAnimal);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se encontró el animal para actualizar su peso.");
            }
        }
    }

    public void cambiarPoza(int idAnimal, int idPozaDestino) throws SQLException {
        String sqlOrigen = "SELECT id_poza FROM animal WHERE id_animal = ?";
        String sqlMover = "UPDATE animal SET id_poza = ? WHERE id_animal = ?";

        try (Connection cn = MySQLConexion.getInstancia().getConexion()) {
            cn.setAutoCommit(false);
            try {
                int idPozaOrigen;
                try (PreparedStatement psO = cn.prepareStatement(sqlOrigen)) {
                    psO.setInt(1, idAnimal);
                    try (ResultSet rs = psO.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Animal no encontrado.");
                        }
                        idPozaOrigen = rs.getInt("id_poza");
                    }
                }

                if (idPozaOrigen == idPozaDestino) {
                    throw new SQLException("El ejemplar ya se encuentra en la poza seleccionada.");
                }

                try (PreparedStatement psM = cn.prepareStatement(sqlMover)) {
                    psM.setInt(1, idPozaDestino);
                    psM.setInt(2, idAnimal);
                    psM.executeUpdate();
                }

                PozaDAO pozaDAO = new PozaDAO();
                pozaDAO.recalcularEstadoPoza(cn, idPozaOrigen);
                pozaDAO.recalcularEstadoPoza(cn, idPozaDestino);

                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw ex;
            }
        }
    }

    private Animal mapearAnimal(ResultSet rs) throws SQLException {
        Animal a = new Animal();
        a.setIdAnimal(rs.getInt("id_animal"));
        a.setIdPoza(rs.getInt("id_poza"));
        a.setCodigoArete(rs.getString("codigo_arete"));
        a.setLineaGenetica(rs.getString("linea_genetica"));
        a.setSexo(rs.getString("sexo"));
        Date fn = rs.getDate("fecha_nacimiento");
        if (fn != null)
            a.setFechaNacimiento(fn.toLocalDate());
        a.setPesoActual(rs.getDouble("peso_actual"));
        a.setEstado(rs.getString("estado"));
        return a;
    }
}