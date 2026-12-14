package com.examen.dao;

import com.examen.model.Producto;

import java.util.List;
import java.util.Optional;

/**
 * Lo que el servicio necesita de los datos. Hay dos implementaciones:
 * ProductoMemoriaDAO (lista en memoria, para practicar sin BD) y ProductoJdbcDAO (MySQL).
 */
public interface ProductoDAO {

    List<Producto> listar();

    Optional<Producto> buscar(int id);

    /** Inserta si el id es null; si no, actualiza. */
    void guardar(Producto producto);

    boolean borrar(int id);
}
