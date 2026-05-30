package com.humosazon.domain.model;

public class ItemCarrito {

    private Producto producto;
    private int cantidad;

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public double getSubtotal() {
        return producto.getPrecio() * cantidad;
    }

    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public int getCantidad() { return cantidad; }
    public Producto getProducto() { return producto; }

    @Override
    public String toString() {
        return String.format(
            "  %-25s x%d  =  $%.2f",
            producto.getNombre(), cantidad, getSubtotal()
        );
    }
}
