package com.examen.ui;

import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Leer, validar y dar formato a los campos de los formularios (como Campos de Cursus).
 * Los campos con error llevan la clase CSS "campo-error" (borde rojo, en estilos.css).
 */
public final class Campos {

    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String ERROR = "campo-error";
    private static final Locale ESPANA = Locale.forLanguageTag("es-ES");

    private Campos() {
    }

    /** true si el campo de texto tiene algo; si está vacío lo marca en rojo. */
    public static boolean requerido(TextInputControl campo) {
        boolean vacio = campo.getText() == null || campo.getText().isBlank();
        marcar(campo, vacio);
        return !vacio;
    }

    /** true si el ComboBox / ChoiceBox de fecha (DatePicker) tiene un valor elegido; si no, lo marca. */
    public static boolean requerido(ComboBoxBase<?> campo) {
        boolean vacio = campo.getValue() == null;
        marcar(campo, vacio);
        return !vacio;
    }

    /** Lee un decimal (acepta coma o punto). null si está vacío; IllegalArgumentException si no es un número. */
    public static Double leerNumero(TextInputControl campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            marcar(campo, false);
            return null;
        }
        try {
            double numero = Double.parseDouble(texto.replace(",", "."));
            marcar(campo, false);
            return numero;
        } catch (NumberFormatException e) {
            marcar(campo, true);
            throw new IllegalArgumentException("El campo " + nombre + " debe ser un número, por ejemplo 19,99.");
        }
    }

    /** Añade o quita la marca de error de un campo. */
    public static void marcar(Control campo, boolean error) {
        campo.getStyleClass().remove(ERROR);
        if (error) {
            campo.getStyleClass().add(ERROR);
        }
    }

    /** Diseño defensivo: en el campo solo se pueden escribir números con hasta 2 decimales. */
    public static void soloDecimales(TextInputControl campo) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().matches("\\d{0,7}([.,]\\d{0,2})?") ? cambio : null));
    }

    /** El DatePicker muestra y acepta dd/MM/yyyy; si lo escrito no es una fecha, el valor queda en null. */
    public static void formatoFecha(DatePicker selector) {
        selector.setPromptText("dd/mm/aaaa");
        selector.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : fecha.format(FECHA);
            }

            @Override
            public LocalDate fromString(String texto) {
                if (texto == null || texto.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(texto.trim(), FECHA);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "—" : fecha.format(FECHA);
    }

    /** 1299.0 → "1.299,00 €" */
    public static String precio(Double precio) {
        return precio == null ? "—" : String.format(ESPANA, "%,.2f €", precio);
    }

    public static String texto(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }
}
