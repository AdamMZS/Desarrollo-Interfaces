package com.examen.service;

import com.examen.dao.ProductoDAO;
import com.examen.model.Categoria;
import com.examen.model.Producto;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Capa de servicio (Controller → Service → DAO, tema 2): reglas y validaciones.
 * El controlador NO llama al DAO directamente; si cambia la BD, la interfaz no se entera.
 * Las validaciones lanzan IllegalArgumentException con un mensaje para el usuario,
 * y el controlador lo pone en su etiqueta de error.
 */
public class ProductoService {

    private final ProductoDAO dao;

    /** El DAO entra por el constructor (inyección de dependencias): así se puede probar con un DAO falso. */
    public ProductoService(ProductoDAO dao) {
        this.dao = dao;
    }

    public List<Producto> listar() {
        return dao.listar();
    }

    public Producto ver(int id) {
        return dao.buscar(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el producto con id " + id + "."));
    }

    public void guardar(Producto producto) {
        validar(producto);
        producto.setNombre(producto.getNombre().trim());
        if (producto.getStock() == 0) {
            producto.setDisponible(false);     // regla de negocio: sin stock no se puede vender
        }
        dao.guardar(producto);
    }

    public void cambiarCategoria(Producto producto, Categoria categoria) {
        producto.setCategoria(categoria);
        dao.guardar(producto);
    }

    public void borrar(int id) {
        if (!dao.borrar(id)) {
            throw new IllegalArgumentException("No existe el producto con id " + id + ".");
        }
    }

    /** Para el gráfico de tarta: cuántos productos hay de cada categoría. */
    public Map<Categoria, Integer> contarPorCategoria() {
        Map<Categoria, Integer> cuenta = new EnumMap<>(Categoria.class);
        for (Producto p : dao.listar()) {
            cuenta.merge(p.getCategoria(), 1, Integer::sum);
        }
        return cuenta;
    }

    /** Para el gráfico de barras: unidades en stock de cada categoría. */
    public Map<Categoria, Integer> stockPorCategoria() {
        Map<Categoria, Integer> stock = new EnumMap<>(Categoria.class);
        for (Producto p : dao.listar()) {
            stock.merge(p.getCategoria(), p.getStock(), Integer::sum);
        }
        return stock;
    }

    private void validar(Producto p) {
        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (p.getNombre().trim().length() > 100) {
            throw new IllegalArgumentException("El nombre no puede tener más de 100 caracteres.");
        }
        if (p.getCategoria() == null) {
            throw new IllegalArgumentException("Elige una categoría.");
        }
        if (p.getPrecio() == null || p.getPrecio() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que 0.");
        }
        if (p.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        if (p.getFechaAlta() != null && p.getFechaAlta().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de alta no puede ser futura.");
        }
    }
}
