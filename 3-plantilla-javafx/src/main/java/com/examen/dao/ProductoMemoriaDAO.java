package com.examen.dao;

import com.examen.model.Categoria;
import com.examen.model.Producto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Datos en memoria con 8 productos de prueba. Se pierden al cerrar (es solo para practicar la interfaz). */
public final class ProductoMemoriaDAO implements ProductoDAO {

    private final List<Producto> productos = new ArrayList<>();
    private int siguienteId = 1;

    public ProductoMemoriaDAO() {
        guardar(new Producto(null, "Portátil 14\"", Categoria.INFORMATICA, 749.0, 6, LocalDate.of(2026, 9, 2), true, "16 GB de RAM y SSD de 512 GB"));
        guardar(new Producto(null, "Ratón inalámbrico", Categoria.INFORMATICA, 19.95, 40, LocalDate.of(2026, 9, 15), true, null));
        guardar(new Producto(null, "Monitor 27\"", Categoria.INFORMATICA, 229.0, 3, LocalDate.of(2026, 10, 1), true, "Panel IPS 1440p"));
        guardar(new Producto(null, "Lámpara de escritorio", Categoria.HOGAR, 34.5, 12, LocalDate.of(2026, 10, 8), true, null));
        guardar(new Producto(null, "Esterilla de yoga", Categoria.DEPORTE, 22.0, 0, LocalDate.of(2026, 10, 20), false, "Agotada"));
        guardar(new Producto(null, "Balón de fútbol", Categoria.DEPORTE, 15.99, 25, LocalDate.of(2026, 11, 3), true, null));
        guardar(new Producto(null, "Java para todos", Categoria.LIBROS, 39.9, 4, LocalDate.of(2026, 11, 12), true, "Edición 2026"));
        guardar(new Producto(null, "Café en grano 1 kg", Categoria.ALIMENTACION, 14.25, 30, LocalDate.of(2026, 12, 1), true, null));
    }

    @Override
    public List<Producto> listar() {
        List<Producto> copia = new ArrayList<>();
        for (Producto p : productos) {
            copia.add(p.copia());
        }
        return copia;
    }

    @Override
    public Optional<Producto> buscar(int id) {
        return productos.stream().filter(p -> p.getId() == id).findFirst().map(Producto::copia);
    }

    @Override
    public void guardar(Producto producto) {
        if (producto.getId() == null) {
            producto.setId(siguienteId++);
            productos.add(producto.copia());
        } else {
            productos.replaceAll(p -> p.getId().equals(producto.getId()) ? producto.copia() : p);
        }
    }

    @Override
    public boolean borrar(int id) {
        return productos.removeIf(p -> p.getId() == id);
    }
}
