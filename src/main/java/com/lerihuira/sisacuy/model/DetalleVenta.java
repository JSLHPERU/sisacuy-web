package com.lerihuira.sisacuy.model;

public class DetalleVenta {
    private int idVenta;
    private int idAnimal;
    private double pesoRegistrado;
    private double precioUnitario;

    public double calcularSubtotal() {
        return precioUnitario;
    }

    public int getIdVenta() {
        return idVenta;
    }

    public void setIdVenta(int idVenta) {
        this.idVenta = idVenta;
    }

    public int getIdAnimal() {
        return idAnimal;
    }

    public void setIdAnimal(int idAnimal) {
        this.idAnimal = idAnimal;
    }

    public double getPesoRegistrado() {
        return pesoRegistrado;
    }

    public void setPesoRegistrado(double pesoRegistrado) {
        this.pesoRegistrado = pesoRegistrado;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        this.precioUnitario = precioUnitario;
    }
}