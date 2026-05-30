package com.humosazon.application.service;

import com.humosazon.application.port.in.ProductoUseCase;
import com.humosazon.application.port.out.ProductoRepositoryPort;
import com.humosazon.domain.exception.NegocioException;
import com.humosazon.domain.exception.ValidacionException;
import com.humosazon.domain.model.Producto;
import com.humosazon.domain.model.TipoProducto;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


public class ProductoService implements ProductoUseCase {

    private final ProductoRepositoryPort repositorio;


    public ProductoService(ProductoRepositoryPort repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public List<Producto> listarCatalogo() {
        return repositorio.buscarTodos()
                          .stream()
                          .sorted(Comparator.comparing(Producto::getNombre))
                          .collect(Collectors.toList());
    }

    @Override
    public Producto registrarProducto(String nombre, String descripcion,
                                      double precio, int stock, TipoProducto tipo) {
        // Validaciones de tipo y negocio
        validarNombre(nombre);
        validarPrecio(precio);
        validarStock(stock);

        if (tipo == null) {
            throw new ValidacionException("tipo", "El tipo de producto no puede ser nulo.");
        }

        int nuevoId = repositorio.buscarTodos().size() + 1;
        Producto producto = new Producto(nuevoId, nombre.trim(), descripcion, precio, stock, tipo);
        return repositorio.guardar(producto);
    }

    @Override
    public List<Producto> listarInventario() {
        return repositorio.buscarTodos()
                          .stream()
                          .sorted(Comparator.comparingInt(Producto::getStock))
                          .collect(Collectors.toList());
    }

    @Override
    public List<Producto> obtenerProductosStockBajo() {
        return repositorio.buscarTodos()
                          .stream()
                          .filter(Producto::tieneStockBajo)
                          .collect(Collectors.toList());
    }

    @Override
    public Producto buscarPorId(int id) {
        return repositorio.buscarPorId(id)
                          .orElseThrow(() -> new NegocioException(
                              "Producto con ID " + id + " no encontrado."));
    }


    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("nombre", "El nombre no puede estar vacío.");
        }
        if (nombre.trim().length() < 3) {
            throw new ValidacionException("nombre", "El nombre debe tener al menos 3 caracteres.");
        }
    }

    private void validarPrecio(double precio) {
        if (precio <= 0) {
            throw new ValidacionException("precio", "El precio debe ser mayor a 0.");
        }
    }

    private void validarStock(int stock) {
        if (stock < 0) {
            throw new ValidacionException("stock", "El stock no puede ser negativo.");
        }
    }
}
