package com.humosazon.infrastructure.factory;

import com.humosazon.domain.model.Producto;
import com.humosazon.domain.model.TipoProducto;

public class ProductoFactory {


    private static ProductoFactory instancia;
    private int contadorId = 1;

    private ProductoFactory() {}

    public static ProductoFactory getInstancia() {
        if (instancia == null) {
            instancia = new ProductoFactory();
        }
        return instancia;
    }


    public Producto crearProducto(String nombre, String descripcion,
                                   double precio, int stock, TipoProducto tipo) {
        return new Producto(contadorId++, nombre, descripcion, precio, stock, tipo);
    }


    public Producto crearChorizoArtesanal(String nombre, double precio, int stock) {
        return new Producto(
            contadorId++,
            nombre,
            "Chorizo artesanal ahumado, receta tradicional campesina colombiana.",
            precio,
            stock,
            TipoProducto.CHORIZO_ARTESANAL
        );
    }


    public Producto crearChorizo(String nombre, double precio, int stock) {
        return new Producto(
            contadorId++,
            nombre,
            "Chorizo campesino, sabor auténtico ahumado.",
            precio,
            stock,
            TipoProducto.CHORIZO_CAMPESINO
        );
    }


    public Producto crearComboFamiliar(String nombre, double precio, int stock) {
        return new Producto(
            contadorId++,
            nombre,
            "Combo familiar ahumado, ideal para eventos y reuniones.",
            precio,
            stock,
            TipoProducto.COMBO_FAMILIAR
        );
    }

    public void resetContador(int nuevoInicio) {
        this.contadorId = nuevoInicio;
    }
}
