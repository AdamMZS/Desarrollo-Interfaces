package com.examen.model;

/** Categorías de producto. toString() devuelve el texto que ven ComboBox, ChoiceBox y la tabla. */
public enum Categoria {
    INFORMATICA("Informática"),
    HOGAR("Hogar"),
    DEPORTE("Deporte"),
    LIBROS("Libros"),
    ALIMENTACION("Alimentación");

    private final String texto;

    Categoria(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }
}
