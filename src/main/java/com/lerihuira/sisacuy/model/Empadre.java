package com.lerihuira.sisacuy.model;

import java.time.LocalDate;

public class Empadre {
    private int idEmpadre;
    private int idPoza;
    private int idMacho;
    private LocalDate fechaInicio;
    private LocalDate fechaEstParto;
    private String estado; // Activo, Finalizado, Cancelado

    public LocalDate calcularFechaParto(int diasGestacion) {
        return (fechaInicio != null) ? fechaInicio.plusDays(diasGestacion) : null;
    }

    public int getIdEmpadre() {
        return idEmpadre;
    }

    public void setIdEmpadre(int idEmpadre) {
        this.idEmpadre = idEmpadre;
    }

    public int getIdPoza() {
        return idPoza;
    }

    public void setIdPoza(int idPoza) {
        this.idPoza = idPoza;
    }

    public int getIdMacho() {
        return idMacho;
    }

    public void setIdMacho(int idMacho) {
        this.idMacho = idMacho;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaEstParto() {
        return fechaEstParto;
    }

    public void setFechaEstParto(LocalDate fechaEstParto) {
        this.fechaEstParto = fechaEstParto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
