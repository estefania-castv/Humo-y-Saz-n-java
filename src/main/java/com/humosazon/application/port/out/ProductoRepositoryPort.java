package com.humosazon.application.port.out;

import com.humosazon.domain.model.Producto;
import java.util.List;
import java.util.Optional;


public interface ProductoRepositoryPort {
    Producto guardar(Producto producto);
    Optional<Producto> buscarPorId(int id);
    List<Producto> buscarTodos();
    void actualizar(Producto producto);
}
