package com.lerihuira.sisacuy.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConexion {
    private static MySQLConexion instancia;
    private static final String URL = "jdbc:mysql://localhost:3306/sisacuy_db?useSSL=false&serverTimezone=America/Lima&characterEncoding=utf8";
    private static final String USER = "root";
    private static final String PASS = "";

    private MySQLConexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("No se encontró el driver JDBC de MySQL", e);
        }
    }

    public static synchronized MySQLConexion getInstancia() {
        if (instancia == null) {
            instancia = new MySQLConexion();
        }
        return instancia;
    }

    public Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}