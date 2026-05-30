package com.humosazon.infrastructure.persistence.dao;

import com.humosazon.application.port.out.PedidoRepositoryPort;
import com.humosazon.domain.model.EstadoPedido;
import com.humosazon.domain.model.Pedido;

import java.util.*;
import java.util.stream.Collectors;


public class PedidoDAOImpl implements PedidoRepositoryPort {

    private static PedidoDAOImpl instancia;
    private final Map<Integer, Pedido> baseDatos = new LinkedHashMap<>();

    private PedidoDAOImpl() {}

    public static PedidoDAOImpl getInstancia() {
        if (instancia == null) {
            instancia = new PedidoDAOImpl();
        }
        return instancia;
    }

    @Override
    public Pedido guardar(Pedido pedido) {
        baseDatos.put(pedido.getId(), pedido);
        return pedido;
    }

    @Override
    public Optional<Pedido> buscarPorId(int id) {
        return Optional.ofNullable(baseDatos.get(id));
    }

    @Override
    public List<Pedido> buscarTodos() {
        return new ArrayList<>(baseDatos.values());
    }

    @Override
    public List<Pedido> buscarPorEstado(EstadoPedido estado) {
        return baseDatos.values().stream()
                        .filter(p -> p.getEstado() == estado)
                        .collect(Collectors.toList());
    }

    @Override
    public void actualizar(Pedido pedido) {
        if (!baseDatos.containsKey(pedido.getId())) {
            throw new NoSuchElementException("Pedido con ID " + pedido.getId() + " no existe.");
        }
        baseDatos.put(pedido.getId(), pedido);
    }
}
