package com.humosazon.infrastructure.persistence.dao;

import com.humosazon.application.port.out.ProductoRepositoryPort;
import com.humosazon.domain.model.Producto;

import java.util.*;

public class ProductoDAOImpl implements ProductoRepositoryPort {


    private static ProductoDAOImpl instancia;
    private final Map<Integer, Producto> baseDatos = new HashMap<>();

    private ProductoDAOImpl() {}

    public static ProductoDAOImpl getInstancia() {
        if (instancia == null) {
            instancia = new ProductoDAOImpl();
        }
        return instancia;
    }

    @Override
    public Producto guardar(Producto producto) {
        baseDatos.put(producto.getId(), producto);
        return producto;
    }

    @Override
    public Optional<Producto> buscarPorId(int id) {
        return Optional.ofNullable(baseDatos.get(id));
    }

    @Override
    public List<Producto> buscarTodos() {
        return new ArrayList<>(baseDatos.values());
    }

    @Override
    public void actualizar(Producto producto) {
        if (!baseDatos.containsKey(producto.getId())) {
            throw new NoSuchElementException("Producto con ID " + producto.getId() + " no existe.");
        }
        baseDatos.put(producto.getId(), producto);
    }
}
