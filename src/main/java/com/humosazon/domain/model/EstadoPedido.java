package com.humosazon.domain.model;

public enum EstadoPedido {
    PENDIENTE("Pendiente"),
    EN_PREPARACION("En Preparación"),
    ENTREGADO("Entregado");

    private final String descripcion;
    EstadoPedido(String descripcion) { this.descripcion = descripcion; }
    public String getDescripcion() { return descripcion; }

    @Override
    public String toString() { return descripcion; }
}
