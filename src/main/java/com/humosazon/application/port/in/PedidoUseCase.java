package com.humosazon.application.port.in;

import com.humosazon.domain.model.*;
import java.util.List;
import java.util.Map;

/**
 * Puerto de entrada para casos de uso de Pedido.
 * Aplica: Ports & Adapters, SOLID
 */
public interface PedidoUseCase {

    /** HU-03/04: Crear pedido desde el carrito */
    Pedido crearPedido(String nombreCliente, String telefono,
                       String direccionEntrega, MetodoPago metodoPago,
                       List<ItemCarrito> items);

    /** HU-05: Obtener confirmación de pedido */
    Pedido obtenerPedido(int id);

    /** HU-09: Listar todos los pedidos con estado */
    List<Pedido> listarPedidos();

    /** HU-09: Filtrar pedidos por estado */
    List<Pedido> listarPedidosPorEstado(EstadoPedido estado);

    /** Avanzar estado de pedido */
    void actualizarEstadoPedido(int idPedido);

    /** HU-10: Reporte de ventas del mes */
    Map<String, Object> generarReporteVentas();
}
