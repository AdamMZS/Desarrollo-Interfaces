package com.examen.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.function.Consumer;

/**
 * Navegación de la aplicación (el mismo esquema que Cursus):
 * - cambiarEscena: cambia la escena entera de la ventana (login → principal).
 * - mostrar: cambia solo el CENTRO del BorderPane principal (el menú lateral se queda).
 * - abrirDialogo: abre una ventana MODAL y espera a que se cierre.
 * Los .fxml están en resources/com/examen/ui/ (mismo paquete que esta clase).
 */
public final class Navegador {

    private static Stage ventana;
    private static BorderPane raiz;
    private static boolean temaOscuro;

    private Navegador() {
    }

    public static void iniciarVentana(Stage principal) {
        ventana = principal;
    }

    /** Lo llama PrincipalController en su initialize: el BorderPane donde se cambian las vistas. */
    public static void iniciar(BorderPane principal) {
        raiz = principal;
    }

    public static Stage getVentana() {
        return ventana;
    }

    /** Sustituye la escena completa de la ventana y devuelve el controlador de la vista nueva. */
    public static <T> T cambiarEscena(String fxml, String titulo) {
        FXMLLoader loader = new FXMLLoader(Navegador.class.getResource(fxml));
        Scene escena = new Scene(cargar(loader, fxml));
        aplicarTema(escena);
        ventana.setTitle(titulo);
        ventana.setScene(escena);
        ventana.centerOnScreen();
        return loader.getController();
    }

    /**
     * Carga una vista y la pone en el centro de la ventana principal.
     * Devuelve su controlador para pasarle datos: DetalleProductoController d = mostrar(...); d.cargar(id);
     */
    public static <T> T mostrar(String fxml) {
        FXMLLoader loader = new FXMLLoader(Navegador.class.getResource(fxml));
        raiz.setCenter(cargar(loader, fxml));
        return loader.getController();
    }

    /**
     * Abre una ventana modal (bloquea la principal hasta cerrarla). "preparar" recibe el controlador
     * antes de mostrarla y, al cerrarse, se devuelve el controlador para consultar su estado (isGuardado()).
     */
    public static <T> T abrirDialogo(String fxml, String titulo, Consumer<T> preparar) {
        FXMLLoader loader = new FXMLLoader(Navegador.class.getResource(fxml));
        Parent vista = cargar(loader, fxml);
        T controlador = loader.getController();
        preparar.accept(controlador);

        Stage dialogo = new Stage();
        dialogo.initOwner(ventana);
        dialogo.initModality(Modality.WINDOW_MODAL);
        dialogo.setTitle(titulo);
        dialogo.setResizable(false);
        Scene escena = new Scene(vista);
        aplicarTema(escena);
        dialogo.setScene(escena);
        dialogo.showAndWait();
        return controlador;
    }

    /**
     * Tema oscuro: añade/quita oscuro.css en el NODO RAÍZ, detrás de estilos.css (que viene del FXML).
     * Ojo: las hojas del nodo raíz ganan a las de la Scene; por eso no se pone en escena.getStylesheets().
     */
    public static void setTemaOscuro(boolean oscuro) {
        temaOscuro = oscuro;
        aplicarTema(ventana.getScene());
    }

    public static boolean isTemaOscuro() {
        return temaOscuro;
    }

    public static void aplicarTema(Scene escena) {
        String oscuro = Navegador.class.getResource("oscuro.css").toExternalForm();
        List<String> hojas = escena.getRoot().getStylesheets();
        hojas.remove(oscuro);
        if (temaOscuro) {
            hojas.add(oscuro);
        }
    }

    private static Parent cargar(FXMLLoader loader, String fxml) {
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("No se puede cargar " + fxml, e);
        }
    }
}
