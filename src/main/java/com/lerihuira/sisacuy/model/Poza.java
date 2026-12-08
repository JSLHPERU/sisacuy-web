package com.lerihuira.sisacuy.model;

public class Poza {
    private int idPoza;
    private int idGalpon;
    private String codigoPoza;
    private String tipoPoza; // Empadre, Maternidad, Recria, Engorde, Enfermeria
    private int aforoMaximo;
    private String estado; // Disponible, Ocupado, Sobrecargado, En Mantenimiento

    public boolean verificarAforo(int stockActual) {
        return stockActual <= aforoMaximo;
    }

    public void actualizarEstado(int stockActual) {
        if (stockActual == 0) {
            this.estado = "Disponible";
        } else if (stockActual > aforoMaximo) {
            this.estado = "Sobrecargado";
        } else {
            this.estado = "Ocupado";
        }
    }

    public int getIdPoza() {
        return idPoza;
    }

    public void setIdPoza(int idPoza) {
        this.idPoza = idPoza;
    }

    public int getIdGalpon() {
        return idGalpon;
    }

    public void setIdGalpon(int idGalpon) {
        this.idGalpon = idGalpon;
    }

    public String getCodigoPoza() {
        return codigoPoza;
    }

    public void setCodigoPoza(String codigoPoza) {
        this.codigoPoza = codigoPoza;
    }

    public String getTipoPoza() {
        return tipoPoza;
    }

    public void setTipoPoza(String tipoPoza) {
        this.tipoPoza = tipoPoza;
    }

    public int getAforoMaximo() {
        return aforoMaximo;
    }

    public void setAforoMaximo(int aforoMaximo) {
        this.aforoMaximo = aforoMaximo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
