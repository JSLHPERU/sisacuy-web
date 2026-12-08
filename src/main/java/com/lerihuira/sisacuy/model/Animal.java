package com.lerihuira.sisacuy.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Animal {
    private int idAnimal;
    private int idPoza;
    private String codigoArete;
    private String lineaGenetica; // Peru, Andina, Inti, Cruce
    private String sexo; // M, H
    private LocalDate fechaNacimiento;
    private double pesoActual;
    private String estado; // Activo, Vendido, Muerto, Aislado

    public long calcularEdadDias() {
        return (fechaNacimiento == null) ? 0 : ChronoUnit.DAYS.between(fechaNacimiento, LocalDate.now());
    }

    public boolean esAptoComercial() {
        return "Activo".equalsIgnoreCase(estado) && pesoActual >= 900.0;
    }

    public int getIdAnimal() {
        return idAnimal;
    }

    public void setIdAnimal(int idAnimal) {
        this.idAnimal = idAnimal;
    }

    public int getIdPoza() {
        return idPoza;
    }

    public void setIdPoza(int idPoza) {
        this.idPoza = idPoza;
    }

    public String getCodigoArete() {
        return codigoArete;
    }

    public void setCodigoArete(String codigoArete) {
        this.codigoArete = codigoArete;
    }

    public String getLineaGenetica() {
        return lineaGenetica;
    }

    public void setLineaGenetica(String lineaGenetica) {
        this.lineaGenetica = lineaGenetica;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public double getPesoActual() {
        return pesoActual;
    }

    public void setPesoActual(double pesoActual) {
        this.pesoActual = pesoActual;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}