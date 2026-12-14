package com.examen.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

import java.util.List;
import java.util.Optional;

/**
 * Cuadros de diálogo de la aplicación (como Avisos de Cursus): información, aviso, error y confirmación.
 * Alert tiene 4 tipos: INFORMATION, WARNING, ERROR y CONFIRMATION.
 */
public final class Avisos {

    private static final String TITULO = "Inventario";

    private Avisos() {
    }

    public static void info(String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, mensaje);
    }

    public static void aviso(String mensaje) {
        mostrar(Alert.AlertType.WARNING, mensaje);
    }

    public static void error(String mensaje) {
        mostrar(Alert.AlertType.ERROR, mensaje);
    }

    /** Error de la base de datos o del fichero: avisa y la aplicación sigue abierta. */
    public static void errorDatos(RuntimeException e) {
        error("No se ha podido acceder a los datos.\n\n" + causa(e));
    }

    /** El mensaje del error original (los errores de la BD vienen envueltos en varias excepciones). */
    public static String causa(Throwable e) {
        Throwable raiz = e;
        while (raiz.getCause() != null && raiz.getCause() != raiz) {
            raiz = raiz.getCause();
        }
        return raiz.getMessage() == null ? raiz.toString() : raiz.getMessage();
    }

    /**
     * Pide confirmación con un botón que dice la acción ("Borrar", "Salir"…), que es más claro que "Aceptar".
     * Devuelve true solo si se pulsa ese botón.
     */
    public static boolean confirmar(String mensaje, String accion) {
        ButtonType confirmar = new ButtonType(accion, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, cancelar, confirmar);
        preparar(alerta);
        return alerta.showAndWait().orElse(cancelar) == confirmar;
    }

    /** Pide un texto. Vacío si se cancela. */
    public static Optional<String> pedirTexto(String pregunta, String valorInicial) {
        TextInputDialog dialogo = new TextInputDialog(valorInicial);
        dialogo.setTitle(TITULO);
        dialogo.setHeaderText(null);
        dialogo.setContentText(pregunta);
        dialogo.initOwner(Navegador.getVentana());
        return dialogo.showAndWait();
    }

    /** Elegir una opción de una lista. Vacío si se cancela. */
    public static <T> Optional<T> elegir(String pregunta, List<T> opciones) {
        ChoiceDialog<T> dialogo = new ChoiceDialog<>(opciones.get(0), opciones);
        dialogo.setTitle(TITULO);
        dialogo.setHeaderText(null);
        dialogo.setContentText(pregunta);
        dialogo.initOwner(Navegador.getVentana());
        return dialogo.showAndWait();
    }

    private static void mostrar(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        preparar(alerta);
        alerta.showAndWait();
    }

    private static void preparar(Alert alerta) {
        alerta.setTitle(TITULO);
        alerta.setHeaderText(null);               // sin la cabecera grande
        if (Navegador.getVentana() != null && Navegador.getVentana().getScene() != null) {
            alerta.initOwner(Navegador.getVentana());
        }
    }
}
