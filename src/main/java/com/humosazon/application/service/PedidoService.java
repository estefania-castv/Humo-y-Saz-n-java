package com.humosazon.application.service;

import com.humosazon.application.port.in.PedidoUseCase;
import com.humosazon.application.port.out.PedidoRepositoryPort;
import com.humosazon.application.port.out.ProductoRepositoryPort;
import com.humosazon.domain.exception.NegocioException;
import com.humosazon.domain.exception.ValidacionException;
import com.humosazon.domain.model.*;

import java.util.*;
import java.util.stream.Collectors;


public class PedidoService implements PedidoUseCase {

    private final PedidoRepositoryPort pedidoRepo;
    private final ProductoRepositoryPort productoRepo;


    public PedidoService(PedidoRepositoryPort pedidoRepo,
                         ProductoRepositoryPort productoRepo) {
        this.pedidoRepo  = pedidoRepo;
        this.productoRepo = productoRepo;
    }

    @Override
    public Pedido crearPedido(String nombreCliente, String telefono,
                               String direccionEntrega, MetodoPago metodoPago,
                               List<ItemCarrito> items) {

        validarTexto(nombreCliente, "nombreCliente");
        validarTelefono(telefono);
        validarTexto(direccionEntrega, "direccionEntrega");
        if (metodoPago == null)
            throw new ValidacionException("metodoPago", "Debe seleccionar un método de pago.");
        if (items == null || items.isEmpty())
            throw new NegocioException("El carrito está vacío. Agregue productos antes de confirmar.");


        for (ItemCarrito item : items) {
            Producto producto = productoRepo.buscarPorId(item.getProducto().getId())
                .orElseThrow(() -> new NegocioException(
                    "Producto no encontrado: " + item.getProducto().getNombre()));

            if (!producto.tieneStockDisponible(item.getCantidad())) {
                throw new NegocioException(
                    "Stock insuficiente para '" + producto.getNombre() +
                    "'. Disponible: " + producto.getStock() +
                    ", Solicitado: " + item.getCantidad());
            }
        }


        for (ItemCarrito item : items) {
            Producto producto = productoRepo.buscarPorId(item.getProducto().getId()).get();
            producto.reducirStock(item.getCantidad());
            productoRepo.actualizar(producto);
        }

        int nuevoId = pedidoRepo.buscarTodos().size() + 1;
        Pedido pedido = new Pedido(nuevoId, nombreCliente, telefono,
                                   direccionEntrega, metodoPago, items);
        return pedidoRepo.guardar(pedido);
    }

    @Override
    public Pedido obtenerPedido(int id) {
        return pedidoRepo.buscarPorId(id)
                         .orElseThrow(() -> new NegocioException(
                             "Pedido #" + id + " no encontrado."));
    }

    @Override
    public List<Pedido> listarPedidos() {
        return pedidoRepo.buscarTodos()
                         .stream()
                         .sorted(Comparator.comparing(Pedido::getFechaCreacion).reversed())
                         .collect(Collectors.toList());
    }

    @Override
    public List<Pedido> listarPedidosPorEstado(EstadoPedido estado) {
        return pedidoRepo.buscarPorEstado(estado);
    }

    @Override
    public void actualizarEstadoPedido(int idPedido) {
        Pedido pedido = obtenerPedido(idPedido);
        pedido.avanzarEstado();
        pedidoRepo.actualizar(pedido);
    }

    @Override
    public Map<String, Object> generarReporteVentas() {
        List<Pedido> todos = pedidoRepo.buscarTodos();

        double totalVentas = todos.stream()
            .mapToDouble(Pedido::calcularTotal)
            .sum();

        long totalPedidos = todos.size();


        Map<String, Integer> cantidadPorProducto = new HashMap<>();
        for (Pedido pedido : todos) {
            for (ItemCarrito item : pedido.getItems()) {
                cantidadPorProducto.merge(
                    item.getProducto().getNombre(),
                    item.getCantidad(),
                    Integer::sum
                );
            }
        }


        Map<String, Integer> topProductos = cantidadPorProducto.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (e1, e2) -> e1,
                LinkedHashMap::new
            ));

        Map<String, Object> reporte = new LinkedHashMap<>();
        reporte.put("totalPedidos", totalPedidos);
        reporte.put("totalVentas", totalVentas);
        reporte.put("topProductos", topProductos);
        reporte.put("pedidosPendientes",
            todos.stream().filter(p -> p.getEstado() == EstadoPedido.PENDIENTE).count());
        reporte.put("pedidosEntregados",
            todos.stream().filter(p -> p.getEstado() == EstadoPedido.ENTREGADO).count());

        return reporte;
    }


    private void validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty())
            throw new ValidacionException(campo, "No puede estar vacío.");
    }

    private void validarTelefono(String telefono) {
        if (telefono == null || !telefono.matches("\\d{7,10}"))
            throw new ValidacionException("telefono",
                "Debe contener entre 7 y 10 dígitos numéricos.");
    }
}
