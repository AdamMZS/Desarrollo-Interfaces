package com.examen.ui;

import com.examen.dao.ProductoMemoriaDAO;
import com.examen.service.ProductoService;

/**
 * Crea una sola vez los servicios y se los da a los controladores (Singleton / "AppContext" del tema 2).
 * Para usar MySQL: cambia new ProductoMemoriaDAO() por new ProductoJdbcDAO() (antes: docker compose up -d).
 */
public final class Servicios {

    private static ProductoService productos;

    private Servicios() {
    }

    public static void iniciar() {
        productos = new ProductoService(new ProductoMemoriaDAO());
    }

    public static void cerrar() {
        // con JDBC/Hibernate aquí se cerraría la conexión (HibernateUtil.getSessionFactory().close())
    }

    public static ProductoService productos() {
        return productos;
    }
}
