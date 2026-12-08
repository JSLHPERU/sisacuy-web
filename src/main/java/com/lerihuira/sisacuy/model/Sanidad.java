package com.lerihuira.sisacuy.model;

import java.time.LocalDateTime;

public class Sanidad {
    private int idSanidad;
    private int idAnimal;
    private LocalDateTime fechaAtencion;
    private String diagnostico;
    private String tratamiento;
    private boolean esMortalidad;

    public int getIdSanidad() {
        return idSanidad;
    }

    public void setIdSanidad(int idSanidad) {
        this.idSanidad = idSanidad;
    }

    public int getIdAnimal() {
        return idAnimal;
    }

    public void setIdAnimal(int idAnimal) {
        this.idAnimal = idAnimal;
    }

    public LocalDateTime getFechaAtencion() {
        return fechaAtencion;
    }

    public void setFechaAtencion(LocalDateTime fechaAtencion) {
        this.fechaAtencion = fechaAtencion;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    public boolean isEsMortalidad() {
        return esMortalidad;
    }

    public void setEsMortalidad(boolean esMortalidad) {
        this.esMortalidad = esMortalidad;
    }
}