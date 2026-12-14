package com.examen.model;

import java.time.LocalDate;

/**
 * Entidad del ejemplo. Es un POJO normal (como Oferta en Cursus): PropertyValueFactory("nombre")
 * llama a getNombre(), así que la tabla funciona sin usar StringProperty.
 * CAMBIA ESTA CLASE por la del enunciado (Socio, Libro, Cita...).
 */
public class Producto {

    private Integer id;              // null = todavía no se ha guardado
    private String nombre;
    private Categoria categoria;
    private Double precio;
    private int stock;
    private LocalDate fechaAlta;
    private boolean disponible = true;
    private String descripcion;

    public Producto() {
    }

    public Producto(Integer id, String nombre, Categoria categoria, Double precio, int stock,
                    LocalDate fechaAlta, boolean disponible, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.fechaAlta = fechaAlta;
        this.disponible = disponible;
        this.descripcion = descripcion;
    }

    /** Copia para editar en el formulario sin tocar el original hasta guardar. */
    public Producto copia() {
        return new Producto(id, nombre, categoria, precio, stock, fechaAlta, disponible, descripcion);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public LocalDate getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(LocalDate fechaAlta) { this.fechaAlta = fechaAlta; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    /** Lo que se ve en ListView, ComboBox y ChoiceDialog. */
    @Override
    public String toString() {
        return nombre;
    }
}
