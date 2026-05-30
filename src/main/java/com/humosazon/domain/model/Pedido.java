package com.humosazon.domain.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Pedido extends Entidad {

    private String nombreCliente;
    private String telefono;
    private String direccionEntrega;
    private MetodoPago metodoPago;
    private EstadoPedido estado;
    private LocalDateTime fechaCreacion;
    private List<ItemCarrito> items;
    private String observaciones;

    public Pedido(int id, String nombreCliente, String telefono,
                  String direccionEntrega, MetodoPago metodoPago,
                  List<ItemCarrito> items) {
        super(id);
        this.nombreCliente = nombreCliente;
        this.telefono = telefono;
        this.direccionEntrega = direccionEntrega;
        this.metodoPago = metodoPago;
        this.estado = EstadoPedido.PENDIENTE;
        this.fechaCreacion = LocalDateTime.now();
        this.items = new ArrayList<>(items);
        this.observaciones = "";
    }

    public double calcularTotal() {
        return items.stream()
                    .mapToDouble(ItemCarrito::getSubtotal)
                    .sum();
    }

    public List<ItemCarrito> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void avanzarEstado() {
        switch (estado) {
            case PENDIENTE     -> estado = EstadoPedido.EN_PREPARACION;
            case EN_PREPARACION -> estado = EstadoPedido.ENTREGADO;
            default -> throw new IllegalStateException("El pedido ya fue entregado.");
        }
    }

    // --- Getters y Setters ---
    public String getNombreCliente()    { return nombreCliente; }
    public String getTelefono()         { return telefono; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public MetodoPago getMetodoPago()   { return metodoPago; }
    public EstadoPedido getEstado()     { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public String getObservaciones()    { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return String.format(
            "[#%d] %-20s | %-18s | Estado: %-15s | Total: $%.2f | %s",
            id, nombreCliente, telefono,
            estado.getDescripcion(), calcularTotal(),
            fechaCreacion.format(fmt)
        );
    }

    public String toDetalleCompleto() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════╗\n");
        sb.append(String.format("  PEDIDO #%d  —  %s\n", id, fechaCreacion.format(fmt)));
        sb.append("──────────────────────────────────────────────────────\n");
        sb.append(String.format("  Cliente   : %s\n", nombreCliente));
        sb.append(String.format("  Teléfono  : %s\n", telefono));
        sb.append(String.format("  Dirección : %s\n", direccionEntrega));
        sb.append(String.format("  Pago      : %s\n", metodoPago.getDescripcion()));
        sb.append(String.format("  Estado    : %s\n", estado.getDescripcion()));
        if (!observaciones.isEmpty())
            sb.append(String.format("  Notas     : %s\n", observaciones));
        sb.append("──────────────────────────────────────────────────────\n");
        items.forEach(i -> sb.append(i.toString()).append("\n"));
        sb.append("──────────────────────────────────────────────────────\n");
        sb.append(String.format("  TOTAL     :                        $%.2f\n", calcularTotal()));
        sb.append("╚══════════════════════════════════════════════════════╝");
        return sb.toString();
    }
}
