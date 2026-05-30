package com.humosazon.application.port.out;

import com.humosazon.domain.model.EstadoPedido;
import com.humosazon.domain.model.Pedido;
import java.util.List;
import java.util.Optional;


public interface PedidoRepositoryPort {
    Pedido guardar(Pedido pedido);
    Optional<Pedido> buscarPorId(int id);
    List<Pedido> buscarTodos();
    List<Pedido> buscarPorEstado(EstadoPedido estado);
    void actualizar(Pedido pedido);
}
