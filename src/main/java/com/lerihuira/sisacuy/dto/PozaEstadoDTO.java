package com.lerihuira.sisacuy.dto;

public class PozaEstadoDTO {
    private int idPoza;
    private String nombreGalpon;
    private String codigoPoza;
    private String tipoPoza;
    private int aforoMaximo;
    private int stockVivo;
    private double porcentajeOcupacion;
    private String estado;
    private double pesoPromedio;
    private String fechaEstParto;

    public int getIdPoza() {
        return idPoza;
    }

    public void setIdPoza(int idPoza) {
        this.idPoza = idPoza;
    }

    public String getNombreGalpon() {
        return nombreGalpon;
    }

    public void setNombreGalpon(String nombreGalpon) {
        this.nombreGalpon = nombreGalpon;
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

    public int getStockVivo() {
        return stockVivo;
    }

    public void setStockVivo(int stockVivo) {
        this.stockVivo = stockVivo;
    }

    public double getPorcentajeOcupacion() {
        return porcentajeOcupacion;
    }

    public void setPorcentajeOcupacion(double porcentajeOcupacion) {
        this.porcentajeOcupacion = porcentajeOcupacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getPesoPromedio() {
        return pesoPromedio;
    }

    public void setPesoPromedio(double pesoPromedio) {
        this.pesoPromedio = pesoPromedio;
    }

    public String getFechaEstParto() {
        return fechaEstParto;
    }

    public void setFechaEstParto(String fechaEstParto) {
        this.fechaEstParto = fechaEstParto;
    }
}