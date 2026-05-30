package com.humosazon.domain.model;


public class Producto extends Entidad {

    private String nombre;
    private String descripcion;
    private double precio;
    private int stock;
    private TipoProducto tipo;


    public static final int UMBRAL_STOCK_BAJO = 5;

    public Producto(int id, String nombre, String descripcion, double precio, int stock, TipoProducto tipo) {
        super(id);
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.tipo = tipo;
    }

    // --- Lógica de negocio ---

    public boolean tieneStockDisponible(int cantidad) {
        return this.stock >= cantidad;
    }

    public boolean tieneStockBajo() {
        return this.stock < UMBRAL_STOCK_BAJO;
    }

    public void reducirStock(int cantidad) {
        if (cantidad > this.stock) {
            throw new IllegalStateException("Stock insuficiente para el producto: " + nombre);
        }
        this.stock -= cantidad;
    }

    public void aumentarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser mayor a 0.");
        }
        this.stock += cantidad;
    }

    // --- Getters y Setters ---
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public TipoProducto getTipo() { return tipo; }
    public void setTipo(TipoProducto tipo) { this.tipo = tipo; }

    @Override
    public String toString() {
        return String.format(
            "[ID: %d] %-25s | Tipo: %-15s | Precio: $%-8.2f | Stock: %d%s",
            id, nombre, tipo.getDescripcion(), precio, stock,
            tieneStockBajo() ? " ⚠ STOCK BAJO" : ""
        );
    }
}
