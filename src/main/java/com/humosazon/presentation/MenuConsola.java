package com.humosazon.presentation;

import com.humosazon.application.port.in.PedidoUseCase;
import com.humosazon.application.port.in.ProductoUseCase;
import com.humosazon.domain.exception.NegocioException;
import com.humosazon.domain.exception.ValidacionException;
import com.humosazon.domain.model.*;

import java.util.*;


public class MenuConsola {

    private final ProductoUseCase productoService;
    private final PedidoUseCase pedidoService;
    private final Scanner scanner;


    private final List<ItemCarrito> carrito = new ArrayList<>();

    public MenuConsola(ProductoUseCase productoService, PedidoUseCase pedidoService) {
        this.productoService = productoService;
        this.pedidoService   = pedidoService;
        this.scanner         = new Scanner(System.in);
    }

    public void iniciar() {
        imprimirBienvenida();
        boolean ejecutando = true;
        while (ejecutando) {
            imprimirMenuPrincipal();
            int opcion = leerEntero("Selecciona una opción: ");
            switch (opcion) {
                case 1  -> menuCliente();
                case 2  -> menuAdministrador();
                case 0  -> ejecutando = false;
                default -> imprimir("⚠  Opción no válida. Intenta de nuevo.");
            }
        }
        imprimir("\n¡Hasta luego! Gracias por usar Humo y Sazón 🔥\n");
    }

    private void menuCliente() {
        boolean volver = false;
        while (!volver) {
            imprimir("""
                \n══════════════════════════════════
                  PORTAL CLIENTE — Humo y Sazón
                ══════════════════════════════════
                  1. Ver catálogo de productos
                  2. Agregar producto al carrito
                  3. Ver mi carrito
                  4. Confirmar pedido
                  5. Consultar estado de mi pedido
                  0. Volver al menú principal
                ══════════════════════════════════""");
            int op = leerEntero("Opción: ");
            switch (op) {
                case 1 -> mostrarCatalogo();
                case 2 -> agregarAlCarrito();
                case 3 -> mostrarCarrito();
                case 4 -> confirmarPedido();
                case 5 -> consultarPedido();
                case 0 -> volver = true;
                default -> imprimir("⚠  Opción no válida.");
            }
        }
    }

    private void mostrarCatalogo() {
        List<Producto> catalogo = productoService.listarCatalogo();
        imprimir("\n╔══════════════════════════════════════════════════════════════════════╗");
        imprimir("  CATÁLOGO DE PRODUCTOS — Humo y Sazón");
        imprimir("╚══════════════════════════════════════════════════════════════════════╝");
        if (catalogo.isEmpty()) {
            imprimir("  No hay productos disponibles en este momento.");
        } else {
            catalogo.forEach(p -> imprimir("  " + p.toString()));
        }
        imprimir("════════════════════════════════════════════════════════════════════════");
    }

    private void agregarAlCarrito() {
        mostrarCatalogo();
        int idProducto = leerEntero("\nIngresa el ID del producto que deseas agregar: ");
        try {
            Producto producto = productoService.buscarPorId(idProducto);
            int cantidad = leerEntero("¿Cuántas unidades deseas? ");
            if (cantidad <= 0) {
                imprimir("⚠  La cantidad debe ser mayor a 0.");
                return;
            }
            if (!producto.tieneStockDisponible(cantidad)) {
                imprimir("⚠  Stock insuficiente. Disponible: " + producto.getStock());
                return;
            }
            // Si el producto ya está en el carrito, actualiza cantidad
            Optional<ItemCarrito> existente = carrito.stream()
                .filter(i -> i.getProducto().getId() == idProducto)
                .findFirst();
            if (existente.isPresent()) {
                existente.get().setCantidad(existente.get().getCantidad() + cantidad);
                imprimir("✔  Cantidad actualizada en el carrito.");
            } else {
                carrito.add(new ItemCarrito(producto, cantidad));
                imprimir("✔  Producto agregado al carrito: " + producto.getNombre());
            }
        } catch (NegocioException e) {
            imprimir("❌  " + e.getMessage());
        }
    }

    private void mostrarCarrito() {
        imprimir("\n🛒  MI CARRITO DE COMPRAS");
        imprimir("─────────────────────────────────────────────────────");
        if (carrito.isEmpty()) {
            imprimir("  El carrito está vacío.");
        } else {
            carrito.forEach(item -> imprimir(item.toString()));
            double total = carrito.stream().mapToDouble(ItemCarrito::getSubtotal).sum();
            imprimir("─────────────────────────────────────────────────────");
            imprimir(String.format("  TOTAL: $%.2f", total));
        }
        imprimir("─────────────────────────────────────────────────────");
    }

    private void confirmarPedido() {
        if (carrito.isEmpty()) {
            imprimir("⚠  Tu carrito está vacío. Agrega productos antes de confirmar.");
            return;
        }
        mostrarCarrito();
        imprimir("\n📋  DATOS DEL PEDIDO");
        imprimir("────────────────────────────────────────");

        String nombre    = leerTexto("Nombre completo: ");
        String telefono  = leerTexto("Teléfono (7-10 dígitos): ");
        String direccion = leerTexto("Dirección de entrega: ");

        imprimir("\nMétodo de pago:");
        MetodoPago[] metodos = MetodoPago.values();
        for (int i = 0; i < metodos.length; i++)
            imprimir("  " + (i + 1) + ". " + metodos[i].getDescripcion());

        int opPago = leerEntero("Selecciona método de pago: ");
        if (opPago < 1 || opPago > metodos.length) {
            imprimir("⚠  Opción de pago no válida.");
            return;
        }
        MetodoPago metodoPago = metodos[opPago - 1];

        try {
            Pedido pedido = pedidoService.crearPedido(
                nombre, telefono, direccion, metodoPago, new ArrayList<>(carrito)
            );
            carrito.clear(); // Vaciar carrito al confirmar
            imprimir("\n✅  ¡PEDIDO CONFIRMADO!");
            imprimir(pedido.toDetalleCompleto());
            imprimir("\n  Guarda tu número de pedido: #" + pedido.getId());
        } catch (ValidacionException e) {
            imprimir("❌  Error de validación — " + e.getMessage());
        } catch (NegocioException e) {
            imprimir("❌  " + e.getMessage());
        }
    }

    private void consultarPedido() {
        int id = leerEntero("Ingresa el número de tu pedido: ");
        try {
            Pedido pedido = pedidoService.obtenerPedido(id);
            imprimir(pedido.toDetalleCompleto());
        } catch (NegocioException e) {
            imprimir("❌  " + e.getMessage());
        }
    }


    private void menuAdministrador() {
        boolean volver = false;
        while (!volver) {
            imprimir("""
                \n══════════════════════════════════
                  PANEL ADMINISTRADOR
                ══════════════════════════════════
                  1. Registrar nuevo producto
                  2. Ver inventario completo
                  3. Ver alertas de stock bajo
                  4. Ver todos los pedidos
                  5. Filtrar pedidos por estado
                  6. Actualizar estado de pedido
                  7. Reporte de ventas
                  0. Volver al menú principal
                ══════════════════════════════════""");
            int op = leerEntero("Opción: ");
            switch (op) {
                case 1 -> registrarProducto();
                case 2 -> mostrarInventario();
                case 3 -> mostrarStockBajo();
                case 4 -> listarTodosPedidos();
                case 5 -> filtrarPedidosPorEstado();
                case 6 -> actualizarEstadoPedido();
                case 7 -> mostrarReporte();
                case 0 -> volver = true;
                default -> imprimir("⚠  Opción no válida.");
            }
        }
    }

    private void registrarProducto() {
        imprimir("\n➕  REGISTRAR NUEVO PRODUCTO");
        imprimir("─────────────────────────────────────────");
        try {
            String nombre      = leerTexto("Nombre del producto: ");
            String descripcion = leerTexto("Descripción: ");
            double precio      = leerDecimal("Precio: $");
            int stock          = leerEntero("Stock inicial: ");

            imprimir("\nTipo de producto:");
            TipoProducto[] tipos = TipoProducto.values();
            for (int i = 0; i < tipos.length; i++)
                imprimir("  " + (i + 1) + ". " + tipos[i].getDescripcion());

            int opTipo = leerEntero("Selecciona tipo: ");
            if (opTipo < 1 || opTipo > tipos.length) {
                imprimir("⚠  Tipo no válido.");
                return;
            }
            TipoProducto tipo = tipos[opTipo - 1];

            Producto nuevo = productoService.registrarProducto(nombre, descripcion, precio, stock, tipo);
            imprimir("\n✅  Producto registrado exitosamente:");
            imprimir("  " + nuevo.toString());
        } catch (ValidacionException e) {
            imprimir("❌  Error de validación — " + e.getMessage());
        } catch (NegocioException e) {
            imprimir("❌  " + e.getMessage());
        }
    }

    private void mostrarInventario() {
        List<Producto> inventario = productoService.listarInventario();
        imprimir("\n📦  INVENTARIO ACTUAL");
        imprimir("════════════════════════════════════════════════════════════════════════");
        if (inventario.isEmpty()) {
            imprimir("  Sin productos registrados.");
        } else {
            inventario.forEach(p -> imprimir("  " + p.toString()));
        }
        imprimir("════════════════════════════════════════════════════════════════════════");
    }

    private void mostrarStockBajo() {
        List<Producto> bajos = productoService.obtenerProductosStockBajo();
        imprimir("\n⚠  ALERTA DE STOCK BAJO (menos de " + Producto.UMBRAL_STOCK_BAJO + " unidades)");
        imprimir("════════════════════════════════════════════════════════════════════════");
        if (bajos.isEmpty()) {
            imprimir("  ✅ Todos los productos tienen stock suficiente.");
        } else {
            bajos.forEach(p -> imprimir("  🔴 " + p.toString()));
        }
        imprimir("════════════════════════════════════════════════════════════════════════");
    }

    private void listarTodosPedidos() {
        List<Pedido> pedidos = pedidoService.listarPedidos();
        imprimir("\n📋  TODOS LOS PEDIDOS");
        imprimir("════════════════════════════════════════════════════════════════════════");
        if (pedidos.isEmpty()) {
            imprimir("  No hay pedidos registrados.");
        } else {
            pedidos.forEach(p -> imprimir("  " + p.toString()));
        }
        imprimir("════════════════════════════════════════════════════════════════════════");
    }

    private void filtrarPedidosPorEstado() {
        imprimir("\nFiltrar por estado:");
        EstadoPedido[] estados = EstadoPedido.values();
        for (int i = 0; i < estados.length; i++)
            imprimir("  " + (i + 1) + ". " + estados[i].getDescripcion());

        int op = leerEntero("Selecciona estado: ");
        if (op < 1 || op > estados.length) {
            imprimir("⚠  Opción no válida.");
            return;
        }
        EstadoPedido estado = estados[op - 1];
        List<Pedido> filtrados = pedidoService.listarPedidosPorEstado(estado);
        imprimir("\n📋  Pedidos en estado: " + estado.getDescripcion());
        imprimir("────────────────────────────────────────────────────────────────────────");
        if (filtrados.isEmpty()) {
            imprimir("  No hay pedidos con este estado.");
        } else {
            filtrados.forEach(p -> imprimir("  " + p.toString()));
        }
    }

    private void actualizarEstadoPedido() {
        listarTodosPedidos();
        int id = leerEntero("Ingresa el ID del pedido a actualizar: ");
        try {
            pedidoService.actualizarEstadoPedido(id);
            Pedido actualizado = pedidoService.obtenerPedido(id);
            imprimir("✅  Estado actualizado a: " + actualizado.getEstado().getDescripcion());
        } catch (NegocioException e) {
            imprimir("❌  " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void mostrarReporte() {
        Map<String, Object> reporte = pedidoService.generarReporteVentas();
        imprimir("\n📊  REPORTE DE VENTAS");
        imprimir("════════════════════════════════════════════════════════════════════════");
        imprimir(String.format("  Total de pedidos registrados : %s",   reporte.get("totalPedidos")));
        imprimir(String.format("  Total ventas acumuladas      : $%.2f", reporte.get("totalVentas")));
        imprimir(String.format("  Pedidos pendientes           : %s",   reporte.get("pedidosPendientes")));
        imprimir(String.format("  Pedidos entregados           : %s",   reporte.get("pedidosEntregados")));
        imprimir("\n  🏆 PRODUCTOS MÁS VENDIDOS:");
        Map<String, Integer> top = (Map<String, Integer>) reporte.get("topProductos");
        if (top.isEmpty()) {
            imprimir("     Sin ventas aún.");
        } else {
            int[] rank = {1};
            top.forEach((nombre, cant) ->
                imprimir(String.format("     %d. %-25s — %d unidades vendidas", rank[0]++, nombre, cant))
            );
        }
        imprimir("════════════════════════════════════════════════════════════════════════");
    }


    private void imprimirMenuPrincipal() {
        imprimir("""
            \n╔══════════════════════════════════╗
            ║    🔥  HUMO Y SAZÓN  🔥          ║
            ║  Sistema de Gestión de Pedidos   ║
            ╠══════════════════════════════════╣
            ║  1. Portal Cliente               ║
            ║  2. Panel Administrador          ║
            ║  0. Salir                        ║
            ╚══════════════════════════════════╝""");
    }

    private void imprimirBienvenida() {
        imprimir("""
            \n╔══════════════════════════════════════════════════════╗
            ║                                                      ║
            ║      🔥  Bienvenido a HUMO Y SAZÓN  🔥              ║
            ║    Chorizo Artesanal Ahumado — Tradición y Sabor    ║
            ║                                                      ║
            ╚══════════════════════════════════════════════════════╝""");
    }

    private void imprimir(String mensaje) {
        System.out.println(mensaje);
    }

    private int leerEntero(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int valor = Integer.parseInt(scanner.nextLine().trim());
                return valor;
            } catch (NumberFormatException e) {
                imprimir("⚠  Por favor ingresa un número entero válido.");
            }
        }
    }

    private double leerDecimal(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double valor = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                return valor;
            } catch (NumberFormatException e) {
                imprimir("⚠  Por favor ingresa un número válido (ej: 15000.50).");
            }
        }
    }

    private String leerTexto(String prompt) {
        String entrada = "";
        while (entrada.isEmpty()) {
            System.out.print(prompt);
            entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) imprimir("⚠  Este campo no puede estar vacío.");
        }
        return entrada;
    }
}
