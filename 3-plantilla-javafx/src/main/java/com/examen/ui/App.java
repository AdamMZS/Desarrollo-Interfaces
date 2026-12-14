package com.examen.ui;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Clase principal de JavaFX: prepara los servicios y abre el login.
 * Stage = la ventana · Scene = el contenido · el FXML = el árbol de nodos de la escena.
 */
public class App extends Application {

    @Override
    public void start(Stage ventana) {
        Servicios.iniciar();
        Navegador.iniciarVentana(ventana);
        Navegador.cambiarEscena("login.fxml", "Iniciar sesión");
        ventana.setMinWidth(900);
        ventana.setMinHeight(600);

        // Al pulsar la X: si hay sesión, pide confirmación. consume() cancela el cierre.
        ventana.setOnCloseRequest(evento -> {
            if (Sesion.getUsuario() != null && !Avisos.confirmar("¿Quieres salir de la aplicación?", "Salir")) {
                evento.consume();
            }
        });
        ventana.show();
    }

    /** Se ejecuta al cerrar la aplicación (aquí se cerraría la conexión con la BD). */
    @Override
    public void stop() {
        Servicios.cerrar();
    }
}
