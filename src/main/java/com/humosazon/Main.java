package com.humosazon;

import com.humosazon.application.service.PedidoService;
import com.humosazon.application.service.ProductoService;
import com.humosazon.infrastructure.factory.ProductoFactory;
import com.humosazon.infrastructure.persistence.dao.PedidoDAOImpl;
import com.humosazon.infrastructure.persistence.dao.ProductoDAOImpl;
import com.humosazon.presentation.MenuConsola;


public class Main {

    public static void main(String[] args) {


        ProductoDAOImpl productoDAO = ProductoDAOImpl.getInstancia();
        PedidoDAOImpl   pedidoDAO   = PedidoDAOImpl.getInstancia();


        cargarDatosIniciales(productoDAO);


        ProductoService productoService = new ProductoService(productoDAO);
        PedidoService   pedidoService   = new PedidoService(pedidoDAO, productoDAO);

        // 4. Presentación
        MenuConsola menu = new MenuConsola(productoService, pedidoService);
        menu.iniciar();
    }


    private static void cargarDatosIniciales(ProductoDAOImpl productoDAO) {
        ProductoFactory factory = ProductoFactory.getInstancia();

        productoDAO.guardar(
            factory.crearChorizoArtesanal("Chorizo Artesanal Premium", 18000.0, 20)
        );
        productoDAO.guardar(
            factory.crearChorizo("Chorizo Campesino Tradicional", 12000.0, 15)
        );
        productoDAO.guardar(
            factory.crearProducto(
                "Carne Ahumada de Res", "Lomo de res ahumado al estilo campesino.",
                25000.0, 10, com.humosazon.domain.model.TipoProducto.CARNE_AHUMADA
            )
        );
        productoDAO.guardar(
            factory.crearProducto(
                "Cerdo Ahumado Entero", "Costilla de cerdo ahumada, sazón especial.",
                32000.0, 8, com.humosazon.domain.model.TipoProducto.CERDO_AHUMADO
            )
        );
        productoDAO.guardar(
            factory.crearProducto(
                "Pollo Ahumado", "Pollo entero ahumado con hierbas de campo.",
                22000.0, 3, com.humosazon.domain.model.TipoProducto.POLLO_AHUMADO  // stock bajo para demo
            )
        );
        productoDAO.guardar(
            factory.crearComboFamiliar("Combo Familiar Especial", 55000.0, 12)
        );
    }
}
