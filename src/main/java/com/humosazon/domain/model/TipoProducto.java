package com.humosazon.domain.model;


public enum TipoProducto {
    CHORIZO_ARTESANAL("Chorizo Artesanal"),
    CHORIZO_CAMPESINO("Chorizo Campesino"),
    CARNE_AHUMADA("Carne Ahumada"),
    CERDO_AHUMADO("Cerdo Ahumado"),
    POLLO_AHUMADO("Pollo Ahumado"),
    COMBO_FAMILIAR("Combo Familiar");

    private final String descripcion;

    TipoProducto(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() { return descripcion; }

    @Override
    public String toString() { return descripcion; }
}
