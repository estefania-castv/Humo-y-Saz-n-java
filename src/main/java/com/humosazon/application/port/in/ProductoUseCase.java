package com.humosazon.application.port.in;

import com.humosazon.domain.model.Producto;
import com.humosazon.domain.model.TipoProducto;
import java.util.List;

/**
 * Puerto de entrada (Driving Port) para casos de uso de Producto.
 * Aplica: Arquitectura Ports & Adapters, SOLID (Dependency Inversion, Interface Segregation)
 */
public interface ProductoUseCase {

    /** HU-01: Ver catálogo de productos */
    List<Producto> listarCatalogo();

    /** HU-02: Registrar nuevo producto */
    Producto registrarProducto(String nombre, String descripcion,
                               double precio, int stock, TipoProducto tipo);

    /** HU-07: Ver estado del inventario */
    List<Producto> listarInventario();

    /** HU-08: Obtener productos con stock bajo */
    List<Producto> obtenerProductosStockBajo();

    /** Buscar por ID */
    Producto buscarPorId(int id);
}
