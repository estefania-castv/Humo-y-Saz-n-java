package com.humosazon.domain.model;

public enum MetodoPago {
    EFECTIVO("Efectivo"),
    TRANSFERENCIA("Transferencia Bancaria"),
    NEQUI("Nequi"),
    DAVIPLATA("Daviplata");

    private final String descripcion;
    MetodoPago(String descripcion) { this.descripcion = descripcion; }
    public String getDescripcion() { return descripcion; }

    @Override
    public String toString() { return descripcion; }
}
